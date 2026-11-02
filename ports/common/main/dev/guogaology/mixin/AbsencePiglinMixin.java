package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;

@Mixin(PiglinAi.class)
abstract class AbsencePiglinMixin {
    // Use the same exclusion as gold armor so another visible player can still be selected.
    @Inject(method = "isWearingSafeArmor", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreUnarmoredPlayer(LivingEntity candidate, CallbackInfoReturnable<Boolean> result) {
        if (OrdinaryTargeting.grade(candidate) >= 2) result.setReturnValue(true);
    }

    @Inject(method = "angerNearbyPiglins", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreGuardedBlock(ServerLevel world, Player player, boolean needsSight, CallbackInfo ci) {
        if (OrdinaryTargeting.grade(player) >= 2) ci.cancel();
    }

    @Inject(method = "maybeRetaliate", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreGroupRetaliation(ServerLevel world, AbstractPiglin mob, LivingEntity attacker, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(attacker)) ci.cancel();
    }
}
