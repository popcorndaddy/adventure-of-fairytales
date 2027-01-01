package com.aof.industry.tea;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A copper kettle: water in, heat under it, a plant in, and tea out into Teacups. On a campfire it sits down among the logs (LOW). */
public class KettleBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty LOW = BooleanProperty.create("low"), READY = BooleanProperty.create("ready");
    private static final VoxelShape HIGH = box(3.75, 0, 3.75, 12.25, 10, 12.25), DOWN = box(3.75, 0, 3.75, 12.25, 2, 12.25);
    public KettleBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LOW, false).setValue(READY, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LOW, READY); }
    private static boolean fire(BlockGetter l, BlockPos p) { return l.getBlockState(p.below()).getBlock() instanceof CampfireBlock; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()).setValue(LOW, fire(c.getLevel(), c.getClickedPos())); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { return d == Direction.DOWN ? s.setValue(LOW, fire(l, p)) : s; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(LOW) ? DOWN : HIGH; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new KettleBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide || t != Registry.KETTLE_BE.get() ? null : (w, p, st, be) -> ((KettleBlockEntity) be).tick(); }
    /** Whether something under it, or a Heat Pipe beside it, is hot. */
    public static boolean heated(Level l, BlockPos p) {
        BlockState b = l.getBlockState(p.below()); if (b.is(Registry.KETTLE_HEAT) && (!b.hasProperty(CampfireBlock.LIT) || b.getValue(CampfireBlock.LIT))) return true;
        for (Direction d : Direction.values()) { BlockState s = l.getBlockState(p.relative(d)); if (s.is(Registry.HEAT_PIPE.get()) && s.getValue(com.aof.industry.heat.HeatPipeBlock.HOT)) return true; }
        return false;
    }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof KettleBlockEntity k)) return InteractionResult.PASS;
        ItemStack held = who.getItemInHand(h); boolean ours = l.isClientSide;
        if (held.is(Items.WATER_BUCKET) && k.water < KettleBlockEntity.CUPS && k.empty()) { if (!ours) { k.water = KettleBlockEntity.CUPS; k.changed(); who.setItemInHand(h, ItemUtils.createFilledResult(held, who, new ItemStack(Items.BUCKET))); l.playSound(null, p, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1, 1.1f); } return InteractionResult.sidedSuccess(ours); }
        if (held.is(Registry.TEACUP.get())) {
            if (!s.getValue(READY)) { if (!ours) k.tell(who); return InteractionResult.sidedSuccess(ours); }
            if (!ours) { ItemStack tea = k.pour(); who.setItemInHand(h, ItemUtils.createFilledResult(held, who, tea)); l.playSound(null, p, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, .9f); }
            return InteractionResult.sidedSuccess(ours);
        }
        if (!held.isEmpty() && k.accepts(held)) {
            if (!ours) { ItemStack back = held.getCraftingRemainingItem(); k.add(held); if (!who.getAbilities().instabuild) { held.shrink(1); if (!back.isEmpty()) net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(who, back); } l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .4f, 1.5f); }
            return InteractionResult.sidedSuccess(ours);
        }
        if (held.isEmpty() && h == InteractionHand.MAIN_HAND) {
            if (!ours) { if (who.isSecondaryUseActive() && !(k.empty() && k.water == 0)) { k.tip(who); l.playSound(null, p, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, .6f, 1.4f); } else k.tell(who); }
            return InteractionResult.sidedSuccess(ours);
        }
        return InteractionResult.PASS;
    }
    /** Steam from the spout while it's ready; the spout points to your left as you face it. */
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(READY)) return; Direction d = s.getValue(FACING).getCounterClockWise(); double y = s.getValue(LOW) ? -.3 : .26;
        for (int i = 0; i < 2; i++) l.addParticle(ParticleTypes.CLOUD, p.getX() + .5 + d.getStepX() * .55, p.getY() + y, p.getZ() + .5 + d.getStepZ() * .55, d.getStepX() * .02 + (r.nextDouble() - .5) * .01, .035 + r.nextDouble() * .02, d.getStepZ() * .02 + (r.nextDouble() - .5) * .01);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return s.getValue(READY) ? 15 : l.getBlockEntity(p) instanceof KettleBlockEntity k ? k.water : 0; }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!now.is(this) && l.getBlockEntity(p) instanceof KettleBlockEntity k && !s.getValue(READY)) net.minecraft.world.Containers.dropContents(l, p, k.dropped()); super.onRemove(s, l, p, now, moved); }
    static Component msg(String k, Object... a) { return Component.translatable("block.aof_industry.kettle." + k, a); }
}
