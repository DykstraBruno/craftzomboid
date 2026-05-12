package com.craftzomboid.client;

import com.craftzomboid.network.SyncStatsPacket;

/**
 * Client-only mirror of the local player's PlayerStats, populated from
 * SyncStatsPacket. Only the local player is tracked — other players' bars
 * are not rendered.
 *
 * Lives outside the capability system on purpose: the client never owns
 * authoritative state, so a plain singleton snapshot is the simplest fit.
 */
public final class ClientStatsCache {

    private static volatile float hunger = 100f;
    private static volatile float thirst = 100f;
    private static volatile float fatigue = 0f;
    private static volatile float panic = 0f;
    private static volatile float boredom = 0f;
    private static volatile float happiness = 60f;
    private static volatile float temperature = 20f;
    private static volatile float weight = 75f;
    private static volatile float caloriesToday = 0f;

    private static volatile boolean populated = false;

    private ClientStatsCache() {}

    public static void apply(SyncStatsPacket pkt) {
        hunger        = pkt.hunger();
        thirst        = pkt.thirst();
        fatigue       = pkt.fatigue();
        panic         = pkt.panic();
        boredom       = pkt.boredom();
        happiness     = pkt.happiness();
        temperature   = pkt.temperature();
        weight        = pkt.weight();
        caloriesToday = pkt.caloriesToday();
        populated = true;
    }

    public static boolean isPopulated()  { return populated; }
    public static float getHunger()      { return hunger; }
    public static float getThirst()      { return thirst; }
    public static float getFatigue()     { return fatigue; }
    public static float getPanic()       { return panic; }
    public static float getBoredom()     { return boredom; }
    public static float getHappiness()   { return happiness; }
    public static float getTemperature() { return temperature; }
    public static float getWeight()      { return weight; }
    public static float getCaloriesToday(){ return caloriesToday; }
}
