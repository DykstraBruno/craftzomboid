package com.craftzomboid.needs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;

/**
 * Resolves a target ambient temperature in Celsius for a player and blends
 * the player's tracked body temperature toward it. Pure with respect to
 * world state: reads biome and weather, mutates nothing except the supplied
 * PlayerStats.
 *
 * Inputs:
 *   - biome.getBaseTemperature() — vanilla 0..2 abstract scale
 *   - rain / thunder — cooling
 *   - night — cooling
 *   - altitude — cooling above sea level
 *   - in-water / wet — accelerated cooling
 *   - on fire / lava-near — heating
 */
public final class TemperatureModel {

    /** Approach rate per second toward target ambient (Newton-cooling factor). */
    private static final float APPROACH_RATE_PER_SEC = 0.08f;

    /** Damp factor when player is wet — water carries heat faster. */
    private static final float WET_RATE_MULT = 2.5f;

    private TemperatureModel() {}

    /**
     * Returns target Celsius for the world+location. Uses Minecraft's abstract
     * biome temperature scale (0=cold, ~0.5=temperate, 1=warm, 2=desert) and
     * maps it onto a real-world-ish Celsius range that PlayerStats already
     * tracks (-10..40).
     */
    public static float ambient(Level level, BlockPos pos) {
        Biome biome = level.getBiome(pos).value();
        float biomeT = biome.getBaseTemperature();
        // map 0..2 → -5..35 (icy biomes feel cold, deserts hot)
        float celsius = -5f + biomeT * 20f;

        if (level.isRaining())   celsius -= 4f;
        if (level.isThundering()) celsius -= 2f;
        if (!level.isDay())       celsius -= 5f;

        // altitude cools above sea level
        int altitude = pos.getY() - level.getSeaLevel();
        if (altitude > 0) celsius -= Math.min(15f, altitude * 0.05f);

        return celsius;
    }

    /**
     * Blend the stat toward ambient. Should be called once per second. Wetness
     * and direct hot/cold sources are layered as additional bias terms on the
     * approach rate.
     */
    public static void tickOneSecond(ServerPlayer player, PlayerStats stats) {
        float target = ambient(player.level(), player.blockPosition());

        boolean inPowderSnow = player.level().getBlockState(player.blockPosition()).is(Blocks.POWDER_SNOW);
        float rate = APPROACH_RATE_PER_SEC;
        if (player.isInWaterOrRain() || inPowderSnow) rate *= WET_RATE_MULT;
        if (player.isOnFire())  target = Math.max(target, 50f);
        if (player.isInLava())  target = Math.max(target, 80f);

        float current = stats.getTemperature();
        float next = current + (target - current) * rate;
        stats.setTemperature(next);
    }
}
