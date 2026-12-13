import com.aof.buddies.mind.Tree;
import com.aof.buddies.mind.storage.*;

import java.util.*;

/** Storage Index core (mind/storage): identity, contents, freshness, access, bounds, persistence. */
public class StorageTest {
    static int pass, fail;
    static void check(String name, boolean ok, Object... detail) {
        if (ok) { pass++; System.out.println("PASS " + name); }
        else { fail++; System.out.println("FAIL " + name + "  " + Arrays.toString(detail)); }
    }

    public static void main(String[] a) {
        String OW = "minecraft:overworld";
        long A = 100, B = 200, C = 300;
        StorageRegistry r = new StorageRegistry(1000);

        // identity: same container keeps its identity; a different block at the same spot is new storage
        StorageRecord a1 = r.observe(OW, A, "minecraft:chest", 10);
        StorageRecord a2 = r.observe(OW, A, "minecraft:chest", 20);
        check("same container, same identity", a1.id().equals(a2.id()), a1.id(), a2.id());
        r.read(a1.id(), Map.of("minecraft:diamond", 5), 20, 27, 20);
        StorageRecord a3 = r.observe(OW, A, "minecraft:barrel", 30);
        check("a replaced container is new storage", !a3.id().equals(a1.id()) && a3.id().generation() > a1.id().generation(), a1.id(), a3.id());
        check("the new one inherits nothing", a3.contents().isEmpty() && r.find("minecraft:diamond").isEmpty(), a3.contents(), r.find("minecraft:diamond"));
        check("the old one is remembered as gone", r.get(a1.id()) != null && r.get(a1.id()).access() == Access.MISSING);
        check("dimensions are separate", !r.observe("minecraft:the_nether", A, "minecraft:barrel", 31).id().equals(a3.id()));

        // contents and the reverse index
        StorageRecord b = r.observe(OW, B, "minecraft:chest", 40);
        r.read(b.id(), Map.of("minecraft:iron_ingot", 64, "minecraft:diamond", 3), 25, 27, 40);
        StorageRecord c = r.observe(OW, C, "minecraft:chest", 40);
        r.read(c.id(), Map.of("minecraft:iron_ingot", 10), 26, 27, 40);
        var iron = r.find("minecraft:iron_ingot");
        check("where is iron: both, most first", iron.size() == 2 && iron.get(0).id().equals(b.id()), iron);
        r.read(b.id(), Map.of("minecraft:diamond", 3), 26, 27, 50);
        check("an emptied chest leaves the lookup", r.find("minecraft:iron_ingot").size() == 1, r.find("minecraft:iron_ingot"));
        check("capacity is known", r.get(b.id()).freeSlots() == 26 && r.get(b.id()).totalSlots() == 27);

        // freshness
        check("just read: fresh", r.get(c.id()).freshness(41) == Freshness.FRESH);
        check("a minute on: aging", r.get(c.id()).freshness(40 + 600) == Freshness.AGING);
        check("long after: stale", r.get(c.id()).freshness(40 + 5000) == Freshness.STALE);
        check("never read: unknown", r.observe(OW, 999, "minecraft:chest", 60).freshness(61) == Freshness.UNKNOWN);

        // unloaded: keeps what it knew, but says it can't check
        r.unloaded(OW, C, 70);
        check("unloaded keeps its contents but isn't verified", r.get(c.id()).access() == Access.UNLOADED
                && r.get(c.id()).contents().containsKey("minecraft:iron_ingot") && !r.find("minecraft:iron_ingot").get(0).verified());
        r.observe(OW, C, "minecraft:chest", 80);
        check("seen again: accessible", r.get(c.id()).access() == Access.OK);

        // removal and bounds
        r.removed(OW, B, 90);
        check("broken storage is gone from lookups", r.find("minecraft:diamond").isEmpty() && r.get(b.id()).access() == Access.MISSING);
        StorageRegistry small = new StorageRegistry(3);
        StorageRecord gone = small.observe(OW, 1, "minecraft:chest", 0); small.removed(OW, 1, 1);
        StorageRecord old = small.observe(OW, 2, "minecraft:chest", 2); small.read(old.id(), Map.of(), 27, 27, 2);
        small.observe(OW, 3, "minecraft:chest", 500); small.observe(OW, 4, "minecraft:chest", 600);
        check("bounded: missing storage goes first", small.size() <= 3 && small.get(gone.id()) == null && small.get(old.id()) != null, small.size());
        small.observe(OW, 5, "minecraft:chest", 9000);
        check("then the stalest", small.size() <= 3 && small.get(old.id()) == null, small.size());

        // nearby, for a survey
        check("records near a spot", r.near(OW, C, 0).stream().anyMatch(x -> x.id().equals(c.id())));

        // persistence
        Tree t = r.save();
        StorageRegistry back = StorageRegistry.load(t, 1000);
        check("survives a save and reload", back.size() == r.size() && back.find("minecraft:iron_ingot").size() == r.find("minecraft:iron_ingot").size()
                && back.get(c.id()) != null && back.get(c.id()).freeSlots() == 26, back.size(), r.size());
        StorageRecord fresh = back.observe(OW, 777, "minecraft:chest", 9100);
        check("and keeps issuing new identities", fresh.id().generation() > a3.id().generation());

        // transfers: checked after the fact; anything that doesn't add up is a failure on record
        TransferLog log = new TransferLog(4);
        var ok = log.record(100, "leafy-1", 1L, 2L, "minecraft:torch", 32, 32, 32);
        check("a transfer that adds up is OK", ok.ok(), ok);
        var lost = log.record(110, "leafy-1", 1L, 2L, "minecraft:torch", 32, 32, 30);
        check("one where items went missing is a failure", !lost.ok() && lost.why().contains("2"), lost);
        var dup = log.record(120, "leafy-2", 2L, 3L, "minecraft:stone", 10, 10, 12);
        check("one where items appeared is a failure", !dup.ok(), dup);
        for (int i = 0; i < 5; i++) log.record(200 + i, "leafy-1", 1L, 2L, "minecraft:dirt", 1, 1, 1);
        check("the log is bounded, newest kept", log.recent().size() == 4 && log.recent().get(0).time() == 204, log.recent());
        check("failures are kept apart so they aren't pushed out", log.failures().size() == 2, log.failures());

        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
