package com.aof.industry.bin;

import net.minecraft.util.StringRepresentable;

/** A Bin's capacity upgrade, shown as its metal trim. */
public enum Trim implements StringRepresentable {
    NONE, IRON, EMBERBRASS, MOONSILVER, CINDERITE, VOIDSTONE;
    @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    public int times() { return this == NONE ? 1 : com.aof.industry.ServerConfig.BIN_TIMES.get(ordinal() - 1).get(); }
}
