package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.ai.brain.Brain;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;

@Mixin(LivingEntity.class)
abstract class AbsenceCombatMixin {
    @Shadow protected Brain<?> brain;

    @Inject(method = {"<init>", "readCustomDataFromNbt"}, at = @At("RETURN"))
    private void guogaology$bindTargetWorld(CallbackInfo ci) {
        if ((Object)this instanceof MobEntity mob && mob.getWorld() instanceof ServerWorld world)
            ((OrdinaryTargeting.BrainContext)(Object)brain).guogaology$setTargetWorld(world);
    }

    @Inject(method = "canTarget(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectAttackTarget(LivingEntity candidate, CallbackInfoReturnable<Boolean> result) {
        if ((Object)this instanceof MobEntity && OrdinaryTargeting.concealed(candidate)) result.setReturnValue(false);
    }

    @Inject(method = "setAttacker", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreRetaliation(LivingEntity attacker, CallbackInfo ci) {
        if ((Object)this instanceof MobEntity && OrdinaryTargeting.concealed(attacker)) ci.cancel();
    }
}
