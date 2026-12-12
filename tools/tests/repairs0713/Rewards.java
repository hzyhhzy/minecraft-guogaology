package dev.guogaology.world;

import java.util.*;
import java.io.PrintWriter;
import dev.guogaology.GuogaologyMod;
import dev.guogaology.mining.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.*;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Real survival mining and mob drops. No synthetic experience awards or generated loot lists. */
public final class Rewards {
    private static final BlockPos POS=new BlockPos(6,216,6);
    private static final AABB AREA=new AABB(POS).inflate(12);
    static void clear(ServerLevel world){
        for(var e:world.getEntitiesOfClass(ItemEntity.class,AREA))e.discard();
        for(var e:world.getEntitiesOfClass(ExperienceOrb.class,AREA))e.discard();
    }
    static void mining(ServerLevel level, ServerPlayer p,PrintWriter out) {
        var registry=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var names=new ArrayList<String>();
        for(var mineral:EquipmentRules.MINERALS)for(var prefix:List.of("","nether_")) names.add(prefix+mineral+"_ore");
        names.add("diamond_ore");
        for(String name:names){
            Block ore=name.equals("diamond_ore")?Blocks.DIAMOND_ORE:block(name);
            int repaired=0, xp=0;
            for(int mode=0;mode<4;mode++) for(int trial=0;trial<8;trial++){
                clear(level);
                boolean silk=(mode&1)!=0;
                var pick=new ItemStack(mode<2?Items.NETHERITE_PICKAXE:item("true_omega_pickaxe"));
                if(mode==1)pick.enchant(registry.getOrThrow(Enchantments.SILK_TOUCH),1);
                if(mode>=2) {
                    GearData.setCores(pick,List.of(new ItemStack(item("hydra_bud"))));
                    GearData.setSilkTouch(pick,silk);
                }
                var off=new ItemStack(Items.NETHERITE_PICKAXE);
                off.enchant(registry.getOrThrow(Enchantments.MENDING),1);
                off.setDamageValue(640);
                p.setItemSlot(EquipmentSlot.MAINHAND,pick);p.setItemSlot(EquipmentSlot.OFFHAND,off);
                level.setBlock(POS,ore.defaultBlockState(),2);
                check(p.gameMode.destroyBlock(POS),"can mine "+name+" with "+mode);
                int value=0;
                for(var orb:level.getEntitiesOfClass(ExperienceOrb.class,AREA)){
                    int tries=0;
                    while(!orb.isRemoved()&&tries++<50) {
                        value+=orb.getValue();
                        p.takeXpDelay=0;
                        orb.playerTouch(p);
                    }
                    check(orb.isRemoved(),"pickup");
                }
                int restored=640-p.getOffhandItem().getDamageValue();
                if(silk){
                    check(value==0&&restored==0,"Silk XP "+name+" "+mode);
                    var drops=level.getEntitiesOfClass(ItemEntity.class,AREA);
                    check(drops.size()==1&&drops.getFirst().getItem().is(ore.asItem()),"Silk self "+name);
                } else {
                    check(value>0&&restored==value*2,"offhand Mending "+name+" mode="+mode+" XP="+value+" restored="+restored);
                    repaired+=restored;xp+=value;
                }
            }
            out.printf("Outer %s: 16 ordinary breaks %d XP, repaired %d durability, 16 silk breaks zero XP%n",name,xp,repaired);
        }
        clear(level);
    }
    static void looting(ServerLevel level,ServerPlayer p,PrintWriter out) {
        var ench=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        var totals=new int[4];
        for(int k=0;k<4;k++){
            ItemStack sword=new ItemStack(k%2==0?Items.NETHERITE_SWORD:item("true_omega_sword"));
            if(k==2)sword.enchant(ench,3);
            if(k==3)GearData.setCores(sword,List.of(new ItemStack(item("hydra_bud_lv3"))));
            if(k%2==1)GearData.refresh(sword);
            p.setItemSlot(EquipmentSlot.MAINHAND,sword);p.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);
            p.doTick(); // apply the new equipment modifiers before attacking
            int grade=EnchantmentHelper.getEnchantmentLevel(ench,p);
            check(grade==(k==2?3:k==3?6:0),"expected Looting level, got "+grade);
            int beef=0,leather=0;
            for(int i=0;i<384;i++){
                clear(level);
                var cow=new Cow(EntityTypes.COW,level);
                cow.setPos(6.5,216,6.5);cow.setHealth(1);cow.setNoAi(true);cow.setNoGravity(true);
                check(level.addFreshEntity(cow),"spawn test cow");
                p.setOnGround(true);p.setSprinting(false);
                p.attack(cow);
                check(!cow.isAlive(),"real sword kill "+sword+" HP "+cow.getHealth()+" n="+i);
                int meat=0;
                for(var e:level.getEntitiesOfClass(ItemEntity.class,AREA)){
                    var stack=e.getItem();
                    if(stack.is(Items.BEEF))meat+=stack.getCount();
                    if(stack.is(Items.LEATHER))leather+=stack.getCount();
                }
                check(meat>=1 && meat<=3+grade,"actual loot bounds "+meat);
                beef+=meat;cow.discard();
            }
            totals[k]=beef;
            out.printf("%s Looting %d on 384 kills: beef %d leather %d%n", sword,grade,beef,leather);
        }
        check(Math.abs(totals[0]-totals[1])<110,"unenchanted control and Omega within tolerance");
        check(totals[2]>totals[0]+200&&totals[3]>totals[1]+500,"both looting boosts active");
        clear(level);
    }
    public static void run(MinecraftServer server,PrintWriter out){
        var level=server.getLevel(GuogaologyMod.OUTER);
        var p=player(server.overworld(),"RepairProbe");
        p.teleport(new TeleportTransition(level,new Vec3(6.5,216,8.5),Vec3.ZERO,0,0,TeleportTransition.DO_NOTHING));
        p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        p.setNoGravity(true);
        check(p.level()==level&&level.isPositionEntityTicking(POS),"Outer has active entity tracking");
        mining(level,p,out);
        looting(level,p,out);
    }
}
