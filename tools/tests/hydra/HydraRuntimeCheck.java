package qa.hydra;

import dev.guogaology.outer.hydra.*;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.*;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.*;

public final class HydraRuntimeCheck implements DedicatedServerModInitializer {
    int checks;
    void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    void near(double got,double expected,String label){check(Math.abs(got-expected)<.001,label+" got="+got+" expected="+expected);}
    public void onInitializeServer(){ServerLifecycleEvents.SERVER_STARTED.register(server->{try{
        check(server.getLocalIp().equals("127.0.0.1")&&Files.exists(Path.of("hydra-fixture")),"loopback disposable server");
        run(server.overworld());Files.writeString(Path.of("hydra-result.txt"),"PASS "+checks);
    }catch(Throwable e){e.printStackTrace();try{Files.writeString(Path.of("hydra-result.txt"),"FAIL "+e);}catch(Exception ignored){}}});}
    static ServerPlayer player(ServerLevel level,String name){
        var p=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        var c=new Connection(PacketFlow.SERVERBOUND);new EmbeddedChannel(c);
        level.getServer().getPlayerList().placeNewPlayer(c,p,CommonListenerCookie.createInitial(p.getGameProfile(),false));
        p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024);p.setHealth(1024);
        for(int i=0;i<80;i++)p.tick();return p;
    }
    static void equipment(LivingEntity e)throws Exception{var m=LivingEntity.class.getDeclaredMethod("detectEquipmentUpdates");m.setAccessible(true);m.invoke(e);}
    static void clearHurt(Entity e)throws Exception{var f=Entity.class.getDeclaredField("invulnerableTime");f.setAccessible(true);f.setInt(e,0);try{LivingEntity.class.getField("damageCooldownTime").setInt(e,0);}catch(NoSuchFieldException oldVersion){}}
    static CompoundTag save(HydraEntity e){var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,e.registryAccess());e.saveWithoutId(out);return out.buildResult();}
    static void load(HydraEntity e,CompoundTag data){e.load(TagValueInput.create(ProblemReporter.DISCARDING,e.registryAccess(),data));}
    HydraEntity spawn(ServerLevel w,String tree,int mode){var e=new HydraEntity(HydraContent.HYDRA,w);e.setPos(0,240,0);e.setNoGravity(true);if(tree!=null){var data=save(e);data.putString("HydraTreeV1",tree);data.putInt("HydraMode",mode);load(e,data);}check(w.addFreshEntity(e),"spawn root");e.tick();return e;}
    List<HydraHeadEntity> heads(ServerLevel w,HydraEntity e){return w.getEntitiesOfClass(HydraHeadEntity.class,e.getBoundingBox().inflate(55)).stream().filter(h->h.owner()==e).toList();}
    double volley(HydraEntity e,ServerPlayer p){int count=0;for(var part:e.layout())if(part.head()&&e.headSize(part.id())>=.99&&e.partPosition(part).distanceToSqr(p.getEyePosition())<225)count++;return count*HydraTree.sonicPerHead(e.tree().heads());}
    void run(ServerLevel w)throws Exception{
        w.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL,true);
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)w.getChunk(x,z);
        check(HydraContent.EGG instanceof SpawnEggItem,"native spawn egg registered");
        var a=player(w,"HydraA");var b=player(w,"HydraB");b.setPos(100,240,100);
        // Use the actual native spawn-egg action, not merely registry inspection.
        var pos=new net.minecraft.core.BlockPos(0,239,0);w.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        a.setPos(1,240,1);a.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(HydraContent.EGG));
        HydraContent.EGG.useOn(new net.minecraft.world.item.context.UseOnContext(a,net.minecraft.world.InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(.5,240,.5),net.minecraft.core.Direction.UP,pos,false)));
        var eggs=w.getEntitiesOfClass(HydraEntity.class,new AABB(-10,230,-10,10,250,10));check(eggs.size()==1,"native spawn egg action creates Hydra");eggs.forEach(Entity::discard);a.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);w.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        var e=spawn(w,null,0);var head=heads(w,e).getFirst();check(heads(w,e).size()==1,"native single head target");
        check(!e.hurtServer(w,w.damageSources().playerAttack(a),100000),"root cannot be attacked");
        check(head.hurtServer(w,w.damageSources().playerAttack(a),16),"native head damage accepted");near(e.tree().mass(),1008,"head wound");
        check(!head.hurtServer(w,w.damageSources().playerAttack(a),16),"native short hurt immunity");
        for(int i=0;i<11;i++)head.tick();check(head.hurtServer(w,w.damageSources().playerAttack(a),48),"head death via native entry");
        check(e.tree().cuts==1&&e.tree().heads()==2&&heads(w,e).size()==2,"native parts replaced after cut");
        check(heads(w,e).stream().allMatch(HydraHeadEntity::isPickable),"full-size split heads immediately pickable");
        for(int i=0;i<100;i++)e.tick();check(heads(w,e).stream().allMatch(HydraHeadEntity::isPickable),"split heads become real targets after expansion");
        for(var h:heads(w,e))check(!h.shouldBeSaved(),"parts never independently persisted");
        a.setPos(0,275,20);for(int i=0;i<400;i++)e.tick();double high=e.poses(1).poses().stream().mapToDouble(pose->pose.p().y()).average().orElseThrow();
        a.setPos(0,240,20);for(int i=0;i<500;i++)e.tick();double low=e.poses(1).poses().stream().mapToDouble(pose->pose.p().y()).average().orElseThrow();
        check(high-low>5,"native server target moves entire neck/head vertically: "+high+" -> "+low);
        var file=Path.of("hydra-state.nbt");NbtIo.writeCompressed(save(e),file);String before=e.tree().encode();e.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        check(heads(w,e).isEmpty(),"root unload removes all parts");
        var restored=new HydraEntity(HydraContent.HYDRA,w);load(restored,NbtIo.readCompressed(file,NbtAccounter.unlimitedHeap()));check(w.addFreshEntity(restored),"reload saved root");restored.tick();
        check(restored.tree().encode().equals(before)&&heads(w,restored).size()==2,"NBT restores topology/wounds and regenerates parts");restored.discard();
        e=spawn(w,"0/2/1024/10/0;1,0,100;2,0,100;3,0,100;4,0,100;",0);
        var sites=e.layout().stream().filter(HydraLayout.Part::head).map(e::partPosition).toList();double nearest=Double.POSITIVE_INFINITY;Vec3 eye=sites.getFirst();
        for(int i=0;i<sites.size();i++)for(int j=0;j<i;j++){double d=sites.get(i).distanceToSqr(sites.get(j));if(d<nearest){nearest=d;eye=sites.get(i).add(sites.get(j)).scale(.5);}}
        a.setPos(eye.x,eye.y-a.getEyeHeight(),eye.z);int inRange=0;for(var site:sites)if(site.distanceToSqr(a.getEyePosition())<225)inRange++;check(inRange>=2,"multiple spherical heads participate");double volley=inRange*.25;clearHurt(a);a.setHealth(1024);
        for(int i=0;i<38;i++)e.tick();near(a.getHealth(),1024,"no early volley before tick 40");e.tick();volley=volley(e,a);near(1024-a.getHealth(),volley,"40-tick aggregate moving volley");clearHurt(a);a.setHealth(1024);
        check(e.sonic(w)==1,"one participating player");near(1024-a.getHealth(),volley,"multiple heads one aggregate mob hit");
        // Use a moving player, not zero velocity: sonic must preserve existing movement.
        clearHurt(a);a.setHealth(1024);a.setDeltaMovement(.13,-.07,.21);Vec3 velocity=a.getDeltaMovement();e.sonic(w);
        check(a.getDeltaMovement().distanceToSqr(velocity)<1e-12,"sonic adds no horizontal or vertical knockback");
        clearHurt(a);a.setHealth(1024);a.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.DIAMOND_CHESTPLATE));equipment(a);clearHurt(a);a.setHealth(1024);check(a.getArmorValue()==8,"native armor attribute installed");e.sonic(w);check(1024-a.getHealth()>0&&1024-a.getHealth()<volley,"native armor reduces sonic: "+(1024-a.getHealth()));a.setItemSlot(EquipmentSlot.CHEST,ItemStack.EMPTY);equipment(a);
        a.setPos(100,240,0);clearHurt(a);a.setHealth(1024);check(e.sonic(w)==0&&a.getHealth()==1024,"outside 15m unaffected");e.discard();
        e=spawn(w,"0/2/1024/10/0;1,0,100;",0);Vec3 one=e.partPosition(e.layout().getFirst());
        for(double distance:new double[]{5.1,14.9,15,15.1}){
            a.setPos(one.x+distance,one.y-a.getEyeHeight(),one.z);clearHurt(a);a.setHealth(1024);a.setDeltaMovement(.1,.2,.3);
            Vec3 movement=a.getDeltaMovement();int hitCount=e.sonic(w);check(hitCount==(distance<15?1:0),"15-block sonic boundary "+distance);
            check(a.getDeltaMovement().distanceToSqr(movement)<1e-12,"boundary volley leaves movement intact");
        }
        e.discard();a.setPos(100,240,0);
        e=spawn(w,"0/1/1024/10/0;1,0,1;2,0,192;3,2,64;",0);var phaseBefore=e.poses(1).byId();var result=e.hitHead(1,w.damageSources().playerAttack(a),16);
        check(result.grafted()&&e.mode()==HydraEntity.GRAFT&&e.tree().mass()==512,"real phase entry and 2H");
        for(int tick=0;tick<30;tick++){e.tick();for(int id:new int[]{2,3})check(e.poses(1).byId().get(id).equals(phaseBefore.get(id)),"phase keeps old branch pose");}
        check(e.poses(1).poses().stream().filter(pose->!phaseBefore.containsKey(pose.id())).anyMatch(pose->pose.p().subtract(HydraLayout.ROOT).length()>1),"new branch grows out from root");
        String frozen=e.tree().encode();check(!e.hitHead(3,w.damageSources().playerAttack(a),999).accepted()&&e.sonic(w)==0&&frozen.equals(e.tree().encode()),"graft invulnerable/no attack");
        var data=save(e);data.putInt("HydraElapsed",60);load(e,data);e.tick();check(e.mode()==HydraEntity.ACTIVE,"phase finishes after 60 ticks");e.discard();
        // Exactly 200 is playable; an attempted 201 is skipped in full.
        StringBuilder tree=new StringBuilder("0/2/1024/1000/0;1,0,50;2,1,1;");for(int i=3;i<=201;i++)tree.append(i).append(",0,1;");
        e=spawn(w,tree.toString(),0);check(e.tree().heads()==200&&e.mode()==HydraEntity.ACTIVE,"200 native heads allowed");
        long start=System.nanoTime();for(int i=0;i<200;i++)e.tick();Files.writeString(Path.of("hydra-200-head-timing.txt"),"200 root ticks, 200 native parts: "+((System.nanoTime()-start)/1e6)+" ms total; local isolated fixture, not a full-server TPS benchmark");
        check(e.hitHead(2,w.damageSources().playerAttack(a),1).overload()&&e.mode()==HydraEntity.OVERLOAD&&e.tree().heads()==200,"native 201 prediction skipped");
        check(!e.hitHead(3,w.damageSources().playerAttack(a),1).accepted()&&e.sonic(w)==0,"overload freezes combat");
        // Observe an actual explosion; all ordinary damage/exposure work is vanilla.
        a.setPos(0,240.6,0);clearHurt(a);a.setHealth(1024);b.setPos(35,240.6,0);clearHurt(b);b.setHealth(1024);
        data=save(e);data.putInt("HydraElapsed",80);load(e,data);e.tick();
        near(1024-a.getHealth(),225,"native power 16 epicenter damage");near(b.getHealth(),1024,"outside 32m blast range");
        check(e.mode()==HydraEntity.ACTIVE&&e.tree().mass()==1024&&e.tree().heads()==1&&e.tree().cuts==0,"blast resets fight");
        check(heads(w,e).size()==1,"reset removes old targets");e.discard();check(heads(w,e).isEmpty(),"cleanup parts");
        w.getServer().getPlayerList().remove(a);w.getServer().getPlayerList().remove(b);
    }
}
