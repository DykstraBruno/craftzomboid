package com.craftzomboid.needs;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.network.SyncBodyHealthPacket;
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
public final class BodyPartHealthAttacher {

    public static final ResourceLocation CAP_KEY =
            new ResourceLocation(CraftZomboid.MOD_ID, "body_health");

    private BodyPartHealthAttacher() {}

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<net.minecraft.world.entity.Entity> event) {
        if (event.getObject() instanceof Player) {
            BodyPartHealthProvider provider = new BodyPartHealthProvider();
            event.addCapability(CAP_KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            copy(event.getOriginal(), event.getEntity(), false);
        } else {
            event.getOriginal().reviveCaps();
            copy(event.getOriginal(), event.getEntity(), true);
            event.getOriginal().invalidateCaps();
        }
    }

    private static void copy(Player from, Player to, boolean wasDeath) {
        from.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(src ->
            to.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(dst -> {
                dst.copyFrom(src);
                if (wasDeath) {
                    dst.resetForRespawn();
                }
            })
        );
    }

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(data -> {
                data.markDirty();
                NetworkHandler.sendToPlayer(sp, new SyncBodyHealthPacket(data));
            });
        }
    }
}
