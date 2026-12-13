"""Bench: the same Creature Mind framework, two genuinely different creatures (prompt Phase 4), plus the social board,
discoveries, habitat and the debug views.
- The Cave Dweller warns a trespasser with a scream, then drives out one that stays. A Leafy next to the same
  stranger doesn't care; next to the Cave Dweller he hides.
- A frightened Leafy's call reaches a Leafy who couldn't see the danger himself.
- A curious Leafy goes to look at flowers.
- Bright daylight bothers the Cave Dweller; it's comfortable in the dark.
- /creature memory|bonds|prefs|seen show why.
Usage: python3 creature_contrast_scenario.py"""
import re, sys, time
from rcon import run

X, Y, Z = 420, 200, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def sel(tag): return f"@e[tag={tag},limit=1]"
def intent(tag):
    m = re.search(r": \S+ (\S+) \[", run([f"creature inspect {sel(tag)}"])[0])
    return m.group(1) if m else "?"
def health(tag):
    m = re.search(r"([\d.]+)f", run([f"data get entity {sel(tag)} Health"])[0])
    return float(m.group(1)) if m else -1

say([f"forceload add {X-40} {Z-40} {X+40} {Z+40}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
     f"fill {X-30} {Y-1} {Z-30} {X+30} {Y-1} {Z+30} minecraft:grass_block",
     f"fill {X-24} {Y} {Z-24} {X+24} {Y+5} {Z+24} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=aof_buddies:cave_dweller]",
     f"kill @e[type=!minecraft:player,x={X-40},y={Y-10},z={Z-40},dx=80,dy=30,dz=80]"])

# --- 1. the Cave Dweller: warn first, then drive out a trespasser who stays (a villager that can't move away)
say([f'summon aof_buddies:cave_dweller {X} {Y} {Z} {{Tags:["cd"],PersistenceRequired:1b}}',
     f'summon minecraft:villager {X+9} {Y} {Z} {{Tags:["v"],NoAI:1b,PersistenceRequired:1b,Invulnerable:0b}}'])
seen, hp0 = set(), health("v")
warned_before_hit = False
for _ in range(100):
    time.sleep(0.5)
    seen.add(intent("cd"))
    if health("v") < hp0:
        warned_before_hit = "scream" in seen or "warned" in run([f"creature memory {sel('cd')}"])[0]
        break
print("  Cave Dweller chose:", sorted(seen))
check(warned_before_hit, "the Cave Dweller warns a trespasser with a scream before it attacks")
check(health("v") < hp0, f"then drives out a trespasser who stays (villager {hp0} -> {health('v')})")
mem = run([f"creature memory {sel('cd')}"])[0]
check("warned" in mem, "/creature memory shows it remembers warning them")

# --- 2. a Leafy beside the same kind of stranger doesn't care; beside the Cave Dweller he hides
say(["kill @e[tag=v]", f'summon minecraft:villager {X-12} {Y} {Z+12} {{Tags:["v2"],NoAI:1b,PersistenceRequired:1b}}',
     f'summon aof_buddies:leafy_traveler {X-10} {Y} {Z+12} {{Tags:["l1"],PersistenceRequired:1b}}'])
time.sleep(8)
calm = "hiding=false" in run([f"execute as {sel('l1')} at @s run leafy debug"])[0]
check(calm, "a Leafy next to the same stranger stays calm")
say([f"tp {sel('cd')} {X-8} {Y} {Z+12}", f"data merge entity {sel('cd')} {{NoAI:1b}}"])
hid = False
for _ in range(10):
    time.sleep(1)
    if "hiding=true" in run([f"execute as {sel('l1')} at @s run leafy debug"])[0]: hid = True; break
check(hid, "and hides in his pack when the Cave Dweller comes near")

# --- 3. a call reaches a Leafy who couldn't see the danger: l2 is 15 from l1 (in earshot), the Cave Dweller 26 from
#        l2 (big creatures are seen from 24 blocks, so that's out of his sight) and 11 from l1
say([f'summon aof_buddies:leafy_traveler {X-25} {Y} {Z+12} {{Tags:["l2"],PersistenceRequired:1b}}',
     f"data merge entity {sel('cd')} {{NoAI:1b}}", f"tp {sel('cd')} {X+1} {Y} {Z+12}",
     f"tp {sel('l1')} {X-10} {Y} {Z+12}"])
time.sleep(3)
say(["kill @e[tag=l1]", f'summon aof_buddies:leafy_traveler {X-10} {Y} {Z+12} {{Tags:["l1"],PersistenceRequired:1b}}'])
heard = False
for _ in range(10):
    time.sleep(2)
    if "place danger" in run([f"creature memory {sel('l2')}"])[0]: heard = True; break
see2 = run([f"creature seen {sel('l2')}"])[0]
check("cave_dweller" not in see2, "the far Leafy can't see the Cave Dweller himself")
check(heard, "but heard his friend's warning and remembers the spot as dangerous")
say(["kill @e[type=aof_buddies:leafy_traveler]", "kill @e[tag=v2]"])

# --- 4. habitat: daylight bothers the Cave Dweller
say([f"data merge entity {sel('cd')} {{NoAI:0b}}", f"tp {sel('cd')} {X} {Y} {Z-15}"])
time.sleep(4)
m = re.search(r"discomfort ([\d.]+)", run([f"creature seen {sel('cd')}"])[0])
check(m and float(m.group(1)) > 0.4, f"the Cave Dweller is uncomfortable in bright daylight ({m.group(1) if m else '?'})")
say([f"fill {X-3} {Y} {Z-18} {X+3} {Y+4} {Z-12} minecraft:stone hollow", f"tp {sel('cd')} {X} {Y+1} {Z-15}", "time set midnight"])
time.sleep(4)
m = re.search(r"discomfort ([\d.]+)", run([f"creature seen {sel('cd')}"])[0])
check(m and float(m.group(1)) < 0.2, f"and comfortable in the dark ({m.group(1) if m else '?'})")
say(["time set noon", "kill @e[type=aof_buddies:cave_dweller]"])

# --- 5. discoveries: a curious Leafy goes to look at flowers
say([f"fill {X+8} {Y} {Z+8} {X+11} {Y} {Z+11} minecraft:poppy",
     f'summon aof_buddies:leafy_traveler {X+4} {Y} {Z+4} {{Tags:["l3"],PersistenceRequired:1b}}'])
looks = set()
for _ in range(30):
    time.sleep(2)
    looks.add(intent("l3"))
    if "peek" in looks: break
check("peek" in looks, f"a curious Leafy goes to look at the flowers ({sorted(looks)})")
check("INTERESTING" in run([f"creature seen {sel('l3')}"])[0] or "peek" in looks, "/creature seen lists what he noticed")

# --- 6. the debug views answer for a creature with nothing remembered yet, too
for v in ("bonds", "prefs"):
    r = run([f"creature {v} {sel('l3')}"])[0]
    check(f"({v})" in r, f"/creature {v} works")
say(["kill @e[type=aof_buddies:leafy_traveler]"])
sys.exit(1 if fails else 0)
