package com.aof.mysticalbees.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Raised 3D plates that sit on top of the worn Stormforged armour. */
public final class StormAccents {
    public final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg, rightBoot, leftBoot, rightKnee, leftKnee;

    public StormAccents() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        CubeDeformation z = CubeDeformation.NONE;
        r.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5f, -11.0f, -3.5f, 1, 2, 8, z)        // crest fin
                .texOffs(0, 10).addBox(-1.0f, -10.0f, -4.6f, 2, 2, 1, z)       // crest brow
                .texOffs(20, 0).addBox(-5.8f, -11.5f, -1.5f, 1, 7, 2, z)       // right horn, sweeping up past the helm
                .texOffs(20, 0).mirror().addBox(4.8f, -11.5f, -1.5f, 1, 7, 2, z)
                .texOffs(20, 10).addBox(-5.6f, -5.0f, -4.4f, 2, 2, 1, z)       // brow points
                .texOffs(20, 10).mirror().addBox(3.6f, -5.0f, -4.4f, 2, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-2.5f, 2.5f, -3.6f, 5, 1, 1, z)         // core frame top
                .texOffs(0, 14).addBox(-2.5f, 6.5f, -3.6f, 5, 1, 1, z)         // core frame bottom
                .texOffs(0, 16).addBox(-2.5f, 3.5f, -3.6f, 1, 3, 1, z)         // left
                .texOffs(0, 16).addBox(1.5f, 3.5f, -3.6f, 1, 3, 1, z)          // right
                .texOffs(30, 0).addBox(-0.5f, 0.5f, 2.6f, 1, 10, 1, z)         // spine ridge
                .texOffs(36, 12).addBox(-4.6f, 9.0f, -3.2f, 9, 1, 1, z), PartPose.ZERO); // belt lip
        r.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.6f, -3.6f, -3.6f, 6, 2, 7, z)        // pauldron
                .texOffs(26, 20).addBox(-4.1f, -1.6f, -3.1f, 5, 2, 6, z)       // lower plate
                .texOffs(48, 0).addBox(-3.0f, -5.6f, -0.5f, 1, 2, 1, z)        // spike
                .texOffs(48, 0).addBox(-3.0f, -4.6f, -2.5f, 1, 1, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror()
                .texOffs(0, 20).addBox(-1.4f, -3.6f, -3.6f, 6, 2, 7, z)
                .texOffs(26, 20).addBox(-0.9f, -1.6f, -3.1f, 5, 2, 6, z)
                .texOffs(48, 0).addBox(2.0f, -5.6f, -0.5f, 1, 2, 1, z)
                .texOffs(48, 0).addBox(2.0f, -4.6f, -2.5f, 1, 1, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_knee", CubeListBuilder.create().texOffs(52, 0).addBox(-1.5f, 4.0f, -3.4f, 3, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_knee", CubeListBuilder.create().mirror().texOffs(52, 0).addBox(-1.5f, 4.0f, -3.4f, 3, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_boot", CubeListBuilder.create().texOffs(40, 16).addBox(-2.6f, 10.0f, -3.8f, 5, 2, 2, z)
                .texOffs(60, 0).addBox(-0.5f, 7.6f, 2.4f, 1, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_boot", CubeListBuilder.create().mirror().texOffs(40, 16).addBox(-2.4f, 10.0f, -3.8f, 5, 2, 2, z)
                .texOffs(60, 0).addBox(-0.5f, 7.6f, 2.4f, 1, 3, 1, z), PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        head = root.getChild("head"); body = root.getChild("body");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        rightKnee = root.getChild("right_knee"); leftKnee = root.getChild("left_knee");
        rightBoot = root.getChild("right_boot"); leftBoot = root.getChild("left_boot");
        rightLeg = rightKnee; leftLeg = leftKnee;
    }
}
