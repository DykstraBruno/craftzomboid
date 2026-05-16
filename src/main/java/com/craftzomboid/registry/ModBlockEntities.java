package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.survival.refrigeration.FridgeBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CraftZomboid.MOD_ID);

    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<BlockEntityType<FridgeBlockEntity>> FRIDGE =
            BLOCK_ENTITIES.register("fridge", () ->
                    BlockEntityType.Builder.<FridgeBlockEntity>of(
                            FridgeBlockEntity::new, ModBlocks.FRIDGE.get()
                    ).build(null));

    private ModBlockEntities() {}

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
