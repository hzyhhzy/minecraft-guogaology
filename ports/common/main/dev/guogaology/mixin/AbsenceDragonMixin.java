package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase;

@Mixin(DragonStrafePlayerPhase.class)
abstract class AbsenceDragonMixin extends AbstractDragonPhaseInstance {
    protected AbsenceDragonMixin(EnderDragon dragon) { super(dragon); }

    @Shadow private LivingEntity attackTarget;

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$skipStrafe(LivingEntity candidate, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(candidate)) ci.cancel();
    }

    @Inject(method = "doServerTick", at = @At("HEAD"), cancellable = true)
    private void guogaology$forgetStrafe(CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(attackTarget)) {
            attackTarget = null;
            dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            ci.cancel();
        }
    }
}
