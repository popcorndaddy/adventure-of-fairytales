"""Bench: once Leafy has sorted a messy room he stops; he doesn't shuttle items back and forth.
Four mixed-up chests and two empty ones, the Sorting Charm on (he tidies every chest), Organize mode. Counts the
stacks he moves (leafy debug: moves=) in 20-second windows: the count must settle and then stay still.
Usage: python3 leafy_stability_scenario.py"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 420, 200, -60
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
LEAFY = f"@e[type=aof_buddies:leafy_traveler,x={X},y={Y},z={Z},sort=nearest,limit=1]"
def moves():
    r = run([f"execute as {LEAFY} at @s run leafy debug"])[0]
    m = re.search(r"moves=(\d+)", r); return int(m.group(1)) if m else -1
def ids(x, y, z):
    r = run([f"data get block {x} {y} {z}"])[0]
    return sorted(set(i for i in re.findall(r'id: "([a-z_]+:[a-z_]+)"', r) if i not in ("minecraft:air", "minecraft:chest")))

MESSY = {
    (X - 3, Y, Z + 3): [("minecraft:cooked_beef", 16), ("minecraft:iron_ingot", 8), ("minecraft:torch", 16)],
    (X - 1, Y, Z + 3): [("minecraft:cobblestone", 64), ("minecraft:bread", 8), ("minecraft:gold_ingot", 4)],
    (X + 1, Y, Z + 3): [("minecraft:arrow", 32), ("minecraft:oak_log", 16), ("minecraft:carrot", 12)],
    (X + 3, Y, Z + 3): [("minecraft:stone", 32), ("minecraft:copper_ingot", 10), ("minecraft:string", 6)],
}
EMPTY = [(X - 2, Y, Z - 3), (X + 2, Y, Z - 3)]
cmds = [f"forceload add {X-30} {Z-30} {X+30} {Z+30}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
        f"fill {X-20} {Y-1} {Z-20} {X+20} {Y-1} {Z+20} minecraft:grass_block", f"fill {X-16} {Y} {Z-16} {X+16} {Y+5} {Z+16} minecraft:air",
        "kill @e[type=aof_buddies:leafy_traveler]", f"kill @e[type=!minecraft:player,x={X-20},y={Y-5},z={Z-20},dx=40,dy=20,dz=40]"]
for (x, y, z), load in MESSY.items():
    cmds.append(f"setblock {x} {y} {z} minecraft:chest[facing=north]{{Items:{items(*load)}}}")
for x, y, z in EMPTY:
    cmds.append(f"setblock {x} {y} {z} minecraft:chest[facing=north]")
say(cmds)
time.sleep(6)                                     # chunk entities load a few seconds after forceload
say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
     f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
for _ in range(10):                               # just after a restart a summon can land before the chunk's entities load
    time.sleep(1)
    if moves() >= 0: break
    say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
         f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}'])
windows = []
last = 0
for w in range(12):                               # up to 4 minutes
    time.sleep(20)
    m = moves(); windows.append(m - last); last = m
    print(f"  window {w + 1}: +{windows[-1]} (total {m})")
    if len(windows) >= 5 and sum(windows[-3:]) == 0: break
check(last > 0, f"he sorted the messy chests ({last} stack moves)")
settle = next((i for i in range(len(windows)) if sum(windows[i:]) == 0), None)
check(settle is not None and len(windows) - settle >= 3, f"then stopped: the last {len(windows) - settle if settle is not None else 0} windows had no moves ({windows})")
tx = run(["storage tx"])[0]
m = re.search(r"(\d+) recent transfers, (\d+) failed", tx)
check(m and int(m.group(1)) > 0 and int(m.group(2)) == 0, f"every transfer added up: what left one inventory arrived in the other ({tx.splitlines()[0] if tx else tx})")
why = run([f"execute positioned {X} {Y} {Z} run storage why minecraft:iron_ingot"])[0].strip()
check("goes to" in why, f"he can say why an item goes where it does ({why[:110]})")
for p in list(MESSY) + EMPTY:
    print("  ", p, ids(*p))
say([f"kill {LEAFY}"])
sys.exit(1 if fails else 0)
