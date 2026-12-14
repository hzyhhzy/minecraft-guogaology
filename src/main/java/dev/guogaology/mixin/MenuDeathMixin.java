package dev.guogaology.mixin;

import dev.guogaology.lamp.LampShapingMenu;
import dev.guogaology.mining.EnhancementMenu;
import dev.guogaology.mining.ManuscriptMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
abstract class MenuDeathMixin {
    @Inject(method="onDeath", at=@At(value="INVOKE", target="Lnet/minecraft/server/network/ServerPlayerEntity;drop(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/damage/DamageSource;)V"))
    private void guogaology$settleMenuBeforeDrops(CallbackInfo ci) {
        var player = (ServerPlayerEntity)(Object)this;
        var menu = player.currentScreenHandler;
        if (!(menu instanceof EnhancementMenu || menu instanceof LampShapingMenu)) return;

        // 1.21.1 drops dead players' cursors even with keepInventory. Return the
        // only owned slots before vanilla decides whether to keep the inventory.
        var cursor = menu.getCursorStack();
        menu.setCursorStack(ItemStack.EMPTY);
        if (!cursor.isEmpty()) player.getInventory().offerOrDrop(cursor);
        if (!(menu instanceof ManuscriptMenu)) {
            var slot = menu.getSlot(menu instanceof EnhancementMenu ? EnhancementMenu.GEAR : LampShapingMenu.INPUT);
            if (slot.hasStack()) player.getInventory().offerOrDrop(slot.takeStack(slot.getStack().getCount()));
        }
        player.onHandledScreenClosed();
    }
}
