package com.aof.mysticalbees.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import com.mojang.datafixers.util.Pair;

import java.util.List;

/**
 * A Seeker Bee (rework batch 6, owner, 27 Dec: "something that can help you find stage 5 dragons, specifically one of
 * that type"). Thrown, it flies toward the nearest stage 5 dragon of its kind that has been seen (DragonSightings), or,
 * if none has, toward the nearest land where that dragon makes its home (biome tag mysticalbees:dragon_homes/kind).
 */
public class SeekerBeeItem extends Item {
    /** Sightings and homes further than this are out of its reach. */
    public static final int REACH = 2000;
    private final String kind;
    private final int colour;

    public SeekerBeeItem(String kind, int colour) {
        super(new Properties().stacksTo(16));
        this.kind = kind;
        this.colour = colour;
    }

    public static int colour(ItemStack st) { return st.getItem() instanceof SeekerBeeItem s ? s.colour : 0xFFFFFF; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (!(level instanceof ServerLevel sl)) return InteractionResultHolder.success(st);
        BlockPos from = p.blockPosition();
        BlockPos to = DragonSightings.of(sl).nearest(kind, from, REACH);
        if (to == null) {
            TagKey<Biome> homes = TagKey.create(net.minecraft.core.registries.Registries.BIOME, new ResourceLocation("mysticalbees", "dragon_homes/" + kind));
            Pair<BlockPos, Holder<Biome>> found = sl.findClosestBiome3d(b -> b.is(homes), from, REACH, 32, 64);
            to = found == null ? null : found.getFirst();
        }
        if (to == null) {
            p.displayClientMessage(Component.translatable("message.mysticalbees.seeker_lost"), true);
            return InteractionResultHolder.fail(st);
        }
        SeekerBee bee = new SeekerBee(level, p.getX(), p.getY(0.5), p.getZ());
        bee.setItem(st);
        bee.signalTo(to);
        level.addFreshEntity(bee);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.PLAYERS, 0.6F, 1.2F);
        if (!p.getAbilities().instabuild) st.shrink(1);
        p.swing(hand, true);
        return InteractionResultHolder.success(st);
    }

    @Override
    public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees." + kind + "_seeker_bee").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
