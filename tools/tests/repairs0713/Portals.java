package dev.guogaology.world;

import java.util.*;
import java.io.PrintWriter;
import dev.guogaology.GuogaologyBlocks;
import dev.guogaology.portal.*;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import static dev.guogaology.world.Regression.*;

/** Registry-backed, pre-registry and hand-built creative rings, including shared edges. */
public final class Portals {
    static final BlockPos C=new BlockPos(6,215,6);
    static final int Y=C.getY();
    static void place(ServerLevel w, BlockPos c, PortalKind kind, boolean tracked) {
        if(tracked) PortalRitual.fillPortal(w,c,kind);
        else for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++){
            if(Math.abs(x)+Math.abs(z)==4) continue;
            var b=PortalRitual.isFrameOffset(x,z)?GuogaologyBlocks.PORTAL_FRAME:kind.block();
            w.setBlockAndUpdate(c.offset(x,0,z),b.defaultBlockState());
        }
    }
    static int pieces(ServerLevel w,BlockPos c){
        int n=0;
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(Math.abs(x)+Math.abs(z)!=4){
            var s=w.getBlockState(c.offset(x,0,z));
            if(PortalKind.isPortal(s)||s.is(GuogaologyBlocks.PORTAL_FRAME))n++;
        }
        return n;
    }
    static void clear(ServerLevel w,BlockPos c) {
        for(var p:BlockPos.betweenClosed(c.offset(-2,0,-2),c.offset(2,0,2)))
            if(!w.getBlockState(p).isAir())w.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
    }
    static void isolated(ServerLevel w) {
        for(var kind:PortalKind.values())for(boolean registry:List.of(true,false)){
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
                if(Math.abs(x)+Math.abs(z)==4)continue;
                place(w,C,kind,registry);
                check(pieces(w,C)==21,"full portal "+kind);
                w.destroyBlock(C.offset(x,0,z),false);
                check(pieces(w,C)==0,"isolated broken cell "+x+" "+z+" "+kind);
                check(PortalState.get(w.getServer()).gateAt(w.dimension().identifier().toString(),C)==null,"clear registry");
            }
        }
    }
    static void shared(ServerLevel w, PrintWriter out) {
        int total=0, errors=0;
        for(int[] offset:new int[][]{{4,0},{0,4},{-4,0},{0,-4},{4,1},{4,2},{3,3},{-3,-3},{3,-3},{-3,3}}) {
            var q=C.offset(offset[0],0,offset[1]);
            var joint=C.offset(Math.max(-2,Math.min(2,offset[0])),0,Math.max(-1,Math.min(1,offset[1])));
            if(Math.abs(offset[1])==4)joint=C.offset(0,0,offset[1]/2);
            for(int tracking=0;tracking<4;tracking++){
                int errorsHere=0;
                for(var p:List.of(C,q,joint)){
                    place(w,C,PortalKind.OUTER,(tracking&1)!=0);
                    place(w,q,PortalKind.INNER,(tracking&2)!=0);
                    check(pieces(w,C)==21&&pieces(w,q)==21,"setup shared");
                    w.destroyBlock(p,false);total++;
                    if(pieces(w,C)+pieces(w,q)>0){errors++;errorsHere++;}
                    if(!BASELINE){
                        check(PortalState.get(w.getServer()).gateAt(w.dimension().identifier().toString(),C)==null,"removed first");
                        check(PortalState.get(w.getServer()).gateAt(w.dimension().identifier().toString(),q)==null,"removed second");
                    }
                    clear(w,C);clear(w,q);
                }
                if(errorsHere!=0&&Arrays.equals(offset,new int[]{4,0}))out.printf("registry flags %d: %d/3 shared failures%n",tracking,errorsHere);
            }
        }
        out.printf("Shared-edge partials %d/%d%n",errors,total);
        check(BASELINE||errors==0,"shared portal partials");
    }
    static void corners(ServerLevel w, PrintWriter out) {
        place(w,C,PortalKind.INNER,false);
        var other=C.offset(2,0,2);
        w.setBlockAndUpdate(other,GuogaologyBlocks.PORTAL_FRAME.defaultBlockState());
        w.destroyBlock(other,false);
        out.println("Independent portal after unused diagonal frame removal: "+pieces(w,C)+"/21");
        check(BASELINE||pieces(w,C)==21,"corner is not a portal member");
        clear(w,C);
        for(var q:List.of(C.east(5),C.offset(4,0,3),C.offset(4,0,4)))for(int mask=0;mask<4;mask++){
            place(w,C,PortalKind.GUOGAO,(mask&1)!=0);
            place(w,q,PortalKind.GUOGAO,(mask&2)!=0);
            w.destroyBlock(C,false);
            check(pieces(w,C)==0&&pieces(w,q)==21,"adjacent separate portals "+q);
            clear(w,q);
        }
    }
    static void styles(ServerLevel world,PrintWriter out) {
        var player=Fixture.player(world,"Picking");
        player.setPos(6.5,Y,10.5);
        int mismatches=0,written=0;
        var skins=new java.util.HashSet<String>();
        for(var kind:PortalKind.values()){
            var b=kind.block();
            for(int i=0;i<3;i++){
                var state=b.defaultBlockState().setValue(dev.guogaology.block.GuogaologyPortalBlock.STYLE,i);
                world.setBlockAndUpdate(C,state);
                var stack=state.getCloneItemStack(world,C,true);
                skins.add(stack.getHoverName().getString());
                world.destroyBlock(C,false);
                world.setBlockAndUpdate(C.below(),Blocks.STONE.defaultBlockState());
                var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atBottomCenterOf(C),
                    Direction.UP,C.below(),false);
                var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
                player.setItemInHand(hand,stack);
                stack.useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,hit));
                check(world.getBlockState(C).is(b),"pick exact portal ID");
                if(world.getBlockState(C)!=state)mismatches++;
                check(PortalRitual.gateAt(world,C)==null,"a lone block is not a gate");
                world.destroyBlock(C,false);
                written++;
            }
            place(world,C,kind,false);
            check(PortalRitual.gateAt(world,C)!=null,"a complete legacy gate is recognized");
            world.destroyBlock(C,false);
        }
        out.printf("Portal pick/place mismatches %d/%d%n",mismatches,written);
        check(BASELINE||mismatches==0,"retain picked portal appearance");
        out.println("Distinct picked portal names "+skins.size()+"/9");
        check(BASELINE||skins.size()==9,"each picked portal ID and style has its own name");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var w=server.overworld();
        for(int x=-1;x<2;x++)for(int z=-1;z<2;z++)w.getChunk(x,z);
        styles(w,out);
        isolated(w);
        shared(w,out);
        corners(w,out);
        // The last gate's center lies several chunks beyond the first.
        for(int n=0;n<22;n++){
            var p=C.east(n*4);
            w.getChunk((p.getX()+6)>>4,p.getZ()>>4);
            place(w,p,PortalKind.OUTER,n%2==0);
        }
        w.destroyBlock(C,false);
        int left=0;
        for(int n=0;n<22;n++)left+=pieces(w,C.east(n*4));
        out.println("Mixed chain of 22, remaining portal cells per footprint (shared cells count twice): "+left);
        check(BASELINE||left==0,"chain intact pieces");
    }
}
