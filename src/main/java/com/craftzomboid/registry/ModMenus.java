package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, CraftZomboid.MOD_ID);

    public static final RegistryObject<MenuType<ChestMenu>> FRIDGE = MENU_TYPES.register("fridge",
            () -> IForgeMenuType.create((windowId, inv, data) -> ChestMenu.threeRows(windowId, inv)));

    private ModMenus() {}

    public static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
