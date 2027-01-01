package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.board.Stickers;
import com.aof.industry.mail.LetterItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Writing a Letter (who it's to, and what it says) or a Sticky Note. A sealed letter opens in vanilla's book screen. */
public class WriteScreen extends Screen {
    private final boolean letter; private final InteractionHand hand; private String to = "", text; private EditBox name; private MultiLineEditBox body; private Button done;
    private WriteScreen(boolean letter, InteractionHand hand, String text) { super(Component.translatable(letter ? "item.aof_industry.letter" : "item.aof_industry.sticky_note")); this.letter = letter; this.hand = hand; this.text = text; }
    public static void note(ItemStack s, InteractionHand h) { Minecraft.getInstance().setScreen(new WriteScreen(false, h, Stickers.Note.text(s))); }
    public static void letter(ItemStack s, InteractionHand h) {
        Minecraft mc = Minecraft.getInstance(); if (!LetterItem.written(s)) { mc.setScreen(new WriteScreen(true, h, "")); return; }
        Component all = Component.translatable("item.aof_industry.letter.read", LetterItem.get(s, "To"), LetterItem.get(s, "Text"), LetterItem.get(s, "From")); List<FormattedText> lines = mc.font.getSplitter().splitLines(all, 114, Style.EMPTY); int per = 14;
        mc.setScreen(new BookViewScreen(new BookViewScreen.BookAccess() {
            @Override public int getPageCount() { return Math.max(1, (lines.size() + per - 1) / per); }
            @Override public FormattedText getPageRaw(int i) { var b = new StringBuilder(); for (int k = i * per; k < Math.min(lines.size(), (i + 1) * per); k++) b.append(lines.get(k).getString()).append('\n'); return FormattedText.of(b.toString().stripTrailing()); }
        }));
    }
    private int top() { return height / 2 - (letter ? 96 : 62); }
    @Override protected void init() {
        int w = letter ? 220 : 160, x = (width - w) / 2, y = top() + 14;
        if (letter) { name = addRenderableWidget(new EditBox(font, x + 22, y, w - 22, 16, Component.translatable("screen.aof_industry.letter.to"))); name.setMaxLength(32); name.setValue(to); name.setResponder(v -> { to = v; check(); }); name.setHint(Component.translatable("screen.aof_industry.letter.name")); y += 24; setInitialFocus(name); }
        body = addRenderableWidget(new MultiLineEditBox(font, x, y, w, letter ? 120 : 62, Component.translatable(letter ? "screen.aof_industry.letter.write" : "screen.aof_industry.note.write"), title)); body.setCharacterLimit(letter ? LetterItem.LONGEST : Stickers.Note.LONGEST); body.setValue(text); body.setValueListener(v -> { text = v; check(); }); if (!letter) setInitialFocus(body);
        y += letter ? 126 : 70;
        done = addRenderableWidget(Button.builder(Component.translatable(letter ? "screen.aof_industry.letter.seal" : "gui.done"), b -> { Net.toServer(new Net.Written(hand, to.trim(), text)); onClose(); }).bounds(x, y, w / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).bounds(x + w / 2 + 2, y, w / 2 - 2, 20).build()); check();
    }
    private void check() { if (done != null) done.active = !letter || !to.isBlank() && !text.isBlank(); }
    @Override public void tick() { if (name != null) name.tick(); body.tick(); }
    @Override public void resize(Minecraft mc, int w, int h) { super.resize(mc, w, h); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g); g.drawCenteredString(font, title, width / 2, top(), 0xFFFFFF); if (letter) g.drawString(font, Component.translatable("screen.aof_industry.letter.to"), (width - 220) / 2, top() + 18, 0xA0A0A0); super.render(g, mx, my, pt);
    }
    @Override public boolean isPauseScreen() { return false; }
}
