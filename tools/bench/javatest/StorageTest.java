import com.aof.buddies.mind.Tree;
import com.aof.buddies.mind.storage.*;

import java.util.*;
import java.util.UUID;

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

        // reservations (spec 14-15): tasks, sources, destinations; expiry, hand-over, recovery
        UUID L1 = new UUID(1, 1), L2 = new UUID(2, 2);
        Reservations res = new Reservations();
        check("a task goes to the first who asks", res.task("sort:" + B, L1, 0, 200));
        check("a second Leafy is refused it", !res.task("sort:" + B, L2, 10, 200));
        check("its holder can renew it", res.task("sort:" + B, L1, 100, 200) && res.holder("sort:" + B, 150).equals(L1));
        check("it expires if not renewed, and then is free", res.holder("sort:" + B, 400) == null && res.task("sort:" + B, L2, 400, 200));
        check("a task can be handed over", res.handOver("sort:" + B, L2, L1, 410) && res.holder("sort:" + B, 420).equals(L1));
        Reservations back2 = Reservations.load(res.save());
        check("reservations survive a save, with their holder and expiry", L1.equals(back2.holder("sort:" + B, 420)) && back2.holder("sort:" + B, 700) == null);
        res.source(C, "minecraft:iron_ingot", L1, 30, 500, 200);
        check("items reserved by another aren't available to fetch", res.available(C, "minecraft:iron_ingot", 50, L2, 510) == 20
                && res.available(C, "minecraft:iron_ingot", 50, L1, 510) == 50);
        res.slots(B, L1, 3, 500, 200);
        check("slots promised to another aren't free", res.free(B, 5, L2, 510) == 2 && res.free(B, 5, L1, 510) == 5);
        res.releaseAll(L1);
        check("releasing everything a Leafy held frees it", res.available(C, "minecraft:iron_ingot", 50, L2, 520) == 50 && res.free(B, 5, L2, 520) == 5);

        // transfers in progress: closed when they arrive, logged as interrupted when they never do
        TransferLog tl = new TransferLog(8);
        long id = tl.open(600, "leafy-1", C, "minecraft:iron_ingot", 30);
        check("an open transfer is listed", tl.open().size() == 1);
        tl.close(id, B, 30, 700);
        check("closing it records the delivery", tl.open().isEmpty() && tl.recent().get(0).ok() && tl.recent().get(0).arrived() == 30);
        tl.open(800, "leafy-2", C, "minecraft:stone", 10);
        var lostOnes = tl.expireOpen(800 + TransferLog.OPEN_FOR + 1);
        check("one that never arrives is logged as interrupted", lostOnes.size() == 1 && tl.failures().get(0).why().contains("interrupted"), tl.failures());

        // background reconciliation picks a few of the stalest records, never fresh ones, never ones known to be gone
        StorageRegistry bg = new StorageRegistry(100);
        long n1 = 1L << 40, n2 = 2L << 40, n3 = 3L << 40, n4 = 4L << 40;
        var s1 = bg.observe("minecraft:overworld", n1, "minecraft:chest", 0);
        var s2 = bg.observe("minecraft:overworld", n2, "minecraft:chest", 0);
        var s3 = bg.observe("minecraft:overworld", n3, "minecraft:chest", 0);
        bg.observe("minecraft:overworld", n4, "minecraft:chest", 0);
        bg.read(s1.id(), Map.of(), 27, 27, 100);
        bg.read(s2.id(), Map.of(), 27, 27, 2000);
        bg.read(s3.id(), Map.of(), 27, 27, 2950);
        bg.removed("minecraft:overworld", n4, 2960);
        var due = bg.stalest("minecraft:overworld", 3000, 2);
        check("reconciliation takes the stalest first, a bounded few", due.size() == 2 && due.get(0).id().equals(s1.id()) && due.get(1).id().equals(s2.id()), due);
        check("it skips fresh records and ones known to be gone", bg.stalest("minecraft:overworld", 3000, 10).size() == 2, bg.stalest("minecraft:overworld", 3000, 10));
        bg.unloaded("minecraft:overworld", n1, 2990);
        var next = bg.stalest("minecraft:overworld", 3000, 1);
        check("storage in an unloaded chunk doesn't hold up the others", next.size() == 1 && next.get(0).id().equals(s2.id()), next);
        check("it keeps to one dimension", bg.stalest("minecraft:the_nether", 3000, 10).isEmpty());

        // storerooms: drawn by hand as joined boxes, shared by everyone; chests are marked one by one
        Storerooms sr = new Storerooms();
        int r1 = sr.addBox(0, 60, 0, 9, 63, 7, null);
        check("a first box makes Storeroom 1", r1 > 0 && sr.room(r1).name().equals("Storeroom 1"), sr.rooms());
        check("a spot inside the box is in that room", Integer.valueOf(r1).equals(sr.roomAt(5, 61, 3)));
        check("a spot just outside isn't", sr.roomAt(10, 61, 3) == null && sr.roomAt(5, 64, 3) == null);
        int stairs = sr.addBox(10, 60, 2, 13, 66, 3, null);
        check("a box drawn against a room joins it (the room plus its stairwell)", stairs == r1 && sr.room(r1).boxes().size() == 2
                && Integer.valueOf(r1).equals(sr.roomAt(12, 65, 2)), sr.rooms());
        int r2 = sr.addBox(15, 60, 0, 20, 63, 5, null);
        check("a box one block away (a wall between) is a new room", r2 != r1 && sr.room(r2).name().equals("Storeroom 2"), sr.rooms());
        check("a box can't overlap another room, so rooms never spill into each other", sr.addBox(19, 60, 0, 25, 63, 5, r1) == -1
                && sr.room(r1).boxes().size() == 2, sr.rooms());
        check("a box can be added to a chosen room", sr.addBox(30, 60, 0, 32, 62, 2, r2) == r2 && Integer.valueOf(r2).equals(sr.roomAt(31, 61, 1)));
        check("an oversized box is refused", sr.addBox(0, 0, 0, Storerooms.MAX_SIDE, 5, 5, null) == -1);
        sr.rename(r2, "Kitchen");
        check("a room can be renamed", sr.room(r2).name().equals("Kitchen"));
        check("a misclicked box can be removed", sr.removeBox(r2, 1) && sr.roomAt(31, 61, 1) == null);
        sr.merge(r2, r1);
        check("two rooms can be merged", sr.room(r2) == null && Integer.valueOf(r1).equals(sr.roomAt(17, 61, 2)), sr.rooms());
        check("removing a room's last box removes the room", sr.removeBox(r1, 0) && sr.removeBox(r1, 0) && sr.removeBox(r1, 0) && sr.room(r1) == null, sr.rooms());
        int r3 = sr.addBox(0, 60, 0, 3, 62, 3, null);
        check("numbers aren't reused confusingly: the next room is Storeroom 3", sr.room(r3).name().equals("Storeroom 3"), sr.rooms());
        long cp = (1L << 40) | 5;
        check("marking a chest", sr.toggleMark(cp) && sr.isMarked(cp));
        check("marking it again unmarks it", !sr.toggleMark(cp) && !sr.isMarked(cp));
        sr.toggleMark(cp);
        Storerooms back3 = Storerooms.load(sr.save());
        check("rooms and marks are saved with the world", back3.isMarked(cp) && back3.room(r3) != null && back3.room(r3).name().equals("Storeroom 3")
                && Integer.valueOf(r3).equals(back3.roomAt(1, 61, 1)) && back3.addBox(50, 60, 50, 52, 62, 52, null) != r3
                && back3.room(back3.roomAt(51, 61, 51)).name().equals("Storeroom 4"), back3.rooms());
        sr.unmark(cp);
        check("a broken chest is unmarked", !sr.isMarked(cp));

        // a room's outline: one shape, only its outer edges, no seams where boxes join
        var one = Storerooms.outline(List.of(new Storerooms.Box(0, 0, 0, 3, 2, 4)));
        check("one box: its 12 edges", one.size() == 12, one.size(), one);
        var tall = Storerooms.outline(List.of(new Storerooms.Box(0, 0, 0, 3, 2, 4), new Storerooms.Box(0, 3, 0, 3, 5, 4)));
        check("two boxes stacked into one block shape: still 12 edges, no seam", tall.size() == 12, tall.size(), tall);
        var ell = Storerooms.outline(List.of(new Storerooms.Box(0, 0, 0, 9, 3, 4), new Storerooms.Box(0, 0, 5, 3, 3, 9)));
        check("an L-shaped room: its 18 outer edges, no seam between the boxes", ell.size() == 18, ell.size(), ell);
        boolean seam = false;
        for (int[] e : ell) if (e[2] == 5 && e[5] == 5 && e[0] != e[3] && e[0] == 4 - 4 && e[3] == 4) seam = true;   // the joint along z=5 inside the L
        check("the joint where the boxes meet isn't drawn", !seam, ell);

        // the ledger's data (owner approved 13 Dec): purposes, overflow, chest names, networks
        Storerooms lg = new Storerooms();
        int mine = lg.addBox(0, 60, 0, 9, 63, 7, null), kitchen = lg.addBox(20, 60, 0, 25, 63, 5, null), far = lg.addBox(200, 60, 0, 205, 63, 5, null);
        lg.setPurpose(mine, Storerooms.Purpose.category("building"));
        check("a room can be given a purpose", lg.room(mine).purpose().equals(Storerooms.Purpose.category("building")) && lg.room(kitchen).purpose() == null);
        long c1 = (5L << 38) | (61L & 0xFFF) | (3L << 12);
        lg.setOverflow(mine, c1);
        check("a room can have an overflow chest", Long.valueOf(c1).equals(lg.room(mine).overflow()));
        check("a chest gets a numbered name the first time it's listed, and keeps it", lg.chestName(c1).equals("Chest 1") && lg.chestName(c1 + 1).equals("Chest 2") && lg.chestName(c1).equals("Chest 1"));
        lg.nameChest(c1, "Copper chest");
        check("a chest can be renamed", lg.chestName(c1).equals("Copper chest"));
        lg.setChestPurpose(c1, Storerooms.Purpose.shape("minecraft:logs"));
        check("a chest can be for things of one shape", Storerooms.Purpose.shape("minecraft:logs").equals(lg.chestPurpose(c1)));
        check("a purpose reads plainly", Storerooms.Purpose.shape("minecraft:logs").describe().equals("Logs") && Storerooms.Purpose.category("building").describe().equals("Building")
                && Storerooms.Purpose.item("minecraft:iron_bars").describe().equals("Iron bars"), Storerooms.Purpose.shape("minecraft:logs").describe());
        check("rooms near each other join one network on their own", lg.room(mine).network() != null && lg.room(mine).network().equals(lg.room(kitchen).network()) && lg.room(far).network() == null,
                lg.room(mine).network(), lg.room(kitchen).network(), lg.room(far).network());
        lg.renameNetwork(lg.room(mine).network(), "Adventure gear");
        check("a network can be renamed", "Adventure gear".equals(lg.room(kitchen).network()));
        lg.setNetwork(far, "Adventure gear");
        check("a room can be put in a network by hand", "Adventure gear".equals(lg.room(far).network()) && lg.networkRooms("Adventure gear").size() == 3);
        lg.setNetwork(kitchen, null);
        check("and taken out of it", lg.room(kitchen).network() == null && lg.networkRooms("Adventure gear").size() == 2);
        lg.toggleMark(c1);
        Storerooms lg2 = Storerooms.load(lg.save());
        check("all of it is saved", Storerooms.Purpose.category("building").equals(lg2.room(mine).purpose()) && Long.valueOf(c1).equals(lg2.room(mine).overflow())
                && lg2.chestName(c1).equals("Copper chest") && Storerooms.Purpose.shape("minecraft:logs").equals(lg2.chestPurpose(c1))
                && "Adventure gear".equals(lg2.room(far).network()) && lg2.chestName(c1 + 2).equals("Chest 3"));
        lg.merge(kitchen, mine);
        check("merging keeps the room it merged into, with its purpose", lg.room(kitchen) == null && lg.room(mine).purpose() != null);

        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
