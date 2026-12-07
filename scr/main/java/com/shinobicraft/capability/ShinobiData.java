package com.shinobicraft.capability;

import net.minecraft.nbt.CompoundTag;

public class ShinobiData implements IShinobiData {
    private float chakra = 500.0f;
    private float maxChakra = 500.0f;
    private int selectedJutsu = 0; // 0 = Rasengan, 1 = Fireball
    private String activeHeldJutsu = "";
    private boolean isCharging = false;

    @Override public float getChakra() { return chakra; }
    @Override public void setChakra(float chakra) { this.chakra = Math.max(0, Math.min(chakra, maxChakra)); }
    @Override public float getMaxChakra() { return maxChakra; }
    @Override public void consumeChakra(float amount) { setChakra(this.chakra - amount); }
    @Override public void regenChakra(float amount) { setChakra(this.chakra + amount); }

    @Override public int getSelectedJutsu() { return selectedJutsu; }
    @Override public void cycleJutsu() { this.selectedJutsu = (this.selectedJutsu + 1) % 2; }

    @Override public String getActiveHeldJutsu() { return activeHeldJutsu; }
    @Override public void setActiveHeldJutsu(String jutsu) { this.activeHeldJutsu = jutsu; }

    @Override public boolean isCharging() { return isCharging; }
    @Override public void setCharging(boolean charging) { this.isCharging = charging; }

    @Override
    public void copyFrom(IShinobiData source) {
        this.chakra = source.getChakra();
        this.selectedJutsu = source.getSelectedJutsu();
    }

    @Override
    public void saveNBTData(CompoundTag nbt) {
        nbt.putFloat("chakra", chakra);
        nbt.putInt("selectedJutsu", selectedJutsu);
    }

    @Override
    public void loadNBTData(CompoundTag nbt) {
        chakra = nbt.getFloat("chakra");
        selectedJutsu = nbt.getInt("selectedJutsu");
    }
}