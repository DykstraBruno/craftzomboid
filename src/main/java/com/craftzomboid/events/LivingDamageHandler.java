package com.craftzomboid.events;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.needs.BodyPartHealth;
import com.craftzomboid.needs.Wound;
import com.craftzomboid.needs.WoundType;
import com.craftzomboid.registry.ModCapabilities;
import com.craftzomboid.util.DamageRouting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

/**
 * Translates incoming damage on a player into a Wound on a BodyPart, then
 * lets vanilla apply the residual HP damage. Runs at NORMAL priority so
 * armor / resistance modifiers from other mods have already adjusted the
 * amount, but before the final HP subtraction.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class LivingDamageHandler {

    private static final Random RNG = new Random();

    private LivingDamageHandler() {}

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (event.getAmount() <= 0f) return;

        WoundType type = DamageRouting.pickWoundType(event.getSource(), RNG);
        if (type == null) return;

        BodyPart part = DamageRouting.pickBodyPart(player, event.getSource(), RNG);
        float severity = Math.min(1f, event.getAmount() / 10f);

        player.getCapability(ModCapabilities.BODY_HEALTH).ifPresent(body ->
            inflictWound(body, part, type, severity, player.level().getGameTime()));
    }

    private static void inflictWound(BodyPartHealth body, BodyPart part,
                                     WoundType type, float severity, long tick) {
        body.addWound(part, new Wound(type, severity, tick));
    }
}
