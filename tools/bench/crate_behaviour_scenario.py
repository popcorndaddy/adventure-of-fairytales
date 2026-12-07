"""Bench: Iron-bound depot spill and Emberbrass gatherer (Task 4)."""
import re, sys, time
from rcon import run
X, Y, Z = 360, 100, 300
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def b(i): return i if i < 128 else i - 256
def fill(x, y, z, n, item="minecraft:stone"):
    run([f"data merge block {x} {y} {z} {{Items:[]}}"] + [f'data modify block {x} {y} {z} Items append value {{Slot:{b(i)}b,id:"{item}",Count:64b}}' for i in range(n)])
def count(x, y, z, item):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    return sum(int(m.group(2)) for m in re.finditer(r'id: "([^"]+)", Count: (\d+)b', r) if m.group(1) == item) + \
           sum(int(m.group(1)) for m in re.finditer(r'Count: (\d+)b, Slot: -?\d+b, id: "' + item + '"', r))
def put(x, z, tier): run([f"setblock {x} {Y} {z} air", f"setblock {x} {Y} {z} aof_industry:{tier}"])

run([f"forceload add {X-10} {Z-10} {X+50} {Z+20}", f"fill {X-6} {Y-1} {Z-6} {X+46} {Y+3} {Z+14} minecraft:air",
     f"fill {X-6} {Y-1} {Z-6} {X+46} {Y-1} {Z+14} minecraft:smooth_stone", "kill @e[type=item]"])
print("probe count format:", run([f"setblock {X+30} {Y} {Z} aof_industry:sorting_crate", f'data merge block {X+30} {Y} {Z} {{Items:[{{Slot:0b,id:"minecraft:dirt",Count:5b}}]}}', f"data get block {X+30} {Y} {Z} Items"])[-1])

# (a) two touching Iron-bound crates: the first full, 640 dirt in through its top face -> all of it lands in the second
put(X, Z, "iron_sorting_crate"); put(X + 1, Z, "iron_sorting_crate"); fill(X, Y, Z, 72)
r = run([f"aofi insert {X} {Y} {Z} minecraft:dirt 640"])[0]; print(r)
check(count(X + 1, Y, Z, "minecraft:dirt") == 640 and "left 0" in r, "depot: a full Iron-bound crate spills into its neighbour, count conserved")
# (a2) not full: dirt stays in the first crate
put(X, Z + 3, "iron_sorting_crate"); put(X + 1, Z + 3, "iron_sorting_crate")
run([f"aofi insert {X} {Y} {Z+3} minecraft:dirt 100"])
check(count(X, Y, Z + 3, "minecraft:dirt") == 100 and count(X + 1, Y, Z + 3, "minecraft:dirt") == 0, "depot: spills only when the crate is full")
# (b) a ring of four full crates: nothing fits, nothing is lost, no hang
for dx, dz in ((0, 0), (1, 0), (0, 1), (1, 1)):
    put(X + 6 + dx, Z + dz, "iron_sorting_crate"); fill(X + 6 + dx, Y, Z + dz, 72)
t = time.time(); r = run([f"aofi insert {X+6} {Y} {Z} minecraft:dirt 64"])[0]; print(r)
check("left 64" in r and time.time() - t < 5, "depot: a ring of full crates refuses the stack and returns")
# (d) a Wooden crate does not join
put(X + 12, Z, "iron_sorting_crate"); fill(X + 12, Y, Z, 72); put(X + 13, Z, "sorting_crate")
r = run([f"aofi insert {X+12} {Y} {Z} minecraft:dirt 64"])[0]
check("left 64" in r and count(X + 13, Y, Z, "minecraft:dirt") == 0, "depot: a Wooden crate is not part of the depot")
# (c) gatherer: three stacks 3 blocks away come in, one 6 away stays; with one Reach it comes too
gx, gz = X + 32, Z + 10
put(gx, gz, "emberbrass_sorting_crate"); run(["kill @e[type=item]"])
for i, (dx, item) in enumerate(((3, "minecraft:apple"), (-3, "minecraft:bread"), (2, "minecraft:carrot"), (6, "minecraft:emerald"))):
    run([f'summon item {gx+dx+0.5} {Y} {gz+0.5} {{Item:{{id:"{item}",Count:5b}},PickupDelay:0s}}'])
time.sleep(5)
got = [count(gx, Y, gz, i) for i in ("minecraft:apple", "minecraft:bread", "minecraft:carrot", "minecraft:emerald")]
print("gathered", got)
check(got[:3] == [5, 5, 5] and got[3] == 0, "gatherer: pulls items within 4 blocks, leaves the one 6 away")
run([f'data merge block {gx} {Y} {gz} {{Upgrades:[{{Slot:0b,id:"aof_industry:reach_upgrade",Count:1b}}]}}'])
time.sleep(4)
check(count(gx, Y, gz, "minecraft:emerald") == 5, "gatherer: one Reach upgrade widens it to 8 blocks")
sys.exit(1 if fails else 0)
