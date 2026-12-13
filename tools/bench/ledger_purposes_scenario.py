"""Bench (Storage Ledger, owner approved 13 Dec): a room's purpose, a chest for things of one shape, and an overflow
chest steer where Leafy puts things. Driven through /storage purpose|roompurpose|overflow, the same actions the
ledger screen calls.
Usage: python3 ledger_purposes_scenario.py"""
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
say(["forceload remove all", "storage rooms clear", "gamerule doMobSpawning false", "kill @e[type=aof_buddies:leafy_traveler]",
     f"forceload add {X-20} {Z-20} {X+20} {Z+20}", f"fill {X-12} {Y-1} {Z-12} {X+12} {Y-1} {Z+12} minecraft:grass_block",
     f"fill {X-12} {Y} {Z-12} {X+12} {Y+5} {Z+12} minecraft:air", f"kill @e[type=!minecraft:player,x={X-12},y={Y-2},z={Z-12},dx=24,dy=10,dz=24]"])
time.sleep(4)
GEN, LOGS, OVER, CR = (X - 4, Y, Z - 4), (X, Y, Z - 4), (X + 4, Y, Z - 4), (X, Y, Z + 3)
say([f"setblock {c[0]} {Y} {c[2]} minecraft:chest[facing=south]" for c in (GEN, LOGS, OVER)] +
    [f"setblock {CR[0]} {Y} {CR[2]} aof_industry:sorting_crate[facing=north]{{Items:{items(('minecraft:oak_log', 32), ('minecraft:cobblestone', 32), ('minecraft:bread', 8), ('minecraft:diamond', 3))}}}"] +
    [f"storage mark {c[0]} {Y} {c[2]}" for c in (GEN, LOGS, OVER, CR)] +
    [f"storage room {X-8} {Y} {Z-8} {X+8} {Y+3} {Z+6}"])
say([f"storage roompurpose {X} {Y} {Z} category building", f"storage purpose {LOGS[0]} {Y} {LOGS[2]} shape minecraft:logs", f"storage overflow {OVER[0]} {Y} {OVER[2]}"])
for _ in range(5):
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{AofStorageRule:1,Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}', f"leafy remember {CR[0]} {Y} {CR[2]}"])
    time.sleep(3)
    if "passed" in run([f"execute if entity @e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},distance=..8]"])[0]: break
t0, prev, last = time.time(), None, time.time()
while time.time() - t0 < 150:
    time.sleep(4)
    snap = [held(*c) for c in (GEN, LOGS, OVER, CR)]
    if snap != prev: prev, last = snap, time.time()
    elif time.time() - last > 24: break
g, l, o, c = (held(*x) for x in (GEN, LOGS, OVER, CR))
check(l == {"oak_log"}, f"the chest for one shape gets the logs, and only them ({l})")
check("cobblestone" in g and "oak_log" not in g, f"the room's purpose (building) takes the cobblestone ({g})")
check({"bread", "diamond"} <= o, f"what has no home goes to the overflow chest ({o})")
check(c == set(), f"the crate is emptied ({c})")
# what the ledger screen is sent
say([f"leafy teach minecraft:torch {GEN[0]} {Y} {GEN[2]}"])
led = run(["storage ledger"])[0]
print("  ledger:", led.strip()[:400])
check("1 rooms" in led and "for Building" in led and "overflow Chest" in led, "the ledger shows the room with its purpose and overflow chest")
check(led.count("| chest ") >= 4 and "Logs tone 0" in led and "Overflow tone 2" in led, "it lists the room's chests with what each is for")
check("lesson room:" in led and "Torch" in led and "(you set it)" in led, "and the room's lessons in plain words")
say(["kill @e[type=aof_buddies:leafy_traveler]", "storage rooms clear", "forceload remove all"])
sys.exit(1 if fails else 0)
