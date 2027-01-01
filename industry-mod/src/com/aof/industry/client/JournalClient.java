package com.aof.industry.client;

import com.aof.industry.Industry;
import com.aof.industry.ServerConfig;
import com.aof.industry.books.BookClient;
import com.aof.industry.books.BookModel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * The Artificer's Journal in the shared AOF book screen, like the Adventure Book and the Field Guide. Its pages are the
 * Patchouli book this mod ships (assets/aof_industry/patchouli_books/artificers_journal); its look is
 * aof_industry:aof_books/artificers_journal.json.
 */
public final class JournalClient {
    private JournalClient() {}

    public static final ResourceLocation BOOK = new ResourceLocation(Industry.MODID, "artificers_journal");

    public static void setup(FMLClientSetupEvent e) {
        BookClient.register(BOOK, new ResourceLocation(Industry.MODID, "aof_books/artificers_journal.json"), () -> {
            InputStream json = Industry.class.getResourceAsStream("/data/aof_industry/patchouli_books/artificers_journal/book.json");
            if (json == null) throw new FileNotFoundException("data/aof_industry/patchouli_books/artificers_journal/book.json");
            return fill(BookModel.fromResources(BOOK.toString(), Minecraft.getInstance().getResourceManager(), json));
        });
    }

    /** Pages with numbers the config can change carry a second copy of their words with {names} in it ("live"): it's shown with this world's. */
    private static BookModel fill(BookModel m) {
        if (ServerConfig.SPEC.isLoaded()) for (BookModel.Entry e : m.entries.values()) for (var p : e.pages()) if (p.has("live")) p.addProperty("text", words(p.get("live").getAsString()));
        return m;
    }
    /** Words with each {name} in them replaced by the config's number. JEI's pages use it too. */
    public static String words(String t) {
        if (t.indexOf('{') >= 0 && ServerConfig.SPEC.isLoaded()) for (var x : numbers().entrySet()) t = t.replace("{" + x.getKey() + "}", String.valueOf(x.getValue()));
        return t;
    }
    private static java.util.Map<String, Object> numbers() {
        return java.util.Map.of("anvil_strikes", ServerConfig.ANVIL_POINTS.get(), "ember_min", -48, "ember_max", 16, "rope_reach", ServerConfig.ROPE_REACH.get(), "heat_pipe_reach", ServerConfig.HEAT_REACH.get(),
                "forge_machines", ServerConfig.FORGE_MACHINES.get(), "pipe_speeds", list(ServerConfig.ITEM_PIPE_RATE), "fluid_pipe_speeds", list(ServerConfig.FLUID_PIPE_RATE), "pump_reach", ServerConfig.PUMP_REACH.get(), "lava_per_source", ServerConfig.PUMP_LAVA_BUCKETS.get());
    }
    private static String list(java.util.List<net.minecraftforge.common.ForgeConfigSpec.IntValue> l) {
        StringBuilder b = new StringBuilder(); for (int i = 0; i < l.size(); i++) b.append(i == 0 ? "" : i == l.size() - 1 ? " and " : ", ").append(l.get(i).get()); return b.toString();
    }
}
