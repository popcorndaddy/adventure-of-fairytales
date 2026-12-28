package com.aof.mysticalbees.sets;

import com.aof.mysticalbees.soul.SoulAbilities;
import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Owner, 27 Dec: the five gauges fill from kills alone. Ten kills fill any gauge from empty; a kill in the set's own
 * place gives half as much again, and each dragon-upgraded armour piece of the set adds 15%. Gauges never drain.
 */
public final class SetGauges {
    @SubscribeEvent
    public static void onKill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !StormAbilities.validTarget(e.getEntity())) return;
        for (SetRules.SetId set : SetRules.SetId.values()) {
            if (!wearsOrHolds(p, set)) continue;
            int dragon = SetArmor.dragonPieces(p, set);
            boolean place = inPlace(p, set);
            switch (set) {
                case STORM -> Meters.addCharge(p, MeterRules.killGain(MeterRules.CHARGE_MAX, place, dragon));
                case EMBER -> Meters.addHeat(p, MeterRules.killGain(com.aof.mysticalbees.ember.EmberRules.HEAT_MAX, place, dragon));
                case FROST -> Meters.addFrost(p, MeterRules.killGain(com.aof.mysticalbees.frost.FrostRules.FROST_MAX, place, dragon));
                case VERDANT -> Meters.addBloom(p, MeterRules.killGain(com.aof.mysticalbees.verdant.VerdantRules.BLOOM_MAX, place, dragon));
                case SOUL -> SoulAbilities.gainSouls(p, MeterRules.killGain(MeterRules.SOULS_MAX, place, dragon));
            }
        }
    }

    /** A set weapon of this set in either hand, or any armour piece of it. */
    public static boolean wearsOrHolds(Player p, SetRules.SetId set) {
        for (ItemStack st : new ItemStack[] { p.getMainHandItem(), p.getOffhandItem() })
            if (st.getItem() instanceof SetWeapon w && w.setId() == set) return true;
        return SetArmor.pieces(p, set) > 0;
    }

    /**
     * Each set's own place: rain for Storm, the Nether for Ember, snow for Frost, daylight under open sky for Verdant, night
     * for Soul; and a desert or the night for a set wearing a Dune or Astral Dragon Upgrade.
     */
    public static boolean inPlace(Player p, SetRules.SetId set) {
        Level level = p.level();
        BlockPos at = p.blockPosition();
        // a Dune or Astral Dragon Upgrade on any piece of the set makes a desert or the night its place too
        if (SetArmor.hasDragon(p, set, "dune") && level.getBiome(at).is(net.minecraftforge.common.Tags.Biomes.IS_DESERT)) return true;
        if (SetArmor.hasDragon(p, set, "astral") && level.dimensionType().hasSkyLight() && level.isNight()) return true;
        return switch (set) {
            case STORM -> level.isRainingAt(at.above());
            case EMBER -> level.dimension() == Level.NETHER;
            case FROST -> level.getBiome(at).value().getPrecipitationAt(at) == Biome.Precipitation.SNOW;
            case VERDANT -> level.isDay() && level.canSeeSky(at.above());
            case SOUL -> level.dimensionType().hasSkyLight() && level.isNight();
        };
    }

    private SetGauges() {}
}
