package dev.guogaology.survival;

import dev.guogaology.world.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReferenceArray;

/** Seeded, bounded site search, shared by real chunk generation and broad density sampling. */
public final class SanctuaryPlacement {
    private SanctuaryPlacement() {}
    public static final int SPACING=384,MARGIN=80,ATTEMPTS=32,MIN_SAME_KIND_DISTANCE=500;
    // Final accepted sites: about 1/km² in each Inner biome and 0.5/km² in the
    // Underworld, after water, height, boundary and same-kind spacing rejection.
    // Natural lake generation is independent and intentionally remains unchanged.
    private static final double[] CHANCES={.15411,.24424,.16271,.29601,.14360,.16604,.15615,.16247};
    public record Position(int x,int y,int z,SurvivalTheme theme,long hash) {}
    // One bounded cache across generation, decoration, the guide and commands.
    // A collision can only evict a result. Never hold a lock during recursive site searches.
    private record Result(long seed,int x,int z,boolean under,Position site){}
    private static final AtomicReferenceArray<Result> SITES=new AtomicReferenceArray<>(1<<15);
    private static final double MAX_SUNNY=Arrays.stream(BiomeRegions.SUNNY_KINDS).mapToDouble(i->CHANCES[i]).max().orElseThrow();
    public static Position find(long seed,int gx,int gz,boolean under){
        int slot=(int)WorldNoise.hash(seed,gx,under?1:0,gz)&(SITES.length()-1);
        Result old=SITES.get(slot);
        if(old!=null&&old.seed==seed&&old.x==gx&&old.z==gz&&old.under==under)return old.site;
        Position site=new Sampler(seed,under,CHANCES,true).find(gx,gz);
        SITES.set(slot,new Result(seed,gx,gz,under,site));
        return site;
    }

    /** Memoization is local to a seed and policy. Offline calibration uses this identical search. */
    public static final class Sampler {
        private record Cell(int x,int z) {}
        private final long seed;
        private final boolean under;
        private final double[] chances;
        private final boolean shared;
        private final double maximum;
        private final Map<Cell,Optional<Position>> memo=new HashMap<>();
        public Sampler(long seed,boolean under){this(seed,under,CHANCES);}
        public Sampler(long seed,boolean under,double[] chances){this(seed,under,chances,false);}
        private Sampler(long seed,boolean under,double[] chances,boolean shared){
            this.shared=shared;
            this.seed=seed;this.under=under;
            if(chances==CHANCES){this.chances=chances;maximum=under?CHANCES[6]:MAX_SUNNY;return;}
            if(chances.length!=SurvivalTheme.values().length)throw new IllegalArgumentException("One rate per theme");
            for(double rate:chances)if(!Double.isFinite(rate)||rate<0||rate>1)throw new IllegalArgumentException("Rate outside [0,1]");
            this.chances=chances.clone();
            maximum=under?chances[6]:Arrays.stream(BiomeRegions.SUNNY_KINDS).mapToDouble(i->chances[i]).max().orElseThrow();
        }
        public Position find(int gx,int gz){
            if(shared)return search(gx,gz);
            var cell=new Cell(gx,gz);var old=memo.get(cell);if(old!=null)return old.orElse(null);
            var result=search(gx,gz);memo.put(cell,Optional.ofNullable(result));return result;
        }
        private int phase(int gx,int gz){return ((gx&1)*2+(gz&1))^((int)WorldNoise.mix(seed+92389)&3);}
        private Position search(int gx,int gz){
            long cellHash=WorldNoise.hash(seed+602117,gx,under?19:7,gz);
            double roll=WorldNoise.unit(WorldNoise.mix(cellHash+9137));
            if(roll>=maximum)return null;
            var lake=under?UnderworldLakes.lake(seed,gx,gz):null;
            if(under&&lake==null)return null;
            List<Position> earlier=null;
            attempts: for(int attempt=0;attempt<(under?1:ATTEMPTS);attempt++){
                long h=WorldNoise.mix(cellHash+attempt*733L);
                int x=under?lake.x():gx*SPACING+MARGIN+(int)Math.floorMod(WorldNoise.mix(h),SPACING-2L*MARGIN);
                int z=under?lake.z():gz*SPACING+MARGIN+(int)Math.floorMod(WorldNoise.mix(h+1),SPACING-2L*MARGIN);
                int biome=under?BiomeRegions.UNDERWORLD:BiomeRegions.kind(seed,x,z);
                var theme=under?SurvivalTheme.GUOGAO:SurvivalTheme.byIndex(biome);
                if(roll>=chances[theme.ordinal()])continue;
                if(!under){
                    for(int dx=-64;dx<=64;dx+=64)for(int dz=-64;dz<=64;dz+=64)
                        if((dx!=0||dz!=0)&&BiomeRegions.kind(seed,x+dx,z+dz)!=biome)continue attempts;
                }
                if(earlier==null){
                    earlier=new ArrayList<>();
                    // Same-phase cells are at least SPACING + 2*MARGIN + 1 = 545m apart.
                    // Only earlier neighboring phases can conflict. Recursion has depth <= 4,
                    // so generation order cannot change the accepted sites or create cycles.
                    for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if(phase(gx+dx,gz+dz)<phase(gx,gz)){
                        var p=shared?SanctuaryPlacement.find(seed,gx+dx,gz+dz,under):find(gx+dx,gz+dz);
                        if(p!=null)earlier.add(p);
                    }
                }
                boolean near=false;
                for(var p:earlier)if(p.theme==theme){
                    long dx=x-(long)p.x,dz=z-(long)p.z;
                    if(dx*dx+dz*dz<(long)MIN_SAME_KIND_DISTANCE*MIN_SAME_KIND_DISTANCE){near=true;break;}
                }
                if(near)continue;
                // Locate against untouched terrain, never against a sanctuary's clearing.
                var layout=SanctuaryLayout.dimensions(theme);
                if(!under){
                    for(int dx=-layout.width()/2-8;dx<=layout.width()/2+8;dx+=8)
                        for(int dz=-layout.depth()/2-8;dz<=layout.depth()/2+8;dz+=8)
                            if(BiomeRegions.lhoGap(BiomeRegions.weights(seed,x+dx,z+dz)))continue attempts;
                }
                int ground=WaterField.UNDERWORLD_LEVEL;
                if(!under){
                    var column=TerrainField.rawColumn(seed,x,z,false);ground=column.surface(false,100);
                    if(ground==Integer.MIN_VALUE||column.water.submerged(ground))continue;
                }
                // Choose among already existing lakes; changing building density never changes terrain.
                int y=ground-layout.entrance().y();
                if(y< -58||y+layout.height()>315)continue;
                return new Position(x,y,z,theme,h);
            }
            return null;
        }
    }
}
