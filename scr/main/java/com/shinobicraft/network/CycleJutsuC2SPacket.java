package com.shinobicraft.network;

import com.shinobicraft.capability.ShinobiDataProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class CycleJutsuC2SPacket {
    public CycleJutsuC2SPacket() {}
    public CycleJutsuC2SPacket(FriendlyByteBuf buf) {}
    public void toBytes(FriendlyByteBuf buf) {}

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                player.getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(data -> {
                    data.cycleJutsu();
                    String skillName = data.getSelectedJutsu() == 0 ? "§bกระสุนวงจักร (Rasengan)" : "§cคาถาไฟ: ลูกบอลยักษ์ (Fireball)";
                    player.displayClientMessage(Component.literal("คาถาที่เลือก: " + skillName), true);
                    ModMessages.sendToAllTracking(new SyncShinobiDataS2CPacket(player.getId(), data), player);
                });
            }
        });
        return true;
    }
}