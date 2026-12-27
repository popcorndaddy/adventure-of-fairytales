package com.aof.industry.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;

/**
 * The render types our block entity renderers draw see-through and glowing parts with. The chunk-layer translucent type isn't
 * meant for them: with shaders on (Oculus, Complementary) it drops the alpha and fights the solid faces under it, so glows
 * flickered on and off and outlines drew solid (owner, 26 Dec). The entity types keep alpha with or without shaders.
 */
public final class Looks {
    private Looks() {}
    /** Glowing runes, orbs, sparks and marks: full bright, see-through where the texture or colour says so. */
    public static final RenderType GLOW = RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS);
    /** Plain see-through parts lit like the world around them (liquid in a tank, build outlines). */
    public static final RenderType SEE_THROUGH = RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);
}
