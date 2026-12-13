package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Tree;
import net.minecraft.nbt.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Converts the mind's save tree to NBT and back. Numbers keep their type (whole numbers as long, others as double). */
public final class MindNbt {
    private MindNbt() {}

    public static CompoundTag write(Tree t) {
        CompoundTag c = new CompoundTag();
        for (Map.Entry<String, Object> e : t.raw().entrySet()) {
            Object v = e.getValue();
            String k = e.getKey();
            if (v instanceof Long l) c.putLong(k, l);
            else if (v instanceof Double d) c.putDouble(k, d);
            else if (v instanceof Boolean b) c.putBoolean(k, b);
            else if (v instanceof String s) c.putString(k, s);
            else if (v instanceof Tree sub) c.put(k, write(sub));
            else if (v instanceof List<?> list) {
                ListTag lt = new ListTag();
                for (Object o : list) if (o instanceof Tree sub) lt.add(write(sub));
                c.put(k, lt);
            }
        }
        return c;
    }

    public static Tree read(CompoundTag c) {
        Tree t = new Tree();
        for (String k : c.getAllKeys()) {
            Tag v = c.get(k);
            if (v instanceof LongTag l) t.put(k, l.getAsLong());
            else if (v instanceof IntTag i) t.put(k, (long) i.getAsInt());
            else if (v instanceof DoubleTag d) t.put(k, d.getAsDouble());
            else if (v instanceof FloatTag f) t.put(k, (double) f.getAsFloat());
            else if (v instanceof ByteTag b) t.put(k, b.getAsByte() != 0);
            else if (v instanceof StringTag s) t.put(k, s.getAsString());
            else if (v instanceof CompoundTag sub) t.put(k, read(sub));
            else if (v instanceof ListTag lt) {
                List<Tree> list = new ArrayList<>();
                for (Tag x : lt) if (x instanceof CompoundTag sub) list.add(read(sub));
                t.putList(k, list);
            }
        }
        return t;
    }
}
