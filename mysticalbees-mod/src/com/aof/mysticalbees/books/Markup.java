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
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.UnaryOperator;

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
     * @param find   what a highlighted name with no link of its own should open (a link target), or null for nothing.
     *               The accent colour always means "click me", so a name that opens nothing is printed bold in plain ink.
     */
    public static MutableComponent parse(String text, ResourceLocation font, int ink, int accent, String ns, UnaryOperator<String> find) {
        MutableComponent root = Component.empty().withStyle(st -> st.withFont(font == null ? Style.DEFAULT_FONT : font)
                .withColor(TextColor.fromRgb(ink & 0xFFFFFF)));
        if (text == null) return root;
        State s = new State();
        s.find = find;
        s.face = font;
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

    /** One paragraph or list line of page text. list is the bullet's depth (0: not a list line). */
    public record Block(int list, boolean newParagraph, String text) {}

    /** Cuts page text at its line, paragraph and list tags. Styles don't carry over a cut, as in the books' own pages. */
    public static List<Block> blocks(String text) {
        List<Block> out = new ArrayList<>();
        Matcher m = CUT.matcher(text);
        int from = 0, list = 0;
        boolean para = false;
        while (m.find()) {
            out.add(new Block(list, para, text.substring(from, m.start())));
            from = m.end();
            String tag = m.group();
            list = tag.startsWith("$(li") ? tag.length() == 6 ? tag.charAt(4) - '0' : 1 : 0;
            para = tag.contains("2)") && tag.startsWith("$(br") || tag.equals("$(2br)") || tag.equals("\n\n");
        }
        out.add(new Block(list, para, text.substring(from)));
        return out;
    }

    private static final Pattern CUT = Pattern.compile("\\$\\((?:br2?|2br|li[23]?)\\)|\n\n|\n");

    private static void flush(MutableComponent root, StringBuilder run, State s, int ink, int accent) {
        if (run.length() == 0) return;
        String text = run.toString();
        run.setLength(0);
        if (s.highlight && s.link == null && s.find != null && !text.isBlank()) {
            // keep the spaces around the name out of the link
            int a = 0, b = text.length();
            while (Character.isWhitespace(text.charAt(a))) a++;
            while (Character.isWhitespace(text.charAt(b - 1))) b--;
            String target = s.find.apply(text.substring(a, b));
            Style plain = s.style(ink, ink);
            if (a > 0) root.append(Component.literal(text.substring(0, a)).withStyle(plain));
            s.link = target;
            root.append(Component.literal(text.substring(a, b)).withStyle(target == null ? bold(plain, true, s.face) : s.style(ink, accent)));
            s.link = null;
            if (b < text.length()) root.append(Component.literal(text.substring(b)).withStyle(plain));
            return;
        }
        root.append(Component.literal(text).withStyle(s.style(ink, accent)));
    }

    /** Minecraft's own bold draws every letter twice, which smears a smooth face; the reading face has a real bold. */
    private static Style bold(Style st, boolean on, ResourceLocation face) {
        if (!on) return st;
        return face == null ? st.withBold(true) : st.withFont(new ResourceLocation(face.getNamespace(), face.getPath() + "_bold"));
    }

    /** The style in force at one point of the text. */
    private static final class State {
        boolean bold, italic, underline, strike, highlight;
        Integer color;
        String link;
        UnaryOperator<String> find;
        ResourceLocation face;        // the reading face; its bold is a face of its own, <face>_bold (null: the Minecraft font)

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
            Style st = Style.EMPTY.withItalic(italic).withUnderlined(underline).withStrikethrough(strike);
            int c = link != null || highlight ? accent : color != null ? color : ink;
            st = bold(st.withColor(TextColor.fromRgb(c & 0xFFFFFF)), bold, face);
            if (link != null) st = st.withClickEvent(new ClickEvent(LINK, link));
            return st;
        }
    }
}
