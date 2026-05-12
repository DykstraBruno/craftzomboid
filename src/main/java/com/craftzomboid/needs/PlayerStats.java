package com.craftzomboid.needs;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/**
 * Continuous-valued player needs. Server is the source of truth; clients
 * receive snapshots via SyncStatsPacket. All mutations go through clamp
 * helpers so values stay in their declared ranges.
 */
public final class PlayerStats {

    public static final float HUNGER_MAX = 100f;
    public static final float THIRST_MAX = 100f;
    public static final float FATIGUE_MAX = 100f;
    public static final float PANIC_MAX = 100f;
    public static final float BOREDOM_MAX = 100f;
    public static final float HAPPINESS_MAX = 100f;
    public static final float TEMPERATURE_MIN = -10f;
    public static final float TEMPERATURE_MAX = 40f;
    public static final float WEIGHT_MIN = 40f;
    public static final float WEIGHT_MAX = 150f;

    private float hunger = HUNGER_MAX;
    private float thirst = THIRST_MAX;
    private float fatigue = 0f;
    private float panic = 0f;
    private float boredom = 0f;
    private float happiness = 60f;
    private float temperature = 20f;
    private float weight = 75f;
    private float caloriesToday = 0f;

    private long lastSyncTick = Long.MIN_VALUE;
    private boolean dirty = true;

    public float getHunger()       { return hunger; }
    public float getThirst()       { return thirst; }
    public float getFatigue()      { return fatigue; }
    public float getPanic()        { return panic; }
    public float getBoredom()      { return boredom; }
    public float getHappiness()    { return happiness; }
    public float getTemperature()  { return temperature; }
    public float getWeight()       { return weight; }
    public float getCaloriesToday(){ return caloriesToday; }

    public void setHunger(float v)      { hunger      = clamp(v, 0, HUNGER_MAX);                markDirty(); }
    public void setThirst(float v)      { thirst      = clamp(v, 0, THIRST_MAX);                markDirty(); }
    public void setFatigue(float v)     { fatigue     = clamp(v, 0, FATIGUE_MAX);               markDirty(); }
    public void setPanic(float v)       { panic       = clamp(v, 0, PANIC_MAX);                 markDirty(); }
    public void setBoredom(float v)     { boredom     = clamp(v, 0, BOREDOM_MAX);               markDirty(); }
    public void setHappiness(float v)   { happiness   = clamp(v, 0, HAPPINESS_MAX);             markDirty(); }
    public void setTemperature(float v) { temperature = clamp(v, TEMPERATURE_MIN, TEMPERATURE_MAX); markDirty(); }
    public void setWeight(float v)      { weight      = clamp(v, WEIGHT_MIN, WEIGHT_MAX);       markDirty(); }
    public void setCaloriesToday(float v){ caloriesToday = Math.max(0, v);                       markDirty(); }

    public void addHunger(float d)      { setHunger(hunger + d); }
    public void addThirst(float d)      { setThirst(thirst + d); }
    public void addFatigue(float d)     { setFatigue(fatigue + d); }
    public void addPanic(float d)       { setPanic(panic + d); }
    public void addBoredom(float d)     { setBoredom(boredom + d); }
    public void addHappiness(float d)   { setHappiness(happiness + d); }
    public void addTemperature(float d) { setTemperature(temperature + d); }
    public void addCalories(float d)    { setCaloriesToday(caloriesToday + d); }

    public boolean isDirty()           { return dirty; }
    public void clearDirty()           { dirty = false; }
    public void markDirty()            { dirty = true; }
    public long getLastSyncTick()      { return lastSyncTick; }
    public void setLastSyncTick(long t){ lastSyncTick = t; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("hunger", hunger);
        tag.putFloat("thirst", thirst);
        tag.putFloat("fatigue", fatigue);
        tag.putFloat("panic", panic);
        tag.putFloat("boredom", boredom);
        tag.putFloat("happiness", happiness);
        tag.putFloat("temperature", temperature);
        tag.putFloat("weight", weight);
        tag.putFloat("caloriesToday", caloriesToday);
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag.contains("hunger"))        hunger        = tag.getFloat("hunger");
        if (tag.contains("thirst"))        thirst        = tag.getFloat("thirst");
        if (tag.contains("fatigue"))       fatigue       = tag.getFloat("fatigue");
        if (tag.contains("panic"))         panic         = tag.getFloat("panic");
        if (tag.contains("boredom"))       boredom       = tag.getFloat("boredom");
        if (tag.contains("happiness"))     happiness     = tag.getFloat("happiness");
        if (tag.contains("temperature"))   temperature   = tag.getFloat("temperature");
        if (tag.contains("weight"))        weight        = tag.getFloat("weight");
        if (tag.contains("caloriesToday")) caloriesToday = tag.getFloat("caloriesToday");
        markDirty();
    }

    public void copyFrom(PlayerStats src) {
        this.hunger = src.hunger;
        this.thirst = src.thirst;
        this.fatigue = src.fatigue;
        this.panic = src.panic;
        this.boredom = src.boredom;
        this.happiness = src.happiness;
        this.temperature = src.temperature;
        this.weight = src.weight;
        this.caloriesToday = src.caloriesToday;
        markDirty();
    }

    /** Reset all transient stats but keep weight (long-term body composition). */
    public void resetForRespawn() {
        hunger = HUNGER_MAX;
        thirst = THIRST_MAX;
        fatigue = 0f;
        panic = 0f;
        boredom = 0f;
        happiness = 60f;
        temperature = 20f;
        caloriesToday = 0f;
        markDirty();
    }

    private static float clamp(float v, float lo, float hi) { return Mth.clamp(v, lo, hi); }
}
