package dev.guogaology.world;

import dev.guogaology.GuogaologyMod;
import net.minecraft.world.gen.noise.NoiseConfig;

/** Main landforms are evaluated by Minecraft's NOISE stage, before surface or features. */
public final class ProceduralTerrain {
    private ProceduralTerrain() {}
    // Sampling vanilla noise at the origin is not a seed: 26.3 changed both the
    // noise function and its precision. Use the same named 64-bit stream everywhere.
    private static final net.minecraft.util.Identifier SEED_KEY=GuogaologyMod.id("world_seed");
    public static long seed(NoiseConfig config) {
        return config.getOrCreateRandomDeriver(SEED_KEY).split(0,0,0).nextLong();
    }
    public static Column column(long seed,int x,int z,boolean underworld) { return new Column(seed,x,z,underworld); }
    public static final class Column extends TerrainField.Column {
        Column(long seed,int x,int z,boolean underworld) { super(seed,x,z,underworld); }
    }
}
