package com.aof.industry.mail;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Posts the letters put in it, and raises its flag when post has come for whoever put it up. */
public class MailboxBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty FLAG = BooleanProperty.create("flag");
    private static final VoxelShape POST = box(7, 0, 7, 9, 8.25, 9), Z = Shapes.or(POST, box(3.75, 8.25, 1, 12.75, 16, 14)), S = Shapes.or(POST, box(3.25, 8.25, 2, 12.25, 16, 15)), W = Shapes.or(POST, box(1, 8.25, 3.25, 14, 16, 12.25)), E = Shapes.or(POST, box(2, 8.25, 3.75, 15, 16, 12.75));
    public MailboxBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FLAG, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, FLAG); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return switch (s.getValue(FACING)) { case SOUTH -> S; case WEST -> W; case EAST -> E; default -> Z; }; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide || t != Registry.MAILBOX_BE.get() ? null : (w, p, st, be) -> ((Entity) be).tick(); }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity who, ItemStack i) {
        if (l.isClientSide || !(who instanceof Player pl) || !(l.getBlockEntity(p) instanceof Entity m)) return;
        m.owner = pl.getUUID(); m.name = pl.getGameProfile().getName(); m.setChanged(); PostOffice.of(l.getServer()).register(m.name, m.owner, GlobalPos.of(l.dimension(), p)); pl.displayClientMessage(Component.translatable("block.aof_industry.mailbox.yours"), true);
    }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        ItemStack held = who.getItemInHand(h);
        if (held.is(Registry.LETTER.get())) {
            if (!LetterItem.written(held)) { if (!l.isClientSide) who.displayClientMessage(Component.translatable("block.aof_industry.mailbox.blank"), true); return InteractionResult.sidedSuccess(l.isClientSide); }
            if (!l.isClientSide) { PostOffice.of(l.getServer()).send(l.getServer(), held); who.displayClientMessage(Component.translatable("block.aof_industry.mailbox.sent", LetterItem.get(held, "To")), true); held.shrink(1); l.playSound(null, p, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1, 1.1f); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (h != InteractionHand.MAIN_HAND || !(l.getBlockEntity(p) instanceof Entity m)) return InteractionResult.PASS;
        if (!l.isClientSide) {
            if (!who.getUUID().equals(m.owner)) who.displayClientMessage(Component.translatable("block.aof_industry.mailbox.whose", m.name), true);
            else if (m.post.isEmpty()) who.displayClientMessage(Component.translatable("block.aof_industry.mailbox.none"), true);
            else { m.post.forEach(x -> net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(who, x)); m.post.clear(); m.setChanged(); l.setBlock(p, s.setValue(FLAG, false), 3); l.playSound(null, p, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, .6f, 1.4f); }
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return s.getValue(FLAG) ? 15 : 0; }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) {
        if (!now.is(this) && !l.isClientSide) { PostOffice.of(l.getServer()).forget(GlobalPos.of(l.dimension(), p)); if (l.getBlockEntity(p) instanceof Entity m) m.post.forEach(x -> net.minecraft.world.Containers.dropItemStack(l, p.getX(), p.getY(), p.getZ(), x)); }
        super.onRemove(s, l, p, now, moved);
    }

    public static class Entity extends BlockEntity {
        public static final int ROOM = 27; public UUID owner; public String name = ""; public final List<ItemStack> post = new ArrayList<>();
        public Entity(BlockPos p, BlockState s) { super(Registry.MAILBOX_BE.get(), p, s); }
        void tick() {
            if (owner == null || (level.getGameTime() + worldPosition.asLong()) % 40 != 0 || post.size() >= ROOM) return;
            List<ItemStack> come = PostOffice.of(level.getServer()).arrived(level.getServer(), GlobalPos.of(level.dimension(), worldPosition), ROOM - post.size()); if (come.isEmpty()) return;
            post.addAll(come); setChanged(); level.setBlock(worldPosition, getBlockState().setValue(FLAG, true), 3); level.playSound(null, worldPosition, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1, 1.3f);
            Player p = level.getServer().getPlayerList().getPlayer(owner); if (p != null) p.displayClientMessage(Component.translatable("message.aof_industry.post.box"), false);
        }
        @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (owner != null) t.putUUID("Owner", owner); t.putString("Name", name); ListTag l = new ListTag(); post.forEach(s -> l.add(s.save(new CompoundTag()))); t.put("Post", l); }
        @Override public void load(CompoundTag t) { super.load(t); owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null; name = t.getString("Name"); post.clear(); for (var x : t.getList("Post", 10)) post.add(ItemStack.of((CompoundTag) x)); }
    }
}
