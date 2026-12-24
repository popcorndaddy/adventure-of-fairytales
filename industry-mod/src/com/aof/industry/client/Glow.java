package com.aof.industry.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.resources.ResourceLocation;

/**
 * Light that adds to what's behind it, like a beacon's beam or lightning, so glows, beams and trails stand out in daylight too
 * (owner, 24 Dec: "anything that glows should be more noticeable especially in the day time ... more color pop"). Drawn
 * full bright with the block atlas; {@link #SPRITE} is a soft white dot that each caller tints.
 */
final class Glow extends RenderType {
    private Glow(String n, VertexFormat f, VertexFormat.Mode m, int s, boolean c, boolean so, Runnable a, Runnable b) { super(n, f, m, s, c, so, a, b); }
    static final ResourceLocation SPRITE = new ResourceLocation("aof_industry", "block/magic_glow");
    static final int VIOLET = 0xB57CFF, PALE = 0xF2E8FF;
    static final RenderType ADD = create("aof_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
            CompositeState.builder().setShaderState(RENDERTYPE_EYES_SHADER).setTextureState(new TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
}
