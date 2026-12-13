"""Bench: crate tiers (Task 1-2 of the crate-tiers plan).
  python3 crate_tiers_scenario.py prep    # with the OLD jar: a Wooden crate full of 54 stacks, saved in the world
  python3 crate_tiers_scenario.py         # with the new jar: every tier's size, the old crate, upgrade slots
Prints PASS/FAIL lines; exits 1 on any FAIL."""
import re, sys
from rcon import run

X, Y, Z = 300, 100, 300
TIERS = {"sorting_crate": 54, "iron_sorting_crate": 81, "emberbrass_sorting_crate": 108, "moonsilver_sorting_crate": 135}
UPG = {"sorting_crate": 1, "iron_sorting_crate": 2, "emberbrass_sorting_crate": 3, "moonsilver_sorting_crate": 4}
fails = 0

def check(ok, what):
    global fails
    print(("PASS " if ok else "FAIL ") + what)
    fails += 0 if ok else 1

def slots(x, y, z, path="Items"):
    r = run([f"data get block {x} {y} {z} {path}"])[0]
    return {int(m.group(1)) & 255: m.group(2) for m in re.finditer(r'Slot: (-?\d+)b, id: "([^"]+)"', r)}, r

def b(i): return i if i < 128 else i - 256          # NBT slot bytes are signed

def put(x, y, z, path, entries):
    cmds = [f"data merge block {x} {y} {z} {{{path}:[]}}"] + [
        f'data modify block {x} {y} {z} {path} append value {{Slot:{b(i)}b,id:"{id}",Count:{c}b}}' for i, id, c in entries]
    return run(cmds)[-1]

def base():
    run([f"forceload add {X-8} {Z-8} {X+40} {Z+8}", f"fill {X-2} {Y-1} {Z-2} {X+30} {Y+2} {Z+2} minecraft:air"])

if sys.argv[1:] == ["prep"]:
    base()
    run([f"setblock {X} {Y} {Z+2} aof_industry:sorting_crate"])
    put(X, Y, Z + 2, "Items", [(i, "minecraft:cobblestone", 64) for i in range(54)])
    run(["save-all flush"])
    print("prepared old crate:", len(slots(X, Y, Z + 2)[0]), "stacks")
    sys.exit(0)

# keep the area loaded on every run (without clearing it, so the old crate from "prep" stays)
run([f"forceload add {X-8} {Z-8} {X+40} {Z+8}"])
# the crate saved by the old jar survives with all 54 stacks
old, raw = slots(X, Y, Z + 2)
check(len(old) == 54, f"old Wooden crate kept its 54 stacks (has {len(old)})")

for n, (tier, size) in enumerate(TIERS.items()):
    x = X + n * 4
    run([f"setblock {x} {Y} {Z} air", f"setblock {x} {Y} {Z} aof_industry:{tier}"])
    put(x, Y, Z, "Items", [(size - 1, "minecraft:stone", 1), (size, "minecraft:stone", 1)])
    got, raw = slots(x, Y, Z)
    check(size - 1 in got and size not in got, f"{tier}: holds exactly {size} slots (got {sorted(got)})")
    # upgrade slots: Speed and Reach only, up to the tier's count
    if "upgrades" in sys.argv:
        put(x, Y, Z, "Upgrades", [(i, "aof_industry:speed_upgrade", 1) for i in range(4)] + [(4, "aof_industry:parallel_upgrade", 1)])
        ups, raw = slots(x, Y, Z, "Upgrades")
        check(len(ups) == UPG[tier], f"{tier}: {UPG[tier]} upgrade slot(s) (has {len(ups)})")
        put(x, Y, Z, "Upgrades", [(0, "minecraft:stone", 1)])
        ups, raw = slots(x, Y, Z, "Upgrades")
        check(not ups, f"{tier}: refuses a non-upgrade in the upgrade slots")
if "menu" in sys.argv:
    for n, (tier, size) in enumerate(TIERS.items()):
        x = X + n * 4
        run([f"setblock {x} {Y} {Z} air", f"setblock {x} {Y} {Z} aof_industry:{tier}"])
        r = run([f"aofi cratemenu {x} {Y} {Z}"])[0]
        print(r)
        inbox = size - 9
        rows = min(5, inbox // 9)
        check(f"rows={rows} maxScroll={inbox // 9 - rows}" in r, f"{tier}: {rows} visible rows, scrolls {inbox // 9 - rows}")
        check("inbox has 64, hand has 0" in r, f"{tier}: shift-click fills the inbox")
        check("7 emerald" in r, f"{tier}: scrolled window shows the right slot")
        check("speedFactor=1.5" in r, f"{tier}: shift-clicked Speed lands in the upgrade panel")
sys.exit(1 if fails else 0)
