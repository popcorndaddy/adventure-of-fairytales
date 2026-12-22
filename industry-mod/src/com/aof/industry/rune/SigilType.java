package com.aof.industry.rune;

import java.util.Locale;

/** The three Chapter 11 sigils (owner, 22 Dec: each changes how a workshop runs, not just how fast; Ward and Quiet were cut). */
public enum SigilType {
    /** Runs the machine on Resonance from Cells nearby instead of fuel; on an Ember Boiler, the whole heat network. */
    KINDLING(0xFFC46B),
    /** The machine fetches its own ingredients (and fuel) from storage within 8 blocks; they float across to it. */
    REACH(0x9FD4F5),
    /** The machine banks the experience its work makes, up to 30 levels; take it by hand or bottle it. */
    GLEAN(0xB8F06A);

    public final int colour;
    SigilType(int colour) { this.colour = colour; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public static SigilType byId(String s) { for (SigilType t : values()) if (t.id().equals(s)) return t; return null; }
}
