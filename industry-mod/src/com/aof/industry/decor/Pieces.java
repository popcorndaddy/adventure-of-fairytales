package com.aof.industry.decor;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.fml.DistExecutor;

/** The small working pieces of decor (full pass, batch 9): Sky Lanterns, Snow Globes, the Rain Barrel, Wall Clock, Tool Rack and Telescope. */
public final class Pieces {
    private Pieces() {}

    /** A paper lantern in any dye colour. It needs nothing to hang from. */
    public static class SkyLantern extends Block {
        public static final EnumProperty<DyeColor> COLOUR = EnumProperty.create("color", DyeColor.class);
        private final VoxelShape shape;
        public SkyLantern(Properties p, double side, double low, double high) { super(p); shape = box(8 - side, low, 8 - side, 8 + side, high, 8 + side); registerDefaultState(stateDefinition.any().setValue(COLOUR, DyeColor.WHITE)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(COLOUR); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
        @Override public ItemStack getCloneItemStack(BlockGetter l, BlockPos p, BlockState s) { return LanternItem.of(this, s.getValue(COLOUR)); }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            DyeColor d = DyeColor.getColor(who.getItemInHand(h)); if (d == null || d == s.getValue(COLOUR)) return InteractionResult.PASS;
            if (!l.isClientSide) { l.setBlock(p, s.setValue(COLOUR, d), 3); l.playSound(null, p, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1); if (!who.getAbilities().instabuild) who.getItemInHand(h).shrink(1); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }
    /** Its colour is kept the way vanilla keeps any block state on an item, so a placed one needs no code; white has no tag and stacks with new ones. */
    public static class LanternItem extends BlockItem {
        public LanternItem(Block b, Properties p) { super(b, p); }
        public static DyeColor colour(ItemStack s) { CompoundTag t = s.getTagElement("BlockStateTag"); return t == null ? DyeColor.WHITE : DyeColor.byName(t.getString("color"), DyeColor.WHITE); }
        public static ItemStack of(net.minecraft.world.level.ItemLike i, DyeColor c) { ItemStack s = new ItemStack(i); if (c != DyeColor.WHITE) s.getOrCreateTagElement("BlockStateTag").putString("color", c.getName()); return s; }
        @Override public Component getName(ItemStack s) { return Component.translatable("color.minecraft." + colour(s).getName()).append(" ").append(super.getName(s)); }
    }
    /** A Sky Lantern and a dye in the crafting grid. */
    public static class LanternDye extends net.minecraft.world.item.crafting.CustomRecipe {
        public LanternDye(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.crafting.CraftingBookCategory c) { super(id, c); }
        private static ItemStack result(net.minecraft.world.inventory.CraftingContainer g) {
            ItemStack lamp = ItemStack.EMPTY; DyeColor dye = null;
            for (ItemStack s : g.getItems()) { if (s.isEmpty()) continue; DyeColor d = DyeColor.getColor(s); if (s.getItem() instanceof LanternItem && lamp.isEmpty()) lamp = s; else if (d != null && dye == null) dye = d; else return ItemStack.EMPTY; }
            return lamp.isEmpty() || dye == null || LanternItem.colour(lamp) == dye ? ItemStack.EMPTY : LanternItem.of(lamp.getItem(), dye);
        }
        @Override public boolean matches(net.minecraft.world.inventory.CraftingContainer g, Level l) { return !result(g).isEmpty(); }
        @Override public ItemStack assemble(net.minecraft.world.inventory.CraftingContainer g, net.minecraft.core.RegistryAccess r) { return result(g); }
        @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
        @Override public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() { return Registry.LANTERN_DYE.get(); }
    }

    /** Right-click to shake it. */
    public static class SnowGlobe extends HorizontalDirectionalBlock {
        private static final VoxelShape SHAPE = Shapes.or(box(1, 0, 1, 15, 3, 15), box(2, 3, 2, 14, 16, 14));
        public SnowGlobe(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            if (!who.getItemInHand(h).isEmpty() && h == InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (l instanceof net.minecraft.server.level.ServerLevel sl) { sl.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + .5, p.getY() + .65, p.getZ() + .5, 24, .16, .16, .16, .01); l.playSound(null, p, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .8f, 1.4f + l.random.nextFloat() * .3f); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }

    /** Fills while rain falls on it; its copper tap fills buckets and bottles, and pipes can drain it. */
    public static class RainBarrel extends HorizontalDirectionalBlock implements EntityBlock {
        public static final IntegerProperty FULL = IntegerProperty.create("full", 0, 4);
        private static final VoxelShape SHAPE = Shapes.join(box(1, 0, 1, 15, 15, 15), box(2.5, 1.5, 2.5, 13.5, 15, 13.5), net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);
        /** The stream from the tap: none, down to the ground, or down into something one block lower. */
        public enum Pour implements net.minecraft.util.StringRepresentable { NONE, SHORT, LONG; @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); } }
        public static final BooleanProperty OPEN = BooleanProperty.create("open");
        public static final net.minecraft.world.level.block.state.properties.EnumProperty<Pour> POUR = net.minecraft.world.level.block.state.properties.EnumProperty.create("pour", Pour.class);
        private static final java.util.Map<Direction, VoxelShape> WITH_TAP = java.util.Map.of(Direction.NORTH, Shapes.or(SHAPE, box(5, 3.5, -6, 11, 11, 1)), Direction.SOUTH, Shapes.or(SHAPE, box(5, 3.5, 15, 11, 11, 22)),
                Direction.WEST, Shapes.or(SHAPE, box(-6, 3.5, 5, 1, 11, 11)), Direction.EAST, Shapes.or(SHAPE, box(15, 3.5, 5, 22, 11, 11)));
        public RainBarrel(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FULL, 0).setValue(OPEN, false).setValue(POUR, Pour.NONE)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, FULL, OPEN, POUR); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return WITH_TAP.get(s.getValue(FACING)); }
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RainBarrelEntity(p, s); }
        @Override public void handlePrecipitation(BlockState s, Level l, BlockPos p, Biome.Precipitation kind) {
            if (kind == Biome.Precipitation.RAIN && l.getBlockEntity(p) instanceof RainBarrelEntity b) b.tank.fill(new FluidStack(Fluids.WATER, com.aof.industry.ServerConfig.RAIN_BARREL.get()), net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            ItemStack held = who.getItemInHand(h);
            if (!(l.getBlockEntity(p) instanceof RainBarrelEntity b)) return InteractionResult.PASS;
            if (held.is(Items.GLASS_BOTTLE)) {
                if (b.tank.getFluidAmount() < 250) return InteractionResult.PASS;
                if (!l.isClientSide) {
                    b.tank.drain(250, net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    who.setItemInHand(h, net.minecraft.world.item.ItemUtils.createFilledResult(held, who, net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.POTION), net.minecraft.world.item.alchemy.Potions.WATER)));
                    l.playSound(null, p, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 1);
                }
                return InteractionResult.sidedSuccess(l.isClientSide);
            }
            if (FluidUtil.getFluidHandler(held).isPresent()) { if (!l.isClientSide) FluidUtil.interactWithFluidHandler(who, h, b.tank); return InteractionResult.sidedSuccess(l.isClientSide); }
            if (!held.isEmpty() || h != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!l.isClientSide) {
                boolean on = !s.getValue(OPEN); BlockState t = s.setValue(OPEN, on).setValue(POUR, Pour.NONE); l.setBlock(p, t, 3); if (on) b.run();
                l.playSound(null, p, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, .7f, on ? .7f : .55f);              // a dry brass squeak
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
            return !l.isClientSide && s.getValue(OPEN) && type == Registry.RAIN_BARREL_BE.get() ? (w, p, t, be) -> { if (w.getGameTime() % 5 == 0) ((RainBarrelEntity) be).run(); } : null;
        }
        /** Drops where the stream lands, and the sound of it running. */
        @Override public void animateTick(BlockState s, Level l, BlockPos p, net.minecraft.util.RandomSource r) {
            Direction d = s.getValue(FACING); Pour n = s.getValue(POUR); double x = p.getX() + .5 + d.getStepX() * .78, z = p.getZ() + .5 + d.getStepZ() * .78;
            if (n != Pour.NONE) {
                double y = p.getY() + (n == Pour.SHORT ? .05 : -.45);
                for (int i = 0; i < 3; i++) l.addParticle(net.minecraft.core.particles.ParticleTypes.SPLASH, x + (r.nextDouble() - .5) * .2, y, z + (r.nextDouble() - .5) * .2, 0, 0, 0);
                if (r.nextInt(3) == 0) l.playLocalSound(x, y, z, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, .25f, 1.3f + r.nextFloat() * .3f, false);
            } else if (!s.getValue(OPEN) && s.getValue(FULL) > 0 && r.nextInt(12) == 0 && !l.getBlockState(p.relative(d)).isSolidRender(l, p.relative(d)))
                l.addParticle(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, x, p.getY() + .21, z, 0, 0, 0);          // a shut tap still drips now and then
        }
        @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
        @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return s.getValue(FULL) * 15 / 4; }
    }
    public static class RainBarrelEntity extends BlockEntity {
        public final FluidTank tank = new FluidTank(4000, f -> f.getFluid() == Fluids.WATER) { @Override protected void onContentsChanged() { changed(); } };
        private final LazyOptional<FluidTank> cap = LazyOptional.of(() -> tank);
        public RainBarrelEntity(BlockPos p, BlockState s) { super(Registry.RAIN_BARREL_BE.get(), p, s); }
        private void changed() { setChanged(); int n = (tank.getFluidAmount() + 999) / 1000; if (level != null && !level.isClientSide && getBlockState().getValue(RainBarrel.FULL) != n) level.setBlock(worldPosition, getBlockState().setValue(RainBarrel.FULL, n), 3); else if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
        /** One turn of an open tap, four times a second: fills what's in front, or a block below that. Over bare ground it runs without emptying. */
        void run() {
            if (!(level instanceof net.minecraft.server.level.ServerLevel) || !getBlockState().getValue(RainBarrel.OPEN)) return;
            Direction d = getBlockState().getValue(RainBarrel.FACING); BlockPos front = worldPosition.relative(d); RainBarrel.Pour show = RainBarrel.Pour.NONE;
            if (level.isLoaded(front) && tank.getFluidAmount() > 0) {
                BlockState f = level.getBlockState(front); boolean clear = f.getCollisionShape(level, front).isEmpty() && f.getFluidState().isEmpty();
                if (!clear) { if (holds(front)) fill(front); }
                else if (holds(front.below())) { fill(front.below()); show = RainBarrel.Pour.LONG; }
                else show = RainBarrel.Pour.SHORT;
            }
            if (tank.getFluidAmount() == 0) show = RainBarrel.Pour.NONE;
            if (getBlockState().getValue(RainBarrel.POUR) != show) level.setBlock(worldPosition, getBlockState().setValue(RainBarrel.POUR, show), 3);
        }
        private static boolean cauldron(BlockState s) { return s.is(Blocks.CAULDRON) || s.is(Blocks.WATER_CAULDRON); }
        private LazyOptional<net.minecraftforge.fluids.capability.IFluidHandler> handler(BlockPos p) { BlockEntity e = level.getBlockEntity(p); return e == null ? LazyOptional.empty() : e.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP); }
        private boolean holds(BlockPos p) { return cauldron(level.getBlockState(p)) || level.getBlockEntity(p) instanceof com.aof.industry.tea.KettleBlockEntity || handler(p).isPresent(); }
        private void fill(BlockPos p) {
            BlockState s = level.getBlockState(p); var go = net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
            if (cauldron(s)) {                                                       // a third of a bucket a level, and a level a second
                int n = s.is(Blocks.CAULDRON) ? 0 : s.getValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL), cost = n == 2 ? 334 : 333;
                if (n == 3 || tank.getFluidAmount() < cost || level.getGameTime() % 20 != 0) return;
                tank.drain(cost, go); level.setBlock(p, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, n + 1), 3);
            } else if (level.getBlockEntity(p) instanceof com.aof.industry.tea.KettleBlockEntity k) {          // a cup a second
                if (k.water < com.aof.industry.tea.KettleBlockEntity.CUPS && k.empty() && tank.getFluidAmount() >= 1000 / com.aof.industry.tea.KettleBlockEntity.CUPS && level.getGameTime() % 20 == 0) { tank.drain(1000 / com.aof.industry.tea.KettleBlockEntity.CUPS, go); k.water++; k.changed(); }
            } else handler(p).ifPresent(t -> { int n = t.fill(new FluidStack(Fluids.WATER, Math.min(tank.getFluidAmount(), com.aof.industry.ServerConfig.RAIN_BARREL_TAP.get() / 4)), go); if (n > 0) tank.drain(n, go); });
        }
        /** How far the handle has turned, 0 shut to 1 open, for the renderer; -1 until it is first seen. */
        public float turn = -1; public long turnedAt; public boolean was;
        @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction d) { return c == ForgeCapabilities.FLUID_HANDLER ? cap.cast() : super.getCapability(c, d); }
        @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
        @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); tank.writeToNBT(t); }
        @Override public void load(CompoundTag t) { super.load(t); tank.readFromNBT(t); }
        @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }                     // the client must know how much there is, to tell if a bottle can be filled
        @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    }

    /** Hangs on a wall. FACING looks out from it. */
    private static BlockState onWall(BlockState s, BlockPlaceContext c) {
        for (Direction d : c.getNearestLookingDirections()) if (d.getAxis().isHorizontal()) { BlockState t = s.setValue(HorizontalDirectionalBlock.FACING, d.getOpposite()); if (t.canSurvive(c.getLevel(), c.getClickedPos())) return t; }
        return null;
    }
    private static boolean holds(BlockState s, LevelReader l, BlockPos p) { Direction back = s.getValue(HorizontalDirectionalBlock.FACING).getOpposite(); return l.getBlockState(p.relative(back)).isFaceSturdy(l, p.relative(back), back.getOpposite()); }
    private static VoxelShape wall(Direction front, double side, double low, double high, double deep) { return switch (front) { case NORTH -> Block.box(side, low, 16 - deep, 16 - side, high, 16); case SOUTH -> Block.box(side, low, 0, 16 - side, high, deep); case WEST -> Block.box(16 - deep, low, side, 16, high, 16 - side); default -> Block.box(0, low, side, deep, high, 16 - side); }; }

    public static class WallClock extends HorizontalDirectionalBlock implements EntityBlock {
        /** True shows the time in the game (a sun and moon disc), false the time where you are. */
        public static final BooleanProperty GAME = BooleanProperty.create("game");
        public WallClock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(GAME, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, GAME); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return onWall(defaultBlockState(), c); }
        @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return holds(s, l, p); }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { return d == s.getValue(FACING).getOpposite() && !s.canSurvive(l, p) ? Blocks.AIR.defaultBlockState() : s; }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return wall(s.getValue(FACING), 2, 0, 16, 3); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new WallClockEntity(p, s); }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            if (!l.isClientSide) { BlockState t = s.cycle(GAME); l.setBlock(p, t, 3); l.playSound(null, p, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .4f, 1.6f); who.displayClientMessage(Component.translatable("block.aof_industry.wall_clock." + (t.getValue(GAME) ? "game" : "real")), true); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }
    public static class WallClockEntity extends BlockEntity { public WallClockEntity(BlockPos p, BlockState s) { super(Registry.WALL_CLOCK_BE.get(), p, s); } }

    /** Four tools in a row, each hung by its head; a sword hangs by its guard, blade down. */
    public static class ToolRack extends TwoWide implements EntityBlock {
        public ToolRack(Properties p) { super(p); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { for (Direction d : c.getNearestLookingDirections()) if (d.getAxis().isHorizontal()) { BlockState t = fits(c, d.getOpposite()); if (t != null) return t; } return null; }
        @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return holds(s, l, p); }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { return d == s.getValue(FACING).getOpposite() && !s.canSurvive(l, p) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, d, o, l, p, q); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return wall(s.getValue(FACING), 0, 1, 16, 5); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return s.getValue(OTHER) ? null : new ToolRackEntity(p, s); }
        public static boolean takes(ItemStack s) { return s.getMaxStackSize() == 1 && (s.isDamageableItem() || s.is(net.minecraft.tags.ItemTags.TOOLS) || s.is(net.minecraftforge.common.Tags.Items.TOOLS)); }
        /** Which peg was clicked: two to each half, from the left as you face it. */
        private static int peg(BlockState s, BlockPos p, BlockHitResult hit) {
            Direction along = s.getValue(FACING).getClockWise(); double t = (hit.getLocation().x - p.getX()) * along.getStepX() + (hit.getLocation().z - p.getZ()) * along.getStepZ(); if (along.getStepX() + along.getStepZ() < 0) t += 1;
            return (s.getValue(OTHER) ? 2 : 0) + (t < .5 ? 0 : 1);
        }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            if (!(l.getBlockEntity(main(p, s)) instanceof ToolRackEntity r)) return InteractionResult.PASS;
            ItemStack held = who.getItemInHand(h); int i = peg(s, p, hit), to = i;
            if (!held.isEmpty()) {
                if (!takes(held)) return InteractionResult.PASS;
                if (!r.tools.get(i).isEmpty()) for (int k = 0; k < 4; k++) if (r.tools.get(k).isEmpty()) { to = k; break; }          // that peg is taken: the next free one, or swap if there's none
                if (!l.isClientSide) { ItemStack was = r.tools.get(to); r.set(to, held.copy()); who.setItemInHand(h, was); l.playSound(null, p, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1); }
                return InteractionResult.sidedSuccess(l.isClientSide);
            }
            if (h != InteractionHand.MAIN_HAND || r.tools.get(i).isEmpty()) return InteractionResult.PASS;
            if (!l.isClientSide) { who.setItemInHand(h, r.tools.get(i)); r.set(i, ItemStack.EMPTY); l.playSound(null, p, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1, 1); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!now.is(this) && l.getBlockEntity(p) instanceof ToolRackEntity r) net.minecraft.world.Containers.dropContents(l, p, r.tools); super.onRemove(s, l, p, now, moved); }
    }
    public static class ToolRackEntity extends BlockEntity {
        public final NonNullList<ItemStack> tools = NonNullList.withSize(4, ItemStack.EMPTY);
        public ToolRackEntity(BlockPos p, BlockState s) { super(Registry.TOOL_RACK_BE.get(), p, s); }
        public void set(int i, ItemStack s) { tools.set(i, s); setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
        @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); ContainerHelper.saveAllItems(t, tools); }
        @Override public void load(CompoundTag t) { super.load(t); java.util.Collections.fill(tools, ItemStack.EMPTY); ContainerHelper.loadAllItems(t, tools); }
        @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
        @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
        @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(1); }
    }

    /** Look through it at night: the stars, the constellations they make, and shooting stars. */
    public static class Telescope extends com.aof.industry.discovery.TelescopeBlock {
        public Telescope(Properties p) { super(p); }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            if (!l.isClientSide) return InteractionResult.CONSUME;
            String no = !l.dimensionType().hasSkyLight() || l.dimensionType().hasCeiling() ? "no_sky" : !l.canSeeSky(p.above()) ? "covered" : l.isRaining() ? "clouds" : l.getTimeOfDay(1) < .27f || l.getTimeOfDay(1) > .73f ? "day" : null;
            if (no != null) who.displayClientMessage(Component.translatable("block.aof_industry.telescope." + no), true);
            else DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.industry.client.TelescopeScreen.open(s.getValue(FACING).toYRot()));
            return InteractionResult.SUCCESS;
        }
    }
}
