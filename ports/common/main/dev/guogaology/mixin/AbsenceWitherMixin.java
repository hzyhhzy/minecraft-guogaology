package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherBoss.class)
abstract class AbsenceWitherMixin {
    @Inject(method = "setAlternativeTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$skipHeadTarget(int head, int id, CallbackInfo ci) {
        var wither = (WitherBoss)(Object)this;
        if (id != 0 && wither.level() instanceof ServerLevel world && OrdinaryTargeting.concealed(world.getEntity(id))) ci.cancel();
    }
}
