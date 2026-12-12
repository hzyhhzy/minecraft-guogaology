package dev.guogaology.world;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import static dev.guogaology.world.Regression.check;

final class Fixture {
    static Identifier id(String name) { return Identifier.fromNamespaceAndPath("guogaology", name); }
    static Item item(String name) {
        var item=BuiltInRegistries.ITEM.getValue(id(name));
        check(item!=null && item!=Items.AIR, "missing item "+name);
        return item;
    }
    static Block block(String name) {
        var block=BuiltInRegistries.BLOCK.getValue(id(name));
        check(block!=null && block!=Blocks.AIR, "missing block "+name);
        return block;
    }
    static ServerPlayer player(ServerLevel level,String name) {
        var player=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.randomUUID(),name), ClientInformation.createDefault());
        var c=new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(c);
        level.getServer().getPlayerList().placeNewPlayer(c,player,CommonListenerCookie.createInitial(player.getGameProfile(),false));
        player.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        player.setGameMode(GameType.SURVIVAL);
        player.setNoGravity(true);
        for (int i=0;i<80;i++) player.tick();
        return player;
    }
    private Fixture() {}
}
