package dev.guogaology.world;

import java.util.*;
import java.io.PrintWriter;
import dev.guogaology.mining.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.*;
import net.minecraft.world.phys.*;
import static dev.guogaology.world.Fixture.*;
import static dev.guogaology.world.Regression.*;

/** Native combat, runtime tool and fuel registries. No extra gameplay mod in this process. */
public final class Gameplay {
    static int fuel(ServerLevel level,ItemStack stack) {
        var component=stack.get(DataComponents.COOKING_FUEL);
        return component==null?0:component.burnTime().get(null,0);
    }
    static void materials(ServerLevel level, PrintWriter out) {
        int both=0;
        for(var block:BuiltInRegistries.BLOCK) {
            var name=BuiltInRegistries.BLOCK.getKey(block);
            if(!name.getNamespace().equals("guogaology"))continue;
            var s=block.defaultBlockState();
            if(s.is(BlockTags.MINEABLE_WITH_AXE)&&s.is(BlockTags.MINEABLE_WITH_PICKAXE))both++;
        }
        out.println("Blocks redundantly in axe + pickaxe "+both);
        check(BASELINE?both==3:both==0,"tool tags");
        for(String name:List.of("laver_mat","epsilon_turf")){
            check(block(name).defaultBlockState().getPistonPushReaction()==Blocks.MOSS_BLOCK.defaultBlockState().getPistonPushReaction(),"native moss reaction "+name);
        }
        for(String name:List.of("cloud_pearl","tree_node_red","tree_node_green","tree_node_blue","server_rack")){
            for(var state:block(name).getStateDefinition().getPossibleStates()){
                check(state.canOcclude()==BASELINE && state.isSolidRender()==BASELINE,"occlusion next to inset "+state);
            }
        }
        int n=0;
        for(String name:List.of("dread_leaves","loquat_leaves","hell_loquat_leaves","christmas_leaves","giant_laver","y_leaves")){
            var s=block(name).defaultBlockState();
            check(s.is(BlockTags.LEAVES)&&s.is(BlockTags.MINEABLE_WITH_HOE),"leaves/hoe tag "+name);
            check(new ItemStack(Items.DIAMOND_HOE).getDestroySpeed(s)>1,"hoe speed "+name);
        }
        for(String name:List.of("power_bricks","y_log","laver_vein","laver_wood","laver_planks","dread_log","dread_planks","dread_wood")){
            var s=block(name).defaultBlockState();
            check(s.is(BlockTags.MINEABLE_WITH_AXE),"axe tag "+name);
            check(new ItemStack(Items.DIAMOND_AXE).getDestroySpeed(s)>1,"axe speed "+name);
            int fuel=fuel(level,new ItemStack(item(name)));
            out.println("Fuel ticks for "+name+" = "+fuel);
            check(fuel==(name.startsWith("dread_")?0:300),"wood fuel "+name);
        }
        for(var entry:dev.guogaology.outer.registry.ModWoodFuels.LAVER.entrySet()){
            int burn=fuel(level,new ItemStack(item(entry.getKey())));
            check(burn==entry.getValue(),"laver fuel "+entry.getKey()+" "+burn);
            n++;
        }
        out.println("Expected cooking fuels "+n);
        for(var it:BuiltInRegistries.ITEM){
            var key=BuiltInRegistries.ITEM.getKey(it);
            if(key.getNamespace().equals("guogaology")&&key.getPath().startsWith("dread_"))
                check(fuel(level,new ItemStack(it))==0,"unburnable fir "+key);
        }
    }
    static final BlockPos BASE=new BlockPos(8,216,7);
    static final AABB ARENA=new AABB(BASE).inflate(6);
    static <T extends Entity> T put(ServerLevel level,T e,double x,double z){
        e.setNoGravity(true);
        e.setPos(8.5+x,216,7.5+z);
        check(level.addFreshEntity(e),"entity spawn "+e.getType());
        if(e instanceof Mob mob)mob.setNoAi(true);
        return e;
    }
    static void clear(ServerLevel level) {
        for(var e:level.getEntitiesOfClass(Entity.class,ARENA))if(!(e instanceof ServerPlayer))e.discard();
    }
    static int count(ServerLevel level,Item item){
        int count=0;
        for(var e:level.getEntitiesOfClass(ItemEntity.class,ARENA))if(e.getItem().is(item))count+=e.getItem().getCount();
        return count;
    }
    static ItemStack equipped(String weapon,boolean core) {
        var stack=new ItemStack(item(weapon));
        GearData.refresh(stack);
        if(core)GearData.setCores(stack,List.of(new ItemStack(item("astra_critical_core"))));
        return stack;
    }
    static float combat(ServerLevel level,ServerPlayer p,PrintWriter out,boolean arrow,boolean core,boolean direct) throws Exception {
        clear(level);
        p.getInventory().clearContent();
        p.setPos(8.5,216,10.25);
        var gear=equipped(arrow?"true_omega_bow":"true_omega_sword",core);
        p.setItemInHand(InteractionHand.MAIN_HAND,gear);
        p.setOnGround(true);
        p.setSprinting(false);
        // ServerPlayer.tick() alone skips the player movement/attack cooldown tick.
        for(int i=0;i<26;i++){p.tick();p.doTick();}
        p.setOnGround(true);
        if (!arrow) {
            out.printf("Sword panel %.2f, charge %.3f%n",p.getAttributeValue(Attributes.ATTACK_DAMAGE),p.getAttackStrengthScale(.5f));
            check(p.getAttackStrengthScale(.5f)==1 && p.getAttributeValue(Attributes.ATTACK_DAMAGE)==16,"fully charged Omega");
        }
        var stand=put(level,new ArmorStand(EntityTypes.ARMOR_STAND,level),direct?0:-2,0);
        stand.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));
        var cow=put(level,new Cow(EntityTypes.COW,level),0,direct?-3.5:0);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        cow.setHealth(200);
        var nearby=put(level,new Cow(EntityTypes.COW,level),2,0);
        LivingEntity target=direct?stand:cow;
        if(arrow) {
            p.getInventory().setItem(19,new ItemStack(Items.ARROW,2));
            p.startUsingItem(InteractionHand.MAIN_HAND);
            check(BowEffects.release(gear,level,p,1,4),"bow release");
            p.stopUsingItem();
            var list=level.getEntitiesOfClass(AbstractArrow.class,ARENA);
            check(list.size()==1,"one arrow");
            var a=list.getFirst();
            a.setCritArrow(false);a.setDeltaMovement(0,0,-4);
            var method=AbstractArrow.class.getDeclaredMethod("onHitEntity",EntityHitResult.class);
            method.setAccessible(true);
            method.invoke(a,new EntityHitResult(target));
        } else {
            p.attack(target);
            if(direct && stand.isAlive())p.attack(target);
        }
        int shells=count(level,Items.ARMOR_STAND),helmets=count(level,Items.DIAMOND_HELMET);
        boolean exposed=nearby.getHealth()<nearby.getMaxHealth();
        out.printf("%s core=%s direct=%s: stand alive=%s, drops stand %d/helmet %d, second cow affected=%s%n",
            arrow?"arrow":"sword",core,direct,stand.isAlive(),shells,helmets,exposed);
        if(!direct){
            check(cow.getHealth()<cow.getMaxHealth(),"primary damage");
            check(exposed==core,"cow splash "+arrow);
            if(!BASELINE)check(stand.isAlive()&&shells+helmets==0&&!stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),"no stand splash");
        } else if(!BASELINE){
            check(!stand.isAlive()&&shells==1&&helmets==1,"direct hits keep native stand drops");
        }
        float damage=cow.getMaxHealth() - cow.getHealth();
        if (!direct && !arrow) {
            int timer=cow.damageCooldownTime;
            p.resetAttackStrengthTicker();
            p.attack(cow);
            check(timer>0 && timer==cow.damageCooldownTime && cow.getMaxHealth()-cow.getHealth()==damage,
                "repeat damage during immunity window");
        }
        return damage;
    }
    static final class Ear implements GameEventListener {
        int changes,notes;
        Entity owner;
        Vec3 heard;
        public int getListenerRadius(){return 8;}
        public PositionSource getListenerSource(){return new BlockPositionSource(BASE.north());}
        public boolean handleGameEvent(ServerLevel world, Holder<GameEvent> event, GameEvent.Context context,Vec3 pos) {
            if(event.is(GameEvent.BLOCK_CHANGE))changes++;
            else if(event.is(GameEvent.NOTE_BLOCK_PLAY))notes++;
            else return false;
            owner=context.sourceEntity();heard=pos;
            return true;
        }
    }

    static void vibrations(ServerLevel w,ServerPlayer p,PrintWriter out) throws Exception {
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
        var ear=new Ear();
        var listeners=w.getChunkAt(BASE).getListenerRegistry(BASE.getY()>>4);
        listeners.register(ear);
        try {
            int expectedChanges=0,expectedNotes=0;
            for(String name:List.of("ordinal_bricks","amber_sequence_light","turing_tape","cyan_guogao_lantern",
                        "mosaic_light","astra_weave","lty_yarn","tianyi_fiber","white_fiber")){
                var block=block(name);
                var state=block.defaultBlockState();
                w.setBlockAndUpdate(BASE,state);
                var hit=new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(BASE),Direction.UP,BASE,false);
                if(name.equals("mosaic_light")||name.equals("astra_weave")){
                    check(!state.useWithoutItem(w,p,hit).consumesAction(),"ordinary click passes");
                    check(w.getBlockState(BASE)==state,"no state change on ordinary click");
                    p.setShiftKeyDown(true);
                }
                check(state.useWithoutItem(w,p,hit).consumesAction(),"interactive "+name);
                check(w.getBlockState(BASE)!=state,"edited "+name);
                p.setShiftKeyDown(false);
                if(block instanceof dev.guogaology.block.LtyChimeBlock)expectedNotes++;
                else expectedChanges++;
                if(!BASELINE) {
                    check(ear.owner==p&&ear.heard.equals(Vec3.atCenterOf(BASE)),"event attribution "+name);
                    check(ear.changes==expectedChanges&&ear.notes==expectedNotes,"no duplicate or missing event "+name+" "+ear.changes+"/"+ear.notes);
                }
                w.setBlockAndUpdate(BASE,Blocks.AIR.defaultBlockState());
            }
            var type=dev.guogaology.ambience.LaverMusic.class;
            var use=type.getDeclaredMethod("use",ServerLevel.class,BlockPos.class,net.minecraft.world.entity.player.Player.class);
            var tick=type.getDeclaredMethod("tick",ServerLevel.class);
            use.setAccessible(true);tick.setAccessible(true);
            w.setBlockAndUpdate(BASE,block("laver_inlay").defaultBlockState());
            w.setBlockAndUpdate(BASE.east(2),block("ordinal_bricks").defaultBlockState());
            for(String cell:List.of("iblp_blank","iblp_node","iblp_marked")){
                w.setBlockAndUpdate(BASE.east(),block(cell).defaultBlockState());
                check((boolean)use.invoke(null,w,BASE,p),"play table "+cell);
                tick.invoke(null,w);
                if(!cell.equals("iblp_blank")){
                    expectedNotes++;
                    if(!BASELINE)check(ear.owner==p&&ear.heard.equals(Vec3.atCenterOf(BASE.east())),"actual note location");
                }
                check((boolean)use.invoke(null,w,BASE,p),"stop table");
                if(!BASELINE)check(ear.notes==expectedNotes&&ear.changes==expectedChanges,"musical rest or note "+cell);
            }
            out.printf("Observed events: %d/6 block changes, %d/5 notes incl table, silent intermission%n",ear.changes,ear.notes);
        } finally {
            listeners.unregister(ear);
            for(int i=0;i<3;i++)w.setBlockAndUpdate(BASE.east(i),Blocks.AIR.defaultBlockState());
        }
    }
    public static void run(MinecraftServer server,PrintWriter out) throws Exception {
        var level=server.overworld();
        materials(level,out);
        for(var pos:BlockPos.betweenClosed(BASE.offset(-5,-1,-5),BASE.offset(5,-1,5)))level.setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());
        var p=player(level,"Combat");
        p.setPos(8.5,216,10.25);
        vibrations(level,p,out);
        for(boolean arrow:List.of(false,true)) {
            float bare=combat(level,p,out,arrow,false,false);
            combat(level,p,out,arrow,false,true);
            float critical=combat(level,p,out,arrow,true,false);
            combat(level,p,out,arrow,true,true);
            out.printf("%s direct damage: %.3f without core, %.3f with critical I%n",arrow?"bow":"sword",bare,critical);
            check(Math.abs(critical-1.15f*bare)<.001f,"direct target receives one extra critical I hit");
        }
        clear(level);
    }
}
