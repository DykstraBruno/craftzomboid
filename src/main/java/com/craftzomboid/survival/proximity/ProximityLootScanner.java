package com.craftzomboid.survival.proximity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.InvWrapper;

import java.util.ArrayList;
import java.util.List;

/**
 * BFS over a cubic neighborhood around the player's position, collecting
 * every IItemHandler exposed by block entities within the configured radius.
 * The combined handler is returned wrapped in a CombinedInvWrapper so the
 * resulting menu reads and writes through every source uniformly.
 *
 * Restrictions:
 *   - Scan radius is small (default 4 blocks) to keep BFS bounded.
 *   - Only block entities are considered for first pass. Dead-corpse entity
 *     scanning lands once the Corpse entity exists in Phase 3.
 *   - Hard cap on total slot count (DEFAULT_MAX_SLOTS) prevents 6+ chest
 *     stacks from producing a > 54-slot menu the screen cannot render.
 */
public final class ProximityLootScanner {

    public static final int DEFAULT_RADIUS = 4;
    public static final int DEFAULT_MAX_SLOTS = 54;

    private ProximityLootScanner() {}

    public static Result scan(Level level, BlockPos origin) {
        return scan(level, origin, DEFAULT_RADIUS, DEFAULT_MAX_SLOTS);
    }

    public static Result scan(Level level, BlockPos origin, int radius, int maxSlots) {
        List<IItemHandler> handlers = new ArrayList<>();
        List<BlockPos> sources = new ArrayList<>();
        int totalSlots = 0;

        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) > radius * 2) continue;
                    BlockPos pos = origin.offset(dx, dy, dz);
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be == null) continue;
                    IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
                    if (handler == null) {
                        if (be instanceof net.minecraft.world.Container c) {
                            handler = new InvWrapper(c);
                        } else continue;
                    }
                    int size = handler.getSlots();
                    if (totalSlots + size > maxSlots) continue;
                    handlers.add(handler);
                    sources.add(pos.immutable());
                    totalSlots += size;
                }
            }
        }

        if (handlers.isEmpty()) return Result.EMPTY;
        IItemHandler combined = new CombinedInvWrapper(handlers.toArray(new IItemHandler[0]));
        return new Result(combined, sources, totalSlots);
    }

    public static final class Result {
        public static final Result EMPTY = new Result(null, List.of(), 0);

        public final IItemHandler combined;
        public final List<BlockPos> sources;
        public final int totalSlots;

        public Result(IItemHandler combined, List<BlockPos> sources, int totalSlots) {
            this.combined = combined;
            this.sources = sources;
            this.totalSlots = totalSlots;
        }

        public boolean isEmpty() { return totalSlots == 0; }
    }
}
