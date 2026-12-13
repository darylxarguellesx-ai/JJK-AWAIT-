package com.jjkawait;

/** Per-player data. Non-transient fields are saved to the world; transient ones are runtime only. */
public class PlayerData {
    /** 0 = not chosen, 1 = Boundless Sorcerer, 2 = Vessel Fighter. */
    public int origin = 0;
    public int level = 1;
    public int xp = 0;
    public int energy = Progress.maxEnergy(1);

    public transient boolean veil = false;
    public transient int stillTicks = 0;
    public transient boolean hasLast = false;
    public transient double lx, ly, lz;
    /** 0 = none, 1..99 = charging, 100 = perfect-timing window open. */
    public transient int focus = 0;
    public transient int sentFocus = 0;

    public PlayerData() {
    }
}
