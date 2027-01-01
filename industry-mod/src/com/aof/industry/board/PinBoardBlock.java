package com.aof.industry.board;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** A board on the wall. What you right-click it with is pinned where you point; sneak and right-click something with an empty hand to take it
 *  off. Boards side by side are one board: a side is true where another carries on, and the frame is left out there. */
public class PinBoardBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty UP = BooleanProperty.create("up"), DOWN = BooleanProperty.create("down"), LEFT = BooleanProperty.create("left"), RIGHT = BooleanProperty.create("right");
    public PinBoardBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(UP, false).setValue(DOWN, false).setValue(LEFT, false).setValue(RIGHT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, UP, DOWN, LEFT, RIGHT); }
    /** Your right as you face it. */
    private static Direction right(BlockState s) { return s.getValue(FACING).getCounterClockWise(); }
    private boolean joins(BlockGetter l, BlockPos p, BlockState s) { BlockState o = l.getBlockState(p); return o.is(this) && o.getValue(FACING) == s.getValue(FACING); }
    private BlockState joined(BlockGetter l, BlockPos p, BlockState s) { Direction r = right(s); return s.setValue(UP, joins(l, p.above(), s)).setValue(DOWN, joins(l, p.below(), s)).setValue(RIGHT, joins(l, p.relative(r), s)).setValue(LEFT, joins(l, p.relative(r.getOpposite()), s)); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        for (Direction d : c.getNearestLookingDirections()) if (d.getAxis().isHorizontal()) { BlockState t = defaultBlockState().setValue(FACING, d.getOpposite()); if (t.canSurvive(c.getLevel(), c.getClickedPos())) return joined(c.getLevel(), c.getClickedPos(), t); }
        return null;
    }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { Direction b = s.getValue(FACING).getOpposite(); return l.getBlockState(p.relative(b)).isFaceSturdy(l, p.relative(b), b.getOpposite()); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { return d == s.getValue(FACING).getOpposite() && !s.canSurvive(l, p) ? Blocks.AIR.defaultBlockState() : joined(l, p, s); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return switch (s.getValue(FACING)) { case NORTH -> box(0, 0, 14, 16, 16, 16); case SOUTH -> box(0, 0, 0, 16, 16, 2); case WEST -> box(14, 0, 0, 16, 16, 16); default -> box(0, 0, 0, 2, 16, 16); }; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
    /** Where on the board a point is, in pixels from its bottom left as you face it. */
    public static float[] at(BlockState s, BlockPos p, Vec3 v) { Direction r = right(s); double t = (v.x - p.getX() - .5) * r.getStepX() + (v.z - p.getZ() - .5) * r.getStepZ() + .5; return new float[]{(float) (t * 16), (float) ((v.y - p.getY()) * 16)}; }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        if (hit.getDirection() != s.getValue(FACING) || !(l.getBlockEntity(p) instanceof Entity b)) return InteractionResult.PASS; ItemStack held = who.getItemInHand(h); float[] xy = at(s, p, hit.getLocation());
        if (held.isEmpty()) {
            if (h != InteractionHand.MAIN_HAND || !who.isSecondaryUseActive()) return InteractionResult.PASS; Pin n = b.near(xy); if (n == null) return InteractionResult.PASS;
            if (!l.isClientSide) { b.pins.remove(n); b.changed(); who.setItemInHand(h, n.item); l.playSound(null, p, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1.2f); } return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.is(Registry.PIN_BOARD.get().asItem()) || who.isSecondaryUseActive()) return InteractionResult.PASS;            // another board beside it, or sneaking to place a block
        if (!l.isClientSide) {
            if (b.pins.size() >= Entity.MOST) who.displayClientMessage(Component.translatable("block.aof_industry.pin_board.full"), true);
            else { float side = held.is(net.minecraft.world.item.Items.FILLED_MAP) ? 5 : 2.5f; float lx = s.getValue(LEFT) ? 0 : 1.5f + side, rx = 16 - (s.getValue(RIGHT) ? 0 : 1.5f + side), dy = s.getValue(DOWN) ? 0 : 1.5f + side, uy = 16 - (s.getValue(UP) ? 0 : 1.5f + side);
                b.pins.add(new Pin(held.copyWithCount(1), Math.max(lx, Math.min(rx, xy[0])), Math.max(dy, Math.min(uy, xy[1])))); b.changed(); if (!who.getAbilities().instabuild) held.shrink(1); l.playSound(null, p, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1.2f); }
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public ItemStack getCloneItemStack(BlockState s, net.minecraft.world.phys.HitResult hit, BlockGetter l, BlockPos p, Player who) { if (l.getBlockEntity(p) instanceof Entity b) { Pin n = b.near(at(s, p, hit.getLocation())); if (n != null) return n.item.copy(); } return super.getCloneItemStack(s, hit, l, p, who); }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!now.is(this) && l.getBlockEntity(p) instanceof Entity b) b.pins.forEach(n -> net.minecraft.world.Containers.dropItemStack(l, p.getX(), p.getY(), p.getZ(), n.item)); super.onRemove(s, l, p, now, moved); }

    /** One thing on the board, its middle in pixels from the bottom left. */
    public record Pin(ItemStack item, float x, float y) { public float half() { return item.is(net.minecraft.world.item.Items.FILLED_MAP) ? 5 : 2.5f; } }
    public static class Entity extends BlockEntity {
        public static final int MOST = 16; public final List<Pin> pins = new ArrayList<>();
        public Entity(BlockPos p, BlockState s) { super(Registry.PIN_BOARD_BE.get(), p, s); }
        /** The top one at a spot: the last put on. */
        public Pin near(float[] xy) { for (int i = pins.size() - 1; i >= 0; i--) { Pin n = pins.get(i); if (Math.abs(n.x - xy[0]) <= n.half() && Math.abs(n.y - xy[1]) <= n.half()) return n; } return null; }
        void changed() { setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
        @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); ListTag l = new ListTag(); for (Pin n : pins) { CompoundTag c = n.item.save(new CompoundTag()); c.putFloat("X", n.x); c.putFloat("Y", n.y); l.add(c); } t.put("Pins", l); }
        @Override public void load(CompoundTag t) { super.load(t); pins.clear(); for (var x : t.getList("Pins", 10)) { CompoundTag c = (CompoundTag) x; pins.add(new Pin(ItemStack.of(c), c.getFloat("X"), c.getFloat("Y"))); } }
        @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
        @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    }
}
