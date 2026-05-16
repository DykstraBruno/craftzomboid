package com.craftzomboid.survival.proximity;

import com.craftzomboid.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Menu wrapping a CombinedInvWrapper produced by ProximityLootScanner.
 *
 * Layout: container grid is 9 columns wide, rows = ceil(slots / 9). Player
 * inventory + hotbar follow vanilla offsets, shifted down by the row count.
 * On the client side the menu is reconstructed from a row-count int sent
 * through the menu open data buffer; the client menu uses a placeholder
 * ItemStackHandler the server keeps in sync via standard slot packets.
 */
public final class ProximityLootMenu extends AbstractContainerMenu {

    private static final int SLOT_PX = 18;
    private static final int CONTAINER_X = 8;
    private static final int CONTAINER_Y = 18;

    private final int rows;
    private final IItemHandler container;

    /** Server-side. */
    public ProximityLootMenu(int id, Inventory playerInv, IItemHandler container) {
        super(ModMenus.PROXIMITY_LOOT.get(), id);
        this.container = container;
        int slots = container.getSlots();
        this.rows = Math.max(1, (slots + 8) / 9);
        buildContainerSlots(slots);
        addPlayerSlots(playerInv);
    }

    /** Client-side constructor invoked through IForgeMenuType.create. */
    public ProximityLootMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, decodeStub(buf));
    }

    private static IItemHandler decodeStub(FriendlyByteBuf buf) {
        int slots = buf.readVarInt();
        return new ItemStackHandler(slots);
    }

    private void buildContainerSlots(int slots) {
        for (int i = 0; i < slots; i++) {
            int col = i % 9;
            int row = i / 9;
            addSlot(new SlotItemHandler(container, i,
                    CONTAINER_X + col * SLOT_PX,
                    CONTAINER_Y + row * SLOT_PX));
        }
    }

    private void addPlayerSlots(Inventory inv) {
        int invStartY = CONTAINER_Y + rows * SLOT_PX + 14;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, col + row * 9 + 9,
                        CONTAINER_X + col * SLOT_PX,
                        invStartY + row * SLOT_PX));
            }
        }
        int hotbarY = invStartY + 3 * SLOT_PX + 4;
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, CONTAINER_X + col * SLOT_PX, hotbarY));
        }
    }

    public int getRows()  { return rows; }
    public int getContainerSlotCount() { return container.getSlots(); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int containerEnd = container.getSlots();
        int playerEnd = containerEnd + 36;

        if (index < containerEnd) {
            if (!moveItemStackTo(stack, containerEnd, playerEnd, true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, containerEnd, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return true; // distance was checked at scan time; revalidation per tick would re-scan
    }
}
