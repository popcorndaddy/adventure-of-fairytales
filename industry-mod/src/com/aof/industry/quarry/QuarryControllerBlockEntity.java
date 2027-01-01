package com.aof.industry.quarry;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The Quarry Controller (Chapter 14, owner approved 23 Dec): the block you right-click to run the Arcane Quarry. Its screen sets
 * the width, length and depth (or down to bedrock), holds the pickaxe and up to four upgrades, has Show area, Start and Stop, and a
 * Ignore List of things to throw away. The area lies out from its back, and while the area shows it draws the box, the centre
 * and where any missing pillar goes. Running, its pickaxes (more and faster with better pillars) swing at each block,
 * the blocks' drops twirl up through the light, and they float on to the Rune Core when a pillar is in its range. With no Core they
 * go into a container touching the controller. With neither it won't start, and it stops when that container is full (owner,
 * 23 Dec: its old hidden store made items look as if they vanished, so it was removed). Each block takes
 * Resonance from tanks of it near the controller (or near the Core).
 */
public class QuarryControllerBlockEntity extends BlockEntity implements MenuProvider {
    public enum Status { READY, PILLARS, NO_PICK, PICK_WORN, NO_STORAGE, NO_POWER, FULL, DIGGING, DONE, TOO_BIG;
        public String key() { return "screen.aof_industry.quarry.status." + name().toLowerCase(java.util.Locale.ROOT); } }
    /** The eight common blocks the Filter can throw away, in the screen's order; ticked by default: stone, deepslate, dirt, andesite, tuff. */
    /** Which way it digs: down from a floor, up from a ceiling, or ahead into a wall. */
    public enum Dig { DOWN, UP, AHEAD; public String key() { return "screen.aof_industry.quarry.dig." + name().toLowerCase(java.util.Locale.ROOT); } }
    /** The ignore list it starts with (walkthrough, 23 Dec: a list like Mekanism's Digital Miner). An entry is an item id, a tag
     *  ({@code #forge:stone}) or a mod ({@code @create}). */
    public static final List<String> DEFAULT_IGNORE = List.of("#forge:cobblestone", "#forge:stone", "#minecraft:dirt", "minecraft:tuff");
    public static final int MOST_IGNORED = 32;
    /** A pickaxe at work on {@code target}, the cell (i, j, k) of the area. */
    public record Pick(BlockPos target, long start, int strikes, int i, int j, int k) {}
    public record Flight(ItemStack stack, Vec3 from, Vec3 to, long start, boolean toCore) {
        public long lands() { return start + (long) com.aof.industry.anim.TransitMotion.duration(from.distanceTo(to)); }
    }

    int width = 7, length = 6, depth = 8, offset = 2;
    Dig dig = Dig.DOWN;
    final List<String> ignore = new ArrayList<>(DEFAULT_IGNORE);
    private int wearCount;
    boolean bedrock, show = true, running;
    int ci = 1, cj = 1, ck = 0;
    Status status = Status.READY;
    private int pillarsPlaced;
    private final List<Pick> picks = new ArrayList<>();
    private final List<Flight> flights = new ArrayList<>();
    private float xp;
    /** Who pressed Start (they get the done notes), what it has mined this run, and the last status they were told of. */
    @Nullable private java.util.UUID starter; private int mined; private Status told = Status.READY, lastNote; private long lastNoteAt = -100000;
    /** 0 the pickaxe, 1 to 4 the upgrades. */
    final ItemStackHandler tools = new ItemStackHandler(5) {
        @Override public boolean isItemValid(int slot, ItemStack s) {
            if (slot == 0) return s.getItem() instanceof net.minecraft.world.item.PickaxeItem;
            return s.is(Registry.SPEED_UPGRADE.get()) || s.is(Registry.EFFICIENCY_UPGRADE.get());
        }
        @Override public int getSlotLimit(int slot) { return slot == 0 ? 1 : QuarryRules.MOST_EACH; }
        /** Owner, 25 Dec: up to four of each upgrade, and no more once there are four (in any of the slots). */
        @Override public ItemStack insertItem(int slot, ItemStack s, boolean simulate) {
            if (slot == 0 || s.isEmpty()) return super.insertItem(slot, s, simulate);
            int room = QuarryRules.MOST_EACH - count(s.getItem());
            if (room <= 0) return s;
            if (s.getCount() <= room) return super.insertItem(slot, s, simulate);
            ItemStack left = super.insertItem(slot, s.copyWithCount(room), simulate);
            return s.copyWithCount(s.getCount() - room + left.getCount());
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); sync(); }
    };

    public QuarryControllerBlockEntity(BlockPos p, BlockState s) { super(Registry.QUARRY_CONTROLLER_BE.get(), p, s); }

    public int width() { return width; } public int length() { return length; } public int depth() { return depth; }
    public int offset() { return offset; } public Dig dig() { return dig; } public List<String> ignoreList() { return ignore; }
    public boolean bedrock() { return bedrock; } public boolean showing() { return show; } public boolean running() { return running; }
    public List<Pick> picks() { return picks; } public List<Flight> flights() { return flights; }
    public ItemStack pickaxe() { return tools.getStackInSlot(0); }
    public void setPickaxe(ItemStack s) { tools.setStackInSlot(0, s); }
    public Status status() { return status; } public int layer() { return ck; }
    public int pillarsPlaced() { return pillarsPlaced; }
    private double owed; private int sealed = Integer.MIN_VALUE;      // part of a Resonance not yet paid; the last layer sealed
    /** The tier of the pillars standing: the weakest one counts. 0 with none. */
    public int tier() {
        int t = 3; boolean any = false; QuarryRules.Area ar = area(); int[][] p = ar.pillars(); boolean[] there = pillarsThere(ar);
        for (int i = 0; i < 4; i++) if (there[i] && level.getBlockState(pos(p[i])).getBlock() instanceof QuarryPillarBlock b) { t = Math.min(t, b.tier); any = true; }
        return any ? t : 0;
    }
    public int pickaxes() { return ServerConfig.PILLAR_PICKAXES[tier()].get(); }
    private static int widest() { int m = 1; for (var v : ServerConfig.PILLAR_AREA) m = Math.max(m, v.get()); return m; }
    private boolean tooBig() { int m = ServerConfig.PILLAR_AREA[tier()].get(); return width > m || length > m; }

    // ---- the area -------------------------------------------------------------------------------------------------------------
    /** The way the area lies from the controller: straight out from its back (away from whoever placed it). */
    public Direction ahead() {
        BlockState s = getBlockState();
        return s.hasProperty(QuarryControllerBlock.FACING) ? s.getValue(QuarryControllerBlock.FACING).getOpposite() : Direction.NORTH;
    }
    /** The area (walkthrough, 23 Dec: the controller goes down first and sets the area; the outline shows where the four pillars
     *  go, and pillars only count there). The nearest pillars stand {@code offset} blocks out from the controller's back, centred
     *  on it, level with it. Digging down or up, the area lies flat, its length running away from the controller; digging ahead,
     *  it stands upright like a wall face and its length runs up. */
    public QuarryRules.Area area() {
        Direction ahead = ahead(), side = ahead.getClockWise();
        BlockPos a = worldPosition.relative(ahead, offset).relative(side, -((width + 1) / 2));
        if (dig == Dig.AHEAD) return new QuarryRules.Area(v(a), v(side), v(Direction.UP), v(ahead), width, length);
        return new QuarryRules.Area(v(a), v(side), v(ahead), v(dig == Dig.DOWN ? Direction.DOWN : Direction.UP), width, length);
    }
    /** Which way a pillar must point to count: out of the surface it stands on, back toward the dig's start. */
    public Direction pillarFacing() { var d = area().dig(); return Direction.fromDelta(-d[0], -d[1], -d[2]); }
    static int[] v(BlockPos p) { return new int[]{p.getX(), p.getY(), p.getZ()}; }
    static int[] v(Direction d) { return new int[]{d.getStepX(), d.getStepY(), d.getStepZ()}; }
    public static BlockPos pos(int[] p) { return new BlockPos(p[0], p[1], p[2]); }
    /** How many layers it digs: the depth set, or to the bottom (top) of the world going down (up), or the config's longest tunnel sideways. */
    public int layers(QuarryRules.Area ar) {
        if (!bedrock) return depth;
        if (ar.dig()[1] < 0) return Math.max(1, ar.a()[1] - 1 - level.getMinBuildHeight() + 1);
        if (ar.dig()[1] > 0) return Math.max(1, level.getMaxBuildHeight() - 1 - (ar.a()[1] + 1) + 1);
        return ServerConfig.QUARRY_MOST_TUNNEL.get();
    }
    /** Which pillars stand where the outline shows, pointing out of their surface. */
    public boolean[] pillarsThere(QuarryRules.Area ar) {
        boolean[] out = new boolean[4]; int[][] p = ar.pillars();
        Direction f = pillarFacing();
        for (int i = 0; i < 4; i++) {
            BlockState s = level.getBlockState(pos(p[i]));
            out[i] = s.getBlock() instanceof QuarryPillarBlock && s.getValue(QuarryPillarBlock.FACING) == f;
        }
        return out;
    }

    // ---- the screen's buttons -------------------------------------------------------------------------------------------------
    /** The four numbers: 0 width, 1 length, 2 depth, 3 offset. */
    public static final int WIDTH = 0, LENGTH = 1, DEPTH = 2, OFFSET = 3;
    public static final int BEDROCK = 20, SHOW = 21, START = 22, DIG = 23;
    /** Buttons: 0-7 the four numbers down and up by 1 (2n down, 2n+1 up); 8-15 the same by 8; 20 bedrock; 21 show the area;
     *  22 start or stop; 23 dig down, up or ahead; 10000 * (n + 1) + value types a number in. */
    public void press(int id, Player who) {
        if (id == START) { if (running) stop(); else start(who); return; }
        if (id == SHOW) { show = !show; changed(); return; }
        if (running) return;                                                     // the size and the way are set before it starts
        if (id == BEDROCK) bedrock = !bedrock;
        else if (id == DIG) dig = Dig.values()[(dig.ordinal() + 1) % Dig.values().length];
        else if (id >= 10000 && id < 50000) set(id / 10000 - 1, id % 10000);
        else if (id >= 0 && id < 16) {
            int step = id >= 8 ? 8 : 1, k = id % 8, n = k / 2, now = get(n);
            set(n, k % 2 == 0 ? now - step : now + step);
        } else return;
        restart(); changed();
    }
    public int get(int n) { return switch (n) { case WIDTH -> width; case LENGTH -> length; case DEPTH -> depth; default -> offset; }; }
    private void set(int n, int v) {
        switch (n) {
            case WIDTH -> width = QuarryRules.clampSize(v, widest());
            case LENGTH -> length = QuarryRules.clampSize(v, widest());
            case DEPTH -> { depth = QuarryRules.clampSize(v, ServerConfig.QUARRY_MOST_TUNNEL.get()); bedrock = false; }
            case OFFSET -> offset = QuarryRules.clampSize(v, ServerConfig.QUARRY_MOST_OFFSET.get());
            default -> {}
        }
    }
    /** Adds an entry to the ignore list, or takes one off. Returns false for one that doesn't name a real item, tag or mod. */
    public boolean ignore(String entry, boolean add) {
        entry = entry.trim().toLowerCase(java.util.Locale.ROOT);
        if (!add) { boolean gone = ignore.remove(entry); if (gone) changed(); return gone; }
        if (ignore.contains(entry) || ignore.size() >= MOST_IGNORED || !QuarryIgnore.valid(entry)) return false;
        ignore.add(entry); changed(); return true;
    }
    private void restart() { sealed = Integer.MIN_VALUE; int[] f = QuarryRules.first(0, width); ci = f[0]; cj = f[1]; ck = 0; if (status == Status.DONE) status = Status.READY; }
    void start(@Nullable Player who) {
        refresh();
        if (status == Status.PILLARS || status == Status.NO_PICK || status == Status.PICK_WORN || status == Status.NO_STORAGE || status == Status.TOO_BIG) return;
        if (status == Status.DONE) restart();
        if (who != null) starter = who.getUUID();
        if (ci == QuarryRules.first(0, width)[0] && cj == 1 && ck == 0) mined = 0;
        running = true; status = Status.DIGGING; told = Status.DIGGING; lights(true); changed();
        level.playSound(null, worldPosition, Registry.QUARRY_START.get(), SoundSource.BLOCKS, 1f, 1f);   // owner, 25 Dec: its own sound, not a piston
    }
    void stop() {
        running = false; for (Pick p : picks) level.destroyBlockProgress(crackId(p), p.target(), -1);
        rewind(); picks.clear(); lights(false); refresh(); changed();
        level.playSound(null, worldPosition, Registry.QUARRY_STOP.get(), SoundSource.BLOCKS, 1f, 1f);
    }
    /** Back to the earliest block a pickaxe was still on, so stopping (or running out of room or a pickaxe) never leaves blocks
     *  behind: the cursor runs ahead of the pickaxes at work (owner, 25 Dec: "it will skip blocks in rows and keep moving forward"). */
    private void rewind() {
        Pick first = null;
        for (Pick p : picks)
            if (first == null || QuarryRules.order(p.i(), p.j(), p.k(), width, length) < QuarryRules.order(first.i(), first.j(), first.k(), width, length)) first = p;
        if (first != null && QuarryRules.order(first.i(), first.j(), first.k(), width, length) < QuarryRules.order(ci, cj, ck, width, length)) {
            ci = first.i(); cj = first.j(); ck = first.k();
        }
    }
    private int crackId(Pick p) { return (worldPosition.hashCode() * 31 + p.target().hashCode()) & 0x7FFFFFFF; }
    private void lights(boolean on) {
        if (level.getBlockState(worldPosition).hasProperty(QuarryControllerBlock.LIT)) level.setBlock(worldPosition, level.getBlockState(worldPosition).setValue(QuarryControllerBlock.LIT, on), 3);
        QuarryRules.Area ar = area();
        for (int[] p : ar.pillars()) {
            BlockState s = level.getBlockState(pos(p));
            if (s.getBlock() instanceof QuarryPillarBlock && s.getValue(QuarryPillarBlock.LIT) != on) level.setBlock(pos(p), s.setValue(QuarryPillarBlock.LIT, on), 3);
        }
    }
    /** Works out the status when not digging: pillars, pickaxe. */
    void refresh() {
        QuarryRules.Area ar = area();
        int n = 0; for (boolean b : pillarsThere(ar)) if (b) n++; pillarsPlaced = n;
        if (running) return;
        if (status == Status.DONE) return;
        if (n < 4) status = Status.PILLARS;
        else if (tooBig()) status = Status.TOO_BIG;
        else if (pickaxe().isEmpty()) status = Status.NO_PICK;
        else if (worn(pickaxe())) status = Status.PICK_WORN;
        else if (!hasOutlet()) status = Status.NO_STORAGE;
        else status = Status.READY;
    }
    static boolean worn(ItemStack pick) { return pick.isDamageableItem() && pick.getDamageValue() >= pick.getMaxDamage() - 1; }

    // ---- done notes (Ch 15): to whoever started it, wherever they are ----
    private void tell() {
        if (status == told) return;
        told = status;
        if (status == Status.DIGGING || status == Status.READY || level == null || level.getServer() == null || starter == null) return;
        if (status != Status.DONE && status != Status.FULL && status != Status.PICK_WORN && status != Status.NO_POWER && status != Status.NO_STORAGE) return;
        long now = level.getGameTime();
        if (status == lastNote && now - lastNoteAt < 1200) return;          // the same warning at most once a minute
        lastNote = status; lastNoteAt = now;
        var p = level.getServer().getPlayerList().getPlayer(starter); if (p == null) return;
        boolean warn = status != Status.DONE;
        Component title = Component.translatable(warn ? "toast.aof_industry.quarry.stopped" : "toast.aof_industry.quarry.done");
        Component line = status == Status.DONE ? Component.translatable("toast.aof_industry.quarry.dug", width, length, mined) : Component.translatable(status.key());
        ItemStack icon = pickaxe().isEmpty() ? new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE) : pickaxe().copyWithCount(1);
        com.aof.industry.Net.to(p, new com.aof.industry.Net.Note(icon, title, line, warn));
    }

    // ---- digging --------------------------------------------------------------------------------------------------------------
    public static void serverTick(Level level, BlockPos pos, BlockState s, QuarryControllerBlockEntity e) { e.tick(); }
    private void tick() {
        long now = level.getGameTime();
        land(now);
        if (now % 20 == 0) refresh();
        tell();
        if (!running) return;
        QuarryRules.Area ar = area();
        if (pillarsPlaced < 4) { status = Status.PILLARS; stop(); return; }
        if (now % 20 == 0 && tooBig()) { status = Status.TOO_BIG; stop(); return; }
        if (!hasOutlet()) { status = Status.NO_STORAGE; stop(); return; }
        ItemStack pick = pickaxe();
        if (pick.isEmpty()) { status = Status.NO_PICK; stop(); return; }
        // swings land, blocks break
        boolean any = false;
        for (var it = picks.iterator(); it.hasNext(); ) {
            Pick p = it.next(); long t = now - p.start();
            if (t >= QuarryRules.IMPACT && (t - QuarryRules.IMPACT) % QuarryRules.SWING == 0) {
                int done = (int) ((t - QuarryRules.IMPACT) / QuarryRules.SWING) + 1;
                BlockState st = level.getBlockState(p.target());
                if (st.isAir()) { it.remove(); any = true; continue; }
                level.playSound(null, p.target(), st.getSoundType(level, p.target(), null).getHitSound(), SoundSource.BLOCKS, 0.7f, 0.9f);
                if (done >= p.strikes()) {
                    level.destroyBlockProgress(crackId(p), p.target(), -1);
                    breakBlock(ar, p.target(), st, pick); it.remove(); any = true;
                    if (worn(pick)) { status = Status.PICK_WORN; stop(); return; }
                } else level.destroyBlockProgress(crackId(p), p.target(), QuarryRules.crack(done, p.strikes()));
            }
        }
        if (!roomForMore()) { status = Status.FULL; if (any) sync(); return; }
        // free pickaxes take the next blocks
        int tier = tier(), want = ServerConfig.PILLAR_PICKAXES[tier].get(), looks = 0, total = layers(ar);
        while (picks.size() < want && looks < 256) {
            if (ck >= total) { if (picks.isEmpty()) { status = Status.DONE; running = false; lights(false); changed(); } break; }
            if (ServerConfig.QUARRY_SEALS.get() && sealed != ck) { if (!seal(ar, ck)) break; sealed = ck; }
            BlockPos b = pos(ar.block(ci, cj, ck)); looks++;
            if (level.isInWorldBounds(b) && !level.isLoaded(b)) break;              // wait for the chunk rather than pass its blocks by
            if (ServerConfig.QUARRY_SEALS.get() && level.isInWorldBounds(b) && wet(b)) level.setBlock(b, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 2);   // something ran in since
            int strikes = level.isInWorldBounds(b) ? strikes(level.getBlockState(b), b, pick) : -1;
            if (strikes > 0) {
                double due = owed + QuarryRules.cost(ServerConfig.PILLAR_RESONANCE[tier].get(), count(Registry.EFFICIENCY_UPGRADE.get()));
                if (!power((long) due)) { status = Status.NO_POWER; break; }       // the cursor stays, so this block is tried again
                owed = due - (long) due; status = Status.DIGGING;
                picks.add(new Pick(b, now, strikes, ci, cj, ck)); any = true;
            }
            int[] n = QuarryRules.next(ci, cj, ck, width, length); ci = n[0]; cj = n[1]; ck = n[2];
        }
        if (any) { setChanged(); sync(); }
    }
    /** Water, lava or anything standing in it that it would pour out of. */
    private boolean wet(BlockPos b) { BlockState s = level.getBlockState(b); return !s.getFluidState().isEmpty() && s.getCollisionShape(level, b).isEmpty(); }
    /** Before a layer is dug (owner, 29 Dec: "just block them off"): liquid in it turns to cobblestone, which is dug like any other
     *  block, and so does liquid touching its walls, which stays as the wall. The first layer also gets a lid where liquid stands over
     *  it. False while part of it isn't loaded. */
    private boolean seal(QuarryRules.Area ar, int k) {
        List<BlockPos> wet = new ArrayList<>();
        for (int n = k == 0 ? -1 : k; n <= k; n++) for (int i = 0; i <= width + 1; i++) for (int j = 0; j <= length + 1; j++) {
            BlockPos b = pos(ar.block(i, j, n));
            if (!level.isInWorldBounds(b)) continue;
            if (!level.isLoaded(b)) return false;
            if (wet(b)) wet.add(b);
        }
        for (BlockPos b : wet) level.setBlock(b, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 2);
        return true;
    }
    /** Swings this block takes with this pickaxe; -1 to leave it: air, liquids, unbreakable blocks, blocks with contents, and blocks
     *  the pickaxe can't harvest (an iron pickaxe leaves obsidian; give it a better one). */
    int strikes(BlockState st, BlockPos b, ItemStack pick) {
        if (st.isAir() || !st.getFluidState().isEmpty() && st.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) return -1;
        if (st.hasBlockEntity() || st.getBlock() instanceof QuarryPillarBlock || st.getBlock() instanceof QuarryControllerBlock) return -1;
        float h = st.getDestroySpeed(level, b); if (h < 0) return -1;
        if (st.requiresCorrectToolForDrops() && !pick.isCorrectToolForDrops(st)) return -1;
        double speed = QuarryRules.speed(Math.max(1, pick.getDestroySpeed(st)), EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, pick));
        return QuarryRules.strikes(h, speed * ServerConfig.PILLAR_SPEED[tier()].get() * QuarryRules.speedFactor(count(Registry.SPEED_UPGRADE.get())));
    }
    private void breakBlock(QuarryRules.Area ar, BlockPos b, BlockState st, ItemStack pick) {
        ServerLevel sl = (ServerLevel) level;
        List<ItemStack> drops = Block.getDrops(st, sl, b, null, null, pick);
        int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, pick), silk = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, pick);
        xp += st.getExpDrop(sl, sl.random, b, fortune, silk);
        level.levelEvent(2001, b, Block.getId(st));
        level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);   // never leaves the water a block held
        if (pick.isDamageableItem() && ++wearCount >= ServerConfig.QUARRY_WEAR_EVERY.get()) {      // 1 durability per 6 blocks; Unbreaking may skip it
            wearCount = 0; pick.hurt(1, sl.random, null); tools.setStackInSlot(0, pick);
        }
        // a Plenty Sigil: now and then one more of the first thing the block drops, paid in Resonance (owner, 25 Dec)
        if (!drops.isEmpty() && !drops.get(0).isEmpty() && com.aof.industry.rune.SigilMark.on(level, worldPosition, com.aof.industry.rune.SigilType.PLENTY)
                && com.aof.industry.rune.Sigils.plenty(level, worldPosition)) drops.get(0).grow(1);
        Vec3 from = Vec3.atCenterOf(b);
        RuneCoreBlockEntity core = core(ar);
        Vec3 to = Vec3.atCenterOf(worldPosition).add(0, .6, 0);
        for (ItemStack d : drops) {
            if (d.isEmpty() || thrownAway(d)) continue;
            // owner, 26 Dec: items going to a Core hovered over the area, vanished and came back before flying on (a stop where the
            // pillars' light meets, then a second flight). They now fly straight from the dug block to the Core in one go.
            if (core != null) core.receive(d, from);
            else flights.add(new Flight(d, from, to, level.getGameTime(), false));
            mined += d.getCount();
        }
        if (xp >= 1) { int whole = (int) xp; xp -= whole; experience(whole); }
    }
    /** Where the light from the four pillars meets, over the middle of the area. */
    public Vec3 meet(QuarryRules.Area ar) {
        double[] c = ar.centre(); int[] d = ar.dig();
        return new Vec3(c[0] - d[0] * 2.2, c[1] - d[1] * 2.2 + (d[1] == 0 ? 1.0 : 0), c[2] - d[2] * 2.2);
    }
    @Nullable private RuneCoreBlockEntity core(QuarryRules.Area ar) {
        for (int[] p : ar.pillars()) { RuneCoreBlockEntity c = RuneCoreBlockEntity.covering(level, pos(p)); if (c != null) return c; }
        return null;
    }
    /** Experience from what it mines: first it mends the pickaxe (2 durability a point, as vanilla does) if the pickaxe has Mending
     *  or a Mending Sigil is on the controller (owner, 25 Dec: "it would use the EXP from blocks to heal itself"), then into a
     *  tank with a Wisdom Sigil in reach, or as orbs by the controller. */
    private void experience(int points) {
        ItemStack pick = pickaxe();
        boolean mends = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MENDING, pick) > 0
                || com.aof.industry.rune.SigilMark.on(level, worldPosition, com.aof.industry.rune.SigilType.MENDING);
        if (pick.isDamaged() && mends) {
            int mend = Math.min(points * 2, pick.getDamageValue());
            pick.setDamageValue(pick.getDamageValue() - mend); tools.setStackInSlot(0, pick);
            points -= (mend + 1) / 2;
            if (points <= 0) return;
        }
        if (com.aof.industry.tank.TankBlockEntity.giveWisdom(level, worldPosition, points)) return;
        net.minecraft.world.entity.ExperienceOrb.award((ServerLevel) level, Vec3.atCenterOf(worldPosition).add(0, 1, 0), points);
    }
    boolean thrownAway(ItemStack s) {
        for (String e : ignore) if (QuarryIgnore.matches(e, s)) return true;
        return false;
    }
    private int count(net.minecraft.world.item.Item it) { int n = 0; for (int i = 1; i < 5; i++) if (tools.getStackInSlot(i).is(it)) n += tools.getStackInSlot(i).getCount(); return n; }
    private boolean power(long cost) {
        if (cost <= 0) return true;
        if (com.aof.industry.resonance.ResonanceStore.draw(level, worldPosition, ServerConfig.QUARRY_TANK_REACH.get(), cost, true) >= cost) return true;
        RuneCoreBlockEntity c = core(area());
        return c != null && com.aof.industry.resonance.ResonanceStore.draw(level, c.getBlockPos(), c.reach(), cost, true) >= cost;
    }

    // ---- where the items go ---------------------------------------------------------------------------------------------------
    private void land(long now) {
        boolean any = false;
        for (var it = flights.iterator(); it.hasNext(); ) {
            Flight f = it.next(); if (now < f.lands()) continue;
            it.remove(); any = true;
            QuarryRules.Area ar = f.toCore() ? area() : null;
            RuneCoreBlockEntity c = ar == null ? null : core(ar);
            if (c != null) c.receive(f.stack(), f.to());
            else keep(f.stack());
        }
        if (any) { setChanged(); sync(); }
    }
    /** Into a container touching the controller; whatever doesn't fit drops on top of the controller, where you can see it. */
    private void keep(ItemStack s) {
        for (Direction d : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(d)); if (be == null || be instanceof QuarryControllerBlockEntity) continue;
            IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
            if (h != null) { s = ItemHandlerHelper.insertItemStacked(h, s, false); if (s.isEmpty()) return; }
        }
        if (!s.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1.1, worldPosition.getZ() + .5, s);
    }
    /** A Rune Core covering a pillar, or a container touching the controller. */
    boolean hasOutlet() {
        if (core(area()) != null) return true;
        for (Direction d : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
            if (be != null && !(be instanceof QuarryControllerBlockEntity) && be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).isPresent()) return true;
        }
        return false;
    }
    /** With no Core, it stops when nothing touching it has an empty or part-full slot. */
    private boolean roomForMore() {
        if (core(area()) != null) return true;
        for (Direction d : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(d)); if (be == null || be instanceof QuarryControllerBlockEntity) continue;
            IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null); if (h == null) continue;
            for (int i = 0; i < h.getSlots(); i++) { ItemStack x = h.getStackInSlot(i); if (x.isEmpty() || x.getCount() < Math.min(x.getMaxStackSize(), h.getSlotLimit(i))) return true; }
        }
        return false;
    }
    /** Broken: its pickaxe and upgrades drop; anything in the air drops where it is. */
    public void dropAll() {
        if (level == null || level.isClientSide) return;
        for (Pick p : picks) level.destroyBlockProgress(crackId(p), p.target(), -1);
        for (ItemStackHandler h : new ItemStackHandler[]{tools}) for (int i = 0; i < h.getSlots(); i++)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5, h.getStackInSlot(i));
        for (Flight f : flights) net.minecraft.world.Containers.dropItemStack(level, f.to().x, f.to().y, f.to().z, f.stack());
        flights.clear(); picks.clear();
        if (running) lights(false);
    }

    // ---- the menu -------------------------------------------------------------------------------------------------------------
    /** What the screen reads: 0 width, 1 length, 2 depth, 3 flags (1 bedrock, 2 show, 4 running), 4 offset, 5 status, 6 layer,
     *  7 pillars placed, 8 layers, 9 which way it digs, 10 how wide its pillars let it dig. */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> width; case 1 -> length; case 2 -> depth;
                case 3 -> (bedrock ? 1 : 0) | (show ? 2 : 0) | (running ? 4 : 0);
                case 4 -> offset; case 5 -> status.ordinal(); case 6 -> ck; case 7 -> pillarsPlaced;
                case 8 -> level == null ? depth : Math.min(Short.MAX_VALUE, layers(area()));
                case 9 -> dig.ordinal();
                case 10 -> level == null ? 16 : ServerConfig.PILLAR_AREA[tier()].get();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 11; }
    };
    @Override public Component getDisplayName() { return Component.translatable("block.aof_industry.quarry_controller"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { refresh(); return new QuarryMenu(id, inv, this); }
    public void open(ServerPlayer p) { net.minecraftforge.network.NetworkHooks.openScreen(p, this, buf -> buf.writeBlockPos(worldPosition)); }

    // ---- saving and syncing ---------------------------------------------------------------------------------------------------
    private void changed() { setChanged(); sync(); }
    private void sync() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); settings(t);
        t.put("Tools", tools.serializeNBT()); t.putInt("Wear", wearCount);
        t.putInt("I", ci); t.putInt("J", cj); t.putInt("K", ck); t.putFloat("Xp", xp); t.putString("Status", status.name());
        if (starter != null) t.putUUID("Starter", starter); t.putInt("Mined", mined);
        motion(t);
    }
    private void settings(CompoundTag t) {
        t.putInt("Width", width); t.putInt("Length", length); t.putInt("Depth", depth); t.putInt("Offset", offset); t.putString("Dig", dig.name());
        ListTag ig = new ListTag(); for (String e : ignore) ig.add(net.minecraft.nbt.StringTag.valueOf(e)); t.put("Ignore", ig);
        t.putBoolean("Bedrock", bedrock); t.putBoolean("Show", show); t.putBoolean("Running", running);
    }
    private void motion(CompoundTag t) {
        ListTag ps = new ListTag();
        for (Pick p : picks) { CompoundTag c = new CompoundTag(); c.putLong("At", p.target().asLong()); c.putLong("Start", p.start()); c.putInt("Strikes", p.strikes()); c.putIntArray("Cell", new int[]{p.i(), p.j(), p.k()}); ps.add(c); }
        t.put("Picks", ps);
        ListTag fs = new ListTag();
        for (Flight f : flights) {
            CompoundTag c = new CompoundTag(); c.put("Item", f.stack().save(new CompoundTag()));
            c.putDouble("Fx", f.from().x); c.putDouble("Fy", f.from().y); c.putDouble("Fz", f.from().z);
            c.putDouble("Tx", f.to().x); c.putDouble("Ty", f.to().y); c.putDouble("Tz", f.to().z); c.putLong("Start", f.start()); c.putBoolean("Core", f.toCore());
            fs.add(c);
        }
        t.put("Flights", fs);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        width = t.contains("Width") ? t.getInt("Width") : 7; length = t.contains("Length") ? t.getInt("Length") : 6; depth = t.contains("Depth") ? t.getInt("Depth") : 8;
        offset = t.contains("Offset") ? t.getInt("Offset") : 2;
        try { dig = Dig.valueOf(t.getString("Dig")); } catch (IllegalArgumentException ex) { dig = Dig.DOWN; }
        if (t.contains("Ignore")) { ignore.clear(); for (Tag x : t.getList("Ignore", Tag.TAG_STRING)) ignore.add(x.getAsString()); }
        wearCount = t.getInt("Wear");
        bedrock = t.getBoolean("Bedrock"); show = !t.contains("Show") || t.getBoolean("Show"); running = t.getBoolean("Running");
        if (t.contains("Tools")) tools.deserializeNBT(t.getCompound("Tools"));
        if (t.contains("I")) { ci = t.getInt("I"); cj = t.getInt("J"); ck = t.getInt("K"); }
        xp = t.getFloat("Xp"); starter = t.hasUUID("Starter") ? t.getUUID("Starter") : null; mined = t.getInt("Mined");
        if (t.contains("Status")) try { status = Status.valueOf(t.getString("Status")); } catch (IllegalArgumentException ignored) {}
        picks.clear();
        for (Tag x : t.getList("Picks", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; int[] cell = c.getIntArray("Cell"); if (cell.length != 3) cell = new int[]{ci, cj, ck};
            picks.add(new Pick(BlockPos.of(c.getLong("At")), c.getLong("Start"), c.getInt("Strikes"), cell[0], cell[1], cell[2])); }
        flights.clear();
        for (Tag x : t.getList("Flights", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            flights.add(new Flight(ItemStack.of(c.getCompound("Item")), new Vec3(c.getDouble("Fx"), c.getDouble("Fy"), c.getDouble("Fz")),
                    new Vec3(c.getDouble("Tx"), c.getDouble("Ty"), c.getDouble("Tz")), c.getLong("Start"), c.getBoolean("Core")));
        }
    }
    /** The client gets the settings (the ignore list too, for the screen), the pickaxe (to draw it), the swings and the flights. */
    @Override public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag(); settings(t); motion(t); t.putInt("K", ck); t.putString("Status", status.name());
        t.put("Tools", tools.serializeNBT());
        return t;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() {
        int r = Math.max(width, length) + 3 + offset + (bedrock ? 64 : depth);
        return new AABB(worldPosition).inflate(r);
    }
}
