import json, os, shutil
ROOT = os.environ.get("MB_OUT", os.path.join(os.path.dirname(os.path.abspath(__file__)), "../mysticalbees-mod/res/assets/mysticalbees/patchouli_books/field_guide/en_us"))
for d in ("categories", "entries"):
    shutil.rmtree(f"{ROOT}/{d}", ignore_errors=True)
    os.makedirs(f"{ROOT}/{d}")

def W(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w"), indent=1, ensure_ascii=False)

def cat(cid, name, desc, icon, n):
    W(f"{ROOT}/categories/{cid}.json", {"name": name, "description": desc, "icon": icon, "sortnum": n})

def entry(c, eid, name, icon, n, pages, **kw):
    W(f"{ROOT}/entries/{c}/{eid}.json", {"name": name, "icon": icon, "category": f"mysticalbees:{c}", "sortnum": n, "pages": pages, **kw})

# ---- page helpers
def text(t, title=None):
    p = {"type": "patchouli:text", "text": t}
    if title: p["title"] = title
    return p
def spot(item, t, title=None, link=True):
    p = {"type": "patchouli:spotlight", "item": item, "text": t, "link_recipe": link}
    if title: p["title"] = title
    return p
def craft(r, t=None, r2=None, title=None):
    p = {"type": "patchouli:crafting", "recipe": "mysticalbees:" + r}
    if r2: p["recipe2"] = "mysticalbees:" + r2
    if t: p["text"] = t
    if title: p["title"] = title
    return p
def infusion(header, center, ring, output, t=""):
    p = {"type": "mysticalbees:infusion", "header": header, "center": center, "output": output, "text": t}
    for i, it in enumerate(ring): p[f"i{i+1}"] = it
    return p
def centrifuge(header, inp, out, t=""):
    return {"type": "mysticalbees:centrifuge", "header": header, "input": inp, "output": out, "extra": "productivebees:wax", "text": t}
def breed(header, p1, p2, bee, t=""):
    return {"type": "mysticalbees:breeding", "header": header, "parent1": egg(p1), "parent2": egg(p2), "entity": ent(bee), "text": t}
def entity(bee, name, t, scale=1.0):
    return {"type": "patchouli:entity", "entity": ent(bee), "name": name, "text": t, "scale": scale, "offset": 0.1}

def egg(b):
    ns, n = b.split(":")
    if n.endswith("_bee"): return f"productivebees:spawn_egg_{n}"
    return 'productivebees:spawn_egg_configurable_bee{EntityTag:{type:"' + b + '"}}'
def ent(b): return 'productivebees:configurable_bee{type:"' + b + '"}'
def comb(b): return 'productivebees:configurable_honeycomb{EntityTag:{type:"' + b + '"}}'

MA = "mysticalagriculture:"
MB = "mysticalbees:"
AG = "mysticalagradditions:"
L = lambda e, t: f"$(l:mysticalbees:{e}){t}$(/l)"

# =====================================================================================
cat("start", "Getting Started", "What this mod adds, how it fits together, and where to begin.", MB + "bloom_pollen", 0)
cat("pollination", "Bees on Crops", "How bees pollinate Mystical Agriculture crops and what that gives you.", MA + "inferium_seeds", 1)
cat("garden", "Thriving Crops", "How bee visits make crops grow faster and give more essence.", "minecraft:wheat", 2)
cat("cross", "Garden Posts and Crossing", "Charms that help the crops around them, and crossing two crops into a new one.", MB + "garden_post", 3)
cat("cultivars", "Cultivars", "New crops, their bees, and what their combs give.", MA + "stormbloom_seeds", 4)
cat("bees", "New Bees", "Every bee this mod adds and how to breed it.", 'productivebees:spawn_egg_configurable_bee{EntityTag:{type:"mysticalbees:stormbloom"}}', 5)
cat("combos", "Rare Combinations", "Bees kept together in the right way bring home things no bee makes alone.", MB + "mister", 6)
cat("stormforged", "Stormforged", "Lightning gear built around Charge: armor, hammer, spear, staff and shield.", MB + "stormforged_chestplate", 7)
cat("soulforged", "Soulforged", "Necromancy gear built around Souls: armor, scythe, staff, bow and shield.", MB + "soulforged_chestplate", 8)
cat("still", "Nectar Still", "Brewing honey and essences into tonics for your crops, your hives and yourself.", MB + "nectar_still", 7)
cat("decor", "Beeswax and Lights", "Building blocks made from wax, wax candles and the Moonpetal Lantern.", MB + "carved_beeswax", 9)
cat("reference", "Reference", "Numbers, settings and the self-test command.", "minecraft:writable_book", 10)

# ---------------------------------------------------------------- Getting Started
entry("start", "welcome", "Welcome", MB + "bloom_pollen", 0, [
    text("$(bold)Mystical Bees$() connects $(item)Productive Bees$() and $(item)Mystical Agriculture$().$(br2)"
         "Bees now fly out to your Mystical Agriculture crops and pollinate them. A pollinated crop gives a little "
         "extra when you harvest it, and some combinations give brand new materials.", "Bees + Crops"),
    text("Those materials unlock four new crops, called $(item)cultivars$(), each with its own bee.$(br2)"
         "Their essences, pollens and waxes go into the strongest gear in the pack: the "
         "$(item)Stormforged$() and $(item)Soulforged$() sets.$(br2)The next entry shows the whole path on one page."),
], priority=True)

entry("start", "roadmap", "Your Road Ahead", MB + "thunderstrike_hammer", 1, [
    text("$(li)$(bold)1.$() Let regular bees work $(item)Inferium$() crops to get $(item)Bloom Pollen$()."
         "$(li)$(bold)2.$() Infuse Bloom Pollen into $(item)Honeybloom Seeds$()."
         "$(li)$(bold)3.$() Plant Thriving Iron next to Obsidian, and Air next to Redstone, to " + L("cross/crossing", "cross") + " them into "
         "$(item)Wardlace$() and $(item)Stormbloom$().", "The Short Version"),
    text("$(li)$(bold)4.$() Breed the $(item)Storm$() and $(item)Ward Bees$()."
         "$(li)$(bold)5.$() Cross Thriving Stormbloom with Wardlace for $(item)Crownflower$()."
         "$(li)$(bold)6.$() Infuse a set's essence, hybrid essence and rare drop into its ingot on the Infusion Altar."
         "$(li)$(bold)7.$() Craft the " + L("stormforged/overview", "Stormforged") + " or " + L("soulforged/overview", "Soulforged") + " gear."),
    spot(MA + "inferium_seeds", "Every step has its own entry in this book. Click any $(item)highlighted$() link to jump there, "
         "and look up any item in JEI (press $(k:show_recipe) or R) to see its recipes.", "Where to Start"),
])

entry("start", "tips", "Helpful Tips", "minecraft:spyglass", 2, [
    text("$(li)Look at a crop with $(item)Jade$() to see whether it is " + L("garden/thriving", "Thriving") + ", and which bee pollinated it."
         "$(li)Type $(item)mystical bees$() in JEI's search bar to list everything this mod adds."
         "$(li)Keep beehives within 6 blocks of the crops you want pollinated.", "Good to Know"),
    text("$(li)Bees leave a harvest bonus only on crops that are $(bold)at least half grown$(), but they help younger crops grow too."
         "$(li)Harvest when the crop is fully grown, or the bonus is lost."
         "$(li)Productive Bees need their own flower nearby to stay happy. Cultivar bees use the "
         + L("cultivars/flowers", "cultivar flowers") + "."),
])

# ---------------------------------------------------------------- Bees on Crops
entry("pollination", "how", "Pollination", "minecraft:bee_nest", 0, [
    text("Any bee that leaves its hive looks for a $(item)Mystical Agriculture$() crop within $(bold)6 blocks$().$(br2)"
         "It flies over, hovers for about $(bold)2 seconds$(), and leaves a puff of green sparkles. "
         "That crop is now $(bold)pollinated$().", "A Bee's Visit"),
    text("When you harvest a pollinated crop that is fully grown, it rolls for a bonus. What the bonus is depends on "
         "$(bold)which bee$() visited:$(br)"
         "$(li)a $(item)regular bee$() on Inferium or Honeybloom: " + L("pollination/bloom", "Bloom Pollen") +
         "$(li)a $(item)matching bee$(): " + L("pollination/matching", "extra essence")),
    text("$(li)A bee rests about $(bold)30 seconds$() between visits."
         "$(li)A pollination mark lasts $(bold)3 Minecraft days$(), then fades."
         "$(li)Once a crop's " + L("pollination/matching", "matching bee") + " has visited, other bees can't replace its bonus."
         "$(br2)"
         "One visit is all a bonus needs.", "Details"),
])

# ---------------------------------------------------------------- Thriving Crops
entry("garden", "thriving", "What Thriving Is", "minecraft:wheat", 0, [
    text("A crop that bees have visited enough becomes $(bold)Thriving$(). A small $(#7a4fd0)purple shimmer$() rises from it now and then.$(br2)"
         "While it is Thriving, a crop:"
         "$(li)grows about $(bold)half again as fast$() (each time it grows, a 50% chance of one extra stage)"
         "$(li)has a $(bold)10%$() chance of one extra essence when you harvest it fully grown", "Thriving"),
    text("Thriving lasts $(bold)10 minutes$() after the last bee visit. Bees come back before it runs out, and their visit starts the 10 minutes again. "
         "When it runs out the crop is simply $(bold)Healthy$() again: it grows and drops exactly as it would without this mod.$(br2)"
         "Nothing in this mod ever makes a crop grow slower or drop less.", "How Long It Lasts"),
    text("Look at a crop with $(item)Jade$() to see its state:"
         "$(li)$(bold)Thriving: 7 min left$() means it is Thriving for that long"
         "$(li)$(bold)Healthy$() means one more bee visit (or two) can make it Thriving", "Checking a Crop"),
])
entry("garden", "bees", "How Bees Do It", "minecraft:bee_nest", 1, [
    text("$(li)$(bold)Any bee$() counts, vanilla or Productive Bees."
         "$(li)$(bold)Two visits$() make a crop Thriving."
         "$(li)The " + L("pollination/matching", "matching bee") + " for that crop does it in $(bold)one visit$()."
         "$(li)Bees tend crops at $(bold)any age$(), so a crop can be Thriving from the day it is planted."
         "$(li)A visit to a Thriving crop with less than half its time left starts its 10 minutes again.", "Visits"),
])
entry("garden", "variety", "Mixing Crops", MA + "inferium_seeds", 2, [
    text("Bees like a varied garden. When a crop has $(bold)3 or more different kinds$() of crop within $(bold)4 blocks$() "
         "of it (counting itself, one block up or down included), its Thriving lasts $(bold)twice as long$(): 20 minutes instead of 10.$(br2)"
         "Different Mystical Agriculture crops count as different kinds, and so do wheat, carrots and the other vanilla crops.", "Variety"),
])
entry("garden", "heirloom", "Heirloom Seeds", MB + "ancient_nectar", 4, [
    text("Put any Mystical Agriculture seed in the middle of the Infusion Altar and one " + L("bees/ancient", "Ancient Nectar")
         + " on a pedestal to make an $(bold)Heirloom$() version of that seed.$(br2)An Heirloom crop is planted already "
         "$(bold)Thriving$(), and every time it becomes Thriving it stays that way $(bold)twice as long$(). Bees still need to "
         "visit it to keep it Thriving.", "Heirloom Seeds"),
    text("Harvesting it in place keeps it an Heirloom crop. Breaking it gives one of its seeds back as an Heirloom Seed, so the "
         "Nectar is never lost.$(br2)The Hive Altar makes 8 at once.", "Keeping Them"),
])

entry("garden", "vanilla", "Vanilla Crops", "minecraft:carrot", 3, [
    text("Bees also tend $(item)wheat, carrots, potatoes, beetroot$(), and $(item)melon and pumpkin stems$().$(br2)"
         "Two visits make one grow faster for 10 minutes, like a Thriving Mystical Agriculture crop. "
         "They don't give extra essence, since they have none, and Jade shows them as $(bold)Pollinated$().", "Everyday Crops"),
    text("Bees leave fully grown vanilla crops alone.$(br2)"
         "Other mods' crops can join in: add them to the block tag $(bold)mysticalbees:bee_tended_crops$() with a datapack or KubeJS. "
         "This can be switched off with $(bold)vanillaCrops$() in the config.", "More Crops"),
])

entry("pollination", "bloom", "Bloom Pollen", MB + "bloom_pollen", 1, [
    spot(MB + "bloom_pollen", "The first thing you need. A $(item)regular bee$() (the vanilla kind from a nest or hive) "
         "that pollinates $(item)Inferium$() gives a $(bold)25%$() chance of Bloom Pollen at harvest.", "Your First Pollen"),
    text("On $(item)Honeybloom$() crops the chance goes up to $(bold)40%$().$(br2)"
         "Bloom Pollen goes into every cultivar seed, so keep a hive of regular bees next to an "
         "Inferium farm for the whole game.", "Farming It"),
])

entry("pollination", "matching", "Matching Bees", "productivebees:spawn_egg_configurable_bee{EntityTag:{type:\"productivebees:iron\"}}", 2, [
    text("A bee $(bold)matches$() a crop when they share a resource: the $(item)Iron Bee$() matches the Iron crop, "
         "the $(item)Gold Bee$() matches Gold, and so on.$(br2)A matching bee's visit gives a chance of "
         "$(bold)one extra essence$() when you harvest.", "Like for Like"),
    text("$(li)Tier 1 and 2 crops: $(bold)45%$()$(li)Tier 3: $(bold)40%$()$(li)Tier 4: $(bold)35%$()"
         "$(li)Tier 5: $(bold)30%$()$(li)Tier 6: $(bold)25%$()$(br2)"
         "Crops that had no bee in Productive Bees now have one. See " + L("bees/list", "New Bees") + ".", "Bonus Chance"),
])

# ---------------------------------------------------------------- Garden Posts and Crossing
post_mb = {
    "mapping": {
        "T": "mysticalbees:garden_post[part=top,facing=south]",
        "M": "mysticalbees:garden_post[part=middle,facing=south]",
        "0": "mysticalbees:garden_post[part=bottom,facing=south]",
        "C": "mysticalagriculture:inferium_crop[age=7]",
        "F": "minecraft:farmland[moisture=7]",
        "D": "minecraft:coarse_dirt",
    },
    "pattern": [
        ["       ", "       ", "       ", "   T   ", "       ", "       ", "       "],
        ["       ", "       ", "       ", "   M   ", "       ", "       ", "       "],
        ["CCCCCCC", "CCCCCCC", "CCCCCCC", "CCC0CCC", "CCCCCCC", "CCCCCCC", "CCCCCCC"],
        ["FFFFFFF", "FFFFFFF", "FFFFFFF", "FFFDFFF", "FFFFFFF", "FFFFFFF", "FFFFFFF"],
    ],
    "symmetrical": False,
}
entry("cross", "post", "The Garden Post", MB + "garden_post", 0, [
    text("A Garden Post holds $(bold)one charm$(). The charm helps every crop around the post for as long as it hangs there. "
         "Charms never wear out.", "What It's For"),
    craft("garden_post", "Place it on the ground. It stands $(bold)3 blocks tall$() and turns to face you."),
    text("$(li)$(bold)Right-click$() with a charm to hang it."
         "$(li)$(bold)Right-click$() with an empty hand to take it back."
         "$(li)A post that already has a charm won't take a second one."
         "$(li)Breaking the post drops the charm too.", "Using It"),
    {"type": "patchouli:multiblock", "name": "Its Reach", "multiblock": post_mb, "enable_visualize": True,
     "text": "The charm works on crops up to $(bold)3 blocks$() to each side (a 7x7 square), one block up or down."},
    text("$(li)" + L("cross/charms", "Honeycomb Wreath") + ": crops grow faster"
         "$(li)" + L("cross/charms", "Bloom Bundle") + ": Thriving lasts longer"
         "$(li)" + L("cross/charms", "Essence Charms") + ": more essence"
         "$(li)" + L("cross/crossing", "Hybrid pollens") + ": crossing is more likely"
         "$(br2)JEI's $(bold)Garden Post Charms$() page lists them all with their numbers.", "The Charms"),
])
entry("cross", "charms", "Charms", MB + "honeycomb_wreath", 1, [
    craft("honeycomb_wreath", "Each time a crop in range grows, it has a $(bold)25%$() chance to grow one more stage. "
          "It works on Healthy crops too, and on top of Thriving's own extra stage."),
    craft("bloom_bundle", "Crops in range stay Thriving $(bold)1.5 times$() as long."),
    text("Fully grown Mystical Agriculture crops in range have a chance to drop $(bold)one more essence$() at harvest:"
         "$(li)Inferium Charm: 5%$(li)Prudentium Charm: 10%$(li)Tertium Charm: 15%"
         "$(li)Imperium Charm: 20%$(li)Supremium Charm: 25%$(li)Insanium Charm: 30% (with Mystical Agradditions)"
         "$(br2)Only the highest charm in range counts, so two Inferium Charms still give 5%.", "Essence Charms"),
    craft("inferium_charm", None, "prudentium_charm"),
    craft("tertium_charm", None, "imperium_charm"),
    craft("supremium_charm"),
])
entry("cross", "crossing", "Crossing Crops", MB + "bloom_pollen", 2, [
    text("Two different crops can cross into a new one. When:"
         "$(li)both crops are $(bold)Thriving$()"
         "$(li)they grow $(bold)side by side$() (up to 1 block apart, one block up or down)"
         "$(li)one bee visits one, then the other, within $(bold)1 minute$()"
         "$(br)a hybrid seed can drop on the ground between them.", "How It Works"),
    text("$(li)$(bold)Honeybloom$(): Inferium + a flower crop (Nature, Dye or Mystical Flower)"
         "$(li)$(bold)Wardlace$(): Iron + Obsidian"
         "$(li)$(bold)Stormbloom$(): Air + Redstone"
         "$(li)$(bold)Crownflower$(): Stormbloom + Wardlace"
         "$(li)$(bold)Cinderbloom$(): Fire + Nether"
         "$(li)$(bold)Rimebloom$(): Water + Ice"
         "$(li)$(bold)Mossbloom$(): Nature + Wood"
         "$(li)$(bold)Duskshade$(): Soulium + Zombie", "The Hybrids"),
    text("$(li)Each visit that qualifies has a $(bold)5%$() chance."
         "$(li)A crop gives one hybrid seed at most, until you harvest or replant it."
         "$(li)Planting rows of the two crops side by side gives the bees many chances at once."
         "$(li)JEI's $(bold)Crossing$() page shows every hybrid.", "Chances"),
    text("Thriving hybrid crops can drop their own pollen at harvest ($(bold)15%$()). Hang that pollen on a "
         + L("cross/post", "Garden Post") + " and crossing into that hybrid is $(bold)5 times$() as likely (25%).", "Hybrid Pollen"),
])
entry("cross", "charged", "Charged Pollen", MB + "charged_pollen", 3, [
    spot(MB + "charged_pollen", "Thriving $(item)Stormbloom$() crops can drop it at harvest. On a Garden Post, it makes "
         "crossing into Stormbloom 5 times as likely.", "How to Get It"),
])
entry("cross", "warding", "Warding Pollen", MB + "warding_pollen", 4, [
    spot(MB + "warding_pollen", "Thriving $(item)Wardlace$() crops can drop it at harvest. On a Garden Post, it makes "
         "crossing into Wardlace 5 times as likely.", "How to Get It"),
])
entry("cross", "set_pollens", "Smoulder, Hoarfrost, Moss and Dusk Pollen", MB + "smoulder_pollen", 6, [
    spot(MB + "smoulder_pollen", "Thriving $(item)Cinderbloom$() can drop it at harvest. On a Garden Post, it makes "
         "crossing into Cinderbloom 5 times as likely.", "Smoulder Pollen"),
    spot(MB + "hoarfrost_pollen", "Thriving $(item)Rimebloom$() can drop it at harvest. On a Garden Post, it makes "
         "crossing into Rimebloom 5 times as likely.", "Hoarfrost Pollen"),
    spot(MB + "moss_pollen", "Thriving $(item)Mossbloom$() can drop it at harvest. On a Garden Post, it makes "
         "crossing into Mossbloom 5 times as likely.", "Moss Pollen"),
    spot(MB + "dusk_pollen", "Thriving $(item)Duskshade$() can drop it at harvest. On a Garden Post, it makes "
         "crossing into Duskshade 5 times as likely.", "Dusk Pollen"),
])
entry("cross", "sovereign", "Sovereign Pollen", MB + "sovereign_pollen", 5, [
    spot(MB + "sovereign_pollen", "Thriving $(item)Crownflower$() crops can drop it at harvest. It goes into the "
         "Crownflower Seeds, and on a Garden Post it makes crossing into Crownflower 5 times as likely.", "How to Get It"),
])

# ---------------------------------------------------------------- Cultivars
entry("cultivars", "about", "Cultivars", MA + "honeybloom_seeds", 0, [
    text("Cultivars are four new $(item)Mystical Agriculture$() crops made by infusing pollen into existing seeds.$(br2)"
         "Each one has its own $(bold)bee$(), and each bee's combs give a material you can't get anywhere else.", "New Crops"),
    text("$(li)" + L("cultivars/honeybloom", "Honeybloom") + ": Nursery Wax"
         "$(li)" + L("cultivars/stormbloom", "Stormbloom") + ": Storm Resin"
         "$(li)" + L("cultivars/wardlace", "Wardlace") + ": Ward Resin"
         "$(li)" + L("cultivars/crownflower", "Crownflower") + ": Royal Resin", "The Four"),
])

def cultivar(eid, n, name, seeds_center, ring, beeid, beename, p1, p2, product, product_name, extra, cross=None):
    how = [text(cross, "Getting the Seeds")] if cross else []
    if ring: how.append(infusion(name + " Seeds", seeds_center, ring, MA + eid + "_seeds", extra))
    entry("cultivars", eid, name, MA + eid + "_seeds", n, how + [
        spot(MA + eid + "_essence", f"Plant the seeds like any other Mystical Agriculture crop. The essence makes the "
             f"$(item){name} Flower$() and goes into later recipes.", name + " Essence"),
        breed(beename, p1, p2, beeid, f"Breed these two in a $(item)Breeding Chamber$(). The {beename} lives on its flower."),
        centrifuge(beename + " Comb", comb(beeid), MB + product,
                   f"Centrifuge its combs for $(item){product_name}$() and wax."),
    ])

cultivar("honeybloom", 1, "Honeybloom", MA + "inferium_seeds",
         [MB + "bloom_pollen", "minecraft:honeycomb", MA + "prudentium_essence", "minecraft:honeycomb",
          MB + "bloom_pollen", "minecraft:honeycomb", MA + "prudentium_essence", "minecraft:honeycomb"],
         "mysticalbees:honeybloom", "Honeybloom Bee", "productivebees:inferium", "productivebees:mason_bee",
         "nursery_wax", "Nursery Wax", "Your first cultivar. Regular bees on Honeybloom give Bloom Pollen 40% of the time.",
         "Infuse the seeds (next page), or " + L("cross/crossing", "cross") + " Thriving $(item)Inferium$() with a Thriving flower crop such as Nature or Dye.")
cultivar("stormbloom", 2, "Stormbloom", None, None,
         "mysticalbees:stormbloom", "Storm Bee", "productivebees:iron", "productivebees:redstone",
         "storm_resin", "Storm Resin", "",
         L("cross/crossing", "Cross") + " Thriving $(item)Air$() with Thriving $(item)Redstone$() crops planted side by side. "
         "A Stormbloom seed drops between them.")
cultivar("wardlace", 3, "Wardlace", None, None,
         "mysticalbees:wardlace", "Ward Bee", "productivebees:amethyst", "productivebees:obsidian",
         "ward_resin", "Ward Resin", "",
         L("cross/crossing", "Cross") + " Thriving $(item)Iron$() with Thriving $(item)Obsidian$() crops planted side by side. "
         "A Wardlace seed drops between them.")
cultivar("crownflower", 4, "Crownflower", MA + "wardlace_seeds",
         [MB + "sovereign_pollen", MB + "bloom_pollen", MA + "stormbloom_essence", MB + "ward_resin",
          MA + "supremium_essence", MB + "bloom_pollen", MA + "stormbloom_essence", MA + "supremium_essence"],
         "mysticalbees:crownflower", "Crown Bee", "mysticalbees:stormbloom", "mysticalbees:wardlace",
         "royal_resin", "Royal Resin", "Needs " + L("cross/sovereign", "Sovereign Pollen") + ", which only Crownflower drops, so start by crossing.",
         L("cross/crossing", "Cross") + " Thriving $(item)Stormbloom$() with Thriving $(item)Wardlace$() crops planted side by side. "
         "Once you grow Crownflower, its Sovereign Pollen also lets you infuse more seeds (next page).")

# phase 4: one hybrid for each set's path, crossed in the field only
entry("cultivars", "set_hybrids", "Set Hybrids", MA + "cinderbloom_seeds", 6, [
    text("Four more hybrids, each found only by " + L("cross/crossing", "crossing") + " two Thriving crops side by side. "
         "Each one leads toward a set of gear that comes later: Ember, Frost, Verdant and Necromancy.$(br2)"
         "Their essence crafts their flower, and Thriving ones drop their own " + L("cross/set_pollens", "pollen") + ".", "Set Hybrids"),
    spot(MA + "cinderbloom_seeds", "Thriving $(item)Fire$() + Thriving $(item)Nether$(). Tier 3. Its flower is home to "
         "Cinder and Ember Bees.", "Cinderbloom"),
    spot(MA + "rimebloom_seeds", "Thriving $(item)Water$() + Thriving $(item)Ice$(). Tier 2. Its flower is home to "
         "Rime and Frost Bees.", "Rimebloom"),
    spot(MA + "mossbloom_seeds", "Thriving $(item)Nature$() + Thriving $(item)Wood$(). Tier 3. Its flower is home to "
         "Bloom and Meadow Bees.", "Mossbloom"),
    spot(MA + "duskshade_seeds", "Thriving $(item)Soulium$() + Thriving $(item)Zombie$(). Tier 5. Its flower is home to "
         "Grave Bees.", "Duskshade"),    text("Until their sets arrive, the essences also craft into:"
         "$(li)$(bold)Cinderbloom$(): Blaze Powder, and Magma Cream with a slime ball"
         "$(li)$(bold)Rimebloom$(): Packed Ice, and Blue Ice with packed ice"
         "$(li)$(bold)Mossbloom$(): Moss Blocks, and Mossy Cobblestone with cobblestone"
         "$(li)$(bold)Duskshade$(): Soul Soil and Bones"
         "$(br)With Iron's Spells they also count toward fire, ice, nature and blood runes.", "Essence Uses"),
    craft("essence/cinderbloom_blaze_powder", None, "essence/cinderbloom_magma_cream"),
    craft("essence/rimebloom_packed_ice", None, "essence/rimebloom_blue_ice"),
    craft("essence/mossbloom_moss_block", None, "essence/mossbloom_mossy_cobblestone"),
    craft("essence/duskshade_soul_soil", None, "essence/duskshade_bone"),
])

entry("cultivars", "hive_altar", "The Hive Altar", MB + "hive_altar_core", 7, [
    spot(MB + "hive_altar_core", "Right-click a finished $(item)Infusion Altar$() (all 8 pedestals in place) with the Core and it "
         "becomes a $(bold)Hive Altar$(). Anything on it stays.", "Upgrade Your Altar"),
    text("The altar and each pedestal now hold a $(bold)whole stack$(). Activate it as before (a redstone signal or the "
         "$(item)Wand$()) and it runs $(bold)up to 8$() of any infusion recipe at once, as many as the smallest stack allows.$(br2)"
         "It takes as long as one craft. Bees circle it while it works.", "8 at Once"),
    text("Right-click the altar or a pedestal with a stack to set it down, with more of the same to add to it, and with an empty "
         "hand to take it back. Take the results from the altar the same way.$(br2)Breaking the Hive Altar gives back the Core and "
         "the Infusion Altar; a Hive Pedestal gives back its Infusion Pedestal.", "Using It"),
    infusion("Hive Altar Core", MB + "crown_sigil",
             [MA + "honeybloom_essence", MA + "stormbloom_essence", MA + "wardlace_essence", MA + "cinderbloom_essence",
              MA + "rimebloom_essence", MA + "mossbloom_essence", MA + "duskshade_essence", "minecraft:nether_star"],
             MB + "hive_altar_core", "The Crown Sigil, ringed by the seven other hybrid essences and a Nether Star."),
    craft("royal_seal", "Pressed from Royal Resin and Crownflower Essence.", "crown_sigil"),
])
entry("cultivars", "flowers", "Cultivar Flowers", MB + "stormbloom_flower", 5, [
    text("Each cultivar bee needs its $(bold)own flower$() near its hive to breed and to work.$(br2)"
         "Craft a flower from one of the crop's essence and a $(item)dandelion$(), then plant it like any flower.", "Bee Flowers"),
    craft("honeybloom_flower", None, "stormbloom_flower"),
    craft("wardlace_flower", None, "crownflower_flower"),
    craft("cinderbloom_flower", None, "rimebloom_flower"),
    craft("mossbloom_flower", None, "duskshade_flower"),
])

# ---------------------------------------------------------------- New Bees
BEES = [  # id, name, parent1, parent2, makes
    ("air", "Air Bee", "productivebees:inferium", "productivebees:blue_banded_bee", "Air Essence"),
    ("earth", "Earth Bee", "productivebees:inferium", "productivebees:digger_bee", "Earth Essence"),
    ("fire", "Fire Bee", "productivebees:inferium", "productivebees:magmatic", "Fire Essence"),
    ("nature", "Nature Bee", "productivebees:leafcutter_bee", "productivebees:inferium", "Nature Essence"),
    ("dirt", "Dirt Bee", "productivebees:digger_bee", "productivebees:nomad_bee", "Dirt Essence"),
    ("deepslate", "Deepslate Bee", "productivebees:quarry_bee", "productivebees:ashy_mining_bee", "Deepslate Essence"),
    ("nether", "Nether Bee", "productivebees:glowing", "productivebees:magmatic", "Nether Essence"),
    ("nether_quartz", "Nether Quartz Bee", "productivebees:crystalline", "productivebees:magmatic", "Nether Quartz Essence"),
    ("honey", "Honey Bee", "productivebees:resin_bee", "productivebees:inferium", "Honey Essence"),
    ("mystical_flower", "Mystical Flower Bee", "productivebees:inferium", "productivebees:green_carpenter_bee", "Mystical Flower Essence"),
    ("pig", "Pig Bee", "productivebees:farmer_bee", "productivebees:inferium", "Pig Essence"),
    ("chicken", "Chicken Bee", "productivebees:rancher_bee", "productivebees:nomad_bee", "Chicken Essence"),
    ("cow", "Cow Bee", "productivebees:rancher_bee", "productivebees:leafcutter_bee", "Cow Essence"),
    ("sheep", "Sheep Bee", "productivebees:rancher_bee", "productivebees:silky", "Sheep Essence"),
    ("rabbit", "Rabbit Bee", "productivebees:rancher_bee", "productivebees:digger_bee", "Rabbit Essence"),
    ("squid", "Squid Bee", "productivebees:water", "productivebees:rancher_bee", "Squid Essence"),
    ("fish", "Fish Bee", "productivebees:water", "productivebees:reed_bee", "Fish Essence"),
    ("turtle", "Turtle Bee", "productivebees:water", "productivebees:sweat_bee", "Turtle Essence"),
    ("spider", "Spider Bee", "productivebees:silky", "productivebees:zombie", "Spider Essence"),
    ("steeleaf", "Steeleaf Bee", "productivebees:leafcutter_bee", "productivebees:iron", "Steeleaf Essence"),
    ("ironwood", "Ironwood Bee", "productivebees:lumber_bee", "productivebees:iron", "Ironwood Essence"),
    ("knightmetal", "Knightmetal Bee", "productivebees:steel", "productivebees:skeletal", "Knightmetal Essence"),
    ("fiery_ingot", "Fiery Bee", "productivebees:magmatic", "productivebees:steel", "Fiery Ingot Essence"),
]
def pretty(b):
    n = b.split(":")[1].replace("_bee", "").replace("_", " ").title()
    return n + " Bee"
entry("bees", "list", "About the New Bees", 'productivebees:spawn_egg_configurable_bee{EntityTag:{type:"mysticalbees:air"}}', 0, [
    text("Productive Bees has bees for most resources, but some Mystical Agriculture crops had none. "
         "This mod adds $(bold)39 bees$(): one for each of those crops, the four cultivar bees, nine wild bees ("
         + L("bees/meadow", "Meadow") + ", " + L("bees/bloom", "Bloom") + ", " + L("bees/glow", "Glow") + ", "
         + L("bees/rime", "Rime") + ", " + L("bees/gale", "Gale") + ", " + L("bees/cinder", "Cinder") + ", "
         + L("bees/grave", "Grave") + ", " + L("bees/echo", "Echo") + " and " + L("bees/moon", "Moon") + "), and three bees "
         "made from others: the " + L("bees/thunder", "Thunder Bee") + ", the " + L("bees/ember", "Ember Bee") + " and the "
         + L("bees/frost", "Frost Bee") + ".$(br2)Each crop bee $(bold)matches$() the crop it's named after.", "39 New Bees"),
    text("$(li)The nine wild bees live in nests in the world, and some turn up as " + L("bees/swarms", "swarms") + ". The Thunder "
         "Bee comes from lightning, the Ember Bee from lava and the Frost Bee from bitter cold. "
         "The rest are made by $(bold)breeding$()."
         "$(li)Each crop bee uses its own crop as its flower, so keep one planted near the hive."
         "$(li)Their combs centrifuge into that crop's $(bold)essence$()."
         "$(li)Wild bees like a climate; see " + L("bees/climate", "Climate") + ".", "Good to Know"),
    dict(text("With Storage and Industry installed there is one more: the " + L("bees/moonsilver", "Moonsilver Bee")
              + ", bred from a Gale Bee and an Iron Bee, which turns Moonsilver Ore into nuggets.", "With Storage and Industry"),
         flag="mod:aof_industry"),
])
groups = [("elements", "Elemental Bees", BEES[0:10]), ("animals", "Animal Bees", BEES[10:19]), ("metals", "Twilight Metal Bees", BEES[19:])]
for gi, (gid, gname, lst) in enumerate(groups):
    pages = []
    for b in lst:
        pages.append(breed(b[1], b[2], b[3], "mysticalbees:" + b[0],
                           f"{pretty(b[2])} + {pretty(b[3])}. Matches the {b[0].replace('_', ' ').title()} crop; combs give {b[4]}."))
    extra = {}
    if gid == "metals":
        pages.insert(0, text("These four only exist when $(item)Twilight Forest$() and its Mystical Agriculture crops are installed. "
                             "Without them, the bees are simply left out.", "Twilight Forest"))
    entry("bees", gid, gname, 'productivebees:spawn_egg_configurable_bee{EntityTag:{type:"mysticalbees:' + lst[0][0] + '"}}', gi + 1, pages)

entry("bees", "meadow", "Meadow Bee", MB + "meadow_bee_spawn_egg", 4, [
    {"type": "patchouli:entity", "entity": MB + "meadow_bee", "name": "Meadow Bee", "scale": 1.0, "offset": 0.1,
     "text": "A calm wild bee from plains, sunflower plains, meadows and flower forests. It won't attack when you take its nest "
             "or open its hive, only if you hit it. It works during the day and stays home when it rains."},
    spot(MB + "meadow_nest", "Hangs under oak and birch leaves in those biomes, with 2 or 3 bees inside. "
         "Catch them with a $(item)Bee Cage$() and let them out near your hive.$(br2)"
         "Once all its bees are gone, a new Meadow Bee moves in after about 20 minutes, as long as the nest is still in one of those biomes.", "Meadow Nest", link=False),
    text("A hive of Meadow Bees looks after the crops around it: every crop up to 6 blocks away on each side, "
         "from 4 blocks below the hive to 2 above.$(br2)"
         "The bees visit those crops in turn, so none get missed. Each visit counts toward "
         + L("garden/thriving", "Thriving") + " like any other bee's.$(br2)Other bees still pick a crop near them at random.", "Tending Crops"),
    centrifuge("Meadow Comb", MB + "meadow_comb", MB + "wild_pollen", "Honey and wax, plus Wild Pollen about 1 time in 4."),
    spot(MB + "wild_pollen", "Use it on a small flower and the flower drops a copy of itself. On grass, ferns and tall flowers "
         "it works like bone meal. It does nothing to crops.", "Wild Pollen", link=False),
    craft("bloom_bundle_from_wild_pollen", "Wild Pollen can take the place of Inferium Essence in a "
          + L("cross/charms", "Bloom Bundle") + "."),
    craft("organic_compost_from_wild_pollen", "Four Wild Pollen take the place of the rotten flesh or tree bark in "
          "Farmer's Delight's Organic Compost."),
])

def bee_page(path, name, text_):
    return {"type": "patchouli:entity", "entity": MB + path, "name": name, "scale": 1.0, "offset": 0.1, "text": text_}


NEST_NOTE = ("Catch them with a $(item)Bee Cage$() and let them out near your hive.$(br2)Once all its bees are gone, a new "
             "bee moves in after about 20 minutes, as long as the nest is still in one of those biomes.")

entry("bees", "climate", "Climate", "minecraft:snowball", 5, [
    text("Each wild bee likes a climate: $(bold)cold$(), $(bold)mild$() or $(bold)hot$(). It comes from the biome's temperature, "
         "and high up (from y 128) every place counts as cold.$(br2)A bee outside its climate is $(bold)uneasy$(): it stays twice as "
         "long in its hive, so it works at half speed, and now and then it puffs like an angry villager. Nothing dies.", "Comfort"),
    text("A block of the bee's climate within 3 blocks of its hive eases it: it works at three quarters speed instead of half."
         "$(li)Cold: ice, packed ice, blue ice, snow block or powder snow$(li)Hot: a lit campfire or a magma block"
         "$(li)Mild: moss$(br2)Each bee looks for its own climate, so one hive can have ice and a campfire.", "Climate Blocks"),
    text("Look at a bee with Jade to see whether it's comfortable and, if not, why."
         "$(li)Cold: Rime, Frost, Gale, Thunder and Moon Bees$(li)Mild: Meadow, Bloom, Glow and Echo Bees"
         "$(li)Hot: Cinder and Ember Bees$(li)Anywhere: Grave Bees, which are undead", "Which Bee Likes What"),
    text("With $(bold)Serene Seasons$() installed, the season changes the climate too. In winter every place counts as one step "
         "colder, and in summer one step warmer.$(br2)So in winter mild bees in a mild biome are uneasy, while cold bees there "
         "are at home. Bees out of their climate only slow down; they never stop.", "Seasons"),
])
entry("bees", "bloom", "Bloom Bee", MB + "bloom_bee_spawn_egg", 6, [
    bee_page("bloom_bee", "Bloom Bee", "A calm wild bee from flower forests. Any flower is its flower. It works during the day."),
    spot(MB + "bloom_nest", "Sits on the grass in flower forests, with 2 or 3 bees inside. " + NEST_NOTE, "Bloom Nest", link=False),
    text("Near its hive (up to 5 blocks away) a Bloom Bee turns bare dirt into grass, grows small flowers on grass, and now and "
         "then helps a sapling grow a step.$(br2)It only plants ordinary flowers.", "Its Job"),
    centrifuge("Bloom Comb", MB + "bloom_comb", MB + "verdant_pollen", "1 to 3 bone meal, a small flower about 1 time in 3, "
               "and Verdant Pollen about 1 time in 4, plus honey and wax."),
    spot(MB + "verdant_pollen", "Use it on a plant and it works like bone meal on that plant and every plant around it in a 3x3 patch."
         "$(br2)With Ars Nouveau it makes Earth Essence; with Iron's Spells it counts toward nature runes.", "Verdant Pollen", link=False),
    craft("organic_compost_from_verdant_pollen", "Four Verdant Pollen take the place of the tree bark in Farmer's Delight's Organic Compost."),
    text("People say a Bloom Bee is sometimes born wearing a crown of flowers.", "A Rumour"),
])
entry("bees", "glow", "Glow Bee", MB + "glow_bee_spawn_egg", 7, [
    bee_page("glow_bee", "Glow Bee", "A calm bee from lush caves. Its flowers are cave vines and azaleas. It works day and night, "
             "in any weather, and glows softly in the dark."),
    spot(MB + "glow_nest", "Hangs from the ceilings of lush caves, with 2 or 3 bees inside, and gives off a soft light. " + NEST_NOTE,
         "Glow Nest", link=False),
    text("Near its hive (up to 6 blocks away) a Glow Bee ripens cave vines, so they grow glow berries.", "Its Job"),
    centrifuge("Glow Comb", MB + "glow_comb", MB + "glow_wax", "1 or 2 glowstone dust, glow berries about 2 times in 5, a glow ink "
               "sac now and then, and Glow Wax, plus honey."),
    craft("candles_from_glow_wax", "Glow Wax counts as wax in any recipe that takes wax. With string it makes two candles."),
])
entry("bees", "rime", "Rime Bee", MB + "rime_bee_spawn_egg", 8, [
    bee_page("rime_bee", "Rime Bee", "A wild bee from snowy slopes, ice spikes and frozen peaks. Its flowers are the Frost Bloom, "
             "ice, packed ice and snow blocks. It doesn't mind rain or snow."),
    spot(MB + "rime_nest", "Sits on snow or ice in those biomes, with 2 or 3 bees inside. " + NEST_NOTE, "Rime Nest", link=False),
    spot(MB + "frost_bloom", "Grows wild only in snowy and frozen biomes, and gives off a faint cold mist. It takes root on snow "
         "and ice as well as grass and dirt, and fits in a flower pot.", "Frost Bloom", link=False),
    text("Put a cauldron right beside or under a Rime Bee's hive and the bees fill it with powder snow, one level at a time. "
         "They leave a cauldron of water or lava alone.", "Its Job"),
    centrifuge("Rime Comb", MB + "rime_comb", MB + "rime_pollen", "2 to 4 snowballs, packed ice about 1 time in 3, and Rime "
               "Pollen about 1 time in 4, plus honey and wax."),
    spot(MB + "rime_pollen", "With Ars Nouveau it makes Water Essence; with Iron's Spells it counts toward ice runes.",
         "Rime Pollen", link=False),
    text("Keep Rime Bees in a hive somewhere bitterly cold, and one may come back as a " + L("bees/frost", "Frost Bee") + ".",
         "Something Colder"),
    text("Some say one Rime Bee in a thousand wears a crown of ice and a frost cape.", "A Rumour"),
])
entry("bees", "frost", "Frost Bee", MB + "frost_bee_spawn_egg", 8, [
    bee_page("frost_bee", "Frost Bee", "Never found wild. A Rime Bee kept in a hive in the Twilight Forest's snowy forest or "
             "glacier, or in Aquamirae's Ice Maze, may come back as a Frost Bee, about 1 trip in 20 and always by its tenth. "
             "It keeps its genes and name. Its flowers are the Frost Bloom, packed ice and blue ice."),
    text("Hostile mobs that come within 6 blocks of a Frost Bee's hive are slowed (Slowness II) while they stay near. It "
         "never slows players, pets or villagers.", "Its Job"),
    centrifuge("Frost Comb", MB + "frost_comb", MB + "frost_essence", "A block of blue ice, Frost Essence about 1 time in 5, "
               "and with Iron's Spells a Permafrost Shard about 1 time in 10, plus honey and wax."),
    spot(MB + "frost_essence", "With Iron's Spells it counts toward ice runes and ice upgrades.", "Frost Essence", link=False),
    text("Some say a Rime Bee with a crown of ice becomes one in a red scarf when it turns, and that he leaves frost "
         "wherever he flies.", "A Rumour"),
])
entry("bees", "gale", "Gale Bee", MB + "gale_bee_spawn_egg", 9, [
    bee_page("gale_bee", "Gale Bee", "A wild bee from windswept hills and stony peaks. Its only flower is the Stormbloom. It works "
             "in any weather, thunderstorms included."),
    spot(MB + "gale_nest", "Sits on bare stone in those biomes, with 2 or 3 bees inside. " + NEST_NOTE, "Gale Nest", link=False),
    text("A Gale Bee's hive works $(bold)twice as fast$() in a thunderstorm.$(br2)Lightning near a hive of Gale Bees can turn one "
         "into a " + L("bees/thunder", "Thunder Bee") + ".", "Its Job"),
    centrifuge("Gale Comb", MB + "gale_comb", MB + "storm_pollen", "1 or 2 feathers most of the time, a phantom membrane now and "
               "then, and Storm Pollen about 1 time in 4, plus honey and wax."),
    craft("storm_charge_from_storm_pollen", "Storm Pollen makes Storm Charges for " + L("stormforged/arrows", "Stormcharged Arrows")
          + ". With Ars Nouveau it also makes Air Essence."),
])
entry("bees", "thunder", "Thunder Bee", MB + "thunder_bee_spawn_egg", 10, [
    bee_page("thunder_bee", "Thunder Bee", "An angry bee born from lightning. Its only flower is the Stormbloom. It isn't the "
             "Storm Bee, which is bred from Stormbloom crops."),
    text("When lightning strikes within $(bold)8 blocks$() of a hive or nest with " + L("bees/gale", "Gale Bees") + " inside, "
         "one of them may become a Thunder Bee. It happens about 1 time in 4, and by the fifth strike near the same hive it "
         "always does. The bee keeps its genes and its name.$(br2)A $(item)Lightning Rod$() near the hive helps.", "How to Get One"),
    spot(MB + "thunder_nest", "With the Aether installed, Thunder Bees also live wild in nests of packed storm cloud on top of the "
         "Aether's clouds, with 2 or 3 bees inside. " + NEST_NOTE, "Thunder Nest", link=False),
    text("In a thunderstorm, a hive of Thunder Bees guards itself: lightning hits the nearest hostile mob within 8 blocks of the hive, "
         "about once every 5 seconds.$(br2)The bolt starts no fires, and players, pets and villagers are never hit.", "Storm Guard"),
    centrifuge("Thunder Comb", MB + "thunder_comb", MB + "storm_essence", "1 to 3 redstone and Storm Essence about 1 time in 5, plus "
               "honey and wax. With Iron's Spells, a Bottle o' Lightning now and then."),
    spot(MB + "storm_essence", "With Iron's Spells it counts toward lightning runes.", "Storm Essence", link=False),
    text("Very rarely, a Thunder Bee turns up in a winged helmet and a red cape, carrying a tiny hammer.", "A Rumour"),
])

# Moonsilver Bee: only with Storage and Industry (Main's request, owner 21 Dec "Build it"), so the entry is flagged
entry("bees", "moonsilver", "Moonsilver Bee", MB + "moonsilver_bee_spawn_egg", 11, [
    bee_page("moonsilver_bee", "Moonsilver Bee", "A night-blue bee with moonsilver stripes. Its only flower is "
             "$(item)Moonsilver Ore$() from Storage and Industry, the ore found high on mountain tops. It likes the cold."),
    {"type": "mysticalbees:breeding", "header": "Breeding", "parent1": MB + "gale_bee_spawn_egg",
     "parent2": egg("productivebees:iron"), "entity": MB + "moonsilver_bee",
     "text": "Breed a " + L("bees/gale", "Gale Bee") + " with Productive Bees' Iron Bee. Keep Moonsilver Ore near the hive."},
    centrifuge("Moonsilver Comb", MB + "moonsilver_comb", "aof_industry:moonsilver_nugget",
               "1 to 3 Moonsilver nuggets, plus honey and wax."),
], flag="mod:aof_industry")

# ---------------------------------------------------------------- batch 2: the Nether and dark bees (owner, 22 Dec)
entry("bees", "cinder", "Cinder Bee", MB + "cinder_bee_spawn_egg", 12, [
    bee_page("cinder_bee", "Cinder Bee", "A wild bee from nether wastes and basalt deltas. Its flowers are the Emberbell, magma "
             "blocks and nether wart. It likes the heat."),
    spot(MB + "cinder_nest", "Sits on netherrack, basalt or blackstone in those biomes, with 2 or 3 bees inside. Its holes glow "
         "like embers. " + NEST_NOTE, "Cinder Nest", link=False),
    spot(MB + "emberbell", "Grows wild only in nether wastes and basalt deltas, and glows faintly. In the Overworld it takes "
         "root beside fire or lava. It fits in a flower pot and crafts into orange dye.", "Emberbell", link=False),
    text("Near its hive (up to 5 blocks away) a Cinder Bee clears snow layers and melts ice. Where it's cold enough to snow, "
         "including winter with Serene Seasons, it also helps crops there grow now and then.", "Its Job"),
    centrifuge("Cinder Comb", MB + "cinder_comb", MB + "ember_pollen", "1 to 3 charcoal, magma cream about 1 time in 5, and "
               "Ember Pollen about 1 time in 4, plus honey and wax."),
    spot(MB + "ember_pollen", "With Ars Nouveau it makes Fire Essence; with Iron's Spells it counts toward fire runes.",
         "Ember Pollen", link=False),
])
entry("bees", "ember", "Ember Bee", MB + "ember_bee_spawn_egg", 13, [
    bee_page("ember_bee", "Ember Bee", "A fierce bee born from lava. Its flowers are the Emberbell, magma blocks and nether wart. "
             "It likes the heat."),
    text("Keep " + L("bees/cinder", "Cinder Bees") + " in a hive with lava within $(bold)4 blocks$(). Each time one comes out, "
         "it may become an Ember Bee: about 1 time in 20, and always by its tenth trip. It keeps its genes and its name."
         "$(br2)This is the only way to get one.", "How to Get One"),
    text("Furnaces, smokers and blast furnaces within 4 blocks of an Ember Bee hive cook about a quarter faster while they're lit.",
         "Its Job"),
    centrifuge("Ember Comb", MB + "ember_comb", MB + "ember_essence", "1 or 2 blaze powder, Ember Essence about 1 time in 5, "
               "and Ember Honey now and then, plus honey and wax."),
    spot(MB + "ember_essence", "With Iron's Spells it counts toward fire runes. The Ember set will be made from it.",
         "Ember Essence", link=False),
    spot(MB + "ember_honey", "Drink it for 30 seconds of Fire Resistance. It also thaws you out if you're freezing.",
         "Ember Honey", link=False),
])
entry("bees", "grave", "Grave Bee", MB + "grave_bee_spawn_egg", 14, [
    bee_page("grave_bee", "Grave Bee", "An undead bee from soul sand valleys. Its flowers are wither roses, soul fire and soul "
             "campfires. It's comfortable anywhere."),
    spot(MB + "grave_nest", "Sits on soul soil or soul sand in soul sand valleys, with 2 or 3 bees inside. " + NEST_NOTE,
         "Grave Nest", link=False),
    text("Nether wart near its hive (up to 6 blocks away) grows a stage now and then.", "Its Job"),
    centrifuge("Grave Comb", MB + "grave_comb", MB + "soul_wax", "1 to 3 bones and soul sand about 1 time in 5, plus honey "
               "and Soul Wax in place of wax."),
    spot(MB + "soul_wax", "Counts as wax. A Soul Wax over a stick makes 4 soul torches. With Iron's Spells it counts toward "
         "blood runes.", "Soul Wax", link=False),
])
entry("bees", "echo", "Echo Bee", MB + "echo_bee_spawn_egg", 15, [
    bee_page("echo_bee", "Echo Bee", "A quiet bee from the deep dark (and Deeper and Darker's Otherside). Its flowers are the "
             "Echo Bloom, sculk and sculk catalysts. It likes a mild climate."),
    spot(MB + "echo_nest", "Sits on sculk or deepslate in the deep dark, with 2 or 3 bees inside. " + NEST_NOTE,
         "Echo Nest", link=False),
    spot(MB + "echo_bloom", "Grows wild only in the deep dark, and glows faintly. When a sculk sensor within 8 blocks goes off, "
         "it sways. It takes root on sculk and deepslate, fits in a flower pot and crafts into cyan dye.", "Echo Bloom", link=False),
    text("Within 8 blocks of an Echo Bee hive, sculk sensors, shriekers and wardens hear nothing.", "Its Job"),
    centrifuge("Echo Comb", MB + "echo_comb", MB + "echo_pollen", "1 or 2 sculk, Echo Pollen about 1 time in 4, a Bottle o' "
               "Enchanting now and then and, very rarely, an Echo Shard, plus honey and wax."),
    spot(MB + "echo_pollen", "With Ars Nouveau it makes Manipulation Essence; with Iron's Spells it counts toward eldritch runes.",
         "Echo Pollen", link=False),
])
entry("bees", "moon", "Moon Bee", MB + "moon_bee_spawn_egg", 16, [
    bee_page("moon_bee", "Moon Bee", "A calm wild bee from high mountain peaks. Its flowers are the Moonpetal and amethyst clusters. "
             "It only comes out at night, and likes the cold."),
    spot(MB + "moon_nest", "A geode turned into a nest, sitting on stone, calcite, snow or ice on peaks and slopes, and only "
         "from y 120 up, with 2 or 3 bees inside. It glows a little. " + NEST_NOTE, "Moon Nest", link=False),
    spot(MB + "moonpetal", "Grows wild only high on mountains (from y 120). It opens at dusk and closes at dawn, in two steps, "
         "and glows softly while open. Within 3 blocks of a hive it calms the bees one step, day or night. It takes root on stone, "
         "calcite, snow and gravel, fits in a flower pot and crafts into purple dye.", "Moonpetal", link=False),
    text("At night, a Moon Bee hive calms the hives within 6 blocks of it: an uneasy hive becomes content, and an Unhappy one "
         "only uneasy.$(br2)Budding amethyst within 4 blocks of the hive also grows faster at night.", "Its Job"),
    text("On a full moon night a Moon Bee hive works $(bold)twice as fast$(), and now and then a new Moonpetal sprouts on the "
         "grass beside one growing near the hive.", "Full Moon"),
    centrifuge("Moon Comb", MB + "moon_comb", MB + "moon_pollen", "1 or 2 amethyst shards and Moon Pollen about 1 time in 4, "
               "and with Iron's Spells Arcane Essence about 1 time in 10, plus honey and wax."),
    spot(MB + "moon_pollen", "With Ars Nouveau it makes Abjuration Essence; with Iron's Spells it counts toward holy runes.",
         "Moon Pollen", link=False),
    text("Some say a Moon Bee is sometimes found asleep in a nightcap.", "A Rumour"),
])
entry("bees", "ancient", "Ancient Bee", MB + "ancient_bee_spawn_egg", 16, [
    bee_page("ancient_bee", "Ancient Bee", "A bee sealed in amber long ago, brought back to life. It never lives wild and no other "
             "bees breed into it. Its flowers are the Torchflower and the Pitcher Plant."),
    spot(MB + "ancient_amber", "Brushing suspicious sand and gravel in desert temples, desert wells and trail ruins (and Better "
         "Archeology's digs) turns up Ancient Amber about 1 time in 12, in place of what you would have found.", "Ancient Amber"),
    infusion("Bringing It Back", MB + "ancient_amber", ["minecraft:honeycomb", "minecraft:bone_meal", "minecraft:torchflower_seeds",
             "minecraft:honeycomb", "minecraft:bone_meal", "minecraft:torchflower_seeds"], "productivebees:bee_cage",
             "On the Infusion Altar (or the " + L("cultivars/hive_altar", "Hive Altar") + "), the amber gives a bee cage with an "
             "Ancient Bee inside."),
    text("It is slow: it stays in its hive twice as long as other bees. A " + L("bees/moon", "Moon Bee") + " hive within "
         "$(bold)8 blocks$() wakes it up, and it works at normal speed.", "Slow, Unless"),
    centrifuge("Ancient Comb", MB + "ancient_comb", MB + "ancient_nectar", "1 to 3 clay, Ancient Nectar about 1 time in 10, a "
               "pottery sherd about 1 time in 7, Torchflower seeds and Pitcher Pods now and then, and about 1 time in 100 each a "
               "Wayfinder, Raiser, Shaper or Host armor trim template or a Sniffer Egg, plus honey and wax. With Better Archeology, "
               "its artifact shards and now and then an unidentified artifact."),
    spot(MB + "ancient_nectar", "One Ancient Nectar with any Mystical Agriculture seed on the Infusion Altar makes an "
         + L("garden/heirloom", "Heirloom Seed") + ".", "Ancient Nectar", link=False),
    text("One old note tells of an Ancient Bee that came out of its amber still wrapped from head to tail.", "A Rumour"),
])

entry("bees", "neighbours", "Neighbours", "minecraft:beehive", 17, [
    text("Our bees care who lives next door. Some kinds $(bold)feud$() when their hives are within 5 blocks of each other:"
         "$(li)Hot bees (Cinder, Ember) with cold bees (Rime, Frost)$(li)The Grave Bee with any living bee"
         "$(br2)A bee with one problem (a feud, the wrong climate, or a crowd) is $(bold)uneasy$() and works at half speed. "
         "With two at once it is $(bold)Unhappy$() and works at a quarter speed.", "Feuds"),
    text("Feuding bees that meet in the air scuffle: they push apart, buzz angrily, and now and then one stings the other. "
         "A sting never takes a bee below 2 health.$(br2)An Echo Bee hive with 3 or more other hives within 8 blocks is "
         "crowded.$(br2)A bee left Unhappy for three in-game days leaves its hive for good, and forms a "
         + L("bees/swarms", "swarm") + " on a tree nearby if there is one.", "Trouble"),
    text("$(li)A $(bold)steaming pot$() (a water cauldron on a lit campfire) within 5 blocks of a hot hive and a cold hive "
         "ends their feud, and gives " + L("combos/steam", "Mist Pollen") + ".$(li)A Moonpetal within 3 blocks of a living bee's "
         "hive ends its feud with Grave Bees.$(li)A Moon Bee hive calms its neighbours at night.$(li)Look at a bee with Jade "
         "to see what is wrong.", "Making Peace"),
    text("Some neighbours help each other:$(li)A Gale Bee hive near a Thunder Bee hive gets its storm speed in any rain."
         "$(li)Crops near both Meadow and Bloom Bees count every visit a little more, so they reach Thriving sooner.", "Good Neighbours"),
    spot(MB + "calm_hive_upgrade", "A Productive Bees hive upgrade. Bees in a hive with one are never uneasy or Unhappy, "
         "whatever their climate or neighbours.", "Calm Hive Upgrade", link=False),
])
entry("bees", "swarms", "Swarms", MB + "moonpetal", 18, [
    text("Now and then a swarm of wild bees hangs under a tree's leaves near you: a clump of wax with bees crawling on it. "
         "It stays about ten minutes, then flies off.$(br2)Swarms come to trees with natural leaves and open sky, in a "
         "biome where their nests grow, when their bees would be out. Any one spot gets one at most every 1 to 2 days.", "Swarms"),
    text("$(bold)Your garden decides who comes.$() The more of a bee's flowers grow near a tree (up to 8 count), the likelier "
         "its swarm is there. A Thriving Mystical Agriculture farm draws Meadow and Bloom Bees; a Moonpetal patch draws Moon "
         "Bees.", "Drawing a Swarm"),
    text("A swarm holds three bees.$(li)An empty $(item)Bee Cage$() takes one.$(li)An empty hive within 4 blocks takes in "
         "all that are left.$(li)Breaking the swarm lets the bees out, angry at you.", "Catching One"),
    text("Swarm bees have one gene a step higher than nest bees. One swarm in 20 carries a rare look-alike, and a Moon Bee "
         "swarm leaves a Moonpetal or two behind.$(br2)How often swarms come is in the config, in the wild bees section.",
         "Worth Chasing"),
])

# ---------------------------------------------------------------- Rare combinations
entry("combos", "about", "Rare Combinations", MB + "mister", 0, [
    text("Some bees, kept together in the right way, bring home things no bee makes alone, and those things lead into "
         "Mystical Agriculture, Iron's Spells and the deep dark.$(br2)The extra item comes with the bee's normal comb, as it "
         "comes home to its hive.", "Bees Together"),
])
entry("combos", "steam", "Steam Garden", MB + "mist_pollen", 1, [
    text("A hot bee (Cinder or Ember) and a cold bee (Rime or Frost) feud, unless a $(bold)steaming pot$() (a water cauldron "
         "on a lit campfire) stands within 5 blocks of both their hives. Then both visit the steam, and about 1 trip in 5 "
         "they bring home Mist Pollen.", "Steam Garden"),
    craft("mister", "Three copper ingots, glass on either side of a Mist Pollen, and a wooden slab for its foot."),
    spot(MB + "mister", "Load it with Mist Pollen by hand or with a hopper (it holds 64). While it has pollen, every crop in the "
         "5x5 around it, one block up or down, stays $(bold)Thriving$() with no bees needed. One pollen lasts 5 minutes. "
         "Right-click with an empty hand to take the pollen back out.", "The Mister", link=False),
    craft("calm_hive_upgrade", "Four Mist Pollen round an Upgrade Base, with honeycomb blocks in the corners, like Productive "
          "Bees' own upgrades. See " + L("bees/neighbours", "Neighbours") + "."),
])
entry("combos", "storm", "Storm-Fed Field", MB + "charged_pollen", 2, [
    text("In a thunderstorm, every Thriving crop within 8 blocks of a working Thunder Bee hive grows a stage every minute, and "
         "hybrid seeds turn up there three times as often.$(br2)About one minute in four, a harmless bolt (no fire, no "
         "damage) strikes one of those crops and leaves Charged Pollen.", "Storm-Fed Field"),
    spot(MB + "charged_pollen", "Used on a Mystical Agriculture $(item)Growth Accelerator$(), it makes it work twice as fast for "
         "one in-game day. Using another starts the day over.", "Charged Accelerators", link=False),
])
entry("combos", "graveyard", "Moonlit Graveyard", MB + "ghost_comb", 3, [
    text("On full-moon nights, Grave Bees and Moon Bees whose hives are within 8 blocks of each other sometimes bring home "
         "Ghost Comb (about 1 trip in 4).", "Moonlit Graveyard"),
    centrifuge("Ghost Comb", MB + "ghost_comb", MB + "ectoplasm", "1 or 2 soul sand, Soulium Dust about 2 times in 5, "
               "Ectoplasm about 1 time in 3, plus Soul Wax and honey."),
    spot(MB + "ectoplasm", "Right-click it onto a Mystical Agriculture $(item)Soul Jar$() that already holds souls (or use it "
         "with the jar in your other hand) to add one soul of that kind. It never fills past the jar's limit.", "Ectoplasm", link=False),
    dict(text("Ectoplasm counts as a blood ingredient for Iron's Spells. Among the blood spells is $(bold)Raise Swarm$(): it "
              "calls up ghost bees round you that sting what you fight for 15 seconds, 3 at level 1 and one more each level. "
              "Their stings grow with your blood spell power.", "Raise Swarm"), flag="mod:irons_spellbooks"),
])
entry("combos", "grove", "Silent Grove", MB + "hush_comb", 4, [
    text("An Echo Bee hive and a Moon Bee hive within 8 blocks of each other, with $(bold)no other hive$() that close, make a "
         "silent grove. Their bees sometimes bring home Hush Comb (about 1 trip in 5).", "Silent Grove"),
    centrifuge("Hush Comb", MB + "hush_comb", MB + "hush_pollen", "1 or 2 sculk, Hush Pollen about 1 time in 3 and an Echo Shard "
               "about 1 time in 7, plus honey and wax."),
    craft("muffling_charm", "String over an Echo Shard, with Hush Pollen on either side and one below."),
    spot(MB + "muffling_charm", "Worn in a charm slot or just carried, your steps and actions don't set off sculk sensors or "
         "shriekers. Made for ancient cities and the Otherside. A warden within 8 blocks still hears you.", "Muffling Charm", link=False),
    spot(MB + "hush_pollen", "With Iron's Spells it counts toward eldritch runes.", "Hush Pollen", link=False),
])

# ---------------------------------------------------------------- Stormforged (phase 5)
def ingot(set_id, name, family, hybrid, rare):
    return infusion(name + " Ingot", "minecraft:netherite_ingot",
                    [AG + "insanium_ingot", family, hybrid, rare, AG + "insanium_ingot", family, hybrid, rare],
                    MB + set_id + "_ingot", "Made on the $(item)Infusion Altar$(). A full set of armor takes $(bold)24$().")

entry("stormforged", "overview", "Stormforged Set", MB + "stormforged_chestplate", 0, [
    spot(MB + "stormforged_chestplate", "Armor and weapons built around $(bold)Charge$(): hit, block and stand in the rain to fill it, "
         "then spend it on lightning.", "Storm Gear"),
    text("$(li)" + L("stormforged/ingot", "The Stormforged Ingot") + "$(li)" + L("stormforged/charge", "Charge") +
         "$(li)" + L("stormforged/armor", "The Armor") + "$(li)" + L("stormforged/hammer", "Thunderstrike Hammer") +
         "$(li)" + L("stormforged/spear", "Tempest Spear") + "$(li)" + L("stormforged/staff", "Stormcaller Staff") +
         "$(li)" + L("stormforged/bulwark", "The Bulwark") + "$(li)" + L("stormforged/arrows", "Charges and Arrows"), "In This Section"),
])
entry("stormforged", "ingot", "The Stormforged Ingot", MB + "stormforged_ingot", 1, [
    ingot("stormforged", "Stormforged", MB + "storm_essence", MA + "stormbloom_essence", MB + "charged_pollen"),
    text("Every Stormforged piece is crafted from these ingots like normal armor and tools: helmet 5, chestplate 8, leggings 7, "
         "boots 4. The weapons use $(item)Blaze Rods$() for handles.$(br2)Storm Essence comes from Thunder Bees, Charged Pollen "
         "from Thriving Stormbloom crops.", "Then Craft"),
    craft("sets/stormforged_helmet", None, "sets/stormforged_chestplate"),
    craft("sets/stormforged_leggings", None, "sets/stormforged_boots"),
])
entry("stormforged", "charge", "Charge", "minecraft:lightning_rod", 2, [
    text("Charge goes from $(bold)0 to 100$() and shows as a thin cyan bar above your hotbar while you hold a Stormforged weapon "
         "or wear two pieces.$(li)Hit a mob: +5 (+8 with the hammer)$(li)Block with the Bulwark: +5$(li)In the rain: double"
         "$(li)Under a thunderstorm, or struck by lightning: full at once", "Filling It"),
    text("Each weapon spends it differently: the hammer's slam takes all 100, the spear's lightning all 100, the staff 50 a cast, "
         "the Bulwark's thunderclap all 100 and Storm Dash 30.$(br2)Charge stays when you log out and is lost when you die.", "Spending It"),
])
entry("stormforged", "armor", "Stormforged Armor", MB + "stormforged_helmet", 3, [
    spot(MB + "stormforged_helmet", "Helmet 7, Chestplate 12, Leggings 10, Boots 7 armor, toughness 5 a piece. Never breaks. Each piece "
         "adds $(bold)1 heart$(), 10% knockback resistance and 10% less magic damage.", "Stats"),
    text("$(li)Every piece: Protection V$(li)Helmet: Respiration III, Aqua Affinity$(li)Leggings: Swift Sneak III"
         "$(li)Boots: Feather Falling IV, Depth Strider III$(br2)With Iron's Spells: +125 mana and +5% lightning spell power a piece. "
         "With Ars Nouveau: +50 mana a piece.", "Built In"),
    text("$(li)$(bold)Storm Dash$(): jump, then press jump again in the air to dash forward on a lightning trail (30 Charge, every 3 seconds)."
         "$(li)Lightning does you no harm."
         "$(li)Thunder Bees within 16 blocks strike whatever hurts you."
         "$(li)+25% lightning spell power and +15% lightning resistance with Iron's Spells.", "Full Set"),
])
entry("stormforged", "hammer", "Thunderstrike Hammer", MB + "thunderstrike_hammer", 4, [
    spot(MB + "thunderstrike_hammer", "Slow and heavy. A full swing chains lightning from the mob you hit to $(bold)3 more$() nearby. "
         "Built in: Sharpness V, Looting III.", "Heavy Hits"),
    text("At full Charge, $(bold)crouch and strike the ground$(): a shockwave knocks back every hostile within 5 blocks and lightning "
         "strikes each one. It spends all your Charge.$(br2)Lightning only ever hits hostile mobs: never players, pets, villagers or golems.", "The Slam"),
    craft("sets/thunderstrike_hammer"),
])
entry("stormforged", "spear", "Tempest Spear", MB + "tempest_spear", 5, [
    spot(MB + "tempest_spear", "Hold right-click and let go to throw it, like a trident. It always flies back to you, and flies faster "
         "in the rain. If you are gone when it turns back, it drops where it is.", "Thrown"),
    text("At full Charge, the spear calls down a $(bold)lightning bolt$() where it lands and spends the Charge. A full Stormforged set "
         "keeps you safe from your own bolt.", "Lightning"),
    craft("sets/tempest_spear"),
])
entry("stormforged", "staff", "Stormcaller Staff", MB + "stormcaller_staff", 6, [
    spot(MB + "stormcaller_staff", "Right-click to spend $(bold)50 Charge$() and throw chain lightning at the mob you look at, or the "
         "nearest hostile within 12 blocks. It needs no mana.", "Chain Lightning"),
    dict(text("In your main hand it counts as a lightning staff: +25% lightning spell power, +10% spell power and +200 mana.",
              "Iron's Spells"), flag="mod:irons_spellbooks"),
    craft("sets/stormcaller_staff"),
])
entry("stormforged", "bulwark", "The Bulwark", MB + "stormforged_shield", 7, [
    spot(MB + "stormforged_shield", "A shield that never breaks. Every blocked hit adds Charge. Block at $(bold)full Charge$() and a "
         "thunderclap throws every attacker within 4 blocks back. Built in: Thorns III.", "Stormforged Bulwark"),
    craft("sets/stormforged_shield", "Its handle is woven with Wardweave."),
    craft("wardweave", "Woven from Wardlace Essence, Ward Resin and Nursery Wax. Both set shields use it."),
])
entry("stormforged", "arrows", "Charges and Arrows", MB + "stormcharged_arrow", 8, [
    craft("storm_charge", "Makes 4. Storm Resin comes from the Storm Bee's combs."),
    craft("stormcharged_arrow", "One arrow and one Storm Charge make one. Fired from any bow, its lightning jumps to 2 more hostile mobs."),
])

# ---------------------------------------------------------------- Soulforged (phase 5)
entry("soulforged", "overview", "Soulforged Set", MB + "soulforged_chestplate", 0, [
    spot(MB + "soulforged_chestplate", "Purple bone armor built around $(bold)Souls$(): kills fill them, and they come back as ghost bees "
         "that fight beside you.", "Necromancy"),
    text("$(li)" + L("soulforged/ingot", "The Soulforged Ingot") + "$(li)" + L("soulforged/souls", "Souls") +
         "$(li)" + L("soulforged/armor", "The Armor") + "$(li)" + L("soulforged/scythe", "Soul Scythe") +
         "$(li)" + L("soulforged/staff", "Gravecaller Staff") + "$(li)" + L("soulforged/bow", "Wailing Bow") +
         "$(li)" + L("soulforged/ward", "Bone Ward"), "In This Section"),
])
entry("soulforged", "ingot", "The Soulforged Ingot", MB + "soulforged_ingot", 1, [
    ingot("soulforged", "Soulforged", MA + "duskshade_essence", MB + "ectoplasm", MB + "soul_wax"),
    text("Every Soulforged piece is crafted from these ingots like normal armor and tools. The weapons use $(item)Bones$() for "
         "handles.$(br2)Duskshade Essence comes from the Duskshade cultivar, Ectoplasm from a haunted hive and Soul Wax from the Soul Bee's combs.", "Then Craft"),
    craft("sets/soulforged_helmet", None, "sets/soulforged_chestplate"),
    craft("sets/soulforged_leggings", None, "sets/soulforged_boots"),
])
entry("soulforged", "souls", "Souls", "minecraft:soul_lantern", 2, [
    text("Souls go from $(bold)0 to 20$() and show as a pale blue bar above your hotbar while you hold a Soulforged weapon "
         "or wear two pieces.$(li)Kill a hostile mob: +1 (+2 with the Soul Scythe)$(li)Block with the Bone Ward: +1", "Filling Them"),
    text("When the bar fills, the souls rise as $(bold)3 ghost bees$() that fight beside you for 15 seconds, and the bar empties.$(br2)"
         "The Gravecaller Staff spends Souls before that, 5 a bee. Souls stay when you log out and are lost when you die.", "Letting Them Out"),
])
entry("soulforged", "armor", "Soulforged Armor", MB + "soulforged_helmet", 3, [
    spot(MB + "soulforged_helmet", "Same numbers as Stormforged: 36 armor in all, toughness 5 a piece, 1 heart, 10% knockback "
         "resistance and 10% less magic damage a piece. Never breaks.", "Stats"),
    text("The same enchantments as Stormforged are built in.$(br2)With Iron's Spells: +125 mana and +5% blood spell power a piece, "
         "+25% blood spell power and +15% blood resistance for the full set. With Ars Nouveau: +50 mana a piece.", "Built In"),
    text("Once every $(bold)5 minutes$(), a hit that would kill you leaves you at $(bold)4 hearts$() instead, and 3 ghost bees burst out "
         "to fight for you.$(br2)A Totem of Undying in your hand is used first; Last Breath waits for the next time.", "Full Set: Last Breath"),
])
entry("soulforged", "scythe", "Soul Scythe", MB + "soul_scythe", 4, [
    spot(MB + "soul_scythe", "A full swing cuts every hostile in a wide arc in front of you and heals you $(bold)1 health$() for each "
         "mob it hits, up to 3. Its kills give 2 Souls. Built in: Sharpness V, Looting III.", "Wide Sweep"),
    craft("sets/soul_scythe"),
])
entry("soulforged", "staff", "Gravecaller Staff", MB + "gravecaller_staff", 5, [
    spot(MB + "gravecaller_staff", "Right-click to raise a $(bold)ghost bee for every 5 Souls$(), up to 3 at once. They fight for "
         "15 seconds.", "Raise the Dead"),
    dict(text("In your main hand it counts as a blood staff: +25% blood spell power, +10% spell power and +200 mana. It pairs with "
              "the $(bold)Raise Swarm$() spell, which calls the same ghost bees.", "Iron's Spells"), flag="mod:irons_spellbooks"),
    craft("sets/gravecaller_staff"),
])
entry("soulforged", "bow", "Wailing Bow", MB + "wailing_bow", 6, [
    spot(MB + "wailing_bow", "Draws fast and hits hard. An arrow that hits a mob leaves a $(bold)soul wisp$() that hunts the nearest "
         "hostile within 12 blocks and bites it for 4. Built in: Power V, Punch II.", "Soul Wisps"),
    craft("sets/wailing_bow"),
])
entry("soulforged", "ward", "Bone Ward", MB + "bone_ward", 7, [
    spot(MB + "bone_ward", "A shield that never breaks. Each blocked hit gives a Soul. Built in: Thorns III.", "Bone Ward"),
    craft("sets/bone_ward", "Its handle is woven with Wardweave."),
])

# ---------------------------------------------------------------- Beeswax and Lights (phase 4)
entry("decor", "beeswax", "Beeswax Blocks", MB + "smooth_beeswax", 0, [
    text("Productive Bees' $(item)wax$() makes a family of building blocks, paler and smoother than a honeycomb block."
         "$(li)$(bold)Smooth Beeswax$(): four wax"
         "$(li)$(bold)Beeswax Tiles$(): four Smooth Beeswax make four"
         "$(li)$(bold)Carved Beeswax$(): two Smooth Beeswax Slabs, one on the other"
         "$(br)Smooth Beeswax and Beeswax Tiles also come as stairs and slabs, and a stonecutter makes all of them.", "Beeswax"),
    craft("smooth_beeswax", None, "beeswax_tiles"),
    craft("carved_beeswax", None, "smooth_beeswax_stairs"),
])
entry("decor", "lights", "Wax Candles and the Moonpetal Lantern", MB + "glow_wax_candle", 1, [
    craft("glow_wax_candle", "Light without fire. It comes lit, a bare hand turns it off and on again, and it keeps glowing underwater."),
    craft("soul_wax_candle", "Lit like any candle, with a soul-blue flame. Grave Bees take it as their flower."),
    craft("moonpetal_lantern", "A Moonpetal in an iron lantern gives a soft lavender light. It stands or hangs like any lantern."),
])

# ---------------------------------------------------------------- Reference
entry("reference", "numbers", "All the Numbers", "minecraft:clock", 0, [
    text("$(li)Bee search range: 6 blocks$(li)Hover time: 2 s$(li)Rest between visits: 30 s"
         "$(li)Mark lasts: 3 days$(li)Bloom Pollen: 25% / 40%$(li)Matching: 45% to 25%", "Pollination"),
    text("$(li)Thriving lasts: 10 min (12000 ticks)$(li)Visit points needed: 2$(li)Matching bee: 2 points, any other bee: 1"
         "$(li)Variety: 3 kinds within 4 blocks, lasts 2x as long$(li)Extra growth stage: 50%$(li)Extra essence: 10%", "Thriving Crops"),
    text("$(li)Garden Post reach: 3 blocks (7x7), 1 up or down$(li)Wreath: 25%$(li)Bloom Bundle: 1.5x$(li)Essence Charm: 5% per tier"
         "$(li)Crossing: 5% a visit, 1 block gap, 1 min$(li)Hybrid Pollen: 15% drop, 5x crossing", "Garden Posts and Crossing"),
    text("$(li)Chain lightning: 10 a mob, 4 blocks between hops$(li)Hammer slam: 16 within 5 blocks$(li)Staff: 15 a mob"
         "$(li)Hammer 85 damage, scythe 72, spear 62 (68 thrown), staffs 50$(li)Soul wisp: 4, ghost bee sting: 5", "Sets"),
    text("$(li)Tending reach: 6 blocks each side, 4 down, 2 up$(li)Nest: 2 or 3 bees, room for 3$(li)Nests: 1 try per 12 chunks$(li)New bee in an emptied nest: 20 min (24000 ticks)"
         "$(li)Wild Pollen from a Meadow Comb: 25%", "Meadow Bee"),
    text("$(li)Bloom, Gale and Rime nests: 1 try per 16, 12 and 12 chunks$(li)Glow nests: 1 try per 8 chunks$(li)Thunder Bee from "
         "lightning: 25%, sure by the 5th strike, 8 blocks$(li)Storm guard: 8 blocks, 6 damage, 5 s$(li)Uneasy bees: half speed", "Wild Bees"),
    text("$(li)Ancient Amber: about 1 brush in 12$(li)Ancient Bee: twice as slow, normal with a Moon hive within 8$(li)Ancient Nectar: 1 comb in 10"
         "$(li)Heirloom crops: Thriving lasts 2x$(li)Field Notes: about 1 chest in 7, or 3 emeralds$(li)Full moon: Moon hives 2x, "
         "Moonpetal spreads 1 time in 10$(li)Thunder nests: 1 try per 8 chunks", "Discoveries"),
    text("Every number here can be changed in $(item)config/mysticalbees-common.toml$(). The book keeps the default values.", "Changing Them"),
])
NOTES = [
    ("lightning", "Struck by lightning", "A storm came through and lightning hit right beside my Gale Bee hive. That evening two "
     "bees came home yellow and crackling. I've kept a lightning rod by the hives ever since."),
    ("lava", "Too close to the lava", "I moved my Cinder Bees next to a lava pool to keep them warm. A few trips later one came back "
     "glowing like a coal. Ember Bees, the miners call them."),
    ("cold", "The coldest place", "Snowy bees never change in my yard. Take them somewhere truly frozen, like the glaciers past the "
     "Twilight portal, and they come back bluer and harder. The cold does something to them."),
    ("amber", "A bee in the amber", "I was brushing sand at an old desert temple and found a lump of amber with a bee inside it. "
     "Put it on the altar with honeycomb, bone meal and torchflower seeds, and it woke up."),
    ("clouds", "Nests in the clouds", "Up in the floating lands I found a nest sitting right on top of a cloud, humming with static. "
     "Thunder Bees, wild, nowhere near a storm."),
    ("full_moon", "Under the full moon", "Under a full moon my Grave Bee hive and my Moon Bee hive both went out together, and came "
     "back with a pale comb I'd never seen. It only happens when the moon is full."),
    ("quiet", "A quiet corner", "My Echo Bees hate company. When I left them alone with only a Moon Bee hive nearby, they started "
     "bringing home a strange grey comb."),
    ("steam", "Steam over the pot", "I set a pot of water over a campfire between two hives to see what the bees would do. They "
     "loved the steam, and brought home a fine grey pollen."),
    ("wrapped", "The wrapped one", "Most bees I've woken from amber come out red as clay. One came out wrapped from head to tail, "
     "like something out of a tomb. I've never seen another."),
]
entry("reference", "notes", "Beekeeper's Notes", MB + "field_notes", 2, [
    text("Pages from an old beekeeper's notebook turn up in dungeon and ruin chests, and the wandering trader sometimes sells "
         "one. Use a page to add it here.", "Beekeeper's Notes")] + [
    {**text(body, title), "advancement": f"mysticalbees:notes/{nid}"} for nid, title, body in NOTES])

# ---- phase 7a: the Nectar Still and its tonics
entry("still", "still", "Nectar Still", MB + "nectar_still", 0, [
    spot(MB + "nectar_still", "The $(bold)Nectar Still$() brews honey and an essence into $(bold)tonics$(). It has no screen: you work "
         "it by hand, or with hoppers and pipes.", "Nectar Still"),
    craft("nectar_still"),
    text("Right-click it with a $(item)Honey Bottle$() to pour the honey in; it holds four bottles' worth. Honey Buckets and piped "
         "honey work too.$(br2)Then right-click it with an essence. With a bottle's worth of honey and one essence inside, it starts "
         "to brew: the honey in the glass turns the tonic's colour and bubbles for about 20 seconds.", "Brewing"),
    text("Each batch makes $(bold)3 tonics$(). Right-click with a $(item)Glass Bottle$() to take one out. The next batch starts once "
         "all three are bottled.$(br2)Right-click with $(item)Gunpowder$() first to make the batch $(bold)Splash Tonics$(), which you "
         "throw. Each batch uses one.$(br2)Sneak and right-click with an empty hand to take back the essence, gunpowder and "
         "spare bottles.", "Bottling"),
    text("A hopper or pipe can feed it from any side: honey bottles, essences, gunpowder and glass bottles all go where they belong. "
         "Honey bottles leave their empty bottle inside.$(br2)A hopper underneath takes bottled tonics out, using the glass bottles "
         "inside it.", "Hoppers"),
])
TONIC_PAGES = [
    ("Inferium Essence", "Growth", "Thrown on crops: every crop within 2 blocks becomes $(bold)Thriving$() at once. Always a Splash Tonic."),
    ("Honeybloom Essence", "the Hive", "Thrown on a Productive Bees hive: its bees work $(bold)twice as fast$() for 10 minutes. Always a Splash Tonic."),
    ("Moon Pollen", "Calm", "Thrown on a hive: its bees are $(bold)content$() for 10 minutes, whatever is wrong, like a Calm Hive Upgrade. Always a Splash Tonic."),
    ("Storm Essence", "the Storm", "Speed II and Haste for 3:00."),
    ("Ember Essence", "Embers", "Fire Resistance and Strength for 3:00."),
    ("Frost Essence", "Frost", "Resistance and $(bold)Frost Ward$() for 3:00. Frost Ward stops you freezing, even in powder snow."),
    ("Mossbloom Essence", "Verdance", "Regeneration II for 1:00."),
    ("Echo Pollen", "Echoes", "Night Vision and $(bold)Hush$() for 3:00. With Hush, your steps make no vibration, so sculk sensors and the Warden don't hear you walk."),
    ("Ancient Nectar", "the Ancients", "Luck II for 5:00: better finds when fishing and brushing."),
    ("Arcane Essence", "Mana", "Restores 200 mana. Needs Iron's Spells 'n Spellbooks."),
]
entry("still", "tonics", "Tonics", MB + "nectar_still", 1, [
    text("What goes in decides the tonic. Splash Tonics thrown at players and mobs work like splash potions: the closer, the longer "
         "the effect lasts.", "Tonics")] + [
    text(f"$(bold){ess}$(br2)$()" + desc, f"Tonic of {name}") for ess, name, desc in TONIC_PAGES])

entry("reference", "other_mods", "Other Mods", "minecraft:crafting_table", 3, [
    text("$(bold)Create$(): a Mechanical Press opens this mod's combs, giving what a centrifuge gives except the honey. Create's "
         "harvesters keep a Thriving crop's extra essence.$(br2)$(bold)Serene Seasons$(): winter makes every place a step colder for "
         "bees, and summer a step warmer. See " + L("bees/climate", "Climate") + ".", "Create and Serene Seasons"),
    text("$(bold)Farmer's Delight$(): the Cooking Pot makes $(item)Ember-Glazed Ham$() from Smoked Ham, Ember Honey and an "
         "Emberbell, and $(item)Honey Cake Slices$() from wheat, an egg, a Honey Bottle and Bloom Pollen.$(br2)$(bold)Hexerei$(): this "
         "mod's flowers go in Herb Jars, and Nursery, Glow and Soul Wax melt into candle wax in the Mixing Cauldron.", "Kitchens and Candles"),
    text("$(bold)Tinkers' Construct$(): two weapon modifiers.$(li)$(bold)Stormcharged$() (4 Storm Essence and a Lightning Rod): "
         "melee hits can call lightning down on the target while it rains, more often in a thunderstorm."
         "$(li)$(bold)Soul Siphon$() (Ectoplasm, a Ghast Tear and Soul Sand, up to level 3): critical hits on undead heal you.", "Tinkers' Construct"),
])

entry("reference", "selftest", "Testing Everything", "minecraft:command_block", 1, [
    text("Operators can type $(bold)/mysticalbees selftest$() in a world with cheats on.$(br2)"
         "It builds a small test setup in the air above you and checks every item, recipe, bee, crop, charm, cross and set ability."),
    text("Each check prints a $(#2a8a2a)PASS$(), $(#b8860b)WARN$() or $(#b02020)FAIL$() line in chat. When it's done it removes everything it placed.$(br2)A WARN usually means an optional mod isn't installed.", "Self-Test Command"),
])
print("ok")
