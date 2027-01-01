package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.board.PinBoardBlock;
import com.aof.industry.board.Stickers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import java.util.ArrayList;
import java.util.List;

/** What's on a Pin Board: stickers and notes lie flat and a little askew, real things have a brass pin through them, a map shows its map. */
public final class PinBoardRenderer implements BlockEntityRenderer<PinBoardBlock.Entity> {
    static final ResourceLocation PIN = new ResourceLocation("aof_industry", "block/board_pin");
    public PinBoardRenderer(BlockEntityRendererProvider.Context c) {}
    private static boolean sticks(ItemStack s) { return s.is(Registry.STICKER.get()) || s.is(Registry.PICTURE_STICKER.get()) || s.is(Registry.STICKY_NOTE.get()); }
    @Override public void render(PinBoardBlock.Entity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int over) {
        BlockState s = be.getBlockState(); Minecraft mc = Minecraft.getInstance(); ps.pushPose(); ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees(180 - s.getValue(PinBoardBlock.FACING).toYRot())); ps.translate(-.5, 0, -.5);
        // now the board's face looks north (towards -z) at z = 15 pixels, and your right as you look at it is -x
        for (int i = 0; i < be.pins.size(); i++) {
            var p = be.pins.get(i); ItemStack t = p.item(); double z = 15 / 16.0 - .004 - i * .0022; ps.pushPose(); ps.translate(1 - p.x() / 16, p.y() / 16, z);
            var map = t.is(net.minecraft.world.item.Items.FILLED_MAP) ? MapItem.getSavedData(t, be.getLevel()) : null;
            if (map != null) {
                ps.pushPose(); ps.mulPose(Axis.ZP.rotationDegrees(180)); float k = 10 / 16f / 128; ps.scale(k, k, k); ps.translate(-64, -64, -1); Integer id = MapItem.getMapId(t); if (id != null) mc.gameRenderer.getMapRenderer().render(ps, buf, id, map, true, light); ps.popPose(); pin(ps, buf, s, light, over, 4.2f);
            } else {
                int h = Float.floatToIntBits(p.x() * 31 + p.y()) * 0x45D9F3B; float turn = sticks(t) ? ((h >>> 8 & 15) - 7.5f) * 1.3f : ((h >>> 8 & 15) - 7.5f) * .6f;
                ps.pushPose(); ps.mulPose(Axis.ZP.rotationDegrees(turn)); ps.scale(5 / 16f, 5 / 16f, sticks(t) ? .02f : 5 / 16f * .35f); mc.getItemRenderer().renderStatic(t, ItemDisplayContext.FIXED, light, over, ps, buf, be.getLevel(), i); ps.popPose(); if (!sticks(t)) pin(ps, buf, s, light, over, 2.1f);
            }
            ps.popPose();
        }
        ps.popPose();
    }
    /** A small brass pin near the top edge. Its model stands at (8, 8) and points out from z = 16. */
    private static void pin(PoseStack ps, MultiBufferSource buf, BlockState s, int light, int over, float up) { ps.pushPose(); ps.translate(-.5, up / 16 - .5, -1.02); MachineRenderers.model(ps, buf, PIN, s, light, over); ps.popPose(); }

    /** Looking at a Sticky Note or a letter's worth of writing on a board: what it says, in a box beside the crosshair. */
    public static void read(RenderGuiOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getInstance(); if (e.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type() || mc.screen != null || mc.options.hideGui || mc.level == null || !(mc.hitResult instanceof BlockHitResult h) || !(mc.level.getBlockEntity(h.getBlockPos()) instanceof PinBoardBlock.Entity b)) return;
        BlockState s = b.getBlockState(); if (h.getDirection() != s.getValue(PinBoardBlock.FACING)) return; var n = b.near(PinBoardBlock.at(s, h.getBlockPos(), h.getLocation())); if (n == null) return;
        List<Component> say = new ArrayList<>(); if (n.item().is(Registry.STICKY_NOTE.get())) { String t = Stickers.Note.text(n.item()); if (t.isBlank()) return; for (String x : t.split("\n")) say.add(Component.literal(x)); } else say.add(n.item().getHoverName());
        List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>(); for (Component c : say) lines.addAll(mc.font.split(c, 150)); e.getGuiGraphics().renderTooltip(mc.font, lines, mc.getWindow().getGuiScaledWidth() / 2 + 4, mc.getWindow().getGuiScaledHeight() / 2 + 4);
    }
}
