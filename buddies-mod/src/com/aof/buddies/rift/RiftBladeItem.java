package com.aof.buddies.rift;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Rift Blade. A real sword (8 damage, like netherite, swung at sword speed) that also cuts a rift home:
 * sneak and use it on a block to bind your home there; use it anywhere else to open a rift in front of you. Walk in and
 * you're home; your teammates can follow you through before it closes. Home only, no return trip, no cooldown
 * (owner, 26 Dec 2026).
 */
public class RiftBladeItem extends SwordItem {
    static final Tier TIER = new Tier() {
        @Override public int getUses() { return 1561; }
        @Override public float getSpeed() { return 8; }
        @Override public float getAttackDamageBonus() { return 3; }
        @Override public int getLevel() { return 3; }
        @Override public int getEnchantmentValue() { return 15; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.AMETHYST_SHARD); }
    };

    public RiftBladeItem(Properties p) { super(TIER, 4, -2.4f, p); }               // 1 + 3 + 4 = 8 damage, 1.6 speed

    // ---- the bound home ----
    public record Home(ResourceKey<Level> dim, BlockPos pos, float yaw) {}
    public static @Nullable Home home(ItemStack s) {
        CompoundTag t = s.getTagElement("RiftHome");
        if (t == null) return null;
        ResourceLocation d = ResourceLocation.tryParse(t.getString("Dim"));
        if (d == null) return null;
        return new Home(ResourceKey.create(Registries.DIMENSION, d), new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z")), t.getFloat("Yaw"));
    }

    /** Sneak and use on a block: your home is the top of that block. */
    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer();
        if (p == null || !p.isShiftKeyDown()) return InteractionResult.PASS;               // not sneaking: it opens a rift instead
        if (c.getLevel().isClientSide) return InteractionResult.SUCCESS;
        BlockPos at = c.getClickedPos().above();
        CompoundTag t = c.getItemInHand().getOrCreateTagElement("RiftHome");
        t.putString("Dim", c.getLevel().dimension().location().toString());
        t.putInt("X", at.getX()); t.putInt("Y", at.getY()); t.putInt("Z", at.getZ()); t.putFloat("Yaw", p.getYRot());
        c.getLevel().playSound(null, at, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, .7f, 1.3f);
        p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.bound"), true);
        return InteractionResult.CONSUME;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (p.isShiftKeyDown()) {
            if (!l.isClientSide) p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.how_to_bind"), true);
            return InteractionResultHolder.fail(s);
        }
        if (l.isClientSide) return InteractionResultHolder.success(s);
        Home h = home(s);
        if (h == null) { p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.no_home"), true); return InteractionResultHolder.fail(s); }
        ServerLevel dest = ((ServerLevel) l).getServer().getLevel(h.dim());
        if (dest == null) { p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.lost"), true); return InteractionResultHolder.fail(s); }
        Vec3 land = RiftEntity.safeSpot(dest, h.pos());
        if (land == null) { p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.blocked"), true); return InteractionResultHolder.fail(s); }
        if (l.dimension() == h.dim() && p.position().distanceToSqr(land) < 4) {
            p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.already_home"), true); return InteractionResultHolder.fail(s);
        }
        RiftEntity.closeOld((ServerLevel) l, p.getUUID());
        float yaw = p.getYRot();
        Vec3 ahead = p.position().add(-Mth.sin(yaw * Mth.DEG_TO_RAD) * 1.7, 0, Mth.cos(yaw * Mth.DEG_TO_RAD) * 1.7);
        if (!l.noCollision(Rifts.RIFT.get().getDimensions().makeBoundingBox(ahead))) ahead = p.position();   // no room ahead: it opens where you stand
        RiftEntity r = new RiftEntity(Rifts.RIFT.get(), l);
        r.setup((ServerPlayer) p, h.dim(), land, h.yaw());
        r.moveTo(ahead.x, ahead.y, ahead.z, yaw + 180, 0);                                   // facing you
        l.addFreshEntity(r);
        p.swing(hand, true);
        return InteractionResultHolder.consume(s);
    }

    private static String pretty(String path) {
        String[] w = path.replace('/', '_').split("_"); StringBuilder b = new StringBuilder();
        for (String x : w) if (!x.isEmpty()) b.append(b.length() == 0 ? "" : " ").append(Character.toUpperCase(x.charAt(0))).append(x.substring(1));
        return b.toString();
    }

    /** Hits burst into starlight with a chime. */
    @Override public boolean hurtEnemy(ItemStack s, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity by) {
        if (target.level() instanceof ServerLevel l) {
            double y = target.getY() + target.getBbHeight() * .6;
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, target.getX(), y, target.getZ(), 8, .2, .25, .2, .06);
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, target.getX(), y, target.getZ(), 14, .25, .3, .25, .2);
            l.playSound(null, target.getX(), y, target.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, .8f + l.random.nextFloat() * .4f);
        }
        return super.hurtEnemy(s, target, by);
    }

    @Override public boolean onEntitySwing(ItemStack s, net.minecraft.world.entity.LivingEntity e) {
        if (e.level().isClientSide) net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.aof.buddies.rift.client.RiftBladeFx.swing(e, e.swingingArm == null ? InteractionHand.MAIN_HAND : e.swingingArm));
        return false;
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer r;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (r == null) r = new com.aof.buddies.rift.client.RiftBladeRenderer();
                return r;
            }
        });
    }

    @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
        Home h = home(s);
        if (h == null) tip.add(Component.translatable("item.aof_buddies.rift_blade.tip_unbound").withStyle(ChatFormatting.GRAY));
        else tip.add(Component.translatable("item.aof_buddies.rift_blade.tip_home", h.pos().getX(), h.pos().getY(), h.pos().getZ(),
                Component.translatableWithFallback("item.aof_buddies.rift_blade.dim." + h.dim().location().getPath(), pretty(h.dim().location().getPath()))).withStyle(ChatFormatting.LIGHT_PURPLE));
        tip.add(Component.translatable("item.aof_buddies.rift_blade.tip_use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
