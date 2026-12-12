package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.SpeciesRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Loads species files from data packs: data/<namespace>/aof_species/<name>.json becomes species <namespace>:<name>.
 * Reloads with /reload. A file with a mistake is reported in the log and by /creature species check, and the
 * species keeps its last good version.
 */
public final class MindSpecies extends SimplePreparableReloadListener<Map<String, String>> {
    private static final Logger LOG = LogUtils.getLogger();
    public static final String FOLDER = "aof_species";
    public static final SpeciesRegistry REGISTRY = new SpeciesRegistry();

    public static void onAddReloadListeners(AddReloadListenerEvent e) { e.addListener(new MindSpecies()); }

    @Override
    protected Map<String, String> prepare(ResourceManager rm, ProfilerFiller profiler) {
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, net.minecraft.server.packs.resources.Resource> e
                : rm.listResources(FOLDER, rl -> rl.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation rl = e.getKey();
            String path = rl.getPath().substring(FOLDER.length() + 1, rl.getPath().length() - ".json".length());
            try (Reader r = e.getValue().openAsReader()) {
                StringBuilder b = new StringBuilder();
                char[] buf = new char[4096];
                for (int n; (n = r.read(buf)) > 0; ) b.append(buf, 0, n);
                out.put(rl.getNamespace() + ":" + path, b.toString());
            } catch (IOException ex) {
                LOG.warn("Couldn't read species file {}: {}", rl, ex.toString());
            }
        }
        return out;
    }

    @Override
    protected void apply(Map<String, String> files, ResourceManager rm, ProfilerFiller profiler) {
        int good = REGISTRY.load(files);
        for (String line : REGISTRY.lastLog()) {
            if (line.startsWith("ERROR")) LOG.error("[aof_buddies species] {}", line);
            else LOG.warn("[aof_buddies species] {}", line);
        }
        LOG.info("[aof_buddies] loaded {} of {} creature species", good, files.size());
    }
}
