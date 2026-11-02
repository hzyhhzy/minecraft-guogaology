package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;

@Mixin(MobEntity.class)
abstract class AbsenceMobTargetMixin {
    @Shadow private LivingEntity target;

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectTarget(LivingEntity candidate, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(candidate)) ci.cancel();
    }

    @Inject(method = "tickNewAi", at = @At("HEAD"))
    private void guogaology$forgetTarget(CallbackInfo ci) {
        var mob = (MobEntity)(Object)this;
        if (mob.getWorld() instanceof ServerWorld world) OrdinaryTargeting.forgetProtectedTargets(mob, target, world);
    }
}
