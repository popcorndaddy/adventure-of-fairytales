package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client only: the spear's throwing pose, the shields' blocking pose, the Wailing Bow's draw, the Storm glow layer, the Thrive Glint particle and the Garden Post charm. */
public final class ClientSetup {
    public static void layers(net.minecraftforge.client.event.EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            net.minecraft.client.renderer.entity.player.PlayerRenderer r = e.getSkin(skin);
            if (r != null) { r.addLayer(new SetGlowLayer(r, e.getEntityModels())); r.addLayer(new DaggerRenderer.Layer(r)); }
        }
    }

    public static void renderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(MysticalBees.GARDEN_POST_BE.get(), GardenPostRenderer::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.species.SpeciesItems.MISTER_BE.get(), MisterRenderer::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.swarm.Swarms.SWARM_BE.get(), SwarmRenderer::new);
        HiveAltarRenderer.register(e);
        ShrineRenderers.register(e);
        for (var type : com.aof.mysticalbees.species.MBEntities.ALL) e.registerEntityRenderer(type.get(), MysticalBeeRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.GHOST_BEE.get(), GhostBeeRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.HONEY_TRAP.get(), SpellRenderers.HoneyTrapRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.POLLEN_WAVE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.STINGER.get(), SpellRenderers.StingerRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.TEMPEST_SPEAR.get(), TempestSpearRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.species.MBEntities.SOUL_WISP.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.still.Still.THROWN_TONIC.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.ember.Ember.BRAZIER_EMBER.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);   // drawn as flame particles
        e.registerEntityRenderer(com.aof.mysticalbees.ember.Ember.FIRE_PATCH.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.ember.Ember.THROWN_FIREBOMB.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.dragon.Dragon.SEEKER_BEE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.frost.Frost.THROWN_CHAKRAM.get(), ChakramRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.frost.Frost.ICE_WALL.get(), IceWallRenderer::new);
        e.registerEntityRenderer(com.aof.mysticalbees.verdant.Verdant.GROVE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);   // drawn as petals
        e.registerBlockEntityRenderer(com.aof.mysticalbees.still.Still.STILL_BE.get(), NectarStillRenderer::new);
        // rework batch 7's working decor
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.TAP_BE.get(), WorkRenderers.Tap::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.POT_BE.get(), WorkRenderers.Pot::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.OBSERVATION_BE.get(), WorkRenderers.Observation::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.RACK_BE.get(), WorkRenderers.Rack::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.KEG_BE.get(), WorkRenderers.Keg::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.SPINNER_BE.get(), WorkRenderers.Spinner::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.CHIME_BE.get(), WorkRenderers.Chime::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.VANE_BE.get(), WorkRenderers.Vane::new);
        e.registerBlockEntityRenderer(com.aof.mysticalbees.decor.work.Work.SCARECROW_BE.get(), WorkRenderers.Scarecrow::new);
    }

    /** The look-alike bees' accessory models (EggModel). */
    /** The Mister's spray arms, drawn turning by MisterRenderer. */
    public static void extraModels(net.minecraftforge.client.event.ModelEvent.RegisterAdditional e) {
        e.register(MisterRenderer.ARMS);
        for (var m : StaffRenderer.MODELS) e.register(m);   // the staffs' body, floating head and icon
        e.register(AxeRenderer.MODEL);                       // the Ember Greataxe's 3D model
        for (var m : WorkRenderers.MODELS) e.register(m);    // batch 7's working decor: the parts that move
    }

    public static void layerDefinitions(net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(EggModel.THOR, EggModel::thor);
        e.registerLayerDefinition(EggModel.JACK_FROST, EggModel::jackFrost);
        e.registerLayerDefinition(EggModel.MAY_QUEEN, EggModel::mayQueen);
        e.registerLayerDefinition(EggModel.PROMETHEUS, EggModel::prometheus);
        e.registerLayerDefinition(EggModel.PHOENIX, EggModel::phoenix);
        e.registerLayerDefinition(EggModel.HEADLESS_HORSEMAN, EggModel::headlessHorseman);
        e.registerLayerDefinition(EggModel.LITTLE_WARDEN, EggModel::littleWarden);
        e.registerLayerDefinition(EggModel.SLEEPYHEAD, EggModel::sleepyhead);
        e.registerLayerDefinition(EggModel.MUMMY, EggModel::mummy);
        e.registerLayerDefinition(EggModel.GREEN_KNIGHT, EggModel::greenKnight);
        e.registerLayerDefinition(EggModel.DRAGON, EggModel::dragon);   // every Dragon Bee's horns and spines
        e.registerLayerDefinition(EggModel.BANSHEE, EggModel::banshee);
        e.registerLayerDefinition(EggModel.ELDER_WYRM, EggModel::elderWyrm);
        e.registerLayerDefinition(EggModel.SNOW_QUEEN, EggModel::snowQueen);
    }

    public static void particles(net.minecraftforge.client.event.RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(MysticalBees.THRIVE_GLINT.get(), ThriveGlintParticle.Provider::new);
        e.registerSpriteSet(MysticalBees.SLEEP_Z.get(), SleepZParticle.Provider::new);
    }

    /** The Meadow Comb is Productive Bees' own comb texture in the Meadow Bee's colours, tinted the way its combs are. */
    public static final int MEADOW_COMB = 0xfbe39a, MEADOW_COMB_FLECKS = 0xd7b8ee;

    public static void itemColors(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) {
        e.register((stack, tint) -> tint == 0 ? MEADOW_COMB : MEADOW_COMB_FLECKS, MysticalBees.MEADOW_COMB.get());
        // layer 0 is the comb, layer 1 its flecks; layer 2 (the Thunder and Glow Combs' animated effect) keeps its own colours
        com.aof.mysticalbees.species.SpeciesItems.COMB_TINTS.forEach((item, c) ->
                e.register((stack, tint) -> tint == 0 ? c[0] : tint == 1 ? c[1] : -1, item.get()));
        // tonics: layer 1 is the liquid, in the tonic's colour, as vanilla tints potions
        e.register((stack, tint) -> {
            var t = com.aof.mysticalbees.still.TonicItem.tonic(stack);
            return tint == 1 && t != null ? t.colour : -1;
        }, com.aof.mysticalbees.still.Still.TONIC.get(), com.aof.mysticalbees.still.Still.SPLASH_TONIC.get());
    }

    public static void init(FMLClientSetupEvent e) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new StormClientEffects());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new StormDashInput());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(AxeRenderer.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ShrineGhost.class);   // the shrine's build outline
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ShrineScreen.class);  // the rituals' shake, flash and darkness
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(EchoSense.class);     // the Echo tonic's cave ping (batch 7)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(DaggerRenderer.class);   // the daggers' second blade and alternating swings   // the greataxe: which player is being drawn
        if (AxeRenderer.ANIMATED) com.aof.mysticalbees.client.compat.AxeAnimLayer.register();   // its body animation, with playerAnimator
        e.enqueueWork(() -> {
            ItemProperties.register(MysticalBees.TEMPEST_SPEAR.get(), new ResourceLocation("throwing"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
            for (var shield : java.util.List.of(MysticalBees.STORMFORGED_SHIELD, MysticalBees.BONE_WARD, com.aof.mysticalbees.ember.Ember.SHIELD, com.aof.mysticalbees.frost.Frost.SHIELD, com.aof.mysticalbees.verdant.Verdant.SHIELD))
                ItemProperties.register(shield.get(), new ResourceLocation("blocking"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
            for (var bow : java.util.List.of(MysticalBees.WAILING_BOW, com.aof.mysticalbees.frost.Frost.LONGBOW)) {
            ItemProperties.register(bow.get(), new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                if (entity == null || entity.getUseItem() != stack) return 0.0f;
                float speed = stack.getItem() instanceof com.blakebr0.mysticalagriculture.item.tool.EssenceBowItem b ? b.getDrawSpeedMulti(stack) : 1.0f;
                return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) * speed / 20.0f;
            });
            ItemProperties.register(bow.get(), new ResourceLocation("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
            }
        });
    }
    private ClientSetup() {}
}
