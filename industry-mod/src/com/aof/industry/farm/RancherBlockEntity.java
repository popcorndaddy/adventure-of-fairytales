package com.aof.industry.farm;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.IForgeShearable;

import java.util.ArrayList;
import java.util.List;

/** The Rancher: looks after a 15x15 area round it, one job about every 5 seconds: shears what has grown back, milks into the buckets you
 *  give it, and picks up eggs and anything else dropped there. It never feeds or breeds. */
public final class RancherBlockEntity extends FarmMachineBlockEntity {
    private static final String MILKED = "aof_industry_milked";
    /** What can be milked: cows and goats, and any mod's animals in this tag. */
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> MILKABLE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("aof_industry", "milkable"));
    private LivingEntity animal; private boolean milk, loose;
    public RancherBlockEntity(BlockPos p, BlockState s) { super(Registry.RANCHER_BE.get(), p, s, 1, 9); }
    @Override protected boolean takes(int i, ItemStack s) { return s.is(Items.BUCKET); }
    private AABB area() { int r = ServerConfig.RANCHER_AREA.get() / 2; return new AABB(worldPosition).inflate(r, 2, r); }
    private static boolean milkable(LivingEntity e) { return e instanceof Cow && !(e instanceof MushroomCow) || e instanceof Goat || e.getType().is(MILKABLE); }
    private List<ItemEntity> dropped() { return level.getEntitiesOfClass(ItemEntity.class, area(), e -> e.isAlive() && !e.hasPickUpDelay() && e.getAge() > 40); }
    @Override protected boolean find() {
        animal = null; milk = loose = false; long now = level.getGameTime(); ItemStack shears = new ItemStack(Items.SHEARS); LivingEntity cow = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area(), LivingEntity::isAlive)) {
            if (e instanceof net.minecraft.world.entity.player.Player || e instanceof MushroomCow || e instanceof net.minecraft.world.entity.animal.SnowGolem) continue;      // shearing would end these as they are
            if (e instanceof IForgeShearable s && s.isShearable(shears, level, e.blockPosition())) { animal = e; return true; }
            if (cow == null && milkable(e) && !e.isBaby() && !items.get(0).isEmpty() && now >= e.getPersistentData().getLong(MILKED)) cow = e;
        }
        if (cow != null) { animal = cow; milk = true; return true; }
        return loose = !dropped().isEmpty();
    }
    @Override protected void act() {
        ServerLevel l = (ServerLevel) level; List<ItemStack> got = new ArrayList<>();
        if (loose) { for (ItemEntity e : dropped()) { got.add(e.getItem().copy()); e.discard(); } l.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 0.9f); }
        else if (milk) {
            items.get(0).shrink(1); got.add(new ItemStack(Items.MILK_BUCKET)); animal.getPersistentData().putLong(MILKED, l.getGameTime() + 20L * ServerConfig.RANCHER_MILK.get());
            l.playSound(null, animal, animal instanceof Goat ? SoundEvents.GOAT_MILK : SoundEvents.COW_MILK, SoundSource.NEUTRAL, 1f, 1f);
        } else if (animal instanceof IForgeShearable s) { got.addAll(s.onSheared(null, new ItemStack(Items.SHEARS), l, animal.blockPosition(), 0)); l.playSound(null, animal, SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1f, 1f); }
        gather(got); animal = null;
    }
    @Override protected double seconds() { return ServerConfig.RANCHER_SECONDS.get(); }
}
