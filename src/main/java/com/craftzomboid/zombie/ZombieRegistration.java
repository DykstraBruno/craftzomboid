package com.craftzomboid.zombie;

import com.craftzomboid.CraftZomboid;
import com.craftzomboid.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Mod-bus subscriber for one-shot zombie wiring:
 *   - EntityAttributeCreationEvent: attribute supplier for CRAFT_ZOMBIE
 *   - SpawnPlacementRegisterEvent: same surface-on-block spawn rule as
 *     vanilla Monster, registered to MOTION_BLOCKING_NO_LEAVES so spawns
 *     land on solid surfaces in night/dark conditions.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZombieRegistration {

    private ZombieRegistration() {}

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.CRAFT_ZOMBIE.get(), CraftZombieEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.CRAFT_ZOMBIE.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
