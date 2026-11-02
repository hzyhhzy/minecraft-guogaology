package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

@Mixin(LivingEntity.class)
abstract class AbsenceCombatMixin {
    @Shadow protected Brain<?> brain;

    @Inject(method = {"<init>", "readAdditionalSaveData"}, at = @At("RETURN"))
    private void guogaology$bindTargetWorld(CallbackInfo ci) {
        if ((Object)this instanceof Mob mob && mob.level() instanceof ServerLevel world)
            ((OrdinaryTargeting.BrainContext)(Object)brain).guogaology$setTargetWorld(world);
    }

    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectAttackTarget(LivingEntity candidate, CallbackInfoReturnable<Boolean> result) {
        if ((Object)this instanceof Mob && OrdinaryTargeting.concealed(candidate)) result.setReturnValue(false);
    }

    @Inject(method = "setLastHurtByMob", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreRetaliation(LivingEntity attacker, CallbackInfo ci) {
        if ((Object)this instanceof Mob && OrdinaryTargeting.concealed(attacker)) ci.cancel();
    }
}
