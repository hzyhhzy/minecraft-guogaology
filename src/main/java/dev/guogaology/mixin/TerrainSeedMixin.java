package dev.guogaology.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.guogaology.GuogaologyBlocks;
import dev.guogaology.world.OrdinalDensity;
import dev.guogaology.world.ProceduralTerrain;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.noise.NoiseRouter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Before 26.3 the density visitor has no random context. Bind only our two routers,
 * without retaining the server, mutating the registry template or using a global seed. */
@Mixin(NoiseConfig.class)
public abstract class TerrainSeedMixin {
    @ModifyExpressionValue(method="<init>",at=@At(value="INVOKE",
            target="Lnet/minecraft/world/gen/chunk/ChunkGeneratorSettings;noiseRouter()Lnet/minecraft/world/gen/noise/NoiseRouter;"))
    private NoiseRouter guogaology$bindSeed(NoiseRouter router,@Local(argsOnly=true) ChunkGeneratorSettings settings){
        var block=settings.defaultBlock().getBlock();
        if(block!=GuogaologyBlocks.ORDINAL_STONE&&block!=GuogaologyBlocks.ROOTBOUND_STONE)return router;
        long seed=ProceduralTerrain.seed((NoiseConfig)(Object)this);
        return router.apply(d->d instanceof OrdinalDensity terrain?terrain.bind(seed):d);
    }
}
