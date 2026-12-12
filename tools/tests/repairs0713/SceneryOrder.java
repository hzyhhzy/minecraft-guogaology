package dev.guogaology.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.state.BlockState;

import java.io.DataOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

import static dev.guogaology.world.Regression.check;

/** Compare isolated draw plans only. Worker threads never read or mutate live level chunks. */
public final class SceneryOrder {
    private record Tile(long seed, boolean underworld, int x, int z) {
        SceneryBrush layer(int pass, List<Write> output) {
            int x0=x*16, z0=z*16;
            return new SceneryBrush(x0,x0+15,z0,z0+15,(a,b,c,state)->{
                if ((a >> 4) != x || (c >> 4) != z) throw new AssertionError("unclipped write "+this);
                output.add(new Write(pass,BlockPos.asLong(a,b,c),state));
            });
        }
        List<Write> plan() {
            var writes=new ArrayList<Write>();
            NaturalScenery.render(seed,underworld,layer(0,writes),layer(1,writes),layer(2,writes));
            return writes;
        }
    }
    private record Write(int layer, long position, BlockState state) {}

    private static void window(Set<Tile> tiles,long seed,boolean below,int x,int z) {
        for(int a=-1;a<=1;a++) for(int b=-1;b<=1;b++)
            tiles.add(new Tile(seed,below,(x>>4)+a,(z>>4)+b));
    }

    public static void run(MinecraftServer ignored, PrintWriter out) throws Exception {
        long seed=366463662478991712L;
        var tiles=new LinkedHashSet<Tile>();
        // Include vertical and shoreline tables, stepped offices and biome boundaries.
        // Mix the same block columns across the two realms and across distinct seeds.
        for(long s:new long[]{seed,42L,-115L}) {
            window(tiles,s,false,-969,-910);
            window(tiles,s,false,-720,-757);
            window(tiles,s,false,613,-942);
            window(tiles,s,false,-1058,-29);
            window(tiles,s,true,-969,-910);
            window(tiles,s,true,613,-942);
        }
        var expected=new LinkedHashMap<Tile,List<Write>>();
        var hash=MessageDigest.getInstance("SHA-256");
        long writes=0;
        int active=0;
        try(var data=new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(),hash))){
            for(var tile:tiles){
                var plan=tile.plan();
                expected.put(tile,plan);
                data.writeLong(tile.seed);
                data.writeBoolean(tile.underworld);
                data.writeInt(tile.x);
                data.writeInt(tile.z);
                data.writeInt(plan.size());
                for(var pos:plan){
                    data.writeByte(pos.layer);
                    data.writeLong(pos.position);
                    data.writeUTF(pos.state.toString());
                }
                writes+=plan.size();
                if(!plan.isEmpty())active++;
            }
        }
        check(tiles.size()==162 && active>=30 && writes>10000,"meaningful concurrency sample");
        out.printf(Locale.ROOT,"Serial %d tiles, %d active, %d writes, hash %s%n",
                   tiles.size(),active,writes,HexFormat.of().formatHex(hash.digest()));
        SceneryPlacement.clearCache();
        // Begin with one contested cell, then three different traversal orders.
        // Include cache eviction while other workers are still computing proposals.
        var order=new ArrayList<>(tiles);
        var start=new CountDownLatch(1);
        var jobs=new ArrayList<Future<Integer>>();
        var pool=Executors.newFixedThreadPool(3);
        try{
            for(int worker=0;worker<3;worker++){
                int index=worker;
                jobs.add(pool.submit(()->{
                    var path=new ArrayList<>(order);
                    if(index==1)Collections.reverse(path.subList(1,path.size()));
                    if(index==2)Collections.shuffle(path.subList(1,path.size()),new Random(713));
                    start.await();
                    for(int i=0;i<path.size();i++){
                        if(index==1 && i>0 && i%41==0)SceneryPlacement.clearCache();
                        var tile=path.get(i);
                        if(!expected.get(tile).equals(tile.plan()))
                            throw new AssertionError("draw plan changed for "+tile+" on worker "+index);
                    }
                    return path.size();
                }));
            }
            start.countDown();
            for(var job:jobs)check(job.get(120,TimeUnit.SECONDS)==tiles.size(),"full parallel traversal");
        }finally{
            pool.shutdownNow();
        }
        out.printf(Locale.ROOT,"Three workers, %d tile replays, %d writes match by layer, order, position and state%n",
                   3*tiles.size(),3*writes);
    }
}
