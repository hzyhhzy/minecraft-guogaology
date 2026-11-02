package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Brain.class)
abstract class AbsenceBrainMixin implements OrdinaryTargeting.BrainContext {
    @Unique private ServerWorld guogaology$targetWorld;

    @Override
    public void guogaology$setTargetWorld(ServerWorld world) {
        guogaology$targetWorld = world;
    }

    @Unique
    private boolean guogaology$hostileMemory(MemoryModuleType<?> type, Object value) {
        if (guogaology$targetWorld == null) return false;
        if (type == MemoryModuleType.ANGRY_AT && value instanceof UUID id)
            return OrdinaryTargeting.concealed(guogaology$targetWorld, id);
        if (type == MemoryModuleType.HURT_BY && value instanceof DamageSource damage)
            return OrdinaryTargeting.concealed(damage.getAttacker());
        return (type == MemoryModuleType.ATTACK_TARGET || type == MemoryModuleType.ROAR_TARGET || type == MemoryModuleType.HURT_BY_ENTITY)
                && value instanceof Entity entity && OrdinaryTargeting.concealed(entity);
    }

    @Inject(method = "remember(Lnet/minecraft/entity/ai/brain/MemoryModuleType;Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectTarget(MemoryModuleType<?> type, Object value, CallbackInfo ci) {
        if (guogaology$hostileMemory(type, value)) ci.cancel();
    }

    @Inject(method = "remember(Lnet/minecraft/entity/ai/brain/MemoryModuleType;Ljava/util/Optional;)V", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectOptionalTarget(MemoryModuleType<?> type, Optional<?> value, CallbackInfo ci) {
        if (guogaology$hostileMemory(type, value.orElse(null))) ci.cancel();
    }

    @Inject(method = "remember(Lnet/minecraft/entity/ai/brain/MemoryModuleType;Ljava/lang/Object;J)V", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectTimedTarget(MemoryModuleType<?> type, Object value, long expiry, CallbackInfo ci) {
        if (guogaology$hostileMemory(type, value)) ci.cancel();
    }
}
