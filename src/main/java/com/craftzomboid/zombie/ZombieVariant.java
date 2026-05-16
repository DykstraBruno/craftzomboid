package com.craftzomboid.zombie;

/**
 * Behavior templates synced via SynchedEntityData and selected at spawn or via
 * spawn-rule mutation. Each variant tweaks attributes; goals branch on the
 * variant at tick-time rather than swapping at runtime.
 *
 * - SHAMBLER: default. Slow, low HP, simple chase-and-melee.
 * - CRAWLER:  legs gone — very slow base speed, but burst when target within
 *             ~2 blocks. Smaller hitbox.
 * - STALKER:  reactive. Aggro radius wider, on first hit emits an audio
 *             beacon that wakes nearby zombies (handled by SoundPerception).
 */
public enum ZombieVariant {
    SHAMBLER("shambler"),
    CRAWLER ("crawler"),
    STALKER ("stalker");

    private final String id;

    ZombieVariant(String id) { this.id = id; }

    public String getId() { return id; }

    public static ZombieVariant byOrdinal(int i) {
        ZombieVariant[] v = values();
        if (i < 0 || i >= v.length) return SHAMBLER;
        return v[i];
    }
}
