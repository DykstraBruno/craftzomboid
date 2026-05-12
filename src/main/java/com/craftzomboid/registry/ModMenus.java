package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, CraftZomboid.MOD_ID);

    private ModMenus() {}

    public static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
