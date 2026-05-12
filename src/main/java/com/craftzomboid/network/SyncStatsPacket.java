package com.craftzomboid.network;

import com.craftzomboid.client.ClientStatsCache;
import com.craftzomboid.needs.PlayerStats;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * S2C snapshot of a player's PlayerStats. Sent every SYNC_INTERVAL_TICKS when
 * dirty, or unconditionally on world join. Decoded into a client-side cache
 * (singleton-per-client because we only track the local player's bars).
 */
public final class SyncStatsPacket {

    private final float hunger;
    private final float thirst;
    private final float fatigue;
    private final float panic;
    private final float boredom;
    private final float happiness;
    private final float temperature;
    private final float weight;
    private final float caloriesToday;

    public SyncStatsPacket(PlayerStats stats) {
        this.hunger = stats.getHunger();
        this.thirst = stats.getThirst();
        this.fatigue = stats.getFatigue();
        this.panic = stats.getPanic();
        this.boredom = stats.getBoredom();
        this.happiness = stats.getHappiness();
        this.temperature = stats.getTemperature();
        this.weight = stats.getWeight();
        this.caloriesToday = stats.getCaloriesToday();
    }

    private SyncStatsPacket(float hunger, float thirst, float fatigue, float panic,
                            float boredom, float happiness, float temperature,
                            float weight, float caloriesToday) {
        this.hunger = hunger;
        this.thirst = thirst;
        this.fatigue = fatigue;
        this.panic = panic;
        this.boredom = boredom;
        this.happiness = happiness;
        this.temperature = temperature;
        this.weight = weight;
        this.caloriesToday = caloriesToday;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(hunger);
        buf.writeFloat(thirst);
        buf.writeFloat(fatigue);
        buf.writeFloat(panic);
        buf.writeFloat(boredom);
        buf.writeFloat(happiness);
        buf.writeFloat(temperature);
        buf.writeFloat(weight);
        buf.writeFloat(caloriesToday);
    }

    public static SyncStatsPacket decode(FriendlyByteBuf buf) {
        return new SyncStatsPacket(
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readFloat(), buf.readFloat(), buf.readFloat()
        );
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientStatsCache.apply(this))
        );
        ctx.get().setPacketHandled(true);
    }

    public float hunger()        { return hunger; }
    public float thirst()        { return thirst; }
    public float fatigue()       { return fatigue; }
    public float panic()         { return panic; }
    public float boredom()       { return boredom; }
    public float happiness()     { return happiness; }
    public float temperature()   { return temperature; }
    public float weight()        { return weight; }
    public float caloriesToday() { return caloriesToday; }
}
