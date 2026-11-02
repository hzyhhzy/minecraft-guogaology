package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.WardenEntity;

@Mixin(WardenEntity.class)
abstract class AbsenceWardenMixin {
    @Inject(method = "isValidTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreSuspect(Entity candidate, CallbackInfoReturnable<Boolean> result) {
        if (OrdinaryTargeting.concealed(candidate)) result.setReturnValue(false);
    }

    @Inject(method = "updateAttackTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreDirectHit(LivingEntity candidate, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(candidate)) ci.cancel();
    }
}
