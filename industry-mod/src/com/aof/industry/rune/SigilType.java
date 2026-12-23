package com.aof.industry.rune;

import java.util.Locale;

/** The sigils (owner, 22 Dec: each changes how a workshop runs, not just how fast). Walkthrough, 23 Dec: Reach was cut (the Rune Core
 *  does its job a chapter later); Gathering, Plenty and Mending were added. Kindling goes on an Ember Generator or Hearth Smelter; Plenty
 *  on a Crusher, Sifter or Mixing Vat; Wisdom on a tank; Gathering on a chest or other storage; Mending on a Reclaimer. */
public enum SigilType {
    /** Runs the machine on Resonance from Cells nearby instead of fuel; on an Ember Generator, the whole heat network. */
    KINDLING(0xFFC46B),
    /** On a tank: draws the experience from machines' work, the Quarry and loose orbs nearby into the tank as liquid experience. */
    WISDOM(0xB8F06A),
    /** On a chest or other storage: pulls loose items within 8 blocks into it. */
    GATHERING(0xFFE29A),
    /** On a Crusher, Sifter or Mixing Vat: a small chance of one more of what it makes, paid in Resonance each time. */
    PLENTY(0xFFF2A8),
    /** On a Reclaimer: worn gear comes apart as if it were new, and its gems keep their rarity. */
    MENDING(0xFFC2D8);

    public final int colour;
    SigilType(int colour) { this.colour = colour; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public static SigilType byId(String s) { for (SigilType t : values()) if (t.id().equals(s)) return t; return null; }
}
