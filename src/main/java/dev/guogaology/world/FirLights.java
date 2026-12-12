package dev.guogaology.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import dev.guogaology.world.HauntedVines.Band;
import dev.guogaology.world.HauntedVines.Crown;
import dev.guogaology.world.HauntedVines.LampPosition;

/** Plan a whole tree once. Neither the current chunk nor the world sink belongs in the plan. */
final class FirLights {
    private FirLights() {}

    record Decoration(int x,int y,int z,int drop,long salt) {}
    record Plan(List<Band> bands,List<Decoration> decorations) {
        Plan {
            bands=List.copyOf(bands);
            decorations=List.copyOf(decorations);
        }
    }

    // Bounded independently of the much larger site scan. A miss builds one immutable
    // value per key, even when a distant terrain worker and a real chunk arrive together.
    static final class Cache<K,V> {
        private final java.util.concurrent.ConcurrentHashMap<K,V> entries=new java.util.concurrent.ConcurrentHashMap<>();
        private final java.util.concurrent.ConcurrentLinkedQueue<K> order=new java.util.concurrent.ConcurrentLinkedQueue<>();
        private final int capacity;

        Cache(int capacity) { this.capacity=capacity; }

        V get(K key,java.util.function.Function<K,V> build) {
            boolean[] created={false};
            V value=entries.computeIfAbsent(key,k->{
                V result=build.apply(k);
                created[0]=true;
                return result;
            });
            if(created[0]) {
                order.add(key);
                while(entries.size()>capacity) {
                    var first=order.poll();
                    if(first==null)break;
                    entries.remove(first);
                }
            }
            return value;
        }
    }

    static Plan fir(int x,int z,long salt,int root,int dir,int height,boolean haunted,boolean straight) {
        int radius=Math.max(7,(int)(height*(haunted?.30:.29))),tiers=Math.max(5,height/12);
        var crowns=new ArrayList<Crown>();
        for(int tier=0;tier<tiers;tier++) {
            double t=.16+tier*.77/(tiers-1);
            int dy=(int)(t*height),r=Math.max(2,(int)(radius*(1-t)/.84));
            var center=new HauntedVines.Point(Math.round(FirDecorations.axisX(x,salt,t,height,haunted,straight)),root+dir*dy,
                    Math.round(FirDecorations.axisZ(z,salt,t,height,haunted,straight)));
            crowns.add(new Crown(center,new HauntedVines.Point(0,dir,0),r,r,WorldNoise.mix(salt+tier*73L)));
        }
        return arrange(crowns,List.of(),salt,false,true);
    }

    static Plan vine(HauntedVines.Plan vine,long salt,boolean great) {
        return arrange(vine.crowns(),vine.bands(),salt,great,false);
    }

    private static Plan arrange(List<Crown> crowns,List<Band> existing,long salt,boolean great,boolean fir) {
        var occupied=new HashSet<LampPosition>();
        var bands=new ArrayList<>(existing);
        var decorations=new ArrayList<Decoration>();
        for(var band:existing)occupied.addAll(band.blocks());
        if(!great) for(int i=0;i<crowns.size();i++)addCrownBands(crowns.get(i),salt,i,bands,occupied);
        for(int i=0;i<crowns.size();i++) {
            if(great&&i%8==7)continue;
            Crown crown=crowns.get(i);
            int r=(int)crown.radius();
            if(r<5) {smallCrownLights(decorations,crown,occupied);continue;}
            double angle=WorldNoise.unit(crown.salt())*Math.PI*2;
            int count=fir?3*Math.max(3,r/3):great?3:3*Math.max(2,r/5);
            for(int n=0;n<count;n++) {
                double a=fir?n*Math.PI*2/count+i*.47:angle+n*Math.PI*2/count;
                if(fir&&Math.cos(a-angle)>.5)continue;
                long h=fir?salt+i*557L+n*31L:crown.salt()+n*73L;
                hangingBell(decorations,crown,a,h,occupied,fir?3:5);
            }
        }
        return new Plan(bands,decorations);
    }

    private static void addCrownBands(Crown crown,long salt,int tier,List<Band> bands,HashSet<LampPosition> reserved) {
        for(int layer=0;layer<(crown.radius()<8?1:2);layer++) {
            var patterns=FirDecorations.patterns(salt,tier*2+layer,crown.radius());
            for(int k=0;k<patterns.size();k++) {
                long h=WorldNoise.mix(salt+tier*557L+layer*1777L+k*73L);
                double angle=WorldNoise.unit(crown.salt())*Math.PI*2+k*Math.PI/2+layer*Math.PI/4;
                var band=HauntedVines.crownBand(crown,patterns.get(k),h,angle,0,reserved);
                if(!band.blocks().isEmpty())bands.add(band);
            }
        }
    }
    private static void smallCrownLights(List<Decoration> decorations,Crown crown,Set<LampPosition> reserved){
        // Whole single-block emoji bulbs fit narrow tips; never squeeze a 3x3 bell into them.
        for(int i=0;i<4;i++){
            double angle=WorldNoise.unit(crown.salt())*Math.PI*2+i*Math.PI/2;
            var p=crown.project(Math.cos(angle)*(crown.radius()+.4),.25,Math.sin(angle)*(crown.radius()+.4));
            var cell=new LampPosition((int)Math.round(p.x()),(int)Math.round(p.y()),(int)Math.round(p.z()));
            if(!HauntedVines.lampGap(cell,reserved))continue;
            reserved.add(cell);
            long h=WorldNoise.mix(crown.salt()+i*733L);
            decorations.add(new Decoration(cell.x(),cell.y(),cell.z(),0,h));
        }
    }

    // The union of the 3×3×3 exclusion neighbourhoods of a solid 3×N×3
    // bell is a single 5×(N+2)×5 box. Bells are already part of occupied.
    private static boolean clear(Set<LampPosition> occupied,int x,int bottom,int top,int z) {
        for(int dx=-2;dx<=2;dx++) for(int y=bottom-1;y<=top+1;y++) for(int dz=-2;dz<=2;dz++)
            if(occupied.contains(new LampPosition(x+dx,y,z+dz)))return false;
        return true;
    }

    private static void hangingBell(List<Decoration> decorations,Crown crown,double angle,long salt,Set<LampPosition> occupied,int hang) {
        for(int attempt=0;attempt<18;attempt++) {
            double a=angle+(attempt%6)*.22,r=crown.radius()*.94+(attempt/6)*.25;
            var p=crown.project(Math.cos(a)*r,0,Math.sin(a)*r);
            int x=(int)Math.round(p.x()),y=(int)Math.round(p.y()),z=(int)Math.round(p.z()),bottom=y-hang-attempt/6;
            if(bottom<-59||y>315) continue;
            if(!clear(occupied,x,bottom,y,z))continue;
            for(int dx=-1;dx<=1;dx++) for(int yy=bottom;yy<=y;yy++) for(int dz=-1;dz<=1;dz++)
                occupied.add(new LampPosition(x+dx,yy,z+dz));
            decorations.add(new Decoration(x,bottom,z,y-bottom,salt));
            return;
        }
    }
}
