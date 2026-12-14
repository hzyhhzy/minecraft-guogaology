package dev.guogaology.client.compat.rrv;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** RRV on 26.3 passes a guaranteed layer count to a percentage formatter.
 * Limit the conversion to its display path, never the shared integer resolver
 * (also used for fuel), server recipes or actual composter behaviour. */
@Pseudo
@Mixin(targets = "cc.cassian.rrv.common.builtin.composting.CompostingClientRecipe", remap = false)
abstract class RrvCompostDisplayMixin {
    @ModifyArg(method = "<init>(Lnet/minecraft/world/item/ItemStack;F)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(F)I"), index = 0, require = 0)
    private float guogaology$guaranteedLayer(float percent, @Local(argsOnly = true) ItemStack stack) {
        if (percent != 1f) return percent;
        var compost = stack.get(DataComponents.COMPOSTABLE);
        if (compost == null) return percent;
        var layers = compost.layers();
        if (layers instanceof ResolvableInt.Constant value && value.value() == 1) return 100f;
        if (layers instanceof ResolvableInt.Reference ref &&
                ref.key().identifier().equals(Identifier.withDefaultNamespace("compostable/always_add_one"))) return 100f;
        return percent;
    }
}
