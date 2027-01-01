package com.aof.industry.decor;

import com.aof.industry.Registry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** Works the way the stonecutter's does: metal in on the left, pick what to make, take it on the right. */
public class MetalCutterMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access; private final Level level; private final DataSlot picked = DataSlot.standalone();
    private List<MetalCutting> recipes = List.of(); private ItemStack was = ItemStack.EMPTY; private long sounded; private Runnable changed = () -> {};
    private final Slot in, out;
    public final Container box = new SimpleContainer(1) { @Override public void setChanged() { super.setChanged(); slotsChanged(this); changed.run(); } };
    private final ResultContainer made = new ResultContainer();

    public MetalCutterMenu(int id, Inventory inv) { this(id, inv, ContainerLevelAccess.NULL); }
    public MetalCutterMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(Registry.METAL_CUTTER_MENU.get(), id); this.access = access; level = inv.player.level(); picked.set(-1);
        in = addSlot(new Slot(box, 0, 20, 33));
        out = addSlot(new Slot(made, 1, 143, 33) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
            @Override public void onTake(Player p, ItemStack s) {
                s.onCraftedBy(p.level(), p, s.getCount()); made.awardUsedRecipes(p, List.of(in.getItem())); in.remove(1); result();
                access.execute((l, q) -> { long t = l.getGameTime(); if (t != sounded) { l.playSound(null, q, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1, 1.3f); sounded = t; } });
                super.onTake(p, s);
            }
        });
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        addDataSlot(picked);
    }
    public int picked() { return picked.get(); }
    public List<MetalCutting> recipes() { return recipes; }
    public boolean any() { return in.hasItem() && !recipes.isEmpty(); }
    public void onChange(Runnable r) { changed = r; }
    @Override public boolean stillValid(Player p) { return stillValid(access, p, Registry.METAL_CUTTER.get()); }
    @Override public boolean clickMenuButton(Player p, int i) { if (i >= 0 && i < recipes.size()) { picked.set(i); result(); } return true; }
    @Override public void slotsChanged(Container c) {
        ItemStack s = in.getItem(); if (s.is(was.getItem())) return;
        was = s.copy(); picked.set(-1); out.set(ItemStack.EMPTY);
        recipes = s.isEmpty() ? List.of() : level.getRecipeManager().getRecipesFor(Registry.METAL_CUTTING.get(), c, level);
    }
    private void result() {
        int i = picked.get();
        if (i >= 0 && i < recipes.size() && in.hasItem()) { MetalCutting r = recipes.get(i); ItemStack s = r.assemble(box, level.registryAccess()); if (s.isItemEnabled(level.enabledFeatures())) { made.setRecipeUsed(r); out.set(s); } else out.set(ItemStack.EMPTY); }
        else out.set(ItemStack.EMPTY);
        broadcastChanges();
    }
    @Override public boolean canTakeItemForPickAll(ItemStack s, Slot t) { return t.container != made && super.canTakeItemForPickAll(s, t); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot slot = slots.get(i); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem(), old = s.copy();
        if (i == 1) { s.getItem().onCraftedBy(s, p.level(), p); if (!moveItemStackTo(s, 2, 38, true)) return ItemStack.EMPTY; slot.onQuickCraft(s, old); }
        else if (i == 0) { if (!moveItemStackTo(s, 2, 38, false)) return ItemStack.EMPTY; }
        else if (level.getRecipeManager().getRecipeFor(Registry.METAL_CUTTING.get(), new SimpleContainer(s), level).isPresent()) { if (!moveItemStackTo(s, 0, 1, false)) return ItemStack.EMPTY; }
        else if (i < 29 ? !moveItemStackTo(s, 29, 38, false) : !moveItemStackTo(s, 2, 29, false)) return ItemStack.EMPTY;
        if (s.isEmpty()) slot.set(ItemStack.EMPTY); slot.setChanged();
        if (s.getCount() == old.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, s); broadcastChanges(); return old;
    }
    @Override public void removed(Player p) { super.removed(p); made.removeItemNoUpdate(1); access.execute((l, q) -> clearContainer(p, box)); }
}
