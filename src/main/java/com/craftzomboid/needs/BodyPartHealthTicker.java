package com.craftzomboid.needs;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.network.SyncBodyHealthPacket;
import com.craftzomboid.registry.ModCapabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Random;

/**
 * Per-second body-state tick: bleed damage, infection-roll for uncleaned
 * wounds, slow healing for bandaged ones, and dirty-sync.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class BodyPartHealthTicker {

    private static final int TICKS_PER_SECOND = 20;
    private static final int SYNC_INTERVAL_TICKS = 10;
    private static final float HEALING_PER_SEC = 0.001f;
    private static final Random RNG = new Random();

    private BodyPartHealthTicker() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.side.isClient()) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.isCreative() || sp.isSpectator()) return;

        long tick = sp.level().getGameTime();
        boolean secondBoundary = tick % TICKS_PER_SECOND == 0;

        sp.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(body -> {
            if (secondBoundary) tickOneSecond(sp, body);

            if (body.isDirty() && tick - body.getLastSyncTick() >= SYNC_INTERVAL_TICKS) {
                NetworkHandler.sendToPlayer(sp, new SyncBodyHealthPacket(body));
                body.setLastSyncTick(tick);
                body.clearDirty();
            }
        });
    }

    private static void tickOneSecond(ServerPlayer player, BodyPartHealth body) {
        float bleed = body.totalBleedRate();
        if (bleed > 0f) {
            player.hurt(player.level().damageSources().generic(), bleed);
            body.markDirty();
        }

        for (BodyPart part : BodyPart.values()) {
            List<Wound> list = body.getWounds(part);
            for (int i = list.size() - 1; i >= 0; i--) {
                Wound w = list.get(i);
                progressWound(w);
                if (w.isHealed()) {
                    list.remove(i);
                    body.markDirty();
                }
            }
        }
    }

    private static void progressWound(Wound w) {
        if (!w.isCleaned() && !w.isInfected() && !w.isZombified()) {
            float perSecond = w.getType().getBaseInfectionChance() / 600f;
            if (RNG.nextFloat() < perSecond) {
                w.setInfected(true);
            }
        }
        if (w.isBandaged() && w.getBleedRate() < 0.05f && !w.isZombified()) {
            w.setSeverity(w.getSeverity() - HEALING_PER_SEC);
            if (w.getSeverity() <= 0f && !w.isInfected()) {
                w.setBleedRate(0f);
            }
        }
    }
}
