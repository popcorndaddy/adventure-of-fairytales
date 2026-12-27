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
import org.joml.Vector4f;

/**
 * The Rift Blade's look (owner, 26 Dec 20:53: "a mystical magic galaxy rift blade"): the face of the blade is a window
 * onto the End gateway's moving starfield, the same sky as inside the rift, framed by the blade's edges, guard and grip,
 * with the glowing tear drawn over it. Works in the hand, on the ground, in frames and in the inventory.
 */
public class RiftBladeRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation FRAME = new ResourceLocation("aof_buddies", "item/rift_blade_inner"),
            VOID = new ResourceLocation("aof_buddies", "item/rift_blade_void");
    private static final RandomSource R = RandomSource.create();

    public RiftBladeRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel voidModel = mc.getModelManager().getModel(VOID), frame = mc.getModelManager().getModel(FRAME);
        // the starfield first, so the frame and the tear draw over it
        VertexConsumer stars = buf.getBuffer(RenderType.endGateway());
        Matrix4f m = ps.last().pose();
        Vector4f p = new Vector4f();
        for (Direction d : new Direction[]{null, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN})
            for (BakedQuad q : voidModel.getQuads(null, d, R)) {
                int[] v = q.getVertices(); int stride = v.length / 4;
                for (int i = 0; i < 4; i++) {
                    p.set(Float.intBitsToFloat(v[i * stride]), Float.intBitsToFloat(v[i * stride + 1]), Float.intBitsToFloat(v[i * stride + 2]), 1).mul(m);
                    stars.vertex(p.x(), p.y(), p.z()).endVertex();
                }
            }
        ItemRenderer ir = mc.getItemRenderer();
        for (RenderType rt : frame.getRenderTypes(stack, true)) {
            VertexConsumer vc = ItemRenderer.getFoilBufferDirect(buf, rt, true, stack.hasFoil());
            ir.renderModelLists(frame, stack, light, overlay, ps, vc);
        }
    }
}
