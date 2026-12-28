package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import cy.jdkdigital.productivebees.client.render.entity.model.ProductiveBeeModel;
import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Productive Bees' own bee model with nothing on it but one look-alike's accessories, fixed to the body. Built on its
 * model class, so its wing beat, hover and roll move the accessories exactly as they move the bee.
 */
public class EggModel extends ProductiveBeeModel<ProductiveBee> {
    public static final ModelLayerLocation THOR = layer("thor"), JACK_FROST = layer("jack_frost"), MAY_QUEEN = layer("may_queen"),
            PROMETHEUS = layer("prometheus"), PHOENIX = layer("phoenix"), HEADLESS_HORSEMAN = layer("headless_horseman"),
            LITTLE_WARDEN = layer("little_warden"), SLEEPYHEAD = layer("sleepyhead"), SNOW_QUEEN = layer("snow_queen"),
            MUMMY = layer("mummy"), GREEN_KNIGHT = layer("green_knight"), BANSHEE = layer("banshee"),
            DRAGON = layer("dragon"), ELDER_WYRM = layer("elder_wyrm");

    public EggModel(ModelPart part) {
        super(part);
    }

    private static ModelLayerLocation layer(String egg) {
        return new ModelLayerLocation(new ResourceLocation(MysticalBees.MODID, "egg_" + egg), "main");
    }

    /** Productive Bees' empty bee mesh with these boxes added to the body (EggParts: x, y, z, w, h, d, u, v). */
    public static LayerDefinition create(float[][] boxes) {
        MeshDefinition mesh = ProductiveBeeModel.createMeshDefinition();
        PartDefinition body = mesh.getRoot().getChild(ProductiveBeeModel.BONE).getChild(ProductiveBeeModel.BODY);
        for (int i = 0; i < boxes.length; i++) {
            float[] b = boxes[i];
            body.addOrReplaceChild("egg_" + i, CubeListBuilder.create().texOffs((int) b[6], (int) b[7])
                    .addBox(b[0], b[1], b[2], b[3], b[4], b[5]), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition thor() { return create(EggParts.THOR); }
    public static LayerDefinition jackFrost() { return create(EggParts.JACK_FROST); }
    public static LayerDefinition mayQueen() { return create(EggParts.MAY_QUEEN); }
    public static LayerDefinition prometheus() { return create(EggParts.PROMETHEUS); }
    public static LayerDefinition phoenix() { return create(EggParts.PHOENIX); }
    public static LayerDefinition headlessHorseman() { return create(EggParts.HEADLESS_HORSEMAN); }
    public static LayerDefinition littleWarden() { return create(EggParts.LITTLE_WARDEN); }
    public static LayerDefinition sleepyhead() { return create(EggParts.SLEEPYHEAD); }
    public static LayerDefinition snowQueen() { return create(EggParts.SNOW_QUEEN); }
    public static LayerDefinition mummy() { return create(EggParts.MUMMY); }
    public static LayerDefinition greenKnight() { return create(EggParts.GREEN_KNIGHT); }
    public static LayerDefinition banshee() { return create(EggParts.BANSHEE); }
    public static LayerDefinition dragon() { return create(EggParts.DRAGON); }
    public static LayerDefinition elderWyrm() { return create(EggParts.ELDER_WYRM); }
}
