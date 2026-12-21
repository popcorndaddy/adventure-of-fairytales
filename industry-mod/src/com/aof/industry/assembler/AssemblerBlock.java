package com.aof.industry.assembler;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Assembler: 3 long, 1 deep, 2 tall (owner, 20 Dec), placed whole by one item, like a bed. FACING is its front (the chamber's
 * glass). PART = across * 2 + up, across 0..2 from the boiler end to the dome end, up 0..1. The middle bottom (PART 2) is
 * the controller and holds the block entity; the middle column draws the whole still model, the other four draw nothing.
 * Breaking any part takes the whole thing down and gives the item back once.
 */
public class AssemblerBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 5);
    public static final int CONTROLLER = 2;
    private static final VoxelShape[][] SHAPES = new VoxelShape[6][4];

    public AssemblerBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, CONTROLLER)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, PART); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    /** The model's +x: from the boiler end toward the dome end (the boiler is on your right as you face the glass). */
    public static Direction right(Direction front) { return front.getClockWise(); }
    /** Where a part sits, from the controller. */
    public static BlockPos partPos(BlockPos controller, Direction front, int part) {
        return controller.relative(right(front), part / 2 - 1).above(part % 2);
    }
    public static BlockPos controller(BlockPos pos, BlockState s) {
        int part = s.getValue(PART); Direction f = s.getValue(FACING);
        return pos.relative(right(f), 1 - part / 2).below(part % 2);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction front = c.getHorizontalDirection().getOpposite();            // the glass faces whoever placed it
        BlockPos at = c.getClickedPos(); Level l = c.getLevel();
        for (int part = 0; part < 6; part++) {
            BlockPos p = partPos(at, front, part);
            if (part != CONTROLLER && (!l.getBlockState(p).canBeReplaced(c) || !l.getWorldBorder().isWithinBounds(p) || p.getY() >= l.getMaxBuildHeight())) return null;
        }
        // one per player (owner, 21 Dec): a second one isn't placed, and you're told where your first one is
        if (c.getPlayer() != null && l.getServer() != null) {
            AssemblerRecords.Where w = AssemblerRecords.of(l.getServer()).where(c.getPlayer().getUUID());
            if (w != null && stillThere(l.getServer(), w, c.getPlayer().getUUID())) {
                c.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aof_industry.assembler.one",
                        w.pos().getX(), w.pos().getY(), w.pos().getZ()), true);
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, front).setValue(PART, CONTROLLER);
    }
    /** Whether a player's recorded Assembler is still there (trusted when its chunk isn't loaded). */
    static boolean stillThere(net.minecraft.server.MinecraftServer server, AssemblerRecords.Where w, java.util.UUID owner) {
        Level l = server.getLevel(w.dim());
        if (l == null) return false;
        if (!l.isLoaded(w.pos())) return true;
        return l.getBlockEntity(w.pos()) instanceof AssemblerBlockEntity be && owner.equals(be.owner());
    }
    @Override public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity who, ItemStack stack) {
        if (l.isClientSide) return;
        for (int part = 0; part < 6; part++) if (part != CONTROLLER) l.setBlock(partPos(pos, s.getValue(FACING), part), s.setValue(PART, part), 3);
        if (who instanceof Player p && l.getBlockEntity(pos) instanceof AssemblerBlockEntity be) be.setOwner(p);
    }
    /** One part going means the whole thing goes; the item comes back once, from the controller's spot. */
    private static final ThreadLocal<Boolean> clearing = ThreadLocal.withInitial(() -> false);
    @Override public void onRemove(BlockState s, Level l, BlockPos pos, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && !l.isClientSide && !clearing.get()) {
            BlockPos c = controller(pos, s);
            if (l.getBlockEntity(c) instanceof AssemblerBlockEntity be) { be.spill(); be.forgetOwner(); }
            clearing.set(true);
            try {
                for (int part = 0; part < 6; part++) {
                    BlockPos p = partPos(c, s.getValue(FACING), part);
                    BlockState o = l.getBlockState(p);
                    if (!p.equals(pos) && o.is(this) && o.getValue(PART) == part) l.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
                }
            } finally { clearing.set(false); }
            if (!broken.get()) popResource(l, c, new ItemStack(this));
        }
        super.onRemove(s, l, pos, now, moving);
    }
    /** Creative players break it without getting it back. */
    private static final ThreadLocal<Boolean> broken = ThreadLocal.withInitial(() -> false);
    @Override public void playerWillDestroy(Level l, BlockPos pos, BlockState s, Player p) {
        broken.set(p.getAbilities().instabuild);
        super.playerWillDestroy(l, pos, s, p);
    }
    @Override public void playerDestroy(Level l, Player p, BlockPos pos, BlockState s, BlockEntity be, ItemStack tool) { super.playerDestroy(l, p, pos, s, be, tool); broken.set(false); }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos pos) { return true; }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (p.getItemInHand(hand).is(Registry.ARTIFICERS_WRENCH.get())) return InteractionResult.PASS;
        if (!l.isClientSide && l.getBlockEntity(controller(pos, s)) instanceof AssemblerBlockEntity be && p instanceof ServerPlayer sp)
            be.open(sp);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return s.getValue(PART) == CONTROLLER ? new AssemblerBlockEntity(p, s) : null; }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return s.getValue(PART) != CONTROLLER ? null : createTickerHelper(t, Registry.ASSEMBLER_BE.get(), l.isClientSide ? AssemblerBlockEntity::clientTick : AssemblerBlockEntity::serverTick);
    }

    /** Shapes in model space (front north), turned to face. */
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        int part = s.getValue(PART), f = s.getValue(FACING).get2DDataValue();
        if (SHAPES[part][f] == null) SHAPES[part][f] = turn(local(part), s.getValue(FACING));
        return SHAPES[part][f];
    }
    private static double[] local(int part) {
        return switch (part) {
            case 1 -> new double[]{0, 0, 1, 16, 16, 15};     // boiler top and stacks
            case 3 -> new double[]{0, 0, 1, 16, 16, 15};     // chamber top, roof, beam
            case 5 -> new double[]{0, 0, 4, 16, 16, 12};     // dome, its lid, the post, the beam
            default -> new double[]{0, 0, 0, 16, 16, 16};
        };
    }
    /** Model x runs left to right as you face the front (north), so x mirrors when turned; z runs front to back. */
    private static VoxelShape turn(double[] b, Direction front) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        double[] r = switch (front) {
            case SOUTH -> new double[]{16 - x1, 16 - z1, 16 - x0, 16 - z0};
            case EAST -> new double[]{16 - z1, x0, 16 - z0, x1};
            case WEST -> new double[]{z0, 16 - x1, z1, 16 - x0};
            default -> new double[]{x0, z0, x1, z1};
        };
        return Block.box(r[0], b[1], r[1], r[2], b[4], r[3]);
    }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s; }
}
