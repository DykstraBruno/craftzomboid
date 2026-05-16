package com.craftzomboid.survival.spoilage;

import net.minecraft.ChatFormatting;

/**
 * Discrete bucket of how spoiled a perishable stack is.
 *
 * Transition thresholds are in ticks-since-stamped, with one MC day = 24000 ticks:
 *   FRESH   <  3 days
 *   STALE   3..5 days  (50% spoilage progress)
 *   ROTTEN  >= 5 days  (100% spoiled, eating penalties apply)
 *
 * Fridge time is subtracted from elapsed before bucketing, so refrigerated
 * stacks effectively age slower at the configured multiplier.
 */
public enum SpoilageState {
    FRESH ("fresh",  ChatFormatting.GREEN,  0L),
    STALE ("stale",  ChatFormatting.YELLOW, 24000L * 3),
    ROTTEN("rotten", ChatFormatting.RED,    24000L * 5);

    /** Ticks of refrigeration count as this fraction of real time. */
    public static final float FRIDGE_AGING_MULTIPLIER = 0.25f;

    private final String id;
    private final ChatFormatting color;
    private final long minEffectiveAge;

    SpoilageState(String id, ChatFormatting color, long minEffectiveAge) {
        this.id = id;
        this.color = color;
        this.minEffectiveAge = minEffectiveAge;
    }

    public String getId()                { return id; }
    public ChatFormatting getColor()     { return color; }
    public long getMinEffectiveAge()     { return minEffectiveAge; }

    public static SpoilageState of(long effectiveAgeTicks) {
        SpoilageState picked = FRESH;
        for (SpoilageState s : values()) {
            if (effectiveAgeTicks >= s.minEffectiveAge) picked = s;
        }
        return picked;
    }
}
