package com.aof.industry.client;

import com.aof.industry.Net;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

/** What this game knows for JEI's "Save recipe to Assembler" button, sent by the server ({@link Net.AssemblerState}). */
public final class AssemblerClient {
    private AssemblerClient() {}
    public static Set<ResourceLocation> types = new HashSet<>(), saved = new HashSet<>();
    public static boolean has;
    public static int most = 20;
    public static void set(Net.AssemblerState s) { types = new HashSet<>(s.types()); saved = new HashSet<>(s.saved()); has = s.has(); most = s.most(); }
}
