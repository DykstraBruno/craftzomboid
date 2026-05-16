package com.craftzomboid.registry;

import com.craftzomboid.needs.BodyPartHealth;
import com.craftzomboid.needs.PlayerStats;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class ModCapabilities {

    public static final Capability<PlayerStats> PLAYER_STATS =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final Capability<BodyPartHealth> BODY_HEALTH =
            CapabilityManager.get(new CapabilityToken<>() {});

    private ModCapabilities() {}

    public static void onRegister(RegisterCapabilitiesEvent event) {
        event.register(PlayerStats.class);
        event.register(BodyPartHealth.class);
    }
}
