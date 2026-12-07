package com.shinobicraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final String CATEGORY = "key.categories.shinobicraft";

    public static final KeyMapping CYCLE_JUTSU_KEY = new KeyMapping(
            "key.shinobicraft.cycle_jutsu", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping USE_JUTSU_KEY = new KeyMapping(
            "key.shinobicraft.use_jutsu", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);

    public static final KeyMapping CHARGE_CHAKRA_KEY = new KeyMapping(
            "key.shinobicraft.charge_chakra", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
}