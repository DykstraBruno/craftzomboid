package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.survival.medical.MedicalItem;
import com.craftzomboid.survival.medical.MedicalItem.TreatmentKind;
import com.craftzomboid.survival.tools.CanOpenerItem;
import com.craftzomboid.survival.tools.CannedFoodItem;
import com.craftzomboid.survival.tools.CrowbarItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CraftZomboid.MOD_ID);

    public static final RegistryObject<Item> BANDAGE = ITEMS.register("bandage",
            () -> new MedicalItem(new Item.Properties().stacksTo(8), TreatmentKind.BANDAGE));

    public static final RegistryObject<Item> STERILIZED_BANDAGE = ITEMS.register("sterilized_bandage",
            () -> new MedicalItem(new Item.Properties().stacksTo(8), TreatmentKind.STERILIZED_BANDAGE));

    public static final RegistryObject<Item> DISINFECTANT = ITEMS.register("disinfectant",
            () -> new MedicalItem(new Item.Properties().stacksTo(1).durability(8), TreatmentKind.DISINFECTANT));

    public static final RegistryObject<Item> SPLINT = ITEMS.register("splint",
            () -> new MedicalItem(new Item.Properties().stacksTo(4), TreatmentKind.SPLINT));

    public static final RegistryObject<Item> PAINKILLERS = ITEMS.register("painkillers",
            () -> new MedicalItem(new Item.Properties().stacksTo(16), TreatmentKind.PAINKILLERS));

    public static final RegistryObject<Item> SUTURE_NEEDLE = ITEMS.register("suture_needle",
            () -> new MedicalItem(new Item.Properties().stacksTo(1).durability(4), TreatmentKind.SUTURE));

    public static final RegistryObject<Item> CROWBAR = ITEMS.register("crowbar",
            () -> new CrowbarItem(new Item.Properties().stacksTo(1).durability(250)));

    public static final RegistryObject<Item> CAN_OPENER = ITEMS.register("can_opener",
            () -> new CanOpenerItem(new Item.Properties().stacksTo(1).durability(64)));

    private static final FoodProperties BEANS_FOOD = new FoodProperties.Builder()
            .nutrition(6).saturationMod(0.5f).build();

    private static final FoodProperties CORN_FOOD = new FoodProperties.Builder()
            .nutrition(5).saturationMod(0.4f).build();

    public static final RegistryObject<Item> CANNED_BEANS = ITEMS.register("canned_beans",
            () -> new CannedFoodItem(new Item.Properties().stacksTo(16).food(BEANS_FOOD)));

    public static final RegistryObject<Item> CANNED_CORN = ITEMS.register("canned_corn",
            () -> new CannedFoodItem(new Item.Properties().stacksTo(16).food(CORN_FOOD)));

    private ModItems() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
