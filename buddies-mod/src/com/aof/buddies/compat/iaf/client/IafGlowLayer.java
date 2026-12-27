package com.aof.buddies.compat.iaf.client;

import com.aof.buddies.compat.iaf.DragonSkins;
import com.aof.buddies.compat.iaf.IafSkins;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * A rare skin's glow (lava, aurora, meltwater, lightning), drawn full-bright over the dragon. The glow is a loop of
 * frames; every render frame blends the two nearest by the exact time, so the light glides rather than steps
 * (owner, 21:38: "smooth and consistent flow").
 */
public class IafGlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public IafGlowLayer(RenderLayerParent<T, M> parent) { super(parent); }

    @Override public void render(PoseStack ps, MultiBufferSource buf, int light, T e, float limb, float limbAmount, float partial, float age, float head, float pitch) {
        if (!(e instanceof EntityDragonBase d) || d.isModelDead() || e.isInvisible()) return;
        Object model = getParentModel();
        if (model instanceof com.github.alexthe666.citadel.client.model.TabulaModel tm) {       // model extras (owner, 26 Dec)
            DragonExtras.parts(d, tm, ps, buf, light, getTextureLocation(e));
            DragonExtras.sparks(d, tm, ps, buf, partial);
        }
        String folder = DragonExtras.folder(d);
        float br = DragonExtras.breath(d, partial);
        if (br > .01f && ("firedragon".equals(folder) || "lightningdragon".equals(folder))) {        // the throat glows as it breathes
            double tx = ((e.level().getGameTime() % 1_000_000L) + partial) / 4.0;
            int a0 = (int) Math.floor(tx) % 8;
            float ft = (float) (tx - Math.floor(tx));
            draw(ps, buf, new ResourceLocation("aof_buddies", "textures/dragon/extras/" + folder + "_throat_" + a0 + ".png"), br * (1 - ft));
            draw(ps, buf, new ResourceLocation("aof_buddies", "textures/dragon/extras/" + folder + "_throat_" + ((a0 + 1) % 8) + ".png"), br * ft);
        }
        DragonSkins.Skin s = DragonSkins.byId(IafSkins.skin(d));
        if (s == null || s.frames() == 0) return;
        int stage = Math.max(1, Math.min(5, d.getDragonStage()));
        double x = ((e.level().getGameTime() % 1_000_000L) + partial) / s.ticksPerFrame();
        int f = (int) Math.floor(x) % s.frames(), g = (f + 1) % s.frames();
        float t = (float) (x - Math.floor(x));
        draw(ps, buf, s.glow(stage, f), 1 - t);
        draw(ps, buf, s.glow(stage, g), t);
    }
    private void draw(PoseStack ps, MultiBufferSource buf, ResourceLocation tex, float a) {
        if (a < .01f) return;
        getParentModel().renderToBuffer(ps, buf.getBuffer(RenderType.entityTranslucentEmissive(tex)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1, 1, 1, a);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(IEventBus mod) {
        mod.addListener((EntityRenderersEvent.AddLayers e) -> {
            java.util.List<String> ids = new java.util.ArrayList<>(java.util.List.of("fire_dragon", "ice_dragon", "lightning_dragon"));
            for (com.aof.buddies.compat.iaf.dragon.DragonKind k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL) ids.add(k.id + "_dragon");   // ours too
            for (String id : ids) {
                EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation("iceandfire", id));
                Object r = e.getRenderer((EntityType) t);
                if (r instanceof LivingEntityRenderer lr) lr.addLayer(new IafGlowLayer(lr));
            }
        });
    }
}
