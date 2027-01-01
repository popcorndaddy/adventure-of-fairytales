package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import com.aof.industry.gear.BuildersWandItem;
import com.aof.industry.gear.GrappleGunItem;
import com.aof.industry.gear.ToolBeltItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/** The gear on the client: the belt's key and wheel, the wand's outline and its sneak-scroll, and the loaded look of a Grapple Gun. */
public final class GearClient {
    private GearClient() {}
    public static final KeyMapping BELT = new KeyMapping("key.aof_industry.tool_belt", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.aof_industry");
    public static void keys(RegisterKeyMappingsEvent e) { e.register(BELT); }
    public static void looks() {
        ItemProperties.register(Registry.MUSIC_BOX.get(), new ResourceLocation("aof_industry", "loaded"), (s, w, who, seed) -> com.aof.industry.music.MusicBoxItem.cylinder(s).isEmpty() ? 0 : 1);
        ItemProperties.register(Registry.STICKY_NOTE.get(), new ResourceLocation("aof_industry", "dyed"), (s, w, who, seed) -> s.getTag() != null && s.getTag().contains("Color") ? 1 : 0);
        ItemProperties.register(Registry.STICKER.get(), new ResourceLocation("aof_industry", "shape"), (s, w, who, seed) -> com.aof.industry.board.Stickers.Shape.shape(s) / 8f);
        for (var l : Registry.SKY_LANTERNS) ItemProperties.register(l.get().asItem(), new ResourceLocation("aof_industry", "color"), (t, w, who, seed) -> com.aof.industry.decor.Pieces.LanternItem.colour(t).getId() / 16f);
        for (var g : new net.minecraft.world.item.Item[]{Registry.GRAPPLE_GUN.get(), Registry.VOID_GRAPPLE_GUN.get()})
            ItemProperties.register(g, new ResourceLocation("aof_industry", "loaded"), (s, l, who, seed) -> !(who instanceof Player p) || !GrappleGunItem.rope(p).isEmpty() && GrappleGunItem.out(p) == null ? 1 : 0);
    }
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (BELT.consumeClick()) if (mc.player != null && mc.screen == null) {
            if (ToolBeltItem.of(mc.player).isEmpty()) mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("item.aof_industry.tool_belt.none"), true);
            else mc.setScreen(new ToolWheelScreen());
        }
    }
    public static void scroll(InputEvent.MouseScrollingEvent e) {
        var p = Minecraft.getInstance().player; if (p == null || !p.isShiftKeyDown() || e.getScrollDelta() == 0) return;
        if (!(p.getMainHandItem().getItem() instanceof BuildersWandItem) && !(p.getOffhandItem().getItem() instanceof BuildersWandItem)) return;
        Net.toServer(new Net.WandSize(e.getScrollDelta() > 0 ? 1 : -1)); e.setCanceled(true);
    }
    /** What the wand would place, outlined where it would go. */
    public static void outline(RenderHighlightEvent.Block e) {
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; if (p == null || mc.level == null || e.getTarget().getType() != HitResult.Type.BLOCK) return;
        var w = p.getMainHandItem().getItem() instanceof BuildersWandItem ? p.getMainHandItem() : p.getOffhandItem(); if (!(w.getItem() instanceof BuildersWandItem)) return;
        BlockHitResult hit = e.getTarget(); if (BuildersWandItem.block(mc.level, hit.getBlockPos()).isEmpty()) return;
        var cam = e.getCamera().getPosition(); var vc = e.getMultiBufferSource().getBuffer(RenderType.lines());
        for (var b : BuildersWandItem.places(mc.level, p, hit.getBlockPos(), hit.getDirection(), BuildersWandItem.size(w)))
            LevelRenderer.renderLineBox(e.getPoseStack(), vc, new AABB(b).inflate(-0.01).move(-cam.x, -cam.y, -cam.z), .74f, .82f, 1f, .7f);
    }
}
