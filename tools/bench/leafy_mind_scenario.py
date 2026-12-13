"""Bench: Leafy's Creature Mind in the game. Each Leafy is his own person, frights interrupt his jobs, he hides by
nerve rather than fixed distances, spends free time wandering, playing with friends and eating berries off the
ground, and his mind is saved with him. (Players can't be simulated here: how he reacts to people is covered by the
unit tests in javatest/MindTest.java.)
Usage: python3 leafy_mind_scenario.py"""
import math, re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 360, 200, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def say(cmds):
    for c, o in zip(cmds, run(cmds)):
        if any(w in o for w in ("Unknown", "rror", "Invalid", "Expected", "Could not", "Incorrect", "Too many")): print(" !", c[:80], "->", o.strip()[:150])
def tagged(t): return f"@e[type=aof_buddies:leafy_traveler,tag={t},limit=1]"
def inspect(t): return run([f"creature inspect {tagged(t)}"])[0]
def mind(t):
    r = run([f"execute as {tagged(t)} at @s run leafy debug"])[0]
    return r
def pos(t):
    r = run([f"data get entity {tagged(t)} Pos"])[0]
    return [float(v) for v in re.findall(r'(-?[\d.]+)d', r)]
def state(t): return run([f"data get entity {tagged(t)}"])[0]

say([f"forceload add {X-30} {Z-30} {X+30} {Z+30}", "gamerule doMobSpawning false", "time set noon", "creature mind on",
     f"fill {X-30} {Y-1} {Z-30} {X+30} {Y-1} {Z+30} minecraft:grass_block",
     f"fill {X-24} {Y} {Z-24} {X+24} {Y+5} {Z+24} minecraft:air",
     "kill @e[type=aof_buddies:leafy_traveler]",
     f"kill @e[type=!minecraft:player,x={X-30},y={Y-10},z={Z-30},dx=60,dy=30,dz=60]"])
def leafy(tag, x, z, extra=""):
    say([f'summon aof_buddies:leafy_traveler {x} {Y} {z} {{Tags:["{tag}"],PersistenceRequired:1b{extra}}}'])
leafy("a", X, Z); leafy("b", X + 2, Z)
time.sleep(4)

# 1. two Leafies, two personalities
ia, ib = inspect("a"), inspect("b")
ta = re.search(r"traits: (.*)", ia); tb = re.search(r"traits: (.*)", ib)
check(ta and tb and ta.group(1) != tb.group(1), "two Leafies have different personalities")

# 2. free time: a wild Leafy wanders on his own (no fixed stroll goal any more)
p0 = pos("a"); far = 0
for _ in range(12):
    time.sleep(5)
    p = pos("a")
    if p and p0: far = max(far, math.hypot(p[0] - p0[0], p[2] - p0[2]))
check(far > 1.5, f"a wild Leafy wanders in his free time (went {far:.1f} blocks)")

# 3. a hungry Leafy eats berries off the ground
say([f"creature need {tagged('a')} hunger 0.95", f"summon minecraft:item {X+4} {Y} {Z+3} {{Item:{{id:\"minecraft:sweet_berries\",Count:3b}}}}"])
eaten = False
for _ in range(20):
    time.sleep(3)
    r = run([f"data get entity @e[type=minecraft:item,x={X+4},y={Y},z={Z+3},distance=..8,limit=1] Item.Count"])[0]
    if "No entity" in r or "3b" not in r: eaten = True; break
check(eaten, "a hungry Leafy walks over and eats berries off the ground")
check("hunger" in inspect("a") and float(re.search(r"need\.hunger=([\d.]+)", inspect("a")).group(1)) < 0.9, "and eating eases his hunger")

# 4. a fright: a zombie appears; wild Leafies hide in their packs
say([f"summon minecraft:zombie {X+1} {Y} {Z+3} {{NoAI:1b,Tags:[\"z\"],PersistenceRequired:1b}}"])
hid = {"a": False, "b": False}
for _ in range(10):
    time.sleep(1)
    for t in hid:
        if "hiding=true" in mind(t): hid[t] = True
check(all(hid.values()), f"wild Leafies hide from a zombie close by ({hid})")
say(["kill @e[tag=z]"])
calm = False
for _ in range(30):
    time.sleep(2)
    if "hiding=false" in mind("a") and "hiding=false" in mind("b"): calm = True; break
check(calm, "and come back out once it's gone")

# 5. friends: two tame Leafies with nothing to do spend time together (greet, play or seek each other)
say(["kill @e[type=aof_buddies:leafy_traveler]"])
leafy("c", X, Z, f",Owner:[I;1,2,3,4],LeafyMode:3,Home:{as_long(X, Y, Z)}L")
leafy("d", X + 12, Z, f",Owner:[I;1,2,3,4],LeafyMode:3,Home:{as_long(X + 12, Y, Z)}L")   # far enough apart that they have to go and find each other
time.sleep(4)
say([f"creature need {tagged('c')} social 0.9", f"creature need {tagged('d')} social 0.9"])
social = set()
for _ in range(30):
    time.sleep(2)
    for t in ("c", "d"):
        m = re.search(r"mind=(\S+)", mind(t))
        if m: social.add(m.group(1))
print("  free-time choices seen:", sorted(social))
check(bool(social & {"approach", "greet", "play"}), "lonely Leafies seek each other out, greet and play")

# 6. his mind is saved with him
st = run([f"data get entity {tagged('c')} AofMind"])[0]          # RCON cuts long replies: ask for the field itself
check("personality" in st or "traits" in st, "his mind is saved in his data (AofMind)")
plays = [int(n) for n in re.findall(r'k: "play", i: [\d.]+d, n: (\d+)L', st)]
check(not plays or max(plays) < 20, f"a game of play is remembered once per game, not every tick ({plays})")
check('"work:play"' not in st and "work:play" not in st, "play isn't recorded as work")

# 7. the switch: with the mind off he goes back to the old fixed rules
say(["creature mind off"])
time.sleep(3)
off = mind("c")
check("mind=" not in off, "/creature mind off returns him to the old rules")
say(["creature mind on"])
sys.exit(1 if fails else 0)
