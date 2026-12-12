package dev.guogaology.world;

import java.util.*;
import java.io.PrintWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import static dev.guogaology.world.SceneryDistribution.Form;
import static dev.guogaology.world.Regression.*;

/** A separate seed census would miss placement-time fluid vetoes in real FULL chunks. */
public final class Shoreline {
    static void bridges(ServerLevel world, Form f, PrintWriter out) {
        var pass=SceneryDistribution.passes(false).stream().filter(r->r.form()==f).findFirst().orElseThrow();
        long seed=ProceduralTerrain.seed(world.getChunkSource().randomState());
        int c=pass.cell(),reach=pass.reach(),seen=0,tested=0,missing=0,submerged=0,written=0;
        for(int k=0;k<70&&tested<3;k++)for(int i=-k;i<=k&&tested<3;i++)for(int j=-k;j<=k&&tested<3;j++) {
            if(Math.max(Math.abs(i),Math.abs(j))!=k)continue;
            var s=NaturalScenery.site(seed,c,i,j,false,SceneryDistribution.deepRoot(f));
            if(!pass.accepts(s.kind(),s.salt()))continue;
            var p=SceneryPlacement.resolve(s,pass);
            if(p==null)continue;
            if(f==Form.TABLE && (!NaturalScenery.tablePresent(p)||NaturalScenery.table(p).vertical()))continue;
            var expected=new HashMap<BlockPos,BlockState>();
            NaturalScenery.drawObject(new SceneryBrush(p.x()-reach,p.x()+reach,p.z()-reach,p.z()+reach,
                (x,y,z,state)->expected.put(new BlockPos(x,y,z),state)),p,f);
            if(expected.isEmpty())continue;
            seen++;
            var field=new TerrainSamples(seed,false);
            var wet=new HashSet<BlockPos>();
            for(var q:expected.keySet())if(q.getY()<64&&field.density(q.getX(),q.getY(),q.getZ())<=0 &&
                    WaterField.sample(seed,q.getX(),q.getZ(),false,BiomeRegions.weights(seed,q.getX(),q.getZ())).fluid())
                wet.add(q);
            if(wet.size()<3)continue;
            var chunks=new HashSet<Long>();
            for(var q:expected.keySet()) if(chunks.add(BlockPos.asLong(q.getX()>>4,0,q.getZ()>>4)))
                world.getChunk(q.getX()>>4,q.getZ()>>4);
            int errors=0,water=0;
            for(var e:expected.entrySet()){
                var q=e.getKey();var state=world.getBlockState(q);
                if(state.getBlock()==e.getValue().getBlock())continue;
                if(errors++<4)out.println("Mismatch "+q+" "+e.getValue()+" -> "+state);
                if(!state.getFluidState().isEmpty())water++;
            }
            var low=wet.stream().min(Comparator.comparingInt(BlockPos::getY)).orElseThrow();
            out.printf("%s %d %d floor=%d wet=%d lowest=%s mismatch=%d/%d fluid=%d%n",
                    f,p.x(),p.z(),p.floor(),wet.size(),low,errors,expected.size(),water);
            tested++;
            missing+=errors;submerged+=wet.size();written+=expected.size();
        }
        out.printf("%s sampled=%d FULL=%d wet=%d lost=%d/%d%n",f,seen,tested,submerged,missing,written);
        check(tested==3 && submerged>=9,"real submerged supports for "+f);
        if(!BASELINE)check(missing==0,"bridges retain all pieces for "+f);
    }
    public static void run(MinecraftServer server,PrintWriter out){
        var level=server.getLevel(dev.guogaology.GuogaologyMod.DIMENSION);
        bridges(level,Form.FOLDED_TAPE,out);
        bridges(level,Form.TABLE,out);
    }
}
