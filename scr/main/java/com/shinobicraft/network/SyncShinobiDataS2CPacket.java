package com.shinobicraft.network;

import com.shinobicraft.capability.IShinobiData;
import com.shinobicraft.capability.ShinobiDataProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class SyncShinobiDataS2CPacket {
    private final int entityId;
    private final float chakra;
    private final int selectedJutsu;
    private final String activeHeldJutsu;

    public SyncShinobiDataS2CPacket(int entityId, IShinobiData data) {
        this.entityId = entityId;
        this.chakra = data.getChakra();
        this.selectedJutsu = data.getSelectedJutsu();
        this.activeHeldJutsu = data.getActiveHeldJutsu();
    }

    public SyncShinobiDataS2CPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.chakra = buf.readFloat();
        this.selectedJutsu = buf.readInt();
        this.activeHeldJutsu = buf.readUtf();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeFloat(chakra);
        buf.writeInt(selectedJutsu);
        buf.writeUtf(activeHeldJutsu);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (Minecraft.getInstance().level != null) {
                Entity entity = Minecraft.getInstance().level.getEntity(entityId);
                if (entity != null) {
                    entity.getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(data -> {
                        data.setChakra(chakra);
                        data.setActiveHeldJutsu(activeHeldJutsu);
                    });
                }
            }
        });
        return true;
    }
}