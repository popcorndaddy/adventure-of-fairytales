package com.aof.weather.storm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** The wind and the storms of one dimension, saved with the world (data/aof_weather.dat). */
public final class WeatherData extends SavedData {
    public final Wind wind = new Wind();
    public final List<Storm> storms = new ArrayList<>();
    public int nextId = 1;

    public static WeatherData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WeatherData::load, WeatherData::new, "aof_weather");
    }
    static WeatherData load(CompoundTag t) {
        WeatherData d = new WeatherData();
        d.wind.load(t.getCompound("Wind"));
        d.nextId = Math.max(1, t.getInt("NextId"));
        for (Tag e : t.getList("Storms", Tag.TAG_COMPOUND)) { Storm s = Storm.load((CompoundTag) e); if (s != null) d.storms.add(s); }
        return d;
    }
    @Override public CompoundTag save(CompoundTag t) {
        t.put("Wind", wind.save()); t.putInt("NextId", nextId);
        ListTag l = new ListTag(); for (Storm s : storms) l.add(s.save()); t.put("Storms", l);
        return t;
    }
    @Override public boolean isDirty() { return true; }          // the wind changes every second; saving it is cheap
}
