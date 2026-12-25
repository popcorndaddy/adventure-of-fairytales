package com.aof.industry.blueprint;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A written Blueprint. It holds either a ready-made building ("Recipe": the data file's id) or one captured with the Quill
 * ("Plan": the cells themselves), and the way it's turned ("Turn", quarter turns). Holding it shows the building where you look;
 * sneak-right-click turns it; right-click on the ground sets a Builder's Stake there holding it (spec, piece 4).
 */
public class BlueprintItem extends Item {
    public BlueprintItem(Properties p) { super(p); }

    public static ItemStack of(ResourceLocation recipe) {
        ItemStack s = new ItemStack(Registry.BLUEPRINT.get());
        s.getOrCreateTag().putString("Recipe", recipe.toString());
        return s;
    }
    public static ItemStack of(Blueprint captured) {
        ItemStack s = new ItemStack(Registry.BLUEPRINT.get());
        s.getOrCreateTag().put("Plan", captured.save());
        return s;
    }
    @Nullable public static ResourceLocation recipe(ItemStack s) {
        CompoundTag t = s.getTag(); return t != null && t.contains("Recipe") ? ResourceLocation.tryParse(t.getString("Recipe")) : null;
    }
    private static final Map<CompoundTag, Blueprint> CAPTURED = new WeakHashMap<>();
    /** The building a Blueprint holds, or null (a ready-made one whose data file is gone). */
    @Nullable public static Blueprint plan(ItemStack s, @Nullable Level level) {
        if (!s.is(Registry.BLUEPRINT.get())) return null;
        ResourceLocation id = recipe(s);
        if (id != null) return level == null ? null : level.getRecipeManager().byKey(id).filter(r -> r instanceof BlueprintRecipe).map(r -> ((BlueprintRecipe) r).plan()).orElse(null);
        CompoundTag t = s.getTag(); if (t == null || !t.contains("Plan")) return null;
        CompoundTag plan = t.getCompound("Plan");
        synchronized (CAPTURED) { return CAPTURED.computeIfAbsent(plan, Blueprint::load); }
    }
    public static int turn(ItemStack s) { CompoundTag t = s.getTag(); return t == null ? 0 : t.getInt("Turn") & 3; }
    public static void setTurn(ItemStack s, int q) { s.getOrCreateTag().putInt("Turn", q & 3); }

    /** The ready-made building's name ("Settler's Cottage"), from blueprint.aof_industry.<name> in the language file. */
    public static Component buildingName(ResourceLocation id) {
        String path = id.getPath(); int slash = path.lastIndexOf('/');
        return Component.translatable("blueprint." + id.getNamespace() + "." + path.substring(slash + 1));
    }
    @Override public Component getName(ItemStack s) {
        ResourceLocation id = recipe(s);
        return id == null ? super.getName(s) : Component.translatable("item.aof_industry.blueprint.named", buildingName(id));
    }

    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        Blueprint b = plan(s, level);
        if (b == null) { if (recipe(s) != null) tip.add(Component.translatable("item.aof_industry.blueprint.missing").withStyle(ChatFormatting.RED)); return; }
        tip.add(Component.translatable("item.aof_industry.blueprint.size", b.sx, b.sy, b.sz, b.blocks()).withStyle(ChatFormatting.GRAY));
        if (turn(s) != 0) tip.add(Component.translatable("item.aof_industry.blueprint.turned", turn(s) * 90).withStyle(ChatFormatting.GRAY));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (!p.isSecondaryUseActive()) return InteractionResultHolder.pass(s);
        turnIt(p, s); return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
    private static void turnIt(Player p, ItemStack s) {
        setTurn(s, turn(s) + 1);
        p.displayClientMessage(Component.translatable("item.aof_industry.blueprint.turned", turn(s) * 90), true);
    }

    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer(); ItemStack s = c.getItemInHand(); Level level = c.getLevel();
        if (p == null) return InteractionResult.PASS;
        if (p.isSecondaryUseActive()) { turnIt(p, s); return InteractionResult.sidedSuccess(level.isClientSide); }
        Blueprint b = plan(s, level);
        if (b == null) return InteractionResult.FAIL;
        BlockPos at = stakeAt(level, c.getClickedPos(), c.getClickedFace());
        BlockState stake = Registry.BUILDERS_STAKE.get().defaultBlockState().setValue(BuildersStakeBlock.FACING, c.getHorizontalDirection().getOpposite());
        if (!level.getBlockState(at).canBeReplaced() || !stake.canSurvive(level, at)) return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        level.setBlock(at, stake, 3);
        if (level.getBlockEntity(at) instanceof BuildersStakeBlockEntity e) {
            int q = turn(s);
            e.set(s.copyWithCount(1), corner(b, at, c.getHorizontalDirection(), q), q);
        }
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.WOOD_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f);
        if (!p.getAbilities().instabuild) s.shrink(1);
        return InteractionResult.CONSUME;
    }
    /** Where the Stake goes for a click on {@code face} of {@code clicked}: the block itself if you can build through it (grass). */
    public static BlockPos stakeAt(Level level, BlockPos clicked, Direction face) {
        return level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.relative(face);
    }
    /** The building's low corner for a Stake at {@code stake}, looked at from {@code facing}, turned {@code q}. */
    public static BlockPos corner(Blueprint b, BlockPos stake, Direction facing, int q) {
        int[] sz = b.size(q);
        int[] c = BlueprintRules.corner(stake.getX(), stake.getY(), stake.getZ(), facing.get2DDataValue(), sz[0], sz[2], b.ground);
        return new BlockPos(c[0], c[1], c[2]);
    }
    @Override public boolean isFoil(ItemStack s) { return false; }
    public static ResourceLocation id(String name) { return new ResourceLocation(Industry.MODID, "blueprints/" + name); }
}
