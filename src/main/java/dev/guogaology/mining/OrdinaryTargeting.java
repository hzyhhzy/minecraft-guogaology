package dev.guogaology.mining;

import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class OrdinaryTargeting {
    private static final ThreadLocal<MobEntity> SCAN = new ThreadLocal<>();

    public interface BrainContext {
        void guogaology$setTargetWorld(ServerWorld world);
    }

    public interface WardenSuspects {
        void guogaology$forgetSuspects(ServerWorld world);
    }

    private OrdinaryTargeting() {}

    public static MobEntity enter(MobEntity mob) {
        var previous = SCAN.get();
        SCAN.set(mob);
        return previous;
    }

    public static void leave(MobEntity previous) {
        if (previous == null) SCAN.remove();
        else SCAN.set(previous);
    }

    public static int grade(Entity candidate) {
        if (!(candidate instanceof PlayerEntity player)) return 0;
        var book = ManuscriptEffects.held(player);
        return book.isEmpty() ? 0 : ManuscriptEffects.level(book, 3);
    }

    public static boolean concealed(Entity candidate) {
        return grade(candidate) >= 3;
    }

    public static boolean concealed(ServerWorld world, UUID id) {
        return id != null && concealed(world.getServer().getPlayerManager().getPlayer(id));
    }

    public static boolean blocked(LivingEntity source, LivingEntity candidate, double range, boolean combat) {
        if (!(source instanceof MobEntity mob) || !(candidate instanceof PlayerEntity)) return false;
        int grade = grade(candidate);
        if (combat && grade >= 3) return true;
        if (combat && grade == 2 && mob instanceof PhantomEntity && mob.getTarget() != candidate) return true;
        if (SCAN.get() != mob || !(mob instanceof Monster) || mob instanceof Angerable) return false;
        if (grade >= 2) return true;
        return grade == 1 && range > 0 && mob.squaredDistanceTo(candidate) > range * range * 0.09;
    }

    public static boolean revengeBlocked(MobEntity mob) {
        return concealed(mob.getAttacker());
    }

    // Unregistered memory types return null, registered empty slots return Optional.empty().
    private static <T> T memory(Brain<?> brain, MemoryModuleType<T> type) {
        var value = brain.getOptionalMemory(type);
        return value == null ? null : value.orElse(null);
    }

    public static void forgetProtectedTargets(MobEntity mob, LivingEntity rawTarget, ServerWorld world) {
        if (concealed(rawTarget)) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        if (concealed(mob.getAttacker())) mob.setAttacker(null);
        var brain = mob.getBrain();
        ((BrainContext)(Object)brain).guogaology$setTargetWorld(world);
        if (concealed(memory(brain, MemoryModuleType.ATTACK_TARGET))) {
            brain.forget(MemoryModuleType.ATTACK_TARGET);
            brain.forget(MemoryModuleType.WALK_TARGET);
            mob.getNavigation().stop();
        }
        if (concealed(memory(brain, MemoryModuleType.ROAR_TARGET))) brain.forget(MemoryModuleType.ROAR_TARGET);
        if (concealed(memory(brain, MemoryModuleType.HURT_BY_ENTITY))) brain.forget(MemoryModuleType.HURT_BY_ENTITY);
        var damage = memory(brain, MemoryModuleType.HURT_BY);
        if (damage != null && concealed(damage.getAttacker())) brain.forget(MemoryModuleType.HURT_BY);
        if (concealed(world, memory(brain, MemoryModuleType.ANGRY_AT))) brain.forget(MemoryModuleType.ANGRY_AT);
        if (mob instanceof Angerable neutral) {
            var anger = neutral.getAngryAt();
            if (anger != null && concealed(world, anger)) {
                neutral.setAngryAt(null);
                neutral.setAngerTime(0);
            }
        }
        if (mob instanceof WardenEntity warden) {
            ((WardenSuspects)(Object)warden.getAngerManager()).guogaology$forgetSuspects(world);
        }
        if (mob instanceof WitherEntity wither) {
            for (int head = 0; head < 3; head++) {
                int id = wither.getTrackedEntityId(head);
                if (id != 0 && concealed(world.getEntityById(id))) wither.setTrackedEntityId(head, 0);
            }
        }
    }
}
