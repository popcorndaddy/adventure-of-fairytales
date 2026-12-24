package com.aof.industry.vat;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Mixing Vat (owner, 21 Dec 20:50): a witch's cauldron, one block, no screen. It has no fire of its own: it stands on the
 * floor, sits down onto a campfire's logs, or hangs by its bail from a chain above, picked from its neighbours (MOUNT).
 * Everything it does is in {@link MixingVatBlockEntity}.
 */
public class MixingVatBlock extends BaseEntityBlock {
    public enum Mount implements StringRepresentable {
        STAND("stand"), CAMPFIRE("campfire"), CAMPFIRE_LIT("campfire_lit"), HANG("hang");
        private final String name;
        Mount(String n) { name = n; }
        @Override public String getSerializedName() { return name; }
        public boolean onFire() { return this == CAMPFIRE || this == CAMPFIRE_LIT; }
        /** How far the pot sits down in its block, in pixels (tools/industry_art/vat/anim.py). */
        public double dy() { return switch (this) { case STAND -> -5.5; case HANG -> -4.0; default -> -14.5; }; }
    }
    public static final EnumProperty<Mount> MOUNT = EnumProperty.create("mount", Mount.class);

    private static final VoxelShape STAND = Shapes.or(box(2, 0, 2, 14, 2, 14), box(1.5, 2, 1.5, 14.5, 10.5, 14.5));
    private static final VoxelShape HANG = Shapes.or(box(1.5, 2.5, 1.5, 14.5, 12, 14.5), box(7, 12, 7, 9, 16, 9));
    private static final VoxelShape ON_FIRE = box(1.5, -9, 1.5, 14.5, 1.5, 14.5), ON_FIRE_SOLID = box(1.5, 0, 1.5, 14.5, 1.5, 14.5);

    public MixingVatBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(MOUNT, Mount.STAND)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(MOUNT); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    static Mount mount(BlockGetter l, BlockPos pos) {
        BlockState below = l.getBlockState(pos.below()), above = l.getBlockState(pos.above());
        // a chain above wins: the pot stays hung, even over a campfire, which still heats it (owner, 24 Dec)
        if (above.is(Blocks.CHAIN) && above.getValue(ChainBlock.AXIS) == Direction.Axis.Y) return Mount.HANG;
        if (below.is(BlockTags.CAMPFIRES)) return below.hasProperty(CampfireBlock.LIT) && below.getValue(CampfireBlock.LIT) ? Mount.CAMPFIRE_LIT : Mount.CAMPFIRE;
        return Mount.STAND;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(MOUNT, mount(c.getLevel(), c.getClickedPos())); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState other, LevelAccessor l, BlockPos pos, BlockPos otherPos) {
        return d.getAxis() == Direction.Axis.Y ? s.setValue(MOUNT, mount(l, pos)) : s;
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (s.getValue(MOUNT)) { case STAND -> STAND; case HANG -> HANG; default -> ON_FIRE; };
    }
    @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return s.getValue(MOUNT).onFire() ? ON_FIRE_SOLID : getShape(s, l, p, c);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (p.getItemInHand(hand).is(Registry.ARTIFICERS_WRENCH.get()) || !(l.getBlockEntity(pos) instanceof MixingVatBlockEntity be)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        return be.use(p, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos pos, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(pos) instanceof MixingVatBlockEntity be) be.dropContents();
        super.onRemove(s, l, pos, now, moving);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos pos) {
        return l.getBlockEntity(pos) instanceof MixingVatBlockEntity be ? be.signal() : 0;
    }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new MixingVatBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.MIXING_VAT_BE.get(), l.isClientSide ? MixingVatBlockEntity::clientTick : MixingVatBlockEntity::serverTick);
    }
}
