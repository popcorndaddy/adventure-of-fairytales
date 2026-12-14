import com.aof.industry.crate.CrateSort;
import com.aof.industry.crate.CrateSort.Entry;
import com.aof.industry.crate.CrateSort.Mode;
import java.util.*;

/** The crate's Sort button: merges stacks, orders them by the chosen mode, packs them to the front. */
public class CrateSortTest {
    static int pass, fail;
    static void ok(String what, boolean good, Object got) { if (good) pass++; else { fail++; System.out.println("FAIL " + what + ": " + got); } }
    static Entry e(String id, int n) { return e(id, n, 64, ""); }
    static Entry e(String id, int n, int max, String tag) { return new Entry(id, id.split(":")[0], tag, n, max, id); }
    static String ids(List<Entry> l) { StringBuilder b = new StringBuilder(); for (Entry x : l) b.append(x == null ? "_" : x.id().split(":")[1] + x.count()).append(' '); return b.toString().trim(); }

    public static void main(String[] a) {
        List<Entry> in = Arrays.asList(e("minecraft:stone", 40), null, e("create:zinc", 5), e("minecraft:stone", 40),
                e("minecraft:apple", 3), null, e("create:andesite", 64), e("minecraft:apple", 1));
        List<Entry> name = CrateSort.sort(in, Mode.NAME);
        ok("same size as the inbox", name.size() == in.size(), name.size());
        ok("by name: merged, a-z by item name, packed to the front, full stacks first",
                ids(name).equals("andesite64 apple4 stone64 stone16 zinc5 _ _ _"), ids(name));
        ok("by mod: grouped by mod, then by name", ids(CrateSort.sort(in, Mode.MOD)).equals("andesite64 zinc5 apple4 stone64 stone16 _ _ _"),
                ids(CrateSort.sort(in, Mode.MOD)));
        ok("by count: most of an item first", ids(CrateSort.sort(in, Mode.COUNT)).equals("stone64 stone16 andesite64 zinc5 apple4 _ _ _"),
                ids(CrateSort.sort(in, Mode.COUNT)));
        List<Entry> tagged = Arrays.asList(e("a:zz", 1, 64, "forge:ingots"), e("a:aa", 1, 64, ""), e("a:mm", 1, 64, "forge:gems"));
        ok("by tags: grouped by first tag, untagged last", ids(CrateSort.sort(tagged, Mode.TAGS)).equals("mm1 zz1 aa1"), ids(CrateSort.sort(tagged, Mode.TAGS)));
        List<Entry> tools = Arrays.asList(e("a:sword", 1, 1, ""), e("a:sword", 1, 1, ""));
        ok("unstackables are never merged", ids(CrateSort.sort(tools, Mode.NAME)).equals("sword1 sword1"), ids(CrateSort.sort(tools, Mode.NAME)));
        List<Entry> nbt = Arrays.asList(new Entry("a:book", "a", "", 1, 64, "x"), new Entry("a:book", "a", "", 1, 64, "y"));
        ok("different data never merges", ids(CrateSort.sort(nbt, Mode.NAME)).equals("book1 book1"), ids(CrateSort.sort(nbt, Mode.NAME)));
        int before = 0, after = 0;
        for (Entry x : in) if (x != null) before += x.count();
        for (Entry x : name) if (x != null) after += x.count();
        ok("no items gained or lost", before == after, before + " -> " + after);
        ok("modes cycle Name, Mod, Count, Tags, Name", Mode.NAME.next() == Mode.MOD && Mode.TAGS.next() == Mode.NAME, Mode.TAGS.next());
        System.out.println(pass + " passed, " + fail + " failed");
    }
}
