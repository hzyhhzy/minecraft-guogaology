package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;

@Mixin(Warden.class)
abstract class AbsenceWardenMixin {
    @Inject(method = "canTargetEntity", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreSuspect(Entity candidate, CallbackInfoReturnable<Boolean> result) {
        if (OrdinaryTargeting.concealed(candidate)) result.setReturnValue(false);
    }

    @Inject(method = "setAttackTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreDirectHit(LivingEntity candidate, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(candidate)) ci.cancel();
    }
}
