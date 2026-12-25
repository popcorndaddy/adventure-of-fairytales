package com.aof.industry.blueprint;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Blueprint Table's screen: the table's slot, your inventory, and the materials list the server sends every second
 * ({@link View}). Write, Copy and Name come back through Net.BlueprintAct.
 */
public class BlueprintTableMenu extends AbstractContainerMenu {
    public static final int WRITE = 0, COPY = 1, NAME = 2;
    public final BlockPos pos;
    /** Client only: the latest materials list. */
    public View view = View.EMPTY;
    private int sendIn;
    private final Player owner;

    /** One material: how many the building needs and how many your storage holds. */
    public record Line(Item item, int need, long have) {}
    public record View(List<Line> lines, boolean core) {
        public static final View EMPTY = new View(List.of(), false);
        public void write(FriendlyByteBuf b) {
            b.writeCollection(lines, (x, l) -> { x.writeId(BuiltInRegistries.ITEM, l.item()); x.writeVarInt(l.need()); x.writeVarLong(l.have()); });
            b.writeBoolean(core);
        }
        public static View read(FriendlyByteBuf b) { return new View(b.readList(x -> new Line(x.readById(BuiltInRegistries.ITEM), x.readVarInt(), x.readVarLong())), b.readBoolean()); }
    }

    public BlueprintTableMenu(int id, Inventory inv, BlueprintTableBlockEntity be) { this(id, inv, be.getBlockPos(), be.slot); }
    public static BlueprintTableMenu client(int id, Inventory inv, FriendlyByteBuf buf) { return new BlueprintTableMenu(id, inv, buf.readBlockPos(), new ItemStackHandler(1)); }
    private BlueprintTableMenu(int id, Inventory inv, BlockPos pos, IItemHandler slot) {
        super(Registry.BLUEPRINT_TABLE_MENU.get(), id);
        this.pos = pos; this.owner = inv.player;
        addSlot(new SlotItemHandler(slot, 0, 8, 20));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 122 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 180));
    }
    public ItemStack held() { return slots.get(0).getItem(); }

    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (--sendIn > 0) return; sendIn = 20;
        if (!(owner instanceof ServerPlayer sp)) return;
        Net.to(sp, new Net.BlueprintView(containerId, view(sp)));
    }

    private View view(ServerPlayer p) {
        Blueprint b = BlueprintItem.plan(held(), p.level());
        if (b == null) return View.EMPTY;
        BlueprintStock.Stock stock = BlueprintStock.near(p.level(), pos);
        List<Line> out = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : b.materials().entrySet()) out.add(new Line(e.getKey(), e.getValue(), stock.items().getOrDefault(e.getKey(), 0L)));
        return new View(out, stock.core());
    }

    /** Write, Copy or Name, from the screen. */
    public void act(ServerPlayer p, int what, String arg) {
        ItemStack in = held();
        switch (what) {
            case WRITE -> {
                ResourceLocation id = ResourceLocation.tryParse(arg);
                if (id == null || !in.is(Registry.BLANK_BLUEPRINT.get())) return;
                var r = p.level().getRecipeManager().byKey(id).orElse(null);
                if (!(r instanceof BlueprintRecipe bp) || bp.found()) return;
                slots.get(0).set(BlueprintItem.of(id));
                p.level().playSound(null, pos, net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f);
            }
            case COPY -> {
                if (!in.is(Registry.BLUEPRINT.get())) return;
                int blank = -1;
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Registry.BLANK_BLUEPRINT.get())) { blank = i; break; }
                if (blank < 0) { p.displayClientMessage(Component.translatable("block.aof_industry.blueprint_table.no_blank"), true); return; }
                p.getInventory().getItem(blank).shrink(1);
                ItemStack copy = in.copyWithCount(1);
                if (!p.getInventory().add(copy)) p.drop(copy, false);
                p.level().playSound(null, pos, net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1.2f);
            }
            case NAME -> {
                if (!in.is(Registry.BLUEPRINT.get())) return;
                String name = arg.strip(); if (name.length() > 50) name = name.substring(0, 50);
                ItemStack named = in.copy();
                if (name.isEmpty()) named.resetHoverName(); else named.setHoverName(Component.literal(name));
                slots.get(0).set(named);
            }
            default -> {}
        }
    }

    @Override public boolean stillValid(Player p) { return p.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64 && p.level().getBlockEntity(pos) instanceof BlueprintTableBlockEntity; }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        if (i == 0) { if (!moveItemStackTo(st, 1, slots.size(), true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(st, 0, 1, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.set(ItemStack.EMPTY); else s.setChanged();
        return was;
    }
}
