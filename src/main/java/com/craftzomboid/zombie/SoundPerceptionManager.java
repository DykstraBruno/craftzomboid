package com.craftzomboid.zombie;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Per-level ring of recent loud events that zombies can investigate. Producers
 * push events via SoundPerceptionEvents (PlayLevelSoundEvent.Pre filter); the
 * InvestigateSoundGoal pulls the nearest unexpired event within hearing radius.
 *
 * Stored as SavedData so events survive chunk save/load roundtrips and dynamic
 * dimension unloads. Capacity-bounded; oldest entries are evicted when the
 * deque exceeds MAX_EVENTS to avoid runaway accumulation in active worlds.
 */
public final class SoundPerceptionManager extends SavedData {

    public static final String DATA_NAME = "craftzomboid_sound_perception";
    public static final int MAX_EVENTS = 64;
    public static final int DEFAULT_EXPIRY_TICKS = 120;

    private final Deque<HeardSound> events = new ArrayDeque<>();

    public static SoundPerceptionManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                SoundPerceptionManager::load,
                SoundPerceptionManager::new,
                DATA_NAME);
    }

    public void push(BlockPos pos, float volume, long currentTick, int expiryTicks) {
        events.addLast(new HeardSound(pos.getX(), pos.getY(), pos.getZ(), volume, currentTick + expiryTicks));
        while (events.size() > MAX_EVENTS) events.removeFirst();
        setDirty();
    }

    public void cleanup(long currentTick) {
        while (!events.isEmpty() && events.peekFirst().expiry < currentTick) {
            events.removeFirst();
        }
    }

    /**
     * Find the loudest unexpired sound within `radius` of `from`. Returns null
     * if none. Volume is already factored — falloff is volume / distance.
     */
    public HeardSound findBest(BlockPos from, double radius, long currentTick) {
        HeardSound best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (HeardSound s : events) {
            if (s.expiry < currentTick) continue;
            double dx = s.x - from.getX();
            double dy = s.y - from.getY();
            double dz = s.z - from.getZ();
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > radius * radius) continue;
            double dist = Math.sqrt(distSq) + 0.5;
            double score = s.volume / dist;
            if (score > bestScore) {
                bestScore = score;
                best = s;
            }
        }
        return best;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (HeardSound s : events) list.add(s.write());
        tag.put("Events", list);
        return tag;
    }

    public static SoundPerceptionManager load(CompoundTag tag) {
        SoundPerceptionManager mgr = new SoundPerceptionManager();
        ListTag list = tag.getList("Events", Tag.TAG_COMPOUND);
        List<HeardSound> tmp = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) tmp.add(HeardSound.read(list.getCompound(i)));
        mgr.events.addAll(tmp);
        return mgr;
    }

    public static final class HeardSound {
        public final int x, y, z;
        public final float volume;
        public final long expiry;

        public HeardSound(int x, int y, int z, float volume, long expiry) {
            this.x = x; this.y = y; this.z = z;
            this.volume = volume;
            this.expiry = expiry;
        }

        public BlockPos pos() { return new BlockPos(x, y, z); }

        CompoundTag write() {
            CompoundTag t = new CompoundTag();
            t.putInt("x", x); t.putInt("y", y); t.putInt("z", z);
            t.putFloat("v", volume);
            t.putLong("e", expiry);
            return t;
        }

        static HeardSound read(CompoundTag t) {
            return new HeardSound(t.getInt("x"), t.getInt("y"), t.getInt("z"),
                    t.getFloat("v"), t.getLong("e"));
        }
    }
}
