package dev.guogaology.world;

import java.nio.file.*;
import java.io.*;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

/** Test sources are compiled separately, never distributed with the mod. */
public final class Regression implements DedicatedServerModInitializer {
    public static final boolean BASELINE=Boolean.getBoolean("guogaology.probeBaseline");
    static int checks;
    static void check(boolean condition,String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
    public void onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register(server->{
            var report=new StringWriter();
            var out=new PrintWriter(report,true);
            String result;
            try {
                check(server.getLocalIp().equals("127.0.0.1"),"loopback only");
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
