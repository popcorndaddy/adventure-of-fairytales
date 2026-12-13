"""Bench (owner, 13 Dec): Leafy sorts like a player would, not like a machine.
- a chest you gave a purpose (ledger / item frame) takes its things; a "things of one shape" chest takes that shape;
- within one kind, the chest of things most like it (planks with the planks, though the stone chest is nearer);
- something with no home goes with what it most resembles (bamboo with the plants), never alone in an empty chest;
- an empty chest is the last resort; with none left, what nothing resembles waits in the crate.
Usage: python3 leafy_thinks_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    out = run(cmds)
    for c, o in zip(cmds, out):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many", "refused")): print(" !", c[:80], "->", o.strip()[:150])
    return out
def held(x, y, z):
    return set(re.findall(r'id: "minecraft:([a-z_]+)"', run([f"data get block {x} {y} {z} Items"])[0]))

X, Y, Z = 1080, 200, 60
say(["forceload remove all", "storage marks clear", "leafy forget all", "gamerule doMobSpawning false", "kill @e[type=aof_buddies:leafy_traveler]",
     f"forceload add {X-20} {Z-20} {X+20} {Z+20}", f"fill {X-12} {Y-1} {Z-12} {X+12} {Y-1} {Z+12} minecraft:grass_block",
     f"fill {X-12} {Y} {Z-12} {X+12} {Y+5} {Z+12} minecraft:air", f"kill @e[type=!minecraft:player,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
time.sleep(4)
LOGS, STONE, WOOD, PLANTS, EMPTY, CR = (X - 6, Y, Z - 4), (X - 2, Y, Z - 4), (X + 9, Y, Z - 4), (X + 4, Y, Z - 4), (X + 6, Y, Z + 4), (X, Y, Z + 3)
chest = lambda c, *it: f"setblock {c[0]} {Y} {c[2]} minecraft:chest[facing=south]" + (f"{{Items:{items(*it)}}}" if it else "")
say([chest(LOGS), chest(STONE, ("minecraft:cobblestone", 16)), chest(WOOD, ("minecraft:birch_planks", 16)),
     chest(PLANTS, ("minecraft:sugar_cane", 16), ("minecraft:kelp", 8)), chest(EMPTY),
     f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:oak_log', 32), ('minecraft:oak_planks', 32), ('minecraft:bamboo', 16), ('minecraft:cobblestone', 16), ('minecraft:music_disc_cat', 1))}}}"] +
    [f"storage mark {c[0]} {Y} {c[2]}" for c in (LOGS, STONE, WOOD, PLANTS, EMPTY, CR)] +
    [f"storage purpose {LOGS[0]} {Y} {LOGS[2]} shape minecraft:logs"])
for _ in range(5):
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{AofStorageRule:1,Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}', f"leafy remember {CR[0]} {Y} {CR[2]}"])
    time.sleep(3)
    if "passed" in run([f"execute if entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..8]"])[0]: break
t0, prev, last = time.time(), None, time.time()
cells = (LOGS, STONE, WOOD, PLANTS, EMPTY, CR)
while time.time() - t0 < 180:
    time.sleep(4)
    snap = [held(*c) for c in cells]
    if snap != prev: prev, last = snap, time.time()
    elif time.time() - last > 28: break
lg, st, wd, pl, em, cr = (held(*c) for c in cells)
check(lg == {"oak_log"}, f"the chest for logs gets the logs ({lg})")
check("oak_planks" in wd and "oak_planks" not in st, f"planks go with the planks, not the nearer stone ({wd} / {st})")
check("cobblestone" in st, f"cobblestone with the cobblestone ({st})")
check("bamboo" in pl and "bamboo" not in em, f"bamboo goes with the plants, not into the empty chest ({pl} / {em})")
check(em == {"music_disc_cat"}, f"what nothing resembles: the empty chest, as the last resort ({em})")
# with no empty chest left, what nothing resembles waits in the crate
say([f"setblock {EMPTY[0]} {Y} {EMPTY[2]} minecraft:air", f"setblock {CR[0]} {Y} {CR[2]} minecraft:air",
     f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:goat_horn', 1))}}}", f"storage mark {CR[0]} {Y} {CR[2]}"])
time.sleep(45)
cr = held(*CR)
check("goat_horn" in cr, f"no empty chest left: what nothing resembles waits in the crate ({cr})")
# what the ledger is sent: each marked chest and what it's for, in the picker's words; lessons
say([f"storage purpose {PLANTS[0]} {Y} {PLANTS[2]} category farming", f"leafy teach minecraft:bread {STONE[0]} {Y} {STONE[2]}"])
led = run([f"execute positioned {X} {Y} {Z} run storage ledger"])[0]
print("  ledger:", led.strip()[:300])
check("Logs tone 0" in led and "Plants and farming tone 0" in led and "Mostly" in led, "the ledger lists the chests with what each is for")
check("lesson Bread in" in led, "and what Leafy learned, by name")
say(["kill @e[type=aof_buddies:leafy_traveler]", "storage marks clear", "forceload remove all"])
sys.exit(1 if fails else 0)
