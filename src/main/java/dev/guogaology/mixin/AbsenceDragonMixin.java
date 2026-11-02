package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.AbstractPhase;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.phase.StrafePlayerPhase;

@Mixin(StrafePlayerPhase.class)
abstract class AbsenceDragonMixin extends AbstractPhase {
    protected AbsenceDragonMixin(EnderDragonEntity dragon) { super(dragon); }

    @Shadow private LivingEntity target;

    @Inject(method = "setTargetEntity", at = @At("HEAD"), cancellable = true)
    private void guogaology$skipStrafe(LivingEntity candidate, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(candidate)) ci.cancel();
    }

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private void guogaology$forgetStrafe(CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(target)) {
            target = null;
            dragon.getPhaseManager().setPhase(PhaseType.HOLDING_PATTERN);
            ci.cancel();
        }
    }
}
