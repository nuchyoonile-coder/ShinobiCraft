package com.shinobicraft.network;

import com.shinobicraft.capability.ShinobiDataProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class HoldJutsuC2SPacket {
    private final boolean isHolding;
    private final boolean isCharging;

    public HoldJutsuC2SPacket(boolean isHolding, boolean isCharging) {
        this.isHolding = isHolding;
        this.isCharging = isCharging;
    }

    public HoldJutsuC2SPacket(FriendlyByteBuf buf) {
        this.isHolding = buf.readBoolean();
        this.isCharging = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(isHolding);
        buf.writeBoolean(isCharging);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                player.getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(data -> {
                    data.setCharging(isCharging);

                    if (isHolding) {
                        if (data.getSelectedJutsu() == 0) { // Rasengan (กดค้าง)
                            if (data.getChakra() >= 20.0f) {
                                data.setActiveHeldJutsu("rasengan");
                            } else {
                                player.displayClientMessage(Component.literal("§cจักระไม่พอ! กด Z ค้างเพื่อรีดเร้นจักระ"), true);
                            }
                        } else if (data.getSelectedJutsu() == 1 && data.getActiveHeldJutsu().isEmpty()) { // Fireball (ยิงทันที)
                            if (data.getChakra() >= 80.0f) {
                                data.consumeChakra(80.0f);
                                ServerLevel level = player.serverLevel();
                                Vec3 look = player.getLookAngle();
                                LargeFireball fireball = new LargeFireball(level, player, look.x * 2, look.y * 2, look.z * 2, 3);
                                fireball.setPos(player.getX() + look.x * 1.5, player.getEyeY() - 0.2, player.getZ() + look.z * 1.5);
                                level.addFreshEntity(fireball);
                                level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.5f, 0.8f);
                            }
                        }
                    } else {
                        // ปล่อยปุ่ม X -> ยกเลิกการถือ Rasengan
                        if ("rasengan".equals(data.getActiveHeldJutsu())) {
                            data.setActiveHeldJutsu("");
                        }
                    }
                    ModMessages.sendToAllTracking(new SyncShinobiDataS2CPacket(player.getId(), data), player);
                });
            }
        });
        return true;
    }
}