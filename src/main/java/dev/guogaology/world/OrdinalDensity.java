package dev.guogaology.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.guogaology.GuogaologyMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

/** The router template is immutable. The owning world binds its own sampler before use. */
public final class OrdinalDensity implements DensityFunction {
    public static final MapCodec<OrdinalDensity> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
            Codec.BOOL.optionalFieldOf("underworld",false).forGetter(v->v.underworld),
            Codec.BOOL.optionalFieldOf("regions",false).forGetter(v->v.regions)).apply(i,OrdinalDensity::new));
    private final boolean underworld,regions;
    private final TerrainField.Sampler sampler;
    private OrdinalDensity(boolean underworld,boolean regions){this(underworld,regions,null);}
    private OrdinalDensity(boolean underworld,boolean regions,TerrainField.Sampler sampler){
        this.underworld=underworld;this.regions=regions;this.sampler=sampler;
    }
    public OrdinalDensity bind(long seed){
        return new OrdinalDensity(underworld,regions,new TerrainField.Sampler(seed,underworld,regions));
    }
    public static void initialize() { Registry.register(Registries.DENSITY_FUNCTION_TYPE,GuogaologyMod.id("terrain"),CODEC); }
    @Override public double sample(NoisePos pos) {
        if(sampler==null)throw new IllegalStateException("Unbound Guogaology terrain sampler");
        return sampler.sample(pos.blockX(),pos.blockY(),pos.blockZ());
    }
    @Override public void fill(double[] values,EachApplier applier) { applier.fill(values,this); }
    @Override public DensityFunction apply(DensityFunctionVisitor visitor) { return visitor.apply(this); }
    @Override public double minValue() { return regions?0:-64; }
    @Override public double maxValue() { return regions?BiomeRegions.FRONTIER:64; }
    @Override public CodecHolder<? extends DensityFunction> getCodecHolder() { return CodecHolder.of(CODEC); }
}
