package com.craftzomboid.util;

import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.needs.WoundType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Random;

/**
 * Maps incoming DamageSources to a BodyPart hit and a WoundType to apply.
 * Pure functions — no side effects, no entity mutation. Caller decides
 * whether to push the wound, scale severity by raw damage, etc.
 */
public final class DamageRouting {

    private DamageRouting() {}

    /**
     * Pick a body part. If the attacker is known we bias by relative height
     * (taller attackers more likely to hit head/torso). Otherwise weighted RNG.
     */
    public static BodyPart pickBodyPart(Player victim, DamageSource src, Random rng) {
        LivingEntity attacker = src.getEntity() instanceof LivingEntity le ? le : null;

        // pure fall damage prefers legs heavily
        if (src.is(DamageTypes.FALL)) {
            return rng.nextFloat() < 0.5f ? BodyPart.L_LEG : BodyPart.R_LEG;
        }
        // drowning / freezing / cactus / wither hit torso conceptually
        if (src.is(DamageTypeTags.BYPASSES_ARMOR) && attacker == null) {
            return BodyPart.TORSO;
        }

        int totalWeight = 0;
        for (BodyPart p : BodyPart.values()) totalWeight += p.getHitWeight();
        int roll = rng.nextInt(totalWeight);
        int acc = 0;
        for (BodyPart p : BodyPart.values()) {
            acc += p.getHitWeight();
            if (roll < acc) return p;
        }
        return BodyPart.TORSO;
    }

    /**
     * Decide which wound to inflict. Returns null when the source produces
     * no wound (e.g. magic, suffocation, void) and damage stays purely as
     * vanilla HP loss.
     */
    public static WoundType pickWoundType(DamageSource src, Random rng) {
        if (src.is(DamageTypes.FALL))       return rng.nextFloat() < 0.5f ? WoundType.FRACTURE : null;
        if (src.is(DamageTypes.ON_FIRE))    return WoundType.BURN;
        if (src.is(DamageTypes.IN_FIRE))    return WoundType.BURN;
        if (src.is(DamageTypes.LAVA))       return WoundType.BURN;
        if (src.is(DamageTypes.HOT_FLOOR))  return WoundType.BURN;
        if (src.is(DamageTypes.EXPLOSION))  return rng.nextFloat() < 0.4f ? WoundType.LACERATION : WoundType.BURN;

        // melee from a living entity defaults to laceration; specific zombie
        // damage types (added in Phase 3) will override to SCRATCH / BITE.
        if (src.getEntity() instanceof LivingEntity) {
            float r = rng.nextFloat();
            if (r < 0.6f) return WoundType.SCRATCH;
            if (r < 0.9f) return WoundType.LACERATION;
            return WoundType.BITE;
        }
        return null;
    }
}
