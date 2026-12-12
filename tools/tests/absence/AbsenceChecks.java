package qa.absence;

import com.mojang.authlib.GameProfile;
import dev.guogaology.mining.GearData;
import io.netty.channel.embedded.EmbeddedChannel;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class AbsenceChecks implements DedicatedServerModInitializer {
    private int checks;
    private void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
    }
    public void onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                check("127.0.0.1".equals(server.getLocalIp()) && Files.exists(Path.of("absence-fixture")), "isolated server");
                run(server.overworld());
                Files.writeString(Path.of("absence-result.txt"), "PASS " + checks);
            } catch (Throwable t) {
                t.printStackTrace();
                try { Files.writeString(Path.of("absence-result.txt"), "FAIL " + t); } catch (Exception ignored) {}
            }
        });
    }
    private static ServerPlayer player(ServerLevel level, String name) {
        var profile = new GameProfile(UUID.randomUUID(), name);
        var p = new ServerPlayer(level.getServer(), level, profile, ClientInformation.createDefault());
        var c = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(c);
        level.getServer().getPlayerList().placeNewPlayer(c, p, CommonListenerCookie.createInitial(profile, false));
        p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        return p;
    }
    private static Mob mob(ServerLevel level, String id) {
        var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(id));
        return (Mob)type.create(level, EntitySpawnReason.COMMAND);
    }
    private static ItemStack item(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("guogaology:" + name)));
    }
    private static void equip(ServerPlayer player, int grade) {
        if (grade == 0) { player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); return; }
        var book = item("omega_manuscript");
        var core = item(grade == 1 ? "lho_trace" : "lho_trace_lv" + grade);
        if (core.isEmpty()) throw new AssertionError("unknown core " + grade);
        GearData.setCores(book, List.of(core));
        player.setItemSlot(EquipmentSlot.OFFHAND, book);
    }
    private void run(ServerLevel level) throws Exception {
        var a = player(level, "AbsenceA");
        var b = player(level, "ControlB");
        a.setPos(0, 180, 0); b.setPos(100, 180, 0);
        var combat = TargetingConditions.forCombat().ignoreLineOfSight();
        var phantom = mob(level, "phantom");
        var pig = (Piglin)mob(level, "piglin");
        var brute = mob(level, "piglin_brute");
        var warden = (Warden)mob(level, "warden");
        var wither = (WitherBoss)mob(level, "wither");
        var dragon = (EnderDragon)mob(level, "ender_dragon");
        var neutralMob = mob(level, "enderman");
        var neutral = (NeutralMob)neutralMob;
        var zombie = mob(level, "zombie");
        Method step = Mob.class.getDeclaredMethod("serverAiStep"); step.setAccessible(true);
        for (var m : List.of(phantom, pig, brute, warden, wither, dragon, neutralMob, zombie)) m.setPos(1,180,0);

        var selectors = Mob.class.getDeclaredField("targetSelector"); selectors.setAccessible(true);
        for (String id : List.of("magma_cube","blaze","zombie")) {
            var mob = mob(level, id); mob.setPos(1,180,0);
            var goal = new NearestAttackableTargetGoal<>(mob, Player.class, 0, false, false, null);
            equip(a, 0); check(goal.canUse(), id + " vanilla detection");
            equip(a, 2); check(!goal.canUse(), id + " Lv2 suppression");
            equip(a, 1); check(goal.canUse(), id + " Lv1 near player");
            var nativeGoals = ((net.minecraft.world.entity.ai.goal.GoalSelector)selectors.get(mob)).getAvailableGoals().stream()
                    .map(g -> g.getGoal()).filter(g -> g instanceof NearestAttackableTargetGoal<?>).toList();
            mob.getRandom().setSeed(7203);
            for (int grade : List.of(0,2)) {
                equip(a, grade);
                boolean detected = false;
                for (int i = 0; i < 100 && !detected; i++) detected = nativeGoals.stream().anyMatch(g -> g.canUse());
                check(detected == (grade == 0), id + " registered native target selectors, grade " + grade);
            }
        }
        equip(a, 2);
        check(!combat.test(level, phantom, a) && combat.test(level, phantom, b), "phantom Lv2");
        var phantomGoals = (net.minecraft.world.entity.ai.goal.GoalSelector)selectors.get(phantom);
        var phantomGoal = phantomGoals.getAvailableGoals().stream().map(g -> g.getGoal())
                .filter(g -> g.getClass().getSimpleName().contains("PlayerTargetGoal")).findFirst().orElseThrow();
        boolean sawA = false;
        for (int i = 0; i < 100; i++) sawA |= phantomGoal.canUse();
        check(!sawA, "native phantom skips lone Lv2 player");
        b.setPos(3,180,0);
        for (int i = 0; i < 100 && phantom.getTarget() == null; i++) phantomGoal.canUse();
        check(phantom.getTarget() == b, "native phantom can select B next to Lv2 A");
        b.setPos(100,180,0);
        check(PiglinAi.isWearingSafeArmor(a) && !PiglinAi.isWearingSafeArmor(b), "Lv2 ordinary piglin armor sensor");
        check(combat.test(level, brute, a) && warden.canTargetEntity(a), "Lv2 special targets remain");
        var guard = (Piglin)mob(level, "piglin"); guard.setPos(2, 180, 0);
        check(level.addFreshEntity(guard), "register guarded-block witness");
        guard.getBrain().setActiveActivityIfPossible(net.minecraft.world.entity.schedule.Activity.IDLE);
        equip(a, 0); PiglinAi.angerNearbyPiglins(level, a, false);
        check(guard.getBrain().isMemoryValue(MemoryModuleType.ANGRY_AT, a.getUUID()), "vanilla guarded-block anger");
        guard.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        equip(a, 2); PiglinAi.angerNearbyPiglins(level, a, false);
        check(guard.getBrain().getMemory(MemoryModuleType.ANGRY_AT).isEmpty(), "Lv2 guarded-block anger suppressed");
        pig.hurtServer(level, level.damageSources().playerAttack(a), 1);
        check(pig.getBrain().getMemory(MemoryModuleType.ANGRY_AT).orElseThrow().equals(a.getUUID()), "Lv2 piglin can retaliate");
        // Avoidance is independent of targeting: a juvenile flees after a hit even
        // when the same player cannot be selected as an attack target.
        for (int grade : List.of(0,2,3)) for (boolean baby : List.of(false,true)) {
            equip(a,grade);
            var sample=(Piglin)mob(level,"piglin");
            sample.setPos(2,180,1);
            sample.setBaby(baby);
            check(!sample.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET),"no resting fear");
            check(sample.hurtServer(level,level.damageSources().playerAttack(a),1),"piglin receives direct hit");
            check(sample.getBrain().isMemoryValue(MemoryModuleType.AVOID_TARGET,a)==baby,"juvenile fear independent of grade "+grade);
            if(!baby)check(sample.getBrain().isMemoryValue(MemoryModuleType.ANGRY_AT,a.getUUID())==(grade<3),"adult response "+grade);
        }
        equip(a, 0);
        neutralMob.setTarget(a); neutral.setPersistentAngerTarget(EntityReference.of(a));
        neutral.setTimeToRemainAngry(200);
        wither.setAlternativeTarget(1, a.getId()); wither.setAlternativeTarget(2, b.getId());
        zombie.setTarget(a); zombie.setLastHurtByMob(a);
        warden.increaseAngerAt(a, 70, false); warden.increaseAngerAt(b, 40, false);
        int angerB = warden.getAngerManagement().getActiveAnger(b);
        check(angerB > 0 && warden.getAngerManagement().getActiveAnger(a) > 0, "seeded independent warden anger");
        warden.setAttackTarget(a);
        var phases = dragon.getPhaseManager();
        phases.setPhase(EnderDragonPhase.STRAFE_PLAYER);
        var strafe = phases.getPhase(EnderDragonPhase.STRAFE_PLAYER);
        strafe.setTarget(a);
        equip(a, 3);
        check(!combat.test(level, phantom, a) && !combat.test(level, brute, a), "Lv3 combat predicates");
        check(!warden.canTargetEntity(a) && warden.canTargetEntity(b), "warden acquisition by player");
        check(TargetingConditions.forNonCombat().test(level, pig, a), "social detection remains");
        check(a.canAttack(b) && b.canAttack(a), "PvP remains");
        for (var mob : List.of(zombie,pig,warden,neutralMob,wither)) step.invoke(mob);
        check(zombie.getTargetUnchecked() != a && zombie.getLastHurtByMob() != a, "goal and revenge cleared");
        check(neutral.getPersistentAngerTarget() == null && neutralMob.getTargetUnchecked() != a, "neutral anger cleared");
        check(pig.getBrain().getMemory(MemoryModuleType.ANGRY_AT).isEmpty(), "old piglin anger cleared");
        check(warden.getTarget() != a && warden.getAngerManagement().getActiveAnger(a) == 0, "warden target and suspect forgotten");
        check(warden.getAngerManagement().getActiveAnger(b) > 0, "warden keeps other suspect");
        check(wither.getAlternativeTarget(1) != a.getId(), "wither side head forgets wearer");
        wither.setAlternativeTarget(2, b.getId()); wither.setAlternativeTarget(2, a.getId());
        check(wither.getAlternativeTarget(2) == b.getId(), "new wither side head cannot replace B");
        strafe.doServerTick(level);
        check(phases.getCurrentPhase().getPhase() == EnderDragonPhase.HOLDING_PATTERN, "dragon stops existing strafe");
        zombie.setTarget(b); zombie.setLastHurtByMob(b);
        zombie.setTarget(a); zombie.setLastHurtByMob(a);
        check(zombie.getTarget() == b && zombie.getLastHurtByMob() == b, "rejected writes preserve B");
        warden.setAttackTarget(b); warden.setAttackTarget(a); warden.increaseAngerAt(a, 100, true);
        check(warden.getTarget() == b && warden.getAngerManagement().getActiveAnger(a) == 0, "warden ignores new anger");
        neutral.setPersistentAngerTarget(EntityReference.of(b)); neutral.setPersistentAngerTarget(EntityReference.of(a));
        check(neutral.getPersistentAngerTarget().matches(b), "neutral UUID assignment preserves B");
        var brain = pig.getBrain(); brain.setMemory(MemoryModuleType.ATTACK_TARGET,b);
        brain.setMemory(MemoryModuleType.ATTACK_TARGET,a);
        check(brain.isMemoryValue(MemoryModuleType.ATTACK_TARGET,b), "brain preserves B on rejected assignment");
        pig.hurtServer(level, level.damageSources().playerAttack(a), 2);
        check(brain.getMemory(MemoryModuleType.ANGRY_AT).isEmpty(), "hitting at Lv3 produces no retaliation");
        brain.setMemory(MemoryModuleType.ANGRY_AT, b.getUUID());
        brain.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, a.getUUID(), 100L);
        check(brain.isMemoryValue(MemoryModuleType.ANGRY_AT, b.getUUID()), "UUID timed anger preserves B");
        brain.setMemory(MemoryModuleType.ANGRY_AT, java.util.Optional.of(a.getUUID()));
        check(brain.isMemoryValue(MemoryModuleType.ANGRY_AT, b.getUUID()), "UUID optional anger preserves B");
        var nautilus = mob(level, "nautilus");
        nautilus.getBrain().setMemory(MemoryModuleType.ANGRY_AT, a.getUUID());
        check(nautilus.getBrain().getMemory(MemoryModuleType.ANGRY_AT).isEmpty(), "nautilus cannot record new anger before first AI tick");
        for (String id : List.of("guogaology:fruit_cake_slime", "guogaology:snake")) {
            var local = mob(level, id);
            local.setTarget(b); local.setTarget(a);
            check(local.getTarget() == b, id + " keeps B");
        }
        var restored = new net.minecraft.world.entity.monster.warden.AngerManagement(e -> true, List.of(
                com.mojang.datafixers.util.Pair.of(a.getUUID(), 120), com.mojang.datafixers.util.Pair.of(b.getUUID(), 120)));
        var mgr = Warden.class.getDeclaredField("angerManagement"); mgr.setAccessible(true); mgr.set(warden, restored);
        step.invoke(warden);
        equip(a, 0);
        for (int i = 0; i < 10; i++) restored.tick(level, e -> true);
        check(restored.getActiveAnger(a) == 0 && restored.getActiveAnger(b) > 0, "saved Warden suspects cleared selectively before conversion");
        check(combat.test(level,phantom,a) && !PiglinAi.isWearingSafeArmor(a), "unequipping allows fresh detection");
        check(warden.getAngerManagement().getActiveAnger(a) == 0, "cleared anger stays gone after unequipping");
    }
}
