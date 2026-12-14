package dev.guogaology.mixin;

import dev.guogaology.lamp.LampShapingMenu;
import dev.guogaology.mining.EnhancementMenu;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class MenuDeathMixin {
    // After death prevention, but before vanilla clears inventory. A later close can
    // return the cursor and real inputs to an old player that is about to be discarded.
    @Inject(method="die", at=@At(value="INVOKE", target="Lnet/minecraft/server/level/ServerPlayer;dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V"))
    private void guogaology$settleMenuBeforeDrops(CallbackInfo ci) {
        var player = (ServerPlayer)(Object)this;
        if (player.containerMenu instanceof EnhancementMenu || player.containerMenu instanceof LampShapingMenu) {
            // Includes ManuscriptMenu and the pattern editor. Their normal removed()
            // handlers already distinguish owned inputs from mirrors and previews.
            player.doCloseContainer();
        }
    }
}
