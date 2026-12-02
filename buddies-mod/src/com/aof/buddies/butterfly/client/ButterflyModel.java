package com.aof.buddies.butterfly.client;

import com.aof.buddies.butterfly.ButterflyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** A body and two flat wings that beat. */
public class ButterflyModel extends EntityModel<ButterflyEntity> {
    private final ModelPart body, left, right;
    public ButterflyModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        body = root.getChild("body"); left = root.getChild("left_wing"); right = root.getChild("right_wing");
    }
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition(); PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-.5f, -.5f, -3f, 1, 1, 6), PartPose.offset(0, 22, 0));
        p.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 8).addBox(0, 0, -4f, 8, 0, 9), PartPose.offset(.5f, 22, 0));
        p.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 17).addBox(-8, 0, -4f, 8, 0, 9), PartPose.offset(-.5f, 22, 0));
        return LayerDefinition.create(mesh, 32, 32);
    }
    @Override
    public void setupAnim(ButterflyEntity e, float limb, float limbAmt, float age, float yaw, float pitch) {
        float flap = Mth.cos(age * 1.1f) * 1.05f - .2f;
        left.zRot = -flap; right.zRot = flap;
        body.xRot = -.15f;
    }
    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        body.render(pose, vc, light, overlay, r, g, b, a); left.render(pose, vc, light, overlay, r, g, b, a); right.render(pose, vc, light, overlay, r, g, b, a);
    }
}
