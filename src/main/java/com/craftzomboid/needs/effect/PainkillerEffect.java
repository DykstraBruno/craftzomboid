package com.craftzomboid.needs.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Marker effect read by MoodleEvaluator to suppress the Pain moodle. No
 * per-tick behavior of its own — duration is the suppression window.
 */
public final class PainkillerEffect extends MobEffect {

    public PainkillerEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD8C078);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // no-op — presence of the effect is the only signal
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false;
    }
}
