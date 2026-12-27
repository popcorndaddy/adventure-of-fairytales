package com.aof.buddies.rift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * The Rift Blade's look (owner, 26 Dec 20:53: "a mystical magic galaxy rift blade"): the face of the blade is a window
 * onto the End gateway's moving starfield, the same sky as inside the rift, framed by the blade's edges, guard and grip,
 * with the glowing tear drawn over it. Works in the hand, on the ground, in frames and in the inventory.
 */
public class RiftBladeRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation FRAME = new ResourceLocation("aof_buddies", "item/rift_blade_inner"),
            VOID = new ResourceLocation("aof_buddies", "item/rift_blade_void"),
            ICON = new ResourceLocation("aof_buddies", "item/rift_blade_icon");
    private static final RandomSource R = RandomSource.create();

    public RiftBladeRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        if (ctx == ItemDisplayContext.GUI) {                // inventory slots show the hand-drawn icon, like any vanilla item
            BakedModel icon = mc.getModelManager().getModel(ICON);
            for (RenderType rt : icon.getRenderTypes(stack, true))
                mc.getItemRenderer().renderModelLists(icon, stack, light, overlay, ps, ItemRenderer.getFoilBufferDirect(buf, rt, true, stack.hasFoil()));
            return;
        }
        BakedModel voidModel = mc.getModelManager().getModel(VOID), frame = mc.getModelManager().getModel(FRAME);
        // the starfield first, so the frame and the tear draw over it: our own scrolling nebula and stars, solid and
        // full-bright (the End gateway shader drew wrongly in the inventory and under shader packs, owner's test 27 Dec)
        Matrix4f m = ps.last().pose();
        float t = net.minecraft.Util.getMillis() / 50f;
        for (Direction d : new Direction[]{null, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN})
            for (BakedQuad q : voidModel.getQuads(null, d, R)) {
                int[] v = q.getVertices(); int stride = v.length / 4;
                float[][] pts = new float[4][3], st = new float[4][2];
                for (int i = 0; i < 4; i++) {
                    pts[i][0] = Float.intBitsToFloat(v[i * stride]); pts[i][1] = Float.intBitsToFloat(v[i * stride + 1]); pts[i][2] = Float.intBitsToFloat(v[i * stride + 2]);
                    st[i][0] = pts[i][0] * 2.4f; st[i][1] = pts[i][1] * 2.4f;
                }
                RiftSky.quad(buf, m, ps.last().normal(), pts, st, t, 1f);
            }
        ItemRenderer ir = mc.getItemRenderer();
        for (RenderType rt : frame.getRenderTypes(stack, true)) {
            VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buf, rt, true, stack.hasFoil());
            ir.renderModelLists(frame, stack, light, overlay, ps, vc);
        }
    }
}
