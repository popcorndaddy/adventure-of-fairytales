package com.aof.industry.compat;

import com.aof.industry.Net;
import com.aof.industry.client.AssemblerClient;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.buttons.IButtonState;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;

/**
 * A small + beside JEI's bookmark star on every recipe the Assembler can make (owner, 21 Dec: "a little + ... when hovering
 * over it says 'save recipe to assembler'"). Pressing it saves the recipe to your Assembler; pressing it again takes it off.
 */
final class AssemblerSaveButton implements IRecipeButtonControllerFactory {
    @Override public <T> IIconButtonController createButtonController(IRecipeLayoutDrawable<T> layout) {
        if (!(layout.getRecipe() instanceof Recipe<?> r)) return null;
        if (r instanceof CraftingRecipe c && c.isSpecial()) return null;
        ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(r.getType());
        if (type == null || !AssemblerClient.types.contains(type)) return null;
        ResourceLocation id = r.getId();
        return new IIconButtonController() {
            @Override public boolean onPress(IJeiUserInput in) {
                if (!in.isSimulate() && AssemblerClient.has) Net.toServer(new Net.AssemblerSave(id));
                return true;
            }
            @Override public void getTooltips(ITooltipBuilder t) {
                boolean saved = AssemblerClient.saved.contains(id);
                t.add(Component.translatable(saved ? "jei.aof_industry.assembler.saved" : "jei.aof_industry.assembler.save"));
                if (!AssemblerClient.has) t.add(Component.translatable("jei.aof_industry.assembler.need_one").withStyle(ChatFormatting.GRAY));
                else if (saved) t.add(Component.translatable("jei.aof_industry.assembler.remove").withStyle(ChatFormatting.GRAY));
                else if (AssemblerClient.saved.size() >= AssemblerClient.most) t.add(Component.translatable("jei.aof_industry.assembler.full").withStyle(ChatFormatting.GRAY));
            }
            @Override public void initState(IButtonState s) { updateState(s); }
            @Override public void updateState(IButtonState s) {
                boolean saved = AssemblerClient.saved.contains(id);
                s.setIcon(saved ? TICK : PLUS);
                s.setActive(AssemblerClient.has);
                s.setForcePressed(saved);
            }
        };
    }

    /** 7x7 symbols, drawn a pixel at a time like vanilla's own small icons. */
    private static final IDrawable PLUS = icon(0xFFE9DCFF, "...#...", "...#...", "...#...", "#######", "...#...", "...#...", "...#...");
    private static final IDrawable TICK = icon(0xFFC9A8FF, "......#", ".....##", "#...##.", "##.##..", ".###...", "..#....", ".......");
    private static IDrawable icon(int colour, String... rows) {
        return new IDrawable() {
            @Override public int getWidth() { return 7; }
            @Override public int getHeight() { return 7; }
            @Override public void draw(GuiGraphics g, int x, int y) {
                for (int r = 0; r < rows.length; r++) for (int c = 0; c < 7; c++)
                    if (rows[r].charAt(c) == '#') { g.fill(x + c + 1, y + r + 1, x + c + 2, y + r + 2, 0xFF3A1F5E); g.fill(x + c, y + r, x + c + 1, y + r + 1, colour); }
            }
        };
    }
}
