// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.common.crafting.IShapedRecipe;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The shared AOF book: a Patchouli book drawn in the Book of Creatures style. The open book with hand-drawn tabs
 * (nine down the right edge and the rest down the left, or split evenly between the edges), a contents spread, a spread per category and per entry, and
 * text that runs on from the left page to the right and on to the next spread rather than being cut. The "Aa"
 * button switches the page text between the book face and the Minecraft font; headings stay in the hand.
 * Every highlighted name opens something: its own page, or the recipe of the item it names.
 *
 * Right-clicking a book opens it on its contents. Backspace or a right-click goes back; arrows, the arrow keys,
 * Page Up/Down and the mouse wheel turn pages. Clicking an item anywhere (or R) shows its recipe, U what uses it.
 */
public class BookScreen extends Screen {
    private static final int LINE = 9;

    private final BookModel book;
    private final BookTheme th;
    private final int W, BOX_H;

    private enum View { CONTENTS, CATEGORY, ENTRY }
    private record Place(View view, String arg, int spread) {}

    private View view = View.CONTENTS;
    private String arg;
    private int spread;
    private final Deque<Place> history = new ArrayDeque<>();
    private final List<List<Elem>> boxes = new ArrayList<>();
    private final Map<String, Integer> anchorBox = new HashMap<>();
    private final Map<String, List<ItemStack>> anchorItem = new HashMap<>();
    private final List<Consumer<GuiGraphics>> after = new ArrayList<>();
    private ItemStack hoverStack = ItemStack.EMPTY;
    private int bx, by;

    public BookScreen(BookModel book, BookTheme theme) {
        super(Component.literal(book.name));
        this.book = book;
        this.th = theme;
        this.W = theme.textW();
        this.BOX_H = theme.textLeft[3] - 6 - theme.textLeft[1];   // clear of the page number
    }

    @Override
    protected void init() {
        int[] b = th.sprite("book");
        bx = (width - b[2]) / 2;
        by = (height - b[3]) / 2 + 4;
        rebuild();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // ================================================================ elements on a page

    /** One thing on a page: a line of text, a heading, a picture, a recipe. Laid down the page one after another. */
    private interface Elem {
        int h();
        default void draw(GuiGraphics g, int x, int y, int mx, int my) {}
        default boolean click(double mx, double my, int x, int y, int button) { return false; }
        default boolean drag(double mx, double my, int x, int y, double dx) { return false; }
    }

    /** Starts the next page, unless the current one is still empty. */
    private static final Elem NEW_BOX = () -> 0;

    private record Gap(int h) implements Elem {}

    private final class Line implements Elem {
        final FormattedCharSequence seq;
        final int dx;                 // how far in the line starts (list lines hang from their bullet)
        final boolean bullet;
        boolean last, lone;           // the last line of its paragraph; a paragraph of a single line
        Line(FormattedCharSequence seq, int dx, boolean bullet) { this.seq = seq; this.dx = dx; this.bullet = bullet; }
        public int h() { return LINE; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            x += dx;
            if (bullet) g.fill(x - 5, y + 3, x - 3, y + 5, th.i0);
            g.drawString(font, seq, x, y, th.i0, false);
            if (my < y || my >= y + LINE || mx < x || mx > x + W) return;
            Style st = font.getSplitter().componentStyleAtWidth(seq, mx - x);
            if (st == null || st.getClickEvent() == null || st.getClickEvent().getAction() != Markup.LINK) return;
            // the link under the mouse is underlined; a name that stands for an item shows the item
            String target = st.getClickEvent().getValue();
            int[] at = {0, -1, 0};                          // width so far, where the link starts, where it ends
            seq.accept((i, style, ch) -> {
                int cw = font.width(FormattedCharSequence.codepoint(ch, style));
                if (style.getClickEvent() != null && target.equals(style.getClickEvent().getValue())) {
                    if (at[1] < 0) at[1] = at[0];
                    at[2] = at[0] + cw;
                }
                at[0] += cw;
                return true;
            });
            if (at[1] >= 0) g.fill(x + at[1], y + 8, x + at[2] - 1, y + 9, th.i1);
            ItemStack named = linked(target);
            if (!named.isEmpty()) itemTip(named, mx, my);
        }
        public boolean click(double mx, double my, int x, int y, int button) {
            x += dx;
            if (button != 0 || my < y || my >= y + LINE || mx < x) return false;
            Style st = font.getSplitter().componentStyleAtWidth(seq, (int) (mx - x));
            if (st == null || st.getClickEvent() == null || st.getClickEvent().getAction() != Markup.LINK) return false;
            String target = st.getClickEvent().getValue();
            if (target.startsWith("http")) return false;
            ItemStack named = Names.stack(target);
            if (!named.isEmpty()) return showRecipe(named);
            // a link to a picture already in view opens that item's recipe; anything else goes to its page
            ItemStack here = inView(target) ? linked(target) : ItemStack.EMPTY;
            return !here.isEmpty() && showRecipe(here) || follow(target);
        }
    }

    /** A heading in the title face, centred over the quill rule. A long one takes two lines. */
    private final class Header implements Elem {
        final String text;
        final List<FormattedCharSequence> lines;
        Header(String text) {
            this.text = text;
            this.lines = font.split(Component.literal(text).withStyle(st -> st.withFont(th.hand)), W);
        }
        public int h() { return 20 + 12 * (lines.size() - 1); }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            for (FormattedCharSequence l : lines) {
                g.drawString(font, l, x + (W - font.width(l)) / 2, y, th.i0, false);
                y += 12;
            }
            int[] ul = th.sprite("underline");
            sprite(g, ul, x + (W - ul[2]) / 2, y);
        }
    }

    /** A page's own title, in the accent ink. */
    private static String bare(String s) { return s == null ? "" : s.startsWith("The ") ? s.substring(4) : s; }

    /** Adds a page's title, unless the entry's own heading just said it. */
    private void title(List<Elem> out, String text, BookModel.Entry e) {
        if (out.size() <= 1 && bare(text).equalsIgnoreCase(bare(e.name()))) return;
        out.add(new Title(text));
    }

    private final class Title implements Elem {
        final List<FormattedCharSequence> lines;
        Title(String text) { this.lines = font.split(read(text).withStyle(st -> st.withColor(th.i1 & 0xFFFFFF)), W); }
        public int h() { return lines.size() * LINE + 1; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            for (FormattedCharSequence l : lines) { g.drawString(font, l, x, y, th.i1, false); y += LINE; }
        }
    }

    // ---------------------------------------------------------------- items and recipes

    private void item(GuiGraphics g, ItemStack st, int x, int y, int mx, int my, float scale) {
        if (st.isEmpty()) return;
        int size = Math.round(16 * scale);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.renderItem(st, 0, 0);
        g.renderItemDecorations(font, st, 0, 0, st.getCount() == 1 ? null : "");
        if (st.getCount() != 1) count(g, String.valueOf(st.getCount()));
        g.pose().popPose();
        if (mx >= x && mx < x + size && my >= y && my < y + size) {
            itemTip(st, mx, my);
        }
    }

    /** How many, in the slot's corner. Plain white gets lost on a pale page, so the digits have a dark edge. */
    private void count(GuiGraphics g, String n) {
        int x = 17 - minecraft.font.width(n), y = 9;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (dx != 0 || dy != 0) g.drawString(minecraft.font, n, x + dx, y + dy, 0xFF3B2A1A, false);
        g.pose().translate(0, 0, 1);
        g.drawString(minecraft.font, n, x, y, 0xFFFFFFFF, false);
        g.pose().popPose();
    }

    /** The item's own tooltip, with a line saying it can be clicked. */
    private void itemTip(ItemStack st, int mx, int my) {
        hoverStack = st;
        after.add(gg -> {
            List<Component> tip = new ArrayList<>(getTooltipFromItem(minecraft, st));
            tip.add(Component.literal("Click to show recipes").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            gg.renderTooltip(font, tip, st.getTooltipImage(), st, mx, my);
        });
    }

    /** Opens JEI on how to make the item, or on what it's used for when nothing makes it. */
    private boolean showRecipe(ItemStack st) {
        clickSound();
        if (!Hooks.jei(st, false)) return false;
        return minecraft.screen != this || Hooks.jei(st, true);
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, th.p2);
        g.fill(x + 1, y + 1, x + 18, y + 18, th.p0);
        g.fill(x + 1, y + 1, x + 17, y + 17, th.p1);
    }

    private void arrowRight(GuiGraphics g, int x, int y, int c) {
        g.fill(x, y + 3, x + 9, y + 4, c);
        for (int i = 0; i < 4; i++) g.fill(x + 6 + i, y + i, x + 7 + i, y + 7 - i, c);
    }

    private final class Spotlight implements Elem {
        final List<ItemStack> items;
        Spotlight(List<ItemStack> items) { this.items = items; }
        public int h() { return 42; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            panel(g, x + 30, y, x + W - 32, y + 38);
            item(g, Stacks.current(items), x + W / 2 - 17, y + 3, mx, my, 2f);
        }
    }

    private final class Crafting implements Elem {
        final List<List<ItemStack>> grid;        // nine cells, empty lists for blanks
        final ItemStack out;
        Crafting(List<List<ItemStack>> grid, ItemStack out) { this.grid = grid; this.out = out; }
        public int h() { return 66; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            panel(g, x, y, x + W - 2, y + 62);
            for (int i = 0; i < 9; i++) {
                int sx = x + 5 + (i % 3) * 18, sy = y + 4 + (i / 3) * 18;
                slot(g, sx, sy);
                item(g, Stacks.current(grid.get(i)), sx + 1, sy + 1, mx, my, 1f);
            }
            arrowRight(g, x + 62, y + 28, th.i2);
            slot(g, x + 76, y + 22);
            item(g, out, x + 77, y + 23, mx, my, 1f);
        }
    }

    private final class Smithing implements Elem {
        final List<List<ItemStack>> parts;       // template, base, addition
        final ItemStack out;
        Smithing(List<List<ItemStack>> parts, ItemStack out) { this.parts = parts; this.out = out; }
        public int h() { return 30; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            panel(g, x, y, x + W - 2, y + 26);
            for (int i = 0; i < 3; i++) {
                slot(g, x + 4 + i * 18, y + 4);
                item(g, Stacks.current(parts.get(i)), x + 5 + i * 18, y + 5, mx, my, 1f);
            }
            arrowRight(g, x + 61, y + 10, th.i2);
            slot(g, x + 76, y + 4);
            item(g, out, x + 77, y + 5, mx, my, 1f);
        }
    }

    // ---------------------------------------------------------------- creatures

    private final Map<String, Optional<Entity>> entities = new HashMap<>();

    private Entity entity(String spec) {
        return entities.computeIfAbsent(spec, s -> Optional.ofNullable(Stacks.entity(s, minecraft.level))).orElse(null);
    }

    private final class Creature implements Elem {
        final String spec;
        final float scale;
        Creature(String spec, float scale) { this.spec = spec; this.scale = scale; }
        public int h() { return tight ? 56 : 64; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            panel(g, x + 14, y, x + W - 16, y + h() - 4);
            g.enableScissor(x + 15, y + 1, x + W - 16, y + h() - 5);
            if (entity(spec) instanceof LivingEntity le) Figure.draw(g, le, x + 15, y + 1, W - 31, h() - 6, scale, 30);
            g.disableScissor();
        }
    }

    // ---------------------------------------------------------------- multiblocks and the hologram

    private final class Structure implements Elem {
        static final int PH = 70;
        final Holo holo;
        final String name;
        int layer = -1;
        float yaw = 225;
        Structure(Holo holo, String name) { this.holo = holo; this.name = name; }
        public int h() { return PH + 3 + 12; }

        int[] eye(int x, int y) { int[] e = th.sprite("eye_off"); return new int[]{x + W - 2 - e[2] - 2, y + 2, e[2], e[3]}; }
        int[] prev(int x, int y) { return new int[]{x + W / 2 - labelW() / 2 - 10, y + PH + 2, 8, 9}; }
        int[] next(int x, int y) { return new int[]{x + W / 2 + labelW() / 2 + 3, y + PH + 2, 8, 9}; }
        String label() { return layer < 0 ? "All layers" : "Layer " + (layer + 1) + " of " + holo.sizeY; }
        int labelW() { return font.width(read(label())); }

        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            panel(g, x, y, x + W - 2, y + PH);
            g.enableScissor(x + 1, y + 1, x + W - 2, y + PH);
            blocks(g, holo.upTo(layer), x + (W - 2) / 2, y + PH / 2, W - 6, PH - 6, yaw);
            g.disableScissor();
            int[] e = eye(x, y);
            boolean on = holo.showing();
            sprite(g, th.sprite(on ? "eye_on" : "eye_off"), e[0], e[1]);
            if (in(mx, my, e)) tooltip(e[0] + e[2] + 3, e[1] - 1, List.of(on ? "Showing in the world" : "Show in the world",
                    on ? "Click again to hide" : "Right-click a block to place it"));
            // the layer stepper under the picture
            String l = label();
            int lw = labelW();
            g.drawString(font, read(l), x + (W - lw) / 2, y + PH + 3, th.i2, false);
            smallArrow(g, prev(x, y)[0] + 2, y + PH + 4, false);
            smallArrow(g, next(x, y)[0] + 2, y + PH + 4, true);
        }

        public boolean click(double mx, double my, int x, int y, int button) {
            if (button != 0) return false;
            if (in(mx, my, eye(x, y))) {
                holo.toggle(Component.literal(name));
                clickSound();
                return true;
            }
            if (in(mx, my, prev(x, y))) { layer = layer < 0 ? holo.sizeY - 1 : layer - 1; clickSound(); return true; }
            if (in(mx, my, next(x, y))) { layer = layer >= holo.sizeY - 1 ? -1 : layer + 1; clickSound(); return true; }
            return false;
        }

        public boolean drag(double mx, double my, int x, int y, double dx) {
            if (mx < x || mx > x + W || my < y || my > y + PH) return false;
            yaw += (float) dx * 2f;                         // drag the picture to turn it
            return true;
        }
    }

    private void blocks(GuiGraphics g, List<Holo.Placed> list, int cx, int cy, int w, int h, float yaw) {
        if (list.isEmpty()) return;
        int sx = 0, sy = 0, sz = 0;
        for (Holo.Placed p : list) { sx = Math.max(sx, p.x() + 1); sy = Math.max(sy, p.y() + 1); sz = Math.max(sz, p.z() + 1); }
        float diag = (float) Math.sqrt(sx * sx + sz * sz);
        float scale = Math.min(w / diag, h / (sy + diag * 0.5f)) * 0.95f;
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(cx, cy, 150);
        ps.scale(scale, -scale, scale);
        ps.mulPose(Axis.XP.rotationDegrees(-30));
        ps.mulPose(Axis.YP.rotationDegrees(yaw));
        ps.translate(-sx / 2f, -sy / 2f, -sz / 2f);
        Lighting.setupFor3DItems();
        var dispatcher = minecraft.getBlockRenderer();
        var buffers = g.bufferSource();
        for (Holo.Placed p : list) {
            ps.pushPose();
            ps.translate(p.x(), p.y(), p.z());
            try {
                dispatcher.renderSingleBlock(p.state(), ps, buffers, 0xF000F0, OverlayTexture.NO_OVERLAY);
            } catch (RuntimeException e) {
                // a block that won't draw outside the world is left out of the picture
            }
            ps.popPose();
        }
        g.flush();
        ps.popPose();
    }

    /** One line of "You'll need": the item, its name, and how many the reader has of how many it takes. */
    private final class Need implements Elem {
        final Holo.Need need;
        final List<FormattedCharSequence> name;
        Need(Holo.Need need) {
            this.need = need;
            String most = need.count() + "/" + need.count();
            this.name = font.split(read(need.item().getHoverName().getString()), W - 19 - font.width(read(most)) - 13);
        }
        public int h() { return Math.max(18, name.size() * LINE + 4); }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            item(g, need.item(), x, y - 4, mx, my, 1f);
            int have = minecraft.player == null ? 0 : minecraft.player.getInventory().countItem(need.item().getItem());
            String count = Math.min(have, need.count()) + "/" + need.count();
            int cw = font.width(read(count)), yy = y;
            for (FormattedCharSequence l : name) { g.drawString(font, l, x + 19, yy, th.i0, false); yy += LINE; }
            g.drawString(font, read(count), x + W - 11 - cw, y, have >= need.count() ? th.i2 : th.i1, false);
            if (have >= need.count()) tick(g, x + W - 8, y + 1);
        }
    }

    // ---------------------------------------------------------------- template pages (the Field Guide's bee pages, the mixer)

    private final class Templated implements Elem {
        final List<JsonObject> comps;
        final JsonObject page;
        final float k;
        final int h;
        Templated(List<JsonObject> comps, JsonObject page, int bottom) {
            this.comps = comps;
            this.page = page;
            this.k = W / 116f;                              // Patchouli pages are 116 wide; ours are a little narrower
            this.h = Math.max(0, Math.round((bottom - 14) * k)) + 2;
        }
        public int h() { return h; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            for (JsonObject c : comps) {
                String type = BookModel.str(c, "type", "");
                int cx = x + Math.round(intOf(c, "x", 0) * k), cy = y + Math.round((intOf(c, "y", 0) - 14) * k);
                switch (type) {
                    case "patchouli:image" -> {
                        ResourceLocation tex = ResourceLocation.tryParse(resolve(BookModel.str(c, "image", "")));
                        if (tex == null) break;
                        g.pose().pushPose();
                        g.pose().translate(cx, cy, 0);
                        g.pose().scale(k, k, 1f);
                        RenderSystem.enableBlend();
                        g.blit(tex, 0, 0, intOf(c, "u", 0), intOf(c, "v", 0), intOf(c, "width", 16), intOf(c, "height", 16),
                                intOf(c, "texture_width", 256), intOf(c, "texture_height", 256));
                        g.pose().popPose();
                    }
                    case "patchouli:item" -> {
                        List<ItemStack> items = Stacks.list(resolve(BookModel.str(c, "item", "")));
                        if (c.has("framed") && c.get("framed").getAsBoolean()) {
                            int s = Math.round(16 * k);
                            outline(g, cx - 2, cy - 2, cx + s + 1, cy + s + 1, th.p3);
                        }
                        item(g, Stacks.current(items), cx, cy, mx, my, k);
                    }
                    case "patchouli:entity" -> {
                        if (entity(resolve(BookModel.str(c, "entity", ""))) instanceof LivingEntity le) {
                            int size = Math.round(intOf(c, "render_size", 32) * k);
                            Figure.draw(g, le, cx - size / 2, cy - size / 2, size, size, 1f, 30);
                        }
                    }
                    default -> { }
                }
            }
        }

        String resolve(String v) {
            if (v.startsWith("#")) return BookModel.str(page, v.substring(1), "");
            return v;
        }
    }

    // ---------------------------------------------------------------- other mods' guides

    /**
     * A button that opens another mod's own guide (Guides.open), whether or not the reader has its item.
     * Page: {"type": "aof_guide", "kind": ..., "id": ..., "name": "Materials and You", "item": "tconstruct:..."}.
     */
    private final class GuideButton implements Elem {
        final String kind, id, name;
        final List<ItemStack> icon;
        List<FormattedCharSequence> label;
        GuideButton(String kind, String id, String name, List<ItemStack> icon) {
            this.kind = kind; this.id = id; this.name = name; this.icon = icon;
            this.label = label("Open " + name);
        }
        private List<FormattedCharSequence> label(String s) { return font.split(read(s), W - 8 - (icon.isEmpty() ? 12 : 31)); }
        private int box() { return Math.max(26, label.size() * LINE + 9); }
        public int h() { return Math.max(26, font.split(read("Open " + name), W - 8 - (icon.isEmpty() ? 12 : 31)).size() * LINE + 9) + 6; }
        private int[] rect(int x, int y) { return new int[]{x + 4, y + 2, W - 8, box()}; }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            int[] r = rect(x, y);
            boolean hot = in(mx, my, r);
            g.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], hot ? th.i1 : th.p3);
            g.fill(r[0] + 1, r[1] + 1, r[0] + r[2] - 1, r[1] + r[3] - 1, hot ? th.p1 : th.p0);
            if (!icon.isEmpty()) item(g, Stacks.current(icon), r[0] + 5, r[1] + (r[3] - 16) / 2, -1, -1, 1f);
            int tx = r[0] + (icon.isEmpty() ? 6 : 26), ty = r[1] + (r[3] - label.size() * LINE) / 2 + 1;
            for (FormattedCharSequence l : label) { g.drawString(font, l, tx, ty, hot ? th.i1 : th.i0, false); ty += LINE; }
        }
        public boolean click(double mx, double my, int x, int y, int button) {
            if (button != 0 || !in(mx, my, rect(x, y))) return false;
            clickSound();
            if (!Guides.open(kind, id)) label = label("This guide couldn't be opened");
            return true;
        }
    }

    // ---------------------------------------------------------------- the contents and category lists

    private final class CategoryRow implements Elem {
        final BookModel.Category cat;
        final List<FormattedCharSequence> name;
        CategoryRow(BookModel.Category cat) { this.cat = cat; this.name = font.split(read(cat.name()), W - 16); }
        public int h() { return th.contentsRow + LINE * (name.size() - 1); }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            boolean hover = in(mx, my, new int[]{x - 1, y - 2, W + 2, h()});
            int[] ic = th.icon(cat.id());
            if (ic != null) sprite(g, ic, x + 7 - ic[2] / 2, y + 3 - ic[3] / 2);
            else item(g, Stacks.one(cat.icon()), x, y - 4, -1, -1, 0.75f);
            int yy = y;
            for (FormattedCharSequence l : name) { g.drawString(font, l, x + 16, yy, hover ? th.i1 : th.i0, false); yy += LINE; }
        }
        public boolean click(double mx, double my, int x, int y, int button) {
            if (button != 0 || !in(mx, my, new int[]{x - 1, y - 2, W + 2, h()})) return false;
            go(View.CATEGORY, cat.id(), 0);
            return true;
        }
    }

    private final class EntryRow implements Elem {
        final BookModel.Entry entry;
        final List<FormattedCharSequence> name;
        EntryRow(BookModel.Entry entry) { this.entry = entry; this.name = font.split(read(entry.name()), W - 16); }
        public int h() { return 14 + LINE * (name.size() - 1); }
        public void draw(GuiGraphics g, int x, int y, int mx, int my) {
            boolean hover = in(mx, my, new int[]{x - 1, y - 3, W + 2, h()});
            item(g, Stacks.one(entry.icon()), x, y - 3, -1, -1, 0.75f);
            int yy = y;
            for (FormattedCharSequence l : name) { g.drawString(font, l, x + 15, yy, hover ? th.i1 : th.i0, false); yy += LINE; }
        }
        public boolean click(double mx, double my, int x, int y, int button) {
            if (button != 0 || !in(mx, my, new int[]{x - 1, y - 3, W + 2, h()})) return false;
            go(View.ENTRY, entry.id(), 0);
            return true;
        }
    }

    // ================================================================ text

    /** Text in the reading face (or the Minecraft font when the reader has switched to it). */
    private MutableComponent read(String s) {
        MutableComponent c = Component.literal(s);
        return BookPrefs.readable() ? c.withStyle(st -> st.withFont(th.read)) : c;
    }

    /** One size of gap between paragraphs, everywhere. */
    private static final int PARA = 5;

    /** Lays out a run of page text: paragraphs an even gap apart, list lines hanging from their bullets. */
    private void para(List<Elem> out, String markup, int ink) {
        if (markup == null || markup.isBlank()) return;
        String here = view == View.ENTRY ? arg : null;
        boolean gap = false;                                 // a paragraph break is waiting for the next line
        for (Markup.Block bl : Markup.blocks(markup)) {
            if (bl.text().isBlank()) { gap |= bl.newParagraph(); continue; }
            if (bl.newParagraph() || gap) addGap(out);
            gap = false;
            int dx = bl.list() * 7;
            MutableComponent c = Markup.parse(bl.text().strip(), BookPrefs.readable() ? th.read : null, ink, book.linkColor, book.namespace,
                    n -> Names.find(book, here, n));
            List<FormattedCharSequence> ls = font.split(c, W - dx);
            for (int i = 0; i < ls.size(); i++) {
                Line l = new Line(ls.get(i), dx, i == 0 && dx > 0);
                l.last = i == ls.size() - 1;
                l.lone = ls.size() == 1;
                out.add(l);
            }
        }
        addGap(out);
    }

    private void addGap(List<Elem> out) {
        if (!out.isEmpty() && !(out.get(out.size() - 1) instanceof Gap)) out.add(new Gap(tight ? 3 : PARA));
    }

    // ================================================================ layout

    private boolean visible(BookModel.Entry e) { return Hooks.done(e.advancement()); }

    private List<Elem> flow() {
        List<Elem> out = new ArrayList<>();
        switch (view) {
            case CONTENTS -> {
                out.add(new Header("Contents"));
                for (BookModel.Category c : book.categories) out.add(new CategoryRow(c));
                out.add(book.categories.size() <= 8 ? NEW_BOX : new Gap(PARA));   // a short list leaves the facing page for the welcome
                para(out, book.landing, th.i0);
            }
            case CATEGORY -> {
                BookModel.Category cat = category(arg);
                out.add(new Header(cat == null ? "?" : cat.name()));
                if (cat != null) para(out, cat.description(), th.i2);
                int shown = 0;
                for (BookModel.Entry e : book.entriesIn(arg)) {
                    if (!visible(e)) continue;
                    out.add(new EntryRow(e));
                    shown++;
                }
                if (shown == 0) para(out, "Nothing here yet.", th.i2);
            }
            case ENTRY -> {
                BookModel.Entry e = book.entries.get(arg);
                if (e == null) { para(out, "This page is missing.", th.i2); break; }
                boolean mapFirst = !e.pages().isEmpty() && e.pages().get(0).has("places");
                if (!mapFirst) out.add(new Header(e.name()));
                for (int i = 0; i < e.pages().size(); i++) page(out, e, i);
            }
        }
        return out;
    }

    private static final String ANCHOR = "\u0000anchor:";

    /** One Patchouli page, turned into elements. Text runs on freely; widgets go where there's room. */
    private void page(List<Elem> out, BookModel.Entry e, int index) {
        JsonObject p = e.pages().get(index);
        String type = BookModel.str(p, "type", "patchouli:text");
        if (!type.contains(":")) type = "patchouli:" + type;
        if (p.has("advancement") && !Hooks.done(p.get("advancement").getAsString())) return;
        if (p.has("anchor")) out.add(new AnchorMark(p.get("anchor").getAsString()));
        String title = BookModel.str(p, "title", null);
        String text = BookModel.str(p, "text", null);
        if ("same".equals(BookModel.str(p, "join", null)) && index > 0) return;            // already read with the page before
        for (int i = index + 1; text != null && i < e.pages().size() && "same".equals(BookModel.str(e.pages().get(i), "join", null)); i++)
            text += " " + BookModel.str(e.pages().get(i), "text", "");
        switch (type) {
            case "patchouli:text" -> {
                if (title != null && !title.isEmpty()) title(out, title, e);
            }
            case "patchouli:spotlight" -> {
                List<ItemStack> items = Stacks.list(itemString(p.get("item")));
                if (items.isEmpty()) break;
                String name = title != null && !title.isEmpty() ? title : items.get(0).getHoverName().getString();
                if (index != 0 || !name.equals(e.name())) out.add(new Title(name));   // the entry's header already names it
                out.add(new Spotlight(items));
            }
            case "patchouli:crafting" -> {
                recipe(out, BookModel.str(p, "recipe", null), title);
                recipe(out, BookModel.str(p, "recipe2", null), null);
            }
            case "patchouli:smithing" -> {
                smithing(out, BookModel.str(p, "recipe", null), title);
                smithing(out, BookModel.str(p, "recipe2", null), null);
            }
            case "patchouli:entity" -> {
                String name = BookModel.str(p, "name", null);
                if (name != null && !name.isEmpty()) title(out, name, e);
                float scale = p.has("scale") ? p.get("scale").getAsFloat() : 1f;
                out.add(new Creature(BookModel.str(p, "entity", ""), scale));
            }
            case "patchouli:multiblock" -> {
                Holo holo = Holo.parse(p);
                String name = BookModel.str(p, "name", e.name());
                out.add(new Title(name));
                if (holo != null) out.add(new Structure(holo, name));
                if (text != null) para(out, text, th.i0);
                text = null;
                if (holo != null && !holo.needs().isEmpty()) {
                    out.add(NEW_BOX);
                    out.add(new Header("You'll need"));
                    for (Holo.Need n : holo.needs()) out.add(new Need(n));
                    out.add(new Gap(PARA));
                }
            }
            case "patchouli:image" -> { /* pictures drawn for Patchouli's page size; the caption still shows */ }
            case "patchouli:header" -> { if (title != null) out.add(new Header(title)); }
            case "patchouli:empty", "patchouli:link", "patchouli:relations", "patchouli:quest" -> { }
            case "patchouli:aof_guide" -> {
                if (title != null && !title.isEmpty()) out.add(new Title(title));
                out.add(new GuideButton(BookModel.str(p, "kind", ""), BookModel.str(p, "id", ""), BookModel.str(p, "name", "its guide"),
                        Stacks.list(itemString(p.get("item")))));
            }
            default -> {
                JsonObject tpl = book.templates.get(type);
                if (tpl == null) tpl = book.templates.get(book.namespace + ":" + type.substring(type.indexOf(':') + 1));
                if (tpl == null) { BookModel.LOG.info("{}: page type {} isn't drawn", e.id(), type); break; }
                text = template(out, tpl, p);
            }
        }
        if (text != null) {
            // a text page that only carries on the last one (no title, and the text goes on in the same paragraph or list)
            boolean on = type.equals("patchouli:text") && (title == null || title.isEmpty()) && index > 0 && !p.has("anchor");
            String how = BookModel.str(p, "join", text.startsWith("$(li") ? "line" : "paragraph");
            if (on && !how.equals("paragraph") && !out.isEmpty() && out.get(out.size() - 1) instanceof Gap) out.remove(out.size() - 1);
            para(out, text, th.i0);
        }
    }

    /** Lays a template page out; returns the page text to run on below it. */
    private String template(List<Elem> out, JsonObject tpl, JsonObject p) {
        List<JsonObject> comps = new ArrayList<>();
        String text = null, header = null;
        int bottom = 14, textY = -1;
        if (tpl.has("components")) for (JsonElement el : tpl.getAsJsonArray("components")) {
            if (!el.isJsonObject()) continue;
            JsonObject c = el.getAsJsonObject();
            String type = BookModel.str(c, "type", "");
            switch (type) {
                case "patchouli:header" -> header = val(BookModel.str(c, "text", ""), p);
                case "patchouli:text" -> { text = val(BookModel.str(c, "text", ""), p); textY = intOf(c, "y", 0); }
                case "patchouli:item", "patchouli:image", "patchouli:entity" -> {
                    comps.add(c);
                    int y = intOf(c, "y", 0);
                    // an entity's x and y are its centre (as Patchouli draws it); items and images are by their corner
                    int hgt = type.equals("patchouli:image") ? intOf(c, "height", 16)
                            : type.equals("patchouli:entity") ? intOf(c, "render_size", 32) / 2 : 18;
                    bottom = Math.max(bottom, y + hgt);
                }
                default -> { }
            }
        }
        if (textY > 0) bottom = textY - 2;               // the pictures end where the template's text begins
        if (header != null && !header.isEmpty()) out.add(new Title(header));
        if (!comps.isEmpty()) out.add(new Templated(comps, p, bottom));
        return text;
    }

    private static String val(String v, JsonObject page) {
        return v.startsWith("#") ? BookModel.str(page, v.substring(1), "") : v;
    }

    private static int intOf(JsonObject o, String key, int fallback) {
        return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsInt() : fallback;
    }

    private static String itemString(JsonElement el) {
        if (el == null) return "";
        if (el.isJsonPrimitive()) return el.getAsString();
        if (el.isJsonObject() && el.getAsJsonObject().has("item")) return el.getAsJsonObject().get("item").getAsString();
        return "";
    }

    private void recipe(List<Elem> out, String id, String title) {
        if (id == null || minecraft.level == null) return;
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Optional<? extends Recipe<?>> r = rl == null ? Optional.empty() : minecraft.level.getRecipeManager().byKey(rl);
        if (r.isEmpty()) { para(out, "(Recipe " + id + " isn't in this game.)", th.i2); return; }
        Recipe<?> recipe = r.get();
        List<List<ItemStack>> grid = new ArrayList<>();
        for (int i = 0; i < 9; i++) grid.add(List.of());
        List<Ingredient> ing = recipe.getIngredients();
        if (recipe instanceof IShapedRecipe<?> shaped) {
            int w = shaped.getRecipeWidth(), h = shaped.getRecipeHeight();
            int left = w == 1 ? 1 : 0, top = h == 1 ? 1 : 0;           // a single column or row sits in the middle, as in JEI
            for (int row = 0; row < h; row++)
                for (int col = 0; col < w; col++) {
                    int src = row * w + col;
                    if (src < ing.size() && row + top < 3 && col + left < 3) grid.set((row + top) * 3 + col + left, List.of(ing.get(src).getItems()));
                }
        } else {
            for (int i = 0; i < Math.min(9, ing.size()); i++) grid.set(ing.size() == 1 ? 4 : i, List.of(ing.get(i).getItems()));
        }
        ItemStack result = recipe.getResultItem(minecraft.level.registryAccess());
        out.add(new Title(title != null && !title.isEmpty() ? title : result.getHoverName().getString()));
        out.add(new Crafting(grid, result));
    }

    private void smithing(List<Elem> out, String id, String title) {
        if (id == null || minecraft.level == null) return;
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Optional<? extends Recipe<?>> r = rl == null ? Optional.empty() : minecraft.level.getRecipeManager().byKey(rl);
        if (r.isEmpty()) { para(out, "(Recipe " + id + " isn't in this game.)", th.i2); return; }
        Recipe<?> recipe = r.get();
        // the template, base and addition are the recipe's three Ingredient fields, in that order
        List<List<ItemStack>> parts = new ArrayList<>();
        for (Field f : recipe.getClass().getDeclaredFields()) {
            if (f.getType() != Ingredient.class) continue;
            try {
                f.setAccessible(true);
                parts.add(List.of(((Ingredient) f.get(recipe)).getItems()));
            } catch (ReflectiveOperationException | RuntimeException e) {
                parts.add(List.of());
            }
        }
        while (parts.size() < 3) parts.add(List.of());
        ItemStack result = recipe.getResultItem(minecraft.level.registryAccess());
        out.add(new Title(title != null && !title.isEmpty() ? title : result.getHoverName().getString()));
        out.add(new Smithing(parts.subList(0, 3), result));
    }

    /** Marks where an anchor's page starts, so links to "entry#anchor" can open the right spread. */
    private record AnchorMark(String name) implements Elem { public int h() { return 0; } }

    /** Lays the current view out. Called on opening, on every move and when the font changes. */
    private void rebuild() {
        tight = false;
        layOut();
        // a few leftover lines alone on a last page: close the gaps up a little, and keep that if it saves the page
        if (view == View.ENTRY && boxes.size() > 1 && stub(boxes.get(boxes.size() - 1))) {
            int before = boxes.size();
            tight = true;
            layOut();
            if (boxes.size() == before) { tight = false; layOut(); }
        }
        spread = Math.max(0, Math.min(spread, spreads() - 1));
    }

    /** Whether the page is being laid out a little closer than usual, to save a nearly empty last page. */
    private boolean tight;

    private static boolean stub(List<Elem> box) {
        int lines = 0;
        for (Elem el : box) {
            if (el instanceof Line) lines++;
            else if (!(el instanceof Gap || el instanceof AnchorMark)) return false;
        }
        return lines <= 4;
    }

    private void layOut() {
        int room = BOX_H + (tight ? 4 : 0);
        boxes.clear();
        anchorBox.clear();
        anchorItem.clear();
        after.clear();
        List<Elem> cur = new ArrayList<>();
        boxes.add(cur);
        int y = 0;
        List<Elem> all = flow();
        for (int k = 0; k < all.size(); k++) {
            Elem el = all.get(k);
            if (el == NEW_BOX) {
                if (!cur.isEmpty()) { cur = new ArrayList<>(); boxes.add(cur); y = 0; }
                continue;
            }
            if (el instanceof AnchorMark a) {
                for (int j = k + 1; j < all.size() && !(all.get(j) instanceof AnchorMark); j++) {
                    if (all.get(j) instanceof Spotlight sl) { anchorItem.put(a.name(), sl.items); break; }
                    if (all.get(j) instanceof Crafting cr) { anchorItem.put(a.name(), List.of(cr.out)); break; }
                    if (all.get(j) instanceof Smithing sm) { anchorItem.put(a.name(), List.of(sm.out)); break; }
                }
                anchorBox.put(a.name(), boxes.size() - 1 + (k + 1 < all.size() && y + all.get(k + 1).h() + follows(all, k + 1) > room ? 1 : 0));
                continue;
            }
            if (el instanceof Gap && cur.isEmpty()) continue;
            if (y + el.h() + follows(all, k) > room && !cur.isEmpty()) {
                if (el instanceof Gap) continue;                       // the page simply ends here
                // the last line of a paragraph never goes over alone: it takes the line before it along
                Line widow = el instanceof Line l && l.last && !l.lone && cur.size() > 2 && cur.get(cur.size() - 1) instanceof Line p
                        && !p.last ? p : null;
                if (widow != null) cur.remove(cur.size() - 1);
                cur = new ArrayList<>();
                boxes.add(cur);
                y = 0;
                if (widow != null) { cur.add(widow); y += widow.h(); }
            }
            cur.add(el);
            y += el.h();
        }
        while (boxes.size() > 1 && boxes.get(boxes.size() - 1).isEmpty()) boxes.remove(boxes.size() - 1);
    }

    /** What must stay on the same page as element k: a title's picture, recipe or first two lines. */
    private int follows(List<Elem> all, int k) {
        Elem el = all.get(k);
        if (!(el instanceof Title || el instanceof Header)) return 0;
        int need = 0, lines = 0;
        for (int i = k + 1; i < all.size(); i++) {
            Elem n = all.get(i);
            if (n == NEW_BOX) break;
            if (n instanceof Title) return need + n.h() + follows(all, i);
            need += n.h();
            if (n instanceof Line l) { if (++lines == 2 || l.last) break; } else if (!(n instanceof Gap || n instanceof AnchorMark)) {
                // a picture's caption stays under it, if it is short
                int cap = 0;
                for (int j = i + 1; j < all.size() && all.get(j) instanceof Line l; j++) { cap += l.h(); if (l.last) { if (cap <= 2 * LINE) need += cap; break; } }
                break;
            }
        }
        return Math.min(need, BOX_H - el.h());
    }

    private int spreads() { return Math.max(1, (boxes.size() + 1) / 2); }

    private BookModel.Category category(String id) {
        for (BookModel.Category c : book.categories) if (c.id().equals(id)) return c;
        return null;
    }

    // ================================================================ moving around

    private void go(View v, String a, int s) {
        history.push(new Place(view, arg, spread));
        view = v;
        arg = a;
        spread = s;
        rebuild();
        pageSound();
    }

    /** Follows a link: "ns:entry", "ns:entry#anchor" or a category id. */
    /** The item a link stands for: a named item, or the picture its anchor in this entry sits above. */
    private ItemStack linked(String target) {
        ItemStack named = Names.stack(target);
        if (!named.isEmpty()) return named;
        int hash = target.indexOf('#');
        if (hash < 0 || view != View.ENTRY || !book.full(target.substring(0, hash)).equals(arg)) return ItemStack.EMPTY;
        List<ItemStack> l = anchorItem.get(target.substring(hash + 1));
        return l == null ? ItemStack.EMPTY : Stacks.current(l);
    }

    private boolean inView(String target) {
        Integer box = anchorBox.get(target.substring(target.indexOf('#') + 1));
        return box != null && box / 2 == spread;
    }

    private boolean follow(String target) {
        String id = target, anchor = null;
        int hash = target.indexOf('#');
        if (hash >= 0) { id = target.substring(0, hash); anchor = target.substring(hash + 1); }
        id = book.full(id);
        BookModel.Entry e = book.entries.get(id);
        if (e != null) {
            if (!visible(e)) return false;
            go(View.ENTRY, id, 0);
            if (anchor != null && anchorBox.containsKey(anchor)) spread = Math.min(spreads() - 1, anchorBox.get(anchor) / 2);
            return true;
        }
        if (category(id) != null) { go(View.CATEGORY, id, 0); return true; }
        return false;
    }

    private boolean back() {
        if (history.isEmpty()) return false;
        Place p = history.pop();
        view = p.view();
        arg = p.arg();
        spread = p.spread();
        rebuild();
        pageSound();
        return true;
    }

    private void turn(int d) {
        int n = Math.max(0, Math.min(spreads() - 1, spread + d));
        if (n != spread) { spread = n; pageSound(); }
    }

    // ================================================================ drawing

    private void sprite(GuiGraphics g, int[] s, int x, int y) {
        if (s == null || s[2] == 0) return;
        g.blit(th.sheet, x, y, (float) s[0], (float) s[1], s[2], s[3], th.sheetW, th.sheetH);
    }

    private int[] tabRect(int i) {
        int[] tab = th.sprite("tab"), bk = th.sprite("book");
        boolean right = tabRight(i);
        int y = tabY(i);
        String id = book.categories.get(i).id();
        boolean active = (view == View.CATEGORY && id.equals(arg)) || (view == View.ENTRY && entryCategory().equals(id));
        int out = 16 + (active || hoverTab == i ? 5 : 0);
        int x = right ? bx + bk[2] - 1 + out - tab[2] : bx + 1 - out;
        return new int[]{x, by + y, tab[2], tab[3]};
    }

    private int tabCount() { return Math.min(book.categories.size(), 18); }

    /** Which edge tab i sits on: the first half (or the first nine) go down the right edge. */
    private boolean tabRight(int i) {
        return th.tabSpread ? i < (tabCount() + 1) / 2 : i < 9;
    }

    /** Tab i's top, from the top of the book. Spread tabs are 20 apart (2 px between them), centred between y 10 and 174. */
    private int tabY(int i) {
        if (!th.tabSpread) return 18 + (i < 9 ? i : i - 9) * 18;
        int half = (tabCount() + 1) / 2;
        boolean right = i < half;
        int count = right ? half : tabCount() - half, row = right ? i : i - half;
        int step = count > 1 ? Math.min(20, (164 - 18) / (count - 1)) : 0;
        int first = 10 + (164 - (18 + (count - 1) * step)) / 2;
        return first + row * step;
    }

    private String entryCategory() {
        BookModel.Entry e = view == View.ENTRY ? book.entries.get(arg) : null;
        return e == null ? "" : e.category();
    }

    private int hoverTab = -1;

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        after.clear();
        hoverTab = -1;
        hoverStack = ItemStack.EMPTY;
        RenderSystem.enableBlend();
        int n = Math.min(book.categories.size(), 18);
        for (int i = 0; i < n; i++) {
            int[] r0 = tabRect(i);
            if (in(mx, my, r0)) hoverTab = i;
        }
        int[] tab = th.sprite("tab");
        for (int i = 0; i < n; i++) {
            int[] r = tabRect(i);
            boolean right = tabRight(i);
            if (right) sprite(g, tab, r[0], r[1]);
            else flipped(g, tab, r[0], r[1]);
            int[] ic = th.icon(book.categories.get(i).id());
            if (ic != null) {
                int ix = right ? r[0] + tab[2] - 9 - ic[2] / 2 : r[0] + 9 - (ic[2] + 1) / 2;
                sprite(g, ic, ix, r[1] + 9 - ic[3] / 2);
            }
            if (i == hoverTab) {
                String name = book.categories.get(i).name();
                int w = font.width(read(name)) + 8;
                tooltip(right ? r[0] + tab[2] + 2 : r[0] - w - 2, r[1] + 3, List.of(name));
            }
        }
        sprite(g, th.sprite("book"), bx, by);

        int lx = bx + th.textLeft[0], rx = bx + th.textRight[0], top = by + th.textLeft[1];
        int b = spread * 2;
        if (b < boxes.size()) drawBox(g, boxes.get(b), lx, top, mx, my);
        if (b + 1 < boxes.size()) drawBox(g, boxes.get(b + 1), rx, top, mx, my);

        folio(g, th.textLeft, spread * 2 + 1);
        folio(g, th.textRight, spread * 2 + 2);
        if (spread > 0) sprite(g, th.sprite("arrow_prev"), bx + 16, by + 145);
        if (spread < spreads() - 1) sprite(g, th.sprite("arrow_next"), bx + 229, by + 145);

        int[] btn = buttonRect();
        sprite(g, th.sprite(BookPrefs.readable() ? "button_on" : "button_off"), btn[0], btn[1]);
        if (in(mx, my, btn)) tooltip(btn[0] - 40, btn[1] + btn[3] + 3,
                List.of(BookPrefs.readable() ? "Minecraft font" : "Book font", "Switches the page font"));

        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        for (Consumer<GuiGraphics> r : after) r.accept(g);
        g.pose().popPose();
    }

    private void drawBox(GuiGraphics g, List<Elem> box, int x, int y, int mx, int my) {
        for (Elem el : box) { el.draw(g, x, y, mx, my); y += el.h(); }
    }

    private void folio(GuiGraphics g, int[] box, int n) {
        MutableComponent c = read(String.valueOf(n));
        g.drawString(font, c, bx + box[0] + (W - font.width(c)) / 2, by + box[3] - 4, th.i2, false);
    }

    /** The tab slip drawn mirrored, for the tabs down the left edge. */
    private void flipped(GuiGraphics g, int[] s, int x, int y) {
        g.pose().pushPose();
        g.pose().translate(x + s[2], y, 0);
        g.pose().scale(-1f, 1f, 1f);
        RenderSystem.disableCull();
        g.blit(th.sheet, 0, 0, (float) s[0], (float) s[1], s[2], s[3], th.sheetW, th.sheetH);
        RenderSystem.enableCull();
        g.pose().popPose();
    }

    /** A torn paper card laid on the page (the art kit's panel: a shade fill and a hand-nicked edge). */
    private void panel(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0 + 1, y0 + 1, x1, y1, th.p1);
        int[] nicks = {3, 0, 0, 1, 0, 0, 0, 2, 0, 1, 0, 0};
        for (int x = x0 + 2; x < x1 - 1; x++) {
            int t = y0 + (nicks[Math.floorMod(x, 12)] == 2 ? 1 : 0), b = y1 - (nicks[Math.floorMod(x + 5, 12)] == 2 ? 1 : 0);
            g.fill(x, t, x + 1, t + 1, th.p3);
            g.fill(x, b, x + 1, b + 1, th.p3);
        }
        for (int y = y0 + 2; y < y1 - 1; y++) {
            int l = x0 + (nicks[Math.floorMod(y, 12)] == 2 ? 1 : 0), r = x1 - (nicks[Math.floorMod(y + 3, 12)] == 2 ? 1 : 0);
            g.fill(l, y, l + 1, y + 1, th.p3);
            g.fill(r, y, r + 1, y + 1, th.p3);
        }
        for (int[] c : new int[][]{{x0 + 1, y0 + 1}, {x1 - 1, y0 + 1}, {x0 + 1, y1 - 1}, {x1 - 1, y1 - 1}})
            g.fill(c[0], c[1], c[0] + 1, c[1] + 1, th.p3);
    }

    private static void outline(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        g.fill(x0, y0, x1 + 1, y0 + 1, c);
        g.fill(x0, y1, x1 + 1, y1 + 1, c);
        g.fill(x0, y0, x0 + 1, y1 + 1, c);
        g.fill(x1, y0, x1 + 1, y1 + 1, c);
    }

    private void smallArrow(GuiGraphics g, int x, int y, boolean right) {
        for (int i = 0; i < 3; i++) {
            int xx = x + (right ? i : 2 - i);
            g.fill(xx, y + i, xx + 1, y + 5 - i, th.i0);
        }
    }

    private void tick(GuiGraphics g, int x, int y) {
        int[][] px = {{6, 0}, {5, 1}, {0, 2}, {4, 2}, {1, 3}, {3, 3}, {2, 4}};
        for (int[] p : px) g.fill(x + p[0], y + p[1], x + p[0] + 1, y + p[1] + 1, th.i0);
    }

    /** A paper slip with one or two lines (the second faint), drawn over everything once the page is done. */
    private void tooltip(int x, int y, List<String> ls) {
        after.add(g -> {
            int w = 0;
            for (String l : ls) w = Math.max(w, font.width(read(l)));
            w += 7;
            int h = ls.size() * 9 + 4;
            g.fill(x + 1, y + 1, x + w, y + h, th.p0);
            g.fill(x + 1, y, x + w, y + 1, th.p3);
            g.fill(x + 1, y + h, x + w, y + h + 1, th.p3);
            g.fill(x, y + 1, x + 1, y + h, th.p3);
            g.fill(x + w, y + 1, x + w + 1, y + h, th.p3);
            for (int i = 0; i < ls.size(); i++)
                g.drawString(font, read(ls.get(i)), x + 4, y + 3 + i * 9, i == 0 ? th.i0 : th.i2, false);
        });
    }

    // ================================================================ input

    private int[] buttonRect() {
        int[] s = th.sprite("button_off");
        return new int[]{bx + 204, by + 145, s[2], s[3]};
    }

    private static boolean in(double mx, double my, int[] r) {
        return mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1) { if (back()) return true; return super.mouseClicked(mx, my, button); }
        if (button != 0) return super.mouseClicked(mx, my, button);
        int n = Math.min(book.categories.size(), 18);
        for (int i = n - 1; i >= 0; i--) {
            if (!in(mx, my, tabRect(i))) continue;
            String id = book.categories.get(i).id();
            if (!(view == View.CATEGORY && id.equals(arg))) go(View.CATEGORY, id, 0);
            return true;
        }
        if (in(mx, my, buttonRect())) {
            BookPrefs.setReadable(!BookPrefs.readable());
            int keep = spread;
            rebuild();
            spread = Math.min(keep, spreads() - 1);
            clickSound();
            return true;
        }
        int[] ap = th.sprite("arrow_prev"), an = th.sprite("arrow_next");
        if (spread > 0 && in(mx, my, new int[]{bx + 14, by + 143, ap[2] + 4, ap[3] + 4})) { turn(-1); return true; }
        if (spread < spreads() - 1 && in(mx, my, new int[]{bx + 227, by + 143, an[2] + 4, an[3] + 4})) { turn(1); return true; }
        int lx = bx + th.textLeft[0], rx = bx + th.textRight[0], top = by + th.textLeft[1];
        int b = spread * 2;
        if (b < boxes.size() && clickBox(boxes.get(b), lx, top, mx, my)) return true;
        if (b + 1 < boxes.size() && clickBox(boxes.get(b + 1), rx, top, mx, my)) return true;
        if (!hoverStack.isEmpty()) return showRecipe(hoverStack);
        return super.mouseClicked(mx, my, button);
    }

    private boolean clickBox(List<Elem> box, int x, int y, double mx, double my) {
        // copied first: a click can move to another page and rebuild the boxes
        for (Elem el : new ArrayList<>(box)) {
            if (el.click(mx, my, x, y, 0)) return true;
            y += el.h();
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0) {
            int lx = bx + th.textLeft[0], rx = bx + th.textRight[0], top = by + th.textLeft[1];
            int b = spread * 2;
            for (int k = 0; k < 2; k++) {
                if (b + k >= boxes.size()) continue;
                int x = k == 0 ? lx : rx, y = top;
                for (Elem el : boxes.get(b + k)) {
                    if (el.drag(mx, my, x, y, dx)) return true;
                    y += el.h();
                }
            }
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) { turn(-1); return true; }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) { turn(1); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE) { back(); return true; }
        if ((key == GLFW.GLFW_KEY_R || key == GLFW.GLFW_KEY_U) && !hoverStack.isEmpty()) {
            if (Hooks.jei(hoverStack, key == GLFW.GLFW_KEY_U)) return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (delta != 0) { turn(delta > 0 ? -1 : 1); return true; }
        return super.mouseScrolled(mx, my, delta);
    }

    private void pageSound() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f));
    }

    private void clickSound() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
    }
}
