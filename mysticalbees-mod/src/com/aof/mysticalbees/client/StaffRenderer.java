package com.aof.mysticalbees.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * The Gravecaller and Stormcaller staffs: the body is a still model; the skull (or orb) floats above the arms and turns
 * slowly with a gentle bob. Gravecaller shows its flat animated icon in the inventory; Stormcaller shows its 3D model there.
 */
public class StaffRenderer extends BlockEntityWithoutLevelRenderer {
    static ResourceLocation m(String n) { return new ResourceLocation("mysticalbees", "item/" + n); }
    public static final ResourceLocation GRAVE_BODY = m("gravecaller_staff_body"), GRAVE_SKULL = m("gravecaller_staff_skull"),
            GRAVE_ICON = m("gravecaller_staff_icon"), STORM_BODY = m("stormcaller_staff_body"), STORM_ORB = m("stormcaller_staff_orb"),
            BRAZIER_BODY = m("brazier_staff_body"), BRAZIER_COAL = m("brazier_staff_orb"),
            GLACIER_BODY = m("glacier_staff_body"), GLACIER_SHARD = m("glacier_staff_orb"),
            ROOT_BODY = m("rootwood_staff_body"), ROOT_BLOSSOM = m("rootwood_staff_orb");
    public static final ResourceLocation[] MODELS = {GRAVE_BODY, GRAVE_SKULL, GRAVE_ICON, STORM_BODY, STORM_ORB, BRAZIER_BODY, BRAZIER_COAL, GLACIER_BODY, GLACIER_SHARD, ROOT_BODY, ROOT_BLOSSOM};

    private final ResourceLocation body, head, icon;
    /** Where the floating head turns, in model pixels. */
    private final float cy;

    StaffRenderer(ResourceLocation body, ResourceLocation head, ResourceLocation icon, float cy) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.body = body; this.head = head; this.icon = icon; this.cy = cy;
    }

    public static IClientItemExtensions gravecaller() { return ext(() -> new StaffRenderer(GRAVE_BODY, GRAVE_SKULL, GRAVE_ICON, 26f)); }
    public static IClientItemExtensions stormcaller() { return ext(() -> new StaffRenderer(STORM_BODY, STORM_ORB, null, 22f)); }
    /** The Brazier Staff: the Stormcaller's body in brass and char, its floating head a glowing coal. */
    public static IClientItemExtensions brazier() { return ext(() -> new StaffRenderer(BRAZIER_BODY, BRAZIER_COAL, null, 22f)); }

    /** The Glacier Staff: the Stormcaller's body in silver and ice, its floating head an ice crystal. */
    public static IClientItemExtensions glacier() { return ext(() -> new StaffRenderer(GLACIER_BODY, GLACIER_SHARD, null, 22f)); }

    /** The Rootwood Staff: living wood branches holding a floating, glowing blossom. */
    public static IClientItemExtensions rootwood() { return ext(() -> new StaffRenderer(ROOT_BODY, ROOT_BLOSSOM, null, 26.3f)); }

    /** Made on first use: the game's renderers don't exist yet when items register. */
    private static IClientItemExtensions ext(java.util.function.Supplier<StaffRenderer> make) {
        return new IClientItemExtensions() {
            private StaffRenderer r;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { if (r == null) r = make.get(); return r; }
        };
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        var items = mc.getItemRenderer();
        if (icon != null && ctx == ItemDisplayContext.GUI) {
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);   // undo the builtin model's centring; the icon applies its own
            items.render(stack, ctx, false, ps, buf, light, overlay, mc.getModelManager().getModel(icon));
            ps.popPose();
            return;
        }
        var vc = buf.getBuffer(Sheets.translucentCullBlockSheet());
        BakedModel b = mc.getModelManager().getModel(body), h = mc.getModelManager().getModel(head);
        items.renderModelLists(b, stack, light, overlay, ps, vc);
        float t = mc.level == null ? 0 : (mc.level.getGameTime() % 72000L) + mc.getFrameTime();
        ps.pushPose();
        ps.translate(0.5, cy / 16.0 + 0.02 * Math.sin(t * 0.1), 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(t * 1.5f));
        ps.translate(-0.5, -cy / 16.0, -0.5);
        items.renderModelLists(h, stack, 0xF000F0, overlay, ps, vc);   // the head glows
        ps.popPose();
    }
}
