package dev.guogaology.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** A harvested decoration carries the same appearance through inventories, saves and placement. */
public class StatefulDecorBlock extends Block {
    public StatefulDecorBlock(Properties settings) { super(settings); }
    protected BlockState portableState(BlockState state,BlockPos pos) { return state; }
    /** Player edits emit one vibration. Passive model refreshes and generation stay silent. */
    protected static void changeByPlayer(net.minecraft.world.level.Level world, BlockPos pos, BlockState next,
                                         net.minecraft.world.entity.player.Player player, int flags) {
        if(!world.isClientSide() && world.setBlock(pos,next,flags))
            world.gameEvent(player,net.minecraft.world.level.gameevent.GameEvent.BLOCK_CHANGE,pos);
    }

    private static BlockItemStateProperties appearance(BlockState state) {
        var component=BlockItemStateProperties.EMPTY;
        for(var property:state.getProperties()) component=component.with(property,state);
        return component;
    }
    /** Loot tables and recipes already return an unpatched stack for the base variant. */
    public static ItemStack copyAppearance(ItemStack stack,BlockState state) {
        if(state==state.getBlock().defaultBlockState()) stack.remove(DataComponents.BLOCK_STATE);
        else stack.set(DataComponents.BLOCK_STATE,appearance(state));
        return stack;
    }
    /** Only accept exact legacy encodings. Preserve extra properties supplied by other mods. */
    public static void normalizeLegacyItem(ItemStack stack) {
        var saved=stack.get(DataComponents.BLOCK_STATE);
        if(saved==null||!(stack.getItem() instanceof BlockItem item))return;
        var block=item.getBlock();
        if(block instanceof StatefulDecorBlock && saved.equals(appearance(block.defaultBlockState()))) {
            stack.remove(DataComponents.BLOCK_STATE);
        } else if(block instanceof AnchoredBlock) {
            var flags=saved.properties();
            if(flags.size()==3 && "true".equals(flags.get("stable")) && "true".equals(flags.get("player_placed"))
                    && ("true".equals(flags.get("anchored"))||"false".equals(flags.get("anchored"))))
                stack.remove(DataComponents.BLOCK_STATE);
        }
    }

    @Override public ItemStack getCloneItemStack(LevelReader world,BlockPos pos,BlockState state,boolean includeData) {
        return copyAppearance(new ItemStack(this),portableState(state,pos));
    }
    @Override protected List<ItemStack> getDrops(BlockState state,LootParams.Builder builder) {
        var drops=super.getDrops(state,builder);
        var origin=builder.getOptionalParameter(LootContextParams.ORIGIN);
        var portable=portableState(state,origin==null?BlockPos.ZERO:BlockPos.containing(origin));
        for(var stack:drops) if(stack.is(asItem())) copyAppearance(stack,portable);
        return drops;
    }
}
