package com.aof.buddies.classes;

import com.aof.buddies.BuddiesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** What each class actually does. Attribute changes are re-applied on join, respawn and class change. */
public class ClassEffects {

    // fixed ids, so the same modifier is replaced rather than stacked
    private static final UUID ARMOR = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5501");
    private static final UUID HEALTH = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5502");
    private static final UUID SPEED = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5503");
    private static final UUID SWING = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5504");
    private static final UUID MANA = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5505");
    private static final UUID ARS_MANA = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5506");
    private static final UUID POWER = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5507");
    private static final UUID REGEN = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5508");
    private static final UUID ARS_REGEN = UUID.fromString("7a0c1f52-3c55-4b8e-9b1a-0f0a0c1a5509");

    private static Attribute modAttr(String id) { return ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(id)); }

    private static void set(Player p, Attribute a, UUID id, String name, double amount, AttributeModifier.Operation op) {
        if (a == null) return;
        AttributeInstance inst = p.getAttribute(a);
        if (inst == null) return;
        AttributeModifier old = inst.getModifier(id);
        if (old != null && old.getAmount() == amount && old.getOperation() == op) return;
        inst.removeModifier(id);
        if (amount != 0) inst.addTransientModifier(new AttributeModifier(id, name, amount, op));
    }

    /** Set every class attribute for this player's current class (or clear them all). */
    public static void apply(ServerPlayer p) {
        PlayerClass c = ClassData.get(p);
        var ADD = AttributeModifier.Operation.ADDITION;
        var MUL = AttributeModifier.Operation.MULTIPLY_BASE;
        set(p, Attributes.ARMOR, ARMOR, "AOF class armor", c == PlayerClass.KNIGHT ? 2 : c == PlayerClass.RANGER ? -2 : 0, ADD);
        set(p, Attributes.MAX_HEALTH, HEALTH, "AOF class health", c == PlayerClass.MAGE || c == PlayerClass.ROGUE ? -4 : 0, ADD);
        set(p, Attributes.MOVEMENT_SPEED, SPEED, "AOF class speed", c == PlayerClass.RANGER ? 0.05 : c == PlayerClass.ROGUE ? 0.10 : 0, MUL);
        boolean mage = c == PlayerClass.MAGE;
        set(p, modAttr("irons_spellbooks:max_mana"), MANA, "AOF mage mana", mage ? 50 : 0, ADD);
        set(p, modAttr("irons_spellbooks:spell_power"), POWER, "AOF mage power", mage ? 0.10 : 0, MUL);
        set(p, modAttr("irons_spellbooks:mana_regen"), REGEN, "AOF mage regen", mage ? 0.15 : 0, MUL);
        set(p, modAttr("ars_nouveau:ars_nouveau.perk.max_mana"), ARS_MANA, "AOF mage ars mana", mage ? 50 : 0, ADD);
        set(p, modAttr("ars_nouveau:ars_nouveau.perk.mana_regen"), ARS_REGEN, "AOF mage ars regen", mage ? 0.15 : 0, MUL);
        swing(p, c);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    // ---------------------------------------------------------------- weapons

    static boolean isSword(ItemStack s) {
        return s.getItem() instanceof SwordItem || s.is(ItemTags.SWORDS) || s.canPerformAction(ToolActions.SWORD_SWEEP);
    }

    /** Axes, and anything that swings slower than once a second (greatswords, hammers, halberds...). */
    static boolean isHeavy(ItemStack s) {
        if (s.isEmpty() || isSword(s)) return false;
        if (s.getItem() instanceof AxeItem) return true;
        double speed = 4.0;
        boolean weapon = false;
        for (AttributeModifier m : s.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_SPEED)) {
            if (m.getOperation() == AttributeModifier.Operation.ADDITION) { speed += m.getAmount(); weapon = true; }
        }
        return weapon && speed < 1.0;
    }

    /** Knights: swords 10% faster, heavy weapons 10% slower. Miners: everything 10% slower. */
    static void swing(Player p, PlayerClass c) {
        double amt = 0;
        if (c == PlayerClass.KNIGHT) {
            ItemStack held = p.getMainHandItem();
            amt = isSword(held) ? 0.10 : isHeavy(held) ? -0.10 : 0;
        } else if (c == PlayerClass.MINER) amt = -0.10;
        set(p, Attributes.ATTACK_SPEED, SWING, "AOF class swing", amt, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide || e.player.tickCount % 5 != 0) return;
        Player p = e.player;
        PlayerClass c = ClassData.get(p);
        swing(p, c);
        if (c == PlayerClass.MINER && p.tickCount % 40 == 0) darkSight(p);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent e) {
        var src = e.getSource();
        Player p = null;
        boolean melee = false, ranged = false;
        if (src.getDirectEntity() instanceof Player direct) { p = direct; melee = true; }
        else if (src.getDirectEntity() instanceof AbstractArrow a && a.getOwner() instanceof Player owner) { p = owner; ranged = true; }
        else if (src.getEntity() instanceof Player other) p = other;
        if (p == null || p.level().isClientSide) return;
        PlayerClass c = ClassData.get(p);
        if (c == null || c == PlayerClass.HUMAN) return;
        float m = 1f;
        switch (c) {
            case KNIGHT -> { if (melee && isSword(p.getMainHandItem())) m *= 1.15f; if (ranged) m *= 0.90f; }
            case RANGER -> { if (ranged) m *= 1.15f; if (melee) m *= 0.90f;
                if (ranged && PathRanks.rank(p) >= 4 && p.distanceToSqr(e.getEntity()) >= 900) m *= 1.30f; }   // Eagle Eye
            case MAGE -> { if (melee) m *= 0.90f; }
            case FARMER -> m *= 0.90f;
            case ROGUE -> { if (melee && behind(p, e.getEntity())) m *= PathRanks.rank(p) >= 4 ? 1.35f : 1.20f; }   // Backstabber at IV
            default -> {}
        }
        if (m != 1f) e.setAmount(e.getAmount() * m);
    }

    /** True if the attacker stands behind where the target is facing. */
    static boolean behind(Player p, LivingEntity t) {
        Vec3 look = t.getViewVector(1f).multiply(1, 0, 1);
        Vec3 toAttacker = p.position().subtract(t.position()).multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-4 || toAttacker.lengthSqr() < 1e-4) return false;
        return look.normalize().dot(toAttacker.normalize()) < -0.35;
    }

    @SubscribeEvent
    public void onCrit(CriticalHitEvent e) {
        if (e.getEntity().level().isClientSide || ClassData.get(e.getEntity()) != PlayerClass.ROGUE) return;
        boolean crit = e.getResult() == net.minecraftforge.eventbus.api.Event.Result.ALLOW
                || (e.getResult() == net.minecraftforge.eventbus.api.Event.Result.DEFAULT && e.isVanillaCritical());
        if (crit) e.setDamageModifier(e.getDamageModifier() * 1.25f);
    }

    // ---------------------------------------------------------------- Ranger: quicker draw

    private final Map<UUID, Float> draw = new HashMap<>();

    @SubscribeEvent
    public void onUse(LivingEntityUseItemEvent.Tick e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (!(e.getItem().getItem() instanceof BowItem || e.getItem().getItem() instanceof CrossbowItem)) return;
        if (ClassData.get(p) != PlayerClass.RANGER) return;
        float acc = draw.getOrDefault(p.getUUID(), 0f) + 0.25f;   // one extra tick in every four: 20% less time to full draw
        if (acc >= 1f) { acc -= 1f; e.setDuration(e.getDuration() - 1); }
        draw.put(p.getUUID(), acc);
    }

    // ---------------------------------------------------------------- Miner

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed e) {
        if (ClassData.get(e.getEntity()) == PlayerClass.MINER) e.setNewSpeed(e.getNewSpeed() * 1.15f);
    }

    /** Night vision while deep underground, out of the sky; taken away again at the surface. */
    static void darkSight(Player p) {
        BlockPos pos = p.blockPosition();
        boolean deep = pos.getY() < 45 && !p.level().canSeeSky(pos);
        MobEffectInstance nv = p.getEffect(MobEffects.NIGHT_VISION);
        boolean ours = nv != null && nv.isAmbient() && nv.getDuration() <= 320;
        if (deep && (nv == null || ours)) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, false));
        else if (!deep && ours) p.removeEffect(MobEffects.NIGHT_VISION);
    }

    // ---------------------------------------------------------------- Miner ores, Farmer crops

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        if (p == null || p.isCreative() || !(e.getLevel() instanceof ServerLevel level)) return;
        PlayerClass c = ClassData.get(p);
        BlockState st = e.getState();
        ItemStack tool = p.getMainHandItem();
        boolean extra = false;
        if (c == PlayerClass.MINER && st.is(Tags.Blocks.ORES)
                && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) == 0
                && (!st.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(st))) {
            extra = level.random.nextFloat() < (PathRanks.rank(p) >= 4 ? 0.25f : 0.10f);   // Deep Vein at IV
        } else if (c == PlayerClass.FARMER && st.getBlock() instanceof CropBlock crop && crop.isMaxAge(st)) {
            extra = level.random.nextFloat() < (PathRanks.rank(p) >= 4 ? 0.50f : 0.25f);   // Green Thumb at IV
        }
        if (!extra) return;
        for (ItemStack drop : Block.getDrops(st, level, e.getPos(), level.getBlockEntity(e.getPos()), p, tool)) {
            Block.popResource(level, e.getPos(), drop);
        }
    }

    // ---------------------------------------------------------------- Farmer animals and food

    @SubscribeEvent
    public void onBreed(BabyEntitySpawnEvent e) {
        Player p = e.getCausedByPlayer();
        if (p == null || ClassData.get(p) != PlayerClass.FARMER) return;
        AgeableMob child = e.getChild();
        if (child != null) child.setAge(-18000);   // a quarter less time to grow up
    }

    @SubscribeEvent
    public void onEat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide || ClassData.get(p) != PlayerClass.FARMER) return;
        ItemStack it = e.getItem();
        if (!it.isEdible()) return;
        FoodProperties f = it.getFoodProperties(p);
        if (f == null || f.getNutrition() < 2) return;
        p.getFoodData().eat(Math.max(1, Math.round(f.getNutrition() * 0.1f)), f.getSaturationModifier());
    }

    // ---------------------------------------------------------------- masteries with their own hooks

    /** Knight, Bulwark: a hit blocked with a shield throws a quarter of its damage back. */
    @SubscribeEvent
    public void onShield(net.minecraftforge.event.entity.living.ShieldBlockEvent e) {
        if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || ClassData.get(p) != PlayerClass.KNIGHT || PathRanks.rank(p) < 4) return;
        if (e.getDamageSource().getEntity() instanceof LivingEntity a && a != p && e.getBlockedDamage() > 0)
            a.hurt(p.damageSources().thorns(p), e.getBlockedDamage() * 0.25f);
    }

    private final Map<UUID, Float> xpRest = new HashMap<>();
    /** Human, Seasoned: 15% more experience. */
    @SubscribeEvent
    public void onXp(net.minecraftforge.event.entity.player.PlayerXpEvent.XpChange e) {
        Player p = e.getEntity();
        if (p.level().isClientSide || e.getAmount() <= 0 || ClassData.get(p) != PlayerClass.HUMAN || PathRanks.rank(p) < 4) return;
        float more = e.getAmount() * 0.15f + xpRest.getOrDefault(p.getUUID(), 0f);
        int whole = (int) more;
        xpRest.put(p.getUUID(), more - whole);
        e.setAmount(e.getAmount() + whole);
    }

    static {
        BuddiesMod.LOG.debug("AOF classes: effects loaded");
    }
}
