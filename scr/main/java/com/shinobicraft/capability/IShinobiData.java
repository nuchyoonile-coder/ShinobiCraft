package com.shinobicraft.capability;

import net.minecraft.nbt.CompoundTag;

public interface IShinobiData {
    float getChakra();
    void setChakra(float chakra);
    float getMaxChakra();
    void consumeChakra(float amount);
    void regenChakra(float amount);

    int getSelectedJutsu();
    void cycleJutsu();

    String getActiveHeldJutsu();
    void setActiveHeldJutsu(String jutsu);

    boolean isCharging();
    void setCharging(boolean charging);

    void copyFrom(IShinobiData source);
    void saveNBTData(CompoundTag nbt);
    void loadNBTData(CompoundTag nbt);
}