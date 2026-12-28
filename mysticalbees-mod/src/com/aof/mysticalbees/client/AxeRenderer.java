package com.aof.mysticalbees.client;

import com.aof.mysticalbees.ember.AxeMotion;
import com.aof.mysticalbees.ember.EmberAxe;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * The Ember Greataxe: draws its 3D model, and in third person turns it in the grip during the wind-up and spin so it
 * runs out along the arms (the body animation itself is AxeAnimLayer, through playerAnimator). Also keeps which players
 * are spinning, from the server's EmberSpin message, and works out each player's pose for the frame.
 */
public class AxeRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation MODEL = new ResourceLocation("mysticalbees", "item/ember_axe_model");
    private static final Map<Integer, Long> SPINS = new HashMap<>();   // player id -> game time the spin started
    private static Player drawing;                                   // the player being drawn right now, if any
    /** The grip's height in the model, in pixels: the hand holds the haft here. Matches tools/quality/batch7b/greataxe.py. */
    private static final float GRIP_Y = 2f;
    static final boolean ANIMATED = net.minecraftforge.fml.ModList.get().isLoaded("playeranimator");

    AxeRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }

    public static IClientItemExtensions ext() {
        return new IClientItemExtensions() {
            private AxeRenderer r;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { if (r == null) r = new AxeRenderer(); return r; }
        };
    }

    public static void spinStarted(int entity) {
        var level = Minecraft.getInstance().level;
        if (level != null) SPINS.put(entity, level.getGameTime());
    }

    /** This player's greataxe pose for the frame: the spin if one is running, else the wind-up while held, else none. */
    public static AxeMotion.Pose pose(LivingEntity p, float partial) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        Long start = SPINS.get(p.getId());
        if (start != null) {
            float t = (level.getGameTime() - start) + partial;
            if (t < AxeMotion.SPIN_TICKS && t >= 0) return AxeMotion.spin(t);
            SPINS.remove(p.getId());
        }
        if (p.isUsingItem() && p.getUseItem().getItem() instanceof EmberAxe) return AxeMotion.windup(p.getTicksUsingItem() + partial);
        return null;
    }

    @SubscribeEvent public static void onPre(RenderPlayerEvent.Pre e) { drawing = e.getEntity(); }
    @SubscribeEvent public static void onPost(RenderPlayerEvent.Post e) { drawing = null; }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        ps.pushPose();
        boolean thirdPerson = ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        if (ANIMATED && thirdPerson && drawing != null && drawing.getMainHandItem() == stack) {
            AxeMotion.Pose p = pose(drawing, mc.getFrameTime());
            if (p != null && p.weight > 0) {   // turn the axe in the grip so it runs out along the arms
                ps.translate(0.5, GRIP_Y / 16.0, 0.5);
                ps.mulPose(Axis.XP.rotationDegrees(-90f * p.weight));
                ps.translate(-0.5, -GRIP_Y / 16.0, -0.5);
            }
        }
        mc.getItemRenderer().renderModelLists(mc.getModelManager().getModel(MODEL), stack, light, overlay, ps,
                buf.getBuffer(Sheets.translucentCullBlockSheet()));
        ps.popPose();
    }
}
