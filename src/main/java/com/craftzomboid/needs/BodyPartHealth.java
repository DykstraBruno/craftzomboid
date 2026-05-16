package com.craftzomboid.needs;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * All open wounds per BodyPart for one player. Server-authoritative; client
 * receives snapshots via SyncBodyHealthPacket.
 */
public final class BodyPartHealth {

    private final Map<BodyPart, List<Wound>> wounds = new EnumMap<>(BodyPart.class);
    private boolean dirty = true;
    private long lastSyncTick = Long.MIN_VALUE;

    public BodyPartHealth() {
        for (BodyPart p : BodyPart.values()) wounds.put(p, new ArrayList<>());
    }

    public List<Wound> getWounds(BodyPart part) {
        return wounds.get(part);
    }

    public Map<BodyPart, List<Wound>> getAllWounds() {
        return wounds;
    }

    public void addWound(BodyPart part, Wound wound) {
        wounds.get(part).add(wound);
        markDirty();
    }

    public boolean removeWound(BodyPart part, int index) {
        List<Wound> list = wounds.get(part);
        if (index < 0 || index >= list.size()) return false;
        list.remove(index);
        markDirty();
        return true;
    }

    public Wound getWound(BodyPart part, int index) {
        List<Wound> list = wounds.get(part);
        if (index < 0 || index >= list.size()) return null;
        return list.get(index);
    }

    public boolean hasZombieInfection() {
        for (List<Wound> list : wounds.values())
            for (Wound w : list)
                if (w.isZombified()) return true;
        return false;
    }

    public float totalBleedRate() {
        float sum = 0f;
        for (List<Wound> list : wounds.values())
            for (Wound w : list) sum += w.getBleedRate();
        return sum;
    }

    public float totalSeverity() {
        float sum = 0f;
        for (List<Wound> list : wounds.values())
            for (Wound w : list) sum += w.getSeverity();
        return sum;
    }

    public boolean isLimbImmobilized(BodyPart part) {
        for (Wound w : wounds.get(part))
            if (w.getType().isImmobilizing() && !w.isSplinted()) return true;
        return false;
    }

    public boolean isDirty()           { return dirty; }
    public void clearDirty()           { dirty = false; }
    public void markDirty()            { dirty = true; }
    public long getLastSyncTick()      { return lastSyncTick; }
    public void setLastSyncTick(long t){ lastSyncTick = t; }

    public CompoundTag save() {
        CompoundTag root = new CompoundTag();
        for (Map.Entry<BodyPart, List<Wound>> entry : wounds.entrySet()) {
            ListTag list = new ListTag();
            for (Wound w : entry.getValue()) list.add(w.save());
            root.put(entry.getKey().getId(), list);
        }
        return root;
    }

    public void load(CompoundTag tag) {
        for (BodyPart part : BodyPart.values()) {
            List<Wound> list = wounds.get(part);
            list.clear();
            if (!tag.contains(part.getId(), Tag.TAG_LIST)) continue;
            ListTag woundTags = tag.getList(part.getId(), Tag.TAG_COMPOUND);
            for (int i = 0; i < woundTags.size(); i++) {
                list.add(Wound.load(woundTags.getCompound(i)));
            }
        }
        markDirty();
    }

    public void copyFrom(BodyPartHealth src) {
        for (BodyPart part : BodyPart.values()) {
            List<Wound> dst = wounds.get(part);
            dst.clear();
            for (Wound w : src.wounds.get(part)) {
                Wound copy = Wound.load(w.save());
                dst.add(copy);
            }
        }
        markDirty();
    }

    /**
     * After death-respawn, drop transient wounds but keep zombified ones —
     * even respawn cannot cure the bite. This mirrors PZ's no-cure rule.
     */
    public void resetForRespawn() {
        for (List<Wound> list : wounds.values()) {
            list.removeIf(w -> !w.isZombified());
        }
        markDirty();
    }
}
