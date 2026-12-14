package com.aof.industry.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Vanilla-style screen pieces drawn with fills, matching the approved mock-ups (tools/screen_mock/crate_ui.py): the gray
 * panel with its bevel, 18x18 slots, raised 16x16 buttons and their hand-placed 12x12 symbols.
 */
public final class Gui {
    private Gui() {}
    public static final int PANEL = 0xFFC6C6C6, EDGE = 0xFF000000, LIGHT = 0xFFFFFFFF, SHADOW = 0xFF555555;
    private static final int SLOT = 0xFF8B8B8B, SLOT_D = 0xFF373737, SLOT_L = 0xFFFFFFFF;

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 1, y, x + w - 1, y + h, EDGE); g.fill(x, y + 1, x + w, y + h - 1, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL);
        g.fill(x + 1, y + 1, x + w - 3, y + 3, LIGHT); g.fill(x + 1, y + 1, x + 3, y + h - 3, LIGHT);
        g.fill(x + 3, y + h - 3, x + w - 1, y + h - 1, SHADOW); g.fill(x + w - 3, y + 3, x + w - 1, y + h - 1, SHADOW);
        g.fill(x + w - 3, y + 2, x + w - 2, y + 3, PANEL); g.fill(x + 2, y + h - 3, x + 3, y + h - 2, PANEL);
    }

    /** An 18x18 slot frame at (x, y); {@code tint} 0 for the plain gray. */
    public static void slot(GuiGraphics g, int x, int y, int tint) {
        g.fill(x, y, x + 18, y + 18, SLOT_L); g.fill(x, y, x + 17, y + 17, SLOT_D);
        g.fill(x + 1, y + 1, x + 17, y + 17, tint != 0 ? tint : SLOT);
        g.fill(x + 17, y, x + 18, y + 1, SLOT); g.fill(x, y + 17, x + 1, y + 18, SLOT);
    }

    public static void button(GuiGraphics g, int x, int y, int s, Icon icon, boolean hover) {
        g.fill(x, y, x + s, y + s, EDGE);
        g.fill(x + 1, y + 1, x + s - 1, y + s - 1, hover ? 0xFF969696 : 0xFF6F6F6F);
        g.fill(x + 1, y + 1, x + s - 1, y + 2, 0xFFAAAAAA); g.fill(x + 1, y + 1, x + 2, y + s - 1, 0xFFAAAAAA);
        g.fill(x + 1, y + s - 2, x + s - 1, y + s - 1, 0xFF4C4C4C); g.fill(x + s - 2, y + 2, x + s - 1, y + s - 1, 0xFF4C4C4C);
        int ix = x + (s - 12) / 2, iy = y + (s - 12) / 2 + (12 - icon.rows.length) / 2;
        icon.draw(g, ix + 1, iy + 1, 0xFF383838);
        icon.draw(g, ix, iy, hover ? 0xFFFFFFA0 : 0xFFE8E8E8);
    }

    /** The button symbols ('#' = lit pixel), drawn with a 1 px drop shadow. */
    public enum Icon {
        SORT(
                "............",
                "###......#..",
                "###......#..",
                ".........#..",
                ".........#..",
                "#####....#..",
                "#####....#..",
                ".........#..",
                ".......#####",
                "#######.###.",
                "#######..#..",
                "............"),
        BY_NAME(
                ".###.....#..",
                "#...#....#..",
                "#####....#..",
                "#...#....#..",
                "#...#....#..",
                ".........#..",
                ".........#..",
                "#####..#####",
                "...#....###.",
                "..#......#..",
                ".#..........",
                "#####......."),
        BY_MOD(
                "...#####....",
                "..#.....#...",
                ".#..###..#..",
                ".#.#..#..#..",
                ".#.#..#..#..",
                ".#.#..#..#..",
                ".#..##.##...",
                ".#..........",
                "..#.....#...",
                "...#####...."),
        BY_COUNT(
                "..........##",
                "..........##",
                "......##..##",
                "......##..##",
                "..##..##..##",
                "..##..##..##",
                "..##..##..##",
                "..##..##..##",
                "############"),
        BY_TAGS(
                "...#########",
                "..#........#",
                ".#..##.....#",
                "#...##.....#",
                ".#.........#",
                "..#........#",
                "...#########"),
        TO_INV(
                "......#.....",
                ".....###....",
                "....#####...",
                "......#.....",
                "......#.....",
                "..#...#...#.",
                "..#.......#.",
                "..#########."),
        TO_CRATE(
                "......#.....",
                "......#.....",
                "......#.....",
                "....#####...",
                ".....###....",
                "..#...#...#.",
                "..#.......#.",
                "..#########.");
        final String[] rows;
        Icon(String... rows) { this.rows = rows; }
        void draw(GuiGraphics g, int x, int y, int col) {
            for (int r = 0; r < rows.length; r++)
                for (int c = 0; c < rows[r].length(); c++)
                    if (rows[r].charAt(c) == '#') g.fill(x + c, y + r, x + c + 1, y + r + 1, col);
        }
    }
}
