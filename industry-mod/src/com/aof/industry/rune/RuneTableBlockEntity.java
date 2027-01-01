package com.aof.industry.rune;

import com.aof.industry.Registry;
import com.aof.industry.anvil.HammerItem;
import com.aof.industry.resonance.ResonanceStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * The Rune Table's work: the item laid on it, the ritual (motion in {@link RuneRules}), and the finished piece hovering until it's
 * taken. A ritual takes its ingredients and its Resonance when it begins, so nothing can be pulled out halfway; if the table is
 * broken before the flash, everything it took drops back out (the Resonance is spent).
 */
public class RuneTableBlockEntity extends BlockEntity {
    /** Where pedestals go: the four diagonals two blocks out, level with the table. */
    public static final BlockPos[] PEDESTALS = {new BlockPos(-2, 0, -2), new BlockPos(2, 0, -2), new BlockPos(-2, 0, 2), new BlockPos(2, 0, 2)};
    private static int cellReach() { return com.aof.industry.ServerConfig.RITUAL_TANK_REACH.get(); }

    private ItemStack centre = ItemStack.EMPTY, result = ItemStack.EMPTY, making = ItemStack.EMPTY;
    private final List<ItemStack> taken = new ArrayList<>();       // what the ritual took, with...
    private final List<BlockPos> from = new ArrayList<>();          // ...the pedestal each came from (relative), for the motion
    private long start = -1;
    private boolean powered;

    public RuneTableBlockEntity(BlockPos p, BlockState s) { super(Registry.RUNE_TABLE_BE.get(), p, s); }

    public ItemStack centre() { return centre; }
    public ItemStack result() { return result; }
    public ItemStack making() { return making; }
    public List<ItemStack> taken() { return taken; }
    public List<BlockPos> from() { return from; }
    public long start() { return start; }
    public boolean busy() { return start >= 0; }

    public void use(Player who) {
        ItemStack held = who.getMainHandItem();
        if (busy()) return;
        if (held.getItem() instanceof HammerItem) { begin(who); return; }
        if (!result.isEmpty() && held.isEmpty()) { who.getInventory().placeItemBackInInventory(result); result = ItemStack.EMPTY; sync(); pling(1.2f); return; }
        if (!centre.isEmpty() && held.isEmpty()) { who.getInventory().placeItemBackInInventory(centre); centre = ItemStack.EMPTY; sync(); pling(0.8f); return; }
        if (centre.isEmpty() && result.isEmpty() && !held.isEmpty()) {
            centre = held.copyWithCount(1);
            if (!who.getAbilities().instabuild) held.shrink(1);
            sync(); pling(1.0f);
        }
    }

    /** Sets the centre item directly (for the bench tests, and anything that places it without a player). */
    public void putCentre(ItemStack s) { if (!busy() && centre.isEmpty() && result.isEmpty()) { centre = s.copyWithCount(1); sync(); } }

    public void redstone(boolean on) {
        if (on && !powered) begin(null);
        powered = on;
    }

    private void tell(Player who, String key, Object... args) { if (who != null) who.displayClientMessage(Component.translatable(key, args), true); }

    /** The strike: find the ritual, take its ingredients and Resonance, begin. */
    void begin(Player who) {
        if (busy() || !result.isEmpty() || level == null) return;
        List<RunePedestalBlockEntity> peds = new ArrayList<>(); List<ItemStack> on = new ArrayList<>();
        for (BlockPos o : PEDESTALS) if (level.getBlockEntity(worldPosition.offset(o)) instanceof RunePedestalBlockEntity p) { peds.add(p); on.add(p.item()); }
        RuneRitualRecipe found = null;
        for (RuneRitualRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.RUNE_RITUAL.get())) if (r.matches(centre, on)) { found = r; break; }
        if (found == null) { tell(who, "block.aof_industry.rune_table.nothing"); level.playSound(null, worldPosition, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 0.7f); return; }
        if (found.resonance() > 0 && ResonanceStore.draw(level, worldPosition, cellReach(), found.resonance(), true) < found.resonance()) {
            tell(who, "block.aof_industry.rune_table.resonance", found.resonance(), cellReach()); return;
        }
        if (centre.getItem() instanceof com.aof.industry.runecore.ScryingOrbItem && com.aof.industry.runecore.ScryingOrbItem.attuned(centre)
                && found.result().getItem() instanceof com.aof.industry.runecore.ScryingOrbItem) {        // nothing is used up (walkthrough, 23 Dec)
            tell(who, "block.aof_industry.rune_table.already_attuned"); level.playSound(null, worldPosition, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 0.7f); return;
        }
        taken.clear(); from.clear();
        for (RunePedestalBlockEntity p : peds) if (!p.item().isEmpty()) { from.add(p.getBlockPos().subtract(worldPosition)); taken.add(p.take()); }
        taken.add(centre); from.add(BlockPos.ZERO);                     // the centre item goes in last, from the table itself
        centre = ItemStack.EMPTY;
        making = found.result().copy();
        if (making.getItem() instanceof com.aof.industry.voidlink.VoidLinkItem) com.aof.industry.voidlink.VoidLinkItem.pairUp(making, level.random);   // the two made together are a pair
        // a Parts Pouch upgraded here keeps what it holds
        if (taken.get(taken.size() - 1).getItem() instanceof com.aof.industry.pouch.PartsPouchItem && taken.get(taken.size() - 1).hasTag()) making.setTag(taken.get(taken.size() - 1).getTag().copy());
        // a pylon gem upgraded on the table keeps everything it holds (owner, 22 Dec: "work the same way the AE2 ones do")
        ItemStack old = taken.get(taken.size() - 1);
        if (old.getItem() instanceof com.aof.industry.runecore.GemItem && making.getItem() instanceof com.aof.industry.runecore.GemItem && old.hasTag())
            making.setTag(old.getTag().copy());
        // a Scrying Orb attuned on the table keeps its link and works from every dimension (Ch 15)
        if (old.getItem() instanceof com.aof.industry.runecore.ScryingOrbItem && making.getItem() instanceof com.aof.industry.runecore.ScryingOrbItem) {
            if (old.hasTag()) making.setTag(old.getTag().copy());
            com.aof.industry.runecore.ScryingOrbItem.attune(making);
        }
        start = level.getGameTime();
        level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.35f, 1.6f);   // the strike
        sync();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState s, RuneTableBlockEntity e) {
        if (!e.busy()) return;
        long t = level.getGameTime() - e.start;
        if (t == 6) level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1f, 0.7f);        // the ring lifts
        if (t == RuneRules.DRAW) level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.2f, 1.2f); // the glyph is drawn
        if (t == RuneRules.FLASH) {
            level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1f, 1.4f);
            level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.5f, 1.2f);
            e.result = e.making; e.making = ItemStack.EMPTY; e.taken.clear(); e.from.clear(); e.sync();
        }
        if (t == RuneRules.THUD) level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.2f, 0.55f);       // the ring lands
        if (t >= RuneRules.END) { e.start = -1; e.sync(); }
    }

    private static final DustParticleOptions SPARK = new DustParticleOptions(new Vector3f(0.92f, 0.86f, 1f), 0.7f);
    /** Ribbons behind the ingredients as they spiral in, and sparks falling after the flash. */
    public static void clientTick(Level level, BlockPos pos, BlockState s, RuneTableBlockEntity e) {
        if (!e.busy()) return;
        double t = level.getGameTime() - e.start;
        var r = level.random;
        double cx = pos.getX() + .5, cy = pos.getY() + RuneRules.MEET_Y, cz = pos.getZ() + .5;
        if (t >= RuneRules.SPIRAL && t < RuneRules.MEET)
            for (int i = 0; i < e.from.size(); i++) {
                BlockPos o = e.from.get(i);
                if (o.equals(BlockPos.ZERO)) continue;
                double[] q = RuneRules.ingredient(t, o.getX(), RuneRules.PEDESTAL_Y - RuneRules.MEET_Y, o.getZ());
                int c = RuneTableColours.of(e.taken.get(i));
                level.addParticle(new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), 0.6f),
                        cx + q[0], cy + q[1], cz + q[2], 0, 0, 0);
            }
        if (t >= RuneRules.FLASH && t < RuneRules.FLASH + 8)
            for (int k = 0; k < 3; k++)
                level.addParticle(k == 0 ? ParticleTypes.END_ROD : SPARK, cx + (r.nextDouble() - .5) * 1.2, cy + (r.nextDouble() - .3) * .8, cz + (r.nextDouble() - .5) * 1.2,
                        (r.nextDouble() - .5) * .04, -0.02, (r.nextDouble() - .5) * .04);
    }

    void dropAll() {
        if (level == null) return;
        List<ItemStack> out = new ArrayList<>(taken);
        out.add(centre); out.add(result);
        for (ItemStack s : out) if (!s.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1, worldPosition.getZ() + .5, s);
        taken.clear(); centre = result = making = ItemStack.EMPTY;
    }

    private void pling(float pitch) { level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, pitch); }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (!centre.isEmpty()) t.put("Centre", centre.save(new CompoundTag()));
        if (!result.isEmpty()) t.put("Result", result.save(new CompoundTag()));
        if (!making.isEmpty()) t.put("Making", making.save(new CompoundTag()));
        ListTag l = new ListTag();
        for (int i = 0; i < taken.size(); i++) { CompoundTag c = taken.get(i).save(new CompoundTag()); c.putLong("From", from.get(i).asLong()); l.add(c); }
        t.put("Taken", l);
        t.putLong("Start", start); t.putBoolean("Powered", powered);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        centre = t.contains("Centre") ? ItemStack.of(t.getCompound("Centre")) : ItemStack.EMPTY;
        result = t.contains("Result") ? ItemStack.of(t.getCompound("Result")) : ItemStack.EMPTY;
        making = t.contains("Making") ? ItemStack.of(t.getCompound("Making")) : ItemStack.EMPTY;
        taken.clear(); from.clear();
        for (Tag x : t.getList("Taken", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; taken.add(ItemStack.of(c)); from.add(BlockPos.of(c.getLong("From"))); }
        start = t.contains("Start") ? t.getLong("Start") : -1; powered = t.getBoolean("Powered");
    }
    /** The ritual reaches out to the pedestals two blocks away, so draw it while any of that is on screen. */
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(3); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
