package com.craftzomboid.zombie;

import com.craftzomboid.CraftZomboid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Forwards loud vanilla sounds into the SoundPerceptionManager. Filters keep
 * the queue from being flooded by ambient blockstate ticks and footsteps:
 *   - Only AT-position events (we ignore SoundCategory.AMBIENT entirely)
 *   - Volume threshold so quiet step/breath sounds drop
 *   - Categories that meaningfully indicate a target (PLAYERS, BLOCKS,
 *     HOSTILE attack swings) push; MUSIC / VOICE / RECORDS do not
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class SoundPerceptionEvents {

    private static final float MIN_VOLUME = 0.6f;

    private SoundPerceptionEvents() {}

    @SubscribeEvent
    public static void onPlaySound(PlayLevelSoundEvent.AtPosition event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (event.getNewVolume() < MIN_VOLUME) return;
        SoundSource cat = event.getSource();
        if (cat == SoundSource.MUSIC || cat == SoundSource.VOICE
                || cat == SoundSource.RECORDS || cat == SoundSource.AMBIENT) return;

        BlockPos pos = new BlockPos(
                (int) Math.floor(event.getPosition().x),
                (int) Math.floor(event.getPosition().y),
                (int) Math.floor(event.getPosition().z));
        SoundPerceptionManager.get(sl)
                .push(pos, event.getNewVolume(), sl.getGameTime(),
                        SoundPerceptionManager.DEFAULT_EXPIRY_TICKS);
    }
}
