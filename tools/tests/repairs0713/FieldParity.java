package dev.guogaology.world;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.*;

/** Offline comparison, run once with each binary in a fresh JVM. No game or mod-loader dependencies. */
public final class FieldParity {
    static final long START=8657758236076829305L;
    record Cell(int x,int y,int z) {}
    static final ByteBuffer pair=ByteBuffer.allocate(16);
    static void add(MessageDigest hash, long a,long b) {
        pair.clear();
        hash.update(pair.putLong(a).putLong(b).array());
    }
    static void pair(MessageDigest hash,double a,double b) {
        add(hash,Double.doubleToRawLongBits(a),Double.doubleToRawLongBits(b));
    }
    static void chains() throws Exception{
        var hash=MessageDigest.getInstance("SHA-256");
        int count=0,blocks=0,index=0;
        long[] queries=new long[4*17*17];
        var voxels=new LinkedHashMap<Cell,Integer>();
        var brush=new VoxelBrush(-30000,30000,-64,320,-30000,30000,(x,y,z,m)->voxels.put(new Cell(x,y,z),m));
        for(int i=0;i<4;i++) for(int x=-10;x<=6;x++) for(int z=-28;z<=-12;z++){
            long start=System.nanoTime();
            var plan=CliffDescentChains.plan(START+i,x,z);
            queries[index++]=System.nanoTime()-start;
            if(plan==null)continue;
            voxels.clear();
            CliffDescentChains.render(brush,plan);
            count++;blocks+=voxels.size();
            add(hash,i,((long)x<<32)^(z&0xffffffffL));
            add(hash,plan.links(),voxels.size());
            pair(hash,plan.top().x(),plan.top().z());
            pair(hash,plan.bottom().x(),plan.bottom().z());
            pair(hash,plan.top().y(),plan.bottom().y());
            for(var entry:voxels.entrySet()){
                var p=entry.getKey();
                add(hash,((long)p.x<<32)^(p.z&0xffffffffL),((long)p.y<<32)^(entry.getValue()&0xffffffffL));
            }
        }
        System.out.println("sites="+index+" chains="+count+" voxels="+blocks+" hash="+HexFormat.of().formatHex(hash.digest()));
        Arrays.sort(queries);
        System.out.printf(Locale.ROOT,"queryMs total=%.2f p99=%.2f max=%.2f%n",Arrays.stream(queries).sum()/1e6,
            queries[(int)Math.ceil(index*.99)-1]/1e6,queries[index-1]/1e6);
    }
    static void fields() throws Exception{
        var hash=MessageDigest.getInstance("SHA-256");
        int cols=0,points=0;
        var rnd=new Random(713);
        for(long seed:new long[]{START,5542262L,0,-1,Long.MIN_VALUE,Long.MAX_VALUE,987654321,-713}) {
            for(int i=0;i<2048;i++){
                int m=i%2==0?6000:29999900;
                int x=rnd.nextInt(-m,m),z=rnd.nextInt(-m,m);
                double scale=3+rnd.nextDouble()*2000;
                if(WorldNoise.n2(seed,x,z,scale)!=WorldNoise.noise(seed,x/scale,0,z/scale))
                    throw new AssertionError("2D noise no longer matches slice");
                var w=UnderworldRegions.weights(seed,x,z);
                pair(hash,w[0],w[1]);pair(hash,w[2],WorldNoise.n2(seed,x,z,scale));
                boolean hell=i%4!=0;
                var col=TerrainField.column(seed,x,z,hell);
                cols++;
                for(int y=-64;y<=320;y+=8) {
                    pair(hash,col.uncarvedDensity(y),col.density(y));
                    points++;
                }
            }
        }
        System.out.println("columns="+cols+" samples="+points+" hash="+HexFormat.of().formatHex(hash.digest()));
    }
    public static void main(String[] args)throws Exception{
        chains();
        fields();
    }
}
