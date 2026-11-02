package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.world.ServerWorld;
import java.util.UUID;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PolarBearEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;

@Mixin({BeeEntity.class, IronGolemEntity.class, PolarBearEntity.class, WolfEntity.class, EndermanEntity.class, ZombifiedPiglinEntity.class})
abstract class AbsenceNeutralAngerMixin {
    @Inject(method = "setAngryAt", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreAnger(UUID candidate, CallbackInfo ci) {
        var mob = (MobEntity)(Object)this;
        if (candidate != null && mob.getWorld() instanceof ServerWorld world && OrdinaryTargeting.concealed(world, candidate)) ci.cancel();
    }
}
