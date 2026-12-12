package dev.guogaology.world;

import dev.guogaology.mining.*;
import java.io.PrintWriter;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Verify the observable item ledger without assuming a particular third-party auto-switcher. */
public final class Belongings {
    private static final BlockPos ORIGIN=new BlockPos(7,208,8);
    static ItemStack reload(ServerLevel level,ItemStack stack){
        var ops=level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops,ItemStack.CODEC.encodeStart(ops,stack).getOrThrow()).getOrThrow();
    }
    static ItemStack stencil(){
        var pick=new ItemStack(MiningContent.TOOLS[4][0]);
        GearData.refresh(pick);
        GearData.setCores(pick,List.of(new ItemStack(item("sequence_core_lv3"))));
        return pick;
    }
    static List<ItemStack> drops(ServerLevel level,ServerPlayer p,Item item){
        return level.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(9),
            e->e.isAlive()&&e.getItem().is(item)).stream().map(ItemEntity::getItem).toList();
    }
    static void checkCargo(ItemStack box,ItemStack flag,int count){
        var cargo=box.get(DataComponents.CONTAINER);
        check(cargo!=null,"missing shulker contents");
        var items=cargo.nonEmptyItemCopyStream().toList();
        check(items.size()==2&&items.get(0).is(Items.DIAMOND)&&items.get(0).getCount()==count,"ore count");
        check(ItemStack.isSameItemSameComponents(items.get(1),flag),"actual in-box banner data");
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        var world=server.overworld();
        var p=player(world,"Surveyor");
        p.setPos(7.5,208,6.5);
        var patterns=world.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
        var flag=Raid.getOminousBannerInstance(patterns);
        check(ItemStack.isSameItemSameComponents(flag,Raid.getOminousBannerInstance(patterns)),"identical raid banners");
        check(ItemStack.isSameItemSameComponents(flag,reload(world,flag)),"saved raid flag");
        var named=flag.copy();
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Test text"));
        check(!ItemStack.isSameItemSameComponents(flag,reload(world,named)),"retain custom data");

        var inv=p.getInventory();
        for(int i=0;i<36;i++)inv.setItem(i,new ItemStack(Items.DIRT,64));
        int slot=(inv.getSelectedSlot()+5)%9;
        var backpack=new ItemStack(Items.DYED_SHULKER_BOX.blue());
        backpack.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND,17),named)));
        inv.setItem(slot,backpack);
        var pick=stencil();
        p.setItemInHand(InteractionHand.MAIN_HAND,pick);
        var targets=MiningEffects.patternTargets(ORIGIN,GearData.miningPattern(pick),4,p.getDirection());
        check(targets.size()==4,"4 additional targets");
        world.setBlock(ORIGIN,Blocks.STONE.defaultBlockState(),2);
        for(var q:targets)world.setBlock(q,Blocks.STONE.defaultBlockState(),2);
        var pos=targets.get(0);
        world.setBlock(pos,Blocks.DYED_SHULKER_BOX.red().defaultBlockState(),2);
        var storage=(ShulkerBoxBlockEntity)world.getBlockEntity(pos);
        storage.setItem(0,new ItemStack(Items.DIAMOND,29));
        storage.setItem(26,flag.copy());
        var preview=MiningEffects.previewTargets(world,p,ORIGIN,p.getDirection(),pick);
        check(preview.size()==3&&!preview.contains(pos),"no container in preview");
        MiningEffects.captureStart(p,ORIGIN);
        check(p.gameMode.destroyBlock(ORIGIN),"mining with a full bag");
        for(var q:targets.subList(1,4))check(world.getBlockState(q).isAir(),"eligible neighbor removed");
        check(world.getBlockEntity(pos)==storage&&storage.getItem(0).getCount()==29,"shulker remains in place");
        check(pick.getDamageValue()==4,"four actual blocks paid for");
        checkCargo(reload(world,inv.getItem(slot)),named,17);
        check(drops(world,p,Items.DYED_SHULKER_BOX.blue()).isEmpty()&&drops(world,p,Items.DYED_SHULKER_BOX.red()).isEmpty(),"no spurious box");
        MiningEffects.captureStart(p,pos);
        check(p.gameMode.destroyBlock(pos),"direct shulker mining");
        var boxes=drops(world,p,Items.DYED_SHULKER_BOX.red());
        check(boxes.size()==1&&boxes.get(0).getCount()==1,"one full shulker dropped");
        checkCargo(reload(world,boxes.get(0)),flag,29);
        check(drops(world,p,Items.DIAMOND).isEmpty(),"no duplicate content");
        out.println("Raid banner round-trip, full bag and 4 paid blocks, 17 retained + 29 dropped in separate containers.");

        world.setBlock(ORIGIN,Blocks.STONE.defaultBlockState(),2);
        for(var q:targets)world.setBlock(q,Blocks.STONE.defaultBlockState(),2);
        int previous=pick.getDamageValue();
        MiningEffects.captureStart(p,ORIGIN);
        var other=new ItemStack(Items.DIAMOND_PICKAXE);
        inv.setItem(19,pick);
        p.setItemInHand(InteractionHand.MAIN_HAND,other);
        check(p.gameMode.destroyBlock(ORIGIN),"complete using the second pick");
        check(other.getDamageValue()==1&&pick.getDamageValue()==previous,"only finishing pick pays");
        for(var q:targets)check(world.getBlockState(q).is(Blocks.STONE),"stale pattern cancelled");
        inv.setItem(19,other);
        var core=item("sequence_core_lv3");
        for(int remaining=1;remaining<=6;remaining++){
            var next=remaining==1?pick:stencil();
            p.setItemInHand(InteractionHand.MAIN_HAND,next);
            next.setDamageValue(next.getMaxDamage()-remaining);
            world.setBlock(ORIGIN,Blocks.DIAMOND_ORE.defaultBlockState(),2);
            for(var q:targets)world.setBlock(q,Blocks.STONE.defaultBlockState(),2);
            int diamonds=drops(world,p,Items.DIAMOND).stream().mapToInt(ItemStack::getCount).sum();
            int cobble=drops(world,p,Items.COBBLESTONE).stream().mapToInt(ItemStack::getCount).sum();
            int cores=drops(world,p,core).stream().mapToInt(ItemStack::getCount).sum();
            MiningEffects.captureStart(p,ORIGIN);
            check(p.gameMode.destroyBlock(ORIGIN),"mine with "+remaining+" durability");
            int mined=(int)targets.stream().filter(q->world.getBlockState(q).isAir()).count();
            int primary=drops(world,p,Items.DIAMOND).stream().mapToInt(ItemStack::getCount).sum()-diamonds;
            int extras=drops(world,p,Items.COBBLESTONE).stream().mapToInt(ItemStack::getCount).sum()-cobble;
            int returned=drops(world,p,core).stream().mapToInt(ItemStack::getCount).sum()-cores;
            out.printf("Wear %d: diamonds %d stone mined %d cobble %d cores %d broken %s%n",
                    remaining,primary,mined,extras,returned,next.isEmpty());
            if(!BASELINE) {
                check(primary==1,"primary ore must drop before tool breaks");
                check(mined==Math.min(4,remaining-1)&&extras==mined,"one use per mined block");
                check(returned==(remaining<=5?1:0),"one core only if broken");
                check(remaining<=5?next.isEmpty():next.getMaxDamage()-next.getDamageValue()==1,"final durability");
            }
        }
        // Aborting, or failing the native operation, must not arm the next direct break.
        var fresh=stencil();
        p.setItemInHand(InteractionHand.MAIN_HAND,fresh);
        for(boolean cancel:List.of(true,false)){
            world.setBlock(ORIGIN,Blocks.STONE.defaultBlockState(),2);
            for(var q:targets)world.setBlock(q,Blocks.STONE.defaultBlockState(),2);
            MiningEffects.captureStart(p,ORIGIN);
            if(cancel)MiningEffects.cancelStart(p);
            else {
                world.setBlock(ORIGIN,Blocks.COMMAND_BLOCK.defaultBlockState(),2);
                check(!p.gameMode.destroyBlock(ORIGIN),"survival cannot break command blocks");
                world.setBlock(ORIGIN,Blocks.STONE.defaultBlockState(),2);
            }
            check(p.gameMode.destroyBlock(ORIGIN),"ordinary mining following cancelled or failed attempt");
            if(!BASELINE)for(var q:targets)check(world.getBlockState(q).is(Blocks.STONE),"cancelled stencil cannot leak into next break");
        }
        checkCargo(reload(world,inv.getItem(slot)),named,17);
        for(int i=0;i<36;i++)if(i!=slot&&i!=19&&i!=inv.getSelectedSlot())
            check(inv.getItem(i).is(Items.DIRT)&&inv.getItem(i).getCount()==64,"unrelated inventory slot "+i);
        out.println("Switch: 0 wear on original, 1 on finisher. Carried shulker contents intact.");
    }
}