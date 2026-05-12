package com.craftzomboid.registry;

import com.craftzomboid.CraftZomboid;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CraftZomboid.MOD_ID);

    private ModSounds() {}

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
