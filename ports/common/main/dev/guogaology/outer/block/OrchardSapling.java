package dev.guogaology.outer.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/** Vanilla survival, shapes, growth stages, bonemeal and obstacle handling. */
public final class OrchardSapling extends SaplingBlock {
    public OrchardSapling(TreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        // Old saves could contain suspended saplings. Never grow a tree in mid-air.
        if (!state.canSurvive(level, pos)) return;
        if (state.getValue(STAGE) != 0) {
            // The canopy and the native grower's nearby flower check must fit in loaded chunks.
            for (int dx = -4; dx <= 4; dx += 8)
                for (int dz = -4; dz <= 4; dz += 8)
                    if (!level.hasChunkAt(pos.offset(dx, 0, dz))) return;
        }
        super.advanceTree(level, pos, state, random);
    }
}
