package com.aof.mysticalbees.compat.create;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Ember Honey superheats Create's Blaze Burner for a short while (rework batch 8): feed it a bottle and it burns
 * superheated for 40 seconds, a quarter of a Blaze Cake's 160, then drops back to its normal heat as a Blaze Cake does.
 * Create's own fuel rules (BlazeBurnerBlockEntity.tryUpdateFuel, mc1.20.1/0.5.1) have no shorter superheat, so this sets
 * the burner's fuel fields itself, by reflection, and only on a right-click by hand. No hard link to Create.
 */
public final class BlazeBurnerHoney {
    private BlazeBurnerHoney() {}
    /** How long one Ember Honey superheats a burner, in ticks. A Blaze Cake is 3200. */
    public static final int SUPERHEAT_TICKS = 800;
    static final ResourceLocation BURNER = new ResourceLocation("create", "blaze_burner"), EMBER_HONEY = new ResourceLocation("mysticalbees", "ember_honey");

    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickBlock e) {
        ItemStack held = e.getItemStack();
        if (!EMBER_HONEY.equals(ForgeRegistries.ITEMS.getKey(held.getItem()))) return;
        if (!BURNER.equals(ForgeRegistries.BLOCKS.getKey(e.getLevel().getBlockState(e.getPos()).getBlock()))) return;
        BlockEntity be = e.getLevel().getBlockEntity(e.getPos());
        if (be == null) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        try {
            Field fuel = field(be.getClass(), "activeFuel"), time = field(be.getClass(), "remainingBurnTime");
            Object current = fuel.get(be);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object special = Enum.valueOf((Class<Enum>) current.getClass(), "SPECIAL");
            if (current == special && time.getInt(be) > SUPERHEAT_TICKS) return;   // already hotter for longer: keep the honey
            fuel.set(be, special);
            time.setInt(be, SUPERHEAT_TICKS);
            for (String m : new String[]{"updateBlockState", "notifyUpdate"}) {
                Method u = method(be.getClass(), m);
                if (u != null) u.invoke(be);
            }
        } catch (ReflectiveOperationException | IllegalArgumentException ex) {
            return;   // a Create version we don't know: do nothing rather than break the burner
        }
        if (!e.getEntity().getAbilities().instabuild)
            e.getEntity().setItemInHand(e.getHand(), ItemUtils.createFilledResult(held, e.getEntity(), new ItemStack(Items.GLASS_BOTTLE)));
        sl.playSound(null, e.getPos(), SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.6f, 1.2f);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, e.getPos().getX() + 0.5, e.getPos().getY() + 0.9, e.getPos().getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.02);
    }

    static Field field(Class<?> c, String n) throws NoSuchFieldException {
        for (; c != null; c = c.getSuperclass())
            try { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; } catch (NoSuchFieldException ignored) {}
        throw new NoSuchFieldException(n);
    }
    static Method method(Class<?> c, String n) {
        for (; c != null; c = c.getSuperclass())
            try { Method m = c.getDeclaredMethod(n); m.setAccessible(true); return m; } catch (NoSuchMethodException ignored) {}
        return null;
    }
}
