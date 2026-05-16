package com.craftzomboid;

import com.craftzomboid.network.NetworkHandler;
import com.craftzomboid.registry.ModBlockEntities;
import com.craftzomboid.registry.ModBlocks;
import com.craftzomboid.registry.ModCapabilities;
import com.craftzomboid.registry.ModCreativeTabs;
import com.craftzomboid.registry.ModDamageTypes;
import com.craftzomboid.registry.ModEffects;
import com.craftzomboid.registry.ModEntities;
import com.craftzomboid.registry.ModItems;
import com.craftzomboid.registry.ModMenus;
import com.craftzomboid.registry.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(CraftZomboid.MOD_ID)
public final class CraftZomboid {

    public static final String MOD_ID = "craftzomboid";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CraftZomboid() {
        final IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modBus);
        ModBlocks.register(modBus);
        ModBlockEntities.register(modBus);
        ModEntities.register(modBus);
        ModEffects.register(modBus);
        ModSounds.register(modBus);
        ModMenus.register(modBus);
        ModDamageTypes.register(modBus);
        ModCreativeTabs.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        modBus.addListener(ModCapabilities::onRegister);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkHandler::register);
        LOGGER.info("CraftZomboid common setup complete");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("CraftZomboid client setup complete");
    }
}
