package com.aof.buddies.book.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.book.BookConfig;
import com.aof.buddies.book.BookContents;
import com.aof.buddies.book.BookContents.CompanionEntry;
import com.aof.buddies.book.BookContents.SpeciesEntry;
import com.aof.buddies.mind.FieldGuideWriter.Knowledge;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * The Book of Creatures, drawn as the approved previews (tools/creature_book/mockup.py) show it: the green field
 * guide open on two pages, three tabs (creatures, companions, bosses), an index per tab and a spread per entry. The
 * creature on a page is the real thing, drawn live. Long entries run on to more spreads rather than being cut.
 * The "Aa" button switches the page text between the Minecraft font and a smooth book face; headings always stay in
 * Apollo's hand.
 */
public class BookOfCreaturesScreen extends Screen {
    private static final ResourceLocation SHEET = rl("textures/gui/book_of_creatures.png");
    private static final ResourceLocation COVER = rl("textures/gui/book_of_creatures_cover.png");
    private static final ResourceLocation HAND = rl("book_hand"), READ = rl("book"), READ_ITALIC = rl("book_italic");
    private static final int W = BookArt.TEXT_LEFT[2] - BookArt.TEXT_LEFT[0];      // both pages' text boxes are this wide
    private static final int LINE = 9, HAND_LINE = 10, ROWS_PER_PAGE = 6;

    private static ResourceLocation rl(String path) { return new ResourceLocation(BuddiesMod.MODID, path); }

    enum Tab {
        CREATURES("Creatures", BookArt.ICON_CREATURES), COMPANIONS("Companions", BookArt.ICON_COMPANIONS), BOSSES("Bosses", BookArt.ICON_BOSSES);
        final String title; final int[] icon;
        Tab(String title, int[] icon) { this.title = title; this.icon = icon; }
    }
    private enum Role { BODY, HAND }

    /** A line of laid-out text: an optional red label ("Diet:"), the text itself at dx, its colour and height. */
    private record Line(FormattedCharSequence label, FormattedCharSequence text, int dx, int color, int h) {}
    private static final Line GAP = new Line(null, null, 0, 0, 4);
    private static final Line BREAK = new Line(null, null, 0, 0, -1);      // move to the right page if still on the left

    /** One row of a tab's index: a species, a companion, or nothing (an empty frame, "Not yet met"). */
    private record Row(SpeciesEntry species, CompanionEntry companion) {
        boolean opens() { return companion != null || species != null && species.level() > 0; }
    }

    /** One two-page view. An index spread has rows; an entry spread has its row and its part of the text. */
    private record Spread(int index, Row row, List<List<Line>> boxes, int part) {
        boolean isIndex() { return row == null; }
    }

    // where the reader was, kept between openings in this session
    private static Tab lastTab = Tab.CREATURES;
    private static int lastSpread = 0;
    private static boolean seenCover;

    private final BookContents contents;
    private boolean cover;
    private Tab tab;
    private int spread;
    private List<Row> rows = List.of();
    private final List<Spread> spreads = new ArrayList<>();
    private final Map<Row, Integer> firstSpread = new HashMap<>();
    private final Map<String, LivingEntity> models = new HashMap<>();
    private final Map<ResourceLocation, Boolean> textures = new HashMap<>();
    private final List<Consumer<GuiGraphics>> after = new ArrayList<>();
    private int bx, by;
    // search and filter: typed on the index's field-notes page; only what you've met can be found
    private static String query = "", family = null;
    private boolean typing;

    public BookOfCreaturesScreen(BookContents contents) {
        super(Component.literal("Book of Creatures"));
        this.contents = contents;
        this.cover = !seenCover;
        this.tab = lastTab;
        this.spread = lastSpread;
    }

    @Override
    protected void init() {
        bx = (width - BookArt.BOOK[2]) / 2;
        by = (height - BookArt.BOOK[3]) / 2 + 4;
        rebuild();
    }

    @Override
    public void removed() {
        lastTab = tab;
        lastSpread = spread;
    }

    // ================================================================ contents and layout

    private List<Row> rowsFor(Tab t) {
        List<Row> out = new ArrayList<>();
        if (t == Tab.COMPANIONS) {
            List<CompanionEntry> cs = new ArrayList<>(contents.companions());
            cs.sort(Comparator.comparing((CompanionEntry c) -> c.lost()).thenComparing(c -> !c.here()).thenComparing(c -> c.page().title()));
            for (CompanionEntry c : cs) out.add(new Row(null, c));
            return out;
        }
        List<SpeciesEntry> known = new ArrayList<>(), unknown = new ArrayList<>();
        for (SpeciesEntry s : contents.species()) {
            if (s.boss() != (t == Tab.BOSSES)) continue;
            (s.level() > 0 ? known : unknown).add(s);
        }
        known.sort(Comparator.comparing(s -> s.page().title()));
        for (SpeciesEntry s : known) if (matches(s)) out.add(new Row(s, null));
        if (!filtering()) for (int i = 0; i < unknown.size(); i++) out.add(new Row(null, null));   // unmet: never found by search
        return out;
    }

    private static boolean filtering() { return !query.isBlank() || family != null; }

    /** Name, kind, role, danger: anything on the page's header and facts. Glimpsed creatures match only by kind. */
    private static boolean matches(SpeciesEntry s) {
        if (family != null && !family.equalsIgnoreCase(familyOf(s))) return false;
        if (query.isBlank()) return true;
        String q = query.toLowerCase(java.util.Locale.ROOT);
        StringBuilder hay = new StringBuilder(s.page().title()).append(' ').append(s.page().subtitle());
        for (String[] f : s.page().facts()) hay.append(' ').append(String.join(" ", f));
        return hay.toString().toLowerCase(java.util.Locale.ROOT).contains(q);
    }

    /** The species' family as the book shows it ("Woodland"), or "" for a creature only glimpsed. */
    private static String familyOf(SpeciesEntry s) { return s.level() > 1 || !"Glimpsed".equals(s.page().subtitle()) ? s.page().subtitle() : ""; }

    /** The families of creatures met on this tab, for the filter line. */
    private List<String> familiesHere() {
        TreeSet<String> f = new TreeSet<>();
        for (SpeciesEntry s : contents.species())
            if (s.boss() == (tab == Tab.BOSSES) && s.level() > 0 && !familyOf(s).isBlank()) f.add(familyOf(s));
        return new ArrayList<>(f);
    }

    private int[] searchRect() { return new int[]{bx + BookArt.TEXT_RIGHT[0] - 1, by + pageTop() + searchY - 3, W + 2, 12}; }
    private int searchY = 90;
    private final List<int[]> familyRects = new ArrayList<>();
    private final List<String> familyNames = new ArrayList<>();

    /** Lays out the current tab. Called on opening, on a tab change and when the font changes (text widths change). */
    private void rebuild() {
        Row keep = spreads.isEmpty() || spread >= spreads.size() ? null : spreads.get(spread).row();
        rows = rowsFor(tab);
        spreads.clear();
        firstSpread.clear();
        int indexSpreads = rows.size() <= ROWS_PER_PAGE ? 1 : 1 + (rows.size() - ROWS_PER_PAGE + 2 * ROWS_PER_PAGE - 1) / (2 * ROWS_PER_PAGE);
        for (int i = 0; i < indexSpreads; i++) spreads.add(new Spread(i, null, List.of(), 0));
        for (Row r : rows) {
            if (!r.opens()) continue;
            List<List<Line>> boxes = layout(r);
            firstSpread.put(r, spreads.size());
            spreads.add(new Spread(-1, r, boxes, 0));          // every entry is one spread: see layout()
        }
        if (keep != null && firstSpread.containsKey(keep)) spread = firstSpread.get(keep);
        spread = Math.max(0, Math.min(spread, spreads.size() - 1));
    }

    private int pageTop() { return BookArt.TEXT_LEFT[1]; }
    private int pageBottom() { return BookArt.TEXT_LEFT[3] - 6; }   // clear of the page number

    /** Where an entry's flowing text starts in each text box (0 = left page of its first spread, 1 = right page). */
    private int boxStart(Row r, int box) {
        int top = pageTop();
        if (box >= 2) return top;
        if (r.companion() != null) return box == 0 ? top + 18 + 11 + 59 : top + 18 + 16 * Math.min(SCALES, r.companion().scales().size()) + 2;
        if (r.species().level() == Knowledge.GLIMPSED.ordinal()) return box == 0 ? top + 18 + 70 : top;
        return box == 0 ? top + 18 + 62 : top;
    }

    /** The facts that go under the picture on the left page; everything else goes on the right. */
    /** Temperament scales on a companion's right page: its three clearest differences, leaving room for its notes. */
    private static final int SCALES = 3;
    private static final List<String> LEFT_FACTS = List.of("Danger", "Active", "Found in", "Loves", "Lives");

    /**
     * An entry is one spread. The left page shows the key facts under the picture; the right page shows the
     * description, then the other facts in the order the field guide gives them (most useful first). Each page takes
     * whole items while they fit and leaves out the rest, so nothing ever runs over the page or onto another spread.
     */
    private List<List<Line>> layout(Row r) {
        List<List<Line>> left = new ArrayList<>(), right = new ArrayList<>();
        if (r.companion() != null) {
            for (String[] f : r.companion().page().facts()) left.add(fact(f[0], f[1], BookArt.I0));
            for (String p : r.companion().page().paragraphs()) right.add(para(p, BookArt.I0));
        } else {
            var pg = r.species().page();
            Map<String, String> facts = facts(r.species());
            for (String k : LEFT_FACTS)
                if (facts.containsKey(k)) { String v = facts.remove(k); left.add(fact(k, v, "?".equals(v) ? BookArt.P3 : BookArt.I0)); }
            for (String p : pg.paragraphs()) right.add(para(p, p.startsWith("Watch") ? BookArt.I2 : BookArt.I0));
            facts.forEach((k, v) -> right.add(fact(k, v, BookArt.I0)));
        }
        return List.of(fill(left, boxStart(r, 0), 0), fill(right, boxStart(r, 1), GAP.h()));
    }

    /** Whole items, in order, while they fit between y0 and the bottom of the page; gap between items. */
    private List<Line> fill(List<List<Line>> items, int y0, int gap) {
        List<Line> out = new ArrayList<>();
        int y = y0;
        for (List<Line> it : items) {
            int h = (out.isEmpty() ? 0 : gap);
            for (Line l : it) h += l.h();
            if (y + h > pageBottom()) continue;                  // doesn't fit: leave it out rather than overflow
            if (!out.isEmpty() && gap > 0) out.add(GAP);
            out.addAll(it);
            y += h;
        }
        return out;
    }

    private static Map<String, String> facts(SpeciesEntry s) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String[] f : s.page().facts()) m.put(f[0], f[1]);
        return m;
    }

    /** "Label: value" wrapped as one run of text (the label in the darker ink), so long values use the full width. */
    private List<Line> fact(String label, String value, int color) {
        MutableComponent c = text(label + ": ", Role.BODY).withStyle(st -> st.withColor(BookArt.I1)).append(text(value, Role.BODY).withStyle(st -> st.withColor(color)));
        List<Line> out = new ArrayList<>();
        for (FormattedCharSequence l : font.split(c, W)) out.add(new Line(null, l, 0, color, LINE));
        return out;
    }

    private List<Line> para(String s, int color) {
        List<Line> out = new ArrayList<>();
        for (FormattedCharSequence l : font.split(text(s, Role.BODY), W)) out.add(new Line(null, l, 0, color, LINE));
        return out;
    }

    /** One line of text cut to fit {@code w}, with "..." when it had to be cut. */
    private String fit(String s, int w) {
        if (width(s) <= w) return s;
        while (s.length() > 1 && width(s + "...") > w) s = s.substring(0, s.length() - 1);
        return s.stripTrailing() + "...";
    }

    // ================================================================ text

    /** Page text: the Minecraft font, or the smooth book face when the reader has switched it on. */
    private MutableComponent text(String s, Role role) {
        boolean readable = BookConfig.readable();
        ResourceLocation f = role == Role.HAND ? (readable ? READ_ITALIC : HAND) : (readable ? READ : null);
        MutableComponent c = Component.literal(s);
        return f == null ? c : c.withStyle(st -> st.withFont(f));
    }

    private int draw(GuiGraphics g, String s, int x, int y, int color, Role role) {
        MutableComponent c = text(s, role);
        g.drawString(font, c, x, y, color, false);
        return font.width(c);
    }

    private int width(String s) { return font.width(text(s, Role.BODY)); }

    /** A heading in Apollo's hand, centred over the quill rule. Returns where the page's text starts below it. */
    private int header(GuiGraphics g, int x0, int y0, String s) {
        MutableComponent c = Component.literal(s).withStyle(st -> st.withFont(HAND));
        if (font.width(c) > W) c = text(fit(s, W), Role.BODY);   // too long for the hand lettering: plain type, cut if need be
        g.drawString(font, c, x0 + (W - font.width(c)) / 2, y0, BookArt.I0, false);
        sprite(g, BookArt.UNDERLINE, x0 + (W - BookArt.UNDERLINE[2]) / 2, y0 + 11);
        return y0 + 18;
    }

    private void lines(GuiGraphics g, List<Line> ls, int x0, int y) {
        for (Line ln : ls) {
            if (ln.label() != null) g.drawString(font, ln.label(), x0, y, BookArt.I1, false);
            if (ln.text() != null) g.drawString(font, ln.text(), x0 + ln.dx(), y, ln.color(), false);
            y += ln.h();
        }
    }

    // ================================================================ drawing

    private void sprite(GuiGraphics g, int[] s, int x, int y) {
        g.blit(SHEET, x, y, (float) s[0], (float) s[1], s[2], s[3], BookArt.SHEET_W, BookArt.SHEET_H);
    }

    private boolean hasTexture(ResourceLocation t) {
        return textures.computeIfAbsent(t, k -> minecraft.getResourceManager().getResource(k).isPresent());
    }

    private static ResourceLocation sketch(String speciesId, boolean mini) {
        return rl("textures/gui/creature_book/" + (mini ? "mini/" : "sketch/") + speciesId + ".png");
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        after.clear();
        RenderSystem.enableBlend();
        if (cover) {
            int cx = (width - BookArt.COVER_W) / 2, cy = (height - BookArt.COVER_H) / 2 - 4;
            g.blit(COVER, cx, cy, 0f, 0f, BookArt.COVER_W, BookArt.COVER_H, BookArt.COVER_W, BookArt.COVER_H);
            String hint = "Click to open";
            g.drawString(font, text(hint, Role.BODY), (width - width(hint)) / 2, cy + BookArt.COVER_H + 6, 0xFFDCD2BE, false);
            return;
        }
        // the tabs are tucked behind the page block, so they go down first
        for (Tab t : Tab.values()) {
            int[] r = tabRect(t);
            sprite(g, BookArt.TAB, r[0], r[1]);
            sprite(g, t.icon, r[0] + BookArt.TAB[2] - 9 - t.icon[2] / 2, r[1] + 8 - t.icon[3] / 2);
            if (in(mx, my, r)) tooltip(r[0] + BookArt.TAB[2] + 2, r[1] + 3, List.<String[]>of(new String[]{t.title, null}));
        }
        sprite(g, BookArt.BOOK, bx, by);

        Spread s = spreads.get(spread);
        if (s.isIndex()) drawIndex(g, s.index(), mx, my);
        else if (s.row().companion() != null) drawCompanion(g, s);
        else drawSpecies(g, s);

        g.drawString(font, text(String.valueOf(spread * 2 + 1), Role.BODY), folioX(BookArt.TEXT_LEFT, spread * 2 + 1), by + BookArt.TEXT_LEFT[3] - 4, BookArt.I2, false);
        g.drawString(font, text(String.valueOf(spread * 2 + 2), Role.BODY), folioX(BookArt.TEXT_RIGHT, spread * 2 + 2), by + BookArt.TEXT_RIGHT[3] - 4, BookArt.I2, false);
        if (spread > 0) sprite(g, BookArt.ARROW_PREV, bx + 16, by + 145);
        if (spread < spreads.size() - 1) sprite(g, BookArt.ARROW_NEXT, bx + 229, by + 145);

        int[] btn = buttonRect();
        sprite(g, BookConfig.readable() ? BookArt.BUTTON_ON : BookArt.BUTTON_OFF, btn[0], btn[1]);
        if (in(mx, my, btn)) tooltip(btn[0] - 52, btn[1] - 23, List.<String[]>of(new String[]{"Easier reading", null}, new String[]{"Switches the page font", "faint"}));

        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        for (Consumer<GuiGraphics> r : after) r.accept(g);
        g.pose().popPose();
    }

    private int folioX(int[] box, int n) {
        return bx + box[0] + (W - width(String.valueOf(n))) / 2;
    }

    // ---------------------------------------------------------------- index

    private void drawIndex(GuiGraphics g, int index, int mx, int my) {
        int lx = bx + BookArt.TEXT_LEFT[0], rx = bx + BookArt.TEXT_RIGHT[0], top = by + pageTop();
        int first = index == 0 ? 0 : ROWS_PER_PAGE + (index - 1) * 2 * ROWS_PER_PAGE;
        int y = header(g, lx, top, index == 0 ? tab.title : tab.title + ", continued");
        if (rows.isEmpty()) draw(g, tab == Tab.COMPANIONS ? "No companions yet." : "Nothing here yet.", lx, y, BookArt.P3, Role.BODY);
        for (int i = first; i < Math.min(rows.size(), first + ROWS_PER_PAGE); i++, y += 20) drawRow(g, rows.get(i), lx, y, mx, my);
        if (index == 0) {
            drawNotes(g, rx, top);
        } else {
            y = top + 18;
            for (int i = first + ROWS_PER_PAGE; i < Math.min(rows.size(), first + 2 * ROWS_PER_PAGE); i++, y += 20) drawRow(g, rows.get(i), rx, y, mx, my);
        }
    }

    private int[] rowRect(int x0, int y) { return new int[]{x0 - 1, y - 3, W + 2, 18}; }

    private void drawRow(GuiGraphics g, Row r, int x0, int y, int mx, int my) {
        boolean hover = r.opens() && in(mx, my, rowRect(x0, y));
        if (r.companion() != null) {
            CompanionEntry c = r.companion();
            if (c.lost()) drawSketch(g, speciesIdFor(c.entity()), x0, y - 1, true);
            else head(g, companionModel(c), x0, y - 3);
            draw(g, fit(c.page().title(), W - 17), x0 + 17, y - 1, hover ? BookArt.I1 : BookArt.I0, Role.BODY);
            draw(g, c.lost() ? "Lost" : c.here() ? "Nearby" : "Away", x0 + 17, y + 7, c.lost() ? BookArt.P3 : c.here() ? BookArt.I0 : BookArt.I2, Role.BODY);
            return;
        }
        SpeciesEntry s = r.species();
        if (s == null) {
            dottedFrame(g, x0, y - 3);
            draw(g, "Not yet met", x0 + 17, y + 3, BookArt.P3, Role.BODY);
            return;
        }
        Knowledge k = Knowledge.values()[s.level()];
        if (k == Knowledge.GLIMPSED) drawSketch(g, s.id(), x0, y - 1, true);
        else head(g, model(s.entity()), x0, y - 3);
        draw(g, fit(s.page().title(), W - 17), x0 + 17, y - 1, hover ? BookArt.I1 : BookArt.I0, Role.BODY);
        String state = k == Knowledge.BEFRIENDED ? "Befriended" : k == Knowledge.STUDIED ? "Studied" : "Glimpsed";
        draw(g, state, x0 + 17, y + 7, k == Knowledge.BEFRIENDED ? BookArt.I1 : k == Knowledge.STUDIED ? BookArt.I0 : BookArt.I2, Role.BODY);
    }

    private void drawNotes(GuiGraphics g, int x0, int top) {
        int y = header(g, x0, top, "Field notes");
        String note = switch (tab) {
            case CREATURES -> "Every creature you meet gets a page. Watch one a while and the page fills in; befriend one and it tells you what it likes.";
            case COMPANIONS -> "Every friend you make gets a page of their own, and it changes as they do.";
            case BOSSES -> "Every great beast you come across gets a page. The longer you watch one, the more you learn about it.";
        };
        List<Line> ls = new ArrayList<>();
        for (FormattedCharSequence l : font.split(text(note, Role.HAND), W)) ls.add(new Line(null, l, 0, BookArt.I0, HAND_LINE));
        lines(g, ls, x0, y);
        for (Line l : ls) y += l.h();
        y += 2;
        if (tab == Tab.COMPANIONS) {
            long here = contents.companions().stream().filter(c -> !c.lost()).count();
            draw(g, here == 1 ? "1 friend" : here + " friends", x0, y, BookArt.I2, Role.BODY);
            return;
        }
        int met = 0, all = 0;
        for (SpeciesEntry s : contents.species()) if (s.boss() == (tab == Tab.BOSSES)) { all++; if (s.level() > 0) met++; }
        draw(g, (tab == Tab.BOSSES ? "Seen " : "Met ") + met + " of " + all, x0, y, BookArt.I2, Role.BODY);
        int x1 = x0 + W - 4;
        outline(g, x0, y + 10, x1, y + 13, BookArt.P3);
        if (all > 0 && met > 0) g.fill(x0 + 1, y + 11, x0 + 2 + (x1 - x0 - 2) * met / all, y + 13, BookArt.I1);
        // search: a written line you can type on
        y += 22;
        searchY = y - (by + pageTop());
        String shown = query.isEmpty() && !typing ? "Search..." : query + (typing && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        draw(g, shown, x0 + 1, y, query.isEmpty() && !typing ? BookArt.P3 : BookArt.I0, Role.BODY);
        g.fill(x0, y + 9, x1, y + 10, typing ? BookArt.I1 : BookArt.P3);
        // filter by family: the kinds you've met, as words to click
        familyRects.clear(); familyNames.clear();
        int fx = x0, fy = y + 15;
        for (String f : familiesHere()) {
            int w = width(f);
            if (fx + w > x0 + W) { fx = x0; fy += 11; }
            if (fy + 9 > by + pageBottom()) break;                // no room for more: they're still searchable
            boolean on = f.equalsIgnoreCase(family == null ? "" : family);
            draw(g, f, fx, fy, on ? BookArt.I1 : BookArt.I2, Role.BODY);
            if (on) g.fill(fx, fy + 8, fx + w, fy + 9, BookArt.I1);
            familyRects.add(new int[]{fx - 1, fy - 2, w + 2, 11}); familyNames.add(f);
            fx += w + 6;
        }
    }

    // ---------------------------------------------------------------- entries

    private void drawSpecies(GuiGraphics g, Spread s) {
        SpeciesEntry e = s.row().species();
        Knowledge k = Knowledge.values()[e.level()];
        int lx = bx + BookArt.TEXT_LEFT[0], rx = bx + BookArt.TEXT_RIGHT[0], top = by + pageTop();
        if (s.part() == 0) {
            int y = header(g, lx, top, e.page().title());
            if (k == Knowledge.GLIMPSED) {
                drawSketch(g, e.id(), lx + 4, y, false);
                String w = "Glimpsed";
                stamp(g, lx + W - 2 - 4 - (width(w) + 6), y + 56, w, BookArt.I2);
            } else {
                sprite(g, BookArt.CARD_SPECIES, lx, y - 2);
                g.enableScissor(lx + 1, y - 1, lx + BookArt.CARD_SPECIES[2] - 1, y - 2 + BookArt.CARD_SPECIES[3] - 1);
                whole(g, model(e.entity()), lx + 8, y - 2, 60, 60, 30);
                g.disableScissor();
                String w = k == Knowledge.BEFRIENDED ? "Befriended" : "Studied";
                stamp(g, lx + W - 2 - 3 - (width(w) + 6), y + 1, w, k == Knowledge.BEFRIENDED ? BookArt.I1 : BookArt.I0);
            }
        }
        drawBoxes(g, s, lx, rx);
    }

    private void drawCompanion(GuiGraphics g, Spread s) {
        CompanionEntry c = s.row().companion();
        int lx = bx + BookArt.TEXT_LEFT[0], rx = bx + BookArt.TEXT_RIGHT[0], top = by + pageTop();
        if (s.part() == 0) {
            int y = header(g, lx, top, c.page().title());
            String sub = fit("Your " + c.kind() + (c.lost() ? ", lost" : c.here() ? "" : " (away)"), W);
            draw(g, sub, lx + (W - width(sub)) / 2, y, BookArt.I2, Role.BODY);
            y += 11;
            sprite(g, BookArt.CARD_COMPANION, lx, y - 2);
            if (c.lost()) {
                drawSketch(g, speciesIdFor(c.entity()), lx + 4, y - 2, false);
            } else {
                g.enableScissor(lx + 1, y - 1, lx + BookArt.CARD_COMPANION[2] - 1, y - 2 + BookArt.CARD_COMPANION[3] - 1);
                whole(g, companionModel(c), lx + 24, y - 2, 56, 56, -24);
                g.disableScissor();
            }
            // right page: how this one compares with its kind, the clearest differences first
            int ry = header(g, rx, top, "Temperament");
            List<BookContents.Scale> sc = new ArrayList<>(c.scales());
            sc.sort(Comparator.comparingDouble(t -> -Math.abs(t.value() - (t.min() + t.max()) / 2) / Math.max(0.05, (t.max() - t.min()) / 2)));
            for (int i = 0; i < Math.min(SCALES, sc.size()); i++) ry = scale(g, rx, ry, sc.get(i));
        }
        drawBoxes(g, s, lx, rx);
    }

    private void drawBoxes(GuiGraphics g, Spread s, int lx, int rx) {
        int b = s.part() * 2;
        if (b < s.boxes().size()) lines(g, s.boxes().get(b), lx, by + boxStart(s.row(), b));
        if (b + 1 < s.boxes().size()) lines(g, s.boxes().get(b + 1), rx, by + boxStart(s.row(), b + 1));
    }

    /** One temperament scale: the words at each end, the kind's usual range shaded, this one's mark in red. */
    private int scale(GuiGraphics g, int x0, int y, BookContents.Scale t) {
        draw(g, t.low(), x0, y, BookArt.I2, Role.BODY);
        draw(g, t.high(), x0 + W - width(t.high()), y, BookArt.I2, Role.BODY);
        int x1 = x0 + W - 1, b = y + 9;
        g.fill(x0, b + 2, x1 + 1, b + 3, BookArt.P3);
        int r0 = x0 + Math.round(t.min() * (x1 - x0)), r1 = x0 + Math.round(t.max() * (x1 - x0));
        g.fill(r0, b + 1, r1 + 1, b + 4, BookArt.P2);
        int v = x0 + Math.round(t.value() * (x1 - x0));
        g.fill(v - 1, b, v + 2, b + 5, BookArt.I1);
        return y + 16;
    }

    // ---------------------------------------------------------------- creatures on the page

    private String speciesIdFor(String entity) {
        for (SpeciesEntry s : contents.species()) if (s.entity().equals(entity)) return s.id();
        return "";
    }

    private LivingEntity model(String entity) {
        if (models.containsKey(entity)) return models.get(entity);
        LivingEntity made = null;
        try {
            ResourceLocation id = ResourceLocation.tryParse(entity);
            EntityType<?> type = id == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(id);
            Entity e = type == null || minecraft.level == null ? null : type.create(minecraft.level);
            if (e instanceof LivingEntity le) made = le;
        } catch (RuntimeException ignored) {
            // some creatures can't be made outside the world; the card stays empty rather than the book failing
        }
        models.put(entity, made);
        return made;
    }

    /** The companion itself when it's loaded near the reader (its own look and pose), otherwise one of its kind. */
    private LivingEntity companionModel(CompanionEntry c) {
        if (c.here() && minecraft.level != null && minecraft.level.getEntity(c.netId()) instanceof LivingEntity le && le.getUUID().equals(c.uuid()))
            return le;
        return model(c.entity());
    }

    /** The whole creature standing in a box, turned to yaw (degrees), fitted to the box. */
    private void whole(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, float yaw) {
        if (e == null) return;
        float size = Math.max(e.getBbHeight(), e.getBbWidth() * 1.1f);
        int scale = Math.max(1, (int) (Math.min(w, h) * 0.8f / size));
        int feet = y + (h + (int) (e.getBbHeight() * scale)) / 2;
        posed(g, e, x + w / 2, feet, scale, yaw);
    }

    /** Head and shoulders in a 14x14 frame, for the index. */
    private void head(GuiGraphics g, LivingEntity e, int x, int y) {
        if (e == null) { dottedFrame(g, x, y); return; }
        int scale = Math.max(1, (int) (14 / (e.getBbHeight() * 0.6f)));
        g.enableScissor(x, y, x + 14, y + 14);
        posed(g, e, x + 7, y + (int) (e.getBbHeight() * scale), scale, 20);
        g.disableScissor();
    }

    /** Draws an entity facing the reader, turned by yaw, then puts its own facing back (a real companion keeps walking). */
    private void posed(GuiGraphics g, LivingEntity e, int cx, int feet, int scale, float yaw) {
        float yb = e.yBodyRot, ybo = e.yBodyRotO, yr = e.getYRot(), yro = e.yRotO, xr = e.getXRot(), xro = e.xRotO, yh = e.yHeadRot, yho = e.yHeadRotO;
        e.yBodyRot = e.yBodyRotO = 180f; e.setYRot(180f); e.yRotO = 180f; e.setXRot(0f); e.xRotO = 0f; e.yHeadRot = e.yHeadRotO = 180f;
        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(yaw));
        try {
            InventoryScreen.renderEntityInInventory(g, cx, feet, scale, pose, new Quaternionf(), e);
        } finally {
            e.yBodyRot = yb; e.yBodyRotO = ybo; e.setYRot(yr); e.yRotO = yro; e.setXRot(xr); e.xRotO = xro; e.yHeadRot = yh; e.yHeadRotO = yho;
        }
    }

    /** A creature only glimpsed, as a hatched ink sketch; a dotted frame if it has no sketch. */
    private void drawSketch(GuiGraphics g, String speciesId, int x, int y, boolean mini) {
        ResourceLocation t = sketch(speciesId, mini);
        int w = mini ? 14 : 92, h = mini ? 10 : 64;
        if (!speciesId.isEmpty() && hasTexture(t)) g.blit(t, x, y, 0f, 0f, w, h, w, h);
        else if (mini) dottedFrame(g, x, y - 2);
    }

    // ---------------------------------------------------------------- small pieces

    private void dottedFrame(GuiGraphics g, int x, int y) {
        for (int k = 0; k < 14; k += 2) {
            g.fill(x + k, y, x + k + 1, y + 1, BookArt.P3);
            g.fill(x + k, y + 13, x + k + 1, y + 14, BookArt.P3);
            g.fill(x, y + k, x + 1, y + k + 1, BookArt.P3);
            g.fill(x + 13, y + k, x + 14, y + k + 1, BookArt.P3);
        }
    }

    private static void outline(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        g.fill(x0, y0, x1 + 1, y0 + 1, c);
        g.fill(x0, y1, x1 + 1, y1 + 1, c);
        g.fill(x0, y0, x0 + 1, y1 + 1, c);
        g.fill(x1, y0, x1 + 1, y1 + 1, c);
    }

    /** A small inked stamp in a box, like a naturalist's tick-mark, with two corners left open. */
    private void stamp(GuiGraphics g, int x, int y, String word, int c) {
        int w = width(word) + 6;
        g.fill(x + 1, y, x + w + 1, y + 1, c);          // top, open at the left corner
        g.fill(x, y + 10, x + w, y + 11, c);            // bottom, open at the right corner
        g.fill(x, y + 1, x + 1, y + 11, c);
        g.fill(x + w, y, x + w + 1, y + 10, c);
        draw(g, word, x + 3, y + 2, c, Role.BODY);
    }

    /** A paper slip with one or two lines (the second faint), drawn over everything once the page is done. */
    private void tooltip(int x, int y, List<String[]> ls) {
        after.add(g -> {
            int w = 0;
            for (String[] l : ls) w = Math.max(w, width(l[0]));
            w += 7;
            int h = ls.size() * 9 + 4;
            g.fill(x + 1, y + 1, x + w, y + h, BookArt.P0);
            g.fill(x + 1, y, x + w, y + 1, BookArt.P3);
            g.fill(x + 1, y + h, x + w, y + h + 1, BookArt.P3);
            g.fill(x, y + 1, x + 1, y + h, BookArt.P3);
            g.fill(x + w, y + 1, x + w + 1, y + h, BookArt.P3);
            for (int i = 0; i < ls.size(); i++) draw(g, ls.get(i)[0], x + 4, y + 3 + i * 9, ls.get(i)[1] == null ? BookArt.I0 : BookArt.I2, Role.BODY);
        });
    }

    // ================================================================ input

    private int[] tabRect(Tab t) {
        int y = by + 18 + t.ordinal() * 16;
        int out = 16 + (t == tab ? 5 : 0);
        return new int[]{bx + BookArt.BOOK[2] - 1 + out - BookArt.TAB[2], y, BookArt.TAB[2], BookArt.TAB[3]};
    }

    private int[] buttonRect() { return new int[]{bx + 204, by + 145, BookArt.BUTTON_OFF[2], BookArt.BUTTON_OFF[3]}; }

    private static boolean in(double mx, double my, int[] r) {
        return mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        if (cover) { openCover(); return true; }
        Tab[] tabs = Tab.values();
        for (int i = tabs.length - 1; i >= 0; i--) {
            // the slips overlap by two pixels; the lower one wins, as it's drawn on top
            Tab t = tabs[i];
            if (t != tab && in(mx, my, tabRect(t))) { tab = t; spread = 0; spreads.clear(); rebuild(); pageSound(); return true; }
        }
        if (in(mx, my, buttonRect())) {
            BookConfig.setReadable(!BookConfig.readable());
            rebuild();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
            return true;
        }
        if (spread > 0 && in(mx, my, new int[]{bx + 14, by + 143, BookArt.ARROW_PREV[2] + 4, BookArt.ARROW_PREV[3] + 4})) { turn(-1); return true; }
        if (spread < spreads.size() - 1 && in(mx, my, new int[]{bx + 227, by + 143, BookArt.ARROW_NEXT[2] + 4, BookArt.ARROW_NEXT[3] + 4})) { turn(1); return true; }
        Spread s = spreads.get(spread);
        if (s.isIndex() && s.index() == 0 && tab != Tab.COMPANIONS) {
            if (in(mx, my, searchRect())) { typing = true; return true; }
            for (int i = 0; i < familyRects.size(); i++)
                if (in(mx, my, familyRects.get(i))) {
                    family = familyNames.get(i).equalsIgnoreCase(family == null ? "" : family) ? null : familyNames.get(i);
                    spread = 0; rebuild(); pageSound(); return true;
                }
            typing = false;
        }
        if (s.isIndex()) {
            int first = s.index() == 0 ? 0 : ROWS_PER_PAGE + (s.index() - 1) * 2 * ROWS_PER_PAGE;
            int perSpread = s.index() == 0 ? ROWS_PER_PAGE : 2 * ROWS_PER_PAGE;
            for (int i = first; i < Math.min(rows.size(), first + perSpread); i++) {
                int slot = i - first;
                int x0 = bx + (slot < ROWS_PER_PAGE ? BookArt.TEXT_LEFT[0] : BookArt.TEXT_RIGHT[0]);
                int y = by + pageTop() + 18 + (slot % ROWS_PER_PAGE) * 20;
                Row r = rows.get(i);
                if (r.opens() && in(mx, my, rowRect(x0, y)) && firstSpread.containsKey(r)) {
                    spread = firstSpread.get(r);
                    pageSound();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (cover || tab == Tab.COMPANIONS || spreads.isEmpty() || !spreads.get(spread).isIndex()) return super.charTyped(c, mods);
        if (c < ' ' || query.length() >= 20) return super.charTyped(c, mods);
        typing = true;
        query += c;
        spread = 0; rebuild();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (cover && key != GLFW.GLFW_KEY_ESCAPE) { openCover(); return true; }
        if (typing) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) { if (!query.isEmpty()) { query = query.substring(0, query.length() - 1); spread = 0; rebuild(); } return true; }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { typing = false; return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE && !query.isEmpty()) { query = ""; typing = false; spread = 0; rebuild(); return true; }
            if (key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT && key != GLFW.GLFW_KEY_ESCAPE) return true;   // letters go to charTyped
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) { turn(-1); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) { turn(1); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (!cover && delta != 0) { turn(delta > 0 ? -1 : 1); return true; }
        return super.mouseScrolled(mx, my, delta);
    }

    private void openCover() {
        cover = false;
        seenCover = true;
        pageSound();
    }

    private void turn(int d) {
        int n = Math.max(0, Math.min(spreads.size() - 1, spread + d));
        if (n != spread) { spread = n; pageSound(); }
    }

    private void pageSound() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f));
    }
}
