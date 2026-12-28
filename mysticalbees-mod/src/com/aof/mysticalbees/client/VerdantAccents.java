package com.aof.mysticalbees.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Raised pieces on the worn Verdantforged armour: vine-wound horns with green tips, a brow blossom, chest brooch, leaf pauldrons,
 *  vine wraps, moss kneepads, moss boot cuffs and root toe caps. Written from tools/quality/batch7d/verdant_accents.py. */
public final class VerdantAccents {
    public final ModelPart head, body, rightArm, leftArm, rightKnee, leftKnee, rightBoot, leftBoot;

    public VerdantAccents() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        CubeDeformation z = CubeDeformation.NONE;
        r.addOrReplaceChild("head", CubeListBuilder.create().mirror(false).texOffs(12, 0).addBox(-0.5f, -9.4f, -5.2f, 1, 1, 1, z).mirror(false).texOffs(0, 0).addBox(-6.8f, -6f, -1f, 2, 2, 2, z).mirror(false).texOffs(16, 0).addBox(-7.6f, -8.8f, -1f, 2, 3, 2, z).mirror(false).texOffs(24, 24).addBox(-7f, -10.6f, -0.5f, 2, 2, 1, z).mirror(false).texOffs(32, 24).addBox(-6.2f, -12f, -0.5f, 1, 2, 1, z).mirror(false).texOffs(48, 24).addBox(-6.8f, -6.4f, -1f, 2, 1, 2, new CubeDeformation(0.25f)).mirror(false).texOffs(48, 24).addBox(-7.6f, -8.6f, -1f, 2, 1, 2, new CubeDeformation(0.25f)).mirror(false).texOffs(40, 24).addBox(-8.6f, -8.8f, -1.5f, 1, 1, 2, z).mirror(true).texOffs(0, 0).addBox(4.8f, -6f, -1f, 2, 2, 2, z).mirror(true).texOffs(16, 0).addBox(5.6f, -8.8f, -1f, 2, 3, 2, z).mirror(true).texOffs(24, 24).addBox(5f, -10.6f, -0.5f, 2, 2, 1, z).mirror(true).texOffs(32, 24).addBox(5.2f, -12f, -0.5f, 1, 2, 1, z).mirror(true).texOffs(48, 24).addBox(4.8f, -6.4f, -1f, 2, 1, 2, new CubeDeformation(0.25f)).mirror(true).texOffs(48, 24).addBox(5.6f, -8.6f, -1f, 2, 1, 2, new CubeDeformation(0.25f)).mirror(true).texOffs(40, 24).addBox(7.6f, -8.8f, -1.5f, 1, 1, 2, z), PartPose.ZERO);
        r.addOrReplaceChild("body", CubeListBuilder.create().mirror(false).texOffs(28, 0).addBox(-2.5f, 2f, -3.9f, 5, 5, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_arm", CubeListBuilder.create().mirror(false).texOffs(0, 6).addBox(-4.6f, -3.6f, -3.6f, 6, 2, 7, z).mirror(false).texOffs(40, 0).addBox(-4.9f, -4.4f, -3.1f, 5, 1, 6, z).mirror(false).texOffs(0, 24).addBox(-4.4f, 5f, -3f, 6, 1, 6, z), PartPose.ZERO);
        r.addOrReplaceChild("left_arm", CubeListBuilder.create().mirror(true).texOffs(0, 6).addBox(-1.4f, -3.6f, -3.6f, 6, 2, 7, z).mirror(true).texOffs(40, 0).addBox(-0.1f, -4.4f, -3.1f, 5, 1, 6, z).mirror(true).texOffs(0, 24).addBox(-1.6f, 5f, -3f, 6, 1, 6, z), PartPose.ZERO);
        r.addOrReplaceChild("right_knee", CubeListBuilder.create().mirror(false).texOffs(56, 0).addBox(-1.5f, 4.2f, -3.4f, 3, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("left_knee", CubeListBuilder.create().mirror(true).texOffs(56, 0).addBox(-1.5f, 4.2f, -3.4f, 3, 2, 1, z), PartPose.ZERO);
        r.addOrReplaceChild("right_boot", CubeListBuilder.create().mirror(false).texOffs(26, 16).addBox(-3.5f, 7.6f, -3.5f, 7, 1, 7, z).mirror(false).texOffs(0, 16).addBox(-2.6f, 10f, -3.8f, 5, 2, 2, z), PartPose.ZERO);
        r.addOrReplaceChild("left_boot", CubeListBuilder.create().mirror(true).texOffs(26, 16).addBox(-3.5f, 7.6f, -3.5f, 7, 1, 7, z).mirror(true).texOffs(0, 16).addBox(-2.4f, 10f, -3.8f, 5, 2, 2, z), PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        head = root.getChild("head"); body = root.getChild("body");
        rightArm = root.getChild("right_arm"); leftArm = root.getChild("left_arm");
        rightKnee = root.getChild("right_knee"); leftKnee = root.getChild("left_knee");
        rightBoot = root.getChild("right_boot"); leftBoot = root.getChild("left_boot");
    }
}
