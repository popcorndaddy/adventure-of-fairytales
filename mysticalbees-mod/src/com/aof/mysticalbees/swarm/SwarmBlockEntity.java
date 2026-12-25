package com.aof.mysticalbees.swarm;

import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * A swarm's bees, saved whole (genes, look-alike and all) from the moment the swarm forms, so the bee you catch is the
 * bee that was there. The species is sent to clients for the renderer.
 */
public class SwarmBlockEntity extends BlockEntity {
    private String species = "mysticalbees:meadow_bee";
    private final List<CompoundTag> bees = new ArrayList<>();
    private long born;
    /** The hive an Unhappy bee left to form this swarm: never moved back into (it "leaves for good"). */
    private BlockPos leftHive;

    public SwarmBlockEntity(BlockPos pos, BlockState state) {
        super(Swarms.SWARM_BE.get(), pos, state);
    }

    public String species() { return species; }

    public int left() { return bees.size(); }

    /** Ticks until the swarm flies off. */
    public long ticksLeft(long now) { return Math.max(0, born + SwarmRules.LIFETIME - now); }

    public void leftFrom(BlockPos hive) {
        leftHive = hive == null ? null : hive.immutable();
        setChanged();
    }

    public void fill(String speciesId, List<CompoundTag> saved, long now) {
        species = speciesId;
        bees.clear();
        bees.addAll(saved);
        born = now;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void tick(Level lvl, BlockPos pos, BlockState state, SwarmBlockEntity s) {
        if (!(lvl instanceof ServerLevel level) || level.getGameTime() % 40 != 0) return;
        if (!SwarmRules.stays(s.born, level.getGameTime()) || s.bees.isEmpty()) {
            s.end(level, null);
            level.removeBlock(pos, false);
            return;
        }
        s.tryHive(level, pos);
    }

    /** An empty hive within 4 blocks takes in every bee left. */
    public void tryHive(ServerLevel level, BlockPos pos) {
        int r = SwarmRules.HIVE_REACH;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
            if (p.equals(leftHive) || !(level.getBlockEntity(p) instanceof BeehiveBlockEntity hive) || !hive.isEmpty()) continue;
            int takes = SwarmRules.hiveTakes(bees.size(), true, Math.sqrt(p.distSqr(pos)));
            if (takes == 0) continue;
            BlockPos at = p.immutable();
            // a hive can refuse a bee (a one-bee nest that is full, a filter upgrade): only bees it really stored leave
            int moved = 0;
            for (java.util.Iterator<CompoundTag> it = bees.iterator(); it.hasNext() && moved < takes; ) {
                CompoundTag t = it.next();
                Entity e = EntityType.create(t, level).orElse(null);
                if (!(e instanceof Bee bee)) continue;
                bee.moveTo(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
                Swarms.setHome(bee, at);
                int before = hive.getOccupantCount();
                hive.addOccupant(bee, false);
                if (hive.getOccupantCount() <= before) break;   // full or refused: the rest stay in the swarm
                it.remove();
                moved++;
            }
            if (moved == 0) continue;
            setChanged();
            level.sendParticles(ParticleTypes.WAX_ON, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.02);
            level.playSound(null, at, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (bees.isEmpty()) {
                end(level, null);
                level.removeBlock(pos, false);
                return;
            }
        }
    }

    /** An empty bee cage in the hand takes one bee. */
    public boolean cage(Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel sl) || SwarmRules.cageTakes(bees.size()) == 0) return false;
        Entity e = EntityType.create(bees.get(0), sl).orElse(null);
        if (!(e instanceof Bee bee)) return false;
        bees.remove(0);
        setChanged();
        bee.moveTo(worldPosition.getX() + 0.5, worldPosition.getY() + 0.3, worldPosition.getZ() + 0.5);
        ItemStack held = player.getItemInHand(hand);
        ItemStack cage = held.getCount() == 1 ? held : new ItemStack(held.getItem());
        Swarms.capture(bee, cage);
        if (cage != held) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            if (!player.getInventory().add(cage)) player.drop(cage, false);
        }
        sl.playSound(null, worldPosition, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 1.0F, 1.2F);
        if (bees.isEmpty()) {
            end(sl, null);
            sl.removeBlock(worldPosition, false);
        }
        return true;
    }

    /**
     * The swarm is over: caught out, moved into a hive, flown off, or broken (then the bees left come out angry at
     * whoever broke it). A Moon Bee swarm leaves Moonpetals either way.
     */
    public void end(ServerLevel level, Player breaker) {
        BlockPos pos = worldPosition;
        if (breaker != null)
            for (CompoundTag t : bees) {
                Entity e = EntityType.create(t, level).orElse(null);
                if (!(e instanceof Bee bee)) continue;
                bee.moveTo(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
                Swarms.setHome(bee, null);
                level.addFreshEntity(bee);
                if (!breaker.getAbilities().instabuild) bee.setTarget(breaker);
            }
        else if (!bees.isEmpty())   // flown off
            level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
        bees.clear();
        String path = species.substring(species.indexOf(':') + 1);
        int petals = SwarmRules.moonpetals(path, level.getRandom().nextDouble());
        if (petals > 0) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                new ItemStack(SpeciesItems.MOONPETAL_ITEM.get(), petals));
        SwarmData.get(level).gone(pos);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("Species", species);
        tag.putLong("Born", born);
        if (leftHive != null) tag.putLong("LeftHive", leftHive.asLong());
        ListTag list = new ListTag();
        list.addAll(bees);
        tag.put("Bees", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        species = tag.getString("Species");
        born = tag.getLong("Born");
        leftHive = tag.contains("LeftHive") ? BlockPos.of(tag.getLong("LeftHive")) : null;
        bees.clear();
        for (Tag t : tag.getList("Bees", Tag.TAG_COMPOUND)) bees.add((CompoundTag) t);
    }

    /** The flying bee darts up to a block away, so the renderer must not be culled at the block's own edges. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(1);
    }

    /** Clients get the species only (the renderer's texture), never the bees. */
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag();
        t.putString("Species", species);
        return t;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        species = tag.getString("Species");
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) handleUpdateTag(pkt.getTag());
    }
}
