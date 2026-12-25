package com.aof.industry.rune;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

/**
 * A sigil bound to a block that isn't one of our machines (walkthrough, 23 Dec): the Gathering Sigil on a chest, barrel or other
 * storage, the Plenty Sigil on a Mixing Vat and the Mending Sigil on a Reclaimer. It glows on the face it was bound to, as sigils do
 * on machines. Sneak-right-click it with an empty hand, or hit it, to take it off whole; it drops when the block goes.
 * The Gathering Sigil pulls loose items within 8 blocks (config) into its storage every half second, if the storage's filter allows
 * them; items still in someone's throw (with a pick-up delay) are left alone.
 */
public class SigilMark extends Entity implements net.minecraftforge.entity.IEntityAdditionalSpawnData {
    private static final EntityDataAccessor<Byte> FACE = SynchedEntityData.defineId(SigilMark.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> TYPE = SynchedEntityData.defineId(SigilMark.class, EntityDataSerializers.BYTE);
    private BlockPos at = BlockPos.ZERO;

    public SigilMark(EntityType<? extends SigilMark> t, Level l) { super(t, l); }
    @Override protected void defineSynchedData() { entityData.define(FACE, (byte) 2); entityData.define(TYPE, (byte) 0); }
    public Direction face() { return Direction.from3DDataValue(entityData.get(FACE)); }
    public SigilType type() { return SigilType.values()[Math.min(SigilType.values().length - 1, entityData.get(TYPE))]; }
    public BlockPos at() { return at; }

    /** Which blocks each of these sigils goes on. */
    public static boolean fits(SigilType t, Level l, BlockPos p, Direction face) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return false;
        return switch (t) {
            case GATHERING -> !"aof_industry".equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getNamespace())
                    && (be.getCapability(ForgeCapabilities.ITEM_HANDLER, face).isPresent() || be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).isPresent());
            // owner, 25 Dec: Plenty and Mending go on the Quarry Controller too
            case PLENTY -> be instanceof com.aof.industry.vat.MixingVatBlockEntity || be instanceof com.aof.industry.quarry.QuarryControllerBlockEntity;
            case MENDING -> be instanceof com.aof.industry.reclaim.ReclaimerBlockEntity || be instanceof com.aof.industry.quarry.QuarryControllerBlockEntity;
            default -> false;
        };
    }
    /** Whether this block has that sigil bound to it. */
    public static boolean on(Level l, BlockPos p, SigilType t) {
        return !l.getEntitiesOfClass(SigilMark.class, new AABB(p).inflate(0.2), e -> e.at.equals(p) && e.type() == t && !e.isRemoved()).isEmpty();
    }
    /** Bind a sigil here; returns why not, or null when it's bound. */
    public static Component bind(SigilType t, Level l, BlockPos p, Direction face) {
        if (!fits(t, l, p, face)) return Component.translatable("machine.aof_industry.sigil.wrong_block." + t.id());
        if (on(l, p, t)) return Component.translatable("machine.aof_industry.sigil.already");
        SigilMark m = new SigilMark(Registry.SIGIL_MARK.get(), l); m.at = p.immutable();
        m.entityData.set(TYPE, (byte) t.ordinal()); m.entityData.set(FACE, (byte) face.get3DDataValue()); m.place();
        l.addFreshEntity(m);
        return null;
    }
    private void place() {
        Direction d = face(); Vec3 c = Vec3.atCenterOf(at).relative(d, 0.5 + 0.01);
        setPos(c.x, c.y, c.z);
        double h = 0.28, dx = d.getAxis() == Direction.Axis.X ? 0.03 : h, dy = d.getAxis() == Direction.Axis.Y ? 0.03 : h, dz = d.getAxis() == Direction.Axis.Z ? 0.03 : h;
        setBoundingBox(new AABB(c.x - dx, c.y - dy, c.z - dz, c.x + dx, c.y + dy, c.z + dz));
    }
    @Override protected AABB makeBoundingBox() { return getBoundingBox(); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> k) { if (k == FACE && at != null) place(); }
    @Override public void refreshDimensions() {}

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount % 20 == 0 && !fits(type(), level(), at, face())) { drop(); return; }
        if (type() == SigilType.GATHERING && tickCount % 10 == 0) gather();
    }
    /** The Gathering Sigil: loose items nearby go into the storage. */
    private void gather() {
        BlockEntity be = level().getBlockEntity(at); if (be == null) return;
        IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER, face()).orElse(be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null));
        if (h == null) return;
        var label = com.aof.industry.filter.ChestFilter.of(level(), at);
        int r = ServerConfig.GATHER_RANGE.get(); boolean any = false;
        for (ItemEntity e : level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(r), e -> e.isAlive() && !e.hasPickUpDelay())) {
            ItemStack st = e.getItem();
            if (label != null && !label.allows(st)) continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(h, st.copy(), false);
            if (left.getCount() == st.getCount()) continue;
            any = true;
            if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.ENCHANT, e.getX(), e.getY() + 0.2, e.getZ(), 4, 0.1, 0.1, 0.1, 0.4);
            if (left.isEmpty()) e.discard(); else e.setItem(left);
        }
        if (any) level().playSound(null, at, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3f, 0.7f);
    }
    private void drop() { if (isRemoved()) return; spawnAtLocation(new ItemStack(Sigils.item(type())), 0); discard(); }
    @Override public InteractionResult interact(Player p, InteractionHand hand) {
        if (!p.isShiftKeyDown() || !p.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level().isClientSide) { p.getInventory().placeItemBackInInventory(new ItemStack(Sigils.item(type()))); discard(); level().playSound(null, at, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.7f, 1.3f); }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public boolean hurt(DamageSource s, float amount) {
        if (isInvulnerableTo(s) || level().isClientSide) return !isInvulnerableTo(s);
        if (s.getEntity() instanceof Player p && p.getAbilities().instabuild) discard(); else drop();
        return true;
    }
    @Override public boolean isPickable() { return true; }
    @Override public boolean isAttackable() { return true; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 48 * 48; }
    @Override public ItemStack getPickResult() { return new ItemStack(Sigils.item(type())); }
    @Override public boolean isPushable() { return false; }
    @Override public void push(double x, double y, double z) {}
    @Override public void move(net.minecraft.world.entity.MoverType t, Vec3 v) {}

    @Override protected void readAdditionalSaveData(CompoundTag t) {
        at = BlockPos.of(t.getLong("At")); entityData.set(TYPE, t.getByte("Type")); entityData.set(FACE, t.getByte("Face")); place();
    }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putLong("At", at.asLong()); t.putByte("Face", entityData.get(FACE)); t.putByte("Type", entityData.get(TYPE)); }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public void writeSpawnData(net.minecraft.network.FriendlyByteBuf b) { b.writeBlockPos(at); }
    @Override public void readSpawnData(net.minecraft.network.FriendlyByteBuf b) { at = b.readBlockPos(); place(); }
    /** All marks on this block (for Jade). */
    public static List<SigilMark> all(Level l, BlockPos p) { return l.getEntitiesOfClass(SigilMark.class, new AABB(p).inflate(0.2), e -> e.at.equals(p) && !e.isRemoved()); }
}
