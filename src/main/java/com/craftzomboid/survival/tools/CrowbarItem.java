package com.craftzomboid.survival.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Pry-bar tool. Right-clicks on doors and trapdoors that block use() (iron
 * variants that require redstone power) toggle their OPEN state anyway,
 * letting players force locked doors without scrap tools.
 *
 * Combat side is wired up in Phase 3 with WeaponProfile tags; for now the
 * item carries a small attack damage default for emergency melee.
 */
public final class CrowbarItem extends Item {

    public CrowbarItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        if (state.getBlock() instanceof DoorBlock && state.hasProperty(DoorBlock.OPEN)) {
            return forceToggle(level, pos, state, DoorBlock.OPEN, ctx.getItemInHand(), player);
        }
        if (state.getBlock() instanceof TrapDoorBlock && state.hasProperty(TrapDoorBlock.OPEN)) {
            return forceToggle(level, pos, state, TrapDoorBlock.OPEN, ctx.getItemInHand(), player);
        }
        if (state.getBlock() instanceof IronBarsBlock) {
            // bars cannot be opened; ricochet feel — small dura cost, no effect
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult forceToggle(Level level, BlockPos pos, BlockState state,
                                                 net.minecraft.world.level.block.state.properties.BooleanProperty openProp,
                                                 ItemStack tool, Player player) {
        if (!level.isClientSide()) {
            boolean newOpen = !state.getValue(openProp);
            level.setBlock(pos, state.setValue(openProp, newOpen), 10);
            level.playSound(null, pos,
                    state.getValue(openProp)
                            ? net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE
                            : net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f);
            tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));

            // sync the other half of a door
            if (state.getBlock() instanceof DoorBlock
                    && state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                BlockPos otherPos = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)
                        == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
                        ? pos.above() : pos.below();
                BlockState other = level.getBlockState(otherPos);
                if (other.getBlock() == state.getBlock() && other.hasProperty(DoorBlock.OPEN)) {
                    level.setBlock(otherPos, other.setValue(DoorBlock.OPEN, newOpen), 10);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, a -> a.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        return true;
    }
}
