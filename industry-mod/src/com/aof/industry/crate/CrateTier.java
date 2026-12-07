package com.aof.industry.crate;

/** The four Sorting Crate tiers: inbox size (the unsure row of 9 comes on top) and upgrade slots (one upgrade each). */
public enum CrateTier {
    WOODEN(45, 1), IRON(72, 2), EMBERBRASS(99, 3), MOONSILVER(126, 4);

    private final int inbox, upgradeSlots;
    CrateTier(int inbox, int upgradeSlots) { this.inbox = inbox; this.upgradeSlots = upgradeSlots; }

    public int inbox() { return inbox; }
    public int size() { return inbox + 9; }
    public int upgradeSlots() { return upgradeSlots; }
    public boolean atLeast(CrateTier t) { return ordinal() >= t.ordinal(); }
}
