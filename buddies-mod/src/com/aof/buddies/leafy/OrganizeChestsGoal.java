package com.aof.buddies.leafy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Sorts storage the way a person would: he reads what each chest is for (an item frame on it, or what most of it
 * holds), carries items from his backpack to the chest where they belong, and with the sorting charm fetches stacks
 * that sit in the wrong chest and takes them where they belong. In Organize mode he works the chests around the
 * spot he was told to stay at; in Follow mode only chests a player placed, close by, while you're near.
 */
public class OrganizeChestsGoal extends Goal {
    static final int HOME_RADIUS = 32, VERTICAL = 10;
    private static final int FOLLOW_RADIUS = 8, TIMEOUT = 300;
    private final LeafyTravelerEntity leafy;
    private final Map<Long, Long> lastVisit = new HashMap<>();
    /** Containers where a whole visit moved nothing: left alone until what they hold changes, or two minutes pass
     *  (owner's report, 13 Dec: Leafies kept opening one full chest, sparkling, and coming back). */
    private final Map<Long, Long> emptyUntil = new HashMap<>();
    private final Map<Long, Integer> emptySig = new HashMap<>();
    private boolean movedThisVisit;
    /** Why the last step moved nothing (logged once per container, so a player's log shows the cause). */
    private String why = "";
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final Map<Long, Long> LOGGED = new HashMap<>();
    private BlockPos target, stand;
    private int ticks, phase, nextScan;
    private boolean finished, lidOpen;
    private enum Job { DEPOSIT, COLLECT, FETCH }
    private Job job = Job.DEPOSIT;
    private boolean gathering;      // just collected: keep collecting while the pack has room, then deliver in one round   // phase 0 walking, 1 opening, 2 sorting

    public OrganizeChestsGoal(LeafyTravelerEntity leafy) {
        this.leafy = leafy;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean allowed() {
        if (!leafy.isTame() || leafy.isHiding() || leafy.getBackpack().isEmpty() || !ModList.get().isLoaded("sophisticatedbackpacks")) return false;
        LeafyTravelerEntity.Mode m = leafy.getMode();
        if (m == LeafyTravelerEntity.Mode.STAY || m == LeafyTravelerEntity.Mode.FREE) return false;
        if (m == LeafyTravelerEntity.Mode.FOLLOW) {
            var owner = leafy.getOwner();
            return owner != null && owner.distanceToSqr(leafy) < 12 * 12;
        }
        return true;
    }

    @Override
    public boolean canUse() {
        if (leafy.tickCount < nextScan || !allowed()) return false;
        target = findChest();
        nextScan = leafy.tickCount + (target != null ? 4 : 40 + leafy.getRandom().nextInt(20));   // idle checks stay slow
        return target != null;
    }

    @Override public boolean canContinueToUse() { return target != null && !finished && ticks < TIMEOUT && allowed(); }

    @Override
    public void start() {
        ticks = 0; phase = 0; finished = false;
        LeafySocial.claim(leafy, target);
        stand = standSpot(target);
        leafy.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, LeafyMind.pace(leafy));
    }

    @Override
    public void stop() {
        if (lidOpen && target != null) lid(target, false);
        leafy.setWorking(false);
        if (target != null) lastVisit.put(target.asLong(), leafy.level().getGameTime());
        LeafySocial.release(leafy, target);
        nextScan = leafy.tickCount + (finished ? 4 : 60);   // done with a chest: straight on to the next one
        gathering = finished && (job == Job.COLLECT || job == Job.FETCH);
        target = null; phase = 0;
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        ticks++;
        double cx = target.getX() + 0.5, cz = target.getZ() + 0.5;
        if (phase == 0) {
            leafy.getLookControl().setLookAt(cx, target.getY() + 0.5, cz);
            double dx = leafy.getX() - (stand.getX() + 0.5), dz = leafy.getZ() - (stand.getZ() + 0.5);
            boolean there = dx * dx + dz * dz < 0.45 * 0.45 && Math.abs(leafy.getY() - stand.getY()) < 1.1;
            // the pathfinder calls a walk done within about a block of the goal, so "close enough" must allow for that:
            // within reach of the chest, or about a block from the spot in front of it
            boolean done = leafy.getNavigation().isDone();
            boolean closeEnough = done && (leafy.position().distanceToSqr(cx, target.getY(), cz) < 2.6 * 2.6 || dx * dx + dz * dz < 1.25 * 1.25);
            if (there || closeEnough) {
                leafy.getNavigation().stop();
                phase = 1; ticks = Math.min(ticks, TIMEOUT - 140);
                face(cx, cz);
                leafy.triggerAnim("main", "open_chest");
                movedThisVisit = false;
                visits++;
            } else if (ticks % 20 == 0) leafy.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, LeafyMind.pace(leafy));
            return;
        }
        face(cx, cz);
        if (phase == 1) {
            if (ticks % 10 == 0 && !lidOpen) lid(target, true);   // the lid comes up as his hands reach it
            if (ticks % 24 == 0) { phase = 2; leafy.setWorking(true); }
            return;
        }
        // sorting: one stack every few ticks so it reads as him digging through the pack
        if (ticks % LeafyMind.sortInterval(leafy) != 0) return;
        Box tb = boxes.get(target.asLong());
        IItemHandler chest = tb != null && tb.crate != null ? tb.h : handler(target);
        why = chest == null ? "it has no inventory" : "";
        boolean moved = chest != null && workOnce(chest);
        if (moved) movedThisVisit = true;
        if (!moved && !movedThisVisit) nothingHere(target);
        if (moved) leafy.playSound(SoundEvents.BUNDLE_INSERT, 0.6f, 0.9f + leafy.getRandom().nextFloat() * 0.3f);
        else { leafy.sparkle(); finished = true; LeafyMind.workDone(leafy, job.name().toLowerCase(java.util.Locale.ROOT)); }    // done with this chest
    }

    /** Turns him square to the chest. */
    private void face(double x, double z) {
        float yaw = (float) (net.minecraft.util.Mth.atan2(z - leafy.getZ(), x - leafy.getX()) * (180 / Math.PI)) - 90f;
        leafy.setYRot(yaw); leafy.yBodyRot = yaw; leafy.yHeadRot = yaw;
        leafy.getLookControl().setLookAt(x, target.getY() + 0.6, z);
    }

    /** The block in front of the chest's opening; failing that, any open side he can stand on. */
    private BlockPos standSpot(BlockPos chest) {
        var level = leafy.level();
        var state = level.getBlockState(chest);
        java.util.List<net.minecraft.core.Direction> order = new java.util.ArrayList<>();
        for (var prop : state.getProperties())
            if (prop instanceof net.minecraft.world.level.block.state.properties.DirectionProperty dp && prop.getName().equals("facing")) {
                var d = state.getValue(dp);
                if (d.getAxis().isHorizontal()) order.add(d);
            }
        boolean hasFront = !order.isEmpty();
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (!order.contains(d)) order.add(d);
        BlockPos best = null; double bestD = Double.MAX_VALUE;
        for (int i = 0; i < order.size(); i++) {
            BlockPos p = chest.relative(order.get(i));
            for (int dy : new int[]{0, -1, 1}) {
                BlockPos q = p.above(dy);
                if (!standable(q)) continue;
                if (i == 0 && hasFront && dy == 0) return q;          // the front is free: go there
                double d = q.distSqr(leafy.blockPosition());
                if (d < bestD) { bestD = d; best = q; }
                break;
            }
        }
        return best != null ? best : chest.relative(order.get(0));
    }

    private boolean standable(BlockPos p) {
        var level = leafy.level();
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP);
    }

    // ------------------------------------------------------------------ planning
    /**
     * How he reads a room full of storage, the way a person would:
     *  - every item belongs to a category (weapons, armor, tools, enchanted books, gems, metals, potions, food...);
     *  - a chest is "for" a category when an item frame on it shows one, or when most of its stacks are that category;
     *  - an item's place is a chest that already holds that exact item and is for its category, else any chest for
     *    its category, else a chest that already holds the exact item;
     *  - an item is out of place only when it sits in a chest that is not for its category AND a better place exists
     *    with room. Chests already sorted for an item are never touched, so nothing bounces back and forth;
     *  - with the charm, a category that has no chest yet but is scattered across mixed chests gets an empty chest.
     * DEPOSIT carries backpack items to their place; COLLECT (charm, Organize mode) fetches out-of-place stacks.
     */
    static final class Box {
        final long pos; final IItemHandler h; String label, theme;
        IItemHandler crate;     // a Sorting Crate's inbox (h is then its unsure row); never a destination
        final Map<String, Integer> cats = new HashMap<>(), items = new HashMap<>();
        int stacks;
        Box(long pos, IItemHandler h) { this.pos = pos; this.h = h; }
        boolean isFor(String cat) { return cat.equals(label) || (label == null && cat.equals(theme)); }
        boolean empty() { return stacks == 0; }
    }

    private Map<Long, Box> boxes = new HashMap<>();
    /** Every time any Leafy opens a container (for /storage stats: an idle Leafy should stop opening things). */
    public static long visits;
    private final Map<Long, String> started = new HashMap<>();          // empty chests he has begun for a category
    private final Map<String, Long> settled = new HashMap<>();          // items with nowhere better to go: leave them a while
    private final java.util.Set<String> collectKeys = new java.util.HashSet<>();

    /** Item key -> its category, remembered from live reads so cached contents can be grouped without the stacks. */
    private static final Map<String, String> CATEGORY_OF = new HashMap<>();
    /** Stacks of each kind per container, from its last live read: his placement rules count stacks, the index counts
     *  items. Transient: a container without it is simply read again. */
    private static final Map<Long, Map<String, Integer>> STACKS_AT = new HashMap<>();

    /**
     * The storage around him, from the Storage Index: where storage is comes from the index (kept current by block
     * events, with a discovery scan at most once a minute per area); what each holds is reused while fresh and read
     * from the real inventory when it's stale or changed. Storage in unloaded chunks is marked, never loaded.
     */
    private Map<Long, Box> survey(ServerLevel level, BlockPos centre, int r, boolean organize) {
        Map<Long, Box> out = new HashMap<>();
        PlacedStorage placed = PlacedStorage.get(level);
        var index = com.aof.buddies.mind.storage.mc.StorageIndexData.get(level);
        String dim = level.dimension().location().toString();
        long now = level.getGameTime();
        index.tidy(now);
        boolean claim = organize && leafy.claimExisting();
        if (claim || index.discoveryDue(level, centre.asLong() * 31 + r)) discover(level, index, centre, r);
        if (claim) {
            // once, for a Leafy from before this rule: the storage already around his spot counts as his owner's
            // (owner's decision, 13 Dec); loot that was never opened still doesn't
            for (var rec : index.registry().near(level.dimension().location().toString(), centre.asLong(), r)) {
                BlockPos p = BlockPos.of(rec.id().pos());
                BlockEntity be = level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) == null ? null : level.getBlockEntity(p);
                if (be != null && isStorage(be) && !isLoot(be)) placed.add(p);
            }
            leafy.claimedExisting();
        }
        for (var rec : index.registry().near(dim, centre.asLong(), Math.max(r, VERTICAL))) {
            BlockPos p = BlockPos.of(rec.id().pos());
            if (Math.abs(p.getY() - centre.getY()) > VERTICAL) continue;
            if (level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) == null) { index.unloaded(level, rec.id().pos()); continue; }
            BlockEntity be = level.getBlockEntity(p);
            if (be == null || !isStorage(be) || isLoot(be)) { index.registry().removed(dim, rec.id().pos(), now); continue; }
            // the other half of a double chest filed on its own (before 1.29.1, Sophisticated Storage doubles were):
            // one chest is one container, or he shuffles items between its two halves forever
            if (!com.aof.buddies.mind.storage.mc.StorageIndexData.canonical(level, p).equals(p)) {
                index.registry().removed(dim, rec.id().pos(), now); index.observe(level, p); continue;
            }
            if (!rec.id().block().equals(com.aof.buddies.mind.storage.mc.StorageIndexData.blockId(level, p))) { rec = index.observe(level, p); }
            if (com.aof.buddies.stamp.StampStore.isStamped(level, p)) continue;     // stamped: hands off
            // only a player's storage: placed by a player or labelled with an item frame (spec 7, owner 13 Dec)
            if (!authorised(level, p, placed)) continue;
            if (CrateFaces.isCrate(be)) {     // any block in #aof_buddies:leafy_inbox
                IItemHandler un = CrateFaces.unsure(be), in = CrateFaces.inbox(be);
                if (organize && un != null && in != null) { Box cb = new Box(p.asLong(), un); cb.crate = in; out.put(cb.pos, cb); }
                continue;
            }
            IItemHandler h = handler(p);
            if (h == null) continue;
            Box b = new Box(p.asLong(), h);
            Map<String, Integer> stacks = STACKS_AT.get(rec.id().pos());
            if (index.needsRead(rec, now) || stacks == null) { read(index, rec, h, now); stacks = STACKS_AT.get(rec.id().pos()); }
            for (var e : stacks.entrySet()) {
                b.items.merge(e.getKey(), e.getValue(), Integer::sum);
                b.cats.merge(CATEGORY_OF.getOrDefault(e.getKey(), "misc"), e.getValue(), Integer::sum);
                b.stacks += e.getValue();
            }
            b.label = ledgerLabel(level, p);
            if (b.label == null) b.label = frameLabel(level, p);
            if (b.label == null && b.stacks > 0) {
                var top = b.cats.entrySet().stream().max(Map.Entry.comparingByValue()).get();
                if (top.getValue() * 2 >= b.stacks + (b.stacks <= 2 ? 0 : 1)) b.theme = top.getKey();   // at least half its stacks
            }
            if (b.label == null && b.theme == null && b.empty()) b.theme = started.get(b.pos);
            out.put(b.pos, b);
        }
        if (organize) rememberedCrate(level, out);
        started.keySet().removeIf(k -> !out.containsKey(k));
        return out;
    }

    /** Looks for storage the index doesn't know yet (the slow part: at most once a minute per area). */
    private static void discover(ServerLevel level, com.aof.buddies.mind.storage.mc.StorageIndexData index, BlockPos centre, int r) {
        for (int cx = (centre.getX() - r) >> 4; cx <= (centre.getX() + r) >> 4; cx++)
            for (int cz = (centre.getZ() - r) >> 4; cz <= (centre.getZ() + r) >> 4; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> e : ch.getBlockEntities().entrySet()) {
                    BlockPos p = e.getKey();
                    if (Math.abs(p.getX() - centre.getX()) > r || Math.abs(p.getZ() - centre.getZ()) > r || Math.abs(p.getY() - centre.getY()) > VERTICAL) continue;
                    if (isStorage(e.getValue()) && !isLoot(e.getValue())) index.observe(level, p);
                }
            }
    }

    /** Reads a container's real inventory into the index (also used by the index's background reconciliation, so
     *  the per-kind stack counts Leafy places by stay in step with it). */
    public static void read(com.aof.buddies.mind.storage.mc.StorageIndexData index, com.aof.buddies.mind.storage.StorageRecord rec, IItemHandler h, long now) {
        Map<String, Integer> items = new HashMap<>(), stacks = new HashMap<>();
        int free = 0;
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack st = h.getStackInSlot(i);
            if (st.isEmpty()) { free++; continue; }
            String k = key(st);
            items.merge(k, st.getCount(), Integer::sum);
            stacks.merge(k, 1, Integer::sum);
            CATEGORY_OF.putIfAbsent(k, category(st));
        }
        index.read(rec, items, free, h.getSlots(), now);
        STACKS_AT.put(rec.id().pos(), stacks);
    }

    /** The crate his owner showed him with the staff: used from anywhere loaded; forgotten once it's gone. */
    private void rememberedCrate(ServerLevel level, Map<Long, Box> out) {
        BlockPos c = leafy.homeCrate();
        if (c == null || out.containsKey(c.asLong()) || com.aof.buddies.stamp.StampStore.isStamped(level, c)) return;
        if (level.getChunkSource().getChunkNow(c.getX() >> 4, c.getZ() >> 4) == null) return;      // unloaded: keep the memory
        BlockEntity be = level.getBlockEntity(c);
        if (!CrateFaces.isCrate(be)) { leafy.rememberCrate(null); return; }
        IItemHandler un = CrateFaces.unsure(be), in = CrateFaces.inbox(be);
        if (un == null || in == null) return;
        Box cb = new Box(c.asLong(), un); cb.crate = in; out.put(cb.pos, cb);
    }

    /** An item frame hanging on the chest names what it's for. */
    public static String frameLabel(ServerLevel level, BlockPos p) {
        for (var f : level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(p).inflate(1.0))) {
            if (!f.getPos().relative(f.getDirection().getOpposite()).equals(p)) continue;
            ItemStack shown = f.getItem();
            if (!shown.isEmpty()) return category(shown);
        }
        return null;
    }


    /**
     * Room for this stack, counting what's promised to other Leafies' deliveries (spec 15): it fits if it tops up a
     * stack already there, or there's a free slot nobody else has been promised.
     */
    static boolean roomFor(net.minecraft.server.level.ServerLevel level, Box b, ItemStack s, java.util.UUID me) {
        if (!ItemHandlerHelper.insertItemStacked(b.h, s.copyWithCount(1), true).isEmpty()) return false;
        int free = 0;
        for (int i = 0; i < b.h.getSlots(); i++) {
            ItemStack st = b.h.getStackInSlot(i);
            if (st.isEmpty()) free++;
            else if (ItemStack.isSameItemSameTags(st, s) && st.getCount() < st.getMaxStackSize()) return true;   // tops up a stack
        }
        var res = com.aof.buddies.mind.storage.mc.StorageIndexData.get(level).reservations();
        return res.free(b.pos, free, me, level.getGameTime()) > 0;
    }

    private boolean room(Box b, ItemStack s) {
        if (leafy.level() instanceof net.minecraft.server.level.ServerLevel l) return roomFor(l, b, s, leafy.getUUID());
        return ItemHandlerHelper.insertItemStacked(b.h, s.copyWithCount(1), true).isEmpty();
    }

    /** The chest a player taught him for this item, if it's in his area and has room. */
    private Box learnedHome(ItemStack s, String k) {
        ServerLevel level = (ServerLevel) leafy.level();
        Long home = LeafyPlacer.taughtHome(level, leafy.getHome().asLong(), s);
        if (home == null) return null;
        for (Box b : boxes.values())
            if (b.crate == null && sameStorage(level, home, b.pos) && room(b, s)) return b;
        return null;
    }

    /** A stack of this kind from the chest, to look up its lessons (null if it's gone). */
    private static ItemStack sample(Box b, String k) {
        for (int i = 0; i < b.h.getSlots(); i++) { ItemStack st = b.h.getStackInSlot(i); if (!st.isEmpty() && key(st).equals(k)) return st; }
        return null;
    }

    private boolean isLearnedHome(Box b, String k) {
        ServerLevel level = (ServerLevel) leafy.level();
        ItemStack s = sample(b, k);
        Long home = s == null ? null : LeafyPlacer.taughtHome(level, b.pos, leafy.getHome().asLong(), s);
        return home != null && sameStorage(level, home, b.pos);
    }

    /** The best place for a stack, never the chest it's leaving (the sorting engine decides, like a player would). */
    private Box place(ItemStack s, long from) {
        if (!(leafy.level() instanceof ServerLevel sl)) return null;
        return LeafyPlacer.place(boxes, s, from, sl, leafy.getHome().asLong(), leafy.getUUID());
    }

    /**
     * What the ledger says this chest is for: a kind of thing, or "#tag" for things of one shape. A one-item purpose
     * is a rule instead, so it isn't a label.
     */
    static String ledgerLabel(ServerLevel level, BlockPos p) {
        long at = com.aof.buddies.mind.storage.mc.StorageIndexData.canonical(level, p).asLong();
        return label(com.aof.buddies.mind.storage.mc.StorageMarksData.get(level).marks().purpose(at));
    }

    private static String label(com.aof.buddies.mind.storage.StorageMarks.Purpose pu) {
        if (pu == null || pu.isItem()) return null;
        return pu.isShape() ? com.aof.buddies.mind.sort.DestinationResolver.SHAPE + pu.value() : pu.value();
    }

    static boolean hasTag(ItemStack s, String tag) {
        return s.getTags().anyMatch(t -> t.location().toString().equals(tag));
    }

    /** Where a stack in this chest should go instead, or null if it's fine where it is. */
    private Box betterPlace(Box here, ItemStack s) {
        String k = key(s);
        if (isLearnedHome(here, k)) return null;                  // where a player put it: it stays
        Box taught = learnedHome(s, k);
        if (taught != null && taught.pos != here.pos) return taught;
        Long until = settled.get(k);
        if (until != null && until > leafy.level().getGameTime()) return null;
        return place(s, here.pos);                                 // the engine says "already home" when it is
    }

    private BlockPos findChest() {
        ServerLevel level = (ServerLevel) leafy.level();
        boolean organize = leafy.getMode() == LeafyTravelerEntity.Mode.ORGANIZE;
        BlockPos centre = organize ? leafy.getHome() : leafy.blockPosition();
        long now = level.getGameTime();
        IItemHandler bp = LeafyBackpacks.inventory(leafy.getBackpack());
        if (bp == null) return null;
        long t0 = System.nanoTime();
        boxes = survey(level, centre, organize ? HOME_RADIUS : FOLLOW_RADIUS, organize);
        com.aof.buddies.mind.mc.MindHost.timedSurvey(System.nanoTime() - t0);
        if (boxes.isEmpty()) return null;
        settled.values().removeIf(t -> t < now);
        Map<String, Long> homes = leafy.homes();
        homes.keySet().removeIf(k -> !inBackpack(bp, k));

        BlockPos best = null; double bestD = Double.MAX_VALUE;
        if (gathering && organize && leafy.hasCharm() && hasRoom(bp) && freeSlots(bp) >= 3) {
            BlockPos more = collectTarget(now);
            if (more != null) { job = Job.COLLECT; return more; }
        }
        gathering = false;
        // 1. deliver what he's carrying, each stack to its place
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.getStackInSlot(i);
            if (s.isEmpty()) continue;
            String k = key(s);
            Long planned = homes.get(k);
            Box to = planned != null ? boxes.get(planned) : null;
            if (to == null || to.crate != null || !room(to, s)) to = place(s, Long.MIN_VALUE);
            if (to == null) to = startEmpty(s);                          // a new, empty chest becomes its place
            if (to == null) {                                            // nowhere it belongs: never a random chest.
                Box crate = crateBox();                                  // the crate's "unsure" row if there is one,
                if (crate != null && room(crate, s)) to = crate;
                else { settled.put(k, now + 2400); continue; }           // else he keeps it, and won't fetch more for two minutes
            }
            homes.put(k, to.pos);
            BlockPos p = BlockPos.of(to.pos);
            if (recent(p, now) || claimedByAnother(p)) continue;
            double d = p.distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = p; }
        }
        if (best != null) { job = Job.DEPOSIT; return best; }
        // 1b. empty the Sorting Crate's inbox into his backpack
        Box crate = crateBox();
        if (organize && crate != null && hasRoom(bp) && fetchable(crate)) {
            BlockPos p = BlockPos.of(crate.pos);
            if (!claimedByAnother(p) && !recent(p, now)) { job = Job.FETCH; return p; }
        }
        if (!organize || !leafy.hasCharm() || !hasRoom(bp)) return null;

        // (no chests are started ahead of time: an empty chest is only ever a last resort for something he carries)

        // 3. fetch out-of-place stacks
        BlockPos c = collectTarget(now);
        if (c != null) job = Job.COLLECT;
        return c;
    }

    /** An empty chest nobody has given a purpose: it becomes the home for this stack's category (nearest first). */
    private Box startEmpty(ItemStack s) {
        if (leafy.getMode() != LeafyTravelerEntity.Mode.ORGANIZE || !leafy.hasCharm()) return null;
        String cat = category(s);
        if (boxes.values().stream().anyMatch(b -> b.crate == null && b.isFor(cat))) return null;   // it has one (full)
        Box best = null; double bd = Double.MAX_VALUE;
        for (Box b : boxes.values()) {
            if (b.crate != null || !b.empty() || b.label != null || b.theme != null || !room(b, s)) continue;
            double d = BlockPos.of(b.pos).distSqr(leafy.blockPosition());
            if (d < bd) { bd = d; best = b; }
        }
        if (best != null) {
            best.theme = cat; started.put(best.pos, cat);
            LeafySocial.call(leafy, "storage", cat, BlockPos.of(best.pos));      // tells nearby Leafies about the new chest
        }
        return best;
    }

    /** The nearest chest holding a stack that has a clearly better place, or null. */
    private BlockPos collectTarget(long now) {
        BlockPos best = null; double bestD = Double.MAX_VALUE;
        for (Box b : boxes.values()) {
            if (b.crate != null) continue;
            BlockPos p = BlockPos.of(b.pos);
            if (recent(p, now) || claimedByAnother(p)) continue;
            boolean any = false;
            for (int i = 0; i < b.h.getSlots() && !any; i++) {
                ItemStack s = b.h.getStackInSlot(i);
                if (!s.isEmpty() && betterPlace(b, s) != null) any = true;
            }
            if (!any) continue;
            double d = p.distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    /** One step of the current job: true if something moved. */
    private boolean workOnce(IItemHandler chest) {
        IItemHandler bp = LeafyBackpacks.inventory(leafy.getBackpack());
        if (bp == null) return false;
        Map<String, Long> homes = leafy.homes();
        long here = target.asLong();
        if (job == Job.FETCH) {
            Box b = boxes.get(here);
            if (b == null || b.crate == null || !hasRoom(bp)) { why = b == null ? "it isn't in his survey" : !hasRoom(bp) ? "his backpack is full" : "it isn't a crate"; return false; }
            IItemHandler in = b.crate;
            var res = com.aof.buddies.mind.storage.mc.StorageIndexData.get((ServerLevel) leafy.level()).reservations();
            long t = leafy.level().getGameTime();
            // what has a place goes first; something with no place only if there's still somewhere for it (owner, 13 Dec)
            for (int pass = 0; pass < 2; pass++)
                for (int i = 0; i < in.getSlots(); i++) {
                    ItemStack st = in.getStackInSlot(i);
                    if (st.isEmpty() || res.available(here, key(st), count(in, key(st)), leafy.getUUID(), t) <= 0) continue;
                    boolean known = hasPlace(st);
                    if (pass == 0 ? !known : (known || !somewhereFor(st, b))) continue;
                    if (move(in, i, bp, here, -1)) return true;
                }
            int left = homeless(in, b);
            if (left > 0) tellLeft(here, left);
            if (why.isEmpty()) why = CrateFaces.empty(in) ? "the crate's inbox was empty"
                    : left > 0 ? left + " things in the inbox have no place here" : "everything in the inbox was set aside for another Leafy, or " + moveFail;
            return false;
        }
        if (job == Job.DEPOSIT) {
            for (int i = 0; i < bp.getSlots(); i++) {
                ItemStack s = bp.getStackInSlot(i);
                if (s.isEmpty() || !Long.valueOf(here).equals(homes.get(key(s)))) continue;
                String k = key(s);
                int had = s.getCount();
                if (move(bp, i, chest, here, +1)) {
                    Box tb = boxes.get(here);
                    if (tb != null && tb.crate != null) tellLeft(here, had);          // back in the crate: say so
                    if (tb == null || tb.crate == null) CarryTracker.of(leafy.level()).leafyPut(k, here, leafy.level().getGameTime());
                    return true;
                }
            }
            if (why.isEmpty()) why = "nothing in his backpack was for it" + (moveFail.isEmpty() ? "" : " (" + moveFail + ")");
            return false;
        }
        Box b = boxes.get(here);
        if (b == null || !hasRoom(bp)) { why = b == null ? "it isn't in his survey" : "his backpack is full"; return false; }
        int candidates = 0;
        for (int i = 0; i < chest.getSlots(); i++) {
            ItemStack s = chest.getStackInSlot(i);
            if (s.isEmpty()) continue;
            Box to = betterPlace(b, s);
            if (to == null) continue;
            candidates++;
            String k = key(s);
            if (move(chest, i, bp, here, -1)) { homes.put(k, to.pos); promise(to.pos); return true; }
            if (why.isEmpty()) why = "planned to take " + s.getCount() + " " + k + " (to " + BlockPos.of(to.pos).toShortString() + ") but " + moveFail;
        }
        if (candidates == 0 && why.isEmpty()) why = "on a closer look nothing here belongs elsewhere (" + chest.getSlots() + " slots)";
        return false;
    }

    // ------------------------------------------------------------------ categories

    /** What kind of thing a stack is (the sorting engine's categories). */
    static String category(ItemStack s) { return LeafyPlacer.category(s); }

    /** True when two positions are the same storage (the two halves of a double chest count as one). */
    static boolean sameStorage(ServerLevel level, long a, long b) {
        return a == b || com.aof.buddies.mind.storage.mc.StorageIndexData.canonical(level, BlockPos.of(a)).equals(
                com.aof.buddies.mind.storage.mc.StorageIndexData.canonical(level, BlockPos.of(b)));
    }

    /** Moves a stack between his backpack and the storage at {@code pos}; {@code sign} is +1 into that storage, -1 out
     *  of it. Tells LeafyLearning, so a player who has that storage open isn't credited with his moves. */
    /** A slot at this destination is promised to his delivery (spec 15), for as long as a delivery reasonably takes. */
    private void promise(long dest) {
        if (!(leafy.level() instanceof net.minecraft.server.level.ServerLevel l)) return;
        long n = leafy.homes().values().stream().filter(v -> v == dest).count();
        com.aof.buddies.mind.storage.mc.StorageIndexData.get(l).reservations().slots(dest, leafy.getUUID(), (int) Math.max(1, n), l.getGameTime(), 2400);
    }

    private String moveFail = "";
    private boolean move(IItemHandler from, int slot, IItemHandler to, long pos, int sign) {
        ItemStack s = from.getStackInSlot(slot);
        ItemStack out = from.extractItem(slot, Math.min(s.getCount(), s.getMaxStackSize()), true);
        if (out.isEmpty()) { moveFail = "the container wouldn't give it up (" + from.getClass().getSimpleName() + ")"; return false; }
        int fits = out.getCount() - ItemHandlerHelper.insertItemStacked(to, out, true).getCount();
        if (fits <= 0) { moveFail = "it didn't fit (" + to.getClass().getSimpleName() + ")"; return false; }
        String k = key(out);
        int fromBefore = count(from, k), toBefore = count(to, k);
        ItemStack real = from.extractItem(slot, fits, false);
        ItemStack left = ItemHandlerHelper.insertItemStacked(to, real, false);
        if (!left.isEmpty()) from.insertItem(slot, left, false);
        // the transfer, checked: what left one inventory must be what arrived in the other (the inventories are the truth)
        if (leafy.level() instanceof net.minecraft.server.level.ServerLevel lvl)
            com.aof.buddies.mind.storage.mc.StorageIndexData.get(lvl).transfers.record(lvl.getGameTime(), leafy.getUUID().toString().substring(0, 8),
                    sign < 0 ? pos : 0, sign > 0 ? pos : 0, k, fits, fromBefore - count(from, k), count(to, k) - toBefore);
        if (leafy.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            LeafyLearning.leafyMoved(sl, pos, k, sign * (fits - left.getCount()));
            com.aof.buddies.mind.storage.mc.StorageIndexData.changed(sl, BlockPos.of(pos));
            var idx = com.aof.buddies.mind.storage.mc.StorageIndexData.get(sl);
            String me = leafy.getUUID().toString().substring(0, 8);
            int moved = fits - left.getCount();
            if (sign < 0) idx.transfers.open(sl.getGameTime(), me, pos, k, moved);           // taken: a delivery under way
            else {                                                                          // delivered: close what it finishes
                int rest = moved;
                for (var o : idx.transfers.openFor(me, k)) {
                    if (rest <= 0) break;
                    int part = Math.min(rest, o.amount());
                    idx.transfers.close(o.id(), pos, part, sl.getGameTime());
                    rest -= part;
                }
                if (leafy.homes().values().stream().noneMatch(v -> v == pos)) idx.reservations().releaseSlots(pos, leafy.getUUID());
            }
        }
        leafy.itemMoves++;
        return true;
    }

    private static int count(IItemHandler h, String k) {
        int n = 0;
        for (int i = 0; i < h.getSlots(); i++) { ItemStack st = h.getStackInSlot(i); if (!st.isEmpty() && key(st).equals(k)) n += st.getCount(); }
        return n;
    }

    /** "Why would this go there?" for /storage why. */
    String explain(ItemStack s) {
        if (boxes.isEmpty() || !(leafy.level() instanceof net.minecraft.server.level.ServerLevel l)) return "he hasn't looked at his storage yet";
        return LeafyPlacer.explain(boxes, s, l, leafy.getHome().asLong());
    }

    static String key(ItemStack s) {
        var id = ForgeRegistries.ITEMS.getKey(s.getItem());
        // gear and other single items (swords, armor, tools, potions, books...) group by item type alone:
        // durability, enchantments and affixes don't split them up. Stackables keep their NBT, since only
        // matching stacks can merge in a chest anyway.
        if (s.getMaxStackSize() == 1 || s.isDamageableItem()) return String.valueOf(id);
        return s.hasTag() ? id + s.getTag().toString() : String.valueOf(id);
    }

    private static boolean inBackpack(IItemHandler bp, String k) {
        for (int i = 0; i < bp.getSlots(); i++) { ItemStack s = bp.getStackInSlot(i); if (!s.isEmpty() && key(s).equals(k)) return true; }
        return false;
    }

    private static int freeSlots(IItemHandler bp) {
        int n = 0;
        for (int i = 0; i < bp.getSlots(); i++) if (bp.getStackInSlot(i).isEmpty()) n++;
        return n;
    }

    /** Somewhere he knows to put this: a lesson, a chest for its kind, or a related one (not counting an empty chest). */
    private boolean hasPlace(ItemStack s) {
        return place(s, Long.MIN_VALUE) != null;
    }

    /** The last resorts for something with no place: an empty chest nobody gave a purpose, or the crate's unsure row. */
    private boolean somewhereFor(ItemStack s, Box crate) {
        for (Box b : boxes.values())
            if (b.crate == null && b.empty() && b.label == null && b.theme == null && room(b, s)) return true;
        return crate != null && ItemHandlerHelper.insertItemStacked(crate.h, s.copyWithCount(1), true).isEmpty();
    }

    /** Whether the crate's inbox holds anything he can do something with. */
    private boolean fetchable(Box crate) {
        if (CrateFaces.empty(crate.crate)) return false;
        for (int i = 0; i < crate.crate.getSlots(); i++) {
            ItemStack st = crate.crate.getStackInSlot(i);
            if (!st.isEmpty() && (hasPlace(st) || somewhereFor(st, crate))) return true;
        }
        int left = homeless(crate.crate, crate);
        if (left > 0) tellLeft(crate.pos, left);
        return false;
    }

    private int homeless(IItemHandler in, Box crate) {
        int n = 0;
        for (int i = 0; i < in.getSlots(); i++) {
            ItemStack st = in.getStackInSlot(i);
            if (!st.isEmpty() && !hasPlace(st) && !somewhereFor(st, crate)) n += st.getCount();
        }
        return n;
    }

    private static final Map<Long, Long> TOLD = new HashMap<>();

    /** One short message to the players nearby: what he couldn't find a place for is waiting in the crate (at most
     *  once every two minutes for a crate). */
    private void tellLeft(long crate, int n) {
        if (!(leafy.level() instanceof ServerLevel sl)) return;
        long now = sl.getGameTime();
        Long last = TOLD.get(crate);
        if (last != null && now - last < 2400 && now >= last) return;
        TOLD.put(crate, now);
        BlockPos c = BlockPos.of(crate);
        net.minecraft.network.chat.Component msg = net.minecraft.network.chat.Component.translatable("message.aof_buddies.leafy.no_place", n)
                .withStyle(net.minecraft.ChatFormatting.GOLD);
        for (var p : sl.players()) if (p.blockPosition().distSqr(c) < 32 * 32) p.displayClientMessage(msg, true);
    }

    private static boolean hasRoom(IItemHandler bp) {
        for (int i = 0; i < bp.getSlots(); i++) if (bp.getStackInSlot(i).isEmpty()) return true;
        return false;
    }

    private boolean recent(BlockPos p, long now) {
        Long last = lastVisit.get(p.asLong());
        if (last != null && now - last < 60) return true;
        Long until = emptyUntil.get(p.asLong());
        if (until == null) return false;
        Box b = boxes.get(p.asLong());
        if (until > now && b != null && Integer.valueOf(signature(b)).equals(emptySig.get(p.asLong()))) return true;
        emptyUntil.remove(p.asLong()); emptySig.remove(p.asLong());
        return false;
    }

    private static int signature(Box b) { return b.items.hashCode() * 31 + (b.crate != null ? CrateFaces.empty(b.crate) ? 1 : 2 : 0); }

    /** A whole visit moved nothing: park this container for this Leafy, and say why in the log (once per 5 minutes). */
    private void nothingHere(BlockPos p) {
        long now = leafy.level().getGameTime();
        Box b = boxes.get(p.asLong());
        emptyUntil.put(p.asLong(), now + 2400);
        emptySig.put(p.asLong(), b == null ? 0 : signature(b));
        Long last = LOGGED.get(p.asLong());
        if (last == null || now - last > 6000 || now < last) {
            LOGGED.put(p.asLong(), now);
            LOG.info("[aof_buddies] Leafy {} opened {} to {} and moved nothing{}", leafy.getUUID().toString().substring(0, 8),
                    p.toShortString(), job.name().toLowerCase(java.util.Locale.ROOT), why.isEmpty() ? "" : ": " + why);
        }
    }

    /** Dungeon and structure chests that haven't been looted yet, and Lootr chests, are never touched. */
    private static final java.lang.reflect.Field LOOT_TABLE = lootField();
    private static java.lang.reflect.Field lootField() {
        try { return net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.class, "f_59605_"); }
        catch (Exception e) { return null; }
    }

    static boolean isLoot(BlockEntity be) {
        if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity r && LOOT_TABLE != null) {
            try { if (LOOT_TABLE.get(r) != null) return true; } catch (IllegalAccessException ignored) {}
        }
        var key = ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(be.getType());
        return key != null && key.getNamespace().equals("lootr");
    }

    /** Two travelers never work the same chest at once. */
    /** Another Leafy has claimed this chest on the world's social board (no scanning of other Leafies). */
    private boolean claimedByAnother(BlockPos p) { return LeafySocial.claimedByOther(leafy, p); }

    BlockPos currentTarget() { return target; }

    String debug() {
        return "target=" + (target == null ? "-" : target.toShortString()) + " job=" + job + " phase=" + phase + " ticks=" + ticks
                + " finished=" + finished + " nextScan=" + (nextScan - leafy.tickCount) + " gathering=" + gathering
                + " stand=" + (stand == null ? "-" : stand.toShortString()) + " nav=" + leafy.getNavigation().isDone()
                + " boxes=" + boxes.size();
    }

    /** The nearest Sorting Crate in the current survey, if any. */
    private Box crateBox() {
        Box best = null; double bestD = Double.MAX_VALUE;
        for (Box b : boxes.values()) {
            if (b.crate == null) continue;
            double d = BlockPos.of(b.pos).distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = b; }
        }
        return best;
    }

    /** Extra storage blocks Leafy treats as chests: data/aof_buddies/tags/blocks/leafy_storage.json. */
    static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> STORAGE_TAG =
            net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation("aof_buddies", "leafy_storage"));

    /** Every chest-like block of any kind and tier: vanilla and Quark chests and barrels, our crates, all Sophisticated
     *  Storage chests, barrels and shulkers, Farmer's Delight cabinets, Storage Delight drawers, and anything in the
     *  leafy_storage tag. Never Ender Storage: its contents are shared with other players. */
    /** Storage the Storage Index has an adapter for (vanilla chests, barrels and shulker boxes, crates, and the
     *  supported storage mods: see StorageAdapters). */
    public static boolean isStorage(BlockEntity be) { return com.aof.buddies.mind.storage.mc.StorageAdapters.of(be) != null; }

    private IItemHandler handler(BlockPos p) {
        BlockEntity be = leafy.level().getBlockEntity(p);
        var a = com.aof.buddies.mind.storage.mc.StorageAdapters.of(be);
        return a == null ? null : a.inventory((ServerLevel) leafy.level(), p, be);
    }

    /**
     * Whether this storage is a player's (Storage Index spec 7, owner's rules of 13 Dec): one a player placed (either
     * half of a double chest), one labelled with an item frame, or one marked with the staff. Found isn't the same as yours: a village or ruin
     * chest nearby is left alone.
     */
    public static boolean authorised(ServerLevel level, BlockPos p, PlacedStorage placed) {
        if (placed.contains(p) || frameLabel(level, p) != null) return true;
        if (com.aof.buddies.mind.storage.mc.StorageMarksData.get(level).isMarked(com.aof.buddies.mind.storage.mc.StorageIndexData.canonical(level, p))) return true;
        BlockPos other = com.aof.buddies.mind.storage.mc.StorageAdapters.partner(level.getBlockState(p), p);
        if (other != null && placed.contains(other)) return true;
        return false;
    }

    /** Opens or closes the chest the way a player would: the lid (or barrel) moves for everyone, with its sound. */
    private void lid(BlockPos p, boolean open) {
        lidOpen = open;
        var level = leafy.level();
        var state = level.getBlockState(p);
        BlockEntity be = level.getBlockEntity(p);
        if (be instanceof ChestBlockEntity) {
            level.blockEvent(p, state.getBlock(), 1, open ? 1 : 0);
            if (state.hasProperty(net.minecraft.world.level.block.ChestBlock.TYPE)
                    && state.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE) {
                BlockPos other = p.relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state));
                level.blockEvent(other, level.getBlockState(other).getBlock(), 1, open ? 1 : 0);
            }
            level.playSound(null, p, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, 0.95f + leafy.getRandom().nextFloat() * 0.1f);
            return;
        }
        boolean barrel = false;
        for (var prop : state.getProperties())
            if (prop instanceof net.minecraft.world.level.block.state.properties.BooleanProperty bp && prop.getName().equals("open")) {
                level.setBlock(p, state.setValue(bp, open), 3);
                barrel = true;
            }
        if (be != null && ModList.get().isLoaded("sophisticatedstorage")) StorageLids.set(level, p, be, open);
        level.playSound(null, p, barrel ? (open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE)
                : (open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE), SoundSource.BLOCKS, 0.5f, 0.95f + leafy.getRandom().nextFloat() * 0.1f);
    }
}
