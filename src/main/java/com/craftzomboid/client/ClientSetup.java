package com.craftzomboid.client;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.client.screen.ProximityLootScreen;
import com.craftzomboid.client.zombie.CraftZombieRenderer;
import com.craftzomboid.registry.ModEntities;
import com.craftzomboid.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only mod-bus subscriber for one-shot setup work that touches
 * net.minecraft.client.* (screen factories, entity renderers) and must
 * not be reachable from the dedicated server class load path.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(ModMenus.PROXIMITY_LOOT.get(), ProximityLootScreen::new)
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CRAFT_ZOMBIE.get(), CraftZombieRenderer::new);
    }
}
