package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.boss.WitherEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherEntity.class)
abstract class AbsenceWitherMixin {
    @Inject(method = "setTrackedEntityId", at = @At("HEAD"), cancellable = true)
    private void guogaology$skipHeadTarget(int head, int id, CallbackInfo ci) {
        var wither = (WitherEntity)(Object)this;
        if (id != 0 && wither.getWorld() instanceof ServerWorld world && OrdinaryTargeting.concealed(world.getEntityById(id))) ci.cancel();
    }
}
