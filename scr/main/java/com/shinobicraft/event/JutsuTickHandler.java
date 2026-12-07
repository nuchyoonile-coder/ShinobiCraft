package com.shinobicraft.event;

import com.shinobicraft.ShinobiCraft;
import com.shinobicraft.capability.ShinobiDataProvider;
import com.shinobicraft.network.ModMessages;
import com.shinobicraft.network.SyncShinobiDataS2CPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;

@Mod.EventBusSubscriber(modid = ShinobiCraft.MODID)
public class JutsuTickHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        player.getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(data -> {
            ServerLevel level = player.serverLevel();

            // 1. ระบบรีดเร้นจักระ (กด Z ค้าง)
            if (data.isCharging() && data.getActiveHeldJutsu().isEmpty()) {
                data.regenChakra(4.0f);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 2, false, false));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 0.5, player.getZ(), 3, 0.4, 0.5, 0.4, 0.02);
                if (player.tickCount % 5 == 0) {
                    player.displayClientMessage(Component.literal("§bจักระ: " + (int)data.getChakra() + " / " + (int)data.getMaxChakra()), true);
                }
            }

            // 2. ระบบถือ Rasengan วิ่งไล่ศัตรู (กด X ค้าง)
            if ("rasengan".equals(data.getActiveHeldJutsu())) {
                if (data.getChakra() < 1.5f) {
                    data.setActiveHeldJutsu("");
                    ModMessages.sendToAllTracking(new SyncShinobiDataS2CPacket(player.getId(), data), player);
                    return;
                }
                data.consumeChakra(1.5f);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 2, false, false));

                if (player.tickCount % 8 == 0) {
                    level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.8f, 2.0f);
                }

                // ตรวจจับการชนศัตรูด้านหน้า
                Vec3 look = player.getLookAngle();
                AABB hitBox = player.getBoundingBox().inflate(0.8).move(look.scale(1.2));
                List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != player);

                if (!targets.isEmpty()) {
                    LivingEntity target = targets.get(0);
                    target.hurt(level.damageSources().playerAttack(player), 28.0f);
                    target.setDeltaMovement(look.x * 3.5, 0.9, look.z * 3.5);
                    target.hurtMarked = true;

                    level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5f, 1.2f);
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, target.getX(), target.getY() + 1, target.getZ(), 1, 0, 0, 0, 0);
                    level.explode(player, target.getX(), target.getY(), target.getZ(), 3.5f, Level.ExplosionInteraction.BLOCK);

                    data.setActiveHeldJutsu("");
                    ModMessages.sendToAllTracking(new SyncShinobiDataS2CPacket(player.getId(), data), player);
                }
            }
        });
    }
}