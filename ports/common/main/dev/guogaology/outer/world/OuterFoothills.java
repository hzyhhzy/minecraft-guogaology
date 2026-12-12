package dev.guogaology.outer.world;

import dev.guogaology.outer.GuogaologyMod;
import dev.guogaology.outer.registry.ModBlocks;
import dev.guogaology.world.ThemeRelief;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Small echoes of the Inner landscapes. Run before shafts, ores and trees.
 * Read just the local surface. Neighbouring biome samples come from the seed,
 * never from adjacent chunks, so a hill is independent of generation order. */
final class OuterFoothills {
    private OuterFoothills(){}

    private static ResourceKey<Biome> key(String name){
        return ResourceKey.create(Registries.BIOME,GuogaologyMod.id(name));
    }
    private static final ResourceKey<Biome> BMS=key("bms_mountains"),LOOM=key("laver_table_plains"),
            SHOCK=key("shocked_slump_land"),FIR=key("christmas_forest");
    private static int theme(Holder<Biome> biome){
        if(biome.is(BMS))return 0;
        if(biome.is(LOOM))return 4;
        if(biome.is(SHOCK))return 5;
        if(biome.is(FIR))return 6;
        if(biome.is(LhoChunkGenerator.UNDERWORLD_BIOME))return 8;
        return -1; // LHO void, its descent and any third-party biomes
    }

    interface Sample { Holder<Biome> biome(int quartX,int quartZ); }

    static void raise(long seed,ChunkAccess chunk,int maxY,LhoIslandField.ColumnTop surface,
                      LhoIslandField.ColumnSink<BlockState> sink,Sample sample){
        int x0=chunk.getPos().getMinBlockX(),z0=chunk.getPos().getMinBlockZ();
        int[] themes=new int[25];
        double[] h=new double[25];
        for(int j=0;j<5;j++)for(int i=0;i<5;i++){
            int x=x0+4*i,z=z0+4*j,p=j*5+i;
            themes[p]=theme(sample.biome(x>>2,z>>2));
            if(themes[p]>=0)h[p]=ThemeRelief.foothill(seed,themes[p],x,z);
        }
        var pos=new MutableBlockPos();
        for(int i=0;i<16;i++)for(int j=0;j<16;j++){
            int p=(i>>2)+5*(j>>2),x=x0+i,z=z0+j;
            if(themes[p]<0)continue;
            double u=(i&3)*.25,v=(j&3)*.25;
            int rise=(int)Math.round((h[p]*(1-u)+h[p+1]*u)*(1-v)+(h[p+5]*(1-u)+h[p+6]*u)*v);
            if(rise==0)continue;
            int y=surface.top(x,z);
            if(y<=64||y+rise>=maxY)continue;
            BlockState cap=chunk.getBlockState(pos.set(x,y,z));
            // Never repeat a structure, a fluid, a deposit or a planted feature.
            boolean soil=cap.is(Blocks.GRASS_BLOCK)||cap.is(Blocks.DIRT)||cap.is(Blocks.PODZOL);
            if(!soil&&!cap.is(ModBlocks.ORDINAL_STONE)&&!cap.is(ModBlocks.HELL_ORDINAL_STONE)
                    &&!cap.is(ModBlocks.COBBLED_ORDINAL_STONE)&&!cap.is(ModBlocks.ANDESITE_ORDINAL_STONE)
                    &&!cap.is(ModBlocks.DIORITE_ORDINAL_STONE)&&!cap.is(ModBlocks.GRANITE_ORDINAL_STONE)
                    &&!cap.is(ModBlocks.TUFF_ORDINAL_STONE)&&!cap.is(Blocks.SNOW_BLOCK))continue;
            BlockState base=cap.is(ModBlocks.HELL_ORDINAL_STONE)?cap:ModBlocks.ORDINAL_STONE.defaultBlockState();
            for(int dy=0;dy<rise;dy++)
                sink.set(x,y+dy,z,soil&&dy>=rise-3?Blocks.DIRT.defaultBlockState():base);
            sink.set(x,y+rise,z,cap);
        }
    }
}
