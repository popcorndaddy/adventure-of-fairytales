package com.aof.industry.filter;

import com.aof.industry.Registry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.network.NetworkHooks;

/**
 * An Item Filter clipped onto a chest, barrel or any other storage (owner, 21 Dec 18:46: two label plates beside the latch,
 * each rotating through the filter's items). The chest then only takes what the filter allows from the Sorting Station and from
 * pipes, and overflow never spills into it. Right-click it with an item to add it (again to switch between its kind and only
 * itself), sneak-right-click with an empty hand to take off the last item, then the filter. Hitting it takes it off whole.
 * It sits on one face of the block at {@link #at()} and goes when that block stops holding items.
 */
public class ChestFilter extends Entity implements net.minecraftforge.entity.IEntityAdditionalSpawnData {
    private static final EntityDataAccessor<Byte> FACE = SynchedEntityData.defineId(ChestFilter.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<CompoundTag> ITEMS = SynchedEntityData.defineId(ChestFilter.class, EntityDataSerializers.COMPOUND_TAG);
    private BlockPos at = BlockPos.ZERO;
    private ItemFilter filter = new ItemFilter();

    public ChestFilter(EntityType<? extends ChestFilter> t, Level l) { super(t, l); }
    public static ChestFilter on(Level l, BlockPos at, Direction face) {
        ChestFilter f = new ChestFilter(Registry.CHEST_FILTER.get(), l); f.at = at; f.setFace(face); return f;
    }
    @Override protected void defineSynchedData() { entityData.define(FACE, (byte) 2); entityData.define(ITEMS, new CompoundTag()); }
    public Direction face() { return Direction.from3DDataValue(entityData.get(FACE)); }
    public BlockPos at() { return at; }
    private CompoundTag seen; private ItemFilter shown = new ItemFilter();
    public ItemFilter filter() {
        if (!level().isClientSide) return filter;
        CompoundTag t = entityData.get(ITEMS);
        if (t != seen) { seen = t; shown = ItemFilter.load(t.getList("I", Tag.TAG_STRING)); }
        return shown;
    }
    private void setFace(Direction d) { entityData.set(FACE, (byte) d.get3DDataValue()); place(); }
    private void changed() { CompoundTag t = new CompoundTag(); t.put("I", filter.save()); entityData.set(ITEMS, t); }
    /** Stand flat on the face, the size of the two plates. */
    private void place() {
        Direction d = face(); Vec3 c = Vec3.atCenterOf(at).relative(d, 0.5 + 0.02);
        setPos(c.x, c.y, c.z);
        double w = 0.4, h = 0.16, t = 0.04;
        double dx = d.getAxis() == Direction.Axis.X ? t : w, dz = d.getAxis() == Direction.Axis.Z ? t : w;
        setBoundingBox(new AABB(c.x - dx, at.getY() + 5 / 16.0, c.z - dz, c.x + dx, at.getY() + 5 / 16.0 + 2 * h, c.z + dz));
    }
    @Override protected AABB makeBoundingBox() { return getBoundingBox(); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> k) { if (k == FACE && at != null) place(); }
    @Override public void refreshDimensions() {}

    /** The filter on a container, looking at both halves of a double chest; null when there's none. */
    public static ItemFilter of(Level l, BlockPos p) {
        ItemFilter f = find(l, p);
        if (f != null) return f;
        BlockState s = l.getBlockState(p);
        if (s.getBlock() instanceof ChestBlock && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE)
            return find(l, p.relative(ChestBlock.getConnectedDirection(s)));
        return null;
    }
    private static ItemFilter find(Level l, BlockPos p) {
        List<ChestFilter> on = l.getEntitiesOfClass(ChestFilter.class, new AABB(p).inflate(0.2), e -> e.at.equals(p) && !e.isRemoved());
        return on.isEmpty() ? null : on.get(0).filter();
    }
    /** Storage it can clip onto: holds items, and isn't one of our own machines (those take filters their own way). */
    static boolean canHold(Level l, BlockPos p, Direction face) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null || "aof_industry".equals(BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getNamespace())) return false;
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, face).isPresent() || be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).isPresent();
    }
    /** Right-clicking storage with an Item Filter clips it on (a plain click; the chest doesn't open). */
    public static void clip(PlayerInteractEvent.RightClickBlock e) {
        ItemStack held = e.getItemStack(); Level l = e.getLevel(); Direction face = e.getFace();
        if (!held.is(Registry.ITEM_FILTER.get()) || face == null || face.getAxis().isVertical() || !canHold(l, e.getPos(), face)) return;
        if (find(l, e.getPos()) != null) return;                    // one filter per container: clicks then go to it
        e.setCanceled(true); e.setCancellationResult(InteractionResult.sidedSuccess(l.isClientSide));
        if (l.isClientSide) return;
        ChestFilter f = on(l, e.getPos(), face); l.addFreshEntity(f);
        if (!e.getEntity().getAbilities().instabuild) held.shrink(1);
        FilterUse.sound(l, e.getPos(), FilterUse.Done.ADDED);
    }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0 && !canHold(level(), at, face())) { drop(); }
    }
    private void drop() { if (isRemoved()) return; spawnAtLocation(new ItemStack(Registry.ITEM_FILTER.get()), 0); discard(); }
    @Override public InteractionResult interact(Player p, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        FilterUse.Done d = FilterUse.click(filter, p, p.getItemInHand(hand));
        FilterUse.sound(level(), at, d);
        if (d == FilterUse.Done.TAKEN_OFF) { discard(); FilterUse.giveBack(p); }
        else if (d != FilterUse.Done.NOTHING) changed();
        return d == FilterUse.Done.NOTHING ? InteractionResult.PASS : InteractionResult.CONSUME;
    }
    @Override public boolean hurt(DamageSource s, float amount) {
        if (isInvulnerableTo(s) || level().isClientSide) return !isInvulnerableTo(s);
        FilterUse.sound(level(), at, FilterUse.Done.TAKEN_OFF);
        if (s.getEntity() instanceof Player p && p.getAbilities().instabuild) discard(); else drop();
        return true;
    }
    @Override public boolean isPickable() { return true; }
    @Override public boolean isAttackable() { return true; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 64 * 64; }
    @Override public ItemStack getPickResult() { return new ItemStack(Registry.ITEM_FILTER.get()); }
    @Override public boolean isPushable() { return false; }
    @Override public void push(double x, double y, double z) {}
    @Override public void move(net.minecraft.world.entity.MoverType t, Vec3 v) {}

    @Override protected void readAdditionalSaveData(CompoundTag t) {
        at = BlockPos.of(t.getLong("At")); filter = ItemFilter.load(t.getList("Items", Tag.TAG_STRING));
        setFace(Direction.from3DDataValue(t.getByte("Face"))); changed();
    }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putLong("At", at.asLong()); t.putByte("Face", entityData.get(FACE)); t.put("Items", filter.save()); }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public void writeSpawnData(net.minecraft.network.FriendlyByteBuf b) { b.writeBlockPos(at); }
    @Override public void readSpawnData(net.minecraft.network.FriendlyByteBuf b) { at = b.readBlockPos(); place(); }
}
