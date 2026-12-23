package com.aof.industry.client;

import com.aof.industry.tank.TankBlock;
import com.aof.industry.tank.TankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The liquid inside a tank, filling its glass from the bottom; a Wisdom Sigil glows faintly on the lid. Glowing liquids light up. */
public class TankRenderer implements BlockEntityRenderer<TankBlockEntity> {
    public TankRenderer(BlockEntityRendererProvider.Context c) {}
    @Override public void render(TankBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        FluidStack f = be.tank().getFluid();
        float half = (be.getBlockState().getBlock() instanceof TankBlock t ? t.width() : 8) / 32f - 1.2f / 16, lo = .5f - half, hi = .5f + half;
        if (!f.isEmpty() && be.tank().getCapacity() > 0) {
            var ext = IClientFluidTypeExtensions.of(f.getFluid());
            TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(f));
            int tint = ext.getTintColor(f), glow = f.getFluid().getFluidType().getLightLevel(f);
            int lit = glow > 0 ? LightTexture.pack(Math.max(glow, LightTexture.block(light)), LightTexture.sky(light)) : light;
            float fill = Math.min(1f, (float) f.getAmount() / be.tank().getCapacity()), y0 = 1.5f / 16, y1 = y0 + (14.5f / 16 - y0) * Math.max(.02f, fill);
            VertexConsumer vc = buf.getBuffer(RenderType.translucent());
            box(vc, ps, s, lo, y0, lo, hi, y1, hi, tint, lit);
        }
        if (be.wisdom()) RuneRenderers.halo(ps, buf, .5, 1.02, .5, .35f, 70);
    }
    static void box(VertexConsumer vc, PoseStack ps, TextureAtlasSprite s, float x0, float y0, float z0, float x1, float y1, float z1, int tint, int light) {
        Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
        int a = tint >>> 24 == 0 ? 255 : tint >>> 24, r = tint >> 16 & 255, g = tint >> 8 & 255, b = tint & 255;
        float u0 = s.getU(x0 * 16), u1 = s.getU(x1 * 16), vTop = s.getV(16 - y1 * 16), vBot = s.getV(16 - y0 * 16), w0 = s.getV(z0 * 16), w1 = s.getV(z1 * 16);
        float[][][] q = {
                {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}},           // top
                {{x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}, {x1, y0, z0}},           // north
                {{x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}, {x0, y0, z1}},           // south
                {{x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}, {x0, y0, z0}},           // west
                {{x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}, {x1, y0, z1}}};          // east
        float[][] nn = {{0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        for (int k = 0; k < q.length; k++) {
            float[][] uv = k == 0 ? new float[][]{{u0, w0}, {u0, w1}, {u1, w1}, {u1, w0}} : new float[][]{{u0, vBot}, {u0, vTop}, {u1, vTop}, {u1, vBot}};
            for (int i = 0; i < 4; i++) vc.vertex(m, q[k][i][0], q[k][i][1], q[k][i][2]).color(r, g, b, a).uv(uv[i][0], uv[i][1])
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nn[k][0], nn[k][1], nn[k][2]).endVertex();
        }
    }
}
