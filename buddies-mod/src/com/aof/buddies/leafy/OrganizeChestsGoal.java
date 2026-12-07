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
    static final int HOME_RADIUS = 16;
    private static final int FOLLOW_RADIUS = 8, TIMEOUT = 300;
    private final LeafyTravelerEntity leafy;
    private final Map<Long, Long> lastVisit = new HashMap<>();
    private BlockPos target, stand;
    private int ticks, phase, nextScan;
    private boolean finished, lidOpen;
    private enum Job { DEPOSIT, COLLECT }
    private Job job = Job.DEPOSIT;   // phase 0 walking, 1 opening, 2 sorting

    public OrganizeChestsGoal(LeafyTravelerEntity leafy) {
        this.leafy = leafy;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean allowed() {
        if (!leafy.isTame() || leafy.isHiding() || leafy.getBackpack().isEmpty() || !ModList.get().isLoaded("sophisticatedbackpacks")) return false;
        LeafyTravelerEntity.Mode m = leafy.getMode();
        if (m == LeafyTravelerEntity.Mode.STAY) return false;
        if (m == LeafyTravelerEntity.Mode.FOLLOW) {
            var owner = leafy.getOwner();
            return owner != null && owner.distanceToSqr(leafy) < 12 * 12;
        }
        return true;
    }

    @Override
    public boolean canUse() {
        if (leafy.tickCount < nextScan || !allowed()) return false;
        nextScan = leafy.tickCount + 40 + leafy.getRandom().nextInt(20);
        target = findChest();
        return target != null;
    }

    @Override public boolean canContinueToUse() { return target != null && !finished && ticks < TIMEOUT && allowed(); }

    @Override
    public void start() {
        ticks = 0; phase = 0; finished = false;
        stand = standSpot(target);
        leafy.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 1.0);
    }

    @Override
    public void stop() {
        if (lidOpen && target != null) lid(target, false);
        leafy.setWorking(false);
        if (target != null) lastVisit.put(target.asLong(), leafy.level().getGameTime());
        target = null; phase = 0;
        nextScan = leafy.tickCount + 60;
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
            boolean closeEnough = leafy.getNavigation().isDone() && leafy.position().distanceToSqr(cx, target.getY(), cz) < 2.2 * 2.2;
            if (there || closeEnough) {
                leafy.getNavigation().stop();
                phase = 1; ticks = Math.min(ticks, TIMEOUT - 140);
                face(cx, cz);
                leafy.triggerAnim("main", "open_chest");
            } else if (ticks % 20 == 0) leafy.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 1.0);
            return;
        }
        face(cx, cz);
        if (phase == 1) {
            if (ticks % 10 == 0 && !lidOpen) lid(target, true);   // the lid comes up as his hands reach it
            if (ticks % 24 == 0) { phase = 2; leafy.setWorking(true); }
            return;
        }
        // sorting: one stack every few ticks so it reads as him digging through the pack
        if (ticks % 6 != 0) return;
        IItemHandler chest = handler(target);
        boolean moved = chest != null && workOnce(chest);
        if (moved) leafy.playSound(SoundEvents.BUNDLE_INSERT, 0.6f, 0.9f + leafy.getRandom().nextFloat() * 0.3f);
        else { leafy.sparkle(); finished = true; }    // done with this chest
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
        final Map<String, Integer> cats = new HashMap<>(), items = new HashMap<>();
        int stacks;
        Box(long pos, IItemHandler h) { this.pos = pos; this.h = h; }
        boolean isFor(String cat) { return cat.equals(label) || (label == null && cat.equals(theme)); }
        boolean empty() { return stacks == 0; }
    }

    private Map<Long, Box> boxes = new HashMap<>();
    private final Map<Long, String> started = new HashMap<>();          // empty chests he has begun for a category
    private final Map<String, Long> settled = new HashMap<>();          // items with nowhere better to go: leave them a while
    private final java.util.Set<String> collectKeys = new java.util.HashSet<>();

    private Map<Long, Box> survey(ServerLevel level, BlockPos centre, int r, boolean organize) {
        Map<Long, Box> out = new HashMap<>();
        PlacedStorage placed = PlacedStorage.get(level);
        for (int cx = (centre.getX() - r) >> 4; cx <= (centre.getX() + r) >> 4; cx++)
            for (int cz = (centre.getZ() - r) >> 4; cz <= (centre.getZ() + r) >> 4; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> e : ch.getBlockEntities().entrySet()) {
                    BlockPos p = e.getKey();
                    if (Math.abs(p.getX() - centre.getX()) > r || Math.abs(p.getZ() - centre.getZ()) > r || Math.abs(p.getY() - centre.getY()) > 6) continue;
                    if (!isStorage(e.getValue()) || isLoot(e.getValue())) continue;
                    // following you: only storage a player put down, or one someone labelled with an item frame
                    // (chests placed before this was tracked, or by machines, count once they're labelled)
                    if (!organize && !placed.contains(p) && frameLabel(level, p) == null) continue;
                    IItemHandler h = handler(p);
                    if (h == null) continue;
                    Box b = new Box(p.asLong(), h);
                    for (int i = 0; i < h.getSlots(); i++) {
                        ItemStack st = h.getStackInSlot(i);
                        if (st.isEmpty()) continue;
                        b.stacks++;
                        b.cats.merge(category(st), 1, Integer::sum);
                        b.items.merge(key(st), 1, Integer::sum);
                    }
                    b.label = frameLabel(level, p);
                    if (b.label == null && b.stacks > 0) {
                        var top = b.cats.entrySet().stream().max(Map.Entry.comparingByValue()).get();
                        if (top.getValue() * 2 >= b.stacks + (b.stacks <= 2 ? 0 : 1)) b.theme = top.getKey();   // at least half its stacks
                    }
                    if (b.label == null && b.theme == null && b.empty()) b.theme = started.get(b.pos);
                    out.put(b.pos, b);
                }
            }
        started.keySet().removeIf(k -> !out.containsKey(k));
        return out;
    }

    /** An item frame hanging on the chest names what it's for. */
    private static String frameLabel(ServerLevel level, BlockPos p) {
        for (var f : level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(p).inflate(1.0))) {
            if (!f.getPos().relative(f.getDirection().getOpposite()).equals(p)) continue;
            ItemStack shown = f.getItem();
            if (!shown.isEmpty()) return category(shown);
        }
        return null;
    }

    /** How well a chest suits a stack: 0 = not at all. */
    private static int fit(Box b, String cat, String k) {
        boolean same = b.items.containsKey(k);
        if (b.label != null) return b.label.equals(cat) ? (same ? 100 : 90) : 0;
        if (cat.equals(b.theme)) return same ? 80 : 70;
        return same ? 40 : 0;
    }

    private static boolean room(Box b, ItemStack s) {
        return ItemHandlerHelper.insertItemStacked(b.h, s.copyWithCount(1), true).isEmpty();
    }

    /** The best place for a stack, never the chest it's leaving. */
    private Box place(ItemStack s, long from) {
        String cat = category(s), k = key(s);
        Box best = null; int bestFit = 0; double bestD = Double.MAX_VALUE;
        for (Box b : boxes.values()) {
            if (b.pos == from) continue;
            int f = fit(b, cat, k);
            if (f <= 0 || !room(b, s)) continue;
            double d = BlockPos.of(b.pos).distSqr(leafy.blockPosition());
            if (f > bestFit || (f == bestFit && d < bestD)) { best = b; bestFit = f; bestD = d; }
        }
        return best;
    }

    /** True when the stack in this chest should move: the chest isn't for it and somewhere clearly better has room. */
    private Box betterPlace(Box here, ItemStack s) {
        String cat = category(s), k = key(s);
        if (here.isFor(cat)) return null;
        Long until = settled.get(k);
        if (until != null && until > leafy.level().getGameTime()) return null;
        Box to = place(s, here.pos);
        if (to == null) return null;
        int fHere = here.label != null ? 0 : (here.items.getOrDefault(k, 0) > 1 ? 40 : 0);
        return fit(to, cat, k) > fHere ? to : null;
    }

    private BlockPos findChest() {
        ServerLevel level = (ServerLevel) leafy.level();
        boolean organize = leafy.getMode() == LeafyTravelerEntity.Mode.ORGANIZE;
        BlockPos centre = organize ? leafy.getHome() : leafy.blockPosition();
        long now = level.getGameTime();
        IItemHandler bp = LeafyBackpacks.inventory(leafy.getBackpack());
        if (bp == null) return null;
        boxes = survey(level, centre, organize ? HOME_RADIUS : FOLLOW_RADIUS, organize);
        if (boxes.isEmpty()) return null;
        settled.values().removeIf(t -> t < now);
        Map<String, Long> homes = leafy.homes();
        homes.keySet().removeIf(k -> !inBackpack(bp, k));

        // 1. deliver what he's carrying, each stack to its place
        BlockPos best = null; double bestD = Double.MAX_VALUE;
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.getStackInSlot(i);
            if (s.isEmpty()) continue;
            String k = key(s);
            Long planned = homes.get(k);
            Box to = planned != null ? boxes.get(planned) : null;
            if (to == null || fit(to, category(s), k) <= 0 || !room(to, s)) to = place(s, Long.MIN_VALUE);
            if (to == null) {                                            // nowhere it belongs: the emptiest unsorted chest
                for (Box b : boxes.values())
                    if (b.label == null && b.theme == null && room(b, s) && (to == null || b.stacks < to.stacks)) to = b;
                if (to == null) for (Box b : boxes.values()) if (room(b, s) && (to == null || b.stacks < to.stacks)) to = b;
                if (to == null) continue;
                settled.put(k, now + 2400);                              // and don't pick it up again for two minutes
            }
            homes.put(k, to.pos);
            BlockPos p = BlockPos.of(to.pos);
            if (recent(p, now) || claimedByAnother(p)) continue;
            double d = p.distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = p; }
        }
        if (best != null) { job = Job.DEPOSIT; return best; }
        if (!organize || !leafy.hasCharm() || !hasRoom(bp)) return null;

        // 2. start a chest for any category scattered over mixed chests that has no chest of its own
        Map<String, Integer> stray = new HashMap<>();
        for (Box b : boxes.values())
            for (var e : b.cats.entrySet()) if (!b.isFor(e.getKey())) stray.merge(e.getKey(), e.getValue(), Integer::sum);
        for (var e : stray.entrySet()) {
            if (e.getValue() < 3) continue;
            boolean hasHome = boxes.values().stream().anyMatch(b -> b.isFor(e.getKey()));
            if (hasHome) continue;
            boxes.values().stream().filter(b -> b.empty() && b.label == null && b.theme == null).findFirst()
                    .ifPresent(b -> { b.theme = e.getKey(); started.put(b.pos, e.getKey()); });
        }

        // 3. fetch out-of-place stacks
        collectKeys.clear();
        for (Box b : boxes.values()) {
            BlockPos p = BlockPos.of(b.pos);
            if (recent(p, now) || claimedByAnother(p)) continue;
            boolean any = false;
            for (int i = 0; i < b.h.getSlots(); i++) {
                ItemStack s = b.h.getStackInSlot(i);
                if (s.isEmpty() || betterPlace(b, s) == null) continue;
                any = true;
            }
            if (!any) continue;
            double d = p.distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = p; }
        }
        if (best != null) job = Job.COLLECT;
        return best;
    }

    /** One step of the current job: true if something moved. */
    private boolean workOnce(IItemHandler chest) {
        IItemHandler bp = LeafyBackpacks.inventory(leafy.getBackpack());
        if (bp == null) return false;
        Map<String, Long> homes = leafy.homes();
        long here = target.asLong();
        if (job == Job.DEPOSIT) {
            for (int i = 0; i < bp.getSlots(); i++) {
                ItemStack s = bp.getStackInSlot(i);
                if (s.isEmpty() || !Long.valueOf(here).equals(homes.get(key(s)))) continue;
                if (move(bp, i, chest)) return true;
            }
            return false;
        }
        Box b = boxes.get(here);
        if (b == null || !hasRoom(bp)) return false;
        for (int i = 0; i < chest.getSlots(); i++) {
            ItemStack s = chest.getStackInSlot(i);
            if (s.isEmpty()) continue;
            Box to = betterPlace(b, s);
            if (to == null) continue;
            String k = key(s);
            if (move(chest, i, bp)) { homes.put(k, to.pos); return true; }
        }
        return false;
    }

    // ------------------------------------------------------------------ categories
    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> T_GEMS = Tags.Items.GEMS;

    /** What kind of thing a stack is, the way someone sorting a storeroom would group it. */
    static String category(ItemStack s) {
        var item = s.getItem();
        var id = ForgeRegistries.ITEMS.getKey(item);
        String path = id == null ? "" : id.getPath();
        // match whole words of the item's name: "ring" must not catch string, herring or a Create bearing
        java.util.Set<String> w = new java.util.HashSet<>(java.util.Arrays.asList(path.split("_")));
        if (item instanceof net.minecraft.world.item.EnchantedBookItem || item instanceof net.minecraft.world.item.BookItem
                || item instanceof net.minecraft.world.item.WritableBookItem || item instanceof net.minecraft.world.item.WrittenBookItem
                || path.equals("paper") || w.contains("scroll") || w.contains("tome")) return "books";
        if (item instanceof net.minecraft.world.item.ArmorItem || item instanceof net.minecraft.world.item.ShieldItem
                || item instanceof net.minecraft.world.item.ElytraItem || path.endsWith("_helmet") || path.endsWith("_chestplate")
                || path.endsWith("_leggings") || path.endsWith("_boots")) return "armor";
        if (item instanceof net.minecraft.world.item.DiggerItem || item instanceof net.minecraft.world.item.ShearsItem
                || item instanceof net.minecraft.world.item.FishingRodItem || item instanceof net.minecraft.world.item.FlintAndSteelItem
                || item instanceof net.minecraft.world.item.HoeItem) return "tools";
        if (item instanceof net.minecraft.world.item.SwordItem || item instanceof net.minecraft.world.item.ProjectileWeaponItem
                || item instanceof net.minecraft.world.item.TridentItem || item instanceof net.minecraft.world.item.ArrowItem
                || (s.isDamageableItem() && s.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        .containsKey(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE))) return "weapons";
        boolean block = item instanceof net.minecraft.world.item.BlockItem;
        if (!block && (w.contains("ring") || w.contains("amulet") || w.contains("necklace") || w.contains("talisman")
                || w.contains("charm") || w.contains("belt") || w.contains("trinket") || w.contains("pendant"))) return "trinkets";
        if (s.is(T_GEMS) || !block && (w.contains("gem") || w.contains("diamond") || w.contains("sapphire") || w.contains("ruby"))
                || path.equals("emerald") || path.equals("amethyst_shard")) return "gems";
        if (item instanceof net.minecraft.world.item.PotionItem || w.contains("potion") || w.contains("flask") || w.contains("elixir")) return "potions";
        if (s.is(Tags.Items.INGOTS) || s.is(Tags.Items.NUGGETS) || s.is(Tags.Items.RAW_MATERIALS) || s.is(Tags.Items.ORES)
                || s.is(Tags.Items.STORAGE_BLOCKS) || s.is(Tags.Items.DUSTS)) return "metals";
        if (s.isEdible()) return "food";
        if (s.is(Tags.Items.SEEDS) || s.is(Tags.Items.CROPS) || s.is(net.minecraft.tags.ItemTags.SAPLINGS) || s.is(net.minecraft.tags.ItemTags.FLOWERS)) return "farming";
        if (s.is(Tags.Items.BONES) || s.is(Tags.Items.STRING) || s.is(Tags.Items.GUNPOWDER) || s.is(Tags.Items.ENDER_PEARLS)
                || s.is(Tags.Items.LEATHER) || s.is(Tags.Items.FEATHERS) || s.is(Tags.Items.SLIMEBALLS) || s.is(Tags.Items.RODS_BLAZE)
                || path.equals("rotten_flesh") || path.equals("spider_eye") || path.equals("phantom_membrane")) return "mob_drops";
        if (item instanceof net.minecraft.world.item.BlockItem) {
            if (s.is(net.minecraft.tags.ItemTags.LOGS) || s.is(net.minecraft.tags.ItemTags.PLANKS) || s.is(net.minecraft.tags.ItemTags.WOODEN_SLABS)
                    || s.is(net.minecraft.tags.ItemTags.WOODEN_STAIRS)) return "wood";
            if (s.is(Tags.Items.STONE) || s.is(Tags.Items.COBBLESTONE) || s.is(net.minecraft.tags.ItemTags.STONE_BRICKS)
                    || path.contains("deepslate") || path.contains("andesite") || path.contains("diorite") || path.contains("granite")) return "stone";
            if (s.is(net.minecraft.tags.ItemTags.DIRT) || s.is(Tags.Items.SAND) || s.is(Tags.Items.GRAVEL)) return "earth";
            return "blocks";
        }
        return "misc";
    }

    private static boolean move(IItemHandler from, int slot, IItemHandler to) {
        ItemStack s = from.getStackInSlot(slot);
        ItemStack out = from.extractItem(slot, Math.min(s.getCount(), s.getMaxStackSize()), true);
        if (out.isEmpty()) return false;
        int fits = out.getCount() - ItemHandlerHelper.insertItemStacked(to, out, true).getCount();
        if (fits <= 0) return false;
        ItemStack real = from.extractItem(slot, fits, false);
        ItemStack left = ItemHandlerHelper.insertItemStacked(to, real, false);
        if (!left.isEmpty()) from.insertItem(slot, left, false);
        return true;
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

    private static boolean hasRoom(IItemHandler bp) {
        for (int i = 0; i < bp.getSlots(); i++) if (bp.getStackInSlot(i).isEmpty()) return true;
        return false;
    }

    private boolean recent(BlockPos p, long now) {
        Long last = lastVisit.get(p.asLong());
        return last != null && now - last < 100;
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
    private boolean claimedByAnother(BlockPos p) {
        return LeafyTravelerEntity.near(leafy.level(), leafy.getBoundingBox().inflate(HOME_RADIUS * 2)).stream()
                .anyMatch(o -> o != leafy && o.goalTarget() != null && o.goalTarget().equals(p));
    }

    BlockPos currentTarget() { return target; }

    static boolean isStorage(BlockEntity be) {
        if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) return true;
        var key = ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(be.getType());
        return key != null && key.getNamespace().equals("sophisticatedstorage") && !key.getPath().contains("controller");
    }

    private IItemHandler handler(BlockPos p) {
        BlockEntity be = leafy.level().getBlockEntity(p);
        return be == null || !isStorage(be) ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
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
