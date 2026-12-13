"""Bench: Leafy's 32-block reach (10 up) and the crate he remembers from anywhere loaded (Task 6).
Usage: python3 leafy_reach_scenario.py [seconds per phase]"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 0, 200, 40
WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 150
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def count(x, y, z, item):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    return sum(int(m.group(1)) for m in re.finditer(r'id: "' + item + r'", Count: (\d+)b', r))
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect")): print(" !", c[:70], "->", o.strip()[:150])

FAR = (X + 28, Y + 9, Z)         # food chest: 28 across and 9 up (outside the old 16 / 6)
CRATE = (X - 60, Y, Z)           # the remembered crate: 60 blocks away
NEAR = (X + 3, Y, Z - 3)         # a mixed chest by his home

cmds = [f"forceload add {X-70} {Z-12} {X+40} {Z+12}", "gamerule doMobSpawning false", "time set noon",
        f"fill {X-68} {Y-1} {Z-6} {X+36} {Y-1} {Z+6} minecraft:smooth_stone",
        f"fill {X-68} {Y} {Z-6} {X+36} {Y+14} {Z+6} minecraft:air",   # also empties last run's chests (setblock won't
                                                                          # replace an identical chest, so its items would stay)
        "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=minecraft:item]",
        # any monster left near the pad (a Cave Dweller from another run) makes Leafy hide in his pack all test long
        f"kill @e[type=!minecraft:player,type=!aof_buddies:leafy_traveler,x={X-70},y={Y-10},z={Z-20},dx=120,dy=40,dz=40]"]
for i in range(10):                                    # a staircase up to the far chest's ledge
    cmds.append(f"fill {X+17+i} {Y-1} {Z-1} {X+17+i} {Y-1+i} {Z+1} minecraft:smooth_stone")
cmds.append(f"fill {X+26} {Y+8} {Z-2} {X+32} {Y+8} {Z+2} minecraft:smooth_stone")
cmds.append(f"setblock {FAR[0]} {FAR[1]} {FAR[2]} minecraft:chest[facing=west]{{Items:{items(('minecraft:bread', 8), ('minecraft:baked_potato', 6), ('minecraft:apple', 4))}}} replace")
cmds.append(f"setblock {NEAR[0]} {NEAR[1]} {NEAR[2]} minecraft:chest[facing=south]{{Items:{items(('minecraft:cooked_beef', 12), ('minecraft:iron_ingot', 5), ('minecraft:oak_planks', 30), ('minecraft:cobblestone', 30))}}} replace")
cmds.append(f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} aof_industry:sorting_crate[facing=east]{{Items:{items(('minecraft:cooked_porkchop', 9))}}} replace")
cmds.append(f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
            f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}')
say(cmds)
for _ in range(10):                      # a freshly summoned entity joins the level a moment later
    time.sleep(2)
    r = run([f"leafy remember {CRATE[0]} {CRATE[1]} {CRATE[2]}"])[0].strip()
    if not r.startswith("0 "): break
print(" remember:", r)

t0 = time.time()
while time.time() - t0 < WAIT * 2:
    time.sleep(5)
    beef, pork = count(*FAR, "minecraft:cooked_beef"), count(*FAR, "minecraft:cooked_porkchop")
    if beef >= 12 and pork >= 9: break
print(f"after {time.time()-t0:.0f}s: far chest beef={beef} pork={pork}, crate pork={count(*CRATE, 'minecraft:cooked_porkchop')}")
check(beef == 12, "Leafy uses a food chest 28 blocks away and 9 up (beyond the old 16 / 6)")
check(pork == 9 and count(*CRATE, "minecraft:cooked_porkchop") == 0, "Leafy empties a remembered crate 60 blocks from home")

# breaking the remembered crate clears his memory, nothing crashes
say([f"setblock {CRATE[0]} {CRATE[1]} {CRATE[2]} air"])
time.sleep(10)
mem = run(["data get entity @e[type=aof_buddies:leafy_traveler,limit=1] HomeCrate"])[0]
alive = run(["execute if entity @e[type=aof_buddies:leafy_traveler]"])[0]
print(" memory after break:", mem.strip()[:120])
check("Found no elements" in mem or "no element" in mem.lower() or "HomeCrate" not in mem and "has the following" not in mem, "memory clears when the crate is gone")
check("count:" in alive, "Leafy is fine after his crate is broken")
sys.exit(1 if fails else 0)
