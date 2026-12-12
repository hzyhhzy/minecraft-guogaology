package dev.guogaology.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import java.util.*;
import java.io.PrintWriter;
import static dev.guogaology.world.SceneryDistribution.Form;
import static dev.guogaology.world.Regression.*;

/** Same windows, seeds and final (post-shift) objects for the reference and candidate. */
public final class WorldSpacing {
    private static final int RADIUS=288;
    private static int centerX,centerZ;
    private static boolean inside(int x,int z) {
        return Math.abs(x-centerX)<RADIUS && Math.abs(z-centerZ)<RADIUS;
    }
    private static void find(long seed){
        for(int r=0;r<=40;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++) {
            if(Math.max(Math.abs(dx),Math.abs(dz))<r)continue;
            int x=dx*192,z=dz*192;
            if(BiomeRegions.weights(seed,x,z)[4]>.99){centerX=x;centerZ=z;return;}
        }
        throw new AssertionError("no plateau");
    }
    private static final class Census {
        final Map<Long,NaturalScenery.Site> cells=new HashMap<>();
        final Set<NaturalScenery.Site> hit=new HashSet<>();
        final Set<Long> overlaps=new HashSet<>();
        final EnumMap<Form,Integer> reasons=new EnumMap<>(Form.class);
        final long seed;
        final Map<NaturalScenery.Site,Map<Form,Integer>> sources=new HashMap<>();
        int tables,vertical,strings,harps,looms;
        double area;
        Census(long seed) {this.seed=seed;}
        void count(SceneryDistribution.Pass pass) {
            var f=pass.form();
            int a=RADIUS+40+pass.reach()+SceneryPlacement.maxShift(pass);
            int c=pass.cell();
            for(int i=Math.floorDiv(centerX-a,c);i<=Math.floorDiv(centerX+a,c);i++)
                for(int j=Math.floorDiv(centerZ-a,c);j<=Math.floorDiv(centerZ+a,c);j++){
                    var source=NaturalScenery.site(seed,c,i,j,false,SceneryDistribution.deepRoot(f));
                    if(!pass.accepts(source.kind(),source.salt()))continue;
                    var p=SceneryPlacement.resolve(source,pass);
                    if(p==null)continue;
                    int reach=pass.reach();
                    if(Math.abs(p.x()-centerX)>RADIUS+40+reach||Math.abs(p.z()-centerZ)>RADIUS+40+reach)continue;
                    boolean in=inside(p.x(),p.z());
                    boolean[] emitted={false};
                    NaturalScenery.drawObject(new SceneryBrush(p.x()-reach,p.x()+reach,p.z()-reach,p.z()+reach,(x,y,z,state)->{
                        if(state.isAir())return;
                        emitted[0]=true;
                        long k=BlockPos.asLong(x,y,z);
                        if(f==Form.TABLE&&in){
                            var prev=cells.put(k,p);
                            if(prev!=null&&!prev.equals(p)){hit.add(prev);hit.add(p);overlaps.add(k);reasons.merge(f,1,Integer::sum);}
                        }else if(f!=Form.TABLE){
                            var prev=cells.get(k);
                            if(prev!=null&&overlaps.add(k)){
                                hit.add(prev);reasons.merge(f,1,Integer::sum);
                                sources.computeIfAbsent(prev,h->new EnumMap<>(Form.class)).merge(f,1,Integer::sum);
                            }
                        }
                    }),p,f);
                    if(!in||!emitted[0])continue;
                    if(f==Form.TABLE){
                        tables++;if(NaturalScenery.table(p).vertical()) vertical++;
                        sources.computeIfAbsent(p,h->new EnumMap<>(Form.class));
                    }
                    if(f==Form.YARN)strings++;
                    if(f==Form.FIGURE&&p.kind()==4){if((WorldNoise.mix(p.salt()+15209)&3L)>=2)harps++;else looms++;}
                }
        }
        void describe(PrintWriter out){
            sources.entrySet().stream().sorted(Comparator.comparingLong(e->e.getKey().salt())).forEach(e->{
                var s=e.getKey();var t=NaturalScenery.table(s);
                out.printf(Locale.ROOT,"at %d %d %d size %d turn %d upright %s mirror %s conflict %s%n",
                        s.x(),s.z(),t.base(),t.pattern().size(),t.turn(),t.vertical(),t.mirror(),e.getValue());
            });
        }
        void measure(PrintWriter out) {
            find(seed);
            for(int x=-RADIUS;x<RADIUS;x+=8)for(int z=-RADIUS;z<RADIUS;z+=8)
                if(BiomeRegions.kind(seed,centerX+x+4,centerZ+z+4)==4)area+=.000064;
            long start=System.nanoTime();
            var passes=SceneryDistribution.passes(false);
            for(var pass:passes)if(pass.form()==Form.TABLE)count(pass);
            for(var pass:passes)if(pass.form()!=Form.TABLE)count(pass);
            int ms=(int)((System.nanoTime()-start)/1_000_000);
            out.printf(Locale.ROOT,"seed %d at %d %d, %.4f km2 tables %d (%d vertical) yarn %d harp %d loom %d collisions %d/%d %s time %d ms%n",
                    seed,centerX,centerZ,area,tables,vertical,strings,harps,looms,hit.size(),overlaps.size(),reasons,ms);
            hit.stream().min(Comparator.comparingLong(NaturalScenery.Site::salt)).ifPresent(s->out.println("example "+s));
            System.out.println("finished "+seed+" time "+ms);
        }
    }
    private static void nativeTables(MinecraftServer server,PrintWriter out) {
        var world=server.getLevel(dev.guogaology.GuogaologyMod.DIMENSION);
        long seed=ProceduralTerrain.seed(world.getChunkSource().randomState());
        find(seed);
        var pass=SceneryDistribution.passes(false).stream().filter(p->p.form()==Form.TABLE).findFirst().orElseThrow();
        Set<Boolean> read=new HashSet<>();int examples=0;
        int c=pass.cell();
        for(int r=0;r<=20&&(read.size()<2||examples<2);r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            var source=NaturalScenery.site(seed,c,Math.floorDiv(centerX,c)+dx,Math.floorDiv(centerZ,c)+dz,false);
            if(!pass.accepts(source.kind(),source.salt()))continue;
            var p=SceneryPlacement.resolve(source,pass);
            if(p==null||!NaturalScenery.tablePresent(p))continue;
            var table=NaturalScenery.table(p);
            int n=table.pattern().size();
            boolean photograph=(p.x()==-969&&p.z()==-910)||(p.x()==-720&&p.z()==-757);
            if(!photograph&&(n<17||n>36||read.contains(table.vertical())))continue;
            if(photograph)examples++;
            var target=new HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            NaturalScenery.drawObject(new SceneryBrush(p.x()-40,p.x()+40,p.z()-40,p.z()+40,
                (x,y,z,state)->target.put(new BlockPos(x,y,z),state)),p,Form.TABLE);
            for(var pos:target.keySet())world.getChunk(pos.getX()>>4,pos.getZ()>>4);
            for(int row=1;row<=n;row++){
                var a=NaturalScenery.tableCell(table,row,-1);
                for(var dir:net.minecraft.core.Direction.values()){
                    var q=a.relative(dir);world.getChunk(q.getX()>>4,q.getZ()>>4);
                }
            }
            int posts=0;
            for(var q:target.keySet())if(q.getY()==table.base()-2) {
                var base=q;
                while(target.containsKey(base.below()))base=base.below();
                check(!world.getBlockState(base.below()).isAir()&&world.getFluidState(base.below()).isEmpty(),"ungrounded support "+base);
                posts++;
            }
            check(posts==(table.vertical()?(n>=36?4:2):3),"posts "+posts);
            for(var e:target.entrySet())check(world.getBlockState(e.getKey())==e.getValue(),"FULL chunk mismatch "+e);
            for(int row=1;row<=n;row++) {
                var start=NaturalScenery.tableCell(table,row,-1);
                var music=dev.guogaology.ambience.LiveLaverTable.read(world,start);
                check(music!=null && music.valid(world) && music.notes().size()==row+1 &&
                    music.step()==table.pattern().steps()[row-1],"unplayable row "+row+" at "+start);
                for(int k=0;k<=row;k++)check(music.notes().get(k).kind()==table.pattern().cell(row,k),"wrong music cell");
            }
            out.println("FULL table "+p+" vertical="+table.vertical()+" rows="+n+" positions="+target.size()+" posts="+posts);
            read.add(table.vertical());
        }
        check(examples==2,"former harp/table conflict locations have real, supported, playable tables");
        check(read.size()==2,"FULL horizontal and vertical tables including playable rows");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var preview=new Census(ProceduralTerrain.seed(server.getLevel(dev.guogaology.GuogaologyMod.DIMENSION).getChunkSource().randomState()));
        preview.measure(out);
        preview.describe(out);
        int tables=0,strings=0,harps=0,looms=0,hit=0,cells=0,overlaps=0;
        double area=0;
        for(long seed:new long[]{42,-115,712,1213,2630621,0x5fea79dbbL,-73636821,20261213}){
            var survey=new Census(seed);survey.measure(out);
            tables+=survey.tables; strings+=survey.strings;harps+=survey.harps;looms+=survey.looms;
            hit+=survey.hit.size();area+=survey.area;cells+=survey.cells.size();overlaps+=survey.overlaps.size();
        }
        out.printf(Locale.ROOT,"Total %.4f km2 tables %d strings %d harps %d looms %d hit %d/%d cells %d%n",area,tables,strings,harps,looms,hit,overlaps,cells);
        check(cells>20000 && tables>60 && strings+harps>0,"meaningful coverage");
        if(!BASELINE){
            check(hit==0 && overlaps==0,"no shared voxels inside any table or leg");
            check(tables>strings+harps,"more tables than all upright and hanging harps");
            nativeTables(server,out);
        }
    }
}
