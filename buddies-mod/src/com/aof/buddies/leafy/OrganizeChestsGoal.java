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
    private BlockPos target;
    private int ticks, phase, nextScan;
    private boolean finished;   // phase 0 walking, 1 opening, 2 sorting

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
        leafy.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
    }

    @Override
    public void stop() {
        if (phase >= 1 && target != null) lid(target, false);
        leafy.setWorking(false);
        if (target != null) lastVisit.put(target.asLong(), leafy.level().getGameTime());
        target = null; phase = 0;
        nextScan = leafy.tickCount + 60;
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        ticks++;
        leafy.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        double d = leafy.position().distanceToSqr(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
        if (phase == 0) {
            if (d < 2.6 * 2.6) {
                leafy.getNavigation().stop();
                phase = 1; ticks = Math.min(ticks, TIMEOUT - 120);
                leafy.triggerAnim("main", "open_chest");
                lid(target, true);
            } else if (ticks % 20 == 0) leafy.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            return;
        }
        if (phase == 1) {
            if (ticks % 24 == 0) { phase = 2; leafy.setWorking(true); }
            return;
        }
        // sorting: one stack every few ticks so it reads as him digging through the pack
        if (ticks % 6 != 0) return;
        IItemHandler chest = handler(target);
        boolean moved = chest != null && LeafyBackpacks.moveOneMatching(leafy.getBackpack(), chest);
        if (moved) leafy.playSound(SoundEvents.BUNDLE_INSERT, 0.6f, 0.9f + leafy.getRandom().nextFloat() * 0.3f);
        else { leafy.sparkle(); finished = true; }    // done with this chest
    }

    // ------------------------------------------------------------------ chests
    private BlockPos findChest() {
        ServerLevel level = (ServerLevel) leafy.level();
        boolean organize = leafy.getMode() == LeafyTravelerEntity.Mode.ORGANIZE;
        BlockPos centre = organize ? leafy.getHome() : leafy.blockPosition();
        int r = organize ? HOME_RADIUS : FOLLOW_RADIUS;
        long now = level.getGameTime();
        BlockPos best = null; double bestD = Double.MAX_VALUE;
        for (int cx = (centre.getX() - r) >> 4; cx <= (centre.getX() + r) >> 4; cx++)
            for (int cz = (centre.getZ() - r) >> 4; cz <= (centre.getZ() + r) >> 4; cz++) {
                LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                if (ch == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> e : ch.getBlockEntities().entrySet()) {
                    BlockPos p = e.getKey();
                    if (Math.abs(p.getX() - centre.getX()) > r || Math.abs(p.getZ() - centre.getZ()) > r || Math.abs(p.getY() - centre.getY()) > 6) continue;
                    if (!isStorage(e.getValue())) continue;
                    Long last = lastVisit.get(p.asLong());
                    if (last != null && now - last < 200) continue;
                    IItemHandler h = handler(p);
                    if (h == null || !LeafyBackpacks.hasMatching(leafy.getBackpack(), h)) continue;
                    if (claimedByAnother(p)) continue;
                    double d = p.distSqr(leafy.blockPosition());
                    if (d < bestD) { bestD = d; best = p.immutable(); }
                }
            }
        return best;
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

    private void lid(BlockPos p, boolean open) {
        var level = leafy.level();
        var state = level.getBlockState(p);
        BlockEntity be = level.getBlockEntity(p);
        if (be instanceof ChestBlockEntity) {
            level.blockEvent(p, state.getBlock(), 1, open ? 1 : 0);
            level.playSound(null, p, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, 1.0f);
        } else if (be instanceof BarrelBlockEntity && state.hasProperty(net.minecraft.world.level.block.BarrelBlock.OPEN)) {
            level.setBlock(p, state.setValue(net.minecraft.world.level.block.BarrelBlock.OPEN, open), 3);
            level.playSound(null, p, open ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.5f, 1.0f);
        } else {
            level.playSound(null, p, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.4f, 1.1f);
        }
    }
}
