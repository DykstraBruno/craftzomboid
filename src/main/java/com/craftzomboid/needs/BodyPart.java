package com.craftzomboid.needs;

/**
 * Anatomical regions tracked by BodyPartHealth. Hit-weight is the relative
 * probability that an incoming generic attack lands on this part when no
 * better information is available (sums to 100 across all six).
 */
public enum BodyPart {
    HEAD   ("head",    10),
    TORSO  ("torso",   40),
    L_ARM  ("l_arm",   12),
    R_ARM  ("r_arm",   13),
    L_LEG  ("l_leg",   12),
    R_LEG  ("r_leg",   13);

    private final String id;
    private final int hitWeight;

    BodyPart(String id, int hitWeight) {
        this.id = id;
        this.hitWeight = hitWeight;
    }

    public String getId()       { return id; }
    public int getHitWeight()   { return hitWeight; }

    public static BodyPart byId(String id) {
        for (BodyPart p : values()) if (p.id.equals(id)) return p;
        return TORSO;
    }
}
