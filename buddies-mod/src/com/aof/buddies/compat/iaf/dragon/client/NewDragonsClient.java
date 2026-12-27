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
        mod.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(NewDragons.DUNE_DRAGON.get(), ctx -> renderer(ctx, 0)));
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
        if (!(d instanceof NewDragon n) || d.isModelDead()) return EnumDragonTextures.getTextureFromDragon(d);
        int stage = Math.max(1, Math.min(5, d.getDragonStage()));
        return new ResourceLocation("aof_buddies", "textures/dragon/" + n.textureFolder() + "/" + d.getVariantName(d.getVariant()) + stage + (d.isSleeping() || d.isBlinking() ? "_sleeping" : "") + ".png");
    }

    public static ResourceLocation eyes(EntityDragonBase d) {
        NewDragon n = (NewDragon) d;
        int stage = Math.max(1, Math.min(5, d.getDragonStage()));
        return new ResourceLocation("aof_buddies", "textures/dragon/" + n.textureFolder() + "/" + d.getVariantName(d.getVariant()) + stage + "_eyes.png");
    }
    private NewDragonsClient() {}
}
