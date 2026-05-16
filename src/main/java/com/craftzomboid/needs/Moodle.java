package com.craftzomboid.needs;

/**
 * PZ-style status icons. Each Moodle has 0..4 severity levels — 0 means
 * the moodle is inactive and not rendered. Evaluation is pure: given a
 * snapshot of PlayerStats and BodyPartHealth flags, decide each moodle's
 * current level. See MoodleEvaluator for the rules.
 *
 * Color encodes severity. Icon glyph (a colored shape with a level
 * indicator) is rendered by MoodlesHudOverlay because a real texture
 * atlas is not in scope for first pass.
 */
public enum Moodle {
    HUNGRY      ("hungry",      0xFFE08020),
    THIRSTY     ("thirsty",     0xFF20A0E0),
    TIRED       ("tired",       0xFF808080),
    PANICKED    ("panicked",    0xFFE02020),
    BORED       ("bored",       0xFF7050A0),
    SAD         ("sad",         0xFF305080),
    BLEEDING    ("bleeding",    0xFFC02020),
    PAIN        ("pain",        0xFFA02020),
    SICK        ("sick",        0xFFC0A020),
    HYPOTHERMIC ("hypothermic", 0xFF60A0FF),
    HYPERTHERMIC("hyperthermic",0xFFFF8040),
    ZOMBIFIED   ("zombified",   0xFF8030C0);

    private final String id;
    private final int color;

    Moodle(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String getId() { return id; }
    public int getColor() { return color; }

    public String translationKey() {
        return "moodle.craftzomboid." + id;
    }
}
