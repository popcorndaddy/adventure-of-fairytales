package com.aof.industry.client;

import com.aof.industry.farm.FarmMachineBlockEntity;
import com.aof.industry.farm.RancherBlockEntity;
import com.aof.industry.farm.SprinklerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** What moves on the farm machines: the Harvester's reel, the Tree Feller's blade, the Rancher's shears and the Sprinkler's head. All ease in
 *  when they're driven and run down when they aren't (anim/Flywheel). */
public final class FarmRenderers {
    private FarmRenderers() {}
    private static ResourceLocation id(String s) { return new ResourceLocation("aof_industry", "block/" + s); }
    static final ResourceLocation REEL = id("harvester_reel"), BLADE = id("tree_feller_blade"), SHEARS = id("rancher_shears"), HEAD = id("sprinkler_head");
    static final ResourceLocation[] MODELS = {REEL, BLADE, SHEARS, HEAD};
    /** A part turning about a side-to-side axle at (y, z) pixels. */
    public static final class Reel<T extends FarmMachineBlockEntity> implements BlockEntityRenderer<T> {
        private final ResourceLocation part; private final float y, z;
        public Reel(ResourceLocation part, float y, float z) { this.part = part; this.y = y; this.z = z; }
        @Override public void render(T be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            ps.pushPose(); MachineRenderers.face(ps, be.getBlockState());
            ps.translate(0, y / 16, z / 16); ps.mulPose(Axis.XP.rotationDegrees((float) -be.motion.flywheel.angle(pt))); ps.translate(0, -y / 16, -z / 16);
            MachineRenderers.model(ps, buf, part, be.getBlockState(), light, overlay); ps.popPose();
        }
    }
    /** The shears snip twice and rest, twice and rest: a quick close, a softer open, a small lift with each. */
    public static final class Shears implements BlockEntityRenderer<RancherBlockEntity> {
        public Shears(BlockEntityRendererProvider.Context c) {}
        static double snip(double t) { t = t % 40; if (t >= 20) return 0; t %= 10; double k = t < 3 ? t / 3 : 1 - (t - 3) / 7; k = k * k * (3 - 2 * k); return t < 3 ? k : k * (1 + 0.15 * Math.sin((t - 3) * 1.8)); }
        @Override public void render(RancherBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            double k = snip(be.motion.flywheel.angle(pt) / 9) * be.motion.flywheel.spin();
            ps.pushPose(); MachineRenderers.face(ps, be.getBlockState());
            ps.translate(.5, 7 / 16f + .035 * k, .02 - .03 * k); ps.mulPose(Axis.ZP.rotationDegrees((float) (-14 * k))); ps.scale((float) (1 - .18 * k), 1, 1); ps.translate(-.5, -7 / 16f, 0);
            MachineRenderers.model(ps, buf, SHEARS, be.getBlockState(), light, overlay); ps.popPose();
        }
    }
    public static final class Sprinkler implements BlockEntityRenderer<SprinklerBlockEntity> {
        public Sprinkler(BlockEntityRendererProvider.Context c) {}
        @Override public void render(SprinklerBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            ps.pushPose(); ps.translate(.5, 0, .5); ps.mulPose(Axis.YP.rotationDegrees((float) be.head.angle(pt))); ps.translate(-.5, 0, -.5);
            MachineRenderers.model(ps, buf, HEAD, be.getBlockState(), light, overlay); ps.popPose();
        }
    }
}
