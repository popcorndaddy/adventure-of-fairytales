package com.aof.mysticalbees.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Raised ice pieces on the worn Frostforged armour: icicle crown and brow band, chest snowflake and back icicles, shoulder
 *  shards, kneecaps, fur boot cuffs and toe caps. Written from tools/quality/batch7c/frost_accents.py (its java() output). */
public final class FrostAccents {
    public final ModelPart head, body, rightArm, leftArm, rightKnee, leftKnee, rightBoot, leftBoot;

    public FrostAccents() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        CubeDeformation z = CubeDeformation.NONE;
        r.addOrReplaceChild("head", CubeListBuilder.create().mirror(false).texOffs(8, 0).addBox(-4.5f, -9.4f, -5.1f, 9, 1, 1, z).mirror(false).texOffs(0, 0).addBox(-0.5f, -12.4f, -5f, 1, 3, 1, z).mirror(false).texOffs(4, 0).addBox(-2.6f, -11.4f, -5f, 1, 2, 1, z).mirror(false).texOffs(0, 0).addBox(-4.6f, -12f, -4.4f, 1, 3, 1, z).mirror(false).texOffs(4, 0).addBox(-5.4f, -10.6f, -1.5f, 1, 2, 1, z).mirror(true).texOffs(4, 0).addBox(1.6f, -11.4f, -5f, 1, 2, 1, z).mirror(true).texOffs(0, 0).addBox(3.6f, -12f, -4.4f, 1, 3, 1, z).mirror(true).texOffs(4, 0).addBox(4.4f, -10.6f, -1.5f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("body", CubeListBuilder.create().mirror(false).texOffs(28, 0).addBox(-2.5f, 2f, -3.9f, 5, 5, 1, z).mirror(false).texOffs(4, 0).addBox(-0.5f, 2f, 2.6f, 1, 2, 1, z).mirror(false).texOffs(4, 0).addBox(-0.5f, 5f, 2.6f, 1, 2, 1, z).mirror(false).texOffs(4, 0).addBox(-0.5f, 8f, 2.6f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_arm", CubeListBuilder.create().mirror(false).texOffs(0, 6).addBox(-4.6f, -3.6f, -3.6f, 6, 2, 7, z).mirror(false).texOffs(40, 0).addBox(-3.4f, -7.4f, -0.5f, 1, 4, 1, z).mirror(false).texOffs(0, 0).addBox(-3.4f, -6.4f, -2.6f, 1, 3, 1, z).mirror(false).texOffs(4, 0).addBox(-3.4f, -5.4f, 1.6f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror(true).texOffs(0, 6).addBox(-1.4f, -3.6f, -3.6f, 6, 2, 7, z).mirror(true).texOffs(40, 0).addBox(2.4f, -7.4f, -0.5f, 1, 4, 1, z).mirror(true).texOffs(0, 0).addBox(2.4f, -6.4f, -2.6f, 1, 3, 1, z).mirror(true).texOffs(4, 0).addBox(2.4f, -5.4f, 1.6f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_knee", CubeListBuilder.create().mirror(false).texOffs(44, 0).addBox(-1.5f, 4.2f, -3.4f, 3, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_knee", CubeListBuilder.create().mirror(true).texOffs(44, 0).addBox(-1.5f, 4.2f, -3.4f, 3, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_boot", CubeListBuilder.create().mirror(false).texOffs(26, 6).addBox(-3.5f, 7.2f, -3.5f, 7, 2, 7, z).mirror(false).texOffs(0, 16).addBox(-2.6f, 10f, -3.8f, 5, 2, 2, z), PartPose.ZERO);
        r.addOrReplaceChild("left_boot", CubeListBuilder.create().mirror(true).texOffs(26, 6).addBox(-3.5f, 7.2f, -3.5f, 7, 2, 7, z).mirror(true).texOffs(0, 16).addBox(-2.4f, 10f, -3.8f, 5, 2, 2, z), PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        head = root.getChild("head"); body = root.getChild("body");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        rightKnee = root.getChild("right_knee"); leftKnee = root.getChild("left_knee");
        rightBoot = root.getChild("right_boot"); leftBoot = root.getChild("left_boot");
    }
}
