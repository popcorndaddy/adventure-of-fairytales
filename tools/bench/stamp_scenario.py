"""Bench: the Stamp, ink and Leafy's keep-out rule (Task 7). Uses /leafy stamp (the same code as using a stamp)
and /aofi craftgrid (the real recipe manager). Usage: python3 stamp_scenario.py [seconds]"""
import re, sys, time
from rcon import run
from leafy_scenario import as_long, items

X, Y, Z = 0, 200, 80
WAIT = int(sys.argv[1]) if len(sys.argv) > 1 else 150
fails = 0
def check(ok, what):
    global fails; print(("PASS " if ok else "FAIL ") + what); fails += 0 if ok else 1
def count(x, y, z, item):
    r = run([f"data get block {x} {y} {z} Items"])[0]
    return sum(int(m.group(1)) for m in re.finditer(r'id: "' + item + r'", Count: (\d+)b', r))

# ---- recipes and ink use ----
r = run(["aofi craftgrid minecraft:ink_sac | minecraft:red_dye | minecraft:glass_bottle"])[0]; print(r)
check("aof_buddies:ink" in r and 'Colour:"red"' in r, "ink sac + red dye + glass bottle = red ink")
r = run(["aofi craftgrid minecraft:ink_sac | minecraft:red_dye"])[0]
check("aof_buddies" not in r, "ink sac + dye alone stays Book of Dragons' paintball recipe")
r = run(['aofi craftgrid aof_buddies:ink{Colour:"red"} | minecraft:glow_ink_sac'])[0]; print(r)
check('Glow:1b' in r and 'Colour:"red"' in r, "red ink + glow ink sac = glowing red ink")
r = run(['aofi craftgrid aof_buddies:stamp | aof_buddies:ink{Colour:"blue"}'])[0]; print(r)
check('Colour:"blue"' in r and "Left:64" in r, "stamp + blue ink = a blue stamp with 64 uses")
r = run(["aofi craftgrid minecraft:stick | - | - | minecraft:oak_slab"])[0]; print(r)
check("1xaof_buddies:stamp" in r, "stick over a wooden slab makes a stamp")

# ---- stamping, ink running down, dry stamp ----
B1, B2 = (X + 10, Y, Z), (X + 12, Y, Z)
run([f"forceload add {X-24} {Z-24} {X+24} {Z+24}", f"fill {X-12} {Y-1} {Z-8} {X+14} {Y-1} {Z+8} minecraft:smooth_stone",
     f"fill {X-12} {Y} {Z-8} {X+14} {Y+4} {Z+8} minecraft:air", "kill @e[type=aof_buddies:leafy_traveler]", "kill @e[type=item]",
     f"setblock {B1[0]} {Y} {Z} minecraft:barrel", f"setblock {B2[0]} {Y} {Z} minecraft:barrel"])
r = run([f"leafy stamp {B1[0]} {Y} {Z} north 8 8 blue 64"])[0]; print(r)
check("left 63" in r, "stamping a barrel uses one of 64 inks")
r = run([f"leafy stamp {B2[0]} {Y} {Z} north 0 15 red 0"])[0]; print(r)
check("dry" in r.lower(), "a dry stamp does nothing")
r = run(["leafy stamps"])[0]; print(r)
check(f"{B1[0]},{Y},{Z} north 8,8 blue" in r and f"{B2[0]},{Y},{Z}" not in r, "one mark, snapped to the grid, on the clicked face")
run([f"leafy stamp {B1[0]} {Y} {Z} up 0 0 green 64"])
r = run(["leafy stamps"])[0]; print(r)
check(f"{B1[0]},{Y},{Z} up 2,2 green" in r and f"{B1[0]},{Y},{Z} north" not in r, "stamping again moves the mark (clamped so it stays on the face)")
run([f"setblock {B1[0]} {Y} {Z} air"]); time.sleep(7)
r = run(["leafy stamps"])[0]; print(r)
check(f"{B1[0]},{Y},{Z}" not in r, "removing the container removes its mark")

# ---- Leafy leaves a stamped chest alone ----
cmds = [f"setblock {X-6} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(('minecraft:bread', 8), ('minecraft:apple', 4), ('minecraft:baked_potato', 6))}}} replace",
        f"setblock {X-3} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(('minecraft:bread', 8), ('minecraft:apple', 4), ('minecraft:baked_potato', 6), ('minecraft:cooked_cod', 3))}}} replace",
        f"setblock {X+3} {Y} {Z-3} minecraft:chest[facing=south]{{Items:{items(('minecraft:cooked_beef', 12), ('minecraft:iron_ingot', 5), ('minecraft:oak_planks', 30), ('minecraft:cobblestone', 30))}}} replace",
        f'summon aof_buddies:leafy_traveler {X} {Y} {Z} {{Owner:[I;1,2,3,4],PersistenceRequired:1b,LeafyMode:2,SortingCharm:1b,'
        f'Home:{as_long(X, Y, Z)}L,Backpack:{{id:"sophisticatedbackpacks:backpack",Count:1b}}}}']
run(cmds)
print(run([f"leafy stamp {X-3} {Y} {Z-3} south 8 10 yellow 64"])[0].strip())     # the bigger food chest: hands off
t0 = time.time()
while time.time() - t0 < WAIT:
    time.sleep(5)
    if count(X - 6, Y, Z - 3, "minecraft:cooked_beef") >= 12: break
beef_free, beef_stamped = count(X - 6, Y, Z - 3, "minecraft:cooked_beef"), count(X - 3, Y, Z - 3, "minecraft:cooked_beef")
cod = count(X - 3, Y, Z - 3, "minecraft:cooked_cod")
print(f"after {time.time()-t0:.0f}s: unstamped food chest beef={beef_free}, stamped beef={beef_stamped} cod={cod}")
check(beef_free == 12 and beef_stamped == 0, "Leafy puts food in the unstamped food chest, never the stamped one")
check(cod == 3, "Leafy takes nothing out of the stamped chest")
sys.exit(1 if fails else 0)
