package com.craftzomboid.survival.spoilage;

import com.craftzomboid.CraftZomboid;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Drives the perishable spoilage pipeline:
 *   1. Stamp newly-seen perishable stacks with the current game tick.
 *   2. Compute an effective age = elapsed - fridge ticks * (1 - FRIDGE_MULT).
 *   3. Bucket into FRESH / STALE / ROTTEN.
 *   4. Decorate tooltips with the state.
 *   5. Apply a sickness effect when ROTTEN food is eaten.
 *
 * The handler does not mutate state on read; the cached state is recomputed
 * each call. Storage is two long NBT fields.
 */
@Mod.EventBusSubscriber(modid = CraftZomboid.MOD_ID)
public final class SpoilageHandler {

    private static final int SCAN_INTERVAL_TICKS = 20;

    private SpoilageHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.side.isClient()) return;
        Player player = event.player;
        long now = player.level().getGameTime();
        if (now % SCAN_INTERVAL_TICKS != 0) return;

        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            if (!isPerishable(stack)) continue;
            stampIfMissing(stack, now);
        }
    }

    public static boolean isPerishable(ItemStack stack) {
        return stack.is(Perishable.TAG);
    }

    /** Idempotent: stamps `cz_created` only if absent. */
    public static void stampIfMissing(ItemStack stack, long gameTime) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(Perishable.NBT_CREATED)) {
            tag.putLong(Perishable.NBT_CREATED, gameTime);
        }
    }

    /** Add `dt` ticks of fridge accumulator for stacks sitting in a fridge. */
    public static void accumulateFridgeTicks(ItemStack stack, long dt) {
        if (stack.isEmpty()) return;
        if (!isPerishable(stack)) return;
        CompoundTag tag = stack.getOrCreateTag();
        tag.putLong(Perishable.NBT_FRIDGE_TICKS, tag.getLong(Perishable.NBT_FRIDGE_TICKS) + dt);
    }

    public static long effectiveAge(ItemStack stack, long gameTime) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(Perishable.NBT_CREATED)) return 0L;
        long created = tag.getLong(Perishable.NBT_CREATED);
        long fridge  = tag.getLong(Perishable.NBT_FRIDGE_TICKS);
        long elapsed = Math.max(0L, gameTime - created);
        long unrefrigeratedFridge = Math.round(fridge * (1.0f - SpoilageState.FRIDGE_AGING_MULTIPLIER));
        return Math.max(0L, elapsed - unrefrigeratedFridge);
    }

    public static SpoilageState stateOf(ItemStack stack, Level level) {
        if (level == null) return SpoilageState.FRESH;
        return SpoilageState.of(effectiveAge(stack, level.getGameTime()));
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isPerishable(stack)) return;
        Level level = event.getEntity() != null ? event.getEntity().level() : null;
        SpoilageState state = stateOf(stack, level);

        List<Component> lines = event.getToolTip();
        lines.add(Component.translatable("spoilage.craftzomboid." + state.getId())
                .withStyle(state.getColor()));
    }

    @SubscribeEvent
    public static void onItemConsumed(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player)) return;
        ItemStack stack = event.getItem();
        if (!isPerishable(stack)) return;
        SpoilageState state = stateOf(stack, player.level());
        if (state == SpoilageState.ROTTEN) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 1));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        } else if (state == SpoilageState.STALE) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
        }
    }
}
