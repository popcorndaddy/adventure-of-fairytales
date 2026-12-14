package com.aof.industry.client;

import com.aof.industry.crate.ChannelStore;
import com.aof.industry.crate.SortingCrateBlock;
import com.aof.industry.crate.SortingCrateBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import org.joml.Matrix4f;

/**
 * The crate's lid and front latch (anim/LidMotion, anim/LatchMotion), and the two channel gems on a tuned Moonsilver crate's lid, in the fork's colours. They sit in the gem sockets drawn in the
 * lid texture: pixels (11-12, 3-4) for the first colour and (3-4, 10-11) for the second, turned with the crate's facing.
 */
public final class CrateGemRenderer implements BlockEntityRenderer<SortingCrateBlockEntity> {
    private static final ResourceLocation WHITE = new ResourceLocation("aof_industry", "textures/misc/white.png");
    public CrateGemRenderer(BlockEntityRendererProvider.Context c) {}

    /** The lid model for each crate block: "<block>_lid". */
    public static ResourceLocation lidModel(ResourceLocation block) {
        return new ResourceLocation(block.getNamespace(), "block/" + block.getPath() + "_lid");
    }
    /** The front latch for each crate block: "<block>_latch", hung from the lid's front edge. */
    public static ResourceLocation latchModel(ResourceLocation block) {
        return new ResourceLocation(block.getNamespace(), "block/" + block.getPath() + "_latch");
    }

    @Override public void render(SortingCrateBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        // the lid, latch and gems sit on top: light them from the block above, not from inside the (dark) crate block
        if (be.getLevel() != null) light = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        var state = be.getBlockState();
        Direction f = state.getValue(SortingCrateBlock.FACING);
        float angle = switch (f) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        ps.pushPose();
        ps.translate(0.5, 0, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-angle));
        ps.translate(-0.5, 0, -0.5);
        // the lid hinges on its back top edge and lifts at the front when items arrive
        float lid = (float) be.lidAngle(pt);
        ps.translate(0, 13 / 16.0, 1);
        ps.mulPose(Axis.XP.rotationDegrees(lid));
        ps.translate(0, -13 / 16.0, -1);
        var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock());
        net.minecraft.client.resources.model.BakedModel m = net.minecraft.client.Minecraft.getInstance().getModelManager().getModel(lidModel(id));
        net.minecraft.client.Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ps.last(),
                buf.getBuffer(RenderType.cutout()), state, m, 1f, 1f, 1f, light, overlay,
                net.minecraftforge.client.model.data.ModelData.EMPTY, RenderType.cutout());
        // the latch rides on the lid and swings out from its top edge (its top, the lid's front edge)
        ps.pushPose();
        ps.translate(0, 16 / 16.0, 0);
        ps.mulPose(Axis.XP.rotationDegrees((float) be.latchAngle(pt)));
        ps.translate(0, -16 / 16.0, 0);
        net.minecraft.client.resources.model.BakedModel latch = net.minecraft.client.Minecraft.getInstance().getModelManager().getModel(latchModel(id));
        net.minecraft.client.Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ps.last(),
                buf.getBuffer(RenderType.cutout()), state, latch, 1f, 1f, 1f, light, overlay,
                net.minecraftforge.client.model.data.ModelData.EMPTY, RenderType.cutout());
        ps.popPose();
        ChannelStore.Key ch = be.channel();
        if (ch != null) {
            VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(WHITE));
            gem(vc, ps.last().pose(), 11, 3, ch.a(), light);
            gem(vc, ps.last().pose(), 3, 10, ch.b(), light);
        }
        ps.popPose();
    }

    /** A 2x2-pixel gem: a light top-left pixel, the dye colour, and a darker bottom-right pixel. */
    private static void gem(VertexConsumer vc, Matrix4f m, int u, int v, DyeColor dye, int light) {
        float[] c = dye.getTextureDiffuseColors();
        float[][] shade = {{1.25f, 1f}, {1f, 0.7f}};
        for (int dy = 0; dy < 2; dy++) for (int dx = 0; dx < 2; dx++)
            quad(vc, m, (u + dx) / 16f, (v + dy) / 16f, c, shade[dy][dx], light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x, float z, float[] c, float k, int light) {
        float s = 1 / 16f, y = 1.0015f;
        float r = Math.min(1, c[0] * k), g = Math.min(1, c[1] * k), b = Math.min(1, c[2] * k);
        vc.vertex(m, x, y, z).color(r, g, b, 1).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x, y, z + s).color(r, g, b, 1).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x + s, y, z + s).color(r, g, b, 1).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x + s, y, z).color(r, g, b, 1).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }
}
