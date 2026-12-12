package dev.guogaology.world;

import java.io.PrintWriter;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import static dev.guogaology.world.Regression.*;

/** Check the final blocks of ordinary Astra buildings and roots of birch-trunk omega trees. */
public final class Skyline {
    static int[] center(long seed,int kind) {
        for(int r=0;r<=60;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
            if(Math.max(Math.abs(x),Math.abs(z))==r && BiomeRegions.weights(seed,x*128,z*128)[kind]>.995)
                return new int[]{x*128,z*128};
        }
        throw new AssertionError("missing biome "+kind);
    }

    static final class Plan {
        final AstraCity.Building p;
        final int h,a,c,w,d;
        final int[] data;
        final int[] dist;
        Plan(AstraCity.Building p) {
            this.p=p; a=p.rx(); c=p.rz(); h=p.floors()*8;w=2*a+1;d=2*c+1;
            data=new int[w*d*(h+8)];
            Arrays.fill(data,-1);
            dist=new int[data.length];
            AstraCity.draw(new VoxelBrush(p.x()-a,p.x()+a,p.y(),p.y()+h+7,p.z()-c,p.z()+c,(x,y,z,m)->
                data[index(x-p.x(),y-p.y(),z-p.z())]=m),p);
        }
        int index(int x,int y,int z){return (y*d+z+c)*w+x+a;}
        boolean solid(int x,int y,int z){return data[index(x,y,z)]>0;}
        boolean walkable(int x,int y,int z){
            return y>=0&&y<h&&Math.abs(x)<a&&Math.abs(z)<c&&solid(x,y,z)&&!solid(x,y+1,z)&&!solid(x,y+2,z);
        }
        int reachable(){
            var dirs=new int[][]{{1,0},{-1,0},{0,1},{0,-1}};
            int[] queue=new int[dist.length];
            int end=0,seen=0;
            if(walkable(0,0,-c+1)){
                queue[end++]=index(0,0,-c+1);
                dist[queue[0]]=1;
            }
            for(int i=0;i<end;i++){
                int v=queue[i],x=v%w-a,y=v/w/d,z=v/w%d-c;
                if(y%8==0&&Math.abs(x)<3&&Math.abs(z)<3)seen|=1<<(y/8);
                for(var dir:dirs)for(int step=-1;step<=1;step++){
                    int u=x+dir[0],b=y+step,t=z+dir[1];
                    if(!walkable(u,b,t)||(step>0&&solid(x,y+3,z))||(step<0&&solid(u,b+3,t)))continue;
                    int dest=index(u,b,t);
                    if(dist[dest]!=0)continue;
                    dist[dest]=dist[v]+1;queue[end++]=dest;
                }
            }
            return Integer.bitCount(seen);
        }
        int leaks(){
            if(p.style()!=1)return 0;
            int count=0;
            int terrace=(p.floors()/2)*8;
            for(int x=-a+1;x<a;x++)for(int z=-c+1;z<c;z++){
                if((Math.abs(x)>a-3||Math.abs(z)>c-3)&&!solid(x,terrace,z))count++;
            }
            return count;
        }
        int glass(){
            int count=0;
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int y=h+1;y<=h+5;y++)
                if(data[index(x,y,z)]==AstraCity.MINT_GLASS)count++;
            return count;
        }
        int nativeRooms(ServerLevel world,PrintWriter out){
            int mismatches=0,checked=0,air=0;
            world.getChunk(p.x()>>4,p.z()>>4);
            BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
            var wrong=new TreeMap<String,Integer>();
            for(int x=-a;x<=a;x++)for(int z=-c;z<=c;z++){
                world.getChunk((p.x()+x)>>4,(p.z()+z)>>4);
                for(int y=0;y<h;y++){
                    boolean inset=p.style()==1&&y>=(p.floors()/2)*8;
                    if(inset&&(Math.abs(x)>a-3||Math.abs(z)>c-3))continue;
                    pos.set(p.x()+x,p.y()+y,p.z()+z);
                    int m=data[index(x,y,z)];
                    var st=world.getBlockState(pos);
                    boolean match=m<=0?st.isAir():st.is(NaturalScenery.formMaterial(m).getBlock());
                    checked++;if(m<=0)air++;
                    if(!match){
                        if(mismatches==0)out.println("first mismatch "+pos.immutable()+" expected "+m+" got "+st);
                        mismatches++;
                        wrong.merge(st.getBlock().toString(),1,Integer::sum);
                    }
                }
            }
            out.printf("FULL %s: %d cells, %d empty by design, %d unexpected blocks %s%n",p,checked,air,mismatches,wrong);
            return mismatches;
        }
    }

    static void offices(ServerLevel world,long seed,PrintWriter out){
        int[] center=center(seed,5);
        int[] styles=new int[3];
        int buildings=0,unreachable=0,leaks=0,glass=0,floors=0,filled=0;
        Plan[] samples=new Plan[3];
        var terrain=new TerrainSamples(seed,false);
        int risk=0,highest=0;Plan worst=null;
        for(int r=0;r<=90 && buildings<96;r++)for(int dx=-r;dx<=r&&buildings<96;dx++)
        for(int dz=-r;dz<=r&&buildings<96;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            var b=AstraCity.building(seed,(center[0]>>6)+dx,(center[1]>>6)+dz);
            if(b==null)continue;
            var p=new Plan(b);int kind=b.style();
            styles[kind]++;buildings++;floors+=b.floors();
            leaks+=p.leaks();glass+=p.glass();
            if(!BASELINE && kind==2){
                for(int u=-2;u<=2;u++)for(int v=-2;v<=2;v++)
                    check(!p.solid(u,p.h-1,v)&&p.data[p.index(u,p.h,v)]==AstraCity.MINT_GLASS
                            &&p.data[p.index(u,p.h+6,v)]==AstraCity.MINT_GLASS,"unobstructed skylight");
            }
            var reached=p.reachable();
            if(reached!=b.floors()&&unreachable++<4)out.println("unreachable "+b+" visited "+reached);
            if(samples[kind]==null)samples[kind]=p;
            int inside=0;
            for(int x=-p.a+1;x<p.a;x++)for(int z=-p.c+1;z<p.c;z++)for(int y=1;y<=7;y++)
                if(!p.solid(x,y,z)&&terrain.density(b.x()+x,b.y()+y,b.z()+z)>0)inside++;
            if(inside>0)risk++;
            if(inside>highest){highest=inside;worst=p;}
        }
        out.printf("Astra %d offices %s; %d floors, %d buildings unreachable, %d terrace gaps, %d inner glass voxels. Possible raw terrain hits in %d lobbies, max %d.%n",
            buildings,Arrays.toString(styles),floors,unreachable,leaks,glass,risk,highest);
        if(worst!=null)samples[worst.p.style()]=worst;
        for(var p:samples){
            check(p!=null,"found style");
            filled+=p.nativeRooms(world,out);
        }
        check(buildings==96,"survey coverage");
        if(!BASELINE){
            check(unreachable==0,"all floor centers reachable");
            check(leaks==0&&glass==0,"sealed terrace and hollow skylight");
            check(filled==0,"all office rooms free of other blocks");
        }
    }

    static void birches(ServerLevel world,long seed,PrintWriter out){
        int[] center=center(seed,2);
        var pass=SceneryDistribution.passes(false).stream().filter(p->p.form()==SceneryDistribution.Form.OMEGA_TREE).findFirst().orElseThrow();
        int count=0,missing=0,floating=0;
        int cell=pass.cell();
        for(int r=0;r<=40&&count<36;r++)for(int dx=-r;dx<=r&&count<36;dx++)
        for(int dz=-r;dz<=r&&count<36;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            var s=NaturalScenery.site(seed,cell,Math.floorDiv(center[0],cell)+dx,Math.floorDiv(center[1],cell)+dz,false);
            if(!pass.accepts(s.kind(),s.salt()))continue;
            var p=SceneryPlacement.resolve(s,pass);
            if(p==null||p.floor()==Integer.MIN_VALUE||p.floor()+NaturalForms.omegaHeight(p.salt())>=316)continue;
            world.getChunk(p.x()>>4,p.z()>>4);
            BlockPos foot=new BlockPos(p.x(),p.floor()-1,p.z());
            if(!world.getBlockState(foot).is(Blocks.BIRCH_LOG)){
                if(missing++<3)out.println("missing stem "+foot+" "+world.getBlockState(foot));
            }else if(world.getBlockState(foot.below()).isAir()){
                if(floating++<3)out.println("unsupported birch "+foot);
            }
            count++;
        }
        out.printf("Garden omega trees FULL: %d checked, %d roots missing, %d directly over air%n",count,missing,floating);
        check(count==36,"garden sample");
        if(!BASELINE)check(floating==0 && missing==0,"birch base");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var world=server.getLevel(dev.guogaology.GuogaologyMod.DIMENSION);
        long seed=ProceduralTerrain.seed(world.getChunkSource().randomState());
        offices(world,seed,out);
        birches(world,seed,out);
    }
}
