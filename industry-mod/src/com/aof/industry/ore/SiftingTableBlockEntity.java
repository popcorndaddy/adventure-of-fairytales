package com.aof.industry.ore;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** The ore on a Sifting Table and how far it has been brushed. */
public final class SiftingTableBlockEntity extends BlockEntity {
    /** What brushing can turn up: pottery sherds, and one time in four something from the rarer list (Better Archeology's shards). */
    public static final TagKey<Item> FINDS = ItemTags.create(new ResourceLocation("aof_industry", "sifting_finds/common")),
            RARE = ItemTags.create(new ResourceLocation("aof_industry", "sifting_finds/rare"));
    public static final int STAGES = 4;

    private ItemStack ore = ItemStack.EMPTY, nugget = ItemStack.EMPTY;
    private int strokes, stage;

    public SiftingTableBlockEntity(BlockPos p, BlockState s) { super(Registry.SIFTING_TABLE_BE.get(), p, s); }
    public ItemStack ore() { return ore; }
    /** The nugget that shows through, or empty (clients). */
    public ItemStack nugget() { return nugget; }
    /** 0 untouched to 3 nearly clear. */
    public int stage() { return stage; }

    public boolean accepts(ItemStack s) {
        if (SiftingRecipe.find(level, s) == null) return false;
        return ore.isEmpty() || strokes == 0 && ItemStack.isSameItemSameTags(ore, s) && ore.getCount() < ServerConfig.SIFT_BED.get();
    }
    public void lay(ItemStack held, boolean keep) {
        int n = Math.min(held.getCount(), ServerConfig.SIFT_BED.get() - ore.getCount());
        if (n <= 0) return;
        ore = held.copyWithCount(ore.getCount() + n);
        if (!keep) held.shrink(n);
        nugget = SiftingRecipe.find(level, ore).nugget();
        level.playSound(null, worldPosition, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
        sync();
    }
    public ItemStack takeBack() { ItemStack s = ore; clear(); return s; }
    private void clear() { ore = nugget = ItemStack.EMPTY; strokes = stage = 0; sync(); }

    /** One stroke of the brush. The last one clears the table. */
    public void stroke(Player p, ItemStack brush) {
        SiftingRecipe r = SiftingRecipe.find(level, ore);
        if (r == null || !(level instanceof ServerLevel l)) return;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.8, z = worldPosition.getZ() + 0.5;
        l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ore), x, y, z, 6, 0.2, 0.02, 0.2, 0.04);
        int need = ServerConfig.SIFT_STROKES.get();
        if (++strokes < need) {
            l.playSound(null, worldPosition, SoundEvents.BRUSH_GRAVEL, SoundSource.BLOCKS, 0.7f, 1f);
            int now = Math.min(STAGES - 1, strokes * STAGES / need);
            if (now != stage) { stage = now; sync(); } else setChanged();
            return;
        }
        l.playSound(null, worldPosition, SoundEvents.BRUSH_GRAVEL_COMPLETED, SoundSource.BLOCKS, 1f, 1f);
        int n = ore.getCount();
        for (ItemStack s : r.sift(n, ServerConfig.SIFT_NUGGETS.get(), l.random)) hop(p, s);
        for (int i = 0; i < n; i++) if (l.random.nextDouble() < ServerConfig.SIFT_FINDS.get()) {
            ItemStack find = find(l.random);
            if (find.isEmpty()) continue;
            hop(p, find);
            l.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 0.8f);
        }
        clear();
        brush.hurtAndBreak(1, (LivingEntity) p, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
    }
    private static ItemStack find(RandomSource r) {
        var tags = ForgeRegistries.ITEMS.tags();
        if (tags == null) return ItemStack.EMPTY;
        var rare = tags.getTag(RARE);
        var from = !rare.isEmpty() && r.nextInt(4) == 0 ? rare : tags.getTag(FINDS);
        return from.getRandomElement(r).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }
    /** Everything hops up off the mesh towards whoever brushed it. */
    private void hop(Player p, ItemStack all) {
        while (!all.isEmpty()) {
            ItemStack s = all.split(all.getMaxStackSize());
            double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.85, z = worldPosition.getZ() + 0.5;
            var e = new ItemEntity(level, x, y, z, s, (p.getX() - x) * 0.05 + (level.random.nextDouble() - 0.5) * 0.04, 0.2, (p.getZ() - z) * 0.05 + (level.random.nextDouble() - 0.5) * 0.04);
            e.setPickUpDelay(8);
            level.addFreshEntity(e);
        }
    }

    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (ore.isEmpty()) return;
        t.put("Ore", ore.save(new CompoundTag())); t.put("Nugget", nugget.save(new CompoundTag())); t.putInt("Strokes", strokes); t.putInt("Stage", stage);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        ore = ItemStack.of(t.getCompound("Ore")); nugget = ItemStack.of(t.getCompound("Nugget")); strokes = t.getInt("Strokes"); stage = t.getInt("Stage");
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    /** An empty table sends an empty tag, which the game would otherwise skip. */
    @Override public void onDataPacket(net.minecraft.network.Connection c, ClientboundBlockEntityDataPacket k) { load(k.getTag() == null ? new CompoundTag() : k.getTag()); }
}
