package com.aof.industry.client;

import com.aof.industry.board.Stickers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** A picture sticker: the thing it shows, flat, on a cream die-cut backing. */
public final class PictureStickerRenderer extends BlockEntityWithoutLevelRenderer {
    static final ResourceLocation BACK = new ResourceLocation("aof_industry", "item/picture_sticker_back");
    private static PictureStickerRenderer one;
    private PictureStickerRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }
    public static IClientItemExtensions extension() { return new IClientItemExtensions() { @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { if (one == null) one = new PictureStickerRenderer(); return one; } }; }
    /** In the item's own box: (0, 0, 0) to (1, 1, 1), the picture in the middle facing both ways. */
    @Override public void renderByItem(ItemStack s, ItemDisplayContext how, PoseStack ps, MultiBufferSource buf, int light, int over) {
        Minecraft mc = Minecraft.getInstance(); MachineRenderers.model(ps, buf, BACK, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), light, OverlayTexture.NO_OVERLAY);
        ItemStack in = Stickers.Picture.shown(s); if (in.isEmpty() || in.is(s.getItem())) return; var m = mc.getItemRenderer().getModel(in, mc.level, null, 0);
        ps.pushPose(); ps.translate(.5, .5, .5 + 1 / 32f + .004); ps.scale(.78f, .78f, .01f); if (m.usesBlockLight()) ps.last().normal().identity().rotateY(-.35f).rotateX(-.35f);
        mc.getItemRenderer().render(in, ItemDisplayContext.GUI, false, ps, buf, light, OverlayTexture.NO_OVERLAY, m); ps.popPose();
    }
}
