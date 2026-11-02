package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;

@Mixin({Bee.class, IronGolem.class, PolarBear.class, Wolf.class, EnderMan.class, ZombifiedPiglin.class})
abstract class AbsenceNeutralAngerMixin {
    @Inject(method = "setPersistentAngerTarget", at = @At("HEAD"), cancellable = true)
    private void guogaology$ignoreAnger(EntityReference<LivingEntity> candidate, CallbackInfo ci) {
        var mob = (Mob)(Object)this;
        if (candidate != null && mob.level() instanceof ServerLevel world && OrdinaryTargeting.concealed(world, candidate.getUUID())) ci.cancel();
    }
}
