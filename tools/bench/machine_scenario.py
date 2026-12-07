"""Phase 3 bench: Hearth Smelter and Mechanical Press logic. Writes machine_report.txt."""
import re, time, rcon
log = []
def run(*c):
    r = rcon.run(list(c))
    for a, b in zip(c, r): log.append(f"> {a}\n{b}")
    return r
def gametime(): return int(re.search(r"(\d+)", run("time query gametime")[0]).group(1))
def count(x, y, z, slots, item=None):
    """Sum of item counts in the given container slots, read from block NBT."""
    out = run(f"data get block {x} {y} {z} Items")[0]
    n = 0
    for entry in re.findall(r"\{[^{}]*?Slot: \d+b[^{}]*?(?:\{[^{}]*\}[^{}]*?)?\}", out):
        c = int(re.search(r"Count: (\d+)b", entry).group(1)); s = int(re.search(r"Slot: (\d+)b", entry).group(1))
        i = re.search(r'id: "([^"]+)"', entry).group(1)
        if s in slots and (item is None or i == item): n += c
    return n
def put(x, y, z, slot, item, n): run(f"item replace block {x} {y} {z} container.{slot} with {item} {n}")
def burnleft(x, y, z):
    m = re.search(r"BurnLeft: ([\d.]+)d", run(f"data get block {x} {y} {z}")[0]); return float(m.group(1)) if m else 0.0
def say(s): print(s); log.append("## " + s)

run("forceload add -16 -16 48 48", "gamerule doDaylightCycle false", "gamerule randomTickSpeed 0")
B = 120
# ---------- 1. smelter throughput: Speed 0..4 (one lane), then Parallel 0..4 (Speed 0) ----------
cases = [(s, 0) for s in range(5)] + [(0, p) for p in range(1, 5)]
for i, (sp, par) in enumerate(cases):
    x, z = i * 3, 0
    run(f"setblock {x} {B} {z} air", f"setblock {x} {B} {z} aof_industry:hearth_smelter")
    if sp: put(x, B, z, 11, "aof_industry:speed_upgrade", sp)
    if par: put(x, B, z, 12, "aof_industry:parallel_upgrade", par)
    put(x, B, z, 10, "aof_industry:ember_charge", 4)
    for l in range(1 + par): put(x, B, z, l, "minecraft:raw_iron", 64)
t0 = gametime(); time.sleep(30); t1 = gametime(); dt = t1 - t0
say(f"smelter throughput over {dt} ticks (vanilla furnace: 200 ticks per item)")
for i, (sp, par) in enumerate(cases):
    got = count(i * 3, B, 0, range(5, 10))
    expect = dt * (1.5 ** sp) * (1 + par) / 200
    say(f"  speed={sp} parallel={par}: smelted {got}, expected about {expect:.1f}")
# ---------- 2. fuel use: an Ember Charge (24000 ticks) with Speed and Efficiency ----------
for j, (sp, ef) in enumerate([(0, 0), (0, 4), (4, 0), (4, 4)]):
    x, z = j * 3, 6
    run(f"setblock {x} {B} {z} air", f"setblock {x} {B} {z} aof_industry:hearth_smelter")
    if sp: put(x, B, z, 11, "aof_industry:speed_upgrade", sp)
    if ef: put(x, B, z, 13, "aof_industry:efficiency_upgrade", ef)
    put(x, B, z, 10, "aof_industry:ember_charge", 1); put(x, B, z, 0, "minecraft:raw_iron", 64)
t0 = gametime(); time.sleep(10)
dt = gametime() - t0
say(f"fuel burnt from one Ember Charge over about {dt} ticks")
for j, (sp, ef) in enumerate([(0, 0), (0, 4), (4, 0), (4, 4)]):
    used = 24000 - burnleft(j * 3, B, 6)
    say(f"  speed={sp} efficiency={ef}: burnt {used:.0f}, expected about {dt * 1.3 ** sp / 1.25 ** ef:.0f} (one charge lasts {24000 / (1.3 ** sp / 1.25 ** ef):.0f} ticks)")
# ---------- 3. auto-output into a chest beside it; hoppers on top, side and bottom ----------
x, z = 0, 12
run(f"setblock {x} {B} {z} air", f"setblock {x + 1} {B} {z} air", f"setblock {x} {B} {z} aof_industry:hearth_smelter", f"setblock {x + 1} {B} {z} minecraft:chest")
put(x, B, z, 14, "aof_industry:output_upgrade", 1); put(x, B, z, 11, "aof_industry:speed_upgrade", 4)
put(x, B, z, 10, "aof_industry:ember_charge", 2); put(x, B, z, 0, "minecraft:raw_iron", 32)
x2, z2 = 6, 12   # hopper faces
run(*[f"setblock {a} {b} {c} air" for a, b, c in [(x2, B, z2), (x2, B + 1, z2), (x2 - 1, B, z2), (x2, B - 1, z2), (x2, B - 2, z2)]])
run(f"setblock {x2} {B} {z2} aof_industry:hearth_smelter", f"setblock {x2} {B + 1} {z2} minecraft:hopper[facing=down]",
    f"setblock {x2 - 1} {B} {z2} minecraft:hopper[facing=east]", f"setblock {x2} {B - 1} {z2} minecraft:hopper[facing=down]",
    f"setblock {x2} {B - 2} {z2} minecraft:chest")
put(x2, B + 1, z2, 0, "minecraft:raw_iron", 16); put(x2 - 1, B, z2, 0, "minecraft:coal", 8)
put(x2, B, z2, 11, "aof_industry:speed_upgrade", 4)
time.sleep(20)
say(f"auto-output: chest beside the smelter holds {count(x + 1, B, z, range(27), 'minecraft:iron_ingot')} iron, smelter output slot holds {count(x, B, z, [5])}")
say(f"hoppers: top hopper left {count(x2, B + 1, z2, range(5))} raw iron, side hopper left {count(x2 - 1, B, z2, range(5))} coal, "
    f"smelter fuel {count(x2, B, z2, [10])}, chest under the bottom hopper has {count(x2, B - 2, z2, range(27), 'minecraft:iron_ingot')} iron")
# ---------- 4. press: crushing with die wear, then a broken machine drops everything ----------
x, z = 0, 18
run(f"setblock {x} {B} {z} aof_industry:mechanical_press")
put(x, B, z, 0, "aof_industry:raw_emberstone", 8); put(x, B, z, 3, "aof_industry:crushing_die", 1); put(x, B, z, 4, "aof_industry:ember_charge", 1)
t0 = gametime(); time.sleep(20); dt = gametime() - t0
nbt = run(f"data get block {x} {B} {z} Items")[0]
dmg = re.search(r'id: "aof_industry:crushing_die", tag: \{Damage: (\d+)\}', nbt)
say(f"press over {dt} ticks: {count(x, B, z, [5], 'aof_industry:ember_dust')} ember dust (expected about {dt // 100}), "
    f"raw left {count(x, B, z, [0])}, die damage {dmg.group(1) if dmg else 0}")
x, z = 6, 18
run(f"setblock {x} {B} {z} aof_industry:mechanical_press")
put(x, B, z, 0, "minecraft:copper_ingot", 2); put(x, B, z, 1, "minecraft:gold_ingot", 1); put(x, B, z, 2, "aof_industry:ember_dust", 1)
put(x, B, z, 4, "minecraft:coal", 1); put(x, B, z, 6, "aof_industry:speed_upgrade", 4)
time.sleep(6)
say(f"press alloying: {count(x, B, z, [5], 'aof_industry:emberbrass_ingot')} Emberbrass (expected 2), inputs left {count(x, B, z, [0, 1, 2])}")
x, z = 12, 18
run(f"setblock {x} {B} {z} aof_industry:hearth_smelter")
for s, it, n in [(0, "minecraft:raw_iron", 5), (10, "minecraft:coal", 3), (11, "aof_industry:speed_upgrade", 2), (12, "aof_industry:parallel_upgrade", 1)]: put(x, B, z, s, it, n)
run(f"kill @e[type=item,distance=..5,x={x},y={B},z={z}]", f"setblock {x} {B} {z} air destroy")
time.sleep(1)
drops = run(f"execute positioned {x} {B} {z} run data get entity @e[type=item,distance=..3,limit=1,sort=nearest] Item")
items = "".join(rcon.run([f"execute positioned {x} {B} {z} as @e[type=item,distance=..8] run data get entity @s Item"]))
say("breaking a loaded smelter (5 raw iron, 3 coal, 2 Speed, 1 Parallel inside):")
say("  dropped: " + ", ".join(sorted(set(re.findall(r'id: "([^"]+)"', items)))))
open("machine_report.txt", "w").write("\n".join(log) + "\n")
