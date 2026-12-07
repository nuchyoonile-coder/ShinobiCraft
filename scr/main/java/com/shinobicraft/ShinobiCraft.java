package com.shinobicraft;

import com.shinobicraft.capability.IShinobiData;
import com.shinobicraft.capability.ShinobiDataProvider;
import com.shinobicraft.client.KeyBindings;
import com.shinobicraft.client.RasenganRenderLayer;
import com.shinobicraft.network.ModMessages;
import com.shinobicraft.network.SyncShinobiDataS2CPacket;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ShinobiCraft.MODID)
public class ShinobiCraft {
    public static final String MODID = "shinobicraft";

    public ShinobiCraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(IShinobiData.class);
    }

    @SubscribeEvent
    public void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(ShinobiDataProvider.SHINOBI_DATA).isPresent()) {
                event.addCapability(new ResourceLocation(MODID, "properties"), new ShinobiDataProvider());
            }
        }
    }

    @SubscribeEvent
    public void onPlayerCloned(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            event.getOriginal().getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(oldStore -> {
                event.getEntity().getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(newStore -> {
                    newStore.copyFrom(oldStore);
                });
            });
        }
    }

    @SubscribeEvent
    public void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(ShinobiDataProvider.SHINOBI_DATA).ifPresent(data -> {
                ModMessages.sendToPlayer(new SyncShinobiDataS2CPacket(player.getId(), data), player);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBindings.CYCLE_JUTSU_KEY);
            event.register(KeyBindings.USE_JUTSU_KEY);
            event.register(KeyBindings.CHARGE_CHAKRA_KEY);
        }

        @SubscribeEvent
        public static void addRenderLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                PlayerRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.addLayer(new RasenganRenderLayer(renderer));
                }
            }
        }
    }
}