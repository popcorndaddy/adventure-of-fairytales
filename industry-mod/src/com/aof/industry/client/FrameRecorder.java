package com.aof.industry.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dev tool for previews: /aofi_record <seconds> [fps] saves frames from the game's own renderer (HUD hidden) to
 * .minecraft/aofi_capture/<time>/, to be joined into a GIF or video outside the game.
 */
public final class FrameRecorder {
    private FrameRecorder() {}
    private static int framesLeft, every, tick, index;
    private static File dir;
    private static boolean hudWas;

    public static void register(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("aofi_record")
            .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 30))
                .executes(c -> start(IntegerArgumentType.getInteger(c, "seconds"), 30))
                .then(Commands.argument("fps", IntegerArgumentType.integer(5, 60))
                    .executes(c -> start(IntegerArgumentType.getInteger(c, "seconds"), IntegerArgumentType.getInteger(c, "fps"))))));
    }

    private static int start(int seconds, int fps) {
        Minecraft mc = Minecraft.getInstance();
        dir = new File(mc.gameDirectory, "aofi_capture/" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")));
        dir.mkdirs();
        framesLeft = seconds * fps;
        every = Math.max(1, 60 / fps);      // frames are taken from rendered frames; assumes ~60 fps rendering
        tick = 0; index = 0;
        hudWas = mc.options.hideGui;
        mc.options.hideGui = true;
        return 1;
    }

    public static void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.END || framesLeft <= 0) return;
        if (tick++ % every != 0) return;
        Minecraft mc = Minecraft.getInstance();
        NativeImage img = Screenshot.takeScreenshot(mc.getMainRenderTarget());
        File out = new File(dir, String.format("frame_%04d.png", index++));
        Util.ioPool().execute(() -> { try { img.writeToFile(out); } catch (Exception ignored) {} finally { img.close(); } });
        if (--framesLeft == 0) {
            mc.options.hideGui = hudWas;
            if (mc.player != null) mc.player.displayClientMessage(Component.literal("Saved " + index + " frames to " + dir.getAbsolutePath()), false);
        }
    }
}
