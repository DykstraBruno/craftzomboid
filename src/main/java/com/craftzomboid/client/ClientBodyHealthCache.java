package com.craftzomboid.client;

import com.craftzomboid.needs.BodyPart;
import com.craftzomboid.network.SyncBodyHealthPacket;
import com.craftzomboid.network.SyncBodyHealthPacket.WoundView;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Client mirror of the local player's wound list. Read by BodyDiagramScreen.
 * Map is replaced atomically per packet — readers always see a consistent
 * snapshot.
 */
public final class ClientBodyHealthCache {

    private static volatile Map<BodyPart, List<WoundView>> wounds = emptyMap();
    private static volatile boolean populated = false;

    private ClientBodyHealthCache() {}

    public static void apply(SyncBodyHealthPacket pkt) {
        Map<BodyPart, List<WoundView>> next = new EnumMap<>(BodyPart.class);
        for (BodyPart p : BodyPart.values()) {
            next.put(p, Collections.unmodifiableList(pkt.getData().get(p)));
        }
        wounds = Collections.unmodifiableMap(next);
        populated = true;
    }

    public static boolean isPopulated() { return populated; }

    public static List<WoundView> get(BodyPart part) {
        return wounds.getOrDefault(part, Collections.emptyList());
    }

    public static Map<BodyPart, List<WoundView>> getAll() {
        return wounds;
    }

    public static int totalWounds() {
        int n = 0;
        for (List<WoundView> list : wounds.values()) n += list.size();
        return n;
    }

    private static Map<BodyPart, List<WoundView>> emptyMap() {
        Map<BodyPart, List<WoundView>> m = new EnumMap<>(BodyPart.class);
        for (BodyPart p : BodyPart.values()) m.put(p, Collections.emptyList());
        return Collections.unmodifiableMap(m);
    }
}
