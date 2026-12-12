package dev.guogaology.world;

import java.util.*;
import java.io.PrintWriter;
import dev.guogaology.block.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Real stack codecs, block state items, drops and use paths. */
public final class Loot {
    static final BlockPos P=new BlockPos(7,222,7);
    static final BlockState AIR=Blocks.AIR.defaultBlockState();
    static ItemStack reload(ServerLevel level,ItemStack s) {
        var ops=level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var tag=ItemStack.CODEC.encodeStart(ops,s).getOrThrow();
        return ItemStack.CODEC.parse(ops,tag).getOrThrow();
    }
    static BlockItemStateProperties props(BlockState s) {
        var props=BlockItemStateProperties.EMPTY;
        for(var property:s.getProperties())props=props.with(property,s);
        return props;
    }
    static boolean same(ItemStack a,ItemStack b){
        return ItemStack.isSameItemSameComponents(a,b);
    }
    static ItemStack old(BlockState s) {
        var stack=new ItemStack(s.getBlock(),5);
        stack.set(DataComponents.BLOCK_STATE,props(s));
        return stack;
    }
    static void variants(ServerLevel level,PrintWriter out) {
        var normal=new ItemStack(Items.DIAMOND_PICKAXE);
        var silk=normal.copy();
        silk.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
        int blocks=0, split=0, merged=0, count=0, checkedDrops=0;
        for(Block b:BuiltInRegistries.BLOCK) {
            if(!(b instanceof StatefulDecorBlock block))continue;
            var def=b.defaultBlockState();
            var base=new ItemStack(b);
            var picked=block.getCloneItemStack(level,P,def,true);
            blocks++;
            boolean different=!same(picked,base);
            if(different)split++;
            if(!BASELINE)check(!different,"base stack "+def);
            var restored=reload(level,old(def));
            if(same(restored,base))merged++;
            if(!BASELINE)check(same(restored,base)&&restored.getCount()==5,"migrate default "+b);
            var named=old(def);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Test"));
            var namedReload=reload(level,named);
            check(!same(namedReload,base)&&namedReload.getHoverName().getString().equals("Test"),"custom name");
            var unknown=old(def);
            var x=new HashMap<>(unknown.get(DataComponents.BLOCK_STATE).properties());
            x.put("foreign","saved");
            unknown.set(DataComponents.BLOCK_STATE,new BlockItemStateProperties(x));
            check(same(reload(level,unknown),unknown),"custom variant");
            for(var state:b.getStateDefinition().getPossibleStates()) {
                BlockState portable=state;
                if(b instanceof TuringTapeBlock)portable=def.setValue(TuringTapeBlock.INK,state.getValue(TuringTapeBlock.INK));
                var clone=block.getCloneItemStack(level,P,state,true);
                var component=clone.getOrDefault(DataComponents.BLOCK_STATE,BlockItemStateProperties.EMPTY);
                check(component.apply(def)==portable,"state round trip "+state+" "+component);
                check(same(clone,reload(level,old(portable))),"old variant reload "+portable);
                check(same(clone,reload(level,clone)),"save variant "+portable);
                if(portable!=def)check(!same(clone,base),"nondefault distinguishable "+state);
                count++;
                if(b instanceof GuogaologyPortalFrameBlock||b instanceof GuogaologyPortalBlock) {
                    check(Block.getDrops(state,level,P,null,null,silk).isEmpty(),"active frame not lootable");
                    continue;
                }
                for(var tool:List.of(normal,silk)) {
                    var drops=Block.getDrops(state,level,P,null,null,tool);
                    var expected=(tool==normal && b instanceof EmojiLanternBlock)
                        ?block.getCloneItemStack(level,P,state.setValue(EmojiLanternBlock.PART,27),false):clone;
                    check(drops.size()==1 && drops.getFirst().getCount()==1 && same(drops.getFirst(),expected),
                        "one preserved variant "+state+" "+drops);
                    checkedDrops++;
                }
            }
        }
        out.printf("Variant IDs %d / split default %d / old defaults compatible %d / states %d / survival + silk loot %d%n",
            blocks,split,merged,count,checkedDrops);
        check(blocks>=20 && count>1600,"variant coverage");
        var vanilla=old(Blocks.OAK_LOG.defaultBlockState());
        check(same(vanilla,reload(level,vanilla)),"vanilla unaffected");
    }
    static BlockHitResult hit(BlockPos pos, Direction face) {
        return new BlockHitResult(Vec3.atCenterOf(pos).relative(face,.5),face,pos,false);
    }
    static void clear(ServerLevel level) {
        for(var p:BlockPos.betweenClosed(P.offset(-3,-3,-3),P.offset(3,3,3)))
            if(!level.getBlockState(p).isAir())level.setBlockAndUpdate(p,AIR);
    }
    static void anchors(ServerLevel level,PrintWriter out) {
        var player=player(level,"Collector");
        var crystal=block("ordinal_crystal");
        var pick=new ItemStack(Items.IRON_PICKAXE);
        int preserved=0,stackable=0,oldPlain=0;
        for(String name:List.of("fffz_trace","fos_trace","lho_hydra_psi","lho_hydra_z")) {
            var block=(AnchoredBlock)block(name);
            var natural=block.defaultBlockState();
            var original=new ItemStack(block);
            var placed=natural.setValue(AnchoredBlock.STABLE,true).setValue(PortableRelicBlock.PLAYER_PLACED,true);
            for(boolean color:List.of(false,true)) {
                var legacy=old(placed.setValue(AnchoredBlock.ANCHORED,color));
                var restored=reload(level,legacy);
                if(same(restored,original))oldPlain++;
                if(!BASELINE)check(same(restored,original)&&restored.getCount()==5,"old placement flags "+name);
                clear(level);
                player.setPos(7.5,222,11.5);
                player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                level.setBlockAndUpdate(P,natural);
                check(Block.getDrops(natural,level,P,null,player,pick).isEmpty(),"unstable cannot be taken");
                var source=P.offset(2,-2,2);
                level.setBlockAndUpdate(source,crystal.defaultBlockState());
                var colored=level.getBlockState(P);
                check(colored.getValue(AnchoredBlock.ANCHORED),"field colors corner "+name);
                var drops=Block.getDrops(colored,level,P,null,player,pick);
                check(drops.size()==1,"corner protected "+name);
                if(same(drops.getFirst(),original))stackable++;
                if(!BASELINE)check(same(drops.getFirst(),original),"loot matches unpatched "+name);
                level.setBlockAndUpdate(source,AIR);
                check(level.getBlockState(P)==natural,"release tint "+name);
                level.setBlockAndUpdate(P,AIR);
                if(color)level.setBlockAndUpdate(source,crystal.defaultBlockState());
                level.setBlockAndUpdate(P.below(),Blocks.STONE.defaultBlockState());
                player.setItemInHand(InteractionHand.MAIN_HAND,restored);
                var r=restored.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit(P.below(),Direction.UP)));
                var state=level.getBlockState(P);
                check(r.consumesAction()&&state.is(block)&&PortableRelicBlock.placed(state)&&AnchoredBlock.stable(state),"permanent placement "+name);
                if(!BASELINE)check(state.getValue(AnchoredBlock.ANCHORED)==color,"recompute local tint");
                level.setBlockAndUpdate(source,AIR);
                check(Block.getDrops(level.getBlockState(P),level,P,null,player,pick).size()==1,"placed item survives");
            }
            clear(level);
            level.setBlockAndUpdate(P,natural);
            for(InteractionHand hand:InteractionHand.values()) {
                player.setItemInHand(hand,new ItemStack(crystal));
                for(int d=2;d<=3;d++) {
                    player.setPos(P.getX()+.5+d,P.getY()+d,P.getZ()+.5+d);
                    check(OrdinalAnchoring.protects(level,P)==(d==2),"held field radius "+d+hand);
                    check(!level.getBlockState(P).getValue(AnchoredBlock.ANCHORED),"held does not dye");
                }
                player.setItemInHand(hand,ItemStack.EMPTY);
            }
            if(block instanceof AbsenceBlock) {
                for(Direction face:Direction.values()) {
                    clear(level);
                    player.setPos(7.5,222,11.5);
                    player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(crystal));
                    level.setBlockAndUpdate(P,natural);
                    var hr=hit(P,face);
                    var r=natural.useWithoutItem(level,player,hr);
                    if(!r.consumesAction())player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hr));
                    if(level.getBlockState(P).is(block)&&level.getBlockState(P.relative(face)).is(crystal)
                            &&level.getBlockState(P).getValue(AnchoredBlock.ANCHORED))preserved++;
                }
                clear(level);
                player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                level.setBlockAndUpdate(P,natural);
                natural.useWithoutItem(level,player,hit(P,Direction.EAST));
                check(level.getBlockState(P).isAir(),"bare interaction still vanishes");
            }
        }
        out.printf("LHO: reloaded stackable %d/8, stabilized drops stackable %d/8, crystal placement from outside radius %d/12%n",
            oldPlain,stackable,preserved);
        check(BASELINE||preserved==12,"crystal placement along all faces");
    }
    static void wallHead(ServerLevel level,PrintWriter out) {
        var p=player(level,"Decor");
        p.setPos(7.5,222,11.25);
        var head=block("snake_head");
        var facing=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        var wall=head.getStateDefinition().getProperty("wall");
        check(BASELINE?wall==null:wall!=null&&!((Boolean)head.defaultBlockState().getValue(wall)),"original floor default");
        int flush=0,floors=0;
        for(int yaw=0;yaw<360;yaw+=90){
            p.setYRot(yaw);
            for(Direction face:Direction.values()){
                if(face==Direction.DOWN)continue;
                clear(level);
                level.setBlockAndUpdate(P,Blocks.STONE.defaultBlockState());
                var stack=new ItemStack(head);
                p.setItemInHand(InteractionHand.MAIN_HAND,stack);
                stack.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(P,face)));
                var pos=P.relative(face);
                var state=level.getBlockState(pos);
                check(stack.isEmpty()&&state.is(head),"valid decoration placement "+face);
                var shape=state.getShape(level,pos).bounds();
                check(shape.equals(state.getCollisionShape(level,pos).bounds()),"matching outline and collision");
                if(face==Direction.UP){
                    check(shape.minY==0&&shape.maxY==.5&&state.getValue(facing)==p.getDirection().getOpposite(),"unchanged floor placement");
                    floors++;
                }else{
                    var axis=face.getAxis();
                    boolean contact=face.getAxisDirection()==Direction.AxisDirection.POSITIVE?shape.min(axis)==0:shape.max(axis)==1;
                    if(contact&&shape.minY==.25&&shape.maxY==.75&&state.getValue(facing)==face)flush++;
                    if(!BASELINE){
                        check((Boolean)state.getValue(wall),"wall facing "+face);
                        var rotated=state.rotate(Rotation.CLOCKWISE_90);
                        check((Boolean)rotated.getValue(wall)&&rotated.getValue(facing)==face.getClockWise(),"wall rotation");
                    }
                }
                var drops=Block.getDrops(state,level,pos,null,p,new ItemStack(Items.DIAMOND_PICKAXE));
                check(drops.size()==1&&same(drops.getFirst(),new ItemStack(head)),"wall and floor items stack");
            }
        }
        clear(level);
        out.printf("Snake head flush wall placements %d/16, retained floor facings %d/4%n",flush,floors);
        check(flush==(BASELINE?0:16)&&floors==4,"wall alignment");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var level=server.overworld();
        variants(level,out);
        anchors(level,out);
        wallHead(level,out);
    }
}
