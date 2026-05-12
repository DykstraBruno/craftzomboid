package com.craftzomboid.needs;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.network.SyncStatsPacket;
import com.craftzomboid.registry.ModCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class PlayerStatsAttacher {

    public static final ResourceLocation CAP_KEY =
            new ResourceLocation(CraftZomboid.MOD_ID, "player_stats");

    private PlayerStatsAttacher() {}

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<net.minecraft.world.entity.Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerStatsProvider provider = new PlayerStatsProvider();
            event.addCapability(CAP_KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    /**
     * Carry stats across dimension change AND death. On death we additionally
     * reset transient values; chronic state (weight, future infection flag)
     * survives the respawn so the apocalypse stays unforgiving.
     */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            copy(event.getOriginal(), event.getEntity(), false);
        } else {
            // need invalidated caps usable temporarily during clone
            event.getOriginal().reviveCaps();
            copy(event.getOriginal(), event.getEntity(), true);
            event.getOriginal().invalidateCaps();
        }
    }

    private static void copy(Player from, Player to, boolean wasDeath) {
        from.getCapability(ModCapabilities.PLAYER_STATS).ifPresent(srcStats ->
            to.getCapability(ModCapabilities.PLAYER_STATS).ifPresent(dstStats -> {
                dstStats.copyFrom(srcStats);
                if (wasDeath) {
                    dstStats.resetForRespawn();
                }
            })
        );
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(ModCapabilities.PLAYER_STATS).ifPresent(stats -> {
                stats.markDirty();
                NetworkHandler.sendToPlayer(sp, new SyncStatsPacket(stats));
            });
        }
    }
}
