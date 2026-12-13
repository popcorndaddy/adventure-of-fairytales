// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

/**
 * Patchouli's text markup turned into a Minecraft text component, so the game's own font code can wrap it and the
 * screen can find which word was clicked. Links keep their target in the click event of their style.
 *
 * Handled: $() reset, $(br) and $(br2) line breaks, $(li) bullets, $(bold) $(b), $(italic) $(o) $(i), $(u),
 * $(m) strike, colour codes $(0) to $(f) and $(#hex), highlights $(l) $(item) $(thing), links $(l:target#anchor)
 * to $(/l), key names $(k:use), and $(playername). Anything else is dropped (and named once in the log), so a page
 * with an unknown tag still reads.
 */
public final class Markup {
    private Markup() {}

    /** Click events with this action carry a book link; the value is the target (entry id, with #anchor if any). */
    public static final ClickEvent.Action LINK = ClickEvent.Action.CHANGE_PAGE;

    private static final Set<String> warned = new HashSet<>();

    /**
     * @param text   the Patchouli text
     * @param font   the font for the whole run (null for the Minecraft font)
     * @param ink    the base text colour (ARGB)
     * @param accent the highlight and link colour (ARGB)
     * @param ns     the book's namespace, for links written without one
     */
    public static MutableComponent parse(String text, ResourceLocation font, int ink, int accent, String ns) {
        MutableComponent root = Component.empty().withStyle(st -> st.withFont(font == null ? Style.DEFAULT_FONT : font)
                .withColor(TextColor.fromRgb(ink & 0xFFFFFF)));
        if (text == null) return root;
        State s = new State();
        StringBuilder run = new StringBuilder();
        boolean lineStart = true;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '$' && i + 1 < text.length() && text.charAt(i + 1) == '(') {
                int end = text.indexOf(')', i + 2);
                if (end < 0) { run.append(c); i++; continue; }
                String tag = text.substring(i + 2, end);
                i = end + 1;
                // a few tags put text in; the rest change the style of what follows
                String insert = null;
                switch (tag) {
                    case "br" -> insert = "\n";
                    case "br2", "2br" -> insert = "\n\n";
                    case "li", "li2", "li3" -> insert = (lineStart ? "" : "\n") + "  • ";
                    case "playername" -> {
                        Minecraft mc = Minecraft.getInstance();
                        insert = mc.player == null ? "" : mc.player.getGameProfile().getName();
                    }
                    default -> { }
                }
                if (insert != null) {
                    run.append(insert);
                    lineStart = insert.endsWith("\n");
                    continue;
                }
                flush(root, run, s, ink, accent);
                if (tag.startsWith("k:")) {
                    root.append(Component.keybind("key." + tag.substring(2)).withStyle(s.style(ink, accent)));
                    lineStart = false;
                } else {
                    s.apply(tag, ns);
                }
                continue;
            }
            run.append(c);
            lineStart = c == '\n';
            i++;
        }
        flush(root, run, s, ink, accent);
        return root;
    }

    private static void flush(MutableComponent root, StringBuilder run, State s, int ink, int accent) {
        if (run.length() == 0) return;
        root.append(Component.literal(run.toString()).withStyle(s.style(ink, accent)));
        run.setLength(0);
    }

    /** The style in force at one point of the text. */
    private static final class State {
        boolean bold, italic, underline, strike, highlight;
        Integer color;
        String link;

        void apply(String tag, String ns) {
            switch (tag) {
                case "" -> { bold = italic = underline = strike = highlight = false; color = null; }
                case "bold", "b", "l_b" -> bold = true;
                case "italic", "italics", "o", "i" -> italic = true;
                case "u", "n" -> underline = true;
                case "m", "strike" -> strike = true;
                case "l", "item", "thing" -> highlight = true;
                case "/l" -> { link = null; highlight = false; }
                case "nocolor" -> { color = null; highlight = false; }
                default -> {
                    if (tag.startsWith("l:")) {
                        String target = tag.substring(2);
                        link = target.indexOf(':') >= 0 || target.startsWith("http") ? target : ns + ":" + target;
                    } else if (tag.startsWith("#")) {
                        color = BookModel.parseColor(tag, 0);
                        highlight = false;
                    } else if (tag.length() == 1 && ChatFormatting.getByCode(tag.charAt(0)) != null
                            && ChatFormatting.getByCode(tag.charAt(0)).getColor() != null) {
                        color = ChatFormatting.getByCode(tag.charAt(0)).getColor();
                        highlight = false;
                    } else if (tag.startsWith("t:") || tag.equals("/t")) {
                        // tooltips over words: not drawn in this book, the words still show
                    } else if (warned.add(tag)) {
                        BookModel.LOG.info("book text: ignoring unknown tag $({})", tag);
                    }
                }
            }
        }

        Style style(int ink, int accent) {
            Style st = Style.EMPTY.withBold(bold).withItalic(italic).withUnderlined(underline).withStrikethrough(strike);
            int c = link != null || highlight ? accent : color != null ? color : ink;
            st = st.withColor(TextColor.fromRgb(c & 0xFFFFFF));
            if (link != null) st = st.withClickEvent(new ClickEvent(LINK, link));
            return st;
        }
    }
}
