package dev.guogaology.world;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** Reference fingerprint from the 0.7.10 ordered placement calls, before clipping. */
public final class FirLights0711Checks {
    private static long hash;
    private static int writes;

    private static void record(int x,int y,int z,int drop,long state) {
        hash=31*hash+x;
        hash=31*hash+y;
        hash=31*hash+z;
        hash=31*hash+drop;
        hash=31*hash+state;
        writes++;
    }

    private static void inspect(FirLights.Plan plan) {
        for(var band:plan.bands())for(int i=0;i<band.blocks().size();i++) {
            var p=band.blocks().get(i);
            int index=i-2, color=Math.floorMod(band.salt()+i,6);
            long state=index<0||index>=band.digits().size()?color:6+color+6L*band.digits().get(index);
            record(p.x(),p.y(),p.z(),0,state);
        }
        for(var d:plan.decorations())record(d.x(),d.y(),d.z(),d.drop(),d.salt());
    }

    private static void references() {
        for(int i=0;i<16;i++) {
            long salt=WorldNoise.mix(711L+i);
            int dir=(i&1)==0?1:-1, root=dir==1?0:260;
            for(int kind=0;kind<3;kind++)inspect(FirLights.fir(-23,31,salt,root,dir,70,kind==1,kind==2));
            inspect(FirLights.vine(HauntedVines.treePlan(-23,root,31,70,dir,salt),salt,false));
            inspect(FirLights.vine(HauntedVines.plan(-23,root,31,210,dir,salt),salt,true));
        }
        if(writes!=42063||hash!=-5916595758809413398L)throw new AssertionError("layout changed "+writes+" "+hash);
    }

    private static void reuse() throws InterruptedException {
        var plans=new FirLights.Cache<Integer,FirLights.Plan>(2);
        var start=new CountDownLatch(1);
        var builds=new AtomicInteger();
        var outputs=new FirLights.Plan[2];
        var workers=new Thread[2];
        for(int i=0;i<2;i++){
            int lane=i;
            workers[i]=new Thread(()->{
                try { start.await(); } catch(InterruptedException ex) { throw new AssertionError(ex); }
                for(int j=0;j<128;j++)outputs[lane]=plans.get(0,key->{
                    builds.incrementAndGet();
                    return FirLights.fir(17,45,9,43,1,64,false,true);
                });
            });
            workers[i].start();
        }
        start.countDown();
        for(var worker:workers)worker.join();
        if(builds.get()!=1||outputs[0]==null||outputs[0]!=outputs[1])throw new AssertionError("not shared");
        plans.get(1,key->outputs[0]);
        plans.get(2,key->outputs[0]);
        var rebuilt=plans.get(0,key->FirLights.fir(17,45,9,43,1,64,false,true));
        if(rebuilt==outputs[0]||!rebuilt.equals(outputs[0]))throw new AssertionError("eviction or replay");
    }

    public static void main(String[] args) throws Exception {
        references();
        reuse();
        System.out.println("FIR_LIGHTS_0711_OK layouts=80 writes="+writes+" concurrentReads=256");
    }
}
