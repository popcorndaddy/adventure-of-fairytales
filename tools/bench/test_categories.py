"""Checks Leafy's categories against the pack's real items: run /leafy categories on the bench, then read the TSV.
Usage: python3 test_categories.py  (bench server running; exits non-zero on failure)"""
import collections, sys, time
from pathlib import Path
from rcon import run

SERVER = Path(__file__).resolve().parent / "server" if (Path(__file__).resolve().parent / "server").exists() else Path("/home/claude/testbench/server")
EXPECT = {
    "lighting": "torch lantern oak_sign painting flower_pot candle",
    "redstone": "rail minecart redstone_torch repeater",
    "workstations": "enchanting_table anvil furnace crafting_table smithing_table",
    "minerals": "amethyst_shard gunpowder iron_ore raw_iron iron_ingot coal redstone quartz",
    "gems": "diamond emerald",
    "books": "book enchanted_book writable_book",
    "misc": "string rotten_flesh kelp bone stick",
    "food": "bread cooked_cod",
    "farming": "wheat_seeds oak_sapling",
    "blocks": "oak_planks stone glass",
    "weapons": "iron_sword bow",
    "armor": "iron_helmet",
    "tools": "iron_pickaxe",
    "potions": "potion",
}

def main():
    out = run(["leafy categories"])[0]
    print(out.strip()[:200])
    f = SERVER / "leafy_categories.tsv"
    if not f.exists():
        print("FAIL: no leafy_categories.tsv"); return 1
    cat = dict(l.split("\t") for l in f.read_text().splitlines() if "\t" in l)
    bad = []
    for want, items in EXPECT.items():
        for i in items.split():
            got = cat.get("minecraft:" + i)
            if got != want: bad.append(f"minecraft:{i}: {got} (want {want})")
    for k, v in cat.items():
        if "spell_book" in k and k.startswith("irons_spellbooks:") and v != "books": bad.append(f"{k}: {v} (want books)")
    if cat.get("create:mechanical_bearing") not in ("workstations", "blocks"): bad.append(f"create:mechanical_bearing: {cat.get('create:mechanical_bearing')}")
    if cat.get("create:belt_connector") == "trinkets": bad.append("create:belt_connector: trinkets")
    real = {k: v for k, v in cat.items() if "spawn_egg" not in k}      # creative-only items don't count
    misc = sum(1 for v in real.values() if v == "misc")
    share = misc / max(1, len(real))
    if share > 0.15: bad.append(f"misc share {share:.0%} > 15%")
    counts = collections.Counter(cat.values())
    print(f"{len(cat)} items:", dict(counts.most_common()))
    top_misc = collections.Counter(k.split(":")[0] for k, v in cat.items() if v == "misc").most_common(12)
    print("misc by mod:", top_misc)
    for b in bad: print("FAIL", b)
    print("PASS" if not bad else f"{len(bad)} failures")
    return 1 if bad else 0

if __name__ == "__main__":
    sys.exit(main())
