package com.shinobicraft.network;

import com.shinobicraft.ShinobiCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private static SimpleChannel INSTANCE;
    private static int packetId = 0;
    private static int id() { return packetId++; }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(ShinobiCraft.MODID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(CycleJutsuC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(CycleJutsuC2SPacket::new)
                .encoder(CycleJutsuC2SPacket::toBytes)
                .consumerMainThread(CycleJutsuC2SPacket::handle)
                .add();

        net.messageBuilder(HoldJutsuC2SPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(HoldJutsuC2SPacket::new)
                .encoder(HoldJutsuC2SPacket::toBytes)
                .consumerMainThread(HoldJutsuC2SPacket::handle)
                .add();

        net.messageBuilder(SyncShinobiDataS2CPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncShinobiDataS2CPacket::new)
                .encoder(SyncShinobiDataS2CPacket::toBytes)
                .consumerMainThread(SyncShinobiDataS2CPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAllTracking(MSG message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), message);
    }
}