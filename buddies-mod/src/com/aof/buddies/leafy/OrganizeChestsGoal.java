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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Walks to a nearby chest that already holds something in his backpack, opens it, and moves every matching
 * item across. In Organize mode he works the chests around the spot he was told to stay at; in Follow mode he
 * only does it for chests he passes close to while you're nearby.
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
     * Picks the next job.
     * DEPOSIT: carry backpack items to the chest that is their home.
     * COLLECT (sorting charm, Organize only): pick up stacks sitting in a chest that isn't their home.
     * An item's home is the chest that holds most of it; once chosen it only moves if that chest runs out,
     * so he never shuffles the same stack back and forth.
     */
    private BlockPos findChest() {
        ServerLevel level = (ServerLevel) leafy.level();
        boolean organize = leafy.getMode() == LeafyTravelerEntity.Mode.ORGANIZE;
        BlockPos centre = organize ? leafy.getHome() : leafy.blockPosition();
        int r = organize ? HOME_RADIUS : FOLLOW_RADIUS;
        long now = level.getGameTime();
        IItemHandler bp = LeafyBackpacks.inventory(leafy.getBackpack());
        if (bp == null) return null;

        // every storage block he may use, and what's in it
        Map<Long, IItemHandler> chests = new HashMap<>();
        Map<String, Map<Long, Integer>> counts = new HashMap<>();
        PlacedStorage placed = PlacedStorage.get(level);
        for (int cx = (centre.getX() - r) >> 4; cx <= (centre.getX() + r) >> 4; cx++)
            for (int cz = (centre.getZ() - r) >> 4; cz <= (centre.getZ() + r) >> 4; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> e : ch.getBlockEntities().entrySet()) {
                    BlockPos p = e.getKey();
                    if (Math.abs(p.getX() - centre.getX()) > r || Math.abs(p.getZ() - centre.getZ()) > r || Math.abs(p.getY() - centre.getY()) > 6) continue;
                    if (!isStorage(e.getValue()) || isLoot(e.getValue())) continue;
                    // following you, he only touches storage a player put down; organizing, everything in his area
                    if (!organize && !placed.contains(p)) continue;
                    IItemHandler h = handler(p);
                    if (h == null) continue;
                    chests.put(p.asLong(), h);
                    for (int i = 0; i < h.getSlots(); i++) {
                        ItemStack s = h.getStackInSlot(i);
                        if (!s.isEmpty()) counts.computeIfAbsent(key(s), k -> new HashMap<>()).merge(p.asLong(), s.getCount(), Integer::sum);
                    }
                }
            }
        if (chests.isEmpty()) return null;

        // settle each item's home
        Map<String, Long> homes = leafy.homes();
        homes.keySet().removeIf(k -> !counts.containsKey(k) && !inBackpack(bp, k));
        for (var e : counts.entrySet()) {
            Long cur = homes.get(e.getKey());
            if (cur != null && chests.containsKey(cur) && e.getValue().getOrDefault(cur, 0) > 0) continue;
            if (cur != null && chests.containsKey(cur) && inBackpack(bp, e.getKey())) continue;   // he's mid-delivery
            homes.put(e.getKey(), e.getValue().entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey());
        }

        // 1. deliver what he's carrying
        BlockPos best = null; double bestD = Double.MAX_VALUE;
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.getStackInSlot(i);
            if (s.isEmpty()) continue;
            Long home = homes.get(key(s));
            if (home == null || !chests.containsKey(home)) continue;
            BlockPos p = BlockPos.of(home);
            if (recent(p, now) || claimedByAnother(p)) continue;
            if (!ItemHandlerHelper.insertItemStacked(chests.get(home), s.copyWithCount(1), true).isEmpty()) continue;
            double d = p.distSqr(leafy.blockPosition());
            if (d < bestD) { bestD = d; best = p; }
        }
        if (best != null) { job = Job.DEPOSIT; return best; }

        // 2. with the charm: fetch strays from chests that aren't their home
        if (!organize || !leafy.hasCharm() || !hasRoom(bp)) return null;
        for (var e : chests.entrySet()) {
            BlockPos p = BlockPos.of(e.getKey());
            if (recent(p, now) || claimedByAnother(p)) continue;
            IItemHandler h = e.getValue();
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i);
                Long home = s.isEmpty() ? null : homes.get(key(s));
                if (home == null || home.longValue() == e.getKey().longValue() || !chests.containsKey(home)) continue;
                if (!ItemHandlerHelper.insertItemStacked(chests.get(home), s.copyWithCount(1), true).isEmpty()) continue;   // its home is full
                double d = p.distSqr(leafy.blockPosition());
                if (d < bestD) { bestD = d; best = p; }
                break;
            }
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
        for (int i = 0; i < chest.getSlots(); i++) {
            ItemStack s = chest.getStackInSlot(i);
            Long home = s.isEmpty() ? null : homes.get(key(s));
            if (home == null || home == here) continue;
            if (move(chest, i, bp)) return true;
        }
        return false;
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
