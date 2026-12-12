package dev.guogaology.world;

import dev.guogaology.mining.*;
import java.io.PrintWriter;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

public final class Equipment {
    static final BlockPos spot=new BlockPos(6,208,6);
    static ItemStack sword(int tier){
        ItemStack stack=new ItemStack(MiningContent.TOOLS[tier][1]);
        GearData.refresh(stack);
        return stack;
    }

    static void testStats(PrintWriter out) {
        for(int digit=0;digit<=9;digit++) for(int kind=0;kind<2;kind++){
            var tool=new ItemStack(MiningContent.TOOLS[0][kind]);
            tool.set(MiningContent.DIGIT,(double)digit);
            GearData.refresh(tool);
            for(boolean deep:List.of(false,true)){
                var stats=new ArrayList<Component>();
                var before=tool.copy();
                EquipmentTooltips.appendStats(tool,deep,stats::add);
                if(BASELINE){check(stats.isEmpty(),"prior digit exclusion");continue;}
                check(stats.size()==3,"digit rows "+stats);
                check(ItemStack.isSameItemSameComponents(before,tool),"read only");
                for(int n=0;n<3;n++){
                    var row=(TranslatableContents)stats.get(n).getContents();
                    String key=List.of("attack","attack_speed","durability").get(n);
                    check(row.getKey().equals("mining.guogaology.tooltip.stat."+key),"row "+key);
                    var arg=(Component)row.getArgs()[0];
                    String expected=switch(n){
                        case 0 -> EquipmentTooltipRules.number(EquipmentRules.baseAttack(0,kind,digit));
                        case 1 -> EquipmentTooltipRules.number(EquipmentRules.meleeAttackSpeed(kind));
                        default -> tool.getMaxDamage()+"/"+tool.getMaxDamage();
                    };
                    check(arg.getString().equals(expected)&&arg.getStyle().getColor()!=null,"stat "+arg+" "+expected);
                }
            }
        }
        for(int tier=1;tier<=4;tier++)for(int kind=2;kind<=5;kind++){
            var armor=new ItemStack(MiningContent.TOOLS[tier][kind]);
            var stats=new ArrayList<Component>();
            EquipmentTooltips.appendStats(armor,false,stats::add);
            if(BASELINE){check(stats.size()==1,"prior armor exclusion");continue;}
            check(stats.size()==2,"armor stats "+stats);
            var row=(TranslatableContents)stats.getFirst().getContents();
            check(row.getKey().equals("mining.guogaology.tooltip.stat.armor"),"armor label");
            var args=row.getArgs();
            check(((Component)args[0]).getString().equals(EquipmentTooltipRules.number(EquipmentRules.nativeArmor(tier,kind))),"armor value");
            check(((Component)args[1]).getString().equals(EquipmentTooltipRules.number(EquipmentRules.nativeToughness(tier,kind))),"armor toughness");
        }
        out.println("Stats: 2 x 10 digits x 2 realms, 16 armor pieces");
    }

    static void cutting(ServerLevel level, ServerPlayer p, ServerPlayer b,PrintWriter out)throws Exception{
        var web=Blocks.COBWEB.defaultBlockState();
        var vanilla=new ItemStack(Items.IRON_SWORD);
        var sweep=Player.class.getDeclaredMethod("isSweepAttack",boolean.class,boolean.class,boolean.class);
        sweep.setAccessible(true);
        p.setOnGround(true);p.setSpeed(.1f);p.setDeltaMovement(Vec3.ZERO);
        p.setItemInHand(InteractionHand.MAIN_HAND,vanilla);
        check((boolean)sweep.invoke(p,true,false,false),"vanilla positive sweep control");
        for(int tier=0;tier<=4;tier++){
            var tool=sword(tier);
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,tool);
            p.setOnGround(true);p.setSpeed(.1f);
            check(tool.is(ItemTags.SWORDS),"native sword tag "+tier);
            check((boolean)sweep.invoke(p,true,false,false)&&!(boolean)sweep.invoke(p,false,false,false),"native sweep "+tier);
            check(tool.canDestroyBlock(web,level,spot,p),"survival");
            var drops=Block.getDrops(web,level,spot,null,p,tool);
            var correct=tool.isCorrectToolForDrops(web);
            var speed=tool.getDestroySpeed(web);
            if(!BASELINE){
                check(correct && speed==vanilla.getDestroySpeed(web),"web tool "+tier);
                check(drops.size()==1&&drops.getFirst().is(Items.STRING),"string drops "+tier+" "+drops);
                for(var block: List.of(Blocks.SHORT_GRASS,Blocks.OAK_LEAVES,Blocks.STONE,Blocks.BAMBOO,Blocks.DIRT)){
                    check(tool.getDestroySpeed(block.defaultBlockState())==vanilla.getDestroySpeed(block.defaultBlockState()),"native rule "+block);
                }
                tool.mineBlock(level,web,spot,p);
                check(tool.getDamageValue()==2,"sword mining damage "+tool.getDamageValue());
                tool.mineBlock(level,Blocks.SHORT_GRASS.defaultBlockState(),spot,p);
                check(tool.getDamageValue()==2,"no wear on zero-hardness block");
                boolean used=tool.hurtEnemy(b,p);
                if(used)tool.postHurtEnemy(b,p);
                check(used&&tool.getDamageValue()==3,"sword attack damage "+tool.getDamageValue());
                var pick=new ItemStack(MiningContent.TOOLS[tier][0]);
                pick.mineBlock(level,Blocks.STONE.defaultBlockState(),spot,p);
                check(pick.getDamageValue()==1,"pick mining wear");
                used=pick.hurtEnemy(b,p);
                if(used)pick.postHurtEnemy(b,p);
                check(used&&pick.getDamageValue()==3,"pick attack wear "+pick.getDamageValue());
            }
            p.setGameMode(GameType.CREATIVE);
            boolean creative=tool.canDestroyBlock(web,level,spot,p);
            out.println("Tier "+tier+" sweep=true web speed="+speed+" correct="+correct+" loot="+drops+" creative="+creative);
            check(creative==BASELINE,"creative rule "+tier);
            p.setGameMode(GameType.SURVIVAL);
        }
        var helmet=new ItemStack(MiningContent.TOOLS[4][2]);
        helmet.mineBlock(level,web,spot,p);
        boolean used=helmet.hurtEnemy(b,p);
        if(used)helmet.postHurtEnemy(b,p);
        out.println("Wielded helmet wear="+helmet.getDamageValue());
        check(BASELINE?helmet.getDamageValue()>0:helmet.getDamageValue()==0,"held armor wear");
    }

    static int drops(ServerLevel level, ServerPlayer p, Item core) {
        int n=0;
        for(var e:level.getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(4)))
            if (e.getItem().is(core)) n+=e.getItem().getCount();
        return n;
    }
    static void breaks(ServerLevel level, ServerPlayer p, ServerPlayer b, PrintWriter out) {
        var power=item("power_tower_core");
        var control=new ItemEntity(level,p.getX(),p.getY()+.5,p.getZ(),new ItemStack(power));
        check(level.addFreshEntity(control)&&drops(level,p,power)==1,"positive control: tracked drop");
        control.discard();
        check(drops(level,p,power)==0,"positive control: removed");
        for (String mode: List.of("slot","hand","attack","mine","server")) {
            var tool=sword(4);
            GearData.setCores(tool,List.of(new ItemStack(power),ItemStack.EMPTY,new ItemStack(power)));
            p.setItemInHand(InteractionHand.MAIN_HAND,tool);
            int before=drops(level,p,power);
            tool.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
            check(drops(level,p,power)==before,"damage without breaking");
            p.setGameMode(GameType.CREATIVE);
            tool.setDamageValue(tool.getMaxDamage()-1);
            tool.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
            check(!tool.isEmpty()&&drops(level,p,power)==before,"creative no drop");
            p.setGameMode(GameType.SURVIVAL);
            switch(mode){
                case "server" -> tool.hurtAndBreak(1,level,p,ignored->{});
                case "hand" -> tool.hurtAndBreak(1,p,InteractionHand.MAIN_HAND);
                case "attack" -> { if(tool.hurtEnemy(b,p))tool.postHurtEnemy(b,p); }
                case "mine" -> tool.mineBlock(level,Blocks.STONE.defaultBlockState(),spot,p);
                default -> tool.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
            }
            int delta=drops(level,p,power)-before;
            out.println("Break: "+mode+" empty="+tool.isEmpty()+" cores="+delta);
            check(tool.isEmpty()&&delta==(BASELINE&&mode.equals("server")?0:2),"core conservation "+mode);
        }
    }
    public static void run(MinecraftServer server,PrintWriter out)throws Exception {
        var level=server.overworld();
        level.getChunkAt(spot);
        var p=player(level,"PlayerOne");
        var b=player(level,"PlayerTwo");
        p.setPos(6,208,6);b.setPos(8,208,6);
        testStats(out);
        cutting(level,p,b,out);
        breaks(level,p,b,out);
    }
}
