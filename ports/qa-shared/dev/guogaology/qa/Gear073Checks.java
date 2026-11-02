package dev.guogaology.qa;

import dev.guogaology.GuogaologyMod;
import dev.guogaology.mining.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Exercised only in the two disposable native-client test instances. */
public final class Gear073Checks {
    private static final String STAT = "mining.guogaology.tooltip.stat.";
    private static void expect(boolean ok,String reason) { if (!ok) throw new AssertionError(reason); }
    private static void close(double got,double want,String reason) { expect(Math.abs(got-want)<0.0001,reason+" got "+got+" expected "+want); }
    private static ItemStack item(String id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(GuogaologyMod.id(id))); }
    private static ItemStack core(int type,int level) { return item(EquipmentRules.CORES[type]+(level==1?"":"_lv"+level)); }
    private static String key(Component c) { return c.getContents() instanceof TranslatableContents t?t.getKey():""; }
    private static void attribute(ServerPlayer player,double value) { close(player.getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue(),value,"native submerged attribute"); }

    public static void checkMining(ServerPlayer player) {
        var world=player.level();
        var feet=new BlockPos(24,180,24);
        world.getChunkAt(feet);
        player.setGameMode(GameType.SURVIVAL);
        player.setNoGravity(true);
        player.setPos(feet.getX()+0.5,feet.getY(),feet.getZ()+0.5);
        world.setBlockAndUpdate(feet.below(),Blocks.STONE.defaultBlockState());
        var stone=Blocks.STONE.defaultBlockState();
        var pick=item("true_omega_pickaxe");
        GearData.setCores(pick,List.of(core(0,3)));
        player.setItemSlot(EquipmentSlot.MAINHAND,pick);
        var origin=feet.east(5);
        for (var p:BlockPos.betweenClosed(origin.offset(-3,-4,-3),origin.offset(3,4,3))) world.setBlockAndUpdate(p,stone);
        for (var mode:List.of(GameType.SURVIVAL,GameType.ADVENTURE,GameType.SPECTATOR,GameType.CREATIVE,GameType.SURVIVAL)) {
            player.setGameMode(mode);
            var targets=MiningEffects.previewTargets(world,player,origin,Direction.NORTH,pick);
            expect((!targets.isEmpty())==(mode==GameType.SURVIVAL),"actual stencil cells in "+mode);
        }
        player.setOnGround(true);
        double dry=player.getDestroySpeed(stone);
        expect(dry>1,"working dry pickaxe");
        for (var p:BlockPos.betweenClosed(feet.offset(-1,0,-1),feet.offset(1,2,1))) world.setBlockAndUpdate(p,Blocks.WATER.defaultBlockState());
        player.baseTick(); player.baseTick(); player.setOnGround(true);
        expect(player.isEyeInFluid(FluidTags.WATER),"eyes in real water");
        attribute(player,.2);
        close(player.getDestroySpeed(stone),dry*.2,"underwater without helmet");
        for (int grade=1;grade<=3;grade++) {
            var helmet=item("true_omega_helmet");
            GearData.setCores(helmet,List.of(core(4,grade),core(4,grade)));
            player.setItemSlot(EquipmentSlot.HEAD,helmet);
            ManuscriptEffects.tick(player); ManuscriptEffects.tick(player);
            attribute(player,1);
            player.setOnGround(true);
            close(player.getDestroySpeed(stone),dry,"standing submerged Lv"+grade);
            player.setOnGround(false);
            close(player.getDestroySpeed(stone),dry/5,"swimming submerged Lv"+grade);
        }
        player.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY); ManuscriptEffects.tick(player);
        player.setOnGround(true);
        attribute(player,.2);
        close(player.getDestroySpeed(stone),dry*.2,"unequipped in water");
        player.setGameMode(GameType.CREATIVE);
        player.setNoGravity(false);
        player.getInventory().clearContent();
        System.out.println("GEAR073_MINING_OK dry="+dry+" wet="+dry*.2+" helmet="+dry+" swimming="+dry/5);
    }

    public static int verifyOrder(ItemStack stack,List<Component> lines,int slots) {
        var spec=MiningContent.GEAR.get(stack.getItem());
        int k=spec.kind();
        var order=new ArrayList<String>();
        if (spec.tier()>0) {
            if (k==6) order.add("attack_bonus");
            else {
                if (k<2 || k==7) { order.add("attack"); order.add("attack_speed"); }
                if (stack.isDamageableItem()) order.add("durability");
            }
        }
        for (int i=0;i<order.size();i++) expect(key(lines.get(i+1)).equals(STAT+order.get(i)), "stat immediately after name "+order.get(i));
        expect(slots>order.size(),"slots after stats");
        expect(lines.stream().noneMatch(c -> spec.tier()>0 && key(c).equals("item.durability")),"no duplicate debug durability");
        return order.size();
    }

    private static void checkOutlines(Minecraft client) throws ReflectiveOperationException {
        var player=client.player;
        var controller=client.gameMode;
        var level=client.level;
        var info=client.getConnection().getPlayerInfo(player.getUUID());
        var infoMode=info.getGameMode();
        var controllerMode=controller.getPlayerMode();
        var setMode=net.minecraft.client.multiplayer.PlayerInfo.class.getDeclaredMethod("setGameMode",GameType.class);
        setMode.setAccessible(true);
        var observe=dev.guogaology.client.MiningPatternPreview.class.getDeclaredMethod("observe",Minecraft.class,net.minecraft.world.phys.Vec3.class);
        observe.setAccessible(true);
        var originalHit=client.hitResult;
        var originalTool=player.getMainHandItem();
        var pick=item("true_omega_pickaxe");
        GearData.setCores(pick,List.of(core(0,1)));
        var origin=player.blockPosition().above(1).east(2);
        var below=origin.below();
        var originalTop=level.getBlockState(origin);
        var originalBelow=level.getBlockState(below);
        try {
            player.setItemSlot(EquipmentSlot.MAINHAND,pick);
            level.setBlock(origin,Blocks.STONE.defaultBlockState(),2);
            level.setBlock(below,Blocks.STONE.defaultBlockState(),2);
            client.hitResult=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(origin),Direction.UP,origin,false);
            for (var mode:List.of(GameType.SURVIVAL,GameType.ADVENTURE,GameType.SPECTATOR,GameType.CREATIVE,GameType.SURVIVAL)) {
                setMode.invoke(info,mode);
                controller.setLocalMode(mode);
                var outlines=(List<?>)observe.invoke(null,client,player.position());
                expect(outlines.size()==(mode==GameType.SURVIVAL?2:0),"client rendered stencil in "+mode+" = "+outlines.size());
                expect(dev.guogaology.client.MiningPatternPreview.lastTargets().isEmpty()==(mode!=GameType.SURVIVAL),"cached stencil in "+mode);
            }
        } finally {
            controller.setLocalMode(controllerMode);
            setMode.invoke(info,infoMode);
            player.setItemSlot(EquipmentSlot.MAINHAND,originalTool);
            level.setBlock(origin,originalTop,2); level.setBlock(below,originalBelow,2);
            client.hitResult=originalHit;
            observe.invoke(null,client,player.position());
        }
        System.out.println("GEAR073_CLIENT_OUTLINES_OK");
    }

    public static void checkStats(Minecraft client) throws ReflectiveOperationException {
        checkOutlines(client);
        var sword=item("true_omega_sword");
        GearData.setCores(sword,List.of(core(1,3),core(3,3)));
        sword.setDamageValue(17);
        boolean inner=ManuscriptEffects.deep(client.level);
        sword.set(MiningContent.DEEP,!inner);
        var lines=Screen.getTooltipFromItem(client,sword);
        var atk=lines.get(1);
        var realm=(Component)((TranslatableContents)atk.getContents()).getArgs()[0];
        expect(key(realm).equals(STAT+(inner?"inner":"outer")),"realm from viewer even when item component is stale");
        var number=(Component)((TranslatableContents)realm.getContents()).getArgs()[0];
        expect(number.getStyle().getColor().equals(Component.empty().withStyle(ChatFormatting.AQUA).getStyle().getColor()) && atk.getStyle().getColor().equals(Component.empty().withStyle(ChatFormatting.GRAY).getStyle().getColor()),"number and label colors differ");
        expect(number.getString().equals(inner?"80":"25"),"current realm sword damage "+number.getString());
        expect(lines.get(3).getString().contains("3583/3600 ×64"),"actual remaining vs equivalent wear");
        var other=new ArrayList<Component>(); EquipmentTooltips.appendStats(sword,!inner,other::add);
        expect(other.getFirst().getString().contains(inner?"25":"80"),"opposite realm sword damage");
        var reg=client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var bow=item("true_omega_bow"); bow.enchant(reg.getOrThrow(Enchantments.POWER),5); bow.enchant(reg.getOrThrow(Enchantments.UNBREAKING),3);
        var bowLines=Screen.getTooltipFromItem(client,bow);
        expect(key(bowLines.get(1)).equals(STAT+"attack") && bowLines.get(1).getString().contains("30"),"Power V generic attack row");
        expect(bowLines.get(3).getString().contains("2304/2304 ×4"),"Unbreaking III on bow");
        var helmet=item("true_omega_helmet"); helmet.enchant(reg.getOrThrow(Enchantments.UNBREAKING),3);
        expect(Screen.getTooltipFromItem(client,helmet).get(1).getString().contains("×1.43"),"Unbreaking III armor rule");
        var plain=Screen.getTooltipFromItem(client,item("true_omega_sword"));
        expect(!plain.get(1).getString().contains("(") && !plain.get(1).getString().contains("（") && !plain.get(3).getString().contains("×"),"plain values have no qualifiers");
        System.out.println("GEAR073_TOOLTIP_OK");
    }
}
