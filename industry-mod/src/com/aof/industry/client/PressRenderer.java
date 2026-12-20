package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

/** The press's ram and screw, and what lies on its bed: the shape plate, the metal being worked, the metal still waiting (a
 *  small stack on one side) and the finished parts (on the other). */
public final class PressRenderer implements BlockEntityRenderer<MechanicalPressBlockEntity> {
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/" + s); }
    static final ResourceLocation HEAD = id("mechanical_press_head"), WHEEL = id("mechanical_press_wheel"), INGOT = id("press_ingot"), PLATE = id("press_plate"),
            GEAR_SHAPE = id("press_shape_gear"), WIRE_SHAPE = id("press_shape_wire"), GEAR = id("press_metal_gear"), WIRE = id("press_metal_wire");
    static final ResourceLocation[] MODELS = {HEAD, WHEEL, INGOT, PLATE, GEAR_SHAPE, WIRE_SHAPE, GEAR, WIRE};
    private static final TagKey<Item> PLATES = ItemTags.create(new ResourceLocation("forge", "plates"));
    private static final float PX = 1 / 16f;
    public PressRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public void render(MechanicalPressBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        BlockState st = be.getBlockState(); var mo = be.motion;
        ItemStack shape = be.shape(), metal = be.metal(), done = be.finished();
        boolean gear = shape.is(Registry.GEAR_SHAPE.get()), shaped = !shape.isEmpty(), hit = mo.pressing(pt) && !be.making().isEmpty();
        double drop = mo.ram(pt, shaped ? 3.95 : 4.3);
        if (drop < 0) drop *= 0.3;                                      // the arm is close above: a small lift before it strikes
        float shake = ClientConfig.fullDetail(be.getBlockPos()) ? (float) mo.shake(pt) : 0f;
        ps.pushPose();
        MachineRenderers.face(ps, st);
        ps.translate(shake * PX, 0, 0);
        if (shaped) MachineRenderers.model(ps, buf, gear ? GEAR_SHAPE : WIRE_SHAPE, st, light, overlay);
        // the middle of the bed: the metal under the ram, or the last part while nothing is waiting
        boolean part = hit || metal.isEmpty();
        ItemStack mid = hit ? be.making() : metal.isEmpty() ? done : metal;
        if (!mid.isEmpty()) {
            if (!part) bed(ps, buf, st, mid, shaped ? PX : 0, light, overlay);
            else if (shaped) MachineRenderers.metal(ps, buf, gear ? GEAR : WIRE, st, MetalLook.tint(mid), light, overlay);
            else if (mid.is(PLATES)) MachineRenderers.metal(ps, buf, PLATE, st, MetalLook.tint(mid), light, overlay);
            else flat(be, ps, buf, mid, 8, 5.4, 8, 0.4f, light, overlay);
        }
        for (int i = 0, n = Math.min(3, (metal.getCount() + 6) / 8 + (metal.getCount() > 1 ? 1 : 0)); i < n && metal.getCount() > 1; i++) {        // waiting
            ps.pushPose();
            ps.translate(12.9 * PX, (5 + i * 0.95) * PX, 5.2 * PX); ps.mulPose(Axis.YP.rotationDegrees(90)); ps.scale(0.6f, 0.6f, 0.6f); ps.translate(-8 * PX, -5 * PX, -8 * PX);
            if (metal.is(Tags.Items.INGOTS)) MachineRenderers.metal(ps, buf, INGOT, st, MetalLook.tint(metal), light, overlay);
            ps.popPose();
        }
        if (!metal.isEmpty() && !done.isEmpty()) for (int i = 0; i < Math.min(3, (done.getCount() + 7) / 8); i++) flat(be, ps, buf, done, 3.1, 5.25 + i * 0.4, 3.8 + i * 0.3, 0.22f, light, overlay);       // finished
        ps.pushPose();
        ps.translate(0, -drop * PX, 0);
        MachineRenderers.model(ps, buf, HEAD, st, light, overlay);
        ps.popPose();
        if (be.getLevel() == null || !be.getLevel().getBlockState(be.getBlockPos().above()).is(Registry.HAND_CRANK.get())
                && com.aof.industry.belt.Belts.tiedTo(be.getLevel(), be.getBlockPos(), net.minecraft.core.Direction.UP) == null) {      // a crank or a pulley takes the handwheel's place
            ps.pushPose();                                              // the screw: it turns as the ram goes up and down
            ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees((float) (drop * 55))); ps.translate(-0.5, 0, -0.5);
            MachineRenderers.model(ps, buf, WHEEL, st, light, overlay);
            ps.popPose();
        }
        ps.popPose();
    }
    private static void bed(PoseStack ps, MultiBufferSource buf, BlockState st, ItemStack s, float up, int light, int overlay) {
        ps.pushPose(); ps.translate(0, up, 0);
        if (s.is(Tags.Items.INGOTS)) MachineRenderers.metal(ps, buf, INGOT, st, MetalLook.tint(s), light, overlay);
        else { ps.translate(0.5, 5.4 * PX, 0.5); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.scale(0.4f, 0.4f, 0.4f); Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, light, overlay, ps, buf, null, 0); }
        ps.popPose();
    }
    private static void flat(MechanicalPressBlockEntity be, PoseStack ps, MultiBufferSource buf, ItemStack s, double x, double y, double z, float size, int light, int overlay) {
        ps.pushPose();
        ps.translate(x * PX, y * PX, z * PX); ps.mulPose(Axis.XP.rotationDegrees(90)); ps.scale(size, size, size);
        Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, light, overlay, ps, buf, be.getLevel(), 0);
        ps.popPose();
    }
}
