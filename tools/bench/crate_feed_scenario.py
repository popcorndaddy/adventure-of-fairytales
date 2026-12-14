"""Bench: crates feed the factory (redesign §9.3, mechanic 1, approved 13 Dec).
A machine touching a Sorting Crate takes one craft's worth of ingredients and fuel from it and puts its results back
into the crate's inbox; a crate feeds 1/2/4/6 machines by tier; dies are never taken; the server setting turns it off.
Usage: python3 crate_feed_scenario.py [wait_seconds]"""
import re, sys, time
from rcon import run

X, Y, Z = 400, 120, 400
WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 25
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1

def count(x, y, z, item):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    return sum(int(m.group(1)) for m in re.finditer(r'id: "' + re.escape(item) + r'"(?:, tag: \{[^{}]*\})?, Count: (\d+)b', r))

def plates(x, y, z):
    """Iron plates: this pack unifies ours with Create's iron sheet, so count either."""
    return count(x, y, z, "aof_industry:iron_plate") + count(x, y, z, "create:iron_sheet")

def put(x, y, z, slot, item, n): run([f"item replace block {x} {y} {z} container.{slot} with {item} {n}"])   # machines

def fill(x, y, z, *stacks):
    """Crates aren't vanilla containers to /item, so write their saved items: (slot, item, count)."""
    entries = ",".join(f'{{Slot:{s}b,id:"{i}",Count:{n}b}}' for s, i, n in stacks)
    run([f"data merge block {x} {y} {z} {{Items:[{entries}]}}"])

run([f"forceload add {X-16} {Z-16} {X+40} {Z+16}", f"fill {X-4} {Y-1} {Z-4} {X+36} {Y-1} {Z+4} minecraft:smooth_stone",
     f"fill {X-4} {Y} {Z-4} {X+36} {Y+3} {Z+4} minecraft:air", "kill @e[type=item]"])
run(["aofi setting crateFeeding true"])

# 1. a wooden crate with a press beside it (plate die only): ingots and coal go in the crate
C = (X, Y, Z); P = (X + 1, Y, Z)
run([f"setblock {C[0]} {Y} {Z} aof_industry:sorting_crate", f"setblock {P[0]} {Y} {Z} aof_industry:mechanical_press"])
put(*P, 3, "aof_industry:plate_die", 1)
fill(*C, (0, "minecraft:iron_ingot", 4), (1, "minecraft:coal", 2))
# 2. the limit: a wooden crate feeds one machine; a second press touches the same crate from the other side.
#    The crate feeds in face order (down, up, north, south, west, east), so the west press P2 is the one fed.
P2 = (X - 1, Y, Z)
run([f"setblock {P2[0]} {Y} {Z} aof_industry:mechanical_press"]); put(*P2, 3, "aof_industry:plate_die", 1)
# 3. an iron-bound crate feeds two presses
C3 = (X + 10, Y, Z)
run([f"setblock {C3[0]} {Y} {Z} aof_industry:iron_sorting_crate",
     f"setblock {C3[0]+1} {Y} {Z} aof_industry:mechanical_press", f"setblock {C3[0]-1} {Y} {Z} aof_industry:mechanical_press"])
put(C3[0] + 1, Y, Z, 3, "aof_industry:plate_die", 1); put(C3[0] - 1, Y, Z, 3, "aof_industry:plate_die", 1)
fill(*C3, (0, "minecraft:iron_ingot", 6), (1, "minecraft:coal", 4))
# 4. the smelter: raw iron and coal in the crate come back as ingots
C4 = (X + 20, Y, Z); S4 = (X + 21, Y, Z)
run([f"setblock {C4[0]} {Y} {Z} aof_industry:sorting_crate", f"setblock {S4[0]} {Y} {Z} aof_industry:hearth_smelter"])
fill(*C4, (0, "minecraft:raw_iron", 3), (1, "minecraft:coal", 2), (2, "minecraft:oak_sapling", 4), (3, "minecraft:stick", 8))
# 5. a die in the crate is never taken (dies are fitted by hand)
C5 = (X + 30, Y, Z); P5 = (X + 31, Y, Z)
run([f"setblock {C5[0]} {Y} {Z} aof_industry:sorting_crate", f"setblock {P5[0]} {Y} {Z} aof_industry:mechanical_press"])
fill(*C5, (0, "aof_industry:gear_die", 1))

check(count(*C, "minecraft:iron_ingot") == 4 and count(*C5, "aof_industry:gear_die") == 1, "setup: the crates hold their items")
time.sleep(WAIT)

made = plates(*C)
check(made >= 2, f"press beside a wooden crate turned its ingots into plates, back in the crate ({made} plates)")
check(count(*C, "minecraft:iron_ingot") < 4, f"and took the ingots from it ({count(*C, 'minecraft:iron_ingot')} left)")
burn = lambda x: float((re.search(r"BurnLeft: ([0-9.]+)d", run([f"data get block {x} {Y} {Z}"])[0]) or [0, "0"])[1])
check(burn(P2[0]) > 0 and burn(P[0]) == 0, f"a wooden crate feeds only one machine: the west press worked, the east one got nothing (burn {burn(P2[0]):.0f} / {burn(P[0]):.0f})")
plates3 = plates(*C3)
check(plates3 >= 4, f"an iron-bound crate feeds two presses ({plates3} plates back in the crate)")
ingots4 = count(*C4, "minecraft:iron_ingot")
check(ingots4 >= 1, f"smelter beside a crate smelted its raw iron, ingots back in the crate ({ingots4})")
check(count(*C4, "minecraft:oak_sapling") == 4 and count(*C4, "minecraft:stick") == 8, "saplings and sticks in the crate are never burned as fuel")
check(count(*P5, "aof_industry:gear_die") == 0 and count(*C5, "aof_industry:gear_die") == 1, "a die in the crate is never taken")

# 6. switched off in the server settings: nothing moves
run(["aofi setting crateFeeding false"])
C6 = (X + 5, Y, Z + 3); P6 = (X + 6, Y, Z + 3)
run([f"setblock {C6[0]} {Y} {C6[2]} aof_industry:sorting_crate", f"setblock {P6[0]} {Y} {P6[2]} aof_industry:mechanical_press"])
put(*P6, 3, "aof_industry:plate_die", 1); fill(*C6, (0, "minecraft:iron_ingot", 2), (1, "minecraft:coal", 1))
time.sleep(6)
check(count(*C6, "minecraft:iron_ingot") == 2, "with crate feeding switched off, the press takes nothing")
run(["aofi setting crateFeeding true"])

print(f"{fails} failed")
sys.exit(1 if fails else 0)
