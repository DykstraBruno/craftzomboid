package com.craftzomboid.needs;

/**
 * Classification of wounds. Drives default bleed rate, infection susceptibility,
 * and which treatment items apply.
 */
public enum WoundType {
    SCRATCH   ("scratch",   0.05f, 0.10f, false),
    BITE      ("bite",      0.20f, 1.00f, false),
    LACERATION("laceration",0.30f, 0.25f, false),
    BURN      ("burn",      0.00f, 0.40f, false),
    FRACTURE  ("fracture",  0.00f, 0.00f, true);

    private final String id;
    private final float defaultBleedRate;   // HP per server tick while unbandaged
    private final float baseInfectionChance;// per-second roll when uncleaned
    private final boolean immobilizing;     // FRACTURE blocks limb until splinted

    WoundType(String id, float bleed, float infection, boolean immobilizing) {
        this.id = id;
        this.defaultBleedRate = bleed;
        this.baseInfectionChance = infection;
        this.immobilizing = immobilizing;
    }

    public String getId()                { return id; }
    public float getDefaultBleedRate()   { return defaultBleedRate; }
    public float getBaseInfectionChance(){ return baseInfectionChance; }
    public boolean isImmobilizing()      { return immobilizing; }

    public static WoundType byId(String id) {
        for (WoundType t : values()) if (t.id.equals(id)) return t;
        return SCRATCH;
    }
}
