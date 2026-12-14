"""Mystical Bees phase 1 bench: do Thriving crops grow faster? Writes garden_growth.txt.
Two identical fields of 15 Iron crops from seed, each on farmland with a water row between its two crop rows.
Field T is kept Thriving with /mysticalbees tend (a matching Iron Bee visit) every 6000 game ticks; field H is left
Healthy. randomTickSpeed 30 speeds both up equally. Expected: Thriving takes about 1/1.5 of Healthy's time (+-15%),
since each growth has a 0.5 chance of one extra stage."""
import re, time, rcon
log = []
def run(*c):
    r = rcon.run(list(c))
    for a, b in zip(c, r): log.append(f"> {a}\n{b}")
    return r
def gametime(): return int(re.search(r"(\d+)", run("time query gametime")[0]).group(1))
def say(s): print(s); log.append("## " + s)

Y, CROP, MAXAGE = 120, "mysticalagriculture:iron_crop", 7
FIELDS = {"T": 0, "H": 24}
def spots(x0): return [(x0 + i, z) for z in (0, 2) for i in range(8)][:15]

run("forceload add -8 -8 48 16", "gamerule doDaylightCycle false", "time set noon", "weather clear 1000000",
    "gamerule randomTickSpeed 0", "kill @e[type=minecraft:item]")
for name, x0 in FIELDS.items():
    run(f"fill {x0 - 1} {Y - 2} -2 {x0 + 8} {Y + 3} 4 air", f"fill {x0 - 1} {Y - 2} -2 {x0 + 8} {Y - 2} 4 stone",
        f"fill {x0} {Y - 1} 0 {x0 + 7} {Y - 1} 2 farmland[moisture=7]", f"fill {x0} {Y - 1} 1 {x0 + 7} {Y - 1} 1 water")
    for x, z in spots(x0): run(f"setblock {x} {Y} {z} {CROP}[age=0]")

def tend():
    for x, z in spots(FIELDS["T"]): run(f"mysticalbees tend {x} {Y} {z} productivebees:iron")

def grown(x, z): return "passed" in run(f"execute if block {x} {Y} {z} {CROP}[age={MAXAGE}]")[0].lower()

tend()
run("gamerule randomTickSpeed 30")
start = gametime(); last_tend = start
done = {n: {} for n in FIELDS}
deadline = time.time() + 20 * 60
while time.time() < deadline and any(len(done[n]) < 15 for n in FIELDS):
    now = gametime()
    if now - last_tend >= 6000: tend(); last_tend = now
    for n, x0 in FIELDS.items():
        for x, z in spots(x0):
            if (x, z) not in done[n] and grown(x, z): done[n][(x, z)] = now - start
    time.sleep(2)
run("gamerule randomTickSpeed 3")

avg = {n: (sum(d.values()) / len(d) if d else float("nan")) for n, d in done.items()}
say(f"crops at max age: Thriving {len(done['T'])}/15, Healthy {len(done['H'])}/15")
say(f"average ticks seed to max age: Thriving {avg['T']:.0f}, Healthy {avg['H']:.0f}")
if done["T"] and done["H"]:
    ratio = avg["T"] / avg["H"]
    say(f"Thriving / Healthy = {ratio:.2f} (expected about {1 / 1.5:.2f}, pass if 0.57 to 0.77): {'PASS' if 0.57 <= ratio <= 0.77 else 'FAIL'}")
open(__file__.replace("garden_growth_scenario.py", "garden_growth.txt"), "w").write("\n".join(log) + "\n")
