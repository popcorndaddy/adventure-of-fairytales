package com.aof.industry.assembler;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.aof.industry.anim.TransitMotion;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Assembler's controller (the middle bottom block). It takes crafting requests, plans them against the storage it reaches
 * ({@link StorageNet}, owner 20 Dec: by touching, the Sophisticated Storage route) and runs them one craft at a time: the first
 * takes 4 seconds with the full animation, each repeat about 1 second (owner, 20 Dec: "Faster after the first"). Parts made for a
 * chain wait inside it; finished items build up in the dome and go to storage when the request is done ("Show, then send to
 * storage"). Only plain items (no enchantments, damage or other data) are ever used as ingredients, so it never eats a
 * player's gear.
 */
public class AssemblerBlockEntity extends BlockEntity implements net.minecraft.world.MenuProvider {
    public static final int FIRST = 80, REPEAT = 20, SEND = 30, QUEUE = 8;
    /** When in a craft the items actually combine (the crystal's flash, motion.py 30-34). */
    public static final float FLASH = 30f / 80f;
    public enum State { IDLE, GATHERING, CRAFTING, MACHINE, WAITING, SENDING }
    public record Request(Item item, int amount, ResourceLocation recipe, UUID who) {}

    private UUID owner;
    private final List<ResourceLocation> saved = new ArrayList<>();
    private boolean listed;
    private final ArrayDeque<Request> queue = new ArrayDeque<>();
    private Request job;
    private int made;                                   // of the job's item, so far
    private Planner.Plan<Item> plan;
    private int stepAt, timesDone;
    private boolean repeat;
    private final List<ItemStack> held = new ArrayList<>();   // parts made for a chain, waiting to be used
    private Item domeItem = Items.AIR; private int domeCount;
    private Map<Item, Long> missing = new LinkedHashMap<>();
    private State state = State.IDLE;
    private int tick, length = FIRST, wait;
    private ItemStack showing = ItemStack.EMPTY;        // what the current craft makes, for the chamber
    private StorageNet reach; private int reachAge = 1000;
    private List<ItemStack> ingredients = List.of();   // the current craft's items, for the draw-in
    // client
    public int prevTick;
    public float ring, prevRing;                        // the rings' turn, added up from the motion's speed

    public AssemblerBlockEntity(BlockPos p, BlockState s) { super(Registry.ASSEMBLER_BE.get(), p, s); }

    // Machines an Assembler is using for a part right now, so a Rune Core doesn't take the part away first (Ch 13).
    private static final Map<net.minecraft.core.GlobalPos, Long> CLAIMED = new java.util.concurrent.ConcurrentHashMap<>();
    public static boolean claimed(Level level, BlockPos machine) {
        Long until = CLAIMED.get(net.minecraft.core.GlobalPos.of(level.dimension(), machine));
        return until != null && until > level.getGameTime();
    }
    private void claim(BlockPos machine) {
        long now = level.getGameTime();
        if (CLAIMED.size() > 4096) CLAIMED.values().removeIf(t -> t < now);
        CLAIMED.put(net.minecraft.core.GlobalPos.of(level.dimension(), machine), now + 40);
    }

    public Direction front() { return getBlockState().getValue(AssemblerBlock.FACING); }
    /** What this Assembler reaches, for the Inspector's Spectacles: the last walk if it's recent, else a fresh one. */
    public StorageNet reach() {
        if (reach == null || reachAge > 40) { reach = StorageNet.find(level, worldPosition, front()); reachAge = 0; }
        return reach;
    }
    public void setOwner(Player p) {
        owner = p.getUUID(); setChanged();
        if (level != null && level.getServer() != null) {
            AssemblerRecords.of(level.getServer()).placed(owner, new AssemblerRecords.Where(level.dimension(), worldPosition));
            if (p instanceof ServerPlayer sp) AssemblerSync.send(sp);
        }
    }
    public UUID owner() { return owner; }
    /** It's been broken: the player may build another (their saved recipes stay with them). */
    void forgetOwner() {
        if (owner == null || level == null || level.getServer() == null) return;
        AssemblerRecords.of(level.getServer()).removed(owner, new AssemblerRecords.Where(level.dimension(), worldPosition));
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(owner);
        if (p != null) AssemblerSync.send(p);
    }
    public State state() { return state; }
    public int tick() { return tick; }
    public int length() { return length; }
    public ItemStack showing() { return showing; }
    public List<ItemStack> ingredients() { return ingredients; }
    /** Which part of the motion is playing. */
    public com.aof.industry.anim.AssemblerMotion.Mode mode() {
        return switch (state) {
            case CRAFTING -> repeat ? com.aof.industry.anim.AssemblerMotion.Mode.REPEAT : com.aof.industry.anim.AssemblerMotion.Mode.FIRST;
            case SENDING -> com.aof.industry.anim.AssemblerMotion.Mode.SEND;
            default -> com.aof.industry.anim.AssemblerMotion.Mode.IDLE;
        };
    }
    public Item domeItem() { return domeItem; }
    public int domeCount() { return domeCount; }
    public boolean repeating() { return repeat; }
    public Request job() { return job; }
    public int made() { return made; }
    public Map<Item, Long> missing() { return missing; }
    public List<Request> queue() { return List.copyOf(queue); }

    /** The storage it reaches, looked for again at most every 2 seconds. */
    public StorageNet storage() {
        if (reach == null || reachAge > 40) { reach = StorageNet.find(level, worldPosition, front()); reachAge = 0; }
        return reach;
    }
    /** What storage holds that may be used, plus parts waiting inside. */
    public Map<Item, Long> stock() {
        Map<Item, Long> m = new HashMap<>();
        for (ItemStack s : storage().contents()) if (plain(s)) m.merge(s.getItem(), (long) s.getCount(), Long::sum);
        for (ItemStack s : held) m.merge(s.getItem(), (long) s.getCount(), Long::sum);
        return m;
    }
    static boolean plain(ItemStack s) { return !s.isEmpty() && !s.hasTag(); }

    /** Plans a request now, for the screen's Have / Need / Missing grid. */
    public Planner.Plan<Item> preview(Item item, int amount, ResourceLocation recipe) { return preview(item, amount, recipe, null); }
    /** With a player, the parts in the pouches they carry count too. */
    public Planner.Plan<Item> preview(Item item, int amount, ResourceLocation recipe, Player who) {
        Map<Item, Long> m = stock(); if (who != null) com.aof.industry.pouch.Pouches.stock(who).forEach((k, n) -> m.merge(k, n, Long::sum));
        return planner(item, recipe).plan(m, item, amount);
    }
    /** Moves the parts this request needs, and storage hasn't got, from the player's pouches into storage. */
    private void fromPouches(Item item, int amount, ResourceLocation recipe, Player who) {
        if (com.aof.industry.pouch.Pouches.stock(who).isEmpty()) return;
        Map<Item, Long> own = stock(); var plan = preview(item, amount, recipe, who); if (!plan.ok()) return;
        plan.uses().forEach((k, n) -> {
            long short_ = n - own.getOrDefault(k, 0L); if (short_ <= 0) return;
            ItemStack got = com.aof.industry.pouch.Pouches.take(who, s -> s.is(k) && !s.hasTag(), (int) Math.min(short_, 4096));
            while (!got.isEmpty()) { ItemStack one = got.split(got.getMaxStackSize()), left = storage().put(one, false); if (!left.isEmpty()) who.getInventory().placeItemBackInInventory(left); }
        });
    }
    /** A planner that tries the recipe the player picked first for the item itself (any recipe for the parts). */
    private Planner<Item> planner(Item target, ResourceLocation recipe) {
        Planner.Book<Item> book = book();
        return new Planner<>(k -> {
            List<Planner.Recipe<Item>> all = book.making(k);
            if (k != target || recipe == null) return all;
            List<Planner.Recipe<Item>> out = new ArrayList<>();
            for (var r : all) if (recipeOf(r).getId().equals(recipe)) out.add(0, r); else out.add(r);
            return out;
        });
    }
    /** Crafting-table recipes first, then what the touching machines can make. */
    private Planner.Book<Item> book() {
        CraftBook crafting = CraftBook.of(level);
        Map<Item, List<Planner.Recipe<Item>>> machines = MachineBook.book(level, storage().machines());
        return k -> {
            List<Planner.Recipe<Item>> a = crafting.making(k), b = machines.getOrDefault(k, List.of());
            if (b.isEmpty()) return a;
            List<Planner.Recipe<Item>> out = new ArrayList<>(a); out.addAll(b); return out;
        };
    }
    /** Whether a touching machine can run this machine recipe now. */
    public boolean canRun(ResourceLocation id) {
        for (var list : MachineBook.book(level, storage().machines()).values())
            for (var r : list) if (((MachineBook.Job) r.handle()).recipe().getId().equals(id)) return true;
        return false;
    }
    private static net.minecraft.world.item.crafting.Recipe<?> recipeOf(Planner.Recipe<Item> r) {
        return r.handle() instanceof CraftBook.Grid g ? g.recipe() : ((MachineBook.Job) r.handle()).recipe();
    }

    // saved recipes (up to the server setting; spec: 20). They belong to the owner (owner, 21 Dec), so JEI's button can add
    // to them from anywhere; an Assembler with no owner (placed by a machine or a command) keeps its own list.
    private AssemblerRecords records() { return owner != null && level != null && level.getServer() != null ? AssemblerRecords.of(level.getServer()) : null; }
    public List<ResourceLocation> saved() { var r = records(); return r != null ? r.saved(owner) : List.copyOf(saved); }
    public int savedMost() { return com.aof.industry.ServerConfig.ASSEMBLER_SAVED.get(); }
    public void toggleSaved(ResourceLocation id) {
        var r = records();
        if (r != null) r.toggle(owner, id, savedMost());
        else { if (!saved.remove(id) && saved.size() < savedMost()) saved.add(id); setChanged(); }
        tellOwner();
    }
    public void forgetSaved(int i) {
        var r = records();
        if (r != null) r.forget(owner, i);
        else if (i >= 0 && i < saved.size()) { saved.remove(i); setChanged(); }
        tellOwner();
    }
    private void tellOwner() {
        ServerPlayer p = owner == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (p != null) AssemblerSync.send(p);
    }

    @Override public net.minecraft.network.chat.Component getDisplayName() { return net.minecraft.network.chat.Component.translatable("block.aof_industry.assembler"); }
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, Player p) { return new AssemblerMenu(id, inv, this); }

    /** Adds a request; false if the queue is full or nothing makes it. */
    public boolean request(Item item, int amount, Player who) { return request(item, amount, null, who); }
    public boolean request(Item item, int amount, ResourceLocation recipe, Player who) {
        if (queue.size() >= QUEUE || amount <= 0 || book().making(item).isEmpty()) return false;
        fromPouches(item, Math.min(amount, AssemblerMenu.MOST), recipe, who);
        queue.add(new Request(item, Math.min(amount, AssemblerMenu.MOST), recipe, who.getUUID()));
        setChanged(); sync(); return true;
    }
    public void cancel() {
        if (job == null) return;
        sendHome(); job = null; plan = null; state = State.IDLE; tick = 0; showing = ItemStack.EMPTY; missing = new LinkedHashMap<>();
        setChanged(); sync();
    }

    public static void serverTick(Level l, BlockPos pos, BlockState s, AssemblerBlockEntity be) {
        be.reachAge++;
        var rec = be.records();
        if (rec != null && !be.listed) {                                     // Assemblers built before the records existed
            be.listed = true;
            if (rec.where(be.owner) == null) rec.placed(be.owner, new AssemblerRecords.Where(l.dimension(), pos));
            if (!be.saved.isEmpty()) { rec.adopt(be.owner, be.saved, be.savedMost()); be.saved.clear(); be.setChanged(); }
        }
        be.work();
    }
    public static void clientTick(Level l, BlockPos pos, BlockState s, AssemblerBlockEntity be) {
        be.prevTick = be.tick;
        be.tick++;                                                           // idle too: the bob and slow turn keep going
        var pose = com.aof.industry.anim.AssemblerMotion.at(be.mode(), be.tick);
        be.prevRing = be.ring; be.ring += 4 * (float) pose.rings();
        if (be.ring > 360000) { be.ring -= 360000; be.prevRing -= 360000; }
        if (pose.puff() || l.random.nextInt(90) == 0) be.puff(l, pose.puff() ? 3 : 1);
        for (Flight f : be.flights) {                                       // a faint violet trail of glints behind each floating item
            double t = l.getGameTime() - f.start(), D = f.length();
            if (t < TransitMotion.LIFT + TransitMotion.AIM || t > D - TransitMotion.ARRIVE - TransitMotion.SINK || ((long) t & 1) != 0) continue;
            var q = TransitMotion.at(t, new double[]{f.from().x, f.from().y, f.from().z}, new double[]{f.to().x, f.to().y, f.to().z});
            l.addParticle(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.75f, .55f, 1f), .5f),
                    q.x() + (l.random.nextDouble() - .5) * .15, q.y() + (l.random.nextDouble() - .5) * .15, q.z() + (l.random.nextDouble() - .5) * .15, 0, 0, 0);
        }
    }
    /** Smoke from both stacks (model 5 and 11 across, 39 up, 11 back). */
    private void puff(Level l, int n) {
        for (int k = 0; k < n; k++) for (double x : new double[]{5, 11}) {
            var w = world(x + (l.random.nextDouble() - .5), 39.2, 11 + (l.random.nextDouble() - .5));
            l.addParticle(Registry.RUNE_SMOKE.get(), w[0], w[1], w[2], 0, k * .004, 0);
        }
    }
    /** A point in the model's pixels (x 0..48 from the boiler end, z 0 at the glass) to world coordinates. */
    public double[] world(double mx, double my, double mz) {
        Direction f = front(), r = AssemblerBlock.right(f);
        double ax = (mx - 24) / 16, az = (mz - 8) / 16;                     // from the middle column's centre
        double x = worldPosition.getX() + .5 + r.getStepX() * ax - f.getStepX() * az;
        double z = worldPosition.getZ() + .5 + r.getStepZ() * ax - f.getStepZ() * az;
        return new double[]{x, worldPosition.getY() + my / 16, z};
    }

    private void work() {
        land();
        switch (state) {
            case IDLE -> { if (!queue.isEmpty()) start(queue.poll()); }
            case WAITING -> { if (++wait >= 40) { wait = 0; replan(); } }
            case MACHINE -> { if (++tick % 10 == 0) machineWork(); }
            case CRAFTING -> {
                tick++;
                if (tick == Math.round(length * FLASH)) { if (!craftOnce()) return; }
                if (tick >= length) next();
            }
            case SENDING -> { if (++tick >= SEND) finish(); }
            case GATHERING -> { if (--wait <= 0) { state = State.CRAFTING; tick = 0; sync(); } }
        }
    }

    private void start(Request r) {
        job = r; made = 0; repeat = false; domeItem = r.item(); domeCount = 0;
        replan();
    }
    /** Plans what's left of the job against what's there now. */
    private void replan() {
        landAll();
        reach = null;
        plan = planner(job.item(), job.recipe()).plan(stock(), job.item(), job.amount() - made);
        stepAt = 0; timesDone = 0;
        if (!plan.ok()) { missing = plan.missing(); state = State.WAITING; wait = 0; showing = ItemStack.EMPTY; }
        else { missing = new LinkedHashMap<>(); begin(); }
        setChanged(); sync();
    }
    private void begin() {
        if (stepAt >= plan.steps().size()) {
            state = State.SENDING; tick = 0; showing = ItemStack.EMPTY; ingredients = List.of();
            level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, .6f, 1.2f);
            sync(); return;
        }
        Planner.Step<Item> st = plan.steps().get(stepAt);
        showing = new ItemStack(st.recipe().result(), st.recipe().makes());
        if (st.recipe().handle() instanceof MachineBook.Job) {                // a machine makes this part: hand it over and wait
            state = State.MACHINE; tick = 0; sent = 0; got = 0; still = 0; ingredients = List.of(); sync(); return;
        }
        state = State.CRAFTING; tick = 0; length = repeat ? REPEAT : FIRST;
        List<ItemStack> in = new ArrayList<>();
        for (Item k : st.picks()) if (k != null && in.size() < 4 && in.stream().noneMatch(x -> x.is(k))) in.add(new ItemStack(k));
        ingredients = in;
        // owner, 25 Dec: you should see the ingredients float in from the Core or the chests before each new part is crafted. Only a
        // show: they're really taken at the craft, as before. The craft starts once the last one lands.
        if (timesDone == 0) {
            double[] w = world(24, 8, 8); Vec3 plate = new Vec3(w[0], w[1], w[2]); int longest = 0;
            for (ItemStack k : in) {
                boolean inside = false; for (ItemStack h : held) if (h.is(k.getItem())) { inside = true; break; }
                if (inside) continue;
                BlockPos from = storage().holding(x -> plain(x) && x.is(k.getItem()));
                if (from == null) continue;
                Flight f = new Flight(k.copy(), top(from), plate, level.getGameTime() + shows.size() * 3L, BlockPos.ZERO, false, 0);
                shows.add(f); longest = Math.max(longest, (int) Math.ceil(f.length()) + shows.size() * 3);
            }
            if (longest > 0) { state = State.GATHERING; wait = longest; }
        }
        sync();
    }
    private void next() {
        repeat = true;
        Planner.Step<Item> st = plan.steps().get(stepAt);
        if (++timesDone >= st.times()) { stepAt++; timesDone = 0; }
        begin();
    }

    // machine steps
    private long sent, got; private int still;
    /** Which machine is holding things up, for the screen (null when none). */
    private ItemStack stuck = ItemStack.EMPTY;
    public ItemStack stuck() { return stuck; }

    /** Every half second: collect finished items, keep fires lit, and send each machine more work. */
    private void machineWork() {
        Planner.Step<Item> st = plan.steps().get(stepAt);
        MachineBook.Job j = (MachineBook.Job) st.recipe().handle();
        long need = st.times() * st.recipe().makes(), before = got + sent;
        boolean any = false;
        for (MachineBook.Machine m : storage().machines()) {
            if (!MachineBook.canRun(level, m, j)) continue;
            BlockEntity be = level.getBlockEntity(m.pos());
            if (be == null) continue;
            any = true;
            if (!claimed(level, m.pos()) && !idle(be, m)) continue;          // walkthrough, 23 Dec: only a machine nobody else is using
            claim(m.pos());
            net.minecraftforge.items.IItemHandler in = side(be, m.kind().input()), out = side(be, m.kind().output());
            if (out != null) for (int i = 0; i < out.getSlots() && got < need; i++) {
                ItemStack s = out.getStackInSlot(i);
                if (!s.is(j.result().getItem())) continue;
                ItemStack took = out.extractItem(i, (int) Math.min(s.getCount(), need - got), false);
                if (!took.isEmpty()) { got += took.getCount(); launch(took, top(m.pos()), dome(), m.pos(), true, 0); }   // floats home
            }
            if (m.kind().fuel() != null) fuel(side(be, m.kind().fuel()), j);
            if (in != null && sent < st.times() && flights.stream().noneMatch(f -> !f.home() && f.machine().equals(m.pos())))
                sent += sendRuns(m, in, st.picks(), (int) Math.min(4, st.times() - sent));          // up to 4 runs float over together
        }
        if (got >= need && flights.isEmpty()) { stuck = ItemStack.EMPTY; stepAt++; timesDone = 0; begin(); setChanged(); return; }
        if (!any) { landAll(); replan(); return; }                       // the machine is gone or can't run it any more
        still = got + sent == before ? still + 10 : 0;
        ItemStack now = still >= 1200 ? new ItemStack(level.getBlockState(storage().machines().stream().filter(m -> MachineBook.canRun(level, m, j)).findFirst().get().pos()).getBlock()) : ItemStack.EMPTY;
        if (!ItemStack.isSameItem(now, stuck)) { stuck = now; sync(); }
        setChanged();
    }
    /** A machine with nothing in it, so the Assembler doesn't take over one a player or a pipe is feeding. */
    private static boolean idle(BlockEntity be, MachineBook.Machine m) {
        for (var h : new net.minecraftforge.items.IItemHandler[]{side(be, m.kind().input()), side(be, m.kind().output())})
            if (h != null) for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) return false;
        return true;
    }
    private static net.minecraftforge.items.IItemHandler side(BlockEntity be, Direction d) {
        if (be instanceof com.aof.industry.machine.MachineBlockEntity) return com.aof.industry.pipe.PipeAccess.of(be, d == null ? Direction.UP : d);
        return be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, d).orElse(null);
    }
    /** Up to {@code most} runs' items for one machine, all or nothing per run, taken from storage and sent floating to it
     *  (one floating item per kind). They go in when they land. Returns how many runs went. */
    private int sendRuns(MachineBook.Machine m, net.minecraftforge.items.IItemHandler in, List<Item> picks, int most) {
        Map<Item, Integer> one = new LinkedHashMap<>();
        for (Item k : picks) if (k != null) one.merge(k, 1, Integer::sum);
        int runs = 0;
        for (; runs < most; runs++) {                                   // how many runs fit and are in stock
            boolean fits = true;
            for (var e : one.entrySet()) {
                int n = e.getValue() * (runs + 1);
                if (has(e.getKey()) < n) { if (runs == 0) replan(); fits = false; break; }
                if (!net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(in, new ItemStack(e.getKey(), n), true).isEmpty()) { fits = false; break; }
            }
            if (!fits) break;
        }
        boolean first = true;
        for (var e : one.entrySet()) {
            if (runs == 0) break;
            BlockPos from = storage().holding(s -> plain(s) && s.is(e.getKey()));
            ItemStack go = ItemStack.EMPTY;
            for (int i = 0; i < e.getValue() * runs; i++) { ItemStack o = takeOne(e.getKey()); if (go.isEmpty()) go = o; else go.grow(o.getCount()); }
            launch(go, from == null ? dome() : top(from), top(m.pos()), m.pos(), false, first ? runs : 0); first = false;
        }
        return runs;
    }

    // floating items (owner, 22 Dec: approved look; anim/TransitMotion)
    /** An item floating from storage to a machine, or a machine's result floating home to the dome. {@code runs}: the runs it
     *  carries (counted on one floating item of each send, so a send that can't go in is sent again). */
    public record Flight(ItemStack stack, Vec3 from, Vec3 to, long start, BlockPos machine, boolean home, int runs) {
        public double length() { return TransitMotion.duration(from.distanceTo(to)); }
    }
    private final List<Flight> flights = new ArrayList<>();
    /** Ingredients floating in only to be seen (begin()); they put nothing anywhere when they land. */
    private final List<Flight> shows = new ArrayList<>();
    public List<Flight> flights() { return flights; }
    private static Vec3 top(BlockPos p) { return new Vec3(p.getX() + .5, p.getY() + 1, p.getZ() + .5); }
    /** The top of the output dome's lid (model 40 across, 21 up, 8 back). */
    private Vec3 dome() { double[] w = world(40, 21, 8); return new Vec3(w[0], w[1], w[2]); }
    private void launch(ItemStack s, Vec3 from, Vec3 to, BlockPos machine, boolean home, int runs) {
        if (s.isEmpty()) return;
        flights.add(new Flight(s, from, to, level.getGameTime(), machine, home, runs)); setChanged(); sync();
    }
    /** Every tick: what has landed goes in (or, home, to the job); a send that no longer fits waits inside to go again. */
    private void land() {
        if (!shows.isEmpty()) shows.removeIf(f -> level.getGameTime() - f.start() >= f.length());
        if (flights.isEmpty()) return;
        long now = level.getGameTime(); boolean any = false;
        for (var it = flights.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            if (now - f.start() < f.length()) continue;
            it.remove(); any = true;
            if (f.home()) { if (plan != null && stepAt < plan.steps().size()) deliver(plan.steps().get(stepAt), f.stack()); else keep(f.stack()); continue; }
            ItemStack left = f.stack();
            for (MachineBook.Machine m : storage().machines()) {
                if (!m.pos().equals(f.machine())) continue;
                BlockEntity be = level.getBlockEntity(m.pos());
                var in = be == null ? null : side(be, m.kind().input());
                if (in != null) left = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(in, left, false);
            }
            if (!left.isEmpty()) { keep(left); if (f.runs() > 0) sent = Math.max(0, sent - f.runs()); }
        }
        if (any) { setChanged(); sync(); }
    }
    /** Puts everything in the air down at once (the job changed, the Assembler is saving or being broken). */
    private void landAll() {
        for (Flight f : flights) keep(f.stack());
        if (!flights.isEmpty()) { flights.clear(); setChanged(); sync(); }
    }
    /** Keeps a firebox going: when it's empty, one piece of fuel from storage (never something the plan needs). */
    private void fuel(net.minecraftforge.items.IItemHandler f, MachineBook.Job j) {
        if (f == null) return;
        for (int i = 0; i < f.getSlots(); i++) if (!f.getStackInSlot(i).isEmpty()) return;
        ItemStack pick = ItemStack.EMPTY; int best = 0;
        for (ItemStack s : storage().contents()) {
            if (!plain(s) || plan.uses().containsKey(s.getItem())) continue;
            int burn = net.minecraftforge.common.ForgeHooks.getBurnTime(s, null);
            if (burn > best && !s.hasCraftingRemainingItem()) { best = burn; pick = s; }
        }
        if (pick.isEmpty()) { missing = new LinkedHashMap<>(Map.of(Items.COAL, 1L)); return; }
        Item k = pick.getItem();
        if (!net.minecraftforge.items.ItemHandlerHelper.insertItem(f, new ItemStack(k), true).isEmpty()) return;
        ItemStack one = storage().take(s -> plain(s) && s.is(k), 1, false);
        keep(net.minecraftforge.items.ItemHandlerHelper.insertItem(f, one, false));
        if (missing.containsKey(Items.COAL)) missing = new LinkedHashMap<>();
    }
    private void deliver(Planner.Step<Item> st, ItemStack s) {
        boolean last = stepAt == plan.steps().size() - 1;
        if (last && s.is(job.item())) { domeCount += s.getCount(); made += s.getCount(); sync(); }
        else keep(s);
    }

    /** Takes one craft's items, makes it, and puts the result where it belongs. False (and waits) if something went missing. */
    private boolean craftOnce() {
        Planner.Step<Item> st = plan.steps().get(stepAt);
        CraftBook.Grid grid = (CraftBook.Grid) st.recipe().handle();
        Map<Item, Integer> need = new LinkedHashMap<>();
        for (Item k : st.picks()) if (k != null) need.merge(k, 1, Integer::sum);
        for (var e : need.entrySet()) if (has(e.getKey()) < e.getValue()) { replan(); return false; }
        List<ItemStack> cells = new ArrayList<>();
        for (Item k : st.picks()) cells.add(k == null ? ItemStack.EMPTY : takeOne(k));
        CraftingContainer g = CraftBook.grid();
        CraftBook.fill(g, grid, cells);
        if (!grid.recipe().matches(g, level)) {                         // shouldn't happen; give everything back
            for (ItemStack c : cells) keep(c);
            missing = new LinkedHashMap<>(); state = State.WAITING; wait = 0; sync(); return false;
        }
        ItemStack out = grid.recipe().assemble(g, level.registryAccess());
        level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, repeat ? .5f : .9f, .9f + level.random.nextFloat() * .2f);
        for (ItemStack left : CraftBook.leftovers(grid, g)) if (!left.isEmpty()) keep(storage().put(left, false));
        boolean last = stepAt == plan.steps().size() - 1;
        if (last && out.is(job.item())) { domeCount += out.getCount(); made += out.getCount(); }
        else keep(out);
        setChanged(); sync();
        return true;
    }
    private long has(Item k) {
        long n = storage().count(s -> plain(s) && s.is(k));
        for (ItemStack s : held) if (s.is(k)) n += s.getCount();
        return n;
    }
    /** Parts made inside are used first, then storage. */
    private ItemStack takeOne(Item k) {
        for (ItemStack s : held) if (s.is(k) && !s.isEmpty()) { ItemStack one = s.split(1); held.removeIf(ItemStack::isEmpty); return one; }
        return storage().take(s -> plain(s) && s.is(k), 1, false);
    }
    private void keep(ItemStack s) {
        if (s.isEmpty()) return;
        for (ItemStack h : held) if (ItemStack.isSameItemSameTags(h, s)) { h.grow(s.getCount()); return; }
        held.add(s.copy());
    }

    private void finish() {
        int n = domeCount; Item what = domeItem;
        sendHome();
        ServerPlayer who = job.who() == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(job.who());
        if (who != null) com.aof.industry.Net.to(who, new com.aof.industry.Net.AssemblerDone(new ItemStack(what), n));
        job = null; plan = null; state = State.IDLE; tick = 0; showing = ItemStack.EMPTY; repeat = false;
        setChanged(); sync();
    }
    /** The dome's items and any spare parts go to storage; what doesn't fit pops out in front. */
    private void sendHome() {
        List<ItemStack> out = new ArrayList<>();
        int n = domeCount;
        while (n > 0) { int k = Math.min(n, domeItem.getMaxStackSize()); out.add(new ItemStack(domeItem, k)); n -= k; }
        out.addAll(held); held.clear(); domeCount = 0;
        BlockPos drop = worldPosition.relative(front());
        for (ItemStack s : out) {
            ItemStack left = storage().put(s, false);
            if (!left.isEmpty()) Containers.dropItemStack(level, drop.getX() + .5, drop.getY() + .3, drop.getZ() + .5, left);
        }
    }
    public void spill() {
        landAll();
        BlockPos p = worldPosition;
        int n = domeCount;
        while (n > 0) { int k = Math.min(n, domeItem.getMaxStackSize()); Containers.dropItemStack(level, p.getX() + .5, p.getY() + .5, p.getZ() + .5, new ItemStack(domeItem, k)); n -= k; }
        for (ItemStack s : held) Containers.dropItemStack(level, p.getX() + .5, p.getY() + .5, p.getZ() + .5, s);
        held.clear(); domeCount = 0;
    }

    // saving and syncing
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (owner != null) t.putUUID("Owner", owner);
        ListTag q = new ListTag();
        if (job != null) q.add(req(job));
        for (Request r : queue) q.add(req(r));
        t.put("Queue", q);
        t.putInt("Made", made);
        ListTag sv = new ListTag(); for (ResourceLocation id : saved) sv.add(net.minecraft.nbt.StringTag.valueOf(id.toString())); t.put("Saved", sv);
        ListTag h = new ListTag(); for (ItemStack s : held) h.add(s.save(new CompoundTag()));
        for (Flight f : flights) h.add(f.stack().save(new CompoundTag()));   // anything in the air is kept as held
        t.put("Held", h);
        t.putString("Dome", BuiltInRegistries.ITEM.getKey(domeItem).toString()); t.putInt("DomeCount", domeCount);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null;
        queue.clear(); job = null; state = State.IDLE;
        for (Tag e : t.getList("Queue", Tag.TAG_COMPOUND)) { Request r = req((CompoundTag) e); if (r != null) queue.add(r); }
        held.clear(); for (Tag e : t.getList("Held", Tag.TAG_COMPOUND)) held.add(ItemStack.of((CompoundTag) e));
        domeItem = BuiltInRegistries.ITEM.get(new ResourceLocation(t.getString("Dome"))); domeCount = t.getInt("DomeCount");
        made = t.getInt("Made");
        saved.clear(); for (Tag e : t.getList("Saved", Tag.TAG_STRING)) { ResourceLocation id = ResourceLocation.tryParse(e.getAsString()); if (id != null) saved.add(id); }
        if (made > 0 && !queue.isEmpty()) {                                // carry on the job that was running
            Request r = queue.poll(); job = r; repeat = true; state = State.WAITING; wait = 39;
        }
    }
    private static CompoundTag req(Request r) {
        CompoundTag c = new CompoundTag();
        c.putString("Item", BuiltInRegistries.ITEM.getKey(r.item()).toString()); c.putInt("Amount", r.amount());
        if (r.recipe() != null) c.putString("Recipe", r.recipe().toString());
        if (r.who() != null) c.putUUID("Who", r.who());
        return c;
    }
    private static Request req(CompoundTag c) {
        Item i = BuiltInRegistries.ITEM.get(new ResourceLocation(c.getString("Item")));
        return i == Items.AIR ? null : new Request(i, c.getInt("Amount"), c.contains("Recipe") ? ResourceLocation.tryParse(c.getString("Recipe")) : null, c.hasUUID("Who") ? c.getUUID("Who") : null);
    }

    private CompoundTag syncTag() {
        CompoundTag t = new CompoundTag();
        t.putString("State", state.name()); t.putInt("Tick", tick); t.putInt("Length", length); t.putBoolean("Repeat", repeat);
        t.put("Showing", showing.save(new CompoundTag()));
        ListTag in = new ListTag(); for (ItemStack i : ingredients) in.add(i.save(new CompoundTag())); t.put("In", in);
        t.putString("Dome", BuiltInRegistries.ITEM.getKey(domeItem).toString()); t.putInt("DomeCount", domeCount);
        ListTag fl = new ListTag();
        for (Flight f : concat(flights, shows)) {
            CompoundTag c = new CompoundTag(); c.put("Item", f.stack().save(new CompoundTag())); c.putLong("Start", f.start());
            c.putDouble("FX", f.from().x); c.putDouble("FY", f.from().y); c.putDouble("FZ", f.from().z);
            c.putDouble("TX", f.to().x); c.putDouble("TY", f.to().y); c.putDouble("TZ", f.to().z); fl.add(c);
        }
        t.put("Flights", fl);
        return t;
    }
    private static List<Flight> concat(List<Flight> a, List<Flight> b) { List<Flight> o = new ArrayList<>(a); o.addAll(b); return o; }
    private void readSync(CompoundTag t) {
        if (!t.contains("State")) return;                                   // the server's own save has no animation state
        State s = State.valueOf(t.getString("State"));
        boolean moving = s == State.CRAFTING || s == State.SENDING;
        boolean restart = s != state || (moving && (t.getInt("Tick") < tick - 2 || t.getInt("Tick") > tick + 2));
        state = s; if (restart) { tick = t.getInt("Tick"); prevTick = tick; }
        length = t.getInt("Length"); repeat = t.getBoolean("Repeat");
        showing = ItemStack.of(t.getCompound("Showing"));
        List<ItemStack> in = new ArrayList<>(); for (Tag e : t.getList("In", Tag.TAG_COMPOUND)) in.add(ItemStack.of((CompoundTag) e)); ingredients = in;
        domeItem = BuiltInRegistries.ITEM.get(new ResourceLocation(t.getString("Dome"))); domeCount = t.getInt("DomeCount");
        flights.clear();
        for (Tag e : t.getList("Flights", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            flights.add(new Flight(ItemStack.of(c.getCompound("Item")), new Vec3(c.getDouble("FX"), c.getDouble("FY"), c.getDouble("FZ")),
                    new Vec3(c.getDouble("TX"), c.getDouble("TY"), c.getDouble("TZ")), c.getLong("Start"), BlockPos.ZERO, false, 0));
        }
    }
    @Override public CompoundTag getUpdateTag() { return syncTag(); }
    @Override public void handleUpdateTag(CompoundTag t) { readSync(t); }
    /** Owner, 25 Dec: the craft's items and the middle case never showed anything. Updates sent while you watch came in through
     *  load(), which reads the saved job and resets the animation to idle; they now go to readSync like the first update does. */
    @Override public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) readSync(pkt.getTag());
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this, be -> ((AssemblerBlockEntity) be).syncTag()); }
    private void sync() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    /** The moving parts reach the whole structure and its smoke. */
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        var box = new net.minecraft.world.phys.AABB(worldPosition).inflate(2, 0, 2).expandTowards(0, 2.5, 0);
        for (Flight f : flights) box = box.minmax(new net.minecraft.world.phys.AABB(f.from(), f.to()).inflate(1, 2.5, 1));   // and whatever is floating
        return box;
    }

    public void open(ServerPlayer p) { net.minecraftforge.network.NetworkHooks.openScreen(p, this, b -> { b.writeBlockPos(worldPosition); b.writeBoolean(false); }); }
    /** Opens this Assembler as a Rune Core's Craft tab (Ch 13), with a recipe already picked if one is given. */
    public void openFromCore(ServerPlayer p, BlockPos core, @javax.annotation.Nullable ResourceLocation recipe) {
        net.minecraftforge.network.NetworkHooks.openScreen(p, new net.minecraft.world.SimpleMenuProvider(
                (id, inv, who) -> { var m = new AssemblerMenu(id, inv, this, core); if (recipe != null) m.pick(recipe); return m; },
                net.minecraft.network.chat.Component.translatable("gui.aof_industry.core.craft")),
                b -> { b.writeBlockPos(worldPosition); b.writeBoolean(true); b.writeBlockPos(core); });
    }
}
