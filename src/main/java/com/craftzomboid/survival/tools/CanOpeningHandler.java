package com.craftzomboid.survival.tools;

import com.craftzomboid.CraftZomboid;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Intercepts right-click on a sealed CannedFoodItem and, if the player has
 * any item tagged `craftzomboid:can_openers`, opens the can and damages the
 * opener tool by one durability. Runs at HIGHEST priority so it sets the
 * NBT flag before CannedFoodItem.use() re-reads it.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class CanOpeningHandler {

    private CanOpeningHandler() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof CannedFoodItem)) return;
        if (CannedFoodItem.isOpened(stack)) return;

        Player player = event.getEntity();
        int openerSlot = findOpenerSlot(player);
        if (openerSlot < 0) return;

        if (!player.level().isClientSide()) {
            ItemStack opener = player.getInventory().getItem(openerSlot);
            opener.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
            CannedFoodItem.open(stack);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.6f, 1.4f);
            player.displayClientMessage(
                    Component.translatable("message.craftzomboid.canned_food.opened"), true);
        }
    }

    private static int findOpenerSlot(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(ModItemTags.CAN_OPENERS)) {
                return i;
            }
        }
        return -1;
    }
}
