package com.aof.buddies.book;

import com.aof.buddies.mind.FieldGuideWriter;
import com.aof.buddies.mind.FieldGuideWriter.Knowledge;
import com.aof.buddies.mind.Mind;
import com.aof.buddies.mind.SpeciesProfile;
import com.aof.buddies.mind.Trait;
import com.aof.buddies.mind.mc.MindHost;
import com.aof.buddies.mind.mc.MindSpecies;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.entity.EntityTypeTest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Everything one reader's book shows, written on the server (where the minds and the reader's knowledge live) and
 * sent whole when the book is opened. Pages are already worded by FieldGuideWriter; the client only lays them out.
 */
public record BookContents(List<SpeciesEntry> species, List<CompanionEntry> companions) {

    /** level is a Knowledge ordinal; an unknown species is sent without its page so the book can't give it away. */
    public record SpeciesEntry(String id, String entity, boolean boss, int level, FieldGuideWriter.Page page) {}

    /** One temperament scale: the book's words for each end, the species' usual range, this one's value (all 0..1). */
    public record Scale(String low, String high, float min, float max, float value) {}

    /** netId is the entity's network id when it's loaded near the reader (the screen draws the real one), else -1. */
    public record CompanionEntry(UUID uuid, int netId, String entity, String kind, boolean here, boolean lost,
                                 FieldGuideWriter.Page page, List<Scale> scales) {}

    private static final FieldGuideWriter.Page HIDDEN = new FieldGuideWriter.Page("???", "", List.of(), List.of());

    public static BookContents build(ServerPlayer p) {
        List<SpeciesEntry> species = new ArrayList<>();
        for (SpeciesProfile sp : MindSpecies.REGISTRY.all()) {
            Knowledge k = CreatureKnowledge.get(p, sp.id);
            boolean boss = "boss".equalsIgnoreCase(sp.family) || sp.modules.contains("boss");
            species.add(new SpeciesEntry(sp.id, sp.entity, boss, k.ordinal(), k == Knowledge.UNKNOWN ? HIDDEN : FieldGuideWriter.species(sp, k)));
        }

        // companions near enough to be loaded get a fresh page (and it's kept); the rest show their last one
        List<CompanionEntry> companions = new ArrayList<>();
        Set<UUID> fresh = new HashSet<>();
        long now = p.level().getGameTime();
        for (Mob mob : p.serverLevel().getEntities(EntityTypeTest.forClass(Mob.class), m -> m.isAlive() && KnowledgeTracker.owns(p, m))) {
            Mind m = MindHost.of(mob);
            if (m == null) continue;
            String name = mob.hasCustomName() ? mob.getCustomName().getString() : m.species.name;
            List<Scale> scales = new ArrayList<>();
            for (Trait t : Trait.values()) {
                if (!m.species.traits.containsKey(t)) continue;
                String[] w = FieldGuideWriter.words(t);
                double[] r = m.species.range(t);
                scales.add(new Scale(w[0], w[1], (float) r[0], (float) r[1], (float) m.trait(t)));
            }
            CompanionEntry c = new CompanionEntry(mob.getUUID(), mob.getId(), m.species.entity, m.species.name, true, false,
                    FieldGuideWriter.individual(m, name, now), scales);
            CreatureKnowledge.remember(p, c);
            companions.add(c);
            fresh.add(mob.getUUID());
        }
        for (CompanionEntry c : CreatureKnowledge.remembered(p))
            if (!fresh.contains(c.uuid())) companions.add(c);
        return new BookContents(species, companions);
    }

    // ---------------------------------------------------------------- wire format

    void write(FriendlyByteBuf b) {
        b.writeCollection(species, (bb, s) -> {
            bb.writeUtf(s.id()); bb.writeUtf(s.entity()); bb.writeBoolean(s.boss()); bb.writeVarInt(s.level());
            writePage(bb, s.page());
        });
        b.writeCollection(companions, (bb, c) -> {
            bb.writeUUID(c.uuid()); bb.writeVarInt(c.netId()); bb.writeUtf(c.entity()); bb.writeUtf(c.kind());
            bb.writeBoolean(c.here()); bb.writeBoolean(c.lost());
            writePage(bb, c.page());
            bb.writeCollection(c.scales(), (b3, s) -> {
                b3.writeUtf(s.low()); b3.writeUtf(s.high()); b3.writeFloat(s.min()); b3.writeFloat(s.max()); b3.writeFloat(s.value());
            });
        });
    }

    static BookContents read(FriendlyByteBuf b) {
        List<SpeciesEntry> species = b.readList(bb -> new SpeciesEntry(bb.readUtf(), bb.readUtf(), bb.readBoolean(), bb.readVarInt(), readPage(bb)));
        List<CompanionEntry> companions = b.readList(bb -> new CompanionEntry(bb.readUUID(), bb.readVarInt(), bb.readUtf(), bb.readUtf(),
                bb.readBoolean(), bb.readBoolean(), readPage(bb),
                bb.readList(b3 -> new Scale(b3.readUtf(), b3.readUtf(), b3.readFloat(), b3.readFloat(), b3.readFloat()))));
        return new BookContents(species, companions);
    }

    private static void writePage(FriendlyByteBuf b, FieldGuideWriter.Page pg) {
        b.writeUtf(pg.title()); b.writeUtf(pg.subtitle());
        b.writeCollection(pg.paragraphs(), FriendlyByteBuf::writeUtf);
        b.writeCollection(pg.facts(), (bb, f) -> { bb.writeUtf(f[0]); bb.writeUtf(f[1]); });
    }

    private static FieldGuideWriter.Page readPage(FriendlyByteBuf b) {
        String title = b.readUtf(), subtitle = b.readUtf();
        List<String> paras = b.readList(FriendlyByteBuf::readUtf);
        List<String[]> facts = b.readList(bb -> new String[]{bb.readUtf(), bb.readUtf()});
        return new FieldGuideWriter.Page(title, subtitle, paras, facts);
    }
}
