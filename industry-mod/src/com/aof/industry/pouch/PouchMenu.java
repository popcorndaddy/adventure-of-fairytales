package com.aof.industry.pouch;

import com.aof.industry.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * The pouch's screen: its 9 slots over the player's inventory, laid out like a one-row chest. The contents live in
 * the pouch's own NBT and are written back on every change. The slot holding the open pouch can't be moved.
 */
public class PouchMenu extends AbstractContainerMenu {
    public static final int SLOTS = 9;
    public static final TagKey<Item> PARTS = TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("aof_industry", "parts"));

    private final ItemStack pouch;
    private final int lockedSlot;
    private final ItemStackHandler items;

    public static boolean isPart(ItemStack s) { return !s.isEmpty() && s.is(PARTS) && !(s.getItem() instanceof PartsPouchItem); }

    /** What a pouch holds; changes are written back to it. */
    public static ItemStackHandler open(ItemStack pouch) {
        ItemStackHandler h = new ItemStackHandler(SLOTS) {
            @Override protected void onContentsChanged(int slot) { pouch.getOrCreateTag().put("Items", serializeNBT()); }
            @Override public boolean isItemValid(int slot, ItemStack s) { return isPart(s); }
        };
        if (pouch.getTag() != null && pouch.getTag().contains("Items")) h.deserializeNBT(pouch.getTag().getCompound("Items"));
        return h;
    }
    public static ItemStack insert(ItemStack pouch, ItemStack s) { return net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(open(pouch), s, false); }

    /** How many items a pouch holds (for its tooltip). */
    public static int count(ItemStack pouch) {
        ItemStackHandler h = new ItemStackHandler(SLOTS);
        if (pouch.getTag() != null && pouch.getTag().contains("Items")) h.deserializeNBT(pouch.getTag().getCompound("Items"));
        int n = 0;
        for (int i = 0; i < SLOTS; i++) n += h.getStackInSlot(i).getCount();
        return n;
    }

    public PouchMenu(int id, Inventory inv, FriendlyByteBuf buf) { this(id, inv, buf.readEnum(InteractionHand.class)); }

    public PouchMenu(int id, Inventory inv, InteractionHand hand) {
        super(Registry.POUCH_MENU.get(), id);
        pouch = inv.player.getItemInHand(hand);
        lockedSlot = hand == InteractionHand.MAIN_HAND ? inv.selected : -1;
        items = new ItemStackHandler(SLOTS) {
            @Override protected void onContentsChanged(int slot) { pouch.getOrCreateTag().put("Items", serializeNBT()); }
            @Override public boolean isItemValid(int slot, ItemStack s) { return isPart(s); }
        };
        CompoundTag t = pouch.getTag();
        if (t != null && t.contains("Items")) items.deserializeNBT(t.getCompound("Items"));

        for (int i = 0; i < SLOTS; i++) addSlot(new SlotItemHandler(items, i, 8 + i * 18, 18));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 49 + r * 18));
        for (int c = 0; c < 9; c++) {
            final int at = c;
            addSlot(new Slot(inv, c, 8 + c * 18, 107) {
                @Override public boolean mayPickup(Player p) { return at != lockedSlot; }
                @Override public boolean mayPlace(ItemStack s) { return at != lockedSlot; }
            });
        }
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player p) {
        if (type == ClickType.SWAP && button == lockedSlot) return;          // number keys can't move the open pouch
        super.clicked(slot, button, type, p);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot s = slots.get(index);
        if (!s.hasItem() || !s.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), copy = st.copy();
        if (index < SLOTS) { if (!moveItemStackTo(st, SLOTS, slots.size(), true)) return ItemStack.EMPTY; }
        else if (!isPart(st) || !moveItemStackTo(st, 0, SLOTS, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
        return copy;
    }

    @Override public boolean stillValid(Player p) { return p.getMainHandItem() == pouch || p.getOffhandItem() == pouch; }
}
