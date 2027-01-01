package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.gear.ToolBeltItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The Tool Belt's wheel (owner, 30 Dec: round, mostly see-through places, no words): six round places about the middle. Move toward one
 *  and click, or let go of the key, and it swaps with what's in your hand. */
public final class ToolWheelScreen extends Screen {
    private static final int R = 52, S = 17; private int age;
    public ToolWheelScreen() { super(Component.translatable("item.aof_industry.tool_belt")); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { age++; if (minecraft.player == null || ToolBeltItem.of(minecraft.player).isEmpty()) onClose(); }
    private int over(double mx, double my) {
        double x = mx - width / 2.0, y = my - height / 2.0; if (x * x + y * y < 18 * 18) return -1;
        return Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(x, -y)) / 60), 6);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        double open = Math.min(1, (age + pt) / 4); open = 1 - (1 - open) * (1 - open);
        var h = ToolBeltItem.open(ToolBeltItem.of(minecraft.player)); int o = over(mx, my);
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(i * 60); float cx = (float) (width / 2.0 + Math.sin(a) * R * open), cy = (float) (height / 2.0 - Math.cos(a) * R * open), r = (float) ((i == o ? S + 2 : S) * (0.6 + 0.4 * open));
            disc(g, cx, cy, 0, r, i == o ? 0x78F4E6C8 : 0x50101010); disc(g, cx, cy, r - 1.5f, r, i == o ? 0xE0F0C060 : 0x90C6C6C6);
            ItemStack s = h.getStackInSlot(i); if (s.isEmpty()) continue;
            g.pose().pushPose(); g.pose().translate(cx - 8, cy - 8, 0); g.renderItem(s, 0, 0); g.renderItemDecorations(font, s, 0, 0); g.pose().popPose();
        }
        if (o >= 0 && !h.getStackInSlot(o).isEmpty() && age > 10) g.renderTooltip(font, h.getStackInSlot(o).getHoverName(), mx, my);
    }
    /** A smooth ring from r0 to r1 (a disc when r0 is 0). */
    private static void disc(GuiGraphics g, float cx, float cy, float r0, float r1, int argb) {
        var m = g.pose().last().pose(); var b = Tesselator.getInstance().getBuilder(); int a = argb >>> 24, r = argb >> 16 & 255, gr = argb >> 8 & 255, bl = argb & 255;
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.setShader(GameRenderer::getPositionColorShader); b.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= 48; i++) { double t = -i * Math.PI / 24; float x = (float) Math.cos(t), y = (float) Math.sin(t); b.vertex(m, cx + x * r1, cy + y * r1, 0).color(r, gr, bl, a).endVertex(); b.vertex(m, cx + x * r0, cy + y * r0, 0).color(r, gr, bl, a).endVertex(); }
        BufferUploader.drawWithShader(b.end()); RenderSystem.disableBlend();
    }
    private void pick(double mx, double my) { int o = over(mx, my); if (o >= 0) Net.toServer(new Net.BeltPick(o)); onClose(); }
    @Override public boolean mouseClicked(double mx, double my, int b) { if (b == 0) pick(mx, my); else onClose(); return true; }
    @Override public boolean keyPressed(int k, int scan, int mods) { if (k >= 49 && k <= 54) { Net.toServer(new Net.BeltPick(k - 49)); onClose(); return true; } return super.keyPressed(k, scan, mods); }
    /** Held for a moment and let go: takes the one you're pointing at. A quick tap leaves the wheel open to click. */
    @Override public boolean keyReleased(int k, int scan, int mods) {
        if (GearClient.BELT.matches(k, scan) && age > 5) { pick(minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth(), minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight()); return true; }
        return super.keyReleased(k, scan, mods);
    }
}
