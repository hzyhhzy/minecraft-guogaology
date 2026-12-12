package dev.guogaology.world;

import dev.guogaology.outer.entity.SeatEntity;
import dev.guogaology.survival.OrchardCompost;
import java.util.*;
import java.io.PrintWriter;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Probe the finished data packs and real block methods on a disposable server. */
public final class Orchard {
    static final BlockPos ORIGIN=new BlockPos(8,224,8);
    static void clear(ServerLevel level) {
        for(var c:BlockPos.betweenClosed(ORIGIN.offset(-5,-1,-5),ORIGIN.offset(5,14,5)))
            if(!level.getBlockState(c).isAir()) level.setBlock(c,Blocks.AIR.defaultBlockState(),2);
        level.setBlockAndUpdate(ORIGIN.below(),Blocks.DIRT.defaultBlockState());
    }
    static void recipes(ServerLevel level,PrintWriter out) {
        var planks=item("laver_planks");
        for(String name:List.of("laver_vein","laver_wood","laver_stripped_log","laver_stripped_wood")){
            var input=CraftingInput.of(1,1,List.of(new ItemStack(item(name))));
            var result=level.recipeAccess().getRecipeFor(RecipeType.CRAFTING,input,level).orElseThrow().value().assemble(input);
            check(result.is(planks)&&result.getCount()==4,"four planks from "+name);
        }
        var nuke=item("nuke_mushroom");
        for(int mask=0;mask<20;mask++) {
            var grid=new ArrayList<ItemStack>();
            for(int i=0;i<9;i++) grid.add(new ItemStack(i%2==0?nuke:(mask>=16&&i/2==mask-16)?
                Items.SUSPICIOUS_SAND:((mask>>(i/2))&1)==0?Items.SAND:Items.RED_SAND));
            var input=CraftingInput.of(3,3,grid);
            var r=level.recipeAccess().getRecipeFor(RecipeType.CRAFTING,input,level);
            check(mask<16 ? r.isPresent()&&r.get().value().assemble(input).is(Items.TNT) : r.isEmpty(),"sand mask "+mask);
        }
        out.println("Recipes: 4 log/wood variants, 16 valid sand mixtures, 4 suspicious sand positions rejected");
    }
    static void seats(ServerLevel level,PrintWriter out) {
        clear(level);
        var a=player(level,"ProbeOne");
        var b=player(level,"ProbeTwo");
        BlockPos p=ORIGIN,q=ORIGIN.east();
        for(String name:List.of("chair","nuke_chair")){
            var chair=block(name).defaultBlockState();
            level.setBlockAndUpdate(p,chair);
            level.setBlockAndUpdate(q,chair);
            check(SeatEntity.sit(level,p,a),"mount "+name);
            check(!SeatEntity.sit(level,p,b),"no second rider");
            check(SeatEntity.sit(level,q,b),"adjacent mount");
            var ride=a.getVehicle();
            var other=b.getVehicle();
            ride.tick();other.tick();
            check(a.isPassenger()&&b.isPassenger(),"stable seats");
            level.destroyBlock(p,false);ride.tick();
            check(!a.isPassenger()&&ride.isRemoved()&&b.isPassenger(),"only removed chair ejects");
            // Same world states as a piston moving the supporting block one cell.
            var resolver=new PistonStructureResolver(level,p,Direction.EAST,true);
            check(resolver.resolve()&&resolver.getToPush().contains(q),"pushable chair");
            level.setBlockAndUpdate(q.east(),chair);
            level.setBlockAndUpdate(q,Blocks.AIR.defaultBlockState());other.tick();
            check(!b.isPassenger()&&other.isRemoved(),"piston displacement");
            check(!SeatEntity.sit(level,q,a),"no invisible seats");
            level.setBlockAndUpdate(q.east(),Blocks.AIR.defaultBlockState());
        }
        out.println("Chairs: both types, adjacent seats, double mount, removal and simulated piston displacement");
    }
    static void growth(ServerLevel level,String family,PrintWriter out) {
        clear(level);
        var p=ORIGIN;
        var sap=block(family+"_sapling").defaultBlockState();
        var log=switch(family){case "dread" -> block("dread_log");case "laver"->block("laver_vein");default->Blocks.OAK_LOG;};
        var leaf=block(family.equals("laver")?"giant_laver":family+"_leaves");
        check(sap.getBlock() instanceof SaplingBlock && sap.isRandomlyTicking(),"native sapling "+family);
        check(sap.canSurvive(level,p),"soil");
        for(var bad: List.of(Blocks.STONE.defaultBlockState(),Blocks.AIR.defaultBlockState(),sap)){
            level.setBlockAndUpdate(p.below(),bad);
            check(!sap.canSurvive(level,p),"invalid support "+bad);
        }
        level.setBlockAndUpdate(p.below(),Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(p,sap);
        level.setBlockAndUpdate(p.below(),Blocks.AIR.defaultBlockState());
        check(level.getBlockState(p).isAir(),"support loss");
        level.setBlockAndUpdate(p.below(),Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(p,sap);
        var box=p.above(2);
        level.setBlockAndUpdate(box,Blocks.CHEST.defaultBlockState());
        var chest=level.getBlockEntity(box);
        var meal=new ItemStack(Items.BONE_MEAL,64);
        for(int i=0;i<16;i++) BoneMealItem.growCrop(meal,level,p);
        check(level.getBlockState(p).is(sap.getBlock())&&chest!=null&&level.getBlockEntity(box)==chest,"blocked tree "+family);
        level.destroyBlock(box,false);
        for(int i=0;i<32&&level.getBlockState(p).is(sap.getBlock());i++) BoneMealItem.growCrop(meal,level,p);
        check(level.getBlockState(p).is(log),"bonemeal trunk "+family);
        int count=0;
        var foliage=new ArrayList<BlockPos>();
        for(var q:BlockPos.betweenClosed(p.offset(-4,0,-4),p.offset(4,13,4))) {
            var state=level.getBlockState(q);
            if (state.is(leaf)){
                count++;
                foliage.add(q.immutable());
                check(!state.getValue(LeavesBlock.PERSISTENT)&&state.getValue(LeavesBlock.DISTANCE)<7,"connected live leaf "+q+" "+state);
            }
        }
        check(count>=10,"leaf count "+family+" = "+count);
        var live=foliage.getFirst();
        var detached=level.getBlockState(live).setValue(LeavesBlock.DISTANCE,7);
        level.setBlock(live,detached,2);
        detached.randomTick(level,live,RandomSource.create(21));
        check(!level.getBlockState(live).is(leaf),"orphan leaf decays");
        clear(level);
        level.setBlockAndUpdate(p,sap);
        var rand=RandomSource.create(132);
        for(int i=0;i<192&&level.getBlockState(p).is(sap.getBlock());i++)
            level.getBlockState(p).randomTick(level,p,rand);
        check(level.getBlockState(p).is(log),"random tick growth "+family);
        out.println(family+": allowed/invalid supports, removal, obstacle, bonemeal, leaf distances, decay, random tick. leaves="+count);
    }
    static void leaf(ServerLevel level,String name,PrintWriter out){
        clear(level);
        var p=ORIGIN;
        var state=block(name).defaultBlockState();
        check(state.getBlock() instanceof LeavesBlock,"leaf class "+name);
        if(!name.equals("dread_leaves")&&!name.equals("y_leaves")) check(state.getValue(LeavesBlock.PERSISTENT),"protect old states "+name);
        check(!state.setValue(LeavesBlock.PERSISTENT,true).isRandomlyTicking(),"persistent");
        check(state.getPistonPushReaction()==Blocks.OAK_LEAVES.defaultBlockState().getPistonPushReaction(),"piston reaction "+name);
        level.setBlockAndUpdate(p,state);
        var resolver=new PistonStructureResolver(level,p.west(),Direction.EAST,true);
        check(resolver.resolve()&&resolver.getToDestroy().contains(p),"leaf destroyed on push "+name);
        check(!state.setValue(LeavesBlock.WATERLOGGED,true).getFluidState().isEmpty(),"contains water "+name);
        var silk=new ItemStack(Items.DIAMOND_HOE);
        silk.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
        for(var stack:List.of(silk,new ItemStack(Items.SHEARS))){
            var drops=Block.getDrops(state,level,p,null,null,stack);
            check(drops.size()==1&&drops.getFirst().is(state.getBlock().asItem())&&drops.getFirst().getCount()==1,"exclusive harvest "+name+" "+drops);
        }
        int saplings=0,ribbons=0;
        if(!name.equals("y_leaves")){
            var sap=name.equals("christmas_leaves")?Items.SPRUCE_SAPLING:item(name.equals("giant_laver")?"laver_sapling":name.replace("leaves","sapling"));
            var ribbon=item("laver_ribbon");
            for(int i=0;i<1024;i++){
                var drops=Block.getDrops(state.setValue(LeavesBlock.PERSISTENT,true),level,p,null);
                for(var drop:drops){
                    if(drop.is(sap))saplings+=drop.getCount();
                    if(drop.is(ribbon))ribbons+=drop.getCount();
                }
                if(name.equals("dread_leaves")){
                    check(drops.size()==1,"single permanent fir drop");
                    var decay=Block.getDrops(state.setValue(LeavesBlock.PERSISTENT,false),level,p,null);
                    check(decay.size()<=1&&decay.stream().allMatch(x->x.is(sap)),"no duplication or leaf rain on decay");
                }
            }
            check(saplings>10&&saplings<105,"sapling loot "+name+" "+saplings);
            if(name.equals("giant_laver"))check(ribbons>10&&ribbons<105,"laver ribbon "+ribbons);
        }
        out.println(name+": waterlogged, piston, shears, Silk Touch OK"+(name.equals("y_leaves")?"":"; per 1024 saplings="+saplings+" ribbons="+ribbons));
    }
    public static void run(MinecraftServer server,PrintWriter out) throws Exception {
        var level=server.overworld();
        level.getChunkAt(ORIGIN);
        recipes(level,out);
        for (var tier:OrchardCompost.values()) for (String name:tier.items) {
            check(new ItemStack(item(name)).has(net.minecraft.core.component.DataComponents.COMPOSTABLE),"compost "+name);
        }
        out.println("16 compostable materials");
        for(var family:List.of("loquat","hell_loquat","laver","dread"))growth(level,family,out);
        for(String name: List.of("loquat_leaves","hell_loquat_leaves","christmas_leaves","giant_laver","dread_leaves","y_leaves"))leaf(level,name,out);
        seats(level,out);
    }
}
