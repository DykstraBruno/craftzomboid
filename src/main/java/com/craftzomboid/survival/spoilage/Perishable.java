package com.craftzomboid.survival.spoilage;

import com.craftzomboid.CraftZomboid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Constants for the food spoilage subsystem. Items in the `craftzomboid:perishable`
 * tag participate; everything else is ignored.
 *
 * NBT keys are namespaced to avoid collisions with future item attributes.
 */
public final class Perishable {

    public static final TagKey<Item> TAG = ItemTags.create(
            new ResourceLocation(CraftZomboid.MOD_ID, "perishable"));

    public static final String NBT_CREATED      = "cz_created";   // long, level.getGameTime()
    public static final String NBT_FRIDGE_TICKS = "cz_fridge_ticks"; // long, extra ticks spent refrigerated

    private Perishable() {}
}
