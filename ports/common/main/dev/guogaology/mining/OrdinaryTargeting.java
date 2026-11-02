package dev.guogaology.mining;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;

public final class OrdinaryTargeting {
    private static final ThreadLocal<Mob> SCAN = new ThreadLocal<>();

    public interface BrainContext {
        void guogaology$setTargetWorld(ServerLevel world);
    }

    public interface WardenSuspects {
        void guogaology$forgetSuspects(ServerLevel world);
    }

    private OrdinaryTargeting() {}

    public static Mob enter(Mob mob) {
        var previous = SCAN.get();
        SCAN.set(mob);
        return previous;
    }

    public static void leave(Mob previous) {
        if (previous == null) SCAN.remove();
        else SCAN.set(previous);
    }

    public static int grade(Entity candidate) {
        if (!(candidate instanceof Player player)) return 0;
        var book = ManuscriptEffects.held(player);
        return book.isEmpty() ? 0 : ManuscriptEffects.level(book, 3);
    }

    public static boolean concealed(Entity candidate) {
        return grade(candidate) >= 3;
    }

    public static boolean concealed(ServerLevel world, UUID id) {
        return id != null && concealed(world.getServer().getPlayerList().getPlayer(id));
    }

    public static boolean blocked(LivingEntity source, LivingEntity candidate, double range, boolean combat) {
        if (!(source instanceof Mob mob) || !(candidate instanceof Player)) return false;
        int grade = grade(candidate);
        if (combat && grade >= 3) return true;
        if (combat && grade == 2 && mob instanceof Phantom && mob.getTarget() != candidate) return true;
        if (SCAN.get() != mob || !(mob instanceof Enemy) || mob instanceof NeutralMob) return false;
        if (grade >= 2) return true;
        return grade == 1 && range > 0 && mob.distanceToSqr(candidate) > range * range * 0.09;
    }

    public static boolean revengeBlocked(Mob mob) {
        return concealed(mob.getLastHurtByMob());
    }

    // Unregistered memory types return null, registered empty slots return Optional.empty().
    private static <T> T memory(Brain<?> brain, MemoryModuleType<T> type) {
        var value = brain.getMemoryInternal(type);
        return value == null ? null : value.orElse(null);
    }

    public static void forgetProtectedTargets(Mob mob, LivingEntity rawTarget, ServerLevel world) {
        if (concealed(rawTarget)) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        if (concealed(mob.getLastHurtByMob())) mob.setLastHurtByMob(null);
        var brain = mob.getBrain();
        ((BrainContext)(Object)brain).guogaology$setTargetWorld(world);
        if (concealed(memory(brain, MemoryModuleType.ATTACK_TARGET))) {
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            mob.getNavigation().stop();
        }
        if (concealed(memory(brain, MemoryModuleType.ROAR_TARGET))) brain.eraseMemory(MemoryModuleType.ROAR_TARGET);
        if (concealed(memory(brain, MemoryModuleType.HURT_BY_ENTITY))) brain.eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
        var damage = memory(brain, MemoryModuleType.HURT_BY);
        if (damage != null && concealed(damage.getEntity())) brain.eraseMemory(MemoryModuleType.HURT_BY);
        if (concealed(world, memory(brain, MemoryModuleType.ANGRY_AT))) brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        if (mob instanceof NeutralMob neutral) {
            var anger = neutral.getPersistentAngerTarget();
            if (anger != null && concealed(world, anger.getUUID())) {
                neutral.setPersistentAngerTarget(null);
                neutral.setPersistentAngerEndTime(0);
            }
        }
        if (mob instanceof Warden warden) {
            ((WardenSuspects)(Object)warden.getAngerManagement()).guogaology$forgetSuspects(world);
        }
        if (mob instanceof WitherBoss wither) {
            for (int head = 0; head < 3; head++) {
                int id = wither.getAlternativeTarget(head);
                if (id != 0 && concealed(world.getEntity(id))) wither.setAlternativeTarget(head, 0);
            }
        }
    }
}
