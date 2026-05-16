package com.craftzomboid.survival.tools;

import com.craftzomboid.CraftZomboid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Item tag keys consumed by the survival pipeline. Tag JSONs live under
 * data/craftzomboid/tags/items/.
 */
public final class ModItemTags {

    public static final TagKey<Item> CAN_OPENERS = key("can_openers");

    private ModItemTags() {}

    private static TagKey<Item> key(String path) {
        return ItemTags.create(new ResourceLocation(CraftZomboid.MOD_ID, path));
    }
}
