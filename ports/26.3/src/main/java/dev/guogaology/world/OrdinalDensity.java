package dev.guogaology.world;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.guogaology.GuogaologyMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.*;
/** 26.3 compiles density expressions to volume samplers. Geometry stays in the shared field. */
public record OrdinalDensity(boolean underworld,boolean regions) implements DensityFunction {
    public static final MapCodec<OrdinalDensity> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Codec.BOOL.optionalFieldOf("underworld",false).forGetter(OrdinalDensity::underworld),
        Codec.BOOL.optionalFieldOf("regions",false).forGetter(OrdinalDensity::regions)).apply(i,OrdinalDensity::new));
    public static void initialize(){Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE,GuogaologyMod.id("terrain"),CODEC);}
    @Override public MapCodec<OrdinalDensity> codec(){return CODEC;}
    @Override public Interval range(){return regions?Interval.of(0,BiomeRegions.FRONTIER):Interval.of(-64,64);}
    @Override public int domainAxes(){return regions&&!underworld?AXIS_X|AXIS_Z:ALL_AXES;}
    @Override public DensityFunction rewriteChildren(DfRewriteRule rule){return this;}
    @Override public DensitySampler compileSampler(CompileContext context){
        long seed=ProceduralTerrain.seed(context.createRandom(ProceduralTerrain.SEED_KEY).forkPositional());
        var field=new TerrainField.Sampler(seed,underworld,regions);
        return new DensitySampler(){
            @Override public float sampleValue(SamplerContext context,int x,int y,int z){
                return (float)field.sample(x,y,z);
            }
            @Override public void sampleVolume(SamplerContext context,DensityBuffer output,DensityVolume volume){DensitySampler.sampleVolumeNaive(context,output,volume,this);}
        };
    }
}
