package com.aof.buddies.courier;

import com.aof.buddies.BuddiesMod;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Kill a dragon or a great boss near a village and, a minute later, Bramble brings a letter from that village:
 * thanks from one of its people, and word of something worth exploring nearby, with a map to it.
 */
public final class VillageLetters {
    private static final int VILLAGE_RANGE = 160, WITNESS_RANGE = 96, DELAY = 20 * 60;

    /** The pack's big bosses (the story route and the other great fights). Anything else needs 300+ max health. */
    private static final Set<String> BOSSES = Set.of(
            "mowziesmobs:ferrous_wroughtnaut", "mowziesmobs:frostmaw", "mowziesmobs:umvuthi",
            "born_in_chaos_v1:sir_pumpkinhead", "born_in_chaos_v1:sir_pumpkinhead_without_horse", "born_in_chaos_v1:lord_pumpkinhead",
            "irons_spellbooks:dead_king", "aquamirae:captain_cornelia", "aquamirae:maze_mother", "twilightforest:lich",
            "bosses_of_mass_destruction:lich", "bosses_of_mass_destruction:void_blossom", "bosses_of_mass_destruction:gauntlet",
            "bosses_of_mass_destruction:obsidilith", "block_factorys_bosses:sandworm", "block_factorys_bosses:underworld_knight",
            "block_factorys_bosses:kraken", "cataclysm:ancient_remnant", "cataclysm:the_leviathan", "cataclysm:netherite_monstrosity",
            "cataclysm:the_harbinger", "cataclysm:ignis", "cataclysm:ender_guardian", "cataclysm:maledictus",
            "soulsweapons:moonknight", "soulsweapons:frost_giant", "soulsweapons:draugr_boss", "soulsweapons:chaos_monarch",
            "soulsweapons:accursed_lord_boss", "twilightforest:naga", "twilightforest:minoshroom", "twilightforest:hydra",
            "twilightforest:alpha_yeti", "twilightforest:snow_queen", "iceandfire:cyclops", "iceandfire:hydra",
            "iceandfire:sea_serpent", "minecraft:wither", "minecraft:warden", "aof_buddies:gate_knight", "gatekeeper:gatekeeper");

    static final java.util.Set<String> DRAGONS = java.util.Set.of("iceandfire:fire_dragon", "iceandfire:ice_dragon", "iceandfire:lightning_dragon",
            "iceandfire:dune_dragon", "iceandfire:astral_dragon", "iceandfire:thorn_dragon", "iceandfire:umbral_dragon");   // and our own types
    static boolean isDragon(String id) { return DRAGONS.contains(id); }

    public static boolean counts(LivingEntity e) {
        if (e instanceof net.minecraft.world.entity.player.Player) return false;
        if (e instanceof TamableAnimal t && t.isTame()) return false;
        String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()));
        if (isDragon(id)) return e.getMaxHealth() >= 100;
        return BOSSES.contains(id) || e.getMaxHealth() >= 300;
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || level != level.getServer().overworld() || !counts(dead)) return;
        PoiManager poi = level.getPoiManager();
        Optional<BlockPos> bell = poi.findClosest(h -> h.is(PoiTypes.MEETING), dead.blockPosition(), VILLAGE_RANGE, PoiManager.Occupancy.ANY);
        if (bell.isEmpty()) return;
        List<ServerPlayer> heroes = level.getEntitiesOfClass(ServerPlayer.class, dead.getBoundingBox().inflate(WITNESS_RANGE), p -> !p.isSpectator());
        if (heroes.isEmpty()) return;
        String village = Names.get(level).nameFor(level, bell.get());
        String beast = dead.hasCustomName() ? dead.getCustomName().getString() : "the " + dead.getType().getDescription().getString();
        Lead lead = findLead(level, bell.get());
        long now = level.getGameTime();
        for (ServerPlayer p : heroes) {
            RandomSource r = RandomSource.create(now ^ p.getUUID().getMostSignificantBits());
            Errands.Errand er = new Errands.Errand().due(now + DELAY)
                    .give(letter(r, village, beast, p.getGameProfile().getName(), bell.get(), lead))
                    .say(Errands.bramble("A letter from " + village + ". They're very grateful."));
            if (lead != null) er.give(map(level, lead));
            ItemStack gift = gift(r);
            if (!gift.isEmpty()) er.give(gift);
            Errands.queue(p, er);
        }
        BuddiesMod.LOG.info("{} fell near {}; {} letter(s) on the way{}", beast, village, heroes.size(), lead == null ? "" : ", with a map to " + lead.name);
    }

    // ---------------------------------------------------------------- a place worth exploring

    record Lead(BlockPos pos, String name) {}

    private static final String[] WORTH = {"tower", "dungeon", "ruin", "temple", "fort", "castle", "keep", "crypt", "tomb", "mansion",
            "monument", "pyramid", "outpost", "shipwreck", "lair", "catacomb", "sanctum", "citadel", "abbey", "mine", "camp", "hideout", "shrine", "hut"};

    private static Lead findLead(ServerLevel level, BlockPos from) {
        try {
            var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            List<Holder<Structure>> pool = new ArrayList<>();
            for (ResourceKey<Structure> k : reg.registryKeySet()) {
                String path = k.location().getPath();
                if (path.contains("village") || path.contains("city") || path.contains("stronghold")) continue;
                for (String w : WORTH) if (path.contains(w)) { reg.getHolder(k).ifPresent(pool::add); break; }
            }
            if (pool.isEmpty()) return null;
            java.util.Collections.shuffle(pool, new java.util.Random(level.getGameTime()));
            HolderSet<Structure> some = HolderSet.direct(pool.subList(0, Math.min(10, pool.size())));
            Pair<BlockPos, Holder<Structure>> hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, some, from, 40, true);
            if (hit == null) return null;
            ResourceLocation id = hit.getSecond().unwrapKey().map(ResourceKey::location).orElse(new ResourceLocation("unknown"));
            return new Lead(hit.getFirst(), pretty(id.getPath()));
        } catch (Throwable t) {
            BuddiesMod.LOG.warn("Couldn't look for a structure near a village: {}", t.toString());
            return null;
        }
    }

    static String pretty(String path) {
        String last = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : path;
        StringBuilder b = new StringBuilder();
        for (String w : last.split("[_\\-]+")) {
            if (w.isEmpty() || w.matches("\\d+")) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return b.length() == 0 ? "Ruin" : b.toString();
    }

    private static ItemStack map(ServerLevel level, Lead lead) {
        ItemStack m = MapItem.create(level, lead.pos.getX(), lead.pos.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, m);
        MapItemSavedData.addTargetDecoration(m, lead.pos, "+", MapDecoration.Type.RED_X);
        m.setHoverName(Component.literal("Map to the " + lead.name));
        return m;
    }

    private static ItemStack gift(RandomSource r) {
        float f = r.nextFloat();
        if (f < 0.35f) return new ItemStack(Items.EMERALD, 4 + r.nextInt(7));
        if (f < 0.50f) return new ItemStack(Items.GOLDEN_CARROT, 4 + r.nextInt(5));
        if (f < 0.62f) return new ItemStack(Items.BREAD, 8);
        if (f < 0.70f) return new ItemStack(Items.CAKE);
        return ItemStack.EMPTY;
    }

    // ---------------------------------------------------------------- the letter

    private static String dir(BlockPos from, BlockPos to) {
        double a = Math.toDegrees(Math.atan2(to.getZ() - from.getZ(), to.getX() - from.getX()));   // 0 = east, 90 = south
        String[] d = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return d[(int) Math.floorMod(Math.round(a / 45.0), 8)];
    }

    private static String pick(RandomSource r, String... s) { return s[r.nextInt(s.length)]; }

    static ItemStack letter(RandomSource r, String village, String beast, String hero, BlockPos bell, Lead lead) {
        String first = pick(r, "Marta", "Osric", "Hedda", "Tobin", "Wenna", "Aldous", "Pell", "Isolde", "Garrick", "Nell", "Bertram", "Rowan");
        int voice = r.nextInt(5);
        String author, open, body, close;
        switch (voice) {
            case 0 -> {
                author = "Elder " + first + " of " + village;
                open = pick(r, "To the one who stood for us,", "To our defender,", "To " + hero + ", with the thanks of " + village + ",");
                body = pick(r,
                        "I have lived in " + village + " for sixty winters, and I have never seen the bell rung so long or so loud as the night " + beast + " came. And I have never heard it rung so gladly as when it fell.",
                        "When " + beast + " came down on us we barred the doors and waited for the end. It did not come. You came instead. There is no way to repay that, so I will not insult you by trying.",
                        "The council met this morning. It was the shortest meeting in living memory. We agreed, every one of us, that " + village + " owes you a debt, and that we would write and say so.");
                close = pick(r, "Our doors are yours.", "Come and eat with us. Any night.", "You will always have a bed here.");
            }
            case 1 -> {
                author = first + " the Smith, " + village;
                open = pick(r, "Friend,", "Traveller,", hero + ",");
                body = pick(r,
                        "I'm no hand with words. I'm better with iron. But I saw what you did to " + beast + " from my forge door, and I've been thinking on it all day, and I wanted you to know.",
                        "Half my stock was melted when " + beast + " came through. I don't care. I can make more stock. I can't make more neighbours, and thanks to you I don't have to.",
                        "Bring me your blade some time and I'll put an edge on it for nothing. It's the least I can do. Maybe not even that.");
                close = pick(r, "Keep your guard up.", "Mind your edges.", "The forge is always warm.");
            }
            case 2 -> {
                author = pick(r, "Pip", "Tilly", "Wren", "Ned", "Maisie") + ", age " + (6 + r.nextInt(5));
                open = "Dear hero,";
                body = pick(r,
                        "My mum says I'm not allowed to say the word for what " + beast + " was but it was VERY BIG and you won. I watched from under the table. You were the best one.",
                        "I drew you a picture but Bramble said it was too big for his bag so I am writing it instead. In the picture you are hitting " + beast + " and it is crying.",
                        "When I grow up I am going to fight monsters like you. Mum says first I have to finish my porridge.");
                close = "Love from " + village + ". PS please come back";
            }
            case 3 -> {
                author = first + ", keeper of the " + pick(r, "Gilded Goose", "Laughing Pike", "Bell and Barrel", "Crooked Lantern") + ", " + village;
                open = pick(r, "Good friend,", "Dear patron,", hero + ",");
                body = pick(r,
                        "There's a round waiting for you at the inn whenever you come by, and another after that. The whole common room drank your health last night. Some of them twice.",
                        "Business has been dead since " + beast + " started circling. Last night the inn was full again. That's your doing. I won't forget it.",
                        "The bard's already making a song about how you killed " + beast + ". It's terrible. You'll love it.");
                close = pick(r, "First drink's on the house. So's the second.", "There's always a seat by the fire for you.");
            }
            default -> {
                author = "Brother " + first + ", " + village + " chapel";
                open = pick(r, "Blessings on you,", "To the hand that saved us,", hero + ", peace be with you,");
                body = pick(r,
                        "We lit every candle in the chapel the night " + beast + " fell, one for every soul still breathing in " + village + ". It took a long time. That is a very good thing.",
                        "I have prayed a great deal this season, mostly for an end to the terror of " + beast + ". I confess I did not expect the answer to arrive carrying a sword.",
                        "The old books say there was a Crown once that kept such creatures sleeping. Perhaps it is broken. But it seems the world still sends us people like you.");
                close = pick(r, "Go with light.", "You are remembered in our prayers.");
            }
        }
        String rumour;
        if (lead != null) {
            int x = lead.pos.getX(), z = lead.pos.getZ();
            rumour = pick(r,
                    "One more thing. The shepherds keep talking about a " + lead.name.toLowerCase() + " out to the " + dir(bell, lead.pos) + ", around " + x + ", " + z + ". Nobody's been brave enough to look inside. I suspect you might be. I've had a map drawn.",
                    "Old Ben swears there's a " + lead.name.toLowerCase() + " " + dir(bell, lead.pos) + " of here, near " + x + ", " + z + ". He's not always right, but he's right more than he's wrong. The map's in with this letter.",
                    "If you're looking for more trouble, and I suspect you are, there's a " + lead.name.toLowerCase() + " to the " + dir(bell, lead.pos) + ", about " + x + ", " + z + ". I've marked it on the map.");
        } else rumour = "";
        List<String> pages = new ArrayList<>();
        pages.add(open + "\n\n" + body);
        if (!rumour.isEmpty()) pages.add(rumour);
        pages.add(close + "\n\n" + author);

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", "From " + village);
        tag.putString("author", author.length() > 30 ? village : author);
        tag.putInt("generation", 0);
        tag.putBoolean("resolved", true);
        ListTag list = new ListTag();
        for (String pg : pages) list.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(pg))));
        tag.put("pages", list);
        return book;
    }

    // ---------------------------------------------------------------- village names, kept with the world

    static final class Names extends SavedData {
        private final Map<Long, String> names = new HashMap<>();

        static Names get(ServerLevel l) {
            return l.getDataStorage().computeIfAbsent(Names::load, Names::new, "aof_buddies_village_names");
        }

        static Names load(CompoundTag t) {
            Names n = new Names();
            CompoundTag m = t.getCompound("names");
            for (String k : m.getAllKeys()) n.names.put(Long.parseLong(k), m.getString(k));
            return n;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            CompoundTag m = new CompoundTag();
            names.forEach((k, v) -> m.putString(Long.toString(k), v));
            t.put("names", m);
            return t;
        }

        private static final String[] A = {"Ash", "Bram", "Cold", "Elder", "Fen", "Hollow", "Marsh", "Oak", "Rook", "Stone", "Thorn", "Willow",
                "Wick", "Bright", "Red", "Gold", "Mill", "Kings", "Raven", "Hearth", "Amber", "Bell", "Briar", "Copper", "Dun", "Har", "Lark", "Moss"};
        private static final String[] B = {"ford", "bury", "wick", "mere", "ton", "holm", "stead", "brook", "dale", "field", "by", "cross",
                "haven", "moor", "well", "gate", "hollow", "combe"};

        String nameFor(ServerLevel l, BlockPos bell) {
            // one name per village: any bell already named within 96 blocks shares it
            for (Map.Entry<Long, String> e : names.entrySet())
                if (BlockPos.of(e.getKey()).closerThan(bell, 96)) return e.getValue();
            RandomSource r = RandomSource.create(l.getSeed() ^ bell.asLong());
            String n = A[r.nextInt(A.length)] + B[r.nextInt(B.length)];
            names.put(bell.asLong(), n);
            setDirty();
            return n;
        }
    }

    public VillageLetters() {}
}
