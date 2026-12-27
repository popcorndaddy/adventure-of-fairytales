package com.aof.buddies.compat.iaf.dragon.client;

import com.aof.buddies.compat.iaf.dragon.NewDragon;
import com.aof.buddies.compat.iaf.dragon.NewDragons;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.client.IafClientSetup;
import com.github.alexthe666.iceandfire.client.render.entity.RenderDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.enums.EnumDragonTextures;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Our dragons drawn by Ice and Fire's own dragon renderer on the body they borrow, with our textures. */
public final class NewDragonsClient {
    public static void init(IEventBus mod) {
        mod.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            for (var k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL) {
                int body = k.body.iafInt();
                e.registerEntityRenderer(NewDragons.entity(k), ctx -> renderer(ctx, body));
            }
            e.registerEntityRenderer(NewDragons.EGG.get(), EggRenderer::new);
        });
        // the summoning crystal glows once a dragon is bound to it, as Ice and Fire's own crystals do
        mod.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            for (var k : com.aof.buddies.compat.iaf.dragon.DragonKind.ALL)
                net.minecraft.client.renderer.item.ItemProperties.register(com.aof.buddies.compat.iaf.dragon.DragonItems.of(k).crystal.get(),
                        new ResourceLocation("has_dragon"), (stack, level, holder, seed) -> com.github.alexthe666.iceandfire.item.ItemSummoningCrystal.hasDragon(stack) ? 1 : 0);
        }));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(NewDragonsClient::sandFog);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(NewDragonsClient::sandFogColour);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOW, NewDragonsClient::mountCamera);
    }

    /** Mounting a dragon starts on a farther, more cinematic riding camera (owner, 27 Dec); runs after Ice and Fire's own
     *  choice (view 2) and only for the rider's own dragon, like Ice and Fire's. */
    static void mountCamera(net.minecraftforge.event.entity.EntityMountEvent e) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (!e.isMounting() || !e.getLevel().isClientSide() || e.getEntityMounting() != mc.player) return;
        if (e.getEntityBeingMounted() instanceof EntityDragonBase d && d.isTame() && d.isOwnedBy(mc.player))
            com.github.alexthe666.iceandfire.IceAndFire.PROXY.setDragon3rdPersonView(com.aof.buddies.compat.iaf.IafConfig.ridingCameraView());
    }

    /** How strongly Sand-Blind shows: fades in over half a second and out over its last second. */
    static float sand(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof net.minecraft.world.entity.LivingEntity l)) return 0;
        var fx = l.getEffect(NewDragons.SAND_BLIND.get());
        if (fx == null) return 0;
        return Math.min(1, Math.min(fx.getDuration() / 20f, 1));
    }
    /** Sand in the eyes: the view closes in to sandBlindView blocks in a sandy haze (a quarter of Blindness, owner 27 Dec). */
    static void sandFog(net.minecraftforge.client.event.ViewportEvent.RenderFog e) {
        float k = sand(e.getCamera().getEntity());
        if (k <= 0) return;
        float far = (float) com.aof.buddies.compat.iaf.IafConfig.sandBlindView();
        float f = net.minecraft.util.Mth.lerp(k, e.getFarPlaneDistance(), Math.min(e.getFarPlaneDistance(), far));
        e.setFarPlaneDistance(f);
        e.setNearPlaneDistance(Math.min(e.getNearPlaneDistance(), f * .15f));
        e.setCanceled(true);
    }
    static void sandFogColour(net.minecraftforge.client.event.ViewportEvent.ComputeFogColor e) {
        float k = sand(e.getCamera().getEntity()) * .55f;
        if (k <= 0) return;
        e.setRed(net.minecraft.util.Mth.lerp(k, e.getRed(), .84f)); e.setGreen(net.minecraft.util.Mth.lerp(k, e.getGreen(), .72f)); e.setBlue(net.minecraft.util.Mth.lerp(k, e.getBlue(), .5f));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static RenderDragonBase renderer(EntityRendererProvider.Context ctx, int body) {
        TabulaModel model = body == 1 ? IafClientSetup.ICE_DRAGON_BASE_MODEL : body == 2 ? IafClientSetup.LIGHTNING_DRAGON_BASE_MODEL : IafClientSetup.FIRE_DRAGON_BASE_MODEL;
        return new RenderDragonBase(ctx, (AdvancedEntityModel) model, body) {
            @Override
            public ResourceLocation getTextureLocation(EntityDragonBase d) { return body(d); }
        };
    }

    /** Body texture: ours by colour, stage and sleep; a dead dragon's bones are Ice and Fire's skeleton of the same body. */
    public static ResourceLocation body(EntityDragonBase d) {
        if (!(d instanceof NewDragon n)) return EnumDragonTextures.getTextureFromDragon(d);
        int stage = Math.max(1, Math.min(5, d.getDragonStage()));
        if (d.isModelDead()) {
            // as Ice and Fire does: a fresh corpse keeps its colour with its eyes shut; once decayed, the bones of its body
            if (d.getDeathStage() >= d.getAgeInDays() / 5 / 2) {
                String[] body = {"fire", "ice", "lightning"}; String b = body[Math.max(0, Math.min(2, n.body()))];
                return new ResourceLocation("iceandfire", "textures/models/" + b + "dragon/" + b + "_skeleton_" + stage + ".png");
            }
            return new ResourceLocation("aof_buddies", "textures/dragon/" + n.textureFolder() + "/" + d.getVariantName(d.getVariant()) + stage + "_sleeping.png");
        }
        com.aof.buddies.compat.iaf.DragonSkins.Skin skin = com.aof.buddies.compat.iaf.DragonSkins.byId(com.aof.buddies.compat.iaf.IafSkins.skin(d));
        if (skin != null) return skin.body(stage, d.isSleeping() || d.isBlinking());      // a rare skin
        return new ResourceLocation("aof_buddies", "textures/dragon/" + n.textureFolder() + "/" + d.getVariantName(d.getVariant()) + stage + (d.isSleeping() || d.isBlinking() ? "_sleeping" : "") + ".png");
    }

    public static ResourceLocation eyes(EntityDragonBase d) {
        NewDragon n = (NewDragon) d;
        int stage = Math.max(1, Math.min(5, d.getDragonStage()));
        com.aof.buddies.compat.iaf.DragonSkins.Skin skin = com.aof.buddies.compat.iaf.DragonSkins.byId(com.aof.buddies.compat.iaf.IafSkins.skin(d));
        if (skin != null) return skin.eyes(stage);
        return new ResourceLocation("aof_buddies", "textures/dragon/" + n.textureFolder() + "/" + d.getVariantName(d.getVariant()) + stage + "_eyes.png");
    }
    /** Our eggs: Ice and Fire's egg model and renderer, with our colours. */
    static final class EggRenderer extends com.github.alexthe666.iceandfire.client.render.entity.RenderDragonEgg {
        EggRenderer(EntityRendererProvider.Context c) { super(c); }
        @Override public ResourceLocation getTextureLocation(com.github.alexthe666.iceandfire.entity.EntityDragonEgg e) {
            if (e instanceof com.aof.buddies.compat.iaf.dragon.EntityNewDragonEgg n)
                return new ResourceLocation("iceandfire", "textures/models/" + n.kind().folder() + "/egg_" + n.kind().colours.get(n.colour()) + ".png");
            return super.getTextureLocation(e);
        }
    }
    private NewDragonsClient() {}
}
