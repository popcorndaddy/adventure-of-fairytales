package com.aof.industry.rune;

import java.util.Locale;

/** The sigils (owner, 22 Dec: each changes how a workshop runs, not just how fast; Ward and Quiet were cut). Kindling and Reach go
 *  on machines; the Wisdom Sigil (the Glean sigil, renamed and moved to tanks, owner 23 Dec) goes on a tank. */
public enum SigilType {
    /** Runs the machine on Resonance from Cells nearby instead of fuel; on an Ember Boiler, the whole heat network. */
    KINDLING(0xFFC46B),
    /** The machine fetches its own ingredients (and fuel) from storage within 8 blocks; they float across to it. */
    REACH(0x9FD4F5),
    /** On a tank: draws the experience from machines' work, the Quarry and loose orbs nearby into the tank as liquid experience. */
    WISDOM(0xB8F06A);

    public final int colour;
    SigilType(int colour) { this.colour = colour; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public static SigilType byId(String s) { for (SigilType t : values()) if (t.id().equals(s)) return t; return null; }
}
