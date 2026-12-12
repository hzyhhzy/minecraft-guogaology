package dev.guogaology.world;

import java.io.PrintWriter;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.state.BlockState;
import static dev.guogaology.world.Regression.*;

/**
 * Additional random seeds, independent of the eight tuning windows and photo world.
 * Replay every table-bearing chunk through the clipped scenery renderer, including
 * streets, neighboring tables, city decorations and both water and dry passes.
 * This is the render plan only. WorldSpacing checks actual FULL level chunks.
 */
public final class PlateauSweep {
    private record Chunk(int x,int z) {}
    private static final class Expected {
        int drawn;
        BlockState state, last;
    }
    private static final class Totals {
        int tables,harps,vertical,wins,hit,overlap,chunks,cells,extra,missing,different;
        double area;
    }

    private static void replay(WorldSpacing.Census survey,Totals t,PrintWriter out) {
        Map<Long,Expected> planned=new HashMap<>();
        Set<Chunk> chunks=new HashSet<>();
        for(var p:survey.sources.keySet()){
            // Do not reuse the pass radius from the census. A too-small pass radius
            // would otherwise mask missing blocks just outside a chunk boundary.
            NaturalScenery.drawObject(new SceneryBrush(p.x()-90,p.x()+90,p.z()-90,p.z()+90,(x,y,z,state)->{
                var cell=planned.computeIfAbsent(BlockPos.asLong(x,y,z),unused->new Expected());
                cell.state=state;
                cell.drawn++;
                chunks.add(new Chunk(x>>4,z>>4));
            }),p,SceneryDistribution.Form.TABLE);
        }
        var order=new ArrayList<>(chunks);
        order.sort(Comparator.comparingInt(Chunk::x).thenComparingInt(Chunk::z));
        Collections.shuffle(order,new Random(survey.seed^0x74128));
        for(var c:order){
            int minX=c.x*16,minZ=c.z*16;
            var brush=new SceneryBrush(minX,minX+15,minZ,minZ+15,(x,y,z,state)->{
                var cell=planned.get(BlockPos.asLong(x,y,z));
                if(cell!=null){cell.drawn--;cell.last=state;}
            });
            NaturalScenery.render(survey.seed,false,brush,brush,brush);
        }
        int extra=0,missing=0,different=0;
        String example="";
        for(var e:planned.entrySet()){
            var cell=e.getValue();
            if(cell.drawn<0)extra++;
            if(cell.drawn>0)missing++;
            if(cell.state!=cell.last)different++;
            if(example.isEmpty()&&(cell.drawn!=0||cell.state!=cell.last))
                example=" example "+BlockPos.of(e.getKey())+" plan "+cell.state+" final "+cell.last+" delta "+cell.drawn;
        }
        out.printf(Locale.ROOT,"Replay %d chunks %d cells %d extra %d missing %d mismatch %d%s%n",
            survey.seed,chunks.size(),planned.size(),extra,missing,different,example);
        t.chunks+=chunks.size();t.cells+=planned.size();
        t.extra+=extra;t.missing+=missing;t.different+=different;
    }

    public static void run(MinecraftServer server,PrintWriter out) {
        var random=new SplittableRandom(0x7131b1f6L);
        var t=new Totals();
        for(int k=0;k<40;k++) {
            var survey=new WorldSpacing.Census(random.nextLong());
            survey.measure(out);
            t.tables+=survey.tables;t.vertical+=survey.vertical;t.area+=survey.area;
            t.harps+=survey.strings+survey.harps;
            if(survey.tables>survey.strings+survey.harps)t.wins++;
            t.hit+=survey.hit.size();t.overlap+=survey.overlaps.size();
            replay(survey,t,out);
        }
        out.printf(Locale.ROOT,"Sweep %.4f km2 tables %d vertical %d harps %d wins %d hit %d overlap %d chunks %d cells %d extra %d missing %d mismatch %d%n",
            t.area,t.tables,t.vertical,t.harps,t.wins,t.hit,t.overlap,t.chunks,t.cells,t.extra,t.missing,t.different);
        check(t.tables>=400 && t.vertical>40 && t.harps>100 && t.chunks>1200,"sufficient independent sample");
        if(!BASELINE) {
            check(t.tables>t.harps,"more tables than harps");
            check(t.hit==0 && t.overlap==0,"no table collision");
            check(t.extra==0 && t.missing==0 && t.different==0,"clipped scenery writes match unbounded tables");
        }
    }
}
