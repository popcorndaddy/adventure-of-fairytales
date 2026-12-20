package com.aof.industry.client;

import com.aof.industry.Industry;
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
            return BookModel.fromResources(BOOK.toString(), Minecraft.getInstance().getResourceManager(), json);
        });
    }
}
