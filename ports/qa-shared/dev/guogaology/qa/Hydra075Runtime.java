package dev.guogaology.qa;
import com.google.gson.*;
import dev.guogaology.outer.hydra.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.ProblemReporter;
import java.nio.file.*;
import java.util.*;

/** Native rendering, entity sync and client-to-server attack in an isolated hidden world. */
public final class Hydra075Runtime implements ClientModInitializer{
    Path dir;boolean opening,queued,done,capturing,attacked;volatile boolean ready,captured;volatile Throwable failure;
    int scene,ticks,checks;volatile int bossId;volatile Vec3 destination;final List<String> images=new ArrayList<>();long deadline=System.nanoTime()+500_000_000_000L;
    void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    public void onInitializeClient(){dir=FabricLoader.getInstance().getGameDir();if(!Boolean.getBoolean("guogaology.hydra075")||!Files.isRegularFile(dir.resolve("hydra075-inputs.json")))throw new IllegalStateException("Explicit isolated Hydra runner required");ClientTickEvents.END_CLIENT_TICK.register(this::tick);}
    boolean animationTriggered;
    void prepare(ServerPlayer p,int stage){
        var w=p.level();for(var e:w.getEntitiesOfClass(HydraEntity.class,p.getBoundingBox().inflate(500)))e.discard();
        w.getServer().tickRateManager().setFrozen(false);p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.setNoGravity(true);p.getAbilities().flying=true;p.onUpdateAbilities();
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)w.getChunk(x,z);
        for(int x=-5;x<=5;x++)for(int y=-60;y<=-53;y++)for(int z:new int[]{-5,5})w.setBlockAndUpdate(new net.minecraft.core.BlockPos(x,y,z),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        var e=new HydraEntity(HydraContent.HYDRA,w);e.setPos(0,-60,0);e.setNoGravity(true);
        String tree=null;
        if(stage==1)tree="10/2/1024/20/0;1,0,64;2,0,96;3,2,64;4,0,156;5,4,96;6,5,64;";
        if(stage==2){var text=new StringBuilder("40/2/1024/1000/0;");for(int i=1;i<=200;i++)text.append(i).append(",0,1;");tree=text.toString();}
        if(stage==3||stage==4)tree="0/1/1024/20/0;1,0,768;2,1,192;3,2,64;4,0,192;5,4,64;";
        if(stage>=5&&stage<=7)tree="0/1/1024/20/0;1,0,64;2,0,192;3,2,64;";
        if(stage==14){var text=new StringBuilder("10/2/1024/1000/0;");for(int i=1;i<=24;i++)text.append(i).append(",0,64;");text.append("25,0,96;26,25,64;27,0,96;28,27,64;");tree=text.toString();}
        if(tree!=null){var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,w.registryAccess());e.saveWithoutId(out);var tag=out.buildResult();tag.putString("HydraTreeV1",tree);e.load(TagValueInput.create(ProblemReporter.DISCARDING,w.registryAccess(),tag));}
        check(w.addFreshEntity(e),"native scene spawn");e.tick();bossId=e.getId();
        Vec3 eye=stage>=12?new Vec3(28,-46,34):stage==0?e.partPosition(e.layout().stream().filter(HydraLayout.Part::head).findFirst().orElseThrow()).add(0,0,2.5):stage>=8?new Vec3(0,-56.5,14):stage==2?new Vec3(32,-34,40):new Vec3(16,-49,23);
        destination=eye.add(0,-1.62,0);p.connection.teleport(destination.x,destination.y,destination.z,0,0);
        for(int i=0;i<120;i++)e.tick();
        if(stage==4){e.hitHead(3,w.damageSources().generic(),64);for(int i=0;i<100;i++)e.tick();}
        if(stage==7){e.hitHead(1,w.damageSources().generic(),64);for(int i=0;i<100;i++)e.tick();var save=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,w.registryAccess());e.saveWithoutId(save);var finished=save.buildResult();finished.putInt("HydraMode",0);e.load(TagValueInput.create(ProblemReporter.DISCARDING,w.registryAccess(),finished));}
        if(stage>=12){
            p.setPos(0,stage==13?-35:-60,20);for(int i=0;i<500;i++)e.tick();
            p.connection.teleport(destination.x,destination.y,destination.z,0,0);
            p.setGameMode(GameType.SPECTATOR); // Observe settled target pose without becoming its new target.
        }
        if(stage<12&&stage!=0&&stage!=3&&stage!=6)w.getServer().tickRateManager().setFrozen(true);
        if(stage==9||stage==10){var crystal=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(dev.guogaology.outer.GuogaologyMod.id("veblen_petal"));for(int x=-4;x<=4;x++)for(int y=-60;y<=-53;y++)w.setBlockAndUpdate(new net.minecraft.core.BlockPos(x,y,stage==9?-5:5),crystal.defaultBlockState());}
        if(stage==11)for(int x=-4;x<=4;x++)for(int y=-60;y<=-53;y++)w.setBlockAndUpdate(new net.minecraft.core.BlockPos(x,y,5),net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState());
    }
    void tick(Minecraft c){if(done)return;try{
        if(failure!=null)throw new RuntimeException(failure);if(System.nanoTime()>deadline)throw new AssertionError("Hydra photo timeout");c.options.pauseOnLostFocus=false;c.options.renderDistance().set(5);c.options.fov().set(scene==2?75:65);c.options.setCameraType(CameraType.FIRST_PERSON);c.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);c.gui.toastManager().clear();if(c.gui.hud.isHidden())c.gui.hud.toggle();
        if(c.level==null){if(!opening&&c.isGameLoadFinished()&&c.gui.overlay()==null){opening=true;check(!Files.exists(dir.resolve("saves/hydra075")),"fresh world");var settings=new LevelSettings("Hydra isolated QA",GameType.CREATIVE,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT);c.createWorldOpenFlows().createFreshLevel("hydra075",settings,new WorldOptions(740911L,true,false),r->r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),new TitleScreen());}return;}
        if(c.player==null||c.getSingleplayerServer()==null||c.gui.overlay()!=null)return;
        if(!queued){queued=true;ready=false;int s=scene;var id=c.player.getUUID();c.getSingleplayerServer().execute(()->{try{prepare(c.getSingleplayerServer().getPlayerList().getPlayer(id),s);ready=true;}catch(Throwable e){failure=e;}});return;}
        if(!ready||c.player.position().distanceToSqr(destination)>.1)return;
        if(!(c.level.getEntity(bossId) instanceof HydraEntity e))return;
        int expected=scene==14?26:scene==0||scene>=8?1:scene==2?200:scene==1||scene==4||scene==3&&animationTriggered?3:2;var heads=c.level.getEntitiesOfClass(HydraHeadEntity.class,e.getBoundingBox().inflate(55));if(heads.size()!=expected){if(++ticks%100==0)System.out.println("HYDRA_WAIT scene="+scene+" heads="+heads.size()+" expected="+expected);return;}
        if(c.gui.screen() instanceof LevelLoadingScreen)c.gui.setScreen(null);if(c.gui.screen()!=null)return;
        Vec3 toward=(scene==0?e.partPosition(e.layout().stream().filter(HydraLayout.Part::head).findFirst().orElseThrow()):e.position().add(0,scene==2?11:scene>=5?2.7:scene==0?3.2:7,scene==0?11.52:0)).subtract(c.player.getEyePosition());float yaw=(float)(Math.toDegrees(Math.atan2(toward.z,toward.x))-90),pitch=(float)-Math.toDegrees(Math.atan2(toward.y,Math.hypot(toward.x,toward.z)));c.player.setYRot(yaw);c.player.yRotO=yaw;c.player.setXRot(pitch);c.player.xRotO=pitch;
        if(scene==0&&!attacked){if(++ticks<30)return;attacked=true;c.gameMode.attack(c.player,heads.getFirst());ticks=0;return;}
        if(scene==0&&e.tree().mass()>=1024)return;
        if((scene==3||scene==6)&&ticks>=20&&!animationTriggered){
            animationTriggered=true;int selected=scene==3?3:1;var playerId=c.player.getUUID();
            c.getSingleplayerServer().execute(()->{try{var player=c.getSingleplayerServer().getPlayerList().getPlayer(playerId);var serverBoss=(HydraEntity)player.level().getEntity(bossId);var before=serverBoss.poses(1).byId();serverBoss.hitHead(selected,player.damageSources().generic(),64);for(var pose:serverBoss.poses(1).poses())if(before.containsKey(pose.id()))check(before.get(pose.id()).p().equals(pose.p()),"actual split does not teleport surviving nodes");}catch(Throwable error){failure=error;}});
        }
        if((scene==3||scene==6)&&ticks>=20&&ticks<=120&&ticks%5==0){String frame="motion-"+scene+"-"+String.format("%03d",ticks)+".png";Files.createDirectories(dir.resolve("screenshots"));Screenshot.takeScreenshot(c.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(dir.resolve("screenshots").resolve(frame));}catch(Throwable error){failure=error;}});}
        if(++ticks<(scene==3||scene==6?125:80))return;
        if(!capturing){check(!c.mouseHandler.isMouseGrabbed(),"no mouse capture");check(e.tree().heads()==expected,"head count synchronized");check(e.tree().healthFraction()<=1,"HUD bounded");check(!e.poses(1).poses().isEmpty(),"native motion packet available");capturing=true;String name="hydra-"+scene+".png";Files.createDirectories(dir.resolve("screenshots"));Screenshot.takeScreenshot(c.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(dir.resolve("screenshots").resolve(name));captured=true;}catch(Throwable err){failure=err;}});images.add(name);return;}
        if(!captured)return;scene++;ticks=0;animationTriggered=false;queued=ready=capturing=captured=false;
        if(scene==15){var r=new JsonObject();r.addProperty("success",true);r.addProperty("checks",checks);r.addProperty("minecraft",System.getProperty("guogaology.hydra075.minecraft"));r.addProperty("productionVersion",FabricLoader.getInstance().getModContainer("guogaology").orElseThrow().getMetadata().getVersion().getFriendlyString());r.addProperty("clientAttackPacket",true);r.add("screenshots",new Gson().toJsonTree(images));r.add("inputs",JsonParser.parseString(Files.readString(dir.resolve("hydra075-inputs.json"))));Files.writeString(dir.resolve("hydra075-results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(r));Files.writeString(dir.resolve("hydra075-ok.txt"),"PASS");done=true;c.stop();}
    }catch(Throwable e){done=true;e.printStackTrace();try{Files.writeString(dir.resolve("hydra075-failed.txt"),e.toString());}catch(Exception ignored){}c.stop();}}
}
