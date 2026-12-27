package com.aof.weather.storm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/**
 * One storm: where its centre is, how it drifts, how big it is and how far through its life it is. It grows in over
 * {@link #RAMP} ticks, holds, and fades out over the same. Server and client run the same maths.
 */
public final class Storm {
    public static final int RAMP = 1200;
    /** Blocks over which a regional storm fades at its edge. */
    public static final double EDGE = 48;
    public final int id;
    public final StormType type;
    public double x, z, vx, vz;
    public final float radius;
    public int life;
    /** Started by a command: the land under it can't end it early. */
    public boolean held;
    public int age;
    public final long seed;

    public Storm(int id, StormType type, double x, double z, double vx, double vz, float radius, int life, int age, long seed) {
        this.id = id; this.type = type; this.x = x; this.z = z; this.vx = vx; this.vz = vz; this.radius = radius; this.life = life; this.age = age; this.seed = seed;
    }

    /** 0..1: growing in, holding, fading out. */
    public float strength(float partial) {
        float a = age + partial;
        float in = Math.min(1, a / RAMP), out = Math.min(1, (life - a) / RAMP);
        float s = Math.max(0, Math.min(in, out));
        return s * s * (3 - 2 * s);
    }
    public boolean over() { return age >= life; }
    /** Starts fading out now from however strong it is, never jumping up first. */
    public void endSoon() {
        float lin = Math.max(0, Math.min(1, Math.min((float) age / RAMP, (float) (life - age) / RAMP)));
        life = Math.min(life, age + Math.round(lin * RAMP));
    }
    public boolean ending() { return life - age <= RAMP; }

    /** How strongly the storm is felt at (px, pz), 0..1: its strength times the fade at its edge. Columns have their own reach. */
    public float at(double px, double pz, float partial) {
        double dx = px - (x + vx * partial), dz = pz - (z + vz * partial);
        double d = Math.sqrt(dx * dx + dz * dz);
        double reach = reach();
        if (d >= reach) return 0;
        double edge = type.column() ? reach * .6 : EDGE;
        double f = Math.min(1, (reach - d) / edge);
        f = f * f * (3 - 2 * f);
        return (float) (f * strength(partial));
    }
    /** How far out the storm is felt: a region's radius, or the pull around a column. */
    public double reach() { return type == StormType.TORNADO ? radius * 3.2 : type == StormType.DUST_DEVIL ? radius * 2.2 : radius; }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("Id", id); t.putString("Type", type.key());
        t.putDouble("X", x); t.putDouble("Z", z); t.putDouble("VX", vx); t.putDouble("VZ", vz);
        t.putFloat("R", radius); t.putInt("Life", life); t.putInt("Age", age); t.putLong("Seed", seed); t.putBoolean("Held", held);
        return t;
    }
    public static Storm load(CompoundTag t) {
        StormType type = StormType.byKey(t.getString("Type"));
        if (type == null) return null;
        Storm s = new Storm(t.getInt("Id"), type, t.getDouble("X"), t.getDouble("Z"), t.getDouble("VX"), t.getDouble("VZ"),
                t.getFloat("R"), t.getInt("Life"), t.getInt("Age"), t.getLong("Seed"));
        s.held = t.getBoolean("Held");
        return s;
    }
    public void write(FriendlyByteBuf b) {
        b.writeVarInt(id); b.writeByte(type.ordinal()); b.writeDouble(x); b.writeDouble(z); b.writeFloat((float) vx); b.writeFloat((float) vz);
        b.writeFloat(radius); b.writeVarInt(life); b.writeVarInt(age); b.writeLong(seed);
    }
    public static Storm read(FriendlyByteBuf b) {
        int id = b.readVarInt(); StormType type = StormType.values()[b.readByte()];
        return new Storm(id, type, b.readDouble(), b.readDouble(), b.readFloat(), b.readFloat(), b.readFloat(), b.readVarInt(), b.readVarInt(), b.readLong());
    }
}
