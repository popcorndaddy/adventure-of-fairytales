package com.aof.buddies.courier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Wild Ice and Fire dragons get a name and a title of their own the first time they appear, e.g. "Kharzul the Stormcrusher". */
public final class DragonNames {
    private static final String[] FIRST = {"Kharzul", "Vaelith", "Morgrath", "Syrax", "Draveth", "Ignir", "Ysolde", "Thraxis", "Velkar",
            "Azhrak", "Nythra", "Corvax", "Sarnath", "Ulvarg", "Xerith", "Brannoch", "Zephrae", "Orrak", "Calyx", "Torvald"};
    private static final String[] FIRE = {"the Emberfang", "the Ashmaw", "the Cinderlord", "the Pyreborn", "the Scorcher", "the Flamewing",
            "the Kilnheart", "the Smoulderking", "the Burning Crown", "the Hearthbreaker"};
    private static final String[] ICE = {"the Frostbane", "the Rimeclaw", "the Glacierheart", "the Winterwyrm", "the Hoarfang",
            "the Pale Tide", "the Shiverscale", "the Icebound", "the Snowtyrant", "the Whitemaw"};
    private static final String[] LIGHTNING = {"the Stormcrusher", "the Thunderwing", "the Skysplitter", "the Boltmaw", "the Tempest",
            "the Cloudreaver", "the Sparkfang", "the Galeborn", "the Stormcaller", "the Thunderhoard"};
    // our own types (docs/dragons/build-plan.md)
    private static final String[] DUNE = {"the Sandscourer", "the Dunewalker", "the Sunscorched", "the Dustmaw", "the Duneborn",
            "the Glassmaker", "the Sandstorm", "the Desert Crown", "the Dryheart", "the Mirage"};
    private static final String[] ASTRAL = {"the Starborn", "the Nightwing", "the Moonwatcher", "the Skyfall", "the Comet",
            "the Starmaw", "the Duskcaller", "the Lightbringer", "the Night Crown", "the Wanderer"};
    private static final String[] THORN = {"the Thornback", "the Briarheart", "the Rootbinder", "the Greenwyrm", "the Mosscloak",
            "the Bramblefang", "the Overgrowth", "the Wildmaw", "the Forest Crown", "the Sporebreath"};
    private static final String[] UMBRAL = {"the Shadowmaw", "the Lightless", "the Gloomwing", "the Deepwatcher", "the Hollow",
            "the Duskfang", "the Silent", "the Night Shroud", "the Under Crown", "the Darkling"};

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || e.loadedFromDisk()) return;
        Entity en = e.getEntity();
        if (en.hasCustomName() || (en instanceof TamableAnimal t && t.isTame())) return;
        String id = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(en.getType()));
        String[] titles = switch (id) {
            case "iceandfire:fire_dragon" -> FIRE;
            case "iceandfire:ice_dragon" -> ICE;
            case "iceandfire:lightning_dragon" -> LIGHTNING;
            case "iceandfire:dune_dragon" -> DUNE;
            case "iceandfire:astral_dragon" -> ASTRAL;
            case "iceandfire:thorn_dragon" -> THORN;
            case "iceandfire:umbral_dragon" -> UMBRAL;
            default -> null;
        };
        if (titles == null) return;
        if (en.getPersistentData().getBoolean("aof_named")) return;
        en.getPersistentData().putBoolean("aof_named", true);
        // hatched from an egg near a player: leave it for its owner to name
        if (en instanceof net.minecraft.world.entity.AgeableMob a && a.isBaby()) return;
        RandomSource r = en.level().random;
        int colour = titles == FIRE ? 0xFF7A3D : titles == ICE ? 0x9FD8FF : 0xC9A8FF;
        en.setCustomName(Component.literal(FIRST[r.nextInt(FIRST.length)] + " " + titles[r.nextInt(titles.length)]).withStyle(Style.EMPTY.withColor(colour)));
        en.setCustomNameVisible(false);
    }
}
