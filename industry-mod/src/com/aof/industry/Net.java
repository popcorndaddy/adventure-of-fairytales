package com.aof.industry;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** The mod's own messages between the game and the server. */
public final class Net {
    private Net() {}
    private static final String VERSION = "7";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(Industry.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    static void init() {
        CHANNEL.registerMessage(0, AssemblerView.class, AssemblerView::write, AssemblerView::new, AssemblerView::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, AssemblerPick.class, AssemblerPick::write, AssemblerPick::new, AssemblerPick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3, AssemblerDone.class, AssemblerDone::write, AssemblerDone::new, AssemblerDone::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, AssemblerState.class, AssemblerState::write, AssemblerState::new, AssemblerState::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, AssemblerSave.class, AssemblerSave::write, AssemblerSave::new, AssemblerSave::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(6, SpectaclesView.class, SpectaclesView::write, SpectaclesView::new, SpectaclesView::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(9, CoreView.class, CoreView::write, CoreView::new, CoreView::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(10, CoreClick.class, CoreClick::write, CoreClick::new, CoreClick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(11, CoreSize.class, CoreSize::write, CoreSize::new, CoreSize::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(12, CoreTab.class, CoreTab::write, CoreTab::new, CoreTab::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(13, OrbKey.class, OrbKey::write, OrbKey::new, OrbKey::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(14, Note.class, Note::write, Note::new, Note::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(15, QuarryIgnore.class, QuarryIgnore::write, QuarryIgnore::new, QuarryIgnore::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(16, BeltCut.class, BeltCut::write, BeltCut::new, BeltCut::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(17, BlueprintView.class, BlueprintView::write, BlueprintView::new, BlueprintView::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(19, WandSize.class, WandSize::write, WandSize::new, WandSize::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(20, BeltPick.class, BeltPick::write, BeltPick::new, BeltPick::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(21, Written.class, Written::write, Written::new, Written::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(18, BlueprintAct.class, BlueprintAct::write, BlueprintAct::new, BlueprintAct::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
    /** A letter sealed, or a Sticky Note written, in the hand it's in. */
    public record Written(net.minecraft.world.InteractionHand hand, String to, String text) {
        Written(FriendlyByteBuf b) { this(b.readEnum(net.minecraft.world.InteractionHand.class), b.readUtf(64), b.readUtf(com.aof.industry.mail.LetterItem.LONGEST)); }
        void write(FriendlyByteBuf b) { b.writeEnum(hand); b.writeUtf(to, 64); b.writeUtf(text, com.aof.industry.mail.LetterItem.LONGEST); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var p = c.get().getSender(); if (p != null) write(p, hand, to, text); }); c.get().setPacketHandled(true);
        }
        public static void write(net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand hand, String to, String text) {
            var s = p.getItemInHand(hand);
            if (s.is(Registry.LETTER.get()) && !com.aof.industry.mail.LetterItem.written(s) && !to.isBlank() && !text.isBlank()) {
                var sealed = com.aof.industry.mail.LetterItem.write(to.trim(), p.getGameProfile().getName(), text); if (!p.getAbilities().instabuild) s.shrink(1);
                if (p.getItemInHand(hand).isEmpty()) p.setItemInHand(hand, sealed); else net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p, sealed);
                p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
            } else if (s.is(Registry.STICKY_NOTE.get())) {                                       // one of the stack is written on
                String t = text.length() > com.aof.industry.board.Stickers.Note.LONGEST ? text.substring(0, com.aof.industry.board.Stickers.Note.LONGEST) : text; var one = s.copyWithCount(1);
                if (t.isBlank()) { one.removeTagKey("Text"); } else one.getOrCreateTag().putString("Text", t); if (s.getCount() == 1) p.setItemInHand(hand, one); else { s.shrink(1); net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p, one); }
            }
        }
    }
    /** The Builder's Wand's sneak-scroll, and the Tool Belt's wheel. */
    public record WandSize(int by) {
        WandSize(FriendlyByteBuf b) { this(b.readByte()); }
        void write(FriendlyByteBuf b) { b.writeByte(by); }
        void handle(Supplier<NetworkEvent.Context> c) { c.get().enqueueWork(() -> { var p = c.get().getSender(); if (p != null) com.aof.industry.gear.BuildersWandItem.step(p, by); }); c.get().setPacketHandled(true); }
    }
    public record BeltPick(int i) {
        BeltPick(FriendlyByteBuf b) { this(b.readByte()); }
        void write(FriendlyByteBuf b) { b.writeByte(i); }
        void handle(Supplier<NetworkEvent.Context> c) { c.get().enqueueWork(() -> { var p = c.get().getSender(); if (p != null && !p.isSpectator()) com.aof.industry.gear.ToolBeltItem.swap(p, i); }); c.get().setPacketHandled(true); }
    }
    public static void toServer(Object m) { CHANNEL.sendToServer(m); }
    public static void to(ServerPlayer p, Object m) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), m); }

    private static com.aof.industry.assembler.AssemblerMenu assembler(Supplier<NetworkEvent.Context> c, int id) {
        ServerPlayer p = c.get().getSender();
        return p != null && p.containerMenu instanceof com.aof.industry.assembler.AssemblerMenu m && m.containerId == id && m.stillValid(p) && !p.isSpectator() ? m : null;
    }

    /** Assembler: the plan and everything else its screen shows. */
    public record AssemblerView(int menu, com.aof.industry.assembler.AssemblerMenu.View view) {
        AssemblerView(FriendlyByteBuf b) { this(b.readVarInt(), com.aof.industry.assembler.AssemblerMenu.View.read(b)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); view.write(b); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.AssemblerScreen.view(menu, view)));
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: a recipe sent over from JEI's transfer button. */
    public record AssemblerPick(int menu, ResourceLocation recipe) {
        AssemblerPick(FriendlyByteBuf b) { this(b.readVarInt(), b.readResourceLocation()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeResourceLocation(recipe); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var m = Net.assembler(c, menu); if (m != null) m.pick(recipe); });
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: a job is done (the pop-up). */
    public record AssemblerDone(ItemStack item, int count) {
        AssemblerDone(FriendlyByteBuf b) { this(b.readItem(), b.readVarInt()); }
        void write(FriendlyByteBuf b) { b.writeItem(item); b.writeVarInt(count); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.AssemblerToast.show(item, count)));
            c.get().setPacketHandled(true);
        }
    }

    /** Assembler: what JEI's save button needs (recipe types it can make, your saved recipes, whether you have one). */
    public record AssemblerState(java.util.List<ResourceLocation> types, java.util.List<ResourceLocation> saved, boolean has, int most) {
        AssemblerState(FriendlyByteBuf b) { this(b.readList(FriendlyByteBuf::readResourceLocation), b.readList(FriendlyByteBuf::readResourceLocation), b.readBoolean(), b.readVarInt()); }
        void write(FriendlyByteBuf b) { b.writeCollection(types, FriendlyByteBuf::writeResourceLocation); b.writeCollection(saved, FriendlyByteBuf::writeResourceLocation); b.writeBoolean(has); b.writeVarInt(most); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.AssemblerClient.set(this)));
            c.get().setPacketHandled(true);
        }
    }
    /** Assembler: JEI's "Save recipe to Assembler" button was pressed. */
    public record AssemblerSave(ResourceLocation recipe) {
        AssemblerSave(FriendlyByteBuf b) { this(b.readResourceLocation()); }
        void write(FriendlyByteBuf b) { b.writeResourceLocation(recipe); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { ServerPlayer p = c.get().getSender(); if (p != null && !p.isSpectator()) com.aof.industry.assembler.AssemblerSync.toggle(p, recipe); });
            c.get().setPacketHandled(true);
        }
    }

    /** Blueprint Table: the materials list and what your storage holds of each. */
    public record BlueprintView(int menu, com.aof.industry.blueprint.BlueprintTableMenu.View view) {
        BlueprintView(FriendlyByteBuf b) { this(b.readVarInt(), com.aof.industry.blueprint.BlueprintTableMenu.View.read(b)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); view.write(b); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.BlueprintTableScreen.view(menu, view)));
            c.get().setPacketHandled(true);
        }
    }
    /** Blueprint Table: Write (a ready-made Blueprint's id), Copy or Name (the new name). */
    public record BlueprintAct(int menu, int what, String arg) {
        BlueprintAct(FriendlyByteBuf b) { this(b.readVarInt(), b.readVarInt(), b.readUtf(256)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeVarInt(what); b.writeUtf(arg, 256); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> {
                ServerPlayer p = c.get().getSender();
                if (p != null && !p.isSpectator() && p.containerMenu instanceof com.aof.industry.blueprint.BlueprintTableMenu m && m.containerId == menu && m.stillValid(p)) m.act(p, what, arg);
            });
            c.get().setPacketHandled(true);
        }
    }

    /** Inspector's Spectacles: the storage blocks and machines joined to Assemblers near the wearer, and the Resonance crystals
     *  around them with what each holds. */
    public record SpectaclesView(java.util.List<net.minecraft.core.BlockPos> storage, java.util.List<net.minecraft.core.BlockPos> machines,
                                 java.util.List<com.aof.industry.resonance.Spectacles.Crystal> crystals) {
        SpectaclesView(FriendlyByteBuf b) {
            this(b.readList(FriendlyByteBuf::readBlockPos), b.readList(FriendlyByteBuf::readBlockPos),
                    b.readList(x -> new com.aof.industry.resonance.Spectacles.Crystal(x.readBlockPos(), x.readVarLong(), x.readBoolean())));
        }
        void write(FriendlyByteBuf b) {
            b.writeCollection(storage, FriendlyByteBuf::writeBlockPos); b.writeCollection(machines, FriendlyByteBuf::writeBlockPos);
            b.writeCollection(crystals, (x, c) -> { x.writeBlockPos(c.pos()); x.writeVarLong(c.holds()); x.writeBoolean(c.budding()); });
        }
        void handle(java.util.function.Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.SpectaclesOverlay.view(storage, machines, crystals)));
            c.get().setPacketHandled(true);
        }
    }

    private static com.aof.industry.runecore.CoreMenu core(Supplier<NetworkEvent.Context> c, int id) {
        ServerPlayer p = c.get().getSender();
        return p != null && p.containerMenu instanceof com.aof.industry.runecore.CoreMenu m && m.containerId == id && m.stillValid(p) && !p.isSpectator() ? m : null;
    }
    /** Rune Core: everything it holds, one entry per kind with the full count, and the gems' totals. */
    public record CoreView(int menu, java.util.List<com.aof.industry.runecore.CoreStore.Kind> kinds, long[] totals, java.util.List<com.aof.industry.runecore.CoreMenu.Craft> crafts) {
        CoreView(FriendlyByteBuf b) { this(b.readVarInt(), b.readList(x -> new com.aof.industry.runecore.CoreStore.Kind(x.readItem(), x.readVarLong())), b.readLongArray(),
                b.readList(x -> new com.aof.industry.runecore.CoreMenu.Craft(x.readItem(), x.readResourceLocation()))); }
        void write(FriendlyByteBuf b) {
            b.writeVarInt(menu); b.writeCollection(kinds, (x, k) -> { x.writeItem(k.key()); x.writeVarLong(k.count()); }); b.writeLongArray(totals);
            b.writeCollection(crafts, (x, k) -> { x.writeItem(k.result()); x.writeResourceLocation(k.recipe()); });
        }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.CoreScreen.view(menu, kinds, totals, crafts)));
            c.get().setPacketHandled(true);
        }
    }
    /** Rune Core: a click on the storage grid (take, take half, take to inventory, put, put one). */
    public record CoreClick(int menu, ItemStack key, int action) {
        CoreClick(FriendlyByteBuf b) { this(b.readVarInt(), b.readItem(), b.readByte()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeItem(key); b.writeByte(action); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var m = Net.core(c, menu); if (m != null) m.click(key, action); });
            c.get().setPacketHandled(true);
        }
    }
    /** Rune Core: the player picked another screen size. */
    public record CoreSize(int menu, int size) {
        CoreSize(FriendlyByteBuf b) { this(b.readVarInt(), b.readByte()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeByte(size); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { var m = Net.core(c, menu); if (m != null) m.resize(c.get().getSender(), size); });
            c.get().setPacketHandled(true);
        }
    }
    /** Rune Core: switch tabs. From the Storage tab, open the Craft tab (an Assembler in range), with a recipe picked if one is
     *  given; from the Craft tab ({@code toStorage}), back to the Core's Storage tab. */
    public record CoreTab(int menu, boolean toStorage, Optional<ResourceLocation> recipe) {
        CoreTab(FriendlyByteBuf b) { this(b.readVarInt(), b.readBoolean(), b.readOptional(FriendlyByteBuf::readResourceLocation)); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeBoolean(toStorage); b.writeOptional(recipe, FriendlyByteBuf::writeResourceLocation); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> {
                ServerPlayer p = c.get().getSender(); if (p == null || p.isSpectator()) return;
                if (!toStorage) { var m = Net.core(c, menu); if (m != null && m.core() != null) m.core().openCraft(p, recipe.orElse(null)); return; }
                if (p.containerMenu instanceof com.aof.industry.assembler.AssemblerMenu m && m.containerId == menu && m.core != null && m.stillValid(p)) {
                    var far = com.aof.industry.runecore.ScryingOrbItem.viewed(p, m.core);       // through a Scrying Orb, the Core may be far off
                    var core = far != null ? far : p.level().getBlockEntity(m.core) instanceof com.aof.industry.runecore.RuneCoreBlockEntity here ? here : null;
                    if (core != null && core.awake()) core.open(p);
                }
            });
            c.get().setPacketHandled(true);
        }
    }

    /** Hitting a Drive Belt: the wheel or post that looks after it, and the block at its other end. */
    public record BeltCut(BlockPos node, BlockPos to) {
        BeltCut(FriendlyByteBuf b) { this(b.readBlockPos(), b.readBlockPos()); }
        void write(FriendlyByteBuf b) { b.writeBlockPos(node); b.writeBlockPos(to); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> {
                ServerPlayer p = c.get().getSender();
                if (p == null || p.isSpectator() || !p.mayBuild() || p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(node)) > 12 * 12) return;
                if (!(p.level().getBlockEntity(node) instanceof com.aof.industry.belt.BeltNode n)) return;
                for (var l : new java.util.ArrayList<>(n.links())) if (l.mine() && l.pos().equals(to)) {
                    int got = n.untie(l);
                    p.level().playSound(null, to, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.8f);
                    if (got > 0 && !p.getAbilities().instabuild) {
                        var s = new net.minecraft.world.item.ItemStack(com.aof.industry.Registry.DRIVE_BELT.get(), got);
                        if (!p.getInventory().add(s)) net.minecraft.world.level.block.Block.popResource(p.level(), to, s);
                    }
                    return;
                }
            });
            c.get().setPacketHandled(true);
        }
    }

    /** Quarry Controller: add an entry to its ignore list, or take one off. */
    public record QuarryIgnore(int menu, String entry, boolean add) {
        QuarryIgnore(FriendlyByteBuf b) { this(b.readVarInt(), b.readUtf(256), b.readBoolean()); }
        void write(FriendlyByteBuf b) { b.writeVarInt(menu); b.writeUtf(entry, 256); b.writeBoolean(add); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> {
                ServerPlayer p = c.get().getSender();
                if (p == null || p.isSpectator() || !(p.containerMenu instanceof com.aof.industry.quarry.QuarryMenu m) || m.containerId != menu || !m.stillValid(p)) return;
                if (p.level().getBlockEntity(m.pos) instanceof com.aof.industry.quarry.QuarryControllerBlockEntity e && !e.ignore(entry, add) && add)
                    p.displayClientMessage(net.minecraft.network.chat.Component.translatable("screen.aof_industry.quarry.ignore.unknown", entry), true);
            });
            c.get().setPacketHandled(true);
        }
    }

    /** Scrying Orb (Ch 15): the key press, to look into the orb you carry or wear. */
    public record OrbKey() {
        OrbKey(FriendlyByteBuf b) { this(); }
        void write(FriendlyByteBuf b) {}
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> { ServerPlayer p = c.get().getSender(); if (p != null && !p.isSpectator()) com.aof.industry.runecore.ScryingOrbItem.pressed(p); });
            c.get().setPacketHandled(true);
        }
    }
    /** A done note (Ch 15): the Quarry finished or stopped. An icon, a title, a line; {@code warn} titles it in red. */
    public record Note(ItemStack icon, net.minecraft.network.chat.Component title, net.minecraft.network.chat.Component line, boolean warn) {
        Note(FriendlyByteBuf b) { this(b.readItem(), b.readComponent(), b.readComponent(), b.readBoolean()); }
        void write(FriendlyByteBuf b) { b.writeItem(icon); b.writeComponent(title); b.writeComponent(line); b.writeBoolean(warn); }
        void handle(Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.aof.industry.client.NoteToast.show(icon, title, line, warn)));
            c.get().setPacketHandled(true);
        }
    }
}
