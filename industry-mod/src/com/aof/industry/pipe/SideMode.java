package com.aof.industry.pipe;

/** What a side of an Item Pipe is set to. The wrench goes through them in this order. */
public enum SideMode {
    IMPORT, OUTPUT, OFF;
    public SideMode next() { return values()[(ordinal() + 1) % 3]; }
    public String key() { return name().toLowerCase(java.util.Locale.ROOT); }
}
