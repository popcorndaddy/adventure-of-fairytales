package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.iceandfire.entity.DragonType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * One of our dragon types and everything that goes with it, the way Ice and Fire sets up each of its own: colours,
 * the Ice and Fire body it is built on, how its eggs hatch, what its weapons do. Registration loops over {@link #ALL}.
 * This class must stay free of our registrations: Ice and Fire can reach it (through the type-number mixins) while
 * its own registries are still being built, before our mod has started (owner's crash, 27 Dec, with Spartan Fire).
 * Number codes start at 10 so they never meet Ice and Fire's 0 (fire), 1 (ice) and 2 (lightning).
 */
public final class DragonKind {
    public enum Body { FIRE, ICE, LIGHTNING;
        public int iafInt() { return ordinal() == 0 ? 0 : ordinal() == 1 ? 1 : 2; }
        public String folder() { return name().toLowerCase() + "dragon"; } }

    public final String id;                  // "dune": item names, recipe dragon_type, lang
    public final int code;                   // 10+: the forge, skull and lure number
    public final DragonType type;
    public final Body body;
    public final List<String> colours;       // everyday colours, egg and scale names ("sandstone" -> dragonegg_sandstone)
    public final int chatColour;             // the tooltip colour, like Ice and Fire's "Red" line on scales
    public final int eggColour1, eggColour2; // spawn egg

    private DragonKind(String id, int code, DragonType type, Body body, List<String> colours, int chat, int egg1, int egg2) {
        this.id = id; this.code = code; this.type = type; this.body = body; this.colours = colours;
        this.chatColour = chat; this.eggColour1 = egg1; this.eggColour2 = egg2;
    }

    public static final DragonKind DUNE = new DragonKind("dune", 10, new DragonType("dune"), Body.FIRE,
            List.of("sandstone", "red_sand", "saffron", "ashen"), 0xD8B070, 0xD8C08A, 0x8E6A3A);
    public static final DragonKind ASTRAL = new DragonKind("astral", 11, new DragonType("astral"), Body.LIGHTNING,
            List.of("midnight", "dusk", "nebula", "moonlit"), 0x9AA8FF, 0x0E1A4E, 0xE8E0C0);
    public static final DragonKind THORN = new DragonKind("thorn", 12, new DragonType("thorn"), Body.ICE,
            List.of("moss", "fern", "bark", "lichen"), 0x7CC04A, 0x3E6B26, 0x8A6A3E);
    public static final DragonKind UMBRAL = new DragonKind("umbral", 13, new DragonType("umbral"), Body.ICE,
            List.of("void", "slate", "abyss", "gloam"), 0x8C84A8, 0x101014, 0x5A4E78);
    public static final List<DragonKind> ALL = List.of(DUNE, ASTRAL, THORN, UMBRAL);

    public String folder() { return id + "dragon"; }
    /** Ice and Fire's variant name for colour n ("sandstone_"): its texture files are <variant><stage>.png. */
    public String variant(int n) { return colours.get(Math.floorMod(n, colours.size())) + "_"; }
    public static DragonKind byCode(int code) { for (DragonKind k : ALL) if (k.code == code) return k; return null; }
    public static DragonKind byType(DragonType t) { for (DragonKind k : ALL) if (k.type == t) return k; return null; }
    public static DragonKind byId(String id) { for (DragonKind k : ALL) if (k.id.equals(id)) return k; return null; }

    /** The dragonsteel and bone sword hit effects, matching how Ice and Fire's fire, ice and lightning weapons work. */
    public void weaponHit(LivingEntity target, LivingEntity attacker, boolean dragonsteel) {
        DragonWeapons.hit(this, target, attacker, dragonsteel);
    }
}
