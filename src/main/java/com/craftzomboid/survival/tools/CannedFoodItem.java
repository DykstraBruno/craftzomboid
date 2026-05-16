package com.craftzomboid.survival.tools;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Sealed canned food. Cannot be eaten until opened via a can-opener tool.
 * Open state is stored in NBT key `cz_opened`; once true the stack behaves
 * like a regular food item with the configured FoodProperties.
 *
 * Opening is triggered by right-click while at least one stack tagged
 * `craftzomboid:can_openers` is present in the player's inventory.
 * CanOpeningHandler picks the best available opener and deducts durability
 * before flipping cz_opened.
 */
public final class CannedFoodItem extends Item {

    public static final String NBT_OPENED = "cz_opened";

    public CannedFoodItem(Properties props) {
        super(props);
    }

    public static boolean isOpened(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_OPENED);
    }

    public static void open(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(NBT_OPENED, true);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return isOpened(stack) ? UseAnim.EAT : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return isOpened(stack) ? 32 : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isOpened(stack)) {
            // Defer to CanOpeningHandler — its event fires before this and
            // can flip the open flag. If we reach here, no opener was found.
            if (!level.isClientSide()) {
                player.displayClientMessage(
                        Component.translatable("message.craftzomboid.canned_food.needs_opener"),
                        true);
            }
            return InteractionResultHolder.fail(stack);
        }

        FoodProperties food = stack.getItem().getFoodProperties(stack, player);
        if (food != null && player.canEat(food.canAlwaysEat())) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!isOpened(stack)) return stack;
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        if (!isOpened(stack)) {
            tooltip.add(Component.translatable("tooltip.craftzomboid.canned_food.sealed")
                    .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
