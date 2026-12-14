package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.books.BookClient;
import com.aof.mysticalbees.books.BookModel;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.FileNotFoundException;
import java.io.InputStream;

/**
 * The Mystical Bees Field Guide in the shared AOF book screen. Its pages are the Patchouli book this mod ships
 * (assets/mysticalbees/patchouli_books/field_guide), read as they are; book.json comes from the mod's own jar; its
 * look is mysticalbees:aof_books/field_guide.json.
 */
public final class FieldGuideClient {
    private FieldGuideClient() {}

    public static final ResourceLocation BOOK = new ResourceLocation("mysticalbees", "field_guide");

    public static void setup(FMLClientSetupEvent e) {
        BookClient.register(BOOK, new ResourceLocation("mysticalbees", "aof_books/field_guide.json"), () -> {
            InputStream json = MysticalBees.class.getResourceAsStream("/data/mysticalbees/patchouli_books/field_guide/book.json");
            if (json == null) throw new FileNotFoundException("data/mysticalbees/patchouli_books/field_guide/book.json");
            return BookModel.fromResources(BOOK.toString(), Minecraft.getInstance().getResourceManager(), json);
        });
    }
}
