package dev.guogaology.world;

import java.io.PrintWriter;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

public final class Doors {
    static final BlockPos BASE=new BlockPos(8,216,8);
    record Snapshot(boolean consumed,int remaining,boolean lower,boolean upper,
                    boolean blocked,boolean wet,boolean intersect,int drops){}
    static Snapshot use(ServerLevel w,ServerPlayer player,Item door,Block top,boolean jump,boolean cutHigh) {
        var floor=BASE.below();
        var box=new AABB(BASE).inflate(2);
        for(int h=3;h>=0;h--)w.setBlock(BASE.above(h),Blocks.AIR.defaultBlockState(),3);
        w.setBlock(floor,Blocks.STONE.defaultBlockState(),3);
        w.setBlock(BASE.above(),top.defaultBlockState(),3);
        for(var e:w.getEntitiesOfClass(ItemEntity.class,box))e.discard();
        player.setYRot(180);
        player.setPos(8.5,jump?217.08:216,jump?8.81:10.5);
        var stack=new ItemStack(door,2);
        player.setItemInHand(InteractionHand.MAIN_HAND,stack);
        var hit=new BlockHitResult(Vec3.atCenterOf(floor).relative(Direction.UP,.5),Direction.UP,floor,false);
        boolean consumed=stack.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction();
        BlockState a=w.getBlockState(BASE),b=w.getBlockState(BASE.above());
        boolean lo=a.is(((BlockItem)door).getBlock()) && a.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER;
        boolean hi=b.is(((BlockItem)door).getBlock()) && b.getValue(DoorBlock.HALF)==DoubleBlockHalf.UPPER;
        boolean intersect=!w.noCollision(player,player.getBoundingBox());
        player.setPos(8.5,216,10.5);
        if(lo)check(player.gameMode.destroyBlock(cutHigh?BASE.above():BASE),"break placed door");
        int count=0;
        for(var e:w.getEntitiesOfClass(ItemEntity.class,box))if(e.getItem().is(door))count+=e.getItem().getCount();
        if(lo)check(w.getBlockState(BASE).isAir() && w.getBlockState(BASE.above()).isAir(),"no spare half");
        return new Snapshot(consumed,stack.getCount(),lo,hi,b.is(Blocks.STONE),!b.getFluidState().isEmpty(),intersect,count);
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var w=server.overworld();var p=player(w,"DoorTester");
        var both=List.of(item("laver_door"),item("dread_door"));
        check(Items.OAK_DOOR instanceof DoubleHighBlockItem,"native item");
        for(var door:both) {
            out.println(door+" / "+door.getClass().getSimpleName());
            check((door instanceof DoubleHighBlockItem)!=BASELINE,"double-height item parity");
        }
        for(var top:List.of(Blocks.AIR,Blocks.STONE,Blocks.WATER,Blocks.POWDER_SNOW,Blocks.VINE))
          for(boolean jump:List.of(false,true)) for(boolean high:List.of(false,true)) {
            var control=use(w,p,Items.OAK_DOOR,top,jump,high);
            if(!high)out.println("oak top="+top+" jumped="+jump+" "+control);
            if(control.lower())check(control.upper() && control.drops()==1,"one native drop");
            for(var door:both) {
                var test=use(w,p,door,top,jump,high);
                if(!control.equals(test))out.println("different "+door+" "+test);
                if(!BASELINE)check(test.equals(control),"door control "+top+" jump="+jump+" high="+high);
            }
          }
    }
}
