package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Charged Pollen on a Mystical Agriculture Growth Accelerator (the storm-fed field): for one in-game day the
 * accelerator works twice as fast. Mystical Agriculture's accelerator gives the first growing crop above it a growth
 * tick every few seconds (its config, 10 by default); a charged one gets a second tick on its own clock, done the same
 * way. Saved with the world, so a charge survives a restart.
 */
public class ChargedAccelerators extends SavedData {
    /** Accelerator position: {charged until, next extra tick}. */
    private final Map<Long, long[]> charged = new HashMap<>();

    public static ChargedAccelerators get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ChargedAccelerators::load, ChargedAccelerators::new, "mysticalbees_charged_accelerators");
    }

    public boolean charged(BlockPos pos, long now) {
        long[] c = charged.get(pos.asLong());
        return c != null && ComboRules.charged(c[0], now);
    }

    public void charge(BlockPos pos, long now) {
        charged.put(pos.asLong(), new long[]{ComboRules.chargeUntil(now), now + cooldown()});
        setDirty();
    }

    /** Mystical Agriculture's own accelerator cooldown in ticks (asked by name; 10 seconds if it can't be read). */
    private static Integer cooldownTicks;

    static int cooldown() {
        if (cooldownTicks == null) cooldownTicks = readCooldown();
        return cooldownTicks;
    }

    private static int readCooldown() {
        try {
            Object v = Class.forName("com.blakebr0.mysticalagriculture.config.ModConfigs").getField("GROWTH_ACCELERATOR_COOLDOWN").get(null);
            return ((Number) v.getClass().getMethod("get").invoke(v)).intValue() * 20;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 200;
        }
    }

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (!e.getItemStack().is(MysticalBees.CHARGED_POLLEN.get())) return;
        var state = e.getLevel().getBlockState(e.getPos());
        var id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (id == null || ComboRules.acceleratorReach(id.toString()) == 0) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        get(level).charge(e.getPos(), level.getGameTime());
        if (!e.getEntity().getAbilities().instabuild) e.getItemStack().shrink(1);
        BlockPos p = e.getPos();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 16, 0.35, 0.1, 0.35, 0.05);
        level.playSound(null, p, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4F, 1.6F);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level) || level.getGameTime() % 20 != 0) return;
        ChargedAccelerators data = get(level);
        if (data.charged.isEmpty()) return;
        long now = level.getGameTime();
        for (Iterator<Map.Entry<Long, long[]>> it = data.charged.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, long[]> en = it.next();
            BlockPos pos = BlockPos.of(en.getKey());
            long[] c = en.getValue();
            if (!ComboRules.charged(c[0], now)) { it.remove(); data.setDirty(); continue; }
            if (!level.isLoaded(pos) || !level.shouldTickBlocksAt(pos) || now < c[1]) continue;
            var id = ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos).getBlock());
            int reach = id == null ? 0 : ComboRules.acceleratorReach(id.toString());
            if (reach == 0) { it.remove(); data.setDirty(); continue; }   // the accelerator was broken
            c[1] = now + Math.round(cooldown() * (0.9 + level.getRandom().nextDouble() * 0.2));
            data.setDirty();
            tickAbove(level, pos, reach);
        }
    }

    /** What Mystical Agriculture's accelerator does each time: one growth tick for the first growing block above. */
    static void tickAbove(ServerLevel level, BlockPos pos, int reach) {
        for (BlockPos p : BlockPos.betweenClosed(pos.above(2), pos.above(reach + 2))) {
            var st = level.getBlockState(p);
            if (st.getBlock() instanceof BonemealableBlock) {
                st.randomTick(level, p.immutable(), level.getRandom());
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0.01);
                return;
            }
        }
    }

    public static ChargedAccelerators load(CompoundTag tag) {
        ChargedAccelerators d = new ChargedAccelerators();
        for (Tag t : tag.getList("Charged", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            d.charged.put(c.getLong("Pos"), new long[]{c.getLong("Until"), c.getLong("Next")});
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        charged.forEach((pos, c) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("Pos", pos);
            t.putLong("Until", c[0]);
            t.putLong("Next", c[1]);
            list.add(t);
        });
        tag.put("Charged", list);
        return tag;
    }
}
