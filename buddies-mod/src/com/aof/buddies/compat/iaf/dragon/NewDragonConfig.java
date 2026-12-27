package com.aof.buddies.compat.iaf.dragon;

/** Settings for our dragon types; read from aof_buddies-iceandfire.toml (IafConfig) when it is loaded. */
public final class NewDragonConfig {
    public static double breathDamage() { return com.aof.buddies.compat.iaf.IafConfig.newDragonBreathDamage(); }
    private NewDragonConfig() {}
}
