package com.aof.industry.assembler;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The Assembler's screen, server side (mock-up approved 20 Dec 19:41, tools/industry_art/assembler/screen.py). Pick a recipe (JEI's
 * transfer button, dragging items onto the ghost grid, or a saved recipe), choose how many, then save it or make it. The server
 * plans it against the storage it reaches and sends the plan back as Have / Need / Missing cells. No item slots: nothing is ever
 * put into the Assembler by hand, it all comes from storage.
 */
public class AssemblerMenu extends AbstractContainerMenu {
    public static final int MINUS = 0, PLUS = 1, SAVE = 2, MAKE = 3, CANCEL = 4, MINUS8 = 5, PLUS8 = 6, PICK_SAVED = 100, FORGET_SAVED = 200;
    public static final int MOST = 100;                    // owner: a 1 to 100 amount on up and down arrows
    public final BlockPos pos;
    private final AssemblerBlockEntity be;           // server only
    private final Player player;
    private ResourceLocation recipe;
    private final ItemStack[] ghost = new ItemStack[9];
    private int amount = 1;
    private boolean dirty = true; private int age;
    /** What the screen shows; on the client it is replaced by each {@link View} from the server. */
    public View view = View.EMPTY;

    public enum Cell { MISSING, NEED, HAVE }
    public record Line(Cell kind, ItemStack item, long count) {}
    public record View(ResourceLocation recipe, ItemStack result, List<ItemStack> ghost, int amount, List<ResourceLocation> savedIds, List<ItemStack> saved,
                       int savedMost, boolean isSaved, List<Line> plan, boolean canMake, Component status, boolean busy, boolean warn, List<ItemStack> machines) {
        public static final View EMPTY = new View(null, ItemStack.EMPTY, List.of(), 1, List.of(), List.of(), 20, false, List.of(), false, Component.empty(), false, false, List.of());
        public void write(FriendlyByteBuf b) {
            b.writeBoolean(recipe != null); if (recipe != null) b.writeResourceLocation(recipe);
            b.writeItem(result); b.writeVarInt(ghost.size()); for (ItemStack s : ghost) b.writeItem(s);
            b.writeVarInt(amount); b.writeVarInt(saved.size()); for (int i = 0; i < saved.size(); i++) { b.writeResourceLocation(savedIds.get(i)); b.writeItem(saved.get(i)); }
            b.writeVarInt(savedMost); b.writeBoolean(isSaved);
            b.writeVarInt(plan.size()); for (Line l : plan) { b.writeByte(l.kind.ordinal()); b.writeItem(l.item); b.writeVarLong(l.count); }
            b.writeBoolean(canMake); b.writeComponent(status); b.writeBoolean(busy); b.writeBoolean(warn);
            b.writeVarInt(machines.size()); for (ItemStack m : machines) b.writeItem(m);
        }
        public static View read(FriendlyByteBuf b) {
            ResourceLocation r = b.readBoolean() ? b.readResourceLocation() : null;
            ItemStack res = b.readItem(); List<ItemStack> g = new ArrayList<>(); for (int i = b.readVarInt(); i > 0; i--) g.add(b.readItem());
            int amount = b.readVarInt(); List<ResourceLocation> ids = new ArrayList<>(); List<ItemStack> sv = new ArrayList<>();
            for (int i = b.readVarInt(); i > 0; i--) { ids.add(b.readResourceLocation()); sv.add(b.readItem()); }
            int most = b.readVarInt(); boolean isSaved = b.readBoolean();
            List<Line> plan = new ArrayList<>(); for (int i = b.readVarInt(); i > 0; i--) plan.add(new Line(Cell.values()[b.readByte()], b.readItem(), b.readVarLong()));
            boolean can = b.readBoolean(); Component st = b.readComponent(); boolean busy = b.readBoolean(), warn = b.readBoolean();
            List<ItemStack> mach = new ArrayList<>(); for (int i = b.readVarInt(); i > 0; i--) mach.add(b.readItem());
            return new View(r, res, g, amount, ids, sv, most, isSaved, plan, can, st, busy, warn, mach);
        }
    }

    /** Opened as the Rune Core's Craft tab (Ch 13): the Core it was opened from, or null when opened at the Assembler. */
    @javax.annotation.Nullable public final BlockPos core;
    public AssemblerMenu(int id, Inventory inv, AssemblerBlockEntity be) { this(id, inv, be, null); }
    public AssemblerMenu(int id, Inventory inv, AssemblerBlockEntity be, @javax.annotation.Nullable BlockPos core) {
        super(Registry.ASSEMBLER_MENU.get(), id);
        this.be = be; this.pos = be.getBlockPos(); this.player = inv.player; this.core = core;
        java.util.Arrays.fill(ghost, ItemStack.EMPTY);
    }
    public static AssemblerMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        BlockPos p = buf.readBlockPos(); BlockPos c = buf.isReadable() && buf.readBoolean() ? buf.readBlockPos() : null;
        return new AssemblerMenu(id, inv, p, c);
    }
    private AssemblerMenu(int id, Inventory inv, BlockPos pos, BlockPos core) {
        super(Registry.ASSEMBLER_MENU.get(), id);
        this.be = null; this.pos = pos; this.player = inv.player; this.core = core;
        java.util.Arrays.fill(ghost, ItemStack.EMPTY);
    }

    @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player p) {
        if (be == null) return true;
        if (core != null && com.aof.industry.runecore.ScryingOrbItem.viewing(p, core)) return !be.isRemoved();   // through a Scrying Orb (Ch 15)
        BlockPos at = core != null ? core : pos;                         // from the Core's screen you stand at the Core, not the Assembler
        return !be.isRemoved() && p.distanceToSqr(at.getX() + .5, at.getY() + .5, at.getZ() + .5) <= 64;
    }

    // what the screen asks for
    @Override public boolean clickMenuButton(Player p, int id) {
        if (be == null) return false;
        switch (id) {
            case MINUS -> amount = Math.max(1, amount - 1);
            case PLUS -> amount = Math.min(MOST, amount + 1);
            case MINUS8 -> amount = Math.max(1, amount - 10);
            case PLUS8 -> amount = Math.min(MOST, amount == 1 ? 10 : amount + 10);
            case SAVE -> { if (recipe != null) be.toggleSaved(recipe); }
            case MAKE -> make();
            case CANCEL -> be.cancel();
            default -> {
                if (id >= FORGET_SAVED && id < FORGET_SAVED + 64) be.forgetSaved(id - FORGET_SAVED);
                else if (id >= PICK_SAVED && id < PICK_SAVED + 64) { var s = be.saved(); if (id - PICK_SAVED < s.size()) pick(s.get(id - PICK_SAVED)); }
                else return false;
            }
        }
        dirty = true; return true;
    }
    /** From JEI's transfer button or a saved recipe: crafting recipes keep their grid; a machine's inputs fill the grid in order. */
    public void pick(ResourceLocation id) {
        Optional<? extends Recipe<?>> r = be.getLevel().getRecipeManager().byKey(id);
        if (r.isEmpty() || !AssemblerSync.usable(r.get())) return;
        recipe = id;
        java.util.Arrays.fill(ghost, ItemStack.EMPTY);
        Recipe<?> rec = r.get();
        int w = rec instanceof ShapedRecipe s ? s.getWidth() : 3;
        List<Ingredient> in = new ArrayList<>();
        if (rec instanceof com.aof.industry.press.PressingRecipe pr) { for (var c : pr.inputs()) for (int k = 0; k < c.count(); k++) in.add(c.ingredient()); }
        else in.addAll(rec.getIngredients());
        for (int i = 0; i < in.size() && i < 9; i++) {
            ItemStack[] opts = in.get(i).getItems();
            if (opts.length > 0) ghost[(i / w) * 3 + i % w] = opts[0].copyWithCount(1);
        }
        dirty = true;
    }
    /** From the ghost grid: an item dragged in (or empty to clear); finds the recipe it now matches. */
    public void setGhost(int i, ItemStack s) {
        if (i < 0 || i >= 9) return;
        ghost[i] = s.isEmpty() ? ItemStack.EMPTY : s.copyWithCount(1);
        CraftingContainer g = CraftBook.grid();
        for (int k = 0; k < 9; k++) g.setItem(k, ghost[k].copy());
        recipe = be.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, g, be.getLevel()).map(Recipe::getId).orElse(null);
        dirty = true;
    }
    private void make() {
        Recipe<?> r = current();
        if (r == null) return;
        if (be.request(r.getResultItem(be.getLevel().registryAccess()).getItem(), amount, recipe, player)) amount = 1;
    }
    private Recipe<?> current() {
        if (recipe == null) return null;
        return be.getLevel().getRecipeManager().byKey(recipe).filter(AssemblerSync::usable).orElse(null);
    }

    /** Sends the plan twice a second while the screen is open, and at once after any change. */
    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (be == null || !(player instanceof ServerPlayer sp)) return;
        if (!dirty && ++age < 10) return;
        dirty = false; age = 0;
        Net.to(sp, new Net.AssemblerView(containerId, view()));
    }

    public View view() {
        var level = be.getLevel(); var regs = level.registryAccess();
        Recipe<?> r = current();
        ItemStack result = r == null ? ItemStack.EMPTY : r.getResultItem(regs).copy();
        boolean noMachine = r != null && !(r instanceof CraftingRecipe) && !be.canRun(recipe);
        List<ResourceLocation> ids = new ArrayList<>(); List<ItemStack> saved = new ArrayList<>();
        for (ResourceLocation id : be.saved()) {
            var sr = level.getRecipeManager().byKey(id);
            if (sr.isPresent()) { ids.add(id); saved.add(sr.get().getResultItem(regs).copy()); }
        }
        List<Line> lines = new ArrayList<>(); boolean can = false;
        if (r != null && !result.isEmpty() && !noMachine) {
            Planner.Plan<Item> plan = be.preview(result.getItem(), amount, recipe);
            can = plan.ok();
            plan.missing().forEach((k, n) -> lines.add(new Line(Cell.MISSING, new ItemStack(k), n)));
            Map<Item, Long> made = new LinkedHashMap<>();
            for (var st : plan.steps()) if (st.recipe().result() != result.getItem()) made.merge(st.recipe().result(), st.times() * st.recipe().makes(), Long::sum);
            made.forEach((k, n) -> lines.add(new Line(Cell.NEED, new ItemStack(k), n)));
            plan.uses().forEach((k, n) -> lines.add(new Line(Cell.HAVE, new ItemStack(k), n)));
        }
        boolean busy = be.job() != null;
        Component status; boolean warn = false;
        if (busy && be.state() == AssemblerBlockEntity.State.WAITING && !be.missing().isEmpty()) {
            var first = be.missing().entrySet().iterator().next();
            status = Component.translatable("gui.aof_industry.assembler.waiting", first.getValue(), new ItemStack(first.getKey()).getHoverName()); warn = true;
        } else if (busy && be.state() == AssemblerBlockEntity.State.MACHINE && be.missing().containsKey(net.minecraft.world.item.Items.COAL)) {
            status = Component.translatable("gui.aof_industry.assembler.no_fuel"); warn = true;
        } else if (busy && !be.stuck().isEmpty()) {
            status = Component.translatable("gui.aof_industry.assembler.stuck", be.stuck().getHoverName()); warn = true;
        } else if (busy) {
            status = Component.translatable("gui.aof_industry.assembler.making", Math.min(be.made(), be.job().amount()), be.job().amount(), new ItemStack(be.job().item()).getHoverName());
            if (!be.queue().isEmpty()) status = Component.translatable("gui.aof_industry.assembler.queued", status, be.queue().size());
        } else if (noMachine) { status = Component.translatable("gui.aof_industry.assembler.no_machine"); warn = true;
        } else if (r != null && !can) { status = Component.translatable("gui.aof_industry.assembler.missing_status"); warn = true; }
        else if (be.storage().size() == 0) { status = Component.translatable("gui.aof_industry.assembler.no_storage"); warn = true; }
        else status = Component.empty();
        return new View(recipe, result, List.of(ghost), amount, ids, saved, be.savedMost(), recipe != null && be.saved().contains(recipe),
                lines, can && be.queue().size() < AssemblerBlockEntity.QUEUE, status, busy, warn, machines());
    }
    /** The touching machines grouped by block: one icon each, its count as the stack size (spec: grouped by kind). */
    private List<ItemStack> machines() {
        List<ItemStack> out = new ArrayList<>();
        for (MachineBook.Machine m : be.storage().machines()) {
            ItemStack icon = new ItemStack(be.getLevel().getBlockState(m.pos()).getBlock());
            if (icon.isEmpty()) continue;
            ItemStack had = out.stream().filter(o -> ItemStack.isSameItem(o, icon)).findFirst().orElse(null);
            if (had != null) had.grow(1); else out.add(icon);
        }
        return out;
    }
}
