"""Bench: what Leafy's animations are chosen from (the animations themselves play on clients; review sheets and GIFs
come from tools/anim). His mood follows his feelings and holds 2 s before it changes; his activity follows what he's
doing; his pace comes from his eagerness.
Usage: python3 leafy_expression_scenario.py"""
import re, sys, time
from rcon import run

X, Y, Z = 600, 200, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
S = "@e[tag=ex,limit=1]"
def dbg(): return run([f"execute as {S} at @s run leafy debug"])[0]
def field(k): m = re.search(k + r"=(\S+)", dbg()); return m.group(1) if m else "?"

say([f"forceload add {X-20} {Z-20} {X+20} {Z+20}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
     f"fill {X-20} {Y-1} {Z-20} {X+20} {Y-1} {Z+20} minecraft:grass_block", f"fill {X-16} {Y} {Z-16} {X+16} {Y+4} {Z+16} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]", f"kill @e[type=!minecraft:player,x={X-20},y={Y-5},z={Z-20},dx=40,dy=20,dz=40]"])
time.sleep(1)
say([f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Tags:["ex"],PersistenceRequired:1b}}'])
time.sleep(4)
pace = float(field("pace"))
check(0.89 <= pace <= 1.11, f"his pace comes from his eagerness ({pace:.2f})")
check(field("mood") == "calm", f"a new Leafy is calm ({field('mood')})")

# fed treats by a friend: happy (after holding 2 s)
F = "00000009-0000-0009-0000-000000000009"
say([f"creature event {S} fed minecraft:glow_berries {F}" for _ in range(4)] + [f"creature event {S} petted - {F}" for _ in range(3)])
seen = []
for _ in range(8):
    time.sleep(1); seen.append(field("mood"))
check("happy" in seen, f"treats and attention make him happy ({seen})")

# scared: a zombie just out of hiding range keeps him uneasy but out in the open -> nervous
# placed relative to where he is now: he wanders in his free time, so fixed spots can end up out of his sight
say([f'execute at {S} run summon minecraft:zombie ~9 ~ ~ {{Tags:["ez"],NoAI:1b,PersistenceRequired:1b}}'])
moods = []
for _ in range(10):
    time.sleep(1); moods.append(field("mood") + ("/hidden" if "hiding=true" in dbg() else ""))
check(any(m.startswith("nervous") for m in moods) or any("hidden" in m for m in moods), f"a monster nearby makes him nervous or sends him into his pack ({moods})")
say(["kill @e[tag=ez]"])

# tired: he sits down to rest
say([f"creature need {S} energy 0.95"])
acts = []
for _ in range(20):
    time.sleep(2); acts.append(field("activity"))
    if "resting" in acts: break
check("resting" in acts, f"a tired Leafy rests ({acts})")
say([f"creature need {S} energy 0.0"])

# flowers: he goes to look
say([f"execute at {S} run fill ~4 ~ ~4 ~6 ~ ~6 minecraft:poppy", f"creature need {S} energy 0.0"])
acts = []
for _ in range(30):
    time.sleep(2); acts.append(field("activity"))
    if "looking" in acts: break
check("looking" in acts, f"something new: he goes and looks ({acts[-5:]})")
say([f"kill {S}", f"fill {X-16} {Y} {Z-16} {X+16} {Y} {Z+16} minecraft:air"])
sys.exit(1 if fails else 0)
