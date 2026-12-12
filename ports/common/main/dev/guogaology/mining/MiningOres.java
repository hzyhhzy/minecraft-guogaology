package dev.guogaology.mining;

import dev.guogaology.GuogaologyBlocks;
import dev.guogaology.world.TerrainSamples;
import dev.guogaology.world.CaveSurfaces;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class MiningOres {
    public static void generate(WorldGenLevel world,ChunkAccess chunk,long seed,boolean under){
        var cp=chunk.getPos();
        var field=new TerrainSamples(seed,under);
        CaveSurfaces.restore(chunk,field,under);
        if(under)return;
        var pos=new BlockPos.MutableBlockPos();
        // Read palette-local coordinates directly. Keep native chunk bookkeeping for actual changes.
        var sections=chunk.getSections();
        for(int i=0;i<sections.length;i++){
            int y0=chunk.getMinY()+16*i;
            var section=sections[i];
            if(y0< -64||y0>=320||section.hasOnlyAir()||!section.maybeHas(state->state.is(GuogaologyBlocks.ORDINAL_STONE)))continue;
            for(int dy=0;dy<16;dy++)for(int dz=0;dz<16;dz++)for(int dx=0;dx<16;dx++){
                var current=section.getBlockState(dx,dy,dz);
                if(!current.is(GuogaologyBlocks.ORDINAL_STONE))continue;
                int x=cp.x*16+dx,y=y0+dy,z=cp.z*16+dz;
                var next=dev.guogaology.block.NumberStoneBlock.natural(x,y,z);
                if(current!=next)chunk.setBlockState(pos.set(x,y,z),next,0);
            }
        }
    }
}
