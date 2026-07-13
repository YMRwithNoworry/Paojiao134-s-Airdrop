package org.alku.airdrop.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.alku.airdrop.Airdrop;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Airdrop.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private NetworkHandler() {
    }

    public static void register() {
        CHANNEL.messageBuilder(AirdropTrackPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AirdropTrackPacket::encode)
                .decoder(AirdropTrackPacket::decode)
                .consumerMainThread(AirdropTrackPacket::handle)
                .add();
    }

    public static void sendToPlayer(ServerPlayer player, AirdropTrackPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
