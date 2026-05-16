package com.craftzomboid.needs;

import net.minecraft.nbt.CompoundTag;

/**
 * A single open wound on a BodyPart. Mutable so the ticker can update
 * severity, bleed, and infection state in place without churning records.
 */
public final class Wound {

    private WoundType type;
    private float severity;      // 0..1, higher hurts to treat / slower to heal
    private float bleedRate;     // HP per server tick while unbandaged
    private boolean infected;    // generic bacterial infection
    private boolean zombified;   // zombie virus — terminal, no cure
    private boolean bandaged;
    private boolean cleaned;     // disinfectant applied
    private boolean splinted;    // FRACTURE only
    private long appliedTick;

    public Wound() {}

    public Wound(WoundType type, float severity, long appliedTick) {
        this.type = type;
        this.severity = severity;
        this.bleedRate = type.getDefaultBleedRate() * severity;
        this.appliedTick = appliedTick;
    }

    public WoundType getType()    { return type; }
    public float getSeverity()    { return severity; }
    public float getBleedRate()   { return bandaged ? bleedRate * 0.2f : bleedRate; }
    public boolean isInfected()   { return infected; }
    public boolean isZombified()  { return zombified; }
    public boolean isBandaged()   { return bandaged; }
    public boolean isCleaned()    { return cleaned; }
    public boolean isSplinted()   { return splinted; }
    public long getAppliedTick()  { return appliedTick; }

    public void setSeverity(float v)  { severity = Math.max(0f, Math.min(1f, v)); }
    public void setBleedRate(float v) { bleedRate = Math.max(0f, v); }
    public void setInfected(boolean v){ infected = v; }
    public void setZombified(boolean v){ zombified = v; }
    public void setBandaged(boolean v){ bandaged = v; }
    public void setCleaned(boolean v) { cleaned = v; }
    public void setSplinted(boolean v){ splinted = v; }

    /** True once severity reaches zero AND nothing chronic remains. */
    public boolean isHealed() {
        return severity <= 0f && !infected && !zombified;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.getId());
        tag.putFloat("severity", severity);
        tag.putFloat("bleedRate", bleedRate);
        tag.putBoolean("infected", infected);
        tag.putBoolean("zombified", zombified);
        tag.putBoolean("bandaged", bandaged);
        tag.putBoolean("cleaned", cleaned);
        tag.putBoolean("splinted", splinted);
        tag.putLong("appliedTick", appliedTick);
        return tag;
    }

    public static Wound load(CompoundTag tag) {
        Wound w = new Wound();
        w.type = WoundType.byId(tag.getString("type"));
        w.severity = tag.getFloat("severity");
        w.bleedRate = tag.getFloat("bleedRate");
        w.infected = tag.getBoolean("infected");
        w.zombified = tag.getBoolean("zombified");
        w.bandaged = tag.getBoolean("bandaged");
        w.cleaned = tag.getBoolean("cleaned");
        w.splinted = tag.getBoolean("splinted");
        w.appliedTick = tag.getLong("appliedTick");
        return w;
    }
}
