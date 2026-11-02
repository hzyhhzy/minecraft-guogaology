package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.AbstractPiglinEntity;

@Mixin(PiglinBrain.class)
abstract class AbsencePiglinMixin {
    // Use the same exclusion as gold armor so another visible player can still be selected.
    @Inject(method = "wearsGoldArmor", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreUnarmoredPlayer(LivingEntity candidate, CallbackInfoReturnable<Boolean> result) {
        if (OrdinaryTargeting.grade(candidate) >= 2) result.setReturnValue(true);
    }

    @Inject(method = "onGuardedBlockInteracted", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreGuardedBlock(PlayerEntity player, boolean needsSight, CallbackInfo ci) {
        if (OrdinaryTargeting.grade(player) >= 2) ci.cancel();
    }

    @Inject(method = "tryRevenge", at = @At("HEAD"), cancellable = true)
    private static void guogaology$ignoreGroupRetaliation(AbstractPiglinEntity mob, LivingEntity attacker, CallbackInfo ci) {
        if (OrdinaryTargeting.concealed(attacker)) ci.cancel();
    }
}
