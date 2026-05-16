package com.craftzomboid.zombie.goals;

import com.craftzomboid.zombie.CraftZombieEntity;
import com.craftzomboid.zombie.SoundPerceptionManager;
import com.craftzomboid.zombie.SoundPerceptionManager.HeardSound;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Pulls the nearest unexpired audio event from SoundPerceptionManager and
 * pathfinds the zombie toward it. Aborts when:
 *   - a real attack target is acquired (vanilla targetSelector wins)
 *   - the goal arrives within INVESTIGATE_ARRIVE blocks of the event
 *   - the event expires
 */
public final class InvestigateSoundGoal extends Goal {

    private static final double HEARING_RADIUS_DEFAULT = 24.0;
    private static final double HEARING_RADIUS_STALKER = 36.0;
    private static final double INVESTIGATE_ARRIVE = 1.5;
    private static final int RESCAN_INTERVAL = 40;

    private final CraftZombieEntity zombie;
    private BlockPos targetPos;
    private long lastRescanTick = Long.MIN_VALUE;

    public InvestigateSoundGoal(CraftZombieEntity zombie) {
        this.zombie = zombie;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private double radius() {
        return switch (zombie.getVariant()) {
            case STALKER -> HEARING_RADIUS_STALKER;
            default -> HEARING_RADIUS_DEFAULT;
        };
    }

    @Override
    public boolean canUse() {
        if (zombie.getTarget() != null) return false;
        if (!(zombie.level() instanceof ServerLevel sl)) return false;
        long now = sl.getGameTime();
        if (now - lastRescanTick < RESCAN_INTERVAL) return false;
        lastRescanTick = now;

        SoundPerceptionManager mgr = SoundPerceptionManager.get(sl);
        mgr.cleanup(now);
        HeardSound best = mgr.findBest(zombie.blockPosition(), radius(), now);
        if (best == null) return false;
        targetPos = best.pos();
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (zombie.getTarget() != null) return false;
        if (targetPos == null) return false;
        return zombie.blockPosition().distSqr(targetPos) > INVESTIGATE_ARRIVE * INVESTIGATE_ARRIVE;
    }

    @Override
    public void start() {
        if (targetPos == null) return;
        zombie.getNavigation().moveTo(
                targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5,
                1.0);
    }

    @Override
    public void stop() {
        zombie.getNavigation().stop();
        targetPos = null;
    }
}
