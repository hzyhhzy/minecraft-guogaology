package dev.guogaology.world;

import dev.guogaology.GuogaologyMod;
import net.minecraft.world.level.levelgen.RandomState;

/** Main landforms are evaluated by Minecraft's NOISE stage, before surface or features. */
public final class ProceduralTerrain {
    private ProceduralTerrain() {}
    // Sampling vanilla noise at the origin is not a seed: 26.3 changed both the
    // noise function and its precision. Use the same named 64-bit stream everywhere.
    static final net.minecraft.resources.Identifier SEED_KEY=GuogaologyMod.id("world_seed");
    public static long seed(RandomState config) { return seed(config.getOrCreateRandomFactory(SEED_KEY)); }
    static long seed(net.minecraft.world.level.levelgen.PositionalRandomFactory factory) {
        return factory.at(0,0,0).nextLong();
    }
    public static Column column(long seed,int x,int z,boolean underworld) { return new Column(seed,x,z,underworld); }
    public static final class Column extends TerrainField.Column {
        Column(long seed,int x,int z,boolean underworld) { super(seed,x,z,underworld); }
    }
}
