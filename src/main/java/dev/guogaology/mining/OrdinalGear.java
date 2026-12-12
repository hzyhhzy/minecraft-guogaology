package dev.guogaology.mining;

import net.minecraft.item.*;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.entity.*;
import net.minecraft.world.World;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class OrdinalGear extends Item {
    public final int tier,kind;
    public OrdinalGear(Settings properties,int tier,int kind){super(properties);this.tier=tier;this.kind=kind;}
    @Override public void inventoryTick(ItemStack s,World world,Entity entity,int slot,boolean selected){if(!world.isClient&&(s.getOrDefault(MiningContent.RULES,0)!=EquipmentRules.REVISION||s.getOrDefault(MiningContent.DEEP,false)!=ManuscriptEffects.deep(world))){s.set(MiningContent.DEEP,ManuscriptEffects.deep(world));GearData.refresh(s);}}
    @Override public boolean canMine(BlockState state, World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player) {
        return kind != 1 || Items.IRON_SWORD.canMine(state, world, pos, player);
    }
    @Override public float getMiningSpeed(ItemStack stack,BlockState state) {
        return kind == 0 && GearData.minesWithPick(stack,state)
                ? (float)GearData.miningSpeed(stack) : super.getMiningSpeed(stack,state);
    }
    @Override public boolean isCorrectForDrops(ItemStack stack,BlockState state) {
        if (kind != 0) return super.isCorrectForDrops(stack,state);
        if(!GearData.minesWithPick(stack,state))return false;
        var incorrect=switch(EquipmentRules.harvestLevel(tier,GearData.digit(stack))){case 0->BlockTags.INCORRECT_FOR_STONE_TOOL;case 1->BlockTags.INCORRECT_FOR_IRON_TOOL;case 2->BlockTags.INCORRECT_FOR_DIAMOND_TOOL;default->BlockTags.INCORRECT_FOR_NETHERITE_TOOL;};
        return !state.isIn(incorrect);
    }
    @Override public boolean postMine(ItemStack stack,World world,BlockState state,BlockPos pos,LivingEntity owner) {
        if (kind != 0) return super.postMine(stack,world,state,pos,owner);
        if (!world.isClient && state.getHardness(world,pos) != 0) stack.damage(1,owner,EquipmentSlot.MAINHAND);
        return true;
    }
    @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){if(kind==1){MiningEffects.burst(stack,target,attacker);MiningEffects.control(stack,target,attacker);}stack.damage(kind==1?1:2,attacker,EquipmentSlot.MAINHAND);return true;}
    @Override public int getEnchantability(){return 15;}
    @Override public boolean canRepair(ItemStack gear,ItemStack ingredient){return tier>0&&ingredient.isOf(MiningContent.MATERIALS[tier-1]);}
    @Override public void appendTooltip(ItemStack s,TooltipContext context,java.util.List<Text> out,TooltipType flag){
        EquipmentTooltips.append(s,tier,kind,out::add);
    }
}
