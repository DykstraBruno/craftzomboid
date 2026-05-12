package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ModDamageTypes {

    public static final ResourceKey<DamageType> BLEEDING =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new ResourceLocation(CraftZomboid.MOD_ID, "bleeding"));

    public static final ResourceKey<DamageType> ZOMBIE_BITE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new ResourceLocation(CraftZomboid.MOD_ID, "zombie_bite"));

    public static final ResourceKey<DamageType> ZOMBIE_SCRATCH =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new ResourceLocation(CraftZomboid.MOD_ID, "zombie_scratch"));

    public static final ResourceKey<DamageType> INFECTION_FEVER =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    new ResourceLocation(CraftZomboid.MOD_ID, "infection_fever"));

    private ModDamageTypes() {}

    public static void register(IEventBus bus) {
        // DamageTypes are datapack-registered. Datagen will emit JSONs under
        // data/craftzomboid/damage_type/. Method kept for symmetry with other
        // registry initializers and future tag bootstrap hooks.
    }
}
