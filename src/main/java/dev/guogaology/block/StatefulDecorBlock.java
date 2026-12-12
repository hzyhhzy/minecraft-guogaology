package dev.guogaology.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BlockStateComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import java.util.List;

/** A harvested decoration carries the same appearance through inventories, saves and placement. */
public class StatefulDecorBlock extends Block {
    public StatefulDecorBlock(Settings settings) { super(settings); }
    protected BlockState portableState(BlockState state,BlockPos pos) { return state; }
    /** Player edits emit one vibration. Passive model refreshes and generation stay silent. */
    protected static void changeByPlayer(net.minecraft.world.World world, BlockPos pos, BlockState next,
                                         net.minecraft.entity.player.PlayerEntity player, int flags) {
        if(!world.isClient && world.setBlockState(pos,next,flags))
            world.emitGameEvent(player,net.minecraft.world.event.GameEvent.BLOCK_CHANGE,pos);
    }

    private static BlockStateComponent appearance(BlockState state) {
        var component=BlockStateComponent.DEFAULT;
        for(var property:state.getProperties()) component=component.with(property,state);
        return component;
    }
    /** Loot tables and recipes already return an unpatched stack for the base variant. */
    public static ItemStack copyAppearance(ItemStack stack,BlockState state) {
        if(state==state.getBlock().getDefaultState()) stack.remove(DataComponentTypes.BLOCK_STATE);
        else stack.set(DataComponentTypes.BLOCK_STATE,appearance(state));
        return stack;
    }
    /** Only accept exact legacy encodings. Preserve extra properties supplied by other mods. */
    public static void normalizeLegacyItem(ItemStack stack) {
        var saved=stack.get(DataComponentTypes.BLOCK_STATE);
        if(saved==null||!(stack.getItem() instanceof BlockItem item))return;
        var block=item.getBlock();
        if(block instanceof StatefulDecorBlock && saved.equals(appearance(block.getDefaultState()))) {
            stack.remove(DataComponentTypes.BLOCK_STATE);
        } else if(block instanceof AnchoredBlock) {
            var flags=saved.properties();
            if(flags.size()==3 && "true".equals(flags.get("stable")) && "true".equals(flags.get("player_placed"))
                    && ("true".equals(flags.get("anchored"))||"false".equals(flags.get("anchored"))))
                stack.remove(DataComponentTypes.BLOCK_STATE);
        }
    }

    @Override public ItemStack getPickStack(WorldView world,BlockPos pos,BlockState state) {
        return copyAppearance(new ItemStack(this),portableState(state,pos));
    }
    @Override protected List<ItemStack> getDroppedStacks(BlockState state,LootContextParameterSet.Builder builder) {
        var drops=super.getDroppedStacks(state,builder);
        var origin=builder.getOptional(LootContextParameters.ORIGIN);
        var portable=portableState(state,origin==null?BlockPos.ORIGIN:BlockPos.ofFloored(origin));
        for(var stack:drops) if(stack.isOf(asItem())) copyAppearance(stack,portable);
        return drops;
    }
}
