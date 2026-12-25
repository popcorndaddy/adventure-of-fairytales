package com.aof.mysticalbees.client;

import com.aof.mysticalbees.swarm.SwarmBlockEntity;
import com.aof.mysticalbees.swarm.SwarmMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

/**
 * The bees on a swarm (the clump itself is the block's model): six bees in the bee model Productive Bees uses, a third
 * of their size, in the species' own texture, moving as the approved preview showed (swarm/SwarmMotion). Each swarm
 * starts its loop at its own point so two swarms never move in step.
 */
public class SwarmRenderer implements BlockEntityRenderer<SwarmBlockEntity> {
    private final ModelPart root, leftWing, rightWing;
    private final Map<String, ResourceLocation> textures = new HashMap<>();

    public SwarmRenderer(BlockEntityRendererProvider.Context ctx) {
        root = ctx.bakeLayer(ModelLayers.BEE);
        ModelPart bone = root.getChild("bone");
        leftWing = bone.getChild("left_wing");
        rightWing = bone.getChild("right_wing");
    }

    ResourceLocation texture(String species) {
        return textures.computeIfAbsent(species, s -> {
            String path = s.substring(s.indexOf(':') + 1).replace("_bee", "");
            return new ResourceLocation("mysticalbees", "textures/entity/bee/" + path + "/bee.png");
        });
    }

    @Override
    public void render(SwarmBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel();
        if (level == null) return;
        double phase = Math.floorMod(be.getBlockPos().asLong() * 31L, (long) SwarmMotion.T);
        double ticks = level.getGameTime() + partial;
        double f = ticks / SwarmMotion.TICKS_PER_FRAME + phase;
        var vc = buf.getBuffer(RenderType.entityCutoutNoCull(texture(be.species())));
        SwarmMotion.Pose[] bees = SwarmMotion.bees(f);
        for (int i = 0; i < bees.length; i++) {
            SwarmMotion.Pose b = bees[i];
            float up = switch (b.wings()) {
                case REST -> 8F;
                case FLICK -> 35F;
                case BUZZ -> (float) (18 + 27 * Math.sin(ticks * 2.1 + i));   // a quick beat, as vanilla's flying bees
            };
            rightWing.zRot = (float) Math.toRadians(up);
            leftWing.zRot = -rightWing.zRot;
            double[] r = b.r();
            Matrix3f m = new Matrix3f((float) r[0], (float) r[3], (float) r[6], (float) r[1], (float) r[4], (float) r[7],
                    (float) r[2], (float) r[5], (float) r[8]);   // joml takes columns
            ps.pushPose();
            ps.translate(0.5 + b.x() / 16, b.y() / 16, 0.5 + b.z() / 16);
            ps.mulPose(new Quaternionf().setFromNormalized(m));
            float s = (float) SwarmMotion.SCALE;
            ps.scale(s, s, s);
            ps.translate(0, -5.5 / 16, 0);   // the bee's body centre is 5.5 pixels above its feet
            ps.scale(-1, -1, 1);             // entity models are drawn upside down and mirrored, as LivingEntityRenderer does
            ps.translate(0, -1.501, 0);
            root.render(ps, vc, light, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
    }
}
