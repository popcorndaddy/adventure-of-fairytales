package com.aof.mysticalbees;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MBConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue VISIT_RADIUS;
    public static final ForgeConfigSpec.IntValue VISIT_COOLDOWN;
    public static final ForgeConfigSpec.IntValue HOVER_TICKS;
    public static final ForgeConfigSpec.IntValue MARK_EXPIRY;
    public static final ForgeConfigSpec.DoubleValue BLOOM_CHANCE, BLOOM_CHANCE_HONEYBLOOM;
    public static final ForgeConfigSpec.DoubleValue ARMOR_DAMAGE, SWORD_DAMAGE;
    public static final ForgeConfigSpec.IntValue ARMOR_COOLDOWN, WEAPON_COOLDOWN, BELL_COOLDOWN, SHIELD_COOLDOWN;
    public static final ForgeConfigSpec.DoubleValue BOW_BONUS, BELL_PUSH, SHIELD_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue BELL_SHOCK_RADIUS, BELL_SHOCK_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ARMOR_RADIUS, CHAIN_RADIUS, BELL_RADIUS;
    public static final ForgeConfigSpec.DoubleValue TIER12, TIER3, TIER4, TIER5, TIER6;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("bees");
        VISIT_RADIUS = b.comment("How far (blocks) a bee looks for a Mystical Agriculture crop to visit").defineInRange("visitRadius", 6, 2, 12);
        VISIT_COOLDOWN = b.comment("Ticks a bee waits between crop visits (20 ticks = 1 second)").defineInRange("visitCooldownTicks", 600, 40, 12000);
        HOVER_TICKS = b.comment("Ticks a bee hovers over a crop to pollinate it").defineInRange("hoverTicks", 40, 10, 200);
        MARK_EXPIRY = b.comment("Ticks a pollination mark lasts before it fades (24000 = one Minecraft day)").defineInRange("markExpiryTicks", 72000, 1200, 1000000);
        b.pop();
        b.push("harvest");
        BLOOM_CHANCE = b.comment("Chance a vanilla bee's visit to an Inferium crop gives Bloom Pollen at harvest").defineInRange("bloomPollenChance", 0.25, 0, 1);
        BLOOM_CHANCE_HONEYBLOOM = b.comment("Chance a vanilla bee's visit to a Honeybloom crop gives Bloom Pollen").defineInRange("bloomPollenChanceHoneybloom", 0.40, 0, 1);
        TIER12 = b.comment("Chance of +1 essence when the matching bee pollinated a tier 1-2 crop").defineInRange("matchChanceTier1to2", 0.45, 0, 1);
        TIER3 = b.defineInRange("matchChanceTier3", 0.40, 0, 1);
        TIER4 = b.defineInRange("matchChanceTier4", 0.35, 0, 1);
        TIER5 = b.defineInRange("matchChanceTier5", 0.30, 0, 1);
        TIER6 = b.defineInRange("matchChanceTier6", 0.25, 0, 1);
        b.pop();
        b.push("stormforged");
        ARMOR_DAMAGE = b.comment("Damage the full armour set's lightning deals to each nearby hostile").defineInRange("armorLightningDamage", 12.0, 0, 1000);
        ARMOR_RADIUS = b.defineInRange("armorLightningRadius", 5.0, 1, 16);
        ARMOR_COOLDOWN = b.comment("Ticks between armour lightning strikes").defineInRange("armorCooldownTicks", 120, 0, 12000);
        SWORD_DAMAGE = b.comment("Bonus lightning damage from the sword and Stormcharged Arrows, to the target and each chained hostile").defineInRange("chainDamage", 12.0, 0, 1000);
        CHAIN_RADIUS = b.defineInRange("chainRadius", 4.0, 1, 16);
        WEAPON_COOLDOWN = b.comment("Ticks between sword/bow chains (shared)").defineInRange("weaponCooldownTicks", 60, 0, 12000);
        BELL_RADIUS = b.defineInRange("thunderBellRadius", 4.0, 1, 16);
        // (renamed keys so worlds that already have a config file pick up the new defaults)
        BELL_COOLDOWN = b.comment("Ticks between rings (20 ticks = 1 second).").defineInRange("thunderBellCooldownTicks", 160, 0, 12000);
        BELL_PUSH = b.comment("How hard the bell throws mobs back: 1.6 is about 12 blocks.").defineInRange("thunderBellPushStrength", 1.6, 0, 5);
        BOW_BONUS = b.comment("Extra base damage on every arrow the Stormforged Longbow fires (x3 at full draw).").defineInRange("longbowBonusDamage", 8.0, 0, 100);
        SHIELD_DAMAGE = b.comment("Lightning damage when the Stormforged Bulwark blocks a hostile's hit (also chains).").defineInRange("bulwarkLightningDamage", 10.0, 0, 1000);
        SHIELD_COOLDOWN = b.comment("Ticks between Bulwark lightning strikes").defineInRange("bulwarkCooldownTicks", 30, 0, 12000);
        BELL_SHOCK_RADIUS = b.comment("Hostile mobs this close also take a small shock.").defineInRange("thunderBellShockRadius", 3.0, 0, 16);
        BELL_SHOCK_DAMAGE = b.defineInRange("thunderBellShockDamage", 4.0, 0, 100);
        b.pop();
        SPEC = b.build();
    }

    public static double tierChance(int tier) {
        if (tier <= 2) return TIER12.get();
        if (tier == 3) return TIER3.get();
        if (tier == 4) return TIER4.get();
        if (tier == 5) return TIER5.get();
        return TIER6.get();
    }

    private MBConfig() {}
}
