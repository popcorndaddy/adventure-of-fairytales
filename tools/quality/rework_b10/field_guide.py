"""Rework batch 10: brings the Field Guide up to date with batches 1 to 9. The book's json under
mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us is the source of truth (the old tools/mb_book.py
generator is deleted: it rebuilt the pre-rework book). This script removes the pages for cut things, writes the new
chapters and rewrites the pages whose rules changed. Infusion pages are read from the recipe files, so they can't drift.
Text follows docs/writing-standard.md: plain, informational, laid out like the big mods' guides.
    python3 field_guide.py"""
import json, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
BOOK = ROOT / "mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us"
REC = ROOT / "mysticalbees-mod/res/data/mysticalbees/recipes"
MA = "mysticalagriculture"

def W(rel, obj):
    p = BOOK / rel; p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=1, ensure_ascii=False) + "\n")

def cat(cid, name, desc, icon, n):
    W(f"categories/{cid}.json", {"name": name, "description": desc, "icon": icon, "sortnum": n})

def entry(c, eid, name, icon, n, pages, **kw):
    home = "bees" if c == "worlds" else c          # see the note at the Other Worlds part
    if c == "worlds": n += 40
    W(f"entries/{c}/{eid}.json", {"name": name, "icon": icon, "category": f"mysticalbees:{home}", "sortnum": n, "pages": pages, **kw})

def text(t, title=None):
    p = {"type": "patchouli:text", "text": t}
    if title: p["title"] = title
    return p

def spot(item, t, title=None):
    p = {"type": "patchouli:spotlight", "item": item, "text": t, "link_recipe": True}
    if title: p["title"] = title
    return p

def craft(r, t=None, r2=None, title=None):
    p = {"type": "patchouli:crafting", "recipe": "mysticalbees:" + r}
    if r2: p["recipe2"] = "mysticalbees:" + r2
    if t: p["text"] = t
    if title: p["title"] = title
    return p

def ing(i):
    if "item" in i: return i["item"]
    if "tag" in i: return "#" + i["tag"]
    return ""

def infusion(rel, header, t=""):
    """An Infusion Altar page drawn from the recipe file itself."""
    j = json.loads((REC / rel).read_text())
    p = {"type": "mysticalbees:infusion", "header": header, "center": ing(j["input"]), "output": j["result"]["item"], "text": t}
    for k, i in enumerate(j["ingredients"]): p[f"i{k + 1}"] = ing(i)
    return p

def gone(*rels):
    for r in rels:
        p = BOOK / r
        if p.is_dir(): shutil.rmtree(p)
        elif p.exists(): p.unlink()

def link(path, words): return f"$(l:mysticalbees:{path}){words}$(/l)"
B = lambda s: f"$(bold){s}$()"

# ------------------------------------------------------------------ cut: crossing, the cultivars chapter, Heirloom Seeds
gone("categories/cultivars.json", "entries/cultivars", "entries/cross/crossing.json", "entries/cross/sovereign.json",
     "entries/cross/warding.json", "entries/garden/heirloom.json")

# ------------------------------------------------------------------ Hybrid Crops (replaces Cultivars)
cat("hybrids", "Hybrid Crops", "Mystical Agriculture crops of our own, made on the Infusion Altar, and the Hive Altar.", f"{MA}:honeybloom_seeds", 4)
entry("hybrids", "about", "Hybrid Crops", f"{MA}:honeybloom_seeds", 0, [
    text(f"Hybrid crops are {B('Mystical Agriculture crops')} that this mod adds. Their seeds are made on the "
         f"$(item)Infusion Altar$() the way Mystical Agriculture makes its own: a $(item)Prosperity Seed Base$() in the middle, "
         f"4 of the tier's essence around it, and 2 of each parent's essence.", "Hybrid Crops"),
    text(f"$(li){B('Honeybloom')}: the first one, at Prudentium.$(li){B('Set hybrids')}: one for each armour set, at Imperium."
         f"$(li){B('Crown')}: the top one, at Supremium.$(li){B('Side hybrids')}: Goldengrain, Witchbloom and Skybloom lead into "
         f"other mods, at Tertium.$(br2)A Thriving hybrid harvest can drop its {B('pollen')}, which goes into that hybrid's next step.",
         "The Ladder")])
entry("hybrids", "honeybloom", "Honeybloom", f"{MA}:honeybloom_seeds", 1, [
    infusion("infusion/honeybloom_seeds.json", "Honeybloom Seeds", "Inferium Essence and Bloom Pollen around Prudentium."),
    text(f"Its essence feeds the Nursery Bee and goes into the {link('hybrids/crown', 'Crown seeds')}.$(br2)A Thriving "
         f"Honeybloom harvest can drop {B('Bloom Pollen')}, and Bloom Pollen from {link('pollination/bloom', 'pollination')} is "
         f"most common on Honeybloom.", "Uses"),
    text(f"The {B('Nursery Bee')} (made by breeding, see JEI) works Honeybloom crops. Its comb gives "
         f"{B('Nursery Wax')}, which seals the shields and goes into the shrine's jar.", "The Nursery Bee")])
SETS = [("stormbloom", "Stormbloom", "Air and Redstone", "Charged", "Stormforged"),
        ("cinderbloom", "Cinderbloom", "Fire and Nether", "Smoulder", "Emberforged"),
        ("rimebloom", "Rimebloom", "Ice and Water", "Hoarfrost", "Frostforged"),
        ("mossbloom", "Mossbloom", "Nature and Wood", "Moss", "Verdantforged"),
        ("duskshade", "Duskshade", "Soulium and Zombie", "Dusk", "Soulforged")]
pages = [text(f"Each armour set has its own hybrid, made at {B('Imperium')} from two Mystical Agriculture parents. A Thriving "
              f"harvest can drop the set's pollen. The essence goes into the set's shrine ritual and shield, and the pollen into "
              f"its ingot.", "Set Hybrids")]
for crop, name, parents, pollen, setname in SETS:
    pages.append(infusion(f"infusion/{crop}_seeds.json", f"{name} Seeds", f"{parents} Essence. Pollen: {pollen}. Set: {setname}."))
entry("hybrids", "sets", "Set Hybrids", f"{MA}:stormbloom_seeds", 2, pages)
entry("hybrids", "crown", "Crown", f"{MA}:crownflower_seeds", 3, [
    infusion("infusion/crownflower_seeds.json", "Crown Seeds", "Honeybloom Essence and any set hybrid's essence around Supremium."),
    text(f"{B('Crown Essence')} goes into every set ingot and the {link('hybrids/hive_altar', 'Hive Altar Core')}.$(br2)"
         f"Bloom Bees working within 6 blocks of a Crown crop add 10% to its Thriving extra-essence chance.", "Crown Essence")])
pages = [text("Three hybrids lead into other mods. They are made at {0} and need their mod installed.".format(B("Tertium")), "Side Hybrids")]
for crop, name, mod, out in (("goldengrain", "Goldengrain", "Farmer's Delight", "Straw, Canvas, Rich Soil and Rice"),
                             ("witchbloom", "Witchbloom", "Hexerei", "its four herbs and Selenite Shards"),
                             ("skybloom", "Skybloom", "The Aether", "Zanite Gemstones and Golden Amber")):
    pages.append(infusion(f"infusion/{crop}_seeds.json", f"{name} Seeds", f"{mod}: its essence makes {out}."))
pages.append(craft("essence/goldengrain_straw", None, "essence/goldengrain_rich_soil", "Goldengrain Essence"))
pages.append(craft("essence/witchbloom_mandrake_flowers", None, "essence/witchbloom_selenite_shard", "Witchbloom Essence"))
pages.append(craft("essence/skybloom_zanite_gemstone", None, "essence/skybloom_golden_amber", "Skybloom Essence"))
entry("hybrids", "side", "Side Hybrids", f"{MA}:goldengrain_seeds", 4, pages)
entry("hybrids", "hive_altar", "The Hive Altar", "mysticalbees:hive_altar_core", 5, [
    craft("hive_altar_core", "4 Crown Essence round a Nether Star, Imperium Essence in the corners.", title="Hive Altar Core"),
    text(f"Put the offering on a finished $(item)Infusion Altar$()'s pedestals: {B('Imperium Essence')} on the four sides, "
         f"{B('Ancient Wax')} and {B('honeycomb blocks')} between them. Right-click the altar with the Core. Over 8 seconds the "
         f"altar and pedestals reshape into a Hive Altar. One of each offering is used.", "Upgrading"),
    text(f"The altar and each pedestal hold a {B('whole stack')}. Start it as before (redstone or the $(item)Wand$()) and it "
         f"runs {B('up to 8')} of one infusion at once, as many as the smallest stack allows, in the time of one.$(br2)"
         f"Right-click with a stack to set it down or add to it, and with an empty hand to take it back.", "8 at Once"),
    text(f"The {B('Awakened Hive Altar')} runs {B('16')} at once in half the time. Two ways to make it, the same cost:$(li)Right-click "
         f"a Hive Altar holding a Sempiternal Sanctum Essence, with the ingredients of Mystical Agriculture's Awakening Altar "
         f"on the pedestals, one each.$(li)Right-click an Awakening Altar with a Hive Altar Core, a Sanctum Essence on the altar "
         f"and the Hive offering round the ring.", "Awakened"),
    text("Breaking an upgraded block gives back what it was made from.", "Taking It Apart")])
print("part 1")

# ------------------------------------------------------------------ helpers for editing entries that stay
def load(rel): return json.loads((BOOK / "entries" / rel).read_text())
def save(rel, j): W("entries/" + rel, j)
def page(rel, i, new):
    j = load(rel); j["pages"][i] = new; save(rel, j)
def drop(rel, *idx):
    j = load(rel); j["pages"] = [p for k, p in enumerate(j["pages"]) if k not in idx]; save(rel, j)
def add(rel, *new):
    j = load(rel); j["pages"].extend(new); save(rel, j)

# ------------------------------------------------------------------ Hive Jobs (batch 1): the rules every job keeps
cat("jobs", "Hive Jobs", "What our bees do around their hives, and the rules every job follows.", "productivebees:advanced_oak_beehive", 2)
entry("jobs", "rules", "How Jobs Work", "productivebees:advanced_oak_beehive", 0, [
    text(f"Most of our bees have a {B('job')}: something they do around their hive while they're out working. A job only runs "
         f"while the bees are {B('content or eased')} (see {link('bees/neighbours', 'Neighbours')}), and only in their working hours.", "Jobs"),
    text(f"Hives never stack: two hives with the same job close together take turns, so a second hive of the same bee on the "
         f"same spot does nothing extra. Spread your hives out instead.$(br2)Guard jobs (Glow, Deepslate) last through the night "
         f"once the bees have worked that day.", "Taking Turns")])
entry("jobs", "wild", "Wild Bee Jobs", "mysticalbees:meadow_nest", 1, [
    text(f"$(li){B('Meadow')}: tends crops toward Thriving.$(li){B('Bloom')}: plants the biome's own flowers, greens dirt, helps saplings."
         f"$(li){B('Glow')}: ripens cave vines and stops hostile mobs spawning within 6 blocks.$(li){B('Rime')}: fills a cauldron "
         f"with powder snow and freezes open still water (never water beside farmland).", "Wild Bees"),
    text(f"$(li){B('Cinder')}: melts snow and ice, warms hot-loving bees' hives within 5 and cooks dropped food within 4."
         f"$(li){B('Grave')}: ripens nether wart; undead that die near the hive drop Soul Wax 1 time in 4.$(li){B('Echo')}: sculk "
         f"sensors, shriekers and wardens within 8 hear nothing.$(li){B('Moon')}: calms nearby hives at night.", "Wild Bees"),
    text(f"$(li){B('Thunder')}: in any rain, lightning strikes the nearest hostile mob within 8.$(li){B('Ember')}: hostile mobs "
         f"near the hive catch fire.$(li){B('Frost')}: slows hostile mobs within 6.$(li){B('Grove')}: roots hold hostile mobs "
         f"within 6 and thorns prick them.$(li){B('Wraith')}: hostile mobs within 8 glow and are weakened.$(br2)Guards never touch "
         f"players, pets or villagers.", "Guards")])
entry("jobs", "crop", "Crop Bee Jobs", f"{MA}:inferium_essence", 2, [
    text(f"Our Mystical Agriculture bees work with your farm rather than replacing it. Each helps within {B('6 blocks')} of its "
         f"hive, and its comb gives one essence about 1 time in 5.", "Crop Bees"),
    text(f"$(li){B('Cow, Pig, Chicken, Sheep, Rabbit, Turtle')}: animals near the hive grow up and breed again about twice as fast. "
         f"Chickens lay twice as often, sheep regrow wool faster, turtle eggs hatch sooner.$(li){B('Cow, Pig, Rabbit')}: kills "
         f"near the hive often drop extra. Milking may fill a second bucket.", "Animals"),
    text(f"$(li){B('Squid')}: fishing nearby sometimes brings up extra treasure.$(li){B('Fish')}: hooks nearby bite twice as fast."
         f"$(li){B('Earth')}: farmland stays wet.$(li){B('Dirt')}: composters fill faster.$(li){B('Nature')}: saplings grow faster; "
         f"leaves drop more saplings and apples.$(li){B('Honey')}: beehives nearby fill with honey faster.", "Farm"),
    text(f"$(li){B('Mystical Flower')}: other hives nearby find flowers sooner.$(li){B('Air')}: dropped items drift to the hive "
         f"and fall into the container under it.$(li){B('Fire')}: raw food dropped nearby comes out cooked.$(li){B('Deepslate')}: "
         f"explosions break no blocks near the hive.$(li){B('Nether, Nether Quartz')}: fungi, Nether crops and budding amethyst "
         f"grow faster.$(li){B('Spider')}: webs Bee Silk round hostile mobs.", "Everything Else")])

# ------------------------------------------------------------------ the wild bee pages whose jobs or origins changed
page("bees/bloom.json", 2, text("Near its hive (up to 5 blocks away) a Bloom Bee plants the biome's own small flowers, turns bare "
     "dirt into grass and now and then helps a sapling grow a step.", "Its Job"))
page("bees/glow.json", 2, text("Near its hive (up to 6 blocks away) a Glow Bee ripens cave vines, so they grow glow berries, and "
     "no hostile mob spawns on its own within 6 blocks.", "Its Job"))
page("bees/rime.json", 3, text("Put a cauldron beside or under a Rime Bee's hive and the bees fill it with powder snow, one level "
     "at a time. They also freeze open still water near the hive, but never water beside farmland.", "Its Job"))
page("bees/rime.json", 6, text(f"A Rime Bee is the base of the {link('shrine/rituals', 'Frost ritual')} at the shrine, which makes "
     f"a {link('bees/frost', 'Frost Bee')}.", "Something Colder"))
page("bees/cinder.json", 3, text("Near its hive (up to 5 blocks away) a Cinder Bee clears snow and melts ice, warms the hives of "
     "heat-loving bees within 5 blocks, and cooks raw food dropped within 4 blocks.", "Its Job"))
page("bees/grave.json", 2, text("Nether wart near its hive (up to 6 blocks away) grows a stage now and then, and undead mobs that "
     "die within 6 blocks drop Soul Wax 1 time in 4.", "Its Job"))
page("bees/frost.json", 0, {**load("bees/frost.json")["pages"][0], "text": f"Never found wild except in its own rare nests "
     f"(Twilight Forest snowy forests and glaciers, Aquamirae's Ice Maze). Otherwise it's made from a Rime Bee by the "
     f"{link('shrine/rituals', 'Frost ritual')}. Its flowers are the Frost Bloom, packed ice and blue ice."})
j = load("bees/ember.json")
j["pages"][0] = {**j["pages"][0], "text": "A fierce bee of the Nether. Its flowers are the Emberbell, magma blocks and nether wart. It likes the heat."}
j["pages"][1] = text(f"Ember Bees nest in basalt deltas. Otherwise one is made from a Cinder Bee by the "
                     f"{link('shrine/rituals', 'Ember ritual')} at the shrine.", "Finding One")
j["pages"][2] = text("Hostile mobs that come near an Ember Bee's hive catch fire. Players and pets never do.", "Its Job")
save("bees/ember.json", j)
j = load("bees/thunder.json")
j["pages"][0] = {**j["pages"][0], "text": f"A bee that rides the storm. Its only flower is the Stormbloom. It's made from a Gale Bee "
                 f"by the {link('shrine/rituals', 'Thunder ritual')}."}
j["pages"][1] = text(f"A Gale Bee in a Bee Cage is the base of the {link('shrine/rituals', 'Thunder ritual')} at the shrine. "
                     f"The finished cage holds a Thunder Bee with the Gale Bee's genes and name.", "Finding One")
j["pages"][3] = text("In any rain, a hive of Thunder Bees guards itself: lightning hits the nearest hostile mob within 8 blocks, "
                     "about once every 5 seconds. The bolt starts no fires, and players, pets and villagers are never hit.", "Its Job")
save("bees/thunder.json", j)
page("bees/gale.json", 2, text(f"A Gale Bee's hive works twice as fast in a thunderstorm.$(br2)A Gale Bee is the base of the "
     f"{link('shrine/rituals', 'Thunder ritual')}, which makes a {link('bees/thunder', 'Thunder Bee')}.", "Storms"))
print("part 2")

# ------------------------------------------------------------------ the garden (batch 1): any crop, the Mister, the three-hook post
page("garden/vanilla.json", 0, text("Bees tend $(bold)every farm crop$(): wheat, carrots, potatoes, beetroot, melon and pumpkin "
     "stems, and any other mod's crop that grows in stages. Two visits make one grow faster for 10 minutes, like a Thriving "
     "Mystical Agriculture crop. They give no extra essence, since they have none.", "Everyday Crops"))
j = load("garden/thriving.json")
j["pages"] = j["pages"][:3] + [text(f"Inside a {B('Mister')}'s patch, Thriving lasts {B('twice as long')} and a Thriving crop "
    f"gets one more growth roll in 7. The crops still need bees to become Thriving.", "The Mister")]
save("garden/thriving.json", j)
cat("cross", "Garden Posts and Charms", "The Garden Post, its three charms, and the hybrid pollens.", "mysticalbees:garden_post", 3)
j = load("cross/post.json")
j["pages"][0] = text(f"A Garden Post has {B('three hooks')}, one for each kind of charm: {B('growth')} (the front), "
                     f"{B('Thriving')} (the side to its right) and {B('harvest')} (the other side). Charms help every crop round "
                     f"the post and never wear out.", "What It's For")
j["pages"][2] = text("$(li)Right-click with a charm to hang it on its hook.$(li)Right-click with an empty hand to take back the "
                     "newest charm.$(li)A hook holds one charm.$(li)Breaking the post drops its charms.", "Using It")
j["pages"][4] = text("$(li)Growth: Honeycomb Wreath and Greater Wreath, Season, Orchard, Reed, Herbalist's and Shepherd's Charms."
                     "$(li)Thriving: Bloom Bundle and Greater Bloom Bundle.$(li)Harvest: the Essence Charms and the Rich Soil "
                     "Charm.", "The Charms")
save("cross/post.json", j)
j = load("cross/charms.json")
j["pages"] = j["pages"][:6] + [
    text(f"$(li){B('Greater Honeycomb Wreath')}: 40% for an extra stage.$(li){B('Greater Bloom Bundle')}: Thriving lasts twice "
         f"as long.$(li){B('Season Charm')}: crops grow out of season with Serene Seasons.$(li){B('Orchard, Reed, Herbalist')}'s: "
         f"fruit trees and bushes, reeds and canes, herbs grow faster.", "More Charms"),
    text(f"$(li){B('Shepherd')}'s: animals in range grow up and breed again sooner.$(li){B('Rich Soil')}: Farmer's Delight crops "
         f"can drop an extra harvest, and Rich Soil spreads to the farmland round it.$(br2)JEI lists each charm's hook and numbers.",
         "More Charms")]
save("cross/charms.json", j)
page("cross/charged.json", 0, {**load("cross/charged.json")["pages"][0], "text": "Thriving $(item)Stormbloom$() crops can drop "
     "it at harvest. It goes into the Stormforged Ingot, charges Growth Accelerators, and with redstone and gunpowder makes 4 "
     "Storm Charges for Stormcharged Arrows, which fire from any bow."})
for i, (crop, pol, ingot) in enumerate((("Cinderbloom", "Smoulder", "Emberforged"), ("Rimebloom", "Hoarfrost", "Frostforged"),
                                        ("Mossbloom", "Moss", "Verdantforged"), ("Duskshade", "Dusk", "Soulforged"))):
    page("cross/set_pollens.json", i, {**load("cross/set_pollens.json")["pages"][i], "text": f"Thriving $(item){crop}$() can drop it "
         f"at harvest. Two go into the {ingot} Ingot."})
page("combos/storm.json", 0, text("In a thunderstorm, every Thriving crop within 8 blocks of a working Thunder Bee hive grows a "
     "stage every minute.$(br2)About one minute in four, a harmless bolt (no fire, no damage) strikes one of those crops and leaves "
     "Charged Pollen.", "Storm-Fed Field"))
page("pollination/bloom.json", 1, {**load("pollination/bloom.json")["pages"][1], "text": "On $(item)Honeybloom$() crops the chance "
     "goes up to $(bold)40%$().$(br2)Bloom Pollen goes into the Honeybloom seeds and the Bloom Bundle, so keep a hive of regular "
     "bees next to an Inferium farm."})

# ------------------------------------------------------------------ Ancient Bee (batch 3 and 9) and the bee list
j = load("bees/ancient.json")
j["pages"][1] = {**j["pages"][1], "text": "Brushing suspicious sand and gravel in desert temples, desert wells and trail ruins (and "
                 "Better Archeology's digs) now and then knocks a piece of Ancient Amber loose, beside the find. Mining amber in "
                 "Alex's Caves' Primordial Caves sometimes gives a piece too."}
j["pages"][2] = {**j["pages"][2], "text": f"On the Infusion Altar (or the {link('hybrids/hive_altar', 'Hive Altar')}), the amber "
                 f"gives a Bee Cage with an Ancient Bee inside."}
j["pages"][4] = {**j["pages"][4], "text": "1 to 3 clay, Ancient Wax, a pottery sherd about 1 time in 7, and Torchflower seeds and "
                 "Pitcher Pods now and then, plus honey and wax. With Better Archeology, its artifact shards and now and then an "
                 "unidentified artifact."}
j["pages"][5] = spot("mysticalbees:ancient_wax", f"Goes into the {link('shrine/shrine', 'shrine')}'s core, pillars and crystals, "
                     f"the Hive Altar upgrade and the Ancient tonic.", "Ancient Wax")
save("bees/ancient.json", j)
page("bees/list.json", 0, text(f"Productive Bees has bees for most resources, but some Mystical Agriculture crops had none. This mod "
     f"adds a bee for each of those crops, the {link('hybrids/honeybloom', 'Nursery Bee')}, wild bees with nests in the world, "
     f"bees made at the {link('shrine/shrine', 'shrine')}, seven {link('dragons/bees', 'Dragon Bees')} and six "
     f"{link('worlds/fillers', 'filler bees')} for the other worlds.", "Our Bees"))
page("bees/list.json", 1, text(f"$(li)Wild bees live in nests; some turn up as {link('bees/swarms', 'swarms')}.$(li)The Thunder, "
     f"Ember, Frost, Grove and Wraith Bees are made by {link('shrine/rituals', 'rituals')}, and also have rare nests of their "
     f"own.$(li)Crop bees are bred; each uses its own crop as its flower.$(li)Wild bees like a climate; see "
     f"{link('bees/climate', 'Climate')}.", "Good to Know"))
entry("bees", "grove", "Grove Bee", "mysticalbees:grove_comb", 30, [
    {"type": "patchouli:entity", "entity": "mysticalbees:grove_bee", "name": "Grove Bee", "scale": 1.0,
     "text": "A quiet bee of old roots. Made from a Bloom Bee by the Grove ritual, and now and then found in nests on lush cave ceilings."},
    text("Hostile mobs within 6 blocks of its hive are held by roots for a moment and take a prick of thorn damage, every 3 "
         "seconds. Players and pets are left alone.", "Its Job"),
    spot("mysticalbees:verdant_essence", "Its comb gives Verdant Essence, which goes into the Verdantforged Ingot.", "Verdant Essence")])
entry("bees", "wraith", "Wraith Bee", "mysticalbees:wraith_comb", 31, [
    {"type": "patchouli:entity", "entity": "mysticalbees:wraith_bee", "name": "Wraith Bee", "scale": 1.0,
     "text": "A pale bee of the soul sand valleys. Made from a Grave Bee by the Wraith ritual, and now and then found in nests there."},
    text("Hostile mobs within 8 blocks of its hive glow and are weakened while they stay near.", "Its Job"),
    spot("mysticalbees:soul_essence", "Its comb gives Soul Essence, which goes into the Soulforged Ingot.", "Soul Essence")])
print("part 3")

# ------------------------------------------------------------------ the Shrine (batch 3 and 6)
cat("shrine", "The Bee Shrine", "A shrine where a caged bee is changed by a ritual into one of the rare bees.", "mysticalbees:shrine_core", 5)
row = lambda *s: list(s)
SHRINE = {"mapping": {"C": "mysticalbees:shrine_crystal[glow=rest]", "S": "aether:blue_aercloud",
                      "P": "mysticalbees:shrine_pillar[half=upper]", "p": "mysticalbees:shrine_pillar[half=lower]",
                      "K": "mysticalbees:shrine_core[half=upper]", "0": "mysticalbees:shrine_core[half=lower]",
                      "B": "mysticalbees:honey_bowl", "F": "mysticalbees:shrine_flagstone"},
          "pattern": [row("C     C", "       ", "       ", "       ", "       ", "       ", "C     C"),
                      row("S     S", "       ", "       ", "       ", "       ", "       ", "S     S"),
                      row("P     P", "       ", "       ", "   K   ", "       ", "       ", "P     P"),
                      row("p  B  p", "       ", "       ", "B  0  B", "       ", "       ", "p  B  p"),
                      row("FFFFFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF")],
          "symmetrical": False}
entry("shrine", "shrine", "Building the Shrine", "mysticalbees:shrine_core", 0, [
    {"type": "patchouli:multiblock", "name": "The Shrine", "multiblock": SHRINE, "enable_visualize": True,
     "text": "A 7 by 7 floor of Shrine Flagstone, the two-high Shrine Core in the middle, a Shrine Pillar on each corner with the "
             "ritual's block and a Shrine Crystal on top, and a Honey Bowl in the middle of each side."},
    text("Hold the Shrine Core to see the outline of the whole shrine; it stays until every block is placed. The core never "
         "places blocks for you.$(br2)The block on the pillars depends on the ritual (the picture shows the Thunder one).", "The Outline"),
    craft("shrine/shrine_core", None, "shrine/shrine_pillar", "Its Blocks"),
    craft("shrine/shrine_crystal", None, "shrine/honey_bowl")])
RITUALS = [("Thunder", "Gale", "Stormbloom", "Lightning", "the Aether's Blue Aercloud"),
           ("Ember", "Cinder", "Cinderbloom", "Fire", "Ice and Fire's Dragonforge Fire Bricks"),
           ("Frost", "Rime", "Rimebloom", "Ice", "the Twilight Forest's Aurora Block"),
           ("Grove", "Bloom", "Mossbloom", "Nature", "the Twilight Forest's root blocks"),
           ("Wraith", "Grave", "Duskshade", "Blood", "Deeper and Darker's Sculk Stone")]
pages = [text(f"$(li)Right-click the core with a Bee Cage holding the base bee, then with {B('2 Nursery Wax')}.$(li)Put one "
              f"ingredient in each bowl: {B('4')} of the ritual's hybrid essence, {B('4 Tertium Essence')}, the {B('rune')} "
              f"(Iron's Spells) and {B('1 Royal Jelly')}.$(li)Right-click the core with an empty hand.", "A Ritual"),
         text("The ritual plays for about 8 seconds. When it ends the cage holds the new bee, with the old bee's genes and name. "
              "The ingredients are used up; the pillar blocks and crystals stay.", "What Happens")]
for name, base, crop, rune, block in RITUALS:
    pages.append(text(f"Base: {base} Bee. Bowls: 4 {crop} Essence, 4 Tertium, a {rune} Rune, Royal Jelly. Pillars: {block}.",
                      f"{name} Bee"))
pages.append(text("Each ritual makes its bee's rare look-alike four times as likely when the moment is right: the Thunder ritual "
                  "in a storm with a lightning rod by the shrine, Ember in the Nether, Frost in December, Grove in spring, "
                  "Wraith at night with soul fire near.", "Good Timing"))
entry("shrine", "rituals", "The Five Rituals", "mysticalbees:honey_bowl", 1, pages)
DR = [("Fire", "Ember", "Fire"), ("Ice", "Frost", "Ice"), ("Lightning", "Thunder", "Lightning"), ("Dune", "Ancient", "Protection"),
      ("Astral", "Moon", "Ender"), ("Thorn", "Grove", "Nature"), ("Umbral", "Echo", "Evocation")]
entry("shrine", "dragon_rituals", "The Dragon Rituals", "iceandfire:dragon_bone_block", 2, [
    text(f"Seven more rituals make the {link('dragons/bees', 'Dragon Bees')}. They work like the others, with three changes: "
         f"one bowl holds {B('4 of that dragon')}'s blood instead of hybrid essence, the pillars carry Ice and Fire's "
         f"{B('Dragon Bone Blocks')}, and the rune follows the dragon.", "Dragon Rituals"),
    text("$(li)" + "$(li)".join(f"{d}: from a {b} Bee, {r} Rune" for d, b, r in DR), "Which Bee, Which Rune")])

# ------------------------------------------------------------------ Dragons (batch 5 and 6)
cat("dragons", "Dragon Bees", "Seven bees for Ice and Fire's dragons, their nests, flowers and uses, and the dragon upgrades.", "mysticalbees:fire_dragon_comb", 6)
entry("dragons", "bees", "The Dragon Bees", "mysticalbees:fire_dragon_comb", 0, [
    {"type": "patchouli:entity", "entity": "mysticalbees:fire_dragon_bee", "name": "Fire Dragon Bee", "scale": 1.0,
     "text": "One for each dragon: Fire, Ice, Lightning, Dune, Astral, Thorn and Umbral. Little dragons with bone horns, made by a Dragon ritual or caught from a dragon's nest."},
    text("Each one's comb gives its {0} about 3 times in 5. The Dune Bee's sometimes gives Ancient Amber, and the Astral Bee's "
         "Moonsilver nuggets with Storage and Industry. The Fire Dragon Bee can't burn.".format(B("dragon essence")), "Combs"),
    text("About one new Dragon Bee in 200, of any kind, wears a tiny gold crown.", "A Rumour")])
entry("dragons", "nests", "Dragon Bee Nests", "mysticalbees:fire_dragon_nest", 1, [
    text(f"A sleeping wild {B('stage 5')} dragon has one Dragon Bee Nest a few blocks from it. Come within 6 blocks and the "
         f"dragon wakes. A stage 5 dragon you slay drops its nest with 1 or 2 bees inside.$(br2)Dragons can't break these nests.", "Finding One"),
    text(f"A {B('Seeker Bee')} (that dragon's essence, honeycomb and an ender pearl) flies like an Eye of Ender toward the nearest "
         f"stage 5 dragon of its kind that has been seen, or else toward that dragon's kind of land, within 2000 blocks. It is "
         f"lost one time in five. If there's nowhere to go, it says so and isn't used.", "Seeker Bees")])
entry("dragons", "blooms", "Dragonblooms and Essence", "mysticalbees:fire_dragonbloom_seeds", 2, [
    text("Each Dragon Bee's flower is its Dragonbloom. 4 wheat seeds and one of that dragon's scales make 4 seeds. A grown one "
         "drops more seeds and, half the time, its essence.", "Dragonblooms"),
    text("$(li)Dragonforge bricks from 2 scales and 4 essence instead of 5 scale blocks.$(li)Dragon Meal from any dragon essence, 2 "
         "bone meal and a bone.$(li)Seeker Bees.$(li)The Dragon tonics: that dragon's breath can't hurt you for a minute.", "Uses")])
entry("dragons", "templates", "Dragon Upgrades", "mysticalbees:fire_dragon_upgrade_smithing_template", 3, [
    text(f"Half the dragon hoard chests (the caves, or the Thorn roost) hold that dragon's {B('Upgrade Template')}. 7 diamonds, "
         f"the template and one of the dragon's scales make 2.", "Templates"),
    text(f"At a smithing table: the template, a set armour piece of the same dragon and that dragon's dragonsteel ingot. The piece "
         f"keeps its enchantments and gains the upgrade:$(li){B('15%')} more gauge from every kill.$(li){B('25%')} less damage "
         f"from that dragon's breath. Four upgraded pieces take none.", "Upgrading"),
    text("The Dune and Astral templates fit a piece of any set: that set then counts a desert (Dune) or the night (Astral) as "
         "its own place for kills. They give no 15%.", "Dune and Astral")])
print("part 4")

# ------------------------------------------------------------------ the five sets (batch 2 and 5): stats, ingots, gauges, shields
SETS5 = {  # dir: (name, gauge, gauge file, its page, place, lean, dragon, bee, shield file, shield name)
    "stormforged": ("Stormforged", "Charge", "charge.json", 0, "in the rain", "+15% speed", "Lightning", "Thunder Bees", "bulwark.json", "Stormforged Bulwark"),
    "emberforged": ("Emberforged", "Heat", "heat.json", 0, "in the Nether", "+10% attack damage", "Fire", "Ember Bees", "shield.json", "Hearth Shield"),
    "frostforged": ("Frostforged", "Frost", "chill.json", 1, "while snow is falling", "+2 armour and +2 toughness", "Ice", "Frost Bees", "shield.json", "Glacier Ward"),
    "verdantforged": ("Verdantforged", "Bloom", "bloom.json", 0, "in daylight under open sky", "+2 hearts", "Thorn", "Grove Bees", "shield.json", "Bramble Ward"),
    "soulforged": ("Soulforged", "Souls", "souls.json", 0, "at night", "+10% spell power (Iron's Spells)", "Umbral", "Wraith Bees", "ward.json", "Bone Ward"),
}
for d, (name, gauge, gfile, gi, place, lean, dragon, bee, sfile, sname) in SETS5.items():
    j = load(f"{d}/armor.json")
    j["pages"][0] = {**j["pages"][0], "text": f"Helmet 8, chestplate 13, leggings 11, boots 8 armour (40), toughness 7 a piece (28) "
                     f"and 15% knockback resistance a piece (60%). Never breaks. Each piece adds {B('1 heart')} and 10% less magic "
                     f"damage. Enchant it as you like."}
    j["pages"][1] = text(f"On top of the shared stats, a full set gives {B(lean)}, a quarter of it a piece.$(br2)With Iron's Spells: "
                         f"+125 mana and +5% to the set's school a piece. With Ars Nouveau: +50 mana a piece.", "Its Lean")
    save(f"{d}/armor.json", j)
    j = load(f"{d}/ingot.json")
    ing_file = f"infusion/{d}_ingot.json"
    j["pages"][0] = infusion(ing_file, f"{name} Ingot", "A Netherite Ingot in the middle; Insanium Ingots, Crown Essence, the set "
                             "bee's essence and the set pollen round it.")
    j["pages"][1] = text(f"Each armour piece is the {dragon} dragon's scale armour piece of that kind, ringed by 8 ingots: "
                         f"{B('32')} for a full set. The big weapons and the staff take a dragon bone for a handle.$(br2)The set "
                         f"bee's essence comes from {bee}.", "Then Craft")
    save(f"{d}/ingot.json", j)
    j = load(f"{d}/{gfile}")
    full = "20" if gauge == "Souls" else "100"
    j["pages"][gi] = text(f"{gauge} goes from 0 to {full} and shows as a thin bar beside a {name} weapon in your hotbar or offhand. "
                          f"Only {B('killing hostile mobs')} fills it: 10 kills take it from empty to full, wearing a piece or "
                          f"holding a set weapon. Kills count {B('half again')} {place}, and each armour piece with its "
                          f"{link('dragons/templates', 'dragon upgrade')} adds 15%.$(br2)It never drains on its own and stays when "
                          f"you die.", gauge)
    save(f"{d}/{gfile}", j)
    j = load(f"{d}/{sfile}")
    j["pages"][1] = {**j["pages"][1], "text": "5 ingots, a Nursery Wax and the set hybrid's essence."}
    save(f"{d}/{sfile}", j)
page("stormforged/bulwark.json", 0, {**load("stormforged/bulwark.json")["pages"][0], "text": "A shield that never breaks. Block at "
     "$(bold)full Charge$() and a thunderclap throws every attacker within 4 blocks back. Built in: Thorns III."})
page("emberforged/shield.json", 0, {**load("emberforged/shield.json")["pages"][0], "text": "A shield that never breaks. Each blocked "
     "hit sets the attacker alight. Built in: Thorns III."})
page("frostforged/shield.json", 0, {**load("frostforged/shield.json")["pages"][0], "text": "A shield that never breaks. Each blocked "
     "hit adds 1 Chill to the attacker. A block at $(bold)full Frost$() freezes every hostile mob within 3 blocks and empties the "
     "bar. Built in: Thorns III."})
page("verdantforged/shield.json", 0, {**load("verdantforged/shield.json")["pages"][0], "text": "A shield that never breaks. Each "
     "blocked hit roots the attacker. A block at $(bold)full Bloom$() heals you 4 hearts and empties the bar. Built in: Thorns III."})
page("soulforged/ward.json", 0, {**load("soulforged/ward.json")["pages"][0], "text": "A shield that never breaks. Each blocked hit "
     "heals you 1 health. Built in: Thorns III."})
page("stormforged/charge.json", 1, text("Each weapon spends it differently: the hammer's slam takes all 100, the spear's lightning "
     "all 100, the staff 50 a cast, the Bulwark's thunderclap all 100 and Storm Dash 30.", "Spending It"))
page("emberforged/heat.json", 1, text("When the bar is full, your next melee hit sets off a $(bold)Flashpoint$(): a ring of fire "
     "that deals 6 extra damage to the target and 6 to every hostile mob within 3 blocks, and sets them all alight. The bar "
     "empties.", "Flashpoint"))
page("soulforged/souls.json", 1, text("When the bar fills, the souls rise as $(bold)3 ghost bees$() that fight beside you for 15 "
     "seconds, and the bar empties.$(br2)The Gravecaller Staff spends Souls before that, 5 a bee.", "Letting Them Out"))
page("stormforged/arrows.json", 0, {**load("stormforged/arrows.json")["pages"][0], "recipe": "mysticalbees:storm_charge_from_charged_pollen",
     "text": "Charged Pollen, redstone and gunpowder make 4."})
for d, (name, gauge, *_r) in SETS5.items():   # the overview's one-line summary named the old ways to fill each gauge
    j = load(f"{d}/overview.json")
    t = j["pages"][0].get("text", "")
    j["pages"][0]["text"] = t.split(":")[0] + f": kills fill it, and the set spends it." if ":" in t else t
    save(f"{d}/overview.json", j)
page("frostforged/overview.json", 0, {**load("frostforged/overview.json")["pages"][0], "text": "Ice-blue and silver armor built "
     "around $(bold)Chill$() and $(bold)Frost$(): its weapons chill and freeze mobs, kills fill Frost, and the set spends it."})
print("part 5")

# ------------------------------------------------------------------ the Still, tonics, food and the Mixing Vat (batch 7)
T = lambda title, ess, body: text(f"$(bold){ess}$(br2)$(){body}", title)
j = load("still/tonics.json")
j["pages"] = [
    text("What goes in decides the tonic. Each one is a potion effect with an extra of its own. Splash Tonics thrown at "
         "players and mobs work like splash potions: the closer, the longer the effect lasts.", "Tonics"),
    T("Tonic of Growth", "Inferium Essence", "Thrown on crops: every crop within 2 blocks becomes $(bold)Thriving$() at once. Always a Splash Tonic."),
    T("Tonic of the Hive", "Honeybloom Essence", "Thrown on a Productive Bees hive: its bees work $(bold)twice as fast$() for 6 minutes. A second one doesn't add time. Always a Splash Tonic."),
    T("Tonic of Calm", "Moon Pollen", "Thrown on a hive: its bees are $(bold)content$() for 10 minutes, whatever is wrong, like a Calm Hive Upgrade. Always a Splash Tonic."),
    T("Tonic of the Storm", "Storm Essence", "Speed II and $(bold)Gale$() for 3:00. With Paragliders, Gale gives back half the stamina you spend gliding."),
    T("Tonic of Embers", "Ember Essence", "Fire Resistance and $(bold)Kindling$() for 3:00: your melee hits set mobs alight."),
    T("Tonic of Frost", "Frost Essence", "Resistance and $(bold)Frost Ward$() for 3:00. Frost Ward stops you freezing, even in powder snow."),
    T("Tonic of Verdance", "Mossbloom Essence", "Regeneration II and $(bold)Shared Bloom$() for 1:00: players and your tamed pets within 6 blocks heal too."),
    T("Tonic of Echoes", "Echo Pollen", "Night Vision and $(bold)Echo Sense$() for 3:00: every 10 seconds the cave walls within 16 blocks show through solid stone for a moment."),
    T("Tonic of the Ancients", "Ancient Wax", "Luck II for 5:00, and a 1 in 4 chance of a second catch when fishing."),
    T("Tonic of the Grove", "Verdant Essence", "Haste and $(bold)Steadfast$() for 3:00: nothing knocks you back."),
    T("Tonic of the Wraith", "Soul Essence", "$(bold)Haunting$() for 3:00: your Iron's Spells summons last half as long again, and enemies near you glow."),
    text("Seven more, one from each Dragon Bee's essence: for a minute that dragon's breath can't hurt you (fire, frost, "
         "lightning, sand and the rest). A dragon's bite and claws still do.", "Dragon Tonics"),
    T("Tonic of Mana", "Arcane Essence", "Restores 200 mana. Needs Iron's Spells 'n Spellbooks.")]
save("still/tonics.json", j)
page("still/still.json", 4, text("A hopper or pipe can feed it from any side: honey bottles, essences, gunpowder and glass bottles "
     "all go where they belong. Honey bottles leave their empty bottle inside.$(br2)With Storage and Industry, the "
     "$(item)Mixing Vat$() brews every tonic too, from the same honey, bottles and essence.", "Hoppers and the Vat"))
DISHES = [("Ember-Glazed Ham", "Nourishment 5:00, Fire Resistance 1:00"), ("Ember Honey Chili", "Comfort 3:00, Fire Resistance 1:30"),
          ("Storm-Glazed Wings", "Nourishment 5:00, Speed 2:00"), ("Bloom Pollen Salad", "Regeneration 0:10"),
          ("Rime Pollen Pudding", "Frost Ward 3:00"), ("Moon Pollen Tea", "Slow Falling 1:30"),
          ("Echo Pollen Porridge", "Lucid 5:00: the Warden's Darkness can't blind you"),
          ("Dragon Honey-Glazed Roast", "Nourishment 10:00, Strength 3:00"), ("Honeycomb Toast", "Haste 1:00"),
          ("Ancient Honey Bread", "Nourishment 3:00")]
entry("still", "food", "Food and Mead", "mysticalbees:ember_glazed_ham", 2, [
    text("Most of these are cooked in Farmer's Delight's Cooking Pot; JEI shows each recipe.$(li)" +
         "$(li)".join(f"{B(n)}: {e}" for n, e in DISHES[:5]), "Dishes"),
    text("$(li)" + "$(li)".join(f"{B(n)}: {e}" for n, e in DISHES[5:]), "More Dishes"),
    text(f"The {B('Mead Keg')} takes up to 4 honey bottles and as much water. After 5 minutes it holds that many Mead "
         f"(Comfort 4:00 and a little healing). Crouch and use it to see how it's going.$(br2)The placed {B('Glow Honey Cake')} "
         f"gives light; each bite gives Night Vision, and a knife cuts it into Honey Cake Slices.", "Mead and Cake"),
    text(f"Meadow and Bloom Combs sometimes give a {B('Waxworm')}, a fishing bait for Aquaculture and Tide.", "Waxworms")])

# ------------------------------------------------------------------ decor (batch 7)
WORK = [("Honey Tap", "on a hive, nest or honey block: a glass bottle draws the honey without angering the bees; left open, it fills a Honey Pot under the spout"),
        ("Honey Pot", "holds 2000 mb of honey, takes and gives bottles, works with pipes, and a spoonful cures poison"),
        ("Hand Honey Spinner", "crank a comb by hand (48 quarter turns) for what a centrifuge gives"),
        ("Observation Hive", "watch the bees crawl on the comb; beside a hive it shows and signals how many are home"),
        ("Candle Rack", "string wicks and dip them twice in wax: plain, Glow or Soul Wax candles"),
        ("Comb Wind Chime", "swings and rings with the wind; gives a redstone signal outdoors"),
        ("Bee Weathervane", "turns with the wind and spins in a thunderstorm; it weathers like copper"),
        ("Scarecrow", "two blocks tall; crows and rabbits keep away from your crops"),
        ("Hanging Hive Lamp", "a bright lantern that hangs or stands")]
j = load("decor/beeswax.json")
j["pages"][0] = text("Wax from your bees makes $(bold)62$() building blocks: Beeswax Bricks; Soul, Glow, Ancient and Frost Wax, "
                     "each smooth, as bricks and as tiles; Hive Stone, Hive Deepslate and Hive Blackstone; three Comb Panels; "
                     "Honey Glass and Hex Glass with panes; and lanterns. Most have stairs, slabs and walls, and a stonecutter "
                     "makes them too.", "Building Blocks")
save("decor/beeswax.json", j)
entry("decor", "working", "Working Pieces", "mysticalbees:honey_tap", 2,
      [text("$(li)" + "$(li)".join(f"{B(n)}: {d}" for n, d in WORK[:4]), "Working Pieces"),
       text("$(li)" + "$(li)".join(f"{B(n)}: {d}" for n, d in WORK[4:]), "More of Them"),
       text(f"The {B('Bee Smoker')} (128 puffs, mended with leather) calms bees in its smoke and smokes a hive for a minute, "
            f"so you can take from it in peace.$(br2)The {B("Beekeeper's Veil")}, found in dungeon chests, keeps every bee from "
            f"turning on you while you wear it (or carry it, without Curios): break a hive or take its honey and none comes for you.", "Smoker and Veil")])
print("part 6")

# ------------------------------------------------------------------ worlds, other mods, start and reference (batches 8 and 9)
# The book shows at most 18 tabs, so the Other Worlds entries sit in the New Bees chapter (their files stay in worlds/).
entry("worlds", "bumblezone", "The Bumblezone", "minecraft:honeycomb", 0, [
    text(f"When a Honeycomb Brood block hatches a bee in the Bumblezone, it can be one of ours:$(li){B('1 in 20')}: Meadow, "
         f"Bloom, Glow or Gale, or a Productive Bees solitary bee$(li){B('1 in 200')}: Rime, Frost, Thunder, Cinder, Ember, "
         f"Grave, Echo or Moon$(li){B('1 in 2000')}: Grove or Wraith", "Brood Bees"),
    text("The Bee Queen trades for 14 kinds of wild comb from this mod, and can give Ancient Amber, Field Notes, Bloom Pollen "
         "or honeycomb back.$(br2)Honey, Honeybloom and Mystical Flower combs grow in veins through the Bumblezone's walls.", "The Queen and Combs")])
FILL = [("Skyroot Bee", "a Gale Bee fed an Ambrosium Shard (Aether)"), ("Candy Bee", "a Meadow Bee fed Caramel (Alex's Caves)"),
        ("Radon Bee", "an Echo Bee fed Sulfur Dust (Alex's Caves)"), ("Galena Bee", "a Meadow Bee fed Raw Scarlet Neodymium (Alex's Caves)"),
        ("Gloom Bee", "an Echo Bee fed a Sculk Bone (Deeper and Darker)"), ("Chorus Bee", "a Moon Bee fed Chorus Fruit")]
entry("worlds", "fillers", "Bees of Other Worlds", "productivebees:configurable_honeycomb", 1, [
    text("Six more Productive Bees, each made by feeding one of our bees the right item:$(li)" +
         "$(li)".join(f"{B(n)}: {d}" for n, d in FILL), "Six More Bees"),
    text("Their combs, spun in a centrifuge, give the item that made them, so a hive of them keeps you stocked.$(br2)Coarse "
         "Dirt nests also turn up in the Biomes O' Plenty and Oh The Biomes We've Gone redwood and badlands biomes.", "Their Combs")])
entry("worlds", "amber", "Ancient Amber", "mysticalbees:ancient_amber", 2, [
    text(f"Ancient Amber holds the {link('bees/ancient', 'Ancient Bee')}. It turns up:$(li)brushing Suspicious Sand and Gravel "
         f"(about 1 brush in 12)$(li)brushing Alex's Caves' amber blocks (about 1 in 17)$(li)in dungeon chests$(li)from the "
         f"Bumblezone's Bee Queen$(li)now and then in a Dune Dragon Bee's comb", "Where to Find It")])

j = load("reference/other_mods.json")
j["pages"] = [
    text("$(bold)Create$(): a Mechanical Press opens this mod's combs, giving what a centrifuge gives except the honey. Ember "
         "Honey on a Blaze Burner superheats it for 40 seconds. Create's honey works in the Nectar Still.$(br2)$(bold)Serene "
         "Seasons$(): winter makes every place a step colder for bees, and summer a step warmer. See "
         "$(l:mysticalbees:bees/climate)Climate$(/l).", "Create and Serene Seasons"),
    text("$(bold)Iron's Spells$(): three nature spells. $(bold)Honey Trap$() leaves a sticky pool that slows enemies and stops "
         "them jumping. $(bold)Pollen Burst$() heals you and nearby friends and cures poison. $(bold)Stinger Volley$() fires a "
         "fan of poison stingers.$(br2)$(bold)Ars Nouveau$(): the $(bold)Summon Swarm$() glyph calls 3 spirit bees for 30 "
         "seconds, and Thriving crops count double for the Agronomic Sourcelink.", "Magic"),
    text("$(bold)Farmer's Delight$(): the dishes in $(l:mysticalbees:still/food)Food and Mead$(/l).$(br2)$(bold)Hexerei$(): our "
         "waxes and wax candles melt down as tallow, and bees tend Hexerei's herbs.$(br2)$(bold)Forbidden and Arcanus$(): "
         "Ectoplasm and Soul Wax feed the Hephaestus Forge souls. Golden Orchids are a Moon Bee flower.", "Kitchens and Rituals"),
    text("$(bold)Supplementaries$(): our bees go in jars, and Ember Honey and Mead go in its jugs.$(br2)$(bold)Born in Chaos$(): "
         "its walking dead count for the Grave Bee's Soul Wax, and pumpkin-headed mobs nearby make the "
         "$(l:mysticalbees:bees/grave)Headless Horseman$(/l) four times as likely.$(br2)$(bold)Storage and Industry$(): its Press "
         "opens 18 kinds of comb, and its Mixing Vat brews tonics.", "More Mods"),
    *j["pages"][2:4]]
save("reference/other_mods.json", j)
entry("reference", "trades", "Trades and Loot", "minecraft:emerald", 6, [
    text("$(bold)Beekeeper villagers$() (Productive Bees) take Field Notes pages for Bee Cages, Bloom Pollen, honey treats, a "
         "bee spell scroll and, at master level, a caged wild bee.$(br2)The $(bold)wandering trader$() sometimes sells one "
         "wild bee's spawn egg.", "Trades"),
    text("Dungeon, mineshaft and structure chests can each hold, on their own roll:$(li)a caged wild bee (5%)$(li)Ancient Amber "
         "(8%)$(li)Waxworms (12%)$(li)the Beekeeper's Veil (3%)$(li)a bee spell scroll (5%)$(br2)Dragon hoards hold the "
         "$(l:mysticalbees:dragons/templates)Dragon Upgrade Templates$(/l).", "Loot")])

page("start/welcome.json", 0, text("$(bold)Mystical Bees$() connects $(item)Productive Bees$() and $(item)Mystical Agriculture$()."
     "$(br2)Bees fly out to your Mystical Agriculture crops and pollinate them. A pollinated crop can become Thriving and give "
     "extra essence, and our bees each have a job around their hive.", "Bees + Crops"))
page("start/welcome.json", 1, text("Bees and crops lead to new $(l:mysticalbees:hybrids/about)hybrid crops$(/l), rare bees made "
     "at the $(l:mysticalbees:shrine/shrine)Bee Shrine$(/l), $(l:mysticalbees:dragons/bees)Dragon Bees$(/l), and five armour "
     "sets: Stormforged, Emberforged, Frostforged, Verdantforged and Soulforged.$(br2)The next entry shows the whole path.", ""))
page("start/roadmap.json", 0, text("$(li)$(bold)1.$() Let bees work $(item)Inferium$() crops for $(item)Bloom Pollen$().$(li)"
     "$(bold)2.$() Make $(l:mysticalbees:hybrids/honeybloom)Honeybloom Seeds$(/l) on the Infusion Altar.$(li)$(bold)3.$() Find "
     "the wild bees and their nests, and give them $(l:mysticalbees:jobs/rules)jobs$(/l).$(li)$(bold)4.$() Grow a "
     "$(l:mysticalbees:hybrids/sets)set hybrid$(/l) and the $(l:mysticalbees:hybrids/crown)Crown$(/l).", "The Short Version"))
page("start/roadmap.json", 1, text("$(li)$(bold)5.$() Build the $(l:mysticalbees:shrine/shrine)Bee Shrine$(/l) and change a "
     "base bee into a set bee.$(li)$(bold)6.$() Infuse the set's ingot.$(li)$(bold)7.$() Find a stage 5 dragon's nest for "
     "$(l:mysticalbees:dragons/nests)Dragon Bees$(/l) and its scale armour.$(li)$(bold)8.$() Craft the set armour, then "
     "upgrade it with the dragon's template.", ""))
page("start/tips.json", 1, text("$(li)Bees leave a harvest bonus only on crops that are $(bold)at least half grown$(), but they "
     "help younger crops grow too.$(li)Harvest when the crop is fully grown, or the bonus is lost.$(li)Productive Bees need "
     "their own flower nearby to stay happy. Each of our bees' flowers is on its page.", ""))
page("reference/numbers.json", 2, text("$(li)Garden Post reach: 3 blocks (7x7), 1 up or down$(li)Wreath: 25%$(li)Bloom Bundle: "
     "1.5x$(li)Essence Charm: 5% per tier$(li)Crown crop: +10% with Bloom Bees near", "Garden Posts"))
page("reference/numbers.json", 6, text("$(li)Ancient Amber: about 1 brush in 12$(li)Ancient Bee: twice as slow, normal with a "
     "Moon hive within 8$(li)Field Notes: about 1 chest in 7, or 3 emeralds$(li)Full moon: Moon hives 2x, Moonpetal spreads "
     "1 time in 10$(li)Thunder nests: 1 try per 8 chunks", "Discoveries"))
print("part 7")

# ------------------------------------------------------------------ last cut names (found by the link check)
j = load("bees/ancient.json")
if j["pages"][4].get("output") == "mysticalbees:ancient_nectar":
    j["pages"][4] = {**j["pages"][4], "output": "mysticalbees:ancient_wax", "extra": "minecraft:clay_ball"}
save("bees/ancient.json", j)
j = load("stormforged/bulwark.json")
j["pages"] = [p for p in j["pages"] if p.get("recipe") != "mysticalbees:wardweave"]
save("stormforged/bulwark.json", j)
print("part 8")
