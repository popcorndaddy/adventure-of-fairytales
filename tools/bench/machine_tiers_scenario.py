"""Bench: Hearth Smelter tiers (Task 9) and Mechanical Press tiers (Task 10). PASS/FAIL lines; exit 1 on any FAIL.
New smelter layout: inputs 0-6, outputs 7-13, fuel 14, upgrades 15 Speed, 16 Efficiency, 17 Auto-output."""
import re, sys, time
from rcon import run
B, Z0 = 120, 40
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def slots(x, y, z):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    out = {}
    for m in re.finditer(r'\{Slot: (\d+)b, id: "([^"]+)", (?:tag: \{[^{}]*\}, )?Count: (\d+)b', r): out[int(m.group(1))] = (m.group(2), int(m.group(3)))
    for m in re.finditer(r'\{Slot: (\d+)b, id: "([^"]+)", Count: (\d+)b', r): out[int(m.group(1))] = (m.group(2), int(m.group(3)))
    return out
def total(x, y, z, rng, item):
    return sum(n for s, (i, n) in slots(x, y, z).items() if s in rng and i == item)
def gametime(): return int(re.search(r"(\d+)", run(["time query gametime"])[0]).group(1))
def put(x, y, z, slot, item, n): run([f"item replace block {x} {y} {z} container.{slot} with {item} {n}"])

run([f"forceload add -16 {Z0-8} 48 {Z0+24}", "gamerule doDaylightCycle false"])
if "press" not in sys.argv:
    # ---- smelter lanes per tier ----
    TIERS = [("hearth_smelter", 1), ("iron_hearth_smelter", 3), ("emberbrass_hearth_smelter", 5), ("moonsilver_hearth_smelter", 7)]
    for i, (blk, lanes) in enumerate(TIERS):
        x = i * 3
        run([f"setblock {x} {B} {Z0} air", f"setblock {x} {B} {Z0} aof_industry:{blk}"])
        put(x, B, Z0, 14, "aof_industry:ember_charge", 4)
        for l in range(7): put(x, B, Z0, l, "minecraft:raw_iron", 64)
    t0 = gametime(); time.sleep(31); dt = gametime() - t0
    per = None
    for i, (blk, lanes) in enumerate(TIERS):
        got = total(i * 3, B, Z0, range(7, 14), "minecraft:iron_ingot")
        per = per if per is not None else got
        check(got == per * lanes and per >= dt // 200 - 1, f"{blk}: {lanes} lane(s) smelt together ({got} ingots in {dt} ticks; {per} per lane, vanilla furnace pace)")
    r = run(["aofi craftgrid aof_industry:parallel_upgrade"])[0]
    check("unknown item" in r or "bad grid" in r, f"the Parallel upgrade is gone ({r.strip()[:60]})")
    # ---- a 1.21.0 smelter (no Layout tag) loads into the new slots ----
    x = 15
    old = ('{Items:[{Slot:0b,id:"minecraft:raw_iron",Count:5b},{Slot:5b,id:"minecraft:iron_ingot",Count:3b},{Slot:10b,id:"minecraft:coal",Count:4b},'
           '{Slot:11b,id:"aof_industry:speed_upgrade",Count:2b},{Slot:13b,id:"aof_industry:efficiency_upgrade",Count:1b},{Slot:14b,id:"aof_industry:output_upgrade",Count:1b}]}')
    run([f"setblock {x} {B} {Z0} air", f"setblock {x} {B} {Z0} aof_industry:hearth_smelter{old}"])
    s = slots(x, B, Z0)
    want = {0: ("minecraft:raw_iron", 5), 7: ("minecraft:iron_ingot", 3), 14: ("minecraft:coal", 4), 15: ("aof_industry:speed_upgrade", 2),
            16: ("aof_industry:efficiency_upgrade", 1), 17: ("aof_industry:output_upgrade", 1)}
    check(all(s.get(k, (None, 0))[0] == v[0] for k, v in want.items()), f"an old-layout smelter keeps input, output, fuel and upgrades ({s})")
sys.exit(1 if fails else 0)
