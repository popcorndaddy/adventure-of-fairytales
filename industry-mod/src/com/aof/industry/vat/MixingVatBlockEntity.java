package com.aof.industry.vat;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Mixing Vat holds and does (owner, 21 Dec 20:46 to 21:21; plan approved 21 Dec 21:21).
 * <ul>
 *   <li><b>Holds:</b> up to 9 stacks of ingredients, a tank (water, milk, Create's liquids; 4 buckets by default), or instead a
 *       potion counted in bottles; finished items (6 stacks); servings of a meal that need its bowl.</li>
 *   <li><b>In:</b> right-click with an item, drop it in, or pipe it in; buckets and bottles fill it.</li>
 *   <li><b>Out:</b> an empty hand takes finished items; a bottle, bowl or bucket takes potions, meals or liquid; sneaking with an
 *       empty hand takes back the last ingredient put in. Pipes take finished items, and potions or meals when bottles or bowls
 *       were piped in.</li>
 *   <li><b>Work:</b> brewing (VatRules: a brewing stand's cost), then whatever recipe the contents fit ({@link VatRecipes}). Heat
 *       only when the recipe needs it, from the block below ({@link #HEAT}).</li>
 *   <li><b>Show:</b> the paddle stirs while it works ({@link VatMotion}); smoke and brew take the colour of what it makes.</li>
 * </ul>
 */
public class MixingVatBlockEntity extends BlockEntity {
    public static final TagKey<Block> HEAT = BlockTags.create(new ResourceLocation(Industry.MODID, "vat_heat_sources"));
    public static final int INPUTS = 9, OUTPUTS = 6, EVENT_DONE = 1;

    private final long[] addedAt = new long[INPUTS];
    final ItemStackHandler inputs = new ItemStackHandler(INPUTS) {
        @Override protected void onContentsChanged(int slot) { if (level != null && !getStackInSlot(slot).isEmpty()) addedAt[slot] = level.getGameTime(); changed(); }
    };
    final ItemStackHandler outputs = new ItemStackHandler(OUTPUTS) { @Override protected void onContentsChanged(int slot) { changed(); } };
    final FluidTank tank = new FluidTank(4000) {
        @Override public boolean isFluidValid(FluidStack f) { return bottles == 0 && !VatRecipes.denied(f); }
        @Override protected void onContentsChanged() { changed(); }
    };
    /** A potion, one bottle of it, and how many bottles the vat holds; none while it holds a liquid. */
    private ItemStack brew = ItemStack.EMPTY; private int bottles;
    /** Brews left from blaze powder already used, as in a brewing stand. */
    private int blaze;
    /** A finished meal waiting for its container, and how many servings. */
    private ItemStack meal = ItemStack.EMPTY, mealContainer = ItemStack.EMPTY; private int servings;

    // the job in hand
    private VatRecipes.Job job; private ItemStack brewWith = ItemStack.EMPTY; private int progress, total;
    private String status = "empty"; private String savedJob = "";
    private boolean dirty = true;
    // what the client draws (synced)
    private long stirStart = -1, stirStop = -1; private double startAngle = VatMotion.FIRST_REST, restAngle = VatMotion.FIRST_REST;
    private int smoke = VatRecipes.STEAM, brewColour = -1; private boolean hot, dyeing;
    private int puffs;

    public MixingVatBlockEntity(BlockPos p, BlockState s) { super(Registry.MIXING_VAT_BE.get(), p, s); }

    // ---------------------------------------------------------------- what the renderer reads
    public MixingVatBlock.Mount mount() { return getBlockState().getValue(MixingVatBlock.MOUNT); }
    public ItemStack brew() { return brew; }
    public FluidStack fluid() { return tank.getFluid(); }
    /** How full it is, 0 to 1. */
    public float fill() {
        int cap = Math.max(1, tank.getCapacity());
        if (bottles > 0) return Math.min(1, bottles * VatRules.BOTTLE / (float) cap);
        if (servings > 0) return Math.min(1, 0.4f + servings / 64f);
        return Math.min(1, tank.getFluidAmount() / (float) cap);
    }
    public int smoke() { return smoke; }
    /** The colour the liquid is turning (a dye, a potion, broth), or -1 for the liquid's own. */
    public int brewColour() { return bottles > 0 ? PotionUtils.getColor(brew) : brewColour >= 0 ? brewColour : servings > 0 ? VatRecipes.BROTH : -1; }
    public boolean dyeing() { return dyeing; }
    public float progress(float pt) { return total <= 0 ? 0 : Math.min(1, (progress + pt) / total); }
    public boolean working() { return stirStart >= 0 && stirStop < 0; }
    public boolean hot() { return hot; }
    /** The paddle's pose now (VatMotion), with partial ticks. */
    public VatMotion.Pose paddle(float pt) {
        if (level == null || stirStart < 0) return VatMotion.pose(restAngle, 0, -1);
        double t = level.getGameTime() - stirStart + pt, ts = stirStop < 0 ? -1 : stirStop - stirStart;
        return VatMotion.pose(startAngle, t, ts);
    }
    /** A few ingredients floating in the brew, for the renderer. */
    public List<ItemStack> floating() {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < INPUTS && out.size() < 4; i++) if (!inputs.getStackInSlot(i).isEmpty()) out.add(inputs.getStackInSlot(i));
        return out;
    }
    public int signal() {
        int n = 0; for (int i = 0; i < OUTPUTS; i++) if (!outputs.getStackInSlot(i).isEmpty()) n++;
        return n > 0 || servings > 0 ? 15 : Math.round(fill() * 14);
    }

    // ---------------------------------------------------------------- hands
    /** A right-click; true when it did something. */
    boolean use(Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        if (held.isEmpty()) {
            if (p.isShiftKeyDown()) return takeBack(p);
            for (int i = 0; i < OUTPUTS; i++) if (!outputs.getStackInSlot(i).isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(p, outputs.extractItem(i, 64, false));
                level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3f, 1.2f);
                return true;
            }
            if (servings > 0 && !mealContainer.isEmpty()) { tell(p, "serve", mealContainer.getHoverName()); return true; }
            tellStatus(p); return true;
        }
        if (bottles > 0 && held.is(Items.GLASS_BOTTLE)) { pour(p, hand, brew.copy()); if (--bottles == 0) brew = ItemStack.EMPTY; brewChanged(); return true; }
        if (servings > 0 && !mealContainer.isEmpty() && ItemStack.isSameItem(held, mealContainer)) {
            pour(p, hand, meal.copyWithCount(1)); if (--servings == 0) { meal = ItemStack.EMPTY; mealContainer = ItemStack.EMPTY; } changed(); return true;
        }
        if (held.is(Items.GLASS_BOTTLE) && tank.getFluid().getFluid().isSame(Fluids.WATER) && tank.getFluidAmount() >= VatRules.BOTTLE) {
            tank.drain(VatRules.BOTTLE, IFluidHandler.FluidAction.EXECUTE);
            pour(p, hand, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)); return true;
        }
        if (held.getItem() instanceof PotionItem) return pourIn(p, hand, held);
        if (FluidUtil.getFluidHandler(held).isPresent()) {
            if (bottles > 0) { tell(p, "potion_first"); return true; }
            if (FluidUtil.interactWithFluidHandler(p, hand, tank)) return true;
            FluidStack in = FluidUtil.getFluidContained(held).orElse(FluidStack.EMPTY);
            if (!in.isEmpty()) { tell(p, VatRecipes.denied(in) ? "no_metal" : !tank.isEmpty() && !tank.getFluid().isFluidEqual(in) ? "other_liquid" : "full"); return true; }
        }
        ItemStack one = held.copy(); ItemStack left = ItemHandlerHelper.insertItemStacked(inputs, one, false);
        if (left.getCount() == one.getCount()) { tell(p, "full"); return true; }
        if (!p.getAbilities().instabuild) held.setCount(left.getCount());
        landed(0.25f, 1.4f);
        return true;
    }
    private boolean takeBack(Player p) {
        int last = -1;
        for (int i = 0; i < INPUTS; i++) if (!inputs.getStackInSlot(i).isEmpty() && (last < 0 || addedAt[i] >= addedAt[last])) last = i;
        if (last < 0) { tellStatus(p); return true; }
        ItemHandlerHelper.giveItemToPlayer(p, inputs.extractItem(last, 64, false));
        return true;
    }
    /** Fill the container in the player's hand: it becomes {@code filled}. */
    private void pour(Player p, InteractionHand hand, ItemStack filled) {
        ItemStack held = p.getItemInHand(hand);
        if (!p.getAbilities().instabuild) held.shrink(1);
        if (held.isEmpty()) p.setItemInHand(hand, filled); else ItemHandlerHelper.giveItemToPlayer(p, filled);
        level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1f);
    }
    /** A potion (or a bottle of water) poured into the vat. */
    private boolean pourIn(Player p, InteractionHand hand, ItemStack held) {
        boolean water = held.is(Items.POTION) && PotionUtils.getPotion(held) == Potions.WATER && !held.hasCustomHoverName();
        int cap = VatRules.bottles(tank.getCapacity());
        if (water && bottles == 0) {
            if (tank.fill(new FluidStack(Fluids.WATER, VatRules.BOTTLE), IFluidHandler.FluidAction.SIMULATE) < VatRules.BOTTLE) { tell(p, "full"); return true; }
            tank.fill(new FluidStack(Fluids.WATER, VatRules.BOTTLE), IFluidHandler.FluidAction.EXECUTE);
        } else {
            boolean same = bottles > 0 && ItemStack.isSameItemSameTags(brew, held.copyWithCount(1));
            if (!same && (bottles > 0 || !tank.isEmpty())) { tell(p, bottles > 0 ? "other_potion" : "liquid_first"); return true; }
            if (bottles >= cap) { tell(p, "full"); return true; }
            if (bottles++ == 0) brew = held.copyWithCount(1);
            brewChanged();
        }
        if (!p.getAbilities().instabuild) { held.shrink(1); ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(Items.GLASS_BOTTLE)); }
        level.playSound(null, worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1f);
        return true;
    }
    private void tell(Player p, String key, Object... args) { p.displayClientMessage(Component.translatable("message.aof_industry.vat." + key, args), true); }
    private void tellStatus(Player p) {
        if (job != null && status.equals("working")) tell(p, "working", job.outputs().isEmpty() ? job.fluidOut().getDisplayName() : job.outputs().get(0).stack().getHoverName());
        else if (!brewWith.isEmpty() && status.equals("working")) tell(p, "working", brewWith.getHoverName());
        else tell(p, status);
    }

    // ---------------------------------------------------------------- work
    public static void serverTick(Level l, BlockPos pos, BlockState s, MixingVatBlockEntity be) { be.tick(); }
    private void tick() {
        long now = level.getGameTime();
        if (tank.getCapacity() != ServerConfig.VAT_TANK.get()) tank.setCapacity(ServerConfig.VAT_TANK.get());
        if (ServerConfig.VAT_DROP_IN.get() && now % 5 == 0) catchDropped();
        boolean heat = heated();
        if (heat != hot) { hot = heat; sync(); }
        if (job == null && brewWith.isEmpty()) {
            if (!savedJob.isEmpty()) resume();
            else if (dirty || now % 40 == 0) { dirty = false; find(); }
        }
        boolean active = job != null || !brewWith.isEmpty();
        boolean needsHeat = job != null && job.heat();
        if (active && needsHeat && !heat) { status = "needs_heat"; stir(false); return; }
        if (!active) { stir(false); settle(now); return; }
        status = "working"; stir(true);
        if (++progress >= total) finish();
        if (now % 20 == 0) setChanged();
    }
    private void stir(boolean on) {
        long now = level.getGameTime();
        if (on && (stirStart < 0 || stirStop >= 0)) {
            if (stirStart >= 0) startAngle = VatMotion.restAngle(startAngle, stirStop - stirStart);   // picked up again mid-stop
            else startAngle = restAngle;
            stirStart = now; stirStop = -1; sync();
        } else if (!on && stirStart >= 0 && stirStop < 0) { stirStop = now; sync(); }
    }
    private void settle(long now) {
        if (stirStart >= 0 && stirStop >= 0 && now - stirStop > VatMotion.STOP) {
            restAngle = VatMotion.restAngle(startAngle, stirStop - stirStart); stirStart = stirStop = -1; sync();
        }
    }
    /** Heat from the block below: a lit campfire, fire, lava, magma, our hearths, a lit Blaze Burner (tag aof_industry:vat_heat_sources). */
    public boolean heated() {
        BlockState b = level.getBlockState(worldPosition.below());
        if (!b.is(HEAT)) return false;
        if (b.hasProperty(BlockStateProperties.LIT)) return b.getValue(BlockStateProperties.LIT);
        for (var e : b.getValues().entrySet()) if (e.getKey().getName().equals("blaze")) {
            String v = e.getValue().toString().toLowerCase(java.util.Locale.ROOT); return !v.equals("none") && !v.equals("smouldering");
        }
        return true;
    }
    /** Something goes in: a splash if there's liquid or a brew in it, a dull knock on the iron if it's dry (owner, 24 Dec). */
    private void landed(float volume, float pitch) {
        boolean wet = !tank.isEmpty() || bottles > 0;
        level.playSound(null, worldPosition, wet ? SoundEvents.GENERIC_SPLASH : SoundEvents.METAL_HIT, SoundSource.BLOCKS, wet ? volume : 0.5f, wet ? pitch : 1.1f);
    }
    private void catchDropped() {
        double rim = worldPosition.getY() + (16 + mount().dy()) / 16.0;
        AABB box = new AABB(worldPosition.getX() + .15, rim - .3, worldPosition.getZ() + .15, worldPosition.getX() + .85, rim + .6, worldPosition.getZ() + .85);
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box)) {
            ItemStack st = e.getItem(), left = ItemHandlerHelper.insertItemStacked(inputs, st.copy(), false);
            if (left.getCount() == st.getCount()) continue;
            if (left.isEmpty()) e.discard(); else e.setItem(left);
            landed(0.3f, 1.3f);
        }
    }

    /** What the vat holds, as the rules see it. */
    private List<VatRules.Have<ItemStack>> have() {
        List<VatRules.Have<ItemStack>> h = new ArrayList<>();
        for (int i = 0; i < INPUTS; i++) { ItemStack s = inputs.getStackInSlot(i); h.add(new VatRules.Have<>(s, s.getCount())); }
        return h;
    }
    private int count(java.util.function.Predicate<ItemStack> f) {
        int n = 0; for (int i = 0; i < INPUTS; i++) if (f.test(inputs.getStackInSlot(i))) n += inputs.getStackInSlot(i).getCount(); return n;
    }
    private void take(java.util.function.Predicate<ItemStack> f, int n) {
        for (int i = 0; i < INPUTS && n > 0; i++) if (f.test(inputs.getStackInSlot(i))) n -= inputs.extractItem(i, n, false).getCount();
    }

    /**
     * The next job. A recipe that uses two or more different ingredients wins over brewing (so a stew's sugar or a dough's
     * flour isn't brewed into a potion just because the vat holds water); otherwise brewing comes first.
     */
    private void find() {
        VatRules.Pick<VatRecipes.Job> pick = null;
        if (bottles == 0) {
            List<VatRules.Option<ItemStack, VatRecipes.Job>> options = new ArrayList<>();
            for (VatRecipes.Job j : VatRecipes.all(level.getRecipeManager(), level.registryAccess())) if (fluidOk(j)) options.add(new VatRules.Option<>(j.slots(), j));
            pick = VatRules.choose(have(), options);
        }
        if (pick != null && pick.recipe().slots().size() >= 2) { begin(pick.recipe()); return; }
        if (ServerConfig.VAT_BREWING.get() && findBrew()) return;
        if (pick != null) { begin(pick.recipe()); return; }
        status = empty() ? "empty" : "nothing";
    }
    private void begin(VatRecipes.Job j) { if (room(j, 1)) start(j); else status = "full"; }
    private boolean empty() { return count(s -> !s.isEmpty()) == 0 && tank.isEmpty() && bottles == 0; }
    private boolean fluidOk(VatRecipes.Job j) {
        if (j.fluid() == null) return j.slots().size() > 0;
        return j.fluid().fits().test(tank.getFluid()) && tank.getFluidAmount() >= j.fluid().amount();
    }
    /** Whether n runs' results fit. */
    private boolean room(VatRecipes.Job j, int n) {
        if (!j.fluidOut().isEmpty()) {
            FluidStack left = tank.getFluid().copy();
            if (j.fluid() != null && j.fluid().usedUp()) left.shrink(j.fluid().amount() * n);
            if (!left.isEmpty() && !left.isFluidEqual(j.fluidOut())) return false;
            if (left.getAmount() + j.fluidOut().getAmount() * n > tank.getCapacity()) return false;
        }
        for (VatRecipes.Out o : j.outputs()) {
            if (!j.container().isEmpty()) {
                if (servings > 0 && !ItemStack.isSameItemSameTags(meal, o.stack())) return false;
                if (servings + o.stack().getCount() * n > 64) return false;
                continue;
            }
            ItemStack all = o.stack().copyWithCount(o.stack().getCount() * n);
            for (int i = 0; i < OUTPUTS && !all.isEmpty(); i++) all = outputs.insertItem(i, all, true);
            if (!all.isEmpty()) return false;
        }
        return true;
    }
    private void start(VatRecipes.Job j) {
        job = j; brewWith = ItemStack.EMPTY; progress = 0; total = j.ticks();
        smoke = j.smoke(); brewColour = j.brew(); dyeing = j.kind() == VatRecipes.Kind.DYEING;
        savedJob = j.id().toString(); status = "working"; sync();
    }

    /** Brewing: an ingredient the brewing registry takes for the potion in the vat (or its water), enough of it and of fuel. */
    private boolean findBrew() {
        ItemStack base; int n;
        if (bottles > 0) { base = brew.copyWithCount(1); n = bottles; }
        else if (tank.getFluid().getFluid().isSame(Fluids.WATER) && VatRules.bottles(tank.getFluidAmount()) > 0) {
            base = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER); n = VatRules.bottles(tank.getFluidAmount());
        } else return false;
        ItemStack first = firstStep(base);
        if (!first.isEmpty()) {
            ItemStack in = first;
            int need = VatRules.brews(n), have = count(s -> ItemStack.isSameItemSameTags(s, in));
            if (have < need) { status = "more"; return true; }
            int powders = (int) Math.ceil(Math.max(0, need - blaze) / (double) VatRules.BREWS_PER_BLAZE);
            int spare = count(s -> s.is(Items.BLAZE_POWDER)) - (in.is(Items.BLAZE_POWDER) ? need : 0);
            if (spare < powders) { status = "needs_fuel"; return true; }
            job = null; brewWith = in.copyWithCount(1); progress = 0; total = ServerConfig.VAT_BREW_TICKS.get();
            ItemStack out = BrewingRecipeRegistry.getOutput(base, brewWith);
            smoke = PotionUtils.getColor(out); brewColour = smoke; dyeing = false;
            savedJob = "brew:" + ForgeRegistries.ITEMS.getKey(in.getItem()); status = "working"; sync();
            return true;
        }
        return false;
    }

    /**
     * Which ingredient to brew next (owner, 24 Dec: throw in everything a potion needs at once and it should know which potion you
     * mean). It tries every order of the different ingredients in the vat and takes the one that brews through the most of them,
     * so Nether Wart goes before a Golden Carrot (Night Vision, not a Mundane Potion); between equal ones it keeps Blaze Powder for
     * fuel and avoids ending on a Mundane or Thick Potion.
     */
    private ItemStack firstStep(ItemStack base) {
        List<ItemStack> kinds = new ArrayList<>();
        int fuelLeft = count(s -> s.is(Items.BLAZE_POWDER)) - (blaze > 0 ? 0 : 1);   // Blaze Powder the fire still needs stays fuel
        for (int i = 0; i < INPUTS; i++) {
            ItemStack in = inputs.getStackInSlot(i);
            if (in.is(Items.BLAZE_POWDER) && fuelLeft <= 0) continue;
            if (!in.isEmpty() && kinds.stream().noneMatch(k -> ItemStack.isSameItemSameTags(k, in)) && kinds.size() < 6) kinds.add(in.copyWithCount(1));
        }
        ItemStack[] best = {ItemStack.EMPTY}; int[] bestScore = {Integer.MIN_VALUE};
        search(base, kinds, new boolean[kinds.size()], 0, false, ItemStack.EMPTY, best, bestScore);
        return best[0];
    }
    private void search(ItemStack now, List<ItemStack> kinds, boolean[] used, int steps, boolean ateBlaze, ItemStack first, ItemStack[] best, int[] bestScore) {
        if (steps > 0) {
            var pot = PotionUtils.getPotion(now);
            boolean dull = pot == Potions.MUNDANE || pot == Potions.THICK || pot == Potions.WATER;
            int score = steps * 100 + (dull ? 0 : 50) + (ateBlaze ? 0 : 10);
            if (score > bestScore[0]) { bestScore[0] = score; best[0] = first; }
        }
        for (int k = 0; k < kinds.size(); k++) {
            if (used[k]) continue;
            ItemStack out = BrewingRecipeRegistry.getOutput(now, kinds.get(k));
            if (out.isEmpty()) continue;
            used[k] = true;
            search(out, kinds, used, steps + 1, ateBlaze || kinds.get(k).is(Items.BLAZE_POWDER), steps == 0 ? kinds.get(k) : first, best, bestScore);
            used[k] = false;
        }
    }

    private void finish() {
        if (!brewWith.isEmpty()) { finishBrew(); return; }
        VatRecipes.Job j = job;
        int runs = 0; List<VatRules.Have<ItemStack>> h = have(); FluidStack fluid = tank.getFluid().copy();
        do {
            int[] t = VatRules.take(h, j.slots());
            if (t == null || !room(j, runs + 1)) break;
            if (j.fluid() != null && (fluid.getAmount() < j.fluid().amount() || !j.fluid().fits().test(fluid))) break;
            for (int i = 0; i < t.length; i++) h.set(i, new VatRules.Have<>(h.get(i).key(), h.get(i).count() - t[i]));
            if (j.fluid() != null && j.fluid().usedUp()) fluid.shrink(j.fluid().amount());
            runs++;
        } while (j.batch() && runs < 64);
        if (runs == 0) { clearJob(); return; }                               // the contents changed under it
        for (int i = 0; i < INPUTS; i++) { int used = inputs.getStackInSlot(i).getCount() - h.get(i).count(); if (used > 0) inputs.extractItem(i, used, false); }
        if (j.fluid() != null && j.fluid().usedUp()) tank.drain(j.fluid().amount() * runs, IFluidHandler.FluidAction.EXECUTE);
        for (int r = 0; r < runs; r++) for (VatRecipes.Out o : j.outputs()) {
            if (o.chance() < 1 && level.random.nextFloat() >= o.chance()) continue;
            if (!j.container().isEmpty()) { if (servings == 0) { meal = o.stack().copyWithCount(1); mealContainer = j.container().copy(); } servings += o.stack().getCount(); continue; }
            ItemStack s = o.stack().copy();
            if (com.aof.industry.rune.SigilMark.on(level, worldPosition, com.aof.industry.rune.SigilType.PLENTY) && com.aof.industry.rune.Sigils.plenty(level, worldPosition)) s.grow(1);   // a Plenty Sigil
            for (int i = 0; i < OUTPUTS && !s.isEmpty(); i++) s = outputs.insertItem(i, s, false);
        }
        if (!j.fluidOut().isEmpty()) tank.fill(new FluidStack(j.fluidOut(), j.fluidOut().getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
        done(j.kind() == VatRecipes.Kind.COOKING ? 1 : 0);
        clearJob();
    }
    private void finishBrew() {
        ItemStack base; int n; boolean fromWater = bottles == 0;
        if (fromWater) { base = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER); n = VatRules.bottles(tank.getFluidAmount()); }
        else { base = brew.copyWithCount(1); n = bottles; }
        ItemStack out = n > 0 ? BrewingRecipeRegistry.getOutput(base, brewWith) : ItemStack.EMPTY;
        int need = VatRules.brews(n);
        ItemStack with = brewWith;
        int powders = (int) Math.ceil(Math.max(0, need - blaze) / (double) VatRules.BREWS_PER_BLAZE);
        int spare = count(s -> s.is(Items.BLAZE_POWDER)) - (with.is(Items.BLAZE_POWDER) ? need : 0);
        if (out.isEmpty() || count(s -> ItemStack.isSameItemSameTags(s, with)) < need || spare < powders) { clearJob(); return; }
        take(s -> ItemStack.isSameItemSameTags(s, with), need);
        take(s -> s.is(Items.BLAZE_POWDER), powders);
        blaze += powders * VatRules.BREWS_PER_BLAZE - need;
        if (fromWater) {   // the last drop under a bottle goes too (a bucket of 1000 mB is three bottles of 333, not three and a drip)
            int left = tank.getFluidAmount() - n * VatRules.BOTTLE;
            tank.drain(left < VatRules.BOTTLE ? tank.getFluidAmount() : n * VatRules.BOTTLE, IFluidHandler.FluidAction.EXECUTE);
        }
        brew = out.copyWithCount(1); bottles = n;
        level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 1f);
        done(2); clearJob(); brewChanged();
    }
    private void done(int kind) {
        level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_DONE, kind);
        if (kind != 2) level.playSound(null, worldPosition, kind == 1 ? SoundEvents.BUBBLE_COLUMN_BUBBLE_POP : SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5f, 0.9f);
        dirty = true;
    }
    private void clearJob() { job = null; brewWith = ItemStack.EMPTY; progress = total = 0; savedJob = ""; dirty = true; brewColour = -1; dyeing = false; sync(); }
    /** After loading: pick the saved job back up if the recipe still exists, else look again. */
    private void resume() {
        String id = savedJob; int p = progress; savedJob = "";
        if (id.startsWith("brew:")) { if (findBrew() && !brewWith.isEmpty()) progress = Math.min(p, total); return; }
        for (VatRecipes.Job j : VatRecipes.all(level.getRecipeManager(), level.registryAccess()))
            if (j.id().toString().equals(id)) { start(j); progress = Math.min(p, total); return; }
        dirty = true;
    }
    private void brewChanged() { changed(); sync(); }

    // ---------------------------------------------------------------- client
    @Override public boolean triggerEvent(int id, int param) {
        if (id == EVENT_DONE) { if (level != null && level.isClientSide) puffs = 8; return true; }
        return super.triggerEvent(id, param);
    }
    public static void clientTick(Level l, BlockPos pos, BlockState s, MixingVatBlockEntity be) {
        double rim = pos.getY() + (16 + be.mount().dy()) / 16.0, cx = pos.getX() + .5, cz = pos.getZ() + .5;
        int c = be.smoke();
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
        if ((be.working() && l.getGameTime() % 5 == 0) || be.puffs > 0) {
            if (be.puffs > 0) be.puffs--;
            l.addParticle(Registry.VAT_SMOKE.get(), cx + (l.random.nextDouble() - .5) * .4, rim, cz + (l.random.nextDouble() - .5) * .4, r, g, b);
        }
        if ((be.working() || be.hot()) && l.random.nextInt(be.hot() ? 6 : 14) == 0 && be.fill() > 0)
            l.addParticle(ParticleTypes.BUBBLE_POP, cx + (l.random.nextDouble() - .5) * .45, rim - .06, cz + (l.random.nextDouble() - .5) * .45, 0, 0.02, 0);
    }

    // ---------------------------------------------------------------- pipes and Create's fluid pipes
    private final IItemHandler pipeView = new IItemHandler() {
        @Override public int getSlots() { return INPUTS + OUTPUTS + 2; }
        @Override public ItemStack getStackInSlot(int s) {
            if (s < INPUTS) return inputs.getStackInSlot(s);
            if (s < INPUTS + OUTPUTS) return outputs.getStackInSlot(s - INPUTS);
            if (s == INPUTS + OUTPUTS) return bottles > 0 && count(x -> x.is(Items.GLASS_BOTTLE)) > 0 ? brew.copyWithCount(Math.min(bottles, count(x -> x.is(Items.GLASS_BOTTLE)))) : ItemStack.EMPTY;
            return servings > 0 && !mealContainer.isEmpty() && count(x -> ItemStack.isSameItem(x, mealContainer)) > 0 ? meal.copyWithCount(Math.min(servings, count(x -> ItemStack.isSameItem(x, mealContainer)))) : ItemStack.EMPTY;
        }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return s < INPUTS ? inputs.insertItem(s, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) {
            if (s < INPUTS) return ItemStack.EMPTY;                                // ingredients stay in
            if (s < INPUTS + OUTPUTS) return outputs.extractItem(s - INPUTS, n, sim);
            ItemStack have = getStackInSlot(s);
            int k = Math.min(n, have.getCount());
            if (k <= 0) return ItemStack.EMPTY;
            if (!sim) {
                if (s == INPUTS + OUTPUTS) { take(x -> x.is(Items.GLASS_BOTTLE), k); bottles -= k; if (bottles == 0) brew = ItemStack.EMPTY; brewChanged(); }
                else { ItemStack cont = mealContainer; take(x -> ItemStack.isSameItem(x, cont), k); servings -= k; if (servings == 0) { meal = ItemStack.EMPTY; mealContainer = ItemStack.EMPTY; } changed(); }
            }
            return have.copyWithCount(k);
        }
        @Override public int getSlotLimit(int s) { return 64; }
        @Override public boolean isItemValid(int s, ItemStack st) { return s < INPUTS; }
    };
    private LazyOptional<IItemHandler> items = LazyOptional.of(() -> pipeView);
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(() -> tank);
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) {
        if (c == ForgeCapabilities.ITEM_HANDLER) return items.cast();
        if (c == ForgeCapabilities.FLUID_HANDLER) return fluids.cast();
        return super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); items.invalidate(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); items = LazyOptional.of(() -> pipeView); fluids = LazyOptional.of(() -> tank); }

    // ---------------------------------------------------------------- breaking, saving, syncing
    /** Broken: ingredients and finished items drop; liquid, potion and unserved meals are lost, as with a cauldron. */
    void dropContents() {
        if (level == null || level.isClientSide) return;
        for (ItemStackHandler h : new ItemStackHandler[]{inputs, outputs})
            for (int i = 0; i < h.getSlots(); i++) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, h.getStackInSlot(i));
    }
    private void changed() { dirty = true; setChanged(); if (level != null && !level.isClientSide) sync(); }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Inputs", inputs.serializeNBT()); t.put("Outputs", outputs.serializeNBT());
        t.put("Tank", tank.writeToNBT(new CompoundTag()));
        if (bottles > 0) { t.put("Brew", brew.save(new CompoundTag())); t.putInt("Bottles", bottles); }
        t.putInt("Blaze", blaze);
        if (servings > 0) { t.put("Meal", meal.save(new CompoundTag())); t.put("MealContainer", mealContainer.save(new CompoundTag())); t.putInt("Servings", servings); }
        t.putString("Job", savedJob); t.putInt("Progress", progress); t.putInt("Total", total);
        t.putLong("StirStart", stirStart); t.putLong("StirStop", stirStop); t.putDouble("StartAngle", startAngle); t.putDouble("RestAngle", restAngle);
        t.putInt("Smoke", smoke); t.putInt("BrewColour", brewColour); t.putBoolean("Hot", hot); t.putBoolean("Dyeing", dyeing);
        ListTag added = new ListTag(); for (long a : addedAt) added.add(net.minecraft.nbt.LongTag.valueOf(a)); t.put("AddedAt", added);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        inputs.deserializeNBT(t.getCompound("Inputs")); outputs.deserializeNBT(t.getCompound("Outputs"));
        tank.readFromNBT(t.getCompound("Tank"));
        bottles = t.getInt("Bottles"); brew = bottles > 0 ? ItemStack.of(t.getCompound("Brew")) : ItemStack.EMPTY;
        blaze = t.getInt("Blaze");
        servings = t.getInt("Servings");
        meal = servings > 0 ? ItemStack.of(t.getCompound("Meal")) : ItemStack.EMPTY; mealContainer = servings > 0 ? ItemStack.of(t.getCompound("MealContainer")) : ItemStack.EMPTY;
        savedJob = t.getString("Job");                                                   // the server picks it back up on its next tick
        progress = t.getInt("Progress"); total = t.getInt("Total");
        stirStart = t.getLong("StirStart"); stirStop = t.getLong("StirStop"); startAngle = t.getDouble("StartAngle"); restAngle = t.getDouble("RestAngle");
        smoke = t.getInt("Smoke"); brewColour = t.getInt("BrewColour"); hot = t.getBoolean("Hot"); dyeing = t.getBoolean("Dyeing");
        ListTag added = t.getList("AddedAt", Tag.TAG_LONG);
        for (int i = 0; i < Math.min(INPUTS, added.size()); i++) addedAt[i] = ((net.minecraft.nbt.LongTag) added.get(i)).getAsLong();
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(1); }
}
