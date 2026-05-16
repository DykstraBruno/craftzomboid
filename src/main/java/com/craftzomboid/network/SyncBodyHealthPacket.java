package com.craftzomboid.network;

import com.craftzomboid.client.ClientBodyHealthCache;
import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.needs.BodyPartHealth;
import com.craftzomboid.needs.Wound;
import com.craftzomboid.needs.WoundType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * S2C snapshot of all BodyPart wound lists for the receiving player. Full
 * replace each time — wounds are bounded in count and the surface area is
 * small enough that diff packets are not worth the complexity yet.
 */
public final class SyncBodyHealthPacket {

    private final Map<BodyPart, List<WoundView>> data;

    public SyncBodyHealthPacket(BodyPartHealth source) {
        this.data = new EnumMap<>(BodyPart.class);
        for (BodyPart p : BodyPart.values()) {
            List<WoundView> list = new ArrayList<>();
            for (Wound w : source.getWounds(p)) {
                list.add(WoundView.fromWound(w));
            }
            data.put(p, list);
        }
    }

    private SyncBodyHealthPacket(Map<BodyPart, List<WoundView>> data) {
        this.data = data;
    }

    public Map<BodyPart, List<WoundView>> getData() { return data; }

    public void encode(FriendlyByteBuf buf) {
        for (BodyPart p : BodyPart.values()) {
            List<WoundView> list = data.get(p);
            buf.writeVarInt(list.size());
            for (WoundView w : list) w.encode(buf);
        }
    }

    public static SyncBodyHealthPacket decode(FriendlyByteBuf buf) {
        Map<BodyPart, List<WoundView>> map = new EnumMap<>(BodyPart.class);
        for (BodyPart p : BodyPart.values()) {
            int n = buf.readVarInt();
            List<WoundView> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) list.add(WoundView.decode(buf));
            map.put(p, list);
        }
        return new SyncBodyHealthPacket(map);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientBodyHealthCache.apply(this))
        );
        ctx.get().setPacketHandled(true);
    }

    /**
     * Display-only wound payload. Drops appliedTick + raw bleedRate floats
     * the client never inspects; severity, bandaged, infected, zombified
     * carry enough signal for the body diagram.
     */
    public static final class WoundView {
        public final WoundType type;
        public final float severity;
        public final boolean bandaged;
        public final boolean cleaned;
        public final boolean splinted;
        public final boolean infected;
        public final boolean zombified;
        public final boolean bleeding;

        public WoundView(WoundType type, float severity, boolean bandaged,
                         boolean cleaned, boolean splinted,
                         boolean infected, boolean zombified, boolean bleeding) {
            this.type = type;
            this.severity = severity;
            this.bandaged = bandaged;
            this.cleaned = cleaned;
            this.splinted = splinted;
            this.infected = infected;
            this.zombified = zombified;
            this.bleeding = bleeding;
        }

        public static WoundView fromWound(Wound w) {
            return new WoundView(w.getType(), w.getSeverity(),
                    w.isBandaged(), w.isCleaned(), w.isSplinted(),
                    w.isInfected(), w.isZombified(),
                    w.getBleedRate() > 0f);
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(type.getId());
            buf.writeFloat(severity);
            int flags = (bandaged  ? 1 : 0)
                      | (cleaned   ? 1 << 1 : 0)
                      | (splinted  ? 1 << 2 : 0)
                      | (infected  ? 1 << 3 : 0)
                      | (zombified ? 1 << 4 : 0)
                      | (bleeding  ? 1 << 5 : 0);
            buf.writeByte(flags);
        }

        public static WoundView decode(FriendlyByteBuf buf) {
            WoundType type = WoundType.byId(buf.readUtf(32));
            float severity = buf.readFloat();
            int flags = buf.readByte() & 0xFF;
            return new WoundView(type, severity,
                    (flags & 1) != 0,
                    (flags & 1 << 1) != 0,
                    (flags & 1 << 2) != 0,
                    (flags & 1 << 3) != 0,
                    (flags & 1 << 4) != 0,
                    (flags & 1 << 5) != 0);
        }
    }
}
