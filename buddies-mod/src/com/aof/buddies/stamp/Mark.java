package com.aof.buddies.stamp;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.DyeColor;

/**
 * A stamp mark on one face of a container: centre (a, b) on the face's 16x16 grid (a along x, or z on east/west faces;
 * b down from the top, or along z on up/down faces), kept 2..13 so the 5x5 mark stays on the face.
 */
public record Mark(Direction face, int a, int b, DyeColor colour, boolean glow) {
    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putString("Face", face.getName()); t.putByte("A", (byte) a); t.putByte("B", (byte) b);
        t.putString("Colour", colour.getName()); t.putBoolean("Glow", glow);
        return t;
    }
    public static Mark load(CompoundTag t) {
        Direction f = Direction.byName(t.getString("Face"));
        return new Mark(f == null ? Direction.NORTH : f, t.getByte("A"), t.getByte("B"), DyeColor.byName(t.getString("Colour"), DyeColor.BLUE), t.getBoolean("Glow"));
    }
    public void write(FriendlyByteBuf buf) { buf.writeEnum(face); buf.writeByte(a); buf.writeByte(b); buf.writeEnum(colour); buf.writeBoolean(glow); }
    public static Mark read(FriendlyByteBuf buf) { return new Mark(buf.readEnum(Direction.class), buf.readByte(), buf.readByte(), buf.readEnum(DyeColor.class), buf.readBoolean()); }
    public static int clamp(int v) { return Math.max(2, Math.min(13, v)); }
}
