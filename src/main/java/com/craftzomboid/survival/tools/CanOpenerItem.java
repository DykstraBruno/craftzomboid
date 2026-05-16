package com.craftzomboid.survival.tools;

import net.minecraft.world.item.Item;

/**
 * Dedicated can opener. Functions identically to any other item bearing
 * `craftzomboid:can_openers` for can-opening logic; this item is the fastest
 * (no extra penalty) and the canonical entry in the tag.
 */
public final class CanOpenerItem extends Item {

    public CanOpenerItem(Properties props) {
        super(props);
    }
}
