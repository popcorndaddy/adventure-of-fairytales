package com.aof.industry.wrench;

public final class FaceLabel {
    private FaceLabel() {}

    /** "North face: in only", the face in white and the mode in its own colour (shown above the hotbar). */
    public static net.minecraft.network.chat.Component label(net.minecraft.core.Direction face, FaceMode m) {
        return net.minecraft.network.chat.Component.translatable("message.aof_industry.wrench.face",
                net.minecraft.network.chat.Component.translatable("face.aof_industry." + face.getName()).withStyle(net.minecraft.ChatFormatting.WHITE),
                net.minecraft.network.chat.Component.translatable("face_mode.aof_industry." + m.key()).withStyle(s -> s.withColor(m.rgb)));
    }

}
