package com.aof.mysticalbees.still;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Glow Honey Cake (rework batch 7): a placed cake like vanilla's, glowing softly with its glow berries. Each bite also
 * gives Night Vision for 30 seconds; a knife cuts it into Honey Cake Slices instead, as Farmer's Delight cuts cakes.
 */
public class GlowHoneyCakeBlock extends CakeBlock {
    public static final int LIGHT = 10, NIGHT_VISION_TICKS = 600;
    static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> KNIVES = ItemTags.create(new ResourceLocation("forge", "tools/knives"));

    public GlowHoneyCakeBlock() { super(BlockBehaviour.Properties.copy(Blocks.CAKE).lightLevel(s -> LIGHT)); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = p.getItemInHand(hand);
        if (held.is(KNIVES)) {
            if (!level.isClientSide) {
                Block.popResource(level, pos, new ItemStack(Foods.HONEY_CAKE_SLICE.get()));
                int bites = state.getValue(BITES);
                if (bites < 6) level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
                else level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        boolean hungry = p.canEat(false);
        InteractionResult r = super.use(state, level, pos, p, hand, hit);
        if (r.consumesAction() && hungry && !level.isClientSide) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0));
        return r;
    }
}
