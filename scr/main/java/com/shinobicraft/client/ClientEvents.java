package com.shinobicraft.client;

import com.shinobicraft.ShinobiCraft;
import com.shinobicraft.network.CycleJutsuC2SPacket;
import com.shinobicraft.network.HoldJutsuC2SPacket;
import com.shinobicraft.network.ModMessages;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShinobiCraft.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean wasHoldingUse = false;
    private static boolean wasCharging = false;

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (KeyBindings.CYCLE_JUTSU_KEY.consumeClick()) {
            ModMessages.sendToServer(new CycleJutsuC2SPacket());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;

        boolean isHoldingUse = KeyBindings.USE_JUTSU_KEY.isDown();
        boolean isCharging = KeyBindings.CHARGE_CHAKRA_KEY.isDown();

        if (isHoldingUse != wasHoldingUse || isCharging != wasCharging) {
            ModMessages.sendToServer(new HoldJutsuC2SPacket(isHoldingUse, isCharging));
            wasHoldingUse = isHoldingUse;
            wasCharging = isCharging;
        }
    }
}