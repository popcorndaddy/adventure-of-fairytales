package com.aof.mysticalbees.client;

import com.aof.mysticalbees.frost.FrostRules;
import com.aof.mysticalbees.frost.IceWall;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The ice wall: six blocks of vanilla frosted ice. It pushes up out of the ground over 5 ticks (the ground hides the part still
 *  below it, so the ice is never squashed), then cracks as it ages, as frosted ice does. */
public class IceWallRenderer extends EntityRenderer<IceWall> {
    public IceWallRenderer(EntityRendererProvider.Context ctx) { super(ctx); shadowRadius = 0; }

    @Override public void render(IceWall w, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        float age = w.tickCount + partial;
        BlockState ice = Blocks.FROSTED_ICE.defaultBlockState().setValue(FrostedIceBlock.AGE, FrostRules.wallCracks(w.tickCount));
        var blocks = Minecraft.getInstance().getBlockRenderer();
        float rise = (float) FrostRules.wallRise(age);
        ps.pushPose();
        ps.translate(0, -(1 - rise) * 2, 0);          // pushes up out of the ground
        for (int i = -1; i <= 1; i++)
            for (int y = 0; y < 2; y++) {
                ps.pushPose();
                if (w.alongZ()) ps.translate(-0.5, y, i - 0.5); else ps.translate(i - 0.5, y, -0.5);
                // thinner than a block across, so it sits inside its own box
                if (w.alongZ()) { ps.translate(0.1, 0, 0); ps.scale(0.8f, 1, 1); } else { ps.translate(0, 0, 0.1); ps.scale(1, 1, 0.8f); }
                blocks.renderSingleBlock(ice, ps, buf, light, OverlayTexture.NO_OVERLAY);
                ps.popPose();
            }
        ps.popPose();
        super.render(w, yaw, partial, ps, buf, light);
    }

    @Override public ResourceLocation getTextureLocation(IceWall w) { return TextureAtlas.LOCATION_BLOCKS; }
}
