package dev.guogaology.world;

import java.io.PrintWriter;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import dev.guogaology.*;
import dev.guogaology.portal.*;
import static dev.guogaology.world.Regression.*;

/** Actual server players with embedded connections, no direct teleports or forced destination chunks. */
public final class Crossings {
    static Map<?,?> map(Class<?> cls,String key) throws Exception{
        var f=cls.getDeclaredField(key);f.setAccessible(true);return (Map<?,?>)f.get(null);
    }
    static final BlockPos origin=new BlockPos(6,180,6);
    static int stage,began;
    static ServerPlayer traveler,other;
    static PortalState.Gate first,second;
    static void enter(ServerPlayer p,BlockPos c) throws Exception{
        p.setPortalCooldown(0);
        p.setPos(c.getX()+.5,c.getY()+.12,c.getZ()+.5);
        PortalTravel.queue(p,c);
        check(map(PortalTravel.class,"PENDING").containsKey(p.getUUID()),"queued at "+c);
    }
    static void idle(ServerPlayer p,BlockPos c) {
        p.setPos(c.getX()+.5,c.getY(),c.getZ()+3.5);
        p.setNoGravity(true);
    }
    static void limits(ServerLevel w) throws Exception{
        var cache=map(PortalPreparation.class,"CACHE");var users=map(PortalPreparation.class,"USERS");
        var samples=new ArrayList<PortalState.Gate>();
        for(int i=0;i<9;i++){
            var g=new PortalState.Gate(w.dimension().identifier().toString(),origin.above(10+i),PortalKind.OUTER);
            samples.add(g);
            PortalPreparation.prewarm(w,g);
        }
        check(cache.size()==8&&cache.containsKey(samples.getFirst())&&!cache.containsKey(samples.getLast()),"no speculative thrashing");
        check(users.size()==9&&users.values().stream().allMatch(n->n.equals(8)),"eight users share nine tickets");
        PortalPreparation.prepare(w,samples.getLast());
        check(cache.size()==8&&cache.containsKey(samples.getLast()),"actual request displaces one speculative request");
        for(var g:samples)PortalPreparation.cancel(g);
        check(cache.isEmpty()&&users.isEmpty(),"all references released");
    }
    static boolean run(MinecraftServer server,PrintWriter out) throws Exception{
        var w=server.overworld();var t=server.getLevel(GuogaologyMod.OUTER);
        int tick=server.getTickCount();var state=PortalState.get(server);
        var pending=map(PortalTravel.class,"PENDING");
        if(stage!=0)check(tick-began<600,"deadline at stage "+stage+" gates="+state.gates()+" player="+traveler.level().dimension()+" pending="+pending.size());
        switch(stage) {
            case 0->{
                limits(w);
                out.println("Eight speculative entries held, ninth prewarm declined, real crossing accepted. Released all references.");
                for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
                    w.setBlock(origin.offset(dx,-1,dz),Blocks.STONE.defaultBlockState(),2);
                    for(int dy=0;dy<=3;dy++)w.setBlock(origin.offset(dx,dy,dz),Blocks.AIR.defaultBlockState(),2);
                }
                PortalRitual.fillPortal(w,origin,PortalKind.OUTER);
                first=PortalRitual.gateAt(w,origin);
                traveler=Fixture.player(w,"PortalWalker");other=Fixture.player(w,"PortalWaiter");
                idle(traveler,origin);idle(other,origin);
                check(PortalRitual.complete(w,first)&&state.gates().size()==1,"only source initially");
                traveler.setPos(8.15,180.1,6.5);
                PortalTravel.queue(traveler,origin.east());
                check(pending.isEmpty(),"frame brush should not trigger");
                enter(traveler,origin);enter(other,origin);
                check(pending.size()==2,"two pending");
                idle(other,origin);
                began=tick;stage++;
            }
            case 1->{
                check(other.level()==w&&!pending.containsKey(other.getUUID()),"withdrawn player stays");
                if(traveler.level()!=t){check(pending.containsKey(traveler.getUUID()),"pending shares request");return false;}
                second=state.gates().stream().filter(g->!g.equals(first)).findFirst().orElseThrow();
                check(pending.isEmpty()&&state.gates().size()==2&&PortalRitual.complete(t,second),"one exit only");
                check(PortalTravel.isSafe(t,traveler.blockPosition()),"safe outer arrival");
                out.println("One entered, one stepped back. Arrived in "+(tick-began)+" ticks, exclusive safe exit "+second.center());
                traveler.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
                enter(traveler,second.center());began=tick;stage++;
            }
            case 2->{
                if(traveler.level()!=w)return false;
                check(pending.isEmpty()&&state.gates().size()==2,"no extra return gate");
                check(PortalTravel.isSafe(w,traveler.blockPosition())&&traveler.blockPosition().distSqr(origin)<=10,"near original");
                out.println("Return uses original exit in "+(tick-began)+" ticks");
                traveler.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
                enter(other,origin);
                w.destroyBlock(origin.east(2),false);
                check(!pending.containsKey(other.getUUID())&&other.level()==w,"source broken cancels crossing");
                began=tick;stage++;
            }
            case 3->{
                if(tick-began<60)return false;
                check(other.level()==w&&pending.isEmpty()&&!state.gates().contains(first),"late completion cannot teleport");
                check(map(PortalPreparation.class,"USERS").isEmpty()&&map(PortalPreparation.class,"CACHE").isEmpty(),"warm-ups released");
                out.println("Source destruction while pending, 60 ticks, no late transfer and no retained tickets.");
                return true;
            }
        }
        return false;
    }
}
