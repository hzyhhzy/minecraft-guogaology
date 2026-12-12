package dev.guogaology.world;

import java.io.PrintWriter;
import java.util.*;
import dev.guogaology.block.*;
import dev.guogaology.portal.*;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import dev.guogaology.mining.GearData;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Two separate processes, binary JARs and worlds. Never open a player save. */
public final class Compatibility {
    static final BlockPos CHEST=new BlockPos(6,240,6);
    static ItemStack variant(BlockState state,int count){
        var data=BlockItemStateProperties.EMPTY;
        for(var key:state.getProperties())data=data.with(key,state);
        var stack=new ItemStack(state.getBlock(),count);
        stack.set(DataComponents.BLOCK_STATE,data);
        return stack;
    }
    static void put(ServerLevel world,BlockPos pos,BlockState state){
        if(BASELINE)world.setBlock(pos,state,2);
        var old=world.getBlockState(pos);
        check(old.is(state.getBlock()),"type mismatch "+pos+" wanted "+state+" got "+old);
    }
    static void store(ServerLevel world,PrintWriter out) {
        put(world,CHEST,Blocks.CHEST.defaultBlockState());
        var chest=(Container)world.getBlockEntity(CHEST);
        check(chest!=null,"real chest");
        var decor=block("ordinal_bricks");
        var plain=decor.defaultBlockState();
        var special=plain.cycle(plain.getProperties().iterator().next());
        if(BASELINE){
            chest.setItem(0,variant(plain,15));
            chest.setItem(1,variant(special,17));
            var named=variant(plain,3);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("custom/default"));
            chest.setItem(2,named);
            var pick=new ItemStack(item("true_omega_pickaxe"));
            GearData.setCores(pick,List.of(new ItemStack(item("sequence_core_lv3")),new ItemStack(item("lho_trace")),new ItemStack(item("hydra_bud"))));
            pick.setDamageValue(357);
            chest.setItem(3,pick);
            var vanilla=new ItemStack(Items.OAK_LOG,12);
            vanilla.set(DataComponents.CUSTOM_NAME,Component.literal("control"));
            chest.setItem(4,vanilla);
            int slot=5;
            for(String id:List.of("fffz_trace","fos_trace","lho_hydra_psi","lho_hydra_z"))
                chest.setItem(slot++,variant(block(id).defaultBlockState().setValue(AnchoredBlock.STABLE,true)
                    .setValue(AnchoredBlock.ANCHORED,true).setValue(PortableRelicBlock.PLAYER_PLACED,true),11));
            chest.setChanged();
        }
        int[] counts={15,17,3,1,12,11,11,11,11};
        for(int i=0;i<chest.getContainerSize();i++)
            check(chest.getItem(i).getCount()==(i<counts.length?counts[i]:0),"unchanged item count slot "+i);
        check(chest.getItem(0).is(decor.asItem()),"same brick item");
        check(ItemStack.isSameItemSameComponents(chest.getItem(0),new ItemStack(decor))==!BASELINE,"canonical default after upgrade");
        check(chest.getItem(1).get(DataComponents.BLOCK_STATE).apply(plain)==special,"preserved digit");
        check(chest.getItem(2).getHoverName().getString().equals("custom/default"),"preserved custom brick name");
        var pick=chest.getItem(3);
        check(pick.is(item("true_omega_pickaxe"))&&pick.getDamageValue()==357,"tool condition");
        var slots=GearData.cores(pick);
        check(slots.size()==3&&slots.get(0).is(item("sequence_core_lv3"))&&slots.get(1).is(item("lho_trace"))&&slots.get(2).is(item("hydra_bud")),"three socket entries");
        check(chest.getItem(4).is(Items.OAK_LOG)&&chest.getItem(4).getHoverName().getString().equals("control"),"native item");
        int slot=5;
        for(String id:List.of("fffz_trace","fos_trace","lho_hydra_psi","lho_hydra_z")){
            var stack=chest.getItem(slot++);
            check(stack.is(item(id))&&stack.has(DataComponents.BLOCK_STATE)==BASELINE,"presence of source flags "+id);
        }
        out.println("9 occupied chest slots, 92 items: default and numbered bricks, renamed native and custom stacks, 3 cores in worn Omega pick, four legacy LHO stacks");
    }
    static void palette(ServerLevel world,PrintWriter out){
        int i=0;
        for(String key:List.of("giant_laver","christmas_leaves","loquat_leaves","hell_loquat_leaves")){
            var pos=new BlockPos(1+i*3,244,1);
            var leaf=block(key);
            put(world,pos,leaf.defaultBlockState());
            var state=world.getBlockState(pos);
            if(!BASELINE){
                check(state.getValue(LeavesBlock.PERSISTENT)&&!state.getValue(LeavesBlock.WATERLOGGED),"old crown safe "+state);
                var random=net.minecraft.util.RandomSource.create(456);
                for(int j=0;j<8;j++)if(state.isRandomlyTicking())state.randomTick(world,pos,random);
                check(world.getBlockState(pos)==state,"no spontaneous decay");
            }
            i++;
        }
        i=0;
        for(String key:List.of("laver_sapling","dread_sapling","loquat_sapling","hell_loquat_sapling")){
            var pos=new BlockPos(1+i*3,241,3);
            put(world,pos.below(),Blocks.DIRT.defaultBlockState());
            put(world,pos,block(key).defaultBlockState());
            i++;
        }
        i=0;
        for(var face:Direction.Plane.HORIZONTAL){
            var pos=new BlockPos(1+i*3,241,10);
            put(world,pos.below(),Blocks.STONE.defaultBlockState());
            var expected=block("snake_head").defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,face);
            put(world,pos,expected);
            var stored=world.getBlockState(pos);
            check(stored==expected&&stored.getShape(world,pos).bounds().minY==0,"floor head "+face);
            i++;
        }
        int n=0;
        for(var state:block("lho_trace").getStateDefinition().getPossibleStates()){
            var pos=new BlockPos(1+n,240,13);
            put(world,pos,state);
            check(world.getBlockState(pos)==state,"legacy absence flags "+state);
            n++;
        }
        check(n==8,"old absence schema");
        out.println("4 old canopies, 4 saplings, 4 floor orientations, 8 legacy absence states");
    }
    static void furnishings(ServerLevel world,PrintWriter out){
        int x=3;
        for(String wood:List.of("laver","dread")){
            var door=block(wood+"_door").defaultBlockState().setValue(DoorBlock.OPEN,true)
                    .setValue(DoorBlock.FACING,Direction.EAST);
            var lower=new BlockPos(x,230,10);
            put(world,lower.below(),Blocks.STONE.defaultBlockState());
            for(var half:DoubleBlockHalf.values()){
                var at=half==DoubleBlockHalf.LOWER?lower:lower.above();
                var state=door.setValue(DoorBlock.HALF,half);
                put(world,at,state);
                check(world.getBlockState(at)==state,"door state after upgrade "+wood+" "+half);
            }
            for(boolean hanging:List.of(false,true)){
                var at=new BlockPos(x,230,hanging?5:2);
                String name=wood+(hanging?"_hanging_sign":"_sign");
                put(world,hanging?at.above():at.below(),Blocks.STONE.defaultBlockState());
                var sign=block(name).defaultBlockState();
                put(world,at,sign);
                check(world.getBlockEntity(at) instanceof SignBlockEntity,"block entity "+name);
                var entity=(SignBlockEntity)world.getBlockEntity(at);
                for(boolean front:List.of(false,true)){
                    var side=front?SignTextSlot.FRONT:SignTextSlot.BACK;
                    String label=name+(front?" A":" B");
                    var lines=List.of(Component.literal(label),Component.empty(),Component.empty(),Component.empty());
                    if(BASELINE)entity.setText(new SignText(List.copyOf(lines),List.copyOf(lines),DyeColor.CYAN,front),side);
                    var text=entity.getText(side);
                    check(text.getMessages(false).get(0).getString().equals(label)&&text.hasGlowingText()==front,
                            "sign text and glow "+label);
                }
            }
            x+=7;
        }
        var center=new BlockPos(7,218,7);
        if(BASELINE)PortalRitual.fillPortal(world,center,PortalKind.OUTER);
        var gate=PortalState.get(world.getServer()).gateAt(world.dimension().identifier().toString(),center);
        check(gate!=null && gate.kind()==PortalKind.OUTER && PortalRitual.complete(world,gate),
                "active portal and its saved registration survive");
        out.println("Both open doors, four signs with distinct front/back text and glow, active outer gate and registry");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var world=server.overworld();
        store(world,out);
        palette(world,out);
        furnishings(world,out);
        out.println(BASELINE?"Compatibility writer 0.7.12":"Compatibility reader 0.7.13");
    }
}
