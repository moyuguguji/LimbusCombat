package top.morenrx.limbuscombat.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class EntityStaggerData implements INBTSerializable<CompoundTag> {
    private boolean initializedAttributes = false;
    private int brokenThresholdMask = 0;
    private boolean wasAiDisabledByStagger = false;
    private int staggerRemainingTicks = 0;
    private int staggerAmplifier = 0;

    // Transient server-side cache to avoid redundant boss-bar packets
    private transient int lastSyncedBossBarHash = Integer.MIN_VALUE;

    public boolean isInitializedAttributes() {
        return initializedAttributes;
    }

    public void setInitializedAttributes(boolean initializedAttributes) {
        this.initializedAttributes = initializedAttributes;
    }

    public int getBrokenThresholdMask() {
        return brokenThresholdMask;
    }

    public void setBrokenThresholdMask(int brokenThresholdMask) {
        this.brokenThresholdMask = brokenThresholdMask;
    }

    public boolean isBroken(int index) {
        if (index < 0 || index >= 32) {
            return false;
        }
        return (brokenThresholdMask & (1 << index)) != 0;
    }

    public void markBroken(int index) {
        if (index >= 0 && index < 32) {
            brokenThresholdMask |= (1 << index);
        }
    }

    public boolean wasAiDisabledByStagger() {
        return wasAiDisabledByStagger;
    }

    public void setWasAiDisabledByStagger(boolean wasAiDisabledByStagger) {
        this.wasAiDisabledByStagger = wasAiDisabledByStagger;
    }

    public int getStaggerRemainingTicks() {
        return staggerRemainingTicks;
    }

    public void setStaggerRemainingTicks(int ticks) {
        this.staggerRemainingTicks = Math.max(0, ticks);
    }

    public int getStaggerAmplifier() {
        return staggerAmplifier;
    }

    public void setStaggerAmplifier(int amplifier) {
        this.staggerAmplifier = Math.max(0, amplifier);
    }

    public void setStaggerState(int durationTicks, int amplifier) {
        this.staggerRemainingTicks = Math.max(0, durationTicks);
        this.staggerAmplifier = Math.max(0, amplifier);
    }

    public void clearStaggerState() {
        this.staggerRemainingTicks = 0;
        this.staggerAmplifier = 0;
    }

    public boolean isStaggered() {
        return staggerRemainingTicks > 0;
    }

    public int getLastSyncedBossBarHash() {
        return lastSyncedBossBarHash;
    }

    public void setLastSyncedBossBarHash(int hash) {
        this.lastSyncedBossBarHash = hash;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("InitializedAttributes", initializedAttributes);
        tag.putInt("BrokenThresholdMask", brokenThresholdMask);
        tag.putBoolean("WasAiDisabledByStagger", wasAiDisabledByStagger);
        tag.putInt("StaggerRemainingTicks", staggerRemainingTicks);
        tag.putInt("StaggerAmplifier", staggerAmplifier);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        initializedAttributes = tag.getBoolean("InitializedAttributes");
        brokenThresholdMask = tag.getInt("BrokenThresholdMask");
        wasAiDisabledByStagger = tag.getBoolean("WasAiDisabledByStagger");
        staggerRemainingTicks = tag.getInt("StaggerRemainingTicks");
        staggerAmplifier = tag.getInt("StaggerAmplifier");
    }
}
