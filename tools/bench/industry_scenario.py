"""Phase 2 bench proof for AOF: Storage and Industry. Writes industry_report.txt."""
import re, rcon
out = []
def run(*cmds):
    for c, r in zip(cmds, rcon.run(list(cmds))):
        out.append(f"> {c}\n{r}"); print(f"> {c}\n{r}")
    return r
# 1. ore counts in fresh terrain: an ordinary area, and the nearest mountain peaks
run("execute in minecraft:overworld positioned 400000 0 400000 run aofi count 4")
loc = run("execute in minecraft:overworld positioned 400000 100 400000 run locate biome minecraft:jagged_peaks")
m = re.search(r"\[(-?\d+), ~?(-?\d+|~), (-?\d+)\]", loc)
if m:
    x, z = m.group(1), m.group(3)
    run(f"execute in minecraft:overworld positioned {x} 100 {z} run aofi count 4")
# 2. press recipes: every one, then the no-doubling negatives
for spec in ["crushing_die raw_emberstone", "none ember_dust minecraft:coal", "none ember_dust minecraft:charcoal",
             "none 2*minecraft:copper_ingot minecraft:gold_ingot ember_dust", "none ember_dust minecraft:gold_ingot 2*minecraft:copper_ingot",
             "plate_die minecraft:iron_ingot", "plate_die emberbrass_ingot", "plate_die moonsilver_ingot",
             "gear_die 2*emberbrass_ingot", "wire_die moonsilver_ingot", "wire_die 2*moonsilver_wire",
             # must NOT match: no doubling, nothing eaten, wrong die
             "crushing_die minecraft:raw_iron", "crushing_die minecraft:raw_gold", "crushing_die minecraft:raw_copper", "crushing_die raw_moonsilver",
             "crushing_die minecraft:iron_ingot", "crushing_die raw_emberstone minecraft:dirt", "plate_die raw_emberstone",
             "none raw_emberstone", "gear_die emberbrass_ingot", "none ember_dust", "crushing_die ember_dust minecraft:coal",
             "none minecraft:copper_ingot minecraft:gold_ingot ember_dust"]:
    run("aofi press " + spec)
# 3. fuel
for it in ["ember_charge", "minecraft:coal", "raw_emberstone", "ember_dust"]: run("aofi burn " + it)
# 4. drops
for b in ["emberstone_ore", "deepslate_emberstone_ore", "moonsilver_ore", "minecraft:iron_ore"]:
    for mode in ["plain", "fortune", "silk"]: run(f"aofi loot {b} {mode} 2000")
# 5. smelting
run("execute in minecraft:overworld run recipe give @a aof_industry:moonsilver_ingot_from_smelting")
open("industry_report.txt", "w").write("\n".join(out) + "\n")
