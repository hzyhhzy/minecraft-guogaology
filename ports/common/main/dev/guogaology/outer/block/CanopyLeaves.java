package dev.guogaology.outer.block;

import net.minecraft.world.level.block.TintedParticleLeavesBlock;

/** Existing crowns and decorative blocks predate leaf state properties.
 * Only live trees opt in to decay, via the foliage provider in their feature. */
public final class CanopyLeaves extends TintedParticleLeavesBlock {
    public CanopyLeaves(Properties properties) {
        super(0.01f, properties);
        registerDefaultState(defaultBlockState().setValue(PERSISTENT, true));
    }
}
