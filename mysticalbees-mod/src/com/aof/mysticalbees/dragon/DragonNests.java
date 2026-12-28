package com.aof.mysticalbees.dragon;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.nests.WildNest;
import com.aof.mysticalbees.nests.WildNestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;

/**
 * Dragon Bee Nests (rework batch 6, owner, 28 Dec). A sleeping stage 5 dragon in its cave gets a nest of its own kind
 * beside it, toward the middle of the cave; walk within 6 blocks of that nest and the dragon wakes, sneaking or not.
 * A wild stage 5 dragon also drops one when a player slays it. Works on Ice and Fire's dragons and the pack's own by
 * entity id, with no compile-time tie to Ice and Fire: the stage comes from its own getDragonStage() where it has one.
 */
public final class DragonNests {
    static final String NEST = "mysticalbees_dragon_nest", DONE = "mysticalbees_dragon_nest_done";

    /** Our dragon kind for this mob, or null. */
    static String kind(Mob m) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(m.getType());
        return id == null ? null : DragonRules.dragonKind(id.getNamespace(), id.getPath());
    }

    private static Method stageMethod;

    /** The dragon's stage: Ice and Fire's own getDragonStage(), else worked out from its saved age. */
    static int stage(Mob m) {
        try {
            if (stageMethod == null || !stageMethod.getDeclaringClass().isInstance(m)) stageMethod = findStage(m.getClass());
            if (stageMethod != null) return (int) stageMethod.invoke(m);
        } catch (ReflectiveOperationException | ClassCastException ignored) {
        }
        return DragonRules.stageFromAgeTicks(m.saveWithoutId(new CompoundTag()).getInt("AgeTicks"));
    }

    private static Method findStage(Class<?> c) {
        for (; c != null; c = c.getSuperclass()) {
            try { return c.getDeclaredMethod("getDragonStage"); } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    static boolean wild(Mob m) { return !(m instanceof TamableAnimal t && t.isTame()); }

    /** A sleeping wild stage 5 dragon gets its nest the first time it is loaded (in its cave, as the world makes it). */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof Mob m)) return;
        String kind = kind(m);
        if (kind == null || !wild(m) || stage(m) < DragonRules.NEST_STAGE) return;
        DragonSightings.of(level).note(kind, m.blockPosition());   // for the Seeker Bees
        if (m.getPersistentData().getBoolean(DONE) || !m.isSleeping()) return;
        m.getPersistentData().putBoolean(DONE, true);
        BlockPos at = spot(level, m.blockPosition());
        if (at == null) return;
        place(level, at, kind);
        m.getPersistentData().put(NEST, NbtUtils.writeBlockPos(at));
    }

    /** A floor spot 3 to 7 blocks from the dragon's feet: air with a solid floor under it, nearest first. */
    static BlockPos spot(ServerLevel level, BlockPos feet) {
        for (int r = DragonRules.NEST_MIN_REACH; r <= DragonRules.NEST_MAX_REACH; r++)
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                for (int dy = 2; dy >= -2; dy--) {
                    BlockPos p = feet.offset(dx, dy, dz);
                    if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()
                            && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) return p;
                }
            }
        return null;
    }

    static void place(ServerLevel level, BlockPos at, String kind) {
        var entry = WildNest.ALL.get(kind + "_dragon_nest");
        BlockState state = entry.block().get().defaultBlockState().setValue(BlockStateProperties.FACING, net.minecraft.core.Direction.UP);
        level.setBlock(at, state, 2);
        if (level.getBlockEntity(at) instanceof WildNestBlockEntity nest) {
            int bees = entry.kind().minBees() + level.random.nextInt(entry.kind().maxBees() - entry.kind().minBees() + 1);
            for (int i = 0; i < bees; i++) {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", MysticalBees.MODID + ":" + entry.kind().beePath());
                nest.addBee(tag, level.random.nextInt(599), 600, null, entry.kind().beeName());
            }
        }
    }

    /** A dragon that dies is no longer there for the Seeker Bees to find. */
    @SubscribeEvent
    public static void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
        if (e.getEntity() instanceof Mob m && m.level() instanceof ServerLevel level) {
            String kind = kind(m);
            if (kind != null) DragonSightings.of(level).forget(kind, m.blockPosition());
        }
    }

    /** Slay a wild stage 5 dragon and it drops a nest of its own kind, with its bees inside. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !(e.getSource().getEntity() instanceof ServerPlayer)) return;
        String kind = kind(m);
        if (kind == null || !wild(m) || stage(m) < DragonRules.NEST_STAGE) return;
        ItemStack nest = new ItemStack(WildNest.ALL.get(kind + "_dragon_nest").item().get());
        CompoundTag be = new CompoundTag();
        be.putInt(WildNestBlockEntity.BROOD, 1 + m.getRandom().nextInt(2));   // its bees hatch once it is placed
        nest.addTagElement("BlockEntityTag", be);
        e.getDrops().add(new ItemEntity(m.level(), m.getX(), m.getY() + 1, m.getZ(), nest));
    }

    /** Once a second: a player near a guarded nest wakes its sleeping dragon, which turns on them. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()
                || p.tickCount % 20 != 0) return;
        for (Mob m : p.level().getEntitiesOfClass(Mob.class, new AABB(p.blockPosition()).inflate(24),
                d -> d.getPersistentData().contains(NEST) && d.isSleeping())) {
            BlockPos nest = NbtUtils.readBlockPos(m.getPersistentData().getCompound(NEST));
            if (!DragonRules.wakes(Math.sqrt(p.blockPosition().distSqr(nest)))) continue;
            m.getPersistentData().remove(NEST);
            m.hurt(p.damageSources().playerAttack(p), 1.0F);   // Ice and Fire's dragons wake when struck
            m.setTarget(p);
        }
    }

    private DragonNests() {}
}
