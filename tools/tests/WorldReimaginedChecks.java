package dev.guogaology.world;

import dev.guogaology.survival.*;
import java.util.*;
import static dev.guogaology.survival.SanctuaryLayout.*;

/** Java 21. Checks the new large-scale sections independently of individual screenshots. */
public final class WorldReimaginedChecks {
    private static int checks;
    private static void require(boolean condition,String message){
        if(!condition)throw new AssertionError(message);
        checks++;
    }

    private static void landscapes(){
        int[] samples=new int[8],land=new int[8],layers=new int[8],missingBefore=new int[8];
        for(long seed:new long[]{-1033774853888724552L,60137L,-20261212L}){
            for(int x=-3024;x<=3024;x+=64)for(int z=-3024;z<=3024;z+=64){
                var c=TerrainField.column(seed,x,z,false);
                for(int k:BiomeRegions.SUNNY_KINDS){
                    if(c.weights[k]<.999)continue;
                    samples[k]++;
                    boolean solid=false;
                    int spans=0;
                    for(int y=-56;y<=312;y+=8){
                        double v=c.uncarvedDensity(y);
                        require(Double.isFinite(v),"nonfinite terrain");
                        if(!solid&&v>0)spans++;
                        solid=v>0;
                    }
                    if(spans>0)land[k]++;
                    if(spans>1)layers[k]++;
                    if(k==3){
                        var old=TerrainField.rawColumn(seed,x,z,false);
                        boolean empty=true;
                        for(int y=-56;y<=312&&empty;y+=8)empty=old.uncarvedDensity(y)<=0;
                        if(empty)missingBefore[k]++;
                    }
                }
            }
        }
        for(int i:BiomeRegions.SUNNY_KINDS){
            System.out.printf(Locale.ROOT,"%-20s n=%4d land=%.2f%% multiple=%.2f%%%n",BiomeRegions.NAMES[i],
                    samples[i],100.*land[i]/samples[i],100.*layers[i]/samples[i]);
            require(samples[i]>400&&land[i]>100,"lost biome "+i);
        }
        System.out.printf(Locale.ROOT,"LHO legacy coverage %.2f%%%n",100.-100.*missingBefore[3]/samples[3]);
        require(land[3]<samples[3]-missingBefore[3],"LHO is no emptier than the original field");
        require(land[3]>.075*samples[3]&&land[3]<.30*samples[3],"LHO surface budget");
        require(layers[2]*4>samples[2]&&layers[4]*4>samples[4],"floating leaf and loom layers");
    }

    private static void structures(){
        for(var t:SurvivalTheme.values()){
            var p=SanctuaryLayout.of(t);
            for(var chest:p.chests()){
                var q=chest.floor();
                require(p.at(q.x(),q.y()+1,q.z())==AIR&&p.at(q.x(),q.y()+2,q.z())==AIR,"blocked lid");
            }
            if(t==SurvivalTheme.ABSENCE){
                int n=0;
                for(int x=-17;x<=17;x++)for(int z=-58;z<=58;z++)
                    for(int y=39;y<51;y++)if(p.at(x,y,z)>AIR)n++;
                require(n<1400,"eclipse sightline obstructed");
            }
            if(t==SurvivalTheme.GUOGAO){
                for(int side=0;side<4;side++){
                    int tears=0,mouth=0,pupils=0;
                    for(int z=46;z<=60;z++)for(int x=-15;x<=15;x++)for(int y=32;y<=54;y++){
                        int a=side%2==0?x:z,b=side%2==0?z:x;
                        byte material=p.at(a*(side<2?1:-1),y,b*(side<2?1:-1));
                        if(material==LIGHT)tears++;
                        if(material==INK&&Math.abs(x)<=4&&y>=35&&y<=39)mouth++;
                        if(material==GOLD&&Math.abs(x)==5&&y==46)pupils++;
                    }
                    require(tears>5,"unreadable gate tear "+side);
                    require(mouth>20,"gate opening clipped the mouth "+side);
                    require(pupils>=2,"missing gate pupils "+side);
                }
            }
            System.out.println(t+" solids="+p.solidCount()+" chests="+p.chests().size());
        }
    }
    public static void main(String[] args){
        landscapes();structures();
        System.out.println("WORLD_REIMAGINED_OK checks="+checks);
    }
}
