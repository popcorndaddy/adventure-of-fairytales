package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The comb in a Hand Honey Spinner, how far it has been turned, and the honey waiting in the tub. */
public class HoneySpinnerBlockEntity extends SyncedBlockEntity {
    /** Each use is a quarter turn of the crank (holding use repeats every 4 ticks); a comb takes 12 full turns. */
    public static final int QUARTERS = 48, TANK = 1000;
    public ItemStack comb = ItemStack.EMPTY;
    public int quarters, honey, cranks;
    /** Client only: crank angle (degrees, chasing cranks * 90 on a spring) and the basket's flywheel. */
    public final Motion.Spring crank = new Motion.Spring(0.5f, 0.7f);
    public float basketAngle, basketSpeed;
    public int seenCranks = -1;

    public HoneySpinnerBlockEntity(BlockPos pos, BlockState s) { super(Work.SPINNER_BE.get(), pos, s); }

    boolean use(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = level == null || level.isClientSide;
        if (held.is(Items.GLASS_BOTTLE)) {
            if (honey < HoneyPotBlockEntity.BOTTLE) return false;
            if (client) return true;
            honey -= HoneyPotBlockEntity.BOTTLE;
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.HONEY_BOTTLE)));
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 0.8f);
            changed(); return true;
        }
        if (!held.isEmpty()) {
            if (!comb.isEmpty()) return false;
            if (client) return true;   // only the server knows the centrifuge recipes; it puts the comb in if it has one
            if (SpinnerRecipes.find(held) == null) return false;
            comb = held.split(1);
            quarters = 0;
            level.playSound(null, worldPosition, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.8f, 1f);
            changed(); return true;
        }
        if (client) return true;
        cranks++;
        level.playSound(null, worldPosition, SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.25f, 0.6f + (cranks & 3) * 0.05f);
        if (!comb.isEmpty() && ++quarters >= QUARTERS) finish();
        changed();
        return true;
    }

    void finish() {
        SpinnerRecipes.Recipe r = SpinnerRecipes.find(comb);
        comb = ItemStack.EMPTY; quarters = 0;
        if (r == null || level == null) return;
        for (ItemStack s : SpinnerRecipes.roll(r, level.random)) {   // flung up out of the open top
            ItemEntity e = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, s);
            e.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.12, 0.25, (level.random.nextDouble() - 0.5) * 0.12);
            level.addFreshEntity(e);
        }
        int h = r.honey();
        Direction gate = getBlockState().getValue(HoneySpinnerBlock.FACING);
        for (BlockPos p : new BlockPos[]{worldPosition.below(), worldPosition.relative(gate), worldPosition.relative(gate).below()})
            if (h > 0 && level.getBlockEntity(p) instanceof HoneyPotBlockEntity pot) { int n = Math.min(h, pot.room()); pot.fill(n); h -= n; }
        honey = Math.min(TANK, honey + h);
        level.playSound(null, worldPosition, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 1f, 0.8f);
    }

    /** Honey flung off the comb while the basket spins fast (the basket's flywheel itself is worked out by WorkRenderers.Spinner). */
    void clientTick(Level level, BlockPos pos, BlockState s) {
        if (!comb.isEmpty() && basketSpeed > 18f && level.random.nextInt(3) == 0) {   // honey flung off the comb
            double a = level.random.nextDouble() * Math.PI * 2;
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.HONEY_BOTTLE)),
                    pos.getX() + 0.5 + Math.cos(a) * 0.25, pos.getY() + 0.75, pos.getZ() + 0.5 + Math.sin(a) * 0.25,
                    Math.cos(a) * 0.08, 0.06, Math.sin(a) * 0.08);
        }
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        comb = ItemStack.of(t.getCompound("Comb")); quarters = t.getInt("Quarters"); honey = t.getInt("Honey"); cranks = t.getInt("Cranks");
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Comb", comb.save(new CompoundTag())); t.putInt("Quarters", quarters); t.putInt("Honey", honey); t.putInt("Cranks", cranks);
    }
}
