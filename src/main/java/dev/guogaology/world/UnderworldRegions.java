package dev.guogaology.world;

/** Separate landscape regions within theme six; never expands the eight reward themes. */
public final class UnderworldRegions {
    public static final int FOREST=0,STRATA=1,MARSH=2,DESCENT=3;
    public static final String[] NAMES={"guogao_forest","misaligned_strata","silent_mire","descending_caverns"};
    private UnderworldRegions(){}
    // Neighbouring terrain columns use the same 25 sites. Cache their geometry,
    // not the blended result. The bounded cache retains neither a world nor a chunk.
    private static final class Sites {
        final long seed;
        final int x,z;
        final double[] px=new double[25],pz=new double[25];
        final int[] kinds=new int[25];
        Sites(long seed,int x,int z) {
            this.seed=seed;this.x=x;this.z=z;
            int n=0;
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
                long h=WorldNoise.hash(seed+460099,x+dx,41,z+dz);
                px[n]=(x+dx+.18+WorldNoise.unit(h)*.64)*480;
                pz[n]=(z+dz+.18+WorldNoise.unit(WorldNoise.mix(h+7))*.64)*480;
                int roll=Math.floorMod(WorldNoise.mix(h+19),10);
                kinds[n++]=roll<5?FOREST:roll<8?STRATA:MARSH;
            }
        }
    }
    private static final java.util.concurrent.atomic.AtomicReferenceArray<Sites> SITES=
            new java.util.concurrent.atomic.AtomicReferenceArray<>(16*16);
    private static Sites sites(long seed,int x,int z){
        int slot=(x&15)|((z&15)<<4);
        var cached=SITES.get(slot);
        if(cached!=null&&cached.seed==seed&&cached.x==x&&cached.z==z)return cached;
        var result=new Sites(seed,x,z);SITES.set(slot,result);return result;
    }
    public static double[] weights(long seed,int x,int z){
        double xx=x+WorldNoise.fbm(seed+460031,x,z,830)*110;
        double zz=z+WorldNoise.fbm(seed+460063,x,z,830)*110;
        Sites sites=sites(seed,(int)Math.floor(xx/480),(int)Math.floor(zz/480));
        var distances=new double[25];
        // The centre of this cell gives a conservative upper bound for the
        // nearest site. Beyond that plus the blend width, weight is always zero.
        double nearest=Math.hypot(xx-sites.px[12],zz-sites.pz[12]);
        double reach=nearest+105;
        for(int i=0;i<25;i++){
            double dx=xx-sites.px[i],dz=zz-sites.pz[i];
            if(dx*dx+dz*dz>reach*reach){distances[i]=Double.POSITIVE_INFINITY;continue;}
            double d=Math.hypot(dx,dz);
            distances[i]=d;
            if(d<nearest){nearest=d;reach=d+105;}
        }
        double[] out=new double[3];double total=0;
        for(int i=0;i<25;i++){
            if(distances[i]-nearest>=104)continue;
            double t=1-(distances[i]-nearest)/104;t=t*t*(3-2*t);
            out[sites.kinds[i]]+=t;total+=t;
        }
        for(int i=0;i<3;i++)out[i]/=total;
        return out;
    }
    public static int surfaceKind(long seed,int x,int z){return dominant(weights(seed,x,z));}
    public static int dominant(double[] weights){int best=0;for(int i=1;i<3;i++)if(weights[i]>weights[best])best=i;return best;}
    public static int biomeKind(long seed,int x,int y,int z){
        return DescendingChain.contains(seed,x,y,z)?DESCENT:surfaceKind(seed,x,z);
    }
}
