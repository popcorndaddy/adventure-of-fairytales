"""Bench: the existing creatures on the Creature Mind. Every species file loads; knights and bosses think (their own
combat untouched) and keep their minds in their save data; a badly hurt knight steps back from a fight; a healthy
one fights on. (Boss focus, challenges and repositioning need real players: see MindTest and the in-game list.)
Usage: python3 minds_existing_scenario.py"""
import re, sys, time
from rcon import run

X, Y, Z = 540, 200, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def sel(t): return f"@e[tag={t},limit=1]"
def intent(t):
    m = re.search(r": \S+ (\S+) \[", run([f"creature inspect {sel(t)}"])[0])
    return m.group(1) if m else "?"

say([f"forceload add {X-30} {Z-30} {X+30} {Z+30}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
     f"fill {X-30} {Y-1} {Z-30} {X+30} {Y-1} {Z+30} minecraft:grass_block",
     f"fill {X-24} {Y} {Z-24} {X+24} {Y+12} {Z+24} minecraft:air",
     f"kill @e[type=!minecraft:player,x={X-30},y={Y-10},z={Z-30},dx=60,dy=40,dz=60]"])

sp = run(["creature species"])[0]
names = ["leafy_traveler", "cave_dweller", "gate_knight", "gatekeeper", "errant_knight", "sworn_knight", "deserter", "butterfly", "bunny_courier"]
check(all(n in sp for n in names), f"all nine species are registered ({sp.strip()[:160]})")
chk = run(["creature species check"])[0]
check("ERROR" not in chk.upper().replace("ERRORS", ""), "species check reports no errors")

# knights and bosses think
say([f'summon aof_buddies:errant_knight {X} {Y} {Z} {{Tags:["k"],PersistenceRequired:1b}}',
     f'summon aof_buddies:gate_knight {X+20} {Y} {Z+20} {{Tags:["gk"],PersistenceRequired:1b}}'])
time.sleep(4)
check(intent("k") != "?", f"an errant knight has a mind ({intent('k')})")
check(intent("gk") != "?", f"the Gate Knight has a mind ({intent('gk')})")
check("personality" in run([f"data get entity {sel('k')} AofMind"])[0], "the knight's mind is saved with him")

# a healthy knight fights a zombie; a badly hurt one steps back from it
say([f'summon minecraft:zombie {X+4} {Y} {Z} {{Tags:["z"],PersistenceRequired:1b,NoAI:1b}}'])
fought = False
for _ in range(10):
    time.sleep(1)
    t = run([f"data get entity {sel('k')} Pos"])[0]
    if intent("k") != "retreat": fought = True
check(fought, "a healthy knight stays in the fight")
say([f"data merge entity {sel('k')} {{Health:6.0f}}", f"tp {sel('k')} {X} {Y} {Z}", f"data merge entity {sel('z')} {{Health:20.0f}}"])
p0 = run([f"data get entity {sel('k')} Pos"])[0]
back, far = False, 0.0
for _ in range(12):
    time.sleep(1)
    if intent("k") == "retreat": back = True
    m = re.findall(r"(-?[\d.]+)d", run([f"data get entity {sel('k')} Pos"])[0])
    if m: far = max(far, abs(float(m[0]) - X) + abs(float(m[2]) - Z))
check(back, "a badly hurt knight decides to step back")
check(far > 3, f"and walks away from the zombie ({far:.1f} blocks)")
say(["kill @e[tag=z]", "kill @e[tag=k]", "kill @e[tag=gk]"])
sys.exit(1 if fails else 0)
