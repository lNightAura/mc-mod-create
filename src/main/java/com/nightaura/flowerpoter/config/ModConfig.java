package com.nightaura.flowerpoter.config;

/** Persistent user settings, serialized to config/flower_poter.json. */
public final class ModConfig {
    public boolean enabled = true;
    public boolean autoPlaceMinecart = true;
    public boolean autoSelectHotbar = true;
    public int placementDelayTicks = 0;
    public boolean notifyWhenOutOfMinecarts = true;

    public void sanitize() {
        placementDelayTicks = Math.max(0, Math.min(40, placementDelayTicks));
    }
}
