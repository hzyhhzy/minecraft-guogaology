package dev.guogaology.mixin;

import dev.guogaology.mining.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;

/** Ordinary wear never needs a deep copy. Both player entry points converge at the
 * final shrink. For a non-player, only the outer slot call knows the drop location. */
@Mixin(ItemStack.class)
public abstract class EquipmentBreakMixin {
    @WrapOperation(method="applyDamage", at=@At(value="INVOKE", target="Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void guogaology$playerBreak(ItemStack stack, int amount, Operation<Void> shrink,
                                         @Local(argsOnly=true) ServerPlayer player) {
        if (player == null || !MiningContent.GEAR.containsKey(stack.getItem())) {
            shrink.call(stack, amount);
            return;
        }
        int count=stack.getCount();
        var cores=GearData.cores(stack);
        shrink.call(stack, amount);
        if (stack.getCount()<count) guogaology$dropCores(player, cores);
    }

    @WrapMethod(method="hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V")
    private void guogaology$nonPlayerBreak(int amount, LivingEntity owner, EquipmentSlot slot, Operation<Void> original) {
        var stack=(ItemStack)(Object)this;
        if (owner instanceof ServerPlayer || !MiningContent.GEAR.containsKey(stack.getItem())) {
            original.call(amount,owner,slot);
            return;
        }
        int count=stack.getCount();
        var cores=stack.getOrDefault(MiningContent.CORES,List.<ItemStack>of());
        original.call(amount,owner,slot);
        if (stack.getCount()<count) guogaology$dropCores(owner,cores);
    }

    @Unique
    private static void guogaology$dropCores(LivingEntity owner,List<ItemStack> cores) {
        if (!(owner.level() instanceof ServerLevel world)) return;
        for (var core:cores) if (!core.isEmpty()) {
            var drop=new ItemEntity(world,owner.getX(),owner.getY()+.5,owner.getZ(),core.copy());
            drop.setDefaultPickUpDelay();
            world.addFreshEntity(drop);
        }
    }
}
