package dev.guogaology.world;

import dev.guogaology.GuogaologyMod;
import dev.guogaology.portal.*;
import java.io.PrintWriter;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import static dev.guogaology.world.Regression.*;

/** Cold generation and reuse timing. Server-thread preparation and elapsed time are NOT interchangeable. */
public final class Transit {
    static int route,tick,waits;
    static long start,begin,slowest,total;
    static ServerLevel source,dest;
    static PortalState.Gate gate;
    static BlockPos exit;
    static boolean warm;
    static String label;
    static long mark;
    static long worstGap;
    public static boolean run(MinecraftServer server,PrintWriter out) {
        if(gate==null) {
            ServerLevel[] levels={server.overworld(),server.getLevel(GuogaologyMod.OUTER),
                    server.getLevel(GuogaologyMod.DIMENSION),server.getLevel(GuogaologyMod.GUOGAO)};
            int[] src={2,3,2,1,0,1}, dst={1,2,3,2,1,0};
            if(route==src.length)return true;
            source=levels[src[route]];dest=levels[dst[route]];
            int i=2371+route*1327;
            var origin=new BlockPos(i,82,-i-38);
            var kind=switch(Math.max(src[route],dst[route])) {
               case 1->PortalKind.OUTER;case 2->PortalKind.INNER;default->PortalKind.GUOGAO;
            };
            label=src[route]+"->"+dst[route];
            gate=new PortalState.Gate(source.dimension().identifier().toString(),origin,kind);
            var center=PortalTravel.scaledPosition(net.minecraft.world.phys.Vec3.atCenterOf(origin),source.dimension(),dest.dimension());
            if(!warm){
                check(dest.getChunkSource().getChunkNow((int)Math.floor(center.x)>>4,(int)Math.floor(center.z)>>4)==null,"not cold "+label);
            }
            tick=server.getTickCount();waits=0;slowest=total=worstGap=0;
            start=mark=System.nanoTime();
        }
        long now=System.nanoTime();
        worstGap=Math.max(worstGap,now-mark);mark=now;
        var result=PortalPreparation.prepare(source,gate);
        long call=System.nanoTime()-now;
        if(waits==0)begin=call;
        slowest=Math.max(slowest,call);total+=call;
        check(result.status()!=PortalPreparation.Status.FAILED && server.getTickCount()-tick<=605,
              "failed "+label+" at "+(server.getTickCount()-tick));
        if(result.status()==PortalPreparation.Status.WAITING){
            waits++;
            return false;
        }
        out.printf(Locale.ROOT,"%s %s ticks=%d first=%.3f peak=%.3f total=%.3f elapsed=%.3f gap=%.3f ms exit=%s%n",
                label,warm?"reuse":"cold",waits,begin/1e6,slowest/1e6,total/1e6,(System.nanoTime()-start)/1e6,worstGap/1e6,result.exit());
        check(PortalRitual.complete(dest,new PortalState.Gate(dest.dimension().identifier().toString(),result.exit(),gate.kind())),"complete usable ring "+label);
        if(dest==server.getLevel(GuogaologyMod.DIMENSION))check(result.exit().getY()<=200,"inner Y cap");
        if(warm) {
            check(exit.equals(result.exit()),"reuse "+label);
            route++;
        } else {
            exit=result.exit();
            if(!BASELINE) check(waits>0&&begin<250_000_000L,"cold call must not wait for generation: "+label);
        }
        PortalPreparation.cancel(gate);
        gate=null;
        warm=!warm;
        return false;
    }
}
