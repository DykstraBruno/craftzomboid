package com.craftzomboid.needs;

import java.util.EnumMap;
import java.util.Map;

/**
 * Pure threshold function from numeric stats to per-Moodle severity level (0..4).
 * 0 = inactive (not rendered), 4 = max alarm.
 *
 * Input is a Snapshot record so the same evaluator runs on both:
 *   - server side, against authoritative PlayerStats + BodyPartHealth
 *   - client side, against ClientStatsCache + ClientBodyHealthCache
 * Keeping them in sync means the HUD shows what the server "thinks" is true.
 */
public final class MoodleEvaluator {

    private MoodleEvaluator() {}

    public static Map<Moodle, Integer> evaluate(Snapshot s) {
        EnumMap<Moodle, Integer> out = new EnumMap<>(Moodle.class);
        out.put(Moodle.HUNGRY,       levelLow(s.hunger,     60, 40, 20, 5));
        out.put(Moodle.THIRSTY,      levelLow(s.thirst,     70, 45, 25, 10));
        out.put(Moodle.TIRED,        levelHigh(s.fatigue,   60, 75, 85, 95));
        out.put(Moodle.PANICKED,     levelHigh(s.panic,     30, 50, 70, 90));
        out.put(Moodle.BORED,        levelHigh(s.boredom,   50, 65, 80, 95));
        out.put(Moodle.SAD,          levelLow(s.happiness,  40, 30, 20, 10));
        out.put(Moodle.HYPOTHERMIC,  levelLow(s.temperature, 5, 0, -5, -10));
        out.put(Moodle.HYPERTHERMIC, levelHigh(s.temperature, 33, 35, 37, 39));

        out.put(Moodle.BLEEDING,  Math.min(4, s.bleedingCount));
        out.put(Moodle.PAIN,      s.painSuppressed ? 0 : levelHigh(s.totalSeverity, 0.4f, 0.8f, 1.5f, 2.5f));
        out.put(Moodle.SICK,      s.anyInfected ? 2 : 0);
        out.put(Moodle.ZOMBIFIED, s.anyZombified ? 4 : 0);
        return out;
    }

    private static int levelLow(float v, float t1, float t2, float t3, float t4) {
        if (v <= t4) return 4;
        if (v <= t3) return 3;
        if (v <= t2) return 2;
        if (v <= t1) return 1;
        return 0;
    }

    private static int levelHigh(float v, float t1, float t2, float t3, float t4) {
        if (v >= t4) return 4;
        if (v >= t3) return 3;
        if (v >= t2) return 2;
        if (v >= t1) return 1;
        return 0;
    }

    public static final class Snapshot {
        public final float hunger, thirst, fatigue, panic, boredom, happiness, temperature;
        public final int bleedingCount;
        public final float totalSeverity;
        public final boolean anyInfected;
        public final boolean anyZombified;
        public final boolean painSuppressed;

        public Snapshot(float hunger, float thirst, float fatigue, float panic,
                        float boredom, float happiness, float temperature,
                        int bleedingCount, float totalSeverity,
                        boolean anyInfected, boolean anyZombified, boolean painSuppressed) {
            this.hunger = hunger;
            this.thirst = thirst;
            this.fatigue = fatigue;
            this.panic = panic;
            this.boredom = boredom;
            this.happiness = happiness;
            this.temperature = temperature;
            this.bleedingCount = bleedingCount;
            this.totalSeverity = totalSeverity;
            this.anyInfected = anyInfected;
            this.anyZombified = anyZombified;
            this.painSuppressed = painSuppressed;
        }
    }
}
