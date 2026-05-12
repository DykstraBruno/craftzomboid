package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEffects {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CraftZomboid.MOD_ID);

    private ModEffects() {}

    public static void register(IEventBus bus) {
        MOB_EFFECTS.register(bus);
    }
}
