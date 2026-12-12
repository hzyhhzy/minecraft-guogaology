package dev.guogaology.world;

import java.nio.file.*;
import java.io.*;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;

/** Test sources are compiled separately, never distributed with the mod. */
public final class Regression implements DedicatedServerModInitializer {
    public static final boolean BASELINE=Boolean.getBoolean("guogaology.probeBaseline");
    static int checks;
    static void check(boolean condition,String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
    public void onInitializeServer() {
        // FULL on its own does not imply entity tracking. Wait for a genuinely
        // ticking fixture chunk before counting any dropped items in the world.
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            server.overworld().setChunkForced(0,0,true);
            if(Boolean.getBoolean("guogaology.testOuter"))
                server.getLevel(dev.guogaology.GuogaologyMod.OUTER).setChunkForced(0,0,true);
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            if (checks != 0) return;
            if (Boolean.getBoolean("guogaology.testOuter")&&server.getTickCount()<600&&
                    !server.getLevel(dev.guogaology.GuogaologyMod.OUTER).isPositionEntityTicking(new BlockPos(6,208,6)))return;
            if (!server.overworld().isPositionEntityTicking(new BlockPos(6,208,6)) && server.getTickCount() < 600) return;
            var report=new StringWriter();
            var out=new PrintWriter(report,true);
            String result;
            try {
                check(server.getLocalIp().equals("127.0.0.1"),"loopback only");
                check(server.overworld().isPositionEntityTicking(new BlockPos(6,208,6)), "entity-ticking fixture chunk");
                String suite=Files.readString(Path.of("fixture.txt"));
                Class.forName("dev.guogaology.world."+suite).getDeclaredMethod("run",MinecraftServer.class,PrintWriter.class).invoke(null,server,out);
                result="PASS "+checks+"\n";
            } catch(Throwable failure) {
                failure.printStackTrace(out);
                result="FAIL\n";
            }
            try {Files.writeString(Path.of("result.txt"),result+report);}
            catch(IOException e) {throw new UncheckedIOException(e);}
        });
    }
}
