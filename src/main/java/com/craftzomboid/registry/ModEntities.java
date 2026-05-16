package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.zombie.CraftZombieEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CraftZomboid.MOD_ID);

    public static final RegistryObject<EntityType<CraftZombieEntity>> CRAFT_ZOMBIE =
            ENTITY_TYPES.register("zombie", () ->
                    EntityType.Builder.<CraftZombieEntity>of(CraftZombieEntity::new, MobCategory.MONSTER)
                            .sized(0.6f, 1.95f)
                            .clientTrackingRange(8)
                            .build(CraftZomboid.MOD_ID + ":zombie"));

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }
}
