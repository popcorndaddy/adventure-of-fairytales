package com.aof.industry.client;

import com.aof.industry.rune.SigilMark;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

/** A sigil bound to a chest, Mixing Vat or Reclaimer: its mark glows flat on the face, breathing slowly, like the marks on machines. */
public class SigilMarkRenderer extends EntityRenderer<SigilMark> {
    public SigilMarkRenderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 0; }
    @Override public ResourceLocation getTextureLocation(SigilMark e) { return InventoryMenu.BLOCK_ATLAS; }

    @Override public void render(SigilMark e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        Direction d = e.face();
        ps.pushPose();
        ps.mulPose(d.getRotation()); ps.mulPose(Axis.XP.rotationDegrees(-90));         // the quad lies flat on the face, facing out
        var sprite = RuneRenderers.sprite(new ResourceLocation("aof_industry", "block/sigil_mark_" + e.type().id()));
        double now = e.tickCount + pt;
        RuneRenderers.quad(ps, buf.getBuffer(RenderType.translucent()), sprite, .56f, 1, SigilMarks.alpha(now, e.at(), d.ordinal()));
        ps.popPose();
        super.render(e, yaw, pt, ps, buf, light);
    }
}
