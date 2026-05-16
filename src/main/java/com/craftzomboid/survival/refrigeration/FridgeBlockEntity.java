package com.craftzomboid.survival.refrigeration;

import com.craftzomboid.registry.ModBlockEntities;
import com.craftzomboid.registry.ModMenus;
import com.craftzomboid.survival.spoilage.SpoilageHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 27-slot refrigerated chest equivalent. The serverTick walks all slots once
 * per second and adds elapsed ticks to each perishable stack's fridge
 * accumulator. SpoilageHandler.effectiveAge subtracts (1 - multiplier) * fridge
 * ticks from elapsed, so refrigerated food ages at FRIDGE_AGING_MULTIPLIER rate.
 */
public final class FridgeBlockEntity extends BlockEntity implements MenuProvider, Container {

    public static final int SLOT_COUNT = 27;
    private static final int TICK_INTERVAL = 20;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> new InvWrapper(this));
    private long lastTick = Long.MIN_VALUE;

    public FridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FRIDGE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FridgeBlockEntity be) {
        long now = level.getGameTime();
        if (be.lastTick == Long.MIN_VALUE) be.lastTick = now;
        if (now - be.lastTick < TICK_INTERVAL) return;
        long dt = now - be.lastTick;
        be.lastTick = now;
        for (int i = 0; i < be.items.size(); i++) {
            ItemStack stack = be.items.get(i);
            if (stack.isEmpty()) continue;
            SpoilageHandler.stampIfMissing(stack, now);
            SpoilageHandler.accumulateFridgeTicks(stack, dt);
        }
        be.setChanged();
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.craftzomboid.fridge");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        MenuType<ChestMenu> type = ModMenus.FRIDGE.get();
        return new ChestMenu(type, id, inv, this, 3);
    }

    @Override
    public int getContainerSize() { return SLOT_COUNT; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override public ItemStack getItem(int slot)                       { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount)        { ItemStack r = net.minecraft.world.ContainerHelper.removeItem(items, slot, amount); if (!r.isEmpty()) setChanged(); return r; }
    @Override public ItemStack removeItemNoUpdate(int slot)            { return net.minecraft.world.ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack)           { items.set(slot, stack); if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize()); setChanged(); }
    @Override public boolean stillValid(Player p)                      { return Container.stillValidBlockEntity(this, p); }
    @Override public void clearContent()                               { items.clear(); }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        net.minecraft.world.ContainerHelper.loadAllItems(tag, items);
        if (tag.contains("LastTick")) lastTick = tag.getLong("LastTick");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        net.minecraft.world.ContainerHelper.saveAllItems(tag, items);
        tag.putLong("LastTick", lastTick);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemHandler.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        itemHandler = LazyOptional.of(() -> new InvWrapper(this));
    }
}
