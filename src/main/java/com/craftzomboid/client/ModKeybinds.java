package com.craftzomboid.client;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.client.screen.BodyDiagramScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, value = Dist.CLIENT)
public final class ModKeybinds {

    public static final String CATEGORY = "key.categories." + CraftZomboid.MOD_ID;

    public static final KeyMapping OPEN_BODY_DIAGRAM = new KeyMapping(
            "key." + CraftZomboid.MOD_ID + ".open_body_diagram",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_H,
            CATEGORY
    );

    private ModKeybinds() {}

    @Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRegister(RegisterKeyMappingsEvent event) {
            event.register(OPEN_BODY_DIAGRAM);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (OPEN_BODY_DIAGRAM.consumeClick()) {
            mc.setScreen(new BodyDiagramScreen());
        }
    }
}
