package com.aof.mysticalbees.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Raised bone pieces on the worn Soulforged armour: curled horns and brow gem, spine, pauldrons with spikes, kneecaps,
 *  toe caps and heel spikes. Written from tools/quality/batch5_soulforged/accents.py (its java() output). */
public final class SoulAccents {
    public final ModelPart head, body, rightArm, leftArm, rightKnee, leftKnee, rightBoot, leftBoot;

    public SoulAccents() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        CubeDeformation z = CubeDeformation.NONE;
        r.addOrReplaceChild("head", CubeListBuilder.create().mirror(false).texOffs(0, 0).addBox(-6.8f, -6f, -1f, 2, 2, 2, z).mirror(false).texOffs(48, 0).addBox(-8.3f, -8.5f, -1f, 2, 3, 2, z).mirror(false).texOffs(56, 0).addBox(-8f, -11.2f, -0.5f, 2, 3, 1, z).mirror(false).texOffs(8, 0).addBox(-6.4f, -12.4f, -0.5f, 1, 2, 1, z).mirror(false).texOffs(12, 0).addBox(-5.4f, -12.6f, -0.5f, 1, 1, 1, z).mirror(true).texOffs(0, 0).addBox(4.8f, -6f, -1f, 2, 2, 2, z).mirror(true).texOffs(48, 0).addBox(6.3f, -8.5f, -1f, 2, 3, 2, z).mirror(true).texOffs(56, 0).addBox(6f, -11.2f, -0.5f, 2, 3, 1, z).mirror(true).texOffs(8, 0).addBox(5.4f, -12.4f, -0.5f, 1, 2, 1, z).mirror(true).texOffs(12, 0).addBox(4.4f, -12.6f, -0.5f, 1, 1, 1, z).mirror(false).texOffs(16, 0).addBox(-1f, -6.2f, -4.75f, 2, 1, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("body", CubeListBuilder.create().mirror(false).texOffs(22, 0).addBox(-1f, 1f, 2.4f, 2, 1, 1, z).mirror(false).texOffs(22, 0).addBox(-1f, 3.5f, 2.4f, 2, 1, 1, z).mirror(false).texOffs(22, 0).addBox(-1f, 6f, 2.4f, 2, 1, 1, z).mirror(false).texOffs(22, 0).addBox(-1f, 8.5f, 2.4f, 2, 1, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_arm", CubeListBuilder.create().mirror(false).texOffs(0, 6).addBox(-4.6f, -3.6f, -3.6f, 6, 2, 7, z).mirror(false).texOffs(32, 0).addBox(-3f, -4.9f, -2.5f, 1, 2, 1, z).mirror(false).texOffs(32, 0).addBox(-3f, -5.4f, -0.5f, 1, 2, 1, z).mirror(false).texOffs(32, 0).addBox(-3f, -4.9f, 1.5f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror(true).texOffs(0, 6).addBox(-1.4f, -3.6f, -3.6f, 6, 2, 7, z).mirror(true).texOffs(32, 0).addBox(2f, -4.9f, -2.5f, 1, 2, 1, z).mirror(true).texOffs(32, 0).addBox(2f, -5.4f, -0.5f, 1, 2, 1, z).mirror(true).texOffs(32, 0).addBox(2f, -4.9f, 1.5f, 1, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_knee", CubeListBuilder.create().mirror(false).texOffs(36, 0).addBox(-1.5f, 4f, -3.4f, 3, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_knee", CubeListBuilder.create().mirror(true).texOffs(36, 0).addBox(-1.5f, 4f, -3.4f, 3, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_boot", CubeListBuilder.create().mirror(false).texOffs(26, 8).addBox(-2.6f, 10f, -3.8f, 5, 2, 2, z).mirror(false).texOffs(44, 0).addBox(-0.5f, 7.6f, 2.4f, 1, 3, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_boot", CubeListBuilder.create().mirror(true).texOffs(26, 8).addBox(-2.4f, 10f, -3.8f, 5, 2, 2, z).mirror(true).texOffs(44, 0).addBox(-0.5f, 7.6f, 2.4f, 1, 3, 1, z), PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        head = root.getChild("head"); body = root.getChild("body");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        rightKnee = root.getChild("right_knee"); leftKnee = root.getChild("left_knee");
        rightBoot = root.getChild("right_boot"); leftBoot = root.getChild("left_boot");
    }
}
