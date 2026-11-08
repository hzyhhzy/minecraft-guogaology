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
public final class Hydra074Runtime implements ClientModInitializer{
    Path dir;boolean opening,queued,done,capturing,attacked;volatile boolean ready,captured;volatile Throwable failure;
    int scene,ticks,checks;volatile int bossId;volatile Vec3 destination;final List<String> images=new ArrayList<>();long deadline=System.nanoTime()+500_000_000_000L;
    void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    public void onInitializeClient(){dir=FabricLoader.getInstance().getGameDir();if(!Boolean.getBoolean("guogaology.hydra074")||!Files.isRegularFile(dir.resolve("hydra074-inputs.json")))throw new IllegalStateException("Explicit isolated Hydra runner required");ClientTickEvents.END_CLIENT_TICK.register(this::tick);}
    void prepare(ServerPlayer p,int stage){
        var w=p.level();for(var e:w.getEntitiesOfClass(HydraEntity.class,p.getBoundingBox().inflate(500)))e.discard();
        w.getServer().tickRateManager().setFrozen(false);p.setGameMode(GameType.CREATIVE);p.getInventory().clearContent();p.setNoGravity(true);p.getAbilities().flying=true;p.onUpdateAbilities();
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)w.getChunk(x,z);
        var e=new HydraEntity(HydraContent.HYDRA,w);e.setPos(0,-60,0);e.setNoGravity(true);
        if(stage>0&&stage!=6){var out=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,w.registryAccess());e.saveWithoutId(out);var tag=out.buildResult();String tree="10/2/2112/20/0;1,0,156;2,1,96;3,2,12;4,0,156;5,4,96;6,5,12;7,0,156;8,7,96;9,8,12;10,0,156;11,10,96;12,11,12;";
            if(stage==2){var s=new StringBuilder("40/2/1024/1000/0;");for(int i=1;i<=200;i++)s.append(i).append(",0,1;");tree=s.toString();}
            if(stage==5)tree="0/2/64/2/0;1,0,64;";tag.putString("HydraTreeV1",tree);tag.putInt("HydraMode",stage==3?HydraEntity.OVERLOAD:stage==4?HydraEntity.GRAFT:0);tag.putInt("HydraElapsed",stage==3?45:stage==4?45:0);e.load(TagValueInput.create(ProblemReporter.DISCARDING,w.registryAccess(),tag));
        }
        check(w.addFreshEntity(e),"native scene spawn");e.tick();bossId=e.getId();
        Vec3 eye=stage==0?new Vec3(0,-55.5,7.2):stage==2?new Vec3(28,-37,30):stage>=5?new Vec3(8,-54,12):new Vec3(14,-49,19);destination=eye.add(0,-1.62,0);p.connection.teleport(destination.x,destination.y,destination.z,0,0);
        if(stage>0)w.getServer().tickRateManager().setFrozen(true);
    }
    void tick(Minecraft c){if(done)return;try{
        if(failure!=null)throw new RuntimeException(failure);if(System.nanoTime()>deadline)throw new AssertionError("Hydra photo timeout");c.options.pauseOnLostFocus=false;c.options.renderDistance().set(5);c.options.fov().set(scene==2?75:65);c.options.setCameraType(CameraType.FIRST_PERSON);c.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);c.gui.toastManager().clear();if(c.gui.hud.isHidden())c.gui.hud.toggle();
        if(c.level==null){if(!opening&&c.isGameLoadFinished()&&c.gui.overlay()==null){opening=true;check(!Files.exists(dir.resolve("saves/hydra074")),"fresh world");var settings=new LevelSettings("Hydra isolated QA",GameType.CREATIVE,LevelSettings.DifficultySettings.DEFAULT,true,WorldDataConfiguration.DEFAULT);c.createWorldOpenFlows().createFreshLevel("hydra074",settings,new WorldOptions(740911L,true,false),r->r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),new TitleScreen());}return;}
        if(c.player==null||c.getSingleplayerServer()==null||c.gui.overlay()!=null)return;
        if(!queued){queued=true;ready=false;int s=scene;var id=c.player.getUUID();c.getSingleplayerServer().execute(()->{try{prepare(c.getSingleplayerServer().getPlayerList().getPlayer(id),s);ready=true;}catch(Throwable e){failure=e;}});return;}
        if(!ready||c.player.position().distanceToSqr(destination)>.1)return;
        if(!(c.level.getEntity(bossId) instanceof HydraEntity e))return;
        int expected=scene==0||scene>=5?1:scene==2?200:4;var heads=c.level.getEntitiesOfClass(HydraHeadEntity.class,e.getBoundingBox().inflate(55));if(heads.size()!=expected){if(++ticks%100==0)System.out.println("HYDRA_WAIT scene="+scene+" heads="+heads.size()+" expected="+expected);return;}
        if(c.gui.screen() instanceof LevelLoadingScreen)c.gui.setScreen(null);if(c.gui.screen()!=null)return;
        Vec3 toward=e.position().add(0,scene==2?11:scene>=5?2.7:scene==0?3.5:5,scene==0?2:0).subtract(c.player.getEyePosition());float yaw=(float)(Math.toDegrees(Math.atan2(toward.z,toward.x))-90),pitch=(float)-Math.toDegrees(Math.atan2(toward.y,Math.hypot(toward.x,toward.z)));c.player.setYRot(yaw);c.player.yRotO=yaw;c.player.setXRot(pitch);c.player.xRotO=pitch;
        if(scene==0&&!attacked){if(++ticks<30)return;attacked=true;c.gameMode.attack(c.player,heads.getFirst());ticks=0;return;}
        if(scene==0&&e.tree().mass()>=1024)return;
        if(++ticks<80)return;
        if(!capturing){check(!c.mouseHandler.isMouseGrabbed(),"no mouse capture");check(e.tree().heads()==expected,"head count synchronized");check(e.tree().healthFraction()<=1,"HUD bounded");capturing=true;String name="hydra-"+scene+".png";Files.createDirectories(dir.resolve("screenshots"));Screenshot.takeScreenshot(c.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(dir.resolve("screenshots").resolve(name));captured=true;}catch(Throwable err){failure=err;}});images.add(name);return;}
        if(!captured)return;scene++;ticks=0;queued=ready=capturing=captured=false;
        if(scene==7){var r=new JsonObject();r.addProperty("success",true);r.addProperty("checks",checks);r.addProperty("minecraft",System.getProperty("guogaology.hydra074.minecraft"));r.addProperty("productionVersion",FabricLoader.getInstance().getModContainer("guogaology").orElseThrow().getMetadata().getVersion().getFriendlyString());r.addProperty("clientAttackPacket",true);r.add("screenshots",new Gson().toJsonTree(images));r.add("inputs",JsonParser.parseString(Files.readString(dir.resolve("hydra074-inputs.json"))));Files.writeString(dir.resolve("hydra074-results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(r));Files.writeString(dir.resolve("hydra074-ok.txt"),"PASS");done=true;c.stop();}
    }catch(Throwable e){done=true;e.printStackTrace();try{Files.writeString(dir.resolve("hydra074-failed.txt"),e.toString());}catch(Exception ignored){}c.stop();}}
}
