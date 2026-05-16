package com.craftzomboid.needs;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.network.SyncStatsPacket;
import com.craftzomboid.registry.ModCapabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Decay loop for PlayerStats. Runs server-side every tick on player END phase.
 * Per-second arithmetic batched at TICKS_PER_SECOND cadence.
 *
 * Decay rates are tuned for a Minecraft day = 20 minutes = 24000 ticks. With
 * default values a player goes from full hunger to zero in ~3 in-game days
 * with no food intake — close to Project Zomboid pacing.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class PlayerStatsTicker {

    private static final int TICKS_PER_SECOND = 20;
    private static final int DAY_TICKS = 24000;

    private static final float HUNGER_PER_SEC      = 100f / (3f * DAY_TICKS / TICKS_PER_SECOND);
    private static final float THIRST_PER_SEC      = 100f / (1.5f * DAY_TICKS / TICKS_PER_SECOND);
    private static final float FATIGUE_PER_SEC     = 100f / (2.0f * DAY_TICKS / TICKS_PER_SECOND);
    private static final float BOREDOM_PER_SEC     = 100f / (4.0f * DAY_TICKS / TICKS_PER_SECOND);

    private static final float PANIC_FADE_PER_SEC  = 1.5f;
    private static final float HAPPINESS_FADE_TO   = 50f;
    private static final float HAPPINESS_RATE      = 0.1f;

    private static final float STARVATION_HP_PER_SEC = 0.5f;
    private static final float DEHYDRATION_HP_PER_SEC = 0.5f;

    private static final int SYNC_INTERVAL_TICKS = 5;

    private PlayerStatsTicker() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.side.isClient()) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.isCreative() || sp.isSpectator()) return;

        sp.getCapability(ModCapabilities.PLAYER_STATS).ifPresent(stats -> {
            long tick = sp.level().getGameTime();

            if (tick % TICKS_PER_SECOND == 0) {
                tickOneSecond(sp, stats);
            }

            // throttled sync — every SYNC_INTERVAL_TICKS if dirty
            if (stats.isDirty() && tick - stats.getLastSyncTick() >= SYNC_INTERVAL_TICKS) {
                NetworkHandler.sendToPlayer(sp, new SyncStatsPacket(stats));
                stats.setLastSyncTick(tick);
                stats.clearDirty();
            }
        });
    }

    private static void tickOneSecond(ServerPlayer player, PlayerStats stats) {
        boolean sprinting = player.isSprinting();
        float activityMul = sprinting ? 1.8f : 1.0f;

        stats.addHunger(-HUNGER_PER_SEC * activityMul);
        stats.addThirst(-THIRST_PER_SEC * activityMul);
        stats.addFatigue(FATIGUE_PER_SEC * activityMul);
        stats.addBoredom(BOREDOM_PER_SEC);

        // panic + happiness drift toward neutrals when nothing is pushing them
        stats.addPanic(-PANIC_FADE_PER_SEC);

        float happDelta = (HAPPINESS_FADE_TO - stats.getHappiness()) * HAPPINESS_RATE;
        stats.addHappiness(happDelta);

        // hunger / thirst damage at empty
        if (stats.getHunger() <= 0f) {
            player.hurt(starvationSource(player), STARVATION_HP_PER_SEC);
        }
        if (stats.getThirst() <= 0f) {
            player.hurt(dehydrationSource(player), DEHYDRATION_HP_PER_SEC);
        }

        // sleeping recovers fatigue fast
        if (player.isSleeping()) {
            stats.addFatigue(-FATIGUE_PER_SEC * 30f);
        }

        TemperatureModel.tickOneSecond(player, stats);

        float t = stats.getTemperature();
        if (t < 5f || t > 35f) {
            stats.addPanic(1.0f);
        }
        if (t < 0f) {
            player.hurt(player.level().damageSources().freeze(), 0.5f);
        } else if (t > 38f) {
            player.hurt(player.level().damageSources().onFire(), 0.5f);
        }
    }

    private static DamageSource starvationSource(ServerPlayer player) {
        return player.level().damageSources().starve();
    }

    private static DamageSource dehydrationSource(ServerPlayer player) {
        return player.level().damageSources().dryOut();
    }
}
