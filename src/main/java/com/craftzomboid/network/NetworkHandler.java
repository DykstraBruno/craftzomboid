package com.craftzomboid.network;

import com.craftzomboid.CraftZomboid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(CraftZomboid.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private static int nextId = 0;

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.messageBuilder(SyncStatsPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncStatsPacket::encode)
                .decoder(SyncStatsPacket::decode)
                .consumerMainThread(SyncStatsPacket::handle)
                .add();

        CHANNEL.messageBuilder(SyncBodyHealthPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncBodyHealthPacket::encode)
                .decoder(SyncBodyHealthPacket::decode)
                .consumerMainThread(SyncBodyHealthPacket::handle)
                .add();

        CHANNEL.messageBuilder(TreatBodyPartPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TreatBodyPartPacket::encode)
                .decoder(TreatBodyPartPacket::decode)
                .consumerMainThread(TreatBodyPartPacket::handle)
                .add();

        CHANNEL.messageBuilder(OpenProximityLootPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(OpenProximityLootPacket::encode)
                .decoder(OpenProximityLootPacket::decode)
                .consumerMainThread(OpenProximityLootPacket::handle)
                .add();
    }

    public static void sendToPlayer(ServerPlayer player, Object msg) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static void sendToServer(Object msg) {
        CHANNEL.sendToServer(msg);
    }
}
