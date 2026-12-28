"""Mystical Bees chapter for Adventures of Fairytale, same style as 42_the_mystic_harvest.
Usage: python3 mb_quests.py <ftbquests/quests dir>"""
import os, re, sys, random
Q = sys.argv[1]; CH = os.path.join(Q, 'chapters'); FN = '44_storm_and_pollen'
existing = set()
for f in os.listdir(CH):
    if f.startswith(FN): continue
    existing |= set(re.findall(r'\bid: "([0-9A-F]{16})"', open(os.path.join(CH, f)).read()))
existing |= set(re.findall(r'\bid: "([0-9A-F]{16})"', open(os.path.join(Q, 'chapter_groups.snbt')).read()))
rnd = random.Random(20261129)
def nid():
    while True:
        s = rnd.choice('1234567') + ''.join(rnd.choice('0123456789ABCDEF') for _ in range(15))
        if s not in existing: existing.add(s); return s
def esc(s): return s.replace('\\', '\\\\').replace('"', '\\"')
MB, MA = 'mysticalbees:', 'mysticalagriculture:'
# title, icon, [(task item, count)], description, (reward item, count), xp
REMOVED = None  # a removed quest with one task: its 4 ids are still drawn so every later id stays the same
QUESTS = [
 ("Bloom Pollen", MB+"bloom_pollen", [(MB+"bloom_pollen", 4)],
  "Plain bees that pollinate Inferium crops sometimes leave Bloom Pollen at harvest. Keep a hive within 6 blocks of the crops.",
  ("productivebees:honey_treat", 8), 80),
 ("Honeybloom", MA+"honeybloom_seeds", [(MA+"honeybloom_seeds", 1)],
  "Plant Inferium next to a flower crop and keep both Thriving: a bee that visits one, then the other, can drop a Honeybloom seed. You can also infuse Inferium seeds with Bloom Pollen, honeycomb and Prudentium.",
  (MA+"inferium_essence", 32), 100),
 ("The Honeybloom Bee", MB+"nursery_wax", [(MB+"nursery_wax", 4)],
  "Breed an Inferium Bee with a Mason Bee and give it a Honeybloom Flower. Its combs spin into Nursery Wax.",
  ("minecraft:honeycomb_block", 4), 120),
 ("Hang a Charm", MB+"garden_post", [(MB+"garden_post", 1)],
  "Craft a Garden Post and hang a charm on it, such as a Honeycomb Wreath. The charm helps every crop within 3 blocks of the post and never wears out.",
  ("minecraft:copper_block", 4), 120),
 ("Stormbloom", MA+"stormbloom_seeds", [(MA+"stormbloom_seeds", 1)],
  "Plant Air and Redstone crops side by side and let bees make both Thriving. A bee that visits one, then the other, can drop a Stormbloom seed between them.",
  ("minecraft:redstone_block", 4), 150),
 ("Charged Pollen", MB+"charged_pollen", [(MB+"charged_pollen", 2)],
  "Thriving Stormbloom crops can drop Charged Pollen at harvest. Hang it on a Garden Post near Air and Redstone to cross more Stormbloom.",
  (MA+"fertilized_essence", 8), 180),
 ("The Storm Bee", MB+"storm_resin", [(MB+"storm_resin", 4)],
  "Breed an Iron Bee with a Redstone Bee and give it a Stormbloom Flower. Its combs spin into Storm Resin.",
  ("minecraft:lightning_rod", 2), 200),
 REMOVED,  # was the Thunder Bell quest (item removed in 1.2.0); its ids stay reserved so later quests keep players' progress
 ("Wardlace", MA+"wardlace_seeds", [(MA+"wardlace_seeds", 1)],
  "Plant Iron and Obsidian crops side by side and keep both Thriving. A bee that visits one, then the other, can drop a Wardlace seed between them.",
  ("minecraft:amethyst_block", 4), 250),
 ("Warding Pollen", MB+"warding_pollen", [(MB+"warding_pollen", 2)],
  "Thriving Wardlace crops can drop Warding Pollen at harvest. Hang it on a Garden Post near Iron and Obsidian to cross more Wardlace.",
  (MA+"prudentium_essence", 16), 300),
 ("The Ward Bee", MB+"ward_resin", [(MB+"ward_resin", 4)],
  "Breed an Amethyst Bee with an Obsidian Bee and give it a Wardlace Flower. Its combs spin into Ward Resin.",
  ("minecraft:crying_obsidian", 4), 300),
 ("Crownflower", MA+"crownflower_seeds", [(MA+"crownflower_seeds", 1)],
  "Plant Stormbloom and Wardlace side by side and keep both Thriving. A bee that visits one, then the other, can drop a Crownflower seed between them.",
  ("minecraft:gold_block", 2), 400),
 ("Sovereign Pollen", MB+"sovereign_pollen", [(MB+"sovereign_pollen", 1)],
  "Thriving Crownflower crops can drop Sovereign Pollen at harvest. It goes into Crownflower Seeds and helps cross more Crownflower.",
  (MA+"tertium_essence", 16), 500),
 ("The Crown Bee", MB+"royal_resin", [(MB+"royal_resin", 2)],
  "Breed a Storm Bee with a Ward Bee and give it a Crownflower Flower. Its combs spin into Royal Resin.",
  ("minecraft:diamond", 4), 500),
 ("Storm Ingredients", MB+"charged_pollen", [(MB+"storm_essence", 2), (MB+"charged_pollen", 2)],
  "Storm Essence comes from Thunder Bees' combs, Charged Pollen from Thriving Stormbloom crops. With Stormbloom Essence and Insanium Ingots they make the Stormforged Ingot.",
  (MA+"imperium_essence", 8), 600),
 ("Seal and Sigil", MB+"crown_sigil", [(MB+"royal_seal", 1), (MB+"crown_sigil", 1)],
  "Press Royal Resin into a Royal Seal, then bind two seals into a Crown Sigil, the middle of the Hive Altar core.",
  ("minecraft:emerald_block", 2), 700),
 ("The Stormforged Ingot", MB+"stormforged_ingot", [(MB+"stormforged_ingot", 1)],
  "A Netherite Ingot on the Infusion Altar, ringed by 2 Insanium Ingots, 2 Storm Essence, 2 Stormbloom Essence and 2 Charged Pollen. A full set of armor takes 24.",
  ("minecraft:netherite_scrap", 2), 800),
 ("Stormcharged Arrows", MB+"stormcharged_arrow", [(MB+"stormcharged_arrow", 16)],
  "An arrow and a Storm Charge make one. Fired from any bow, their lightning jumps to 2 more hostile mobs.",
  ("minecraft:spectral_arrow", 16), 800),
 ("Stormforged", MB+"stormforged_chestplate", [(MB+"stormforged_chestplate", 1)],
  "Eight Stormforged Ingots make the chestplate, crafted like any chestplate. Hits, blocks and rain fill your Charge; wear the full set to Storm Dash through the air and shrug off lightning.",
  (MB+"stormforged_ingot", 2), 1500),
]
out = ['{', '\tdefault_hide_dependency_lines: false', '\tdefault_quest_shape: ""', f'\tfilename: "{FN}"',
       '\tgroup: "0367FDC07E543102"', f'\ticon: "{MB}thunderstrike_hammer"', f'\tid: "{nid()}"', '\torder_index: 9',
       '\tquest_links: [ ]', '\tquests: [']
prev = None
first = None
LIVE = [q for q in QUESTS if q is not REMOVED]
i = -1
for entry in QUESTS:
    if entry is REMOVED:
        for _ in range(4): nid()
        continue
    i += 1
    title, icon, tasks, desc, (ritem, rcount), xp = entry
    qid = nid(); last = i == len(LIVE) - 1
    q = ['\t\t{']
    if prev: q.append(f'\t\t\tdependencies: ["{prev}"]')
    q += [f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{icon}"', f'\t\t\tid: "{qid}"', '\t\t\trewards: [',
          '\t\t\t\t{', f'\t\t\t\t\tcount: {rcount}', f'\t\t\t\t\tid: "{nid()}"', f'\t\t\t\t\titem: "{ritem}"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
          '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', f'\t\t\t\t\txp: {xp}', '\t\t\t\t}', '\t\t\t]']
    tl = []
    for item, n in tasks:
        t = ['\t\t\t\t{', '\t\t\t\t\tconsume_items: false']
        if n > 1: t.append(f'\t\t\t\t\tcount: {n}L')
        t += [f'\t\t\t\t\tid: "{nid()}"', f'\t\t\t\t\titem: "{item}"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}']
        tl.append(t)
    if len(tl) == 1:
        t = tl[0]; q.append('\t\t\ttasks: [{'); q += [l[1:] for l in t[1:-1]]; q.append('\t\t\t}]')
    else:
        q.append('\t\t\ttasks: [');
        for t in tl: q += t
        q.append('\t\t\t]')
    q += [f'\t\t\ttitle: "{esc(title)}"', f'\t\t\tx: {2.0 * i}d', '\t\t\ty: 0.0d', f'\t\t\tshape: "{"diamond" if last else "circle"}"']
    if last: q.append('\t\t\tsize: 1.5d')
    q.append('\t\t}')
    out += q; prev = qid
    if first is None: first = qid
# Side quest added in 1.2.0. Its ids are drawn after every other quest's, so no existing quest's id moves.
# It hangs off the first quest, shown just below the start of the line.
SIDE = ("A Thriving Crop", "minecraft:wheat",
        "Bees that visit a crop twice make it Thriving for 10 minutes: it grows faster, and a Mystical Agriculture crop can drop extra essence. "
        "The bee that matches the crop does it in one visit. Look for the small purple shimmer, or check a crop with Jade. Tick this once you've seen one.",
        ("productivebees:honey_treat", 4), 60)
title, icon, desc, (ritem, rcount), xp = SIDE
side_start = len(out)
out += ['\t\t{', f'\t\t\tdependencies: ["{first}"]', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{icon}"', f'\t\t\tid: "{nid()}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', f'\t\t\t\t\tcount: {rcount}', f'\t\t\t\t\tid: "{nid()}"', f'\t\t\t\t\titem: "{ritem}"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', f'\t\t\t\t\txp: {xp}', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\ttype: "checkmark"', '\t\t\t}]',
        f'\t\t\ttitle: "{esc(title)}"', '\t\t\tx: 1.0d', '\t\t\ty: 1.5d', '\t\t\tshape: "circle"', '\t\t}']
side_qid = out[side_start + 4].split('"')[1]
# Side quest added in phase 2 (Dec 2026). Its ids are drawn after "A Thriving Crop", so no earlier id moves.
SIDE2 = ("Your First Hybrid", MB+"garden_post",
         "Plant two different crops side by side and keep both Thriving. A bee that visits one and then the other can drop a new seed between them. "
         "The Adventure Book and JEI list every pair that works. Tick this once a hybrid seed has dropped.",
         ("productivebees:honey_treat", 8), 120)
title, icon, desc, (ritem, rcount), xp = SIDE2
out += ['\t\t{', f'\t\t\tdependencies: ["{side_qid}"]', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{icon}"', f'\t\t\tid: "{nid()}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', f'\t\t\t\t\tcount: {rcount}', f'\t\t\t\t\tid: "{nid()}"', f'\t\t\t\t\titem: "{ritem}"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', f'\t\t\t\t\txp: {xp}', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\ttype: "checkmark"', '\t\t\t}]',
        f'\t\t\ttitle: "{esc(title)}"', '\t\t\tx: 3.0d', '\t\t\ty: 1.5d', '\t\t\tshape: "circle"', '\t\t}']
# Meadow Bee side quests (phase 2, Dec 2026). Their ids are drawn after "Your First Hybrid", so no earlier id moves.
# They need nothing before them: the nest is found in the wild from the start. They sit above the start of the line.
nest_qid = nid()
out += ['\t\t{', '\t\t\tdescription: ["Meadow Nests hang under oak and birch leaves in plains, sunflower plains, meadows and flower forests. '
        'Look at one up close to finish this quest."]', f'\t\t\ticon: "{MB}meadow_nest"', f'\t\t\tid: "{nest_qid}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 2', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:bee_cage"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 60', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\tobserve_type: 0', '\t\t\t\ttimer: 0L', '\t\t\t\ttitle: "Find a Meadow Nest"',
        f'\t\t\t\tto_observe: "{MB}meadow_nest"', '\t\t\t\ttype: "observation"', '\t\t\t}]',
        '\t\t\ttitle: "Find a Meadow Nest"', '\t\t\tx: 0.0d', '\t\t\ty: -1.5d', '\t\t\tshape: "circle"', '\t\t}']
desc = ("Catch the bees from a Meadow Nest with a Bee Cage and let them out near a hive with flowers close by. "
        "They fill the hive with Meadow Combs and look after the crops around it.")
out += ['\t\t{', f'\t\t\tdependencies: ["{nest_qid}"]', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}meadow_comb"', f'\t\t\tid: "{nid()}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 8', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:honey_treat"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 80', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', '\t\t\t\tconsume_items: false', '\t\t\t\tcount: 4L', f'\t\t\t\tid: "{nid()}"', f'\t\t\t\titem: "{MB}meadow_comb"', '\t\t\t\ttype: "item"', '\t\t\t}]',
        '\t\t\ttitle: "House Meadow Bees"', '\t\t\tx: 2.0d', '\t\t\ty: -1.5d', '\t\t\tshape: "circle"', '\t\t}']
# Batch 1 wild bees (phase 3, Dec 2026). Their ids are drawn after the Meadow Bee's, so no earlier id moves. A row of
# nest quests above the Meadow Bee's, and the Thunder Bee after the Gale Nest.
NESTS = [("bloom", "Bloom Nest", "Bloom Nests sit on the grass in flower forests."),
         ("glow", "Glow Nest", "Glow Nests hang from the ceilings of lush caves and give off a soft light."),
         ("rime", "Rime Nest", "Rime Nests sit on snow and ice in snowy slopes, ice spikes and frozen peaks."),
         ("gale", "Gale Nest", "Gale Nests sit on bare stone in windswept hills and stony peaks.")]
nest_ids = {}
for i, (key, name, where) in enumerate(NESTS):
    qid = nid(); nest_ids[key] = qid
    desc = where + " Look at one up close to finish this quest."
    out += ['\t\t{', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}{key}_nest"', f'\t\t\tid: "{qid}"',
            '\t\t\trewards: [',
            '\t\t\t\t{', '\t\t\t\t\tcount: 2', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:bee_cage"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
            '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 60', '\t\t\t\t}', '\t\t\t]',
            '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\tobserve_type: 0', '\t\t\t\ttimer: 0L', f'\t\t\t\ttitle: "Find a {name}"',
            f'\t\t\t\tto_observe: "{MB}{key}_nest"', '\t\t\t\ttype: "observation"', '\t\t\t}]',
            f'\t\t\ttitle: "Find a {name}"', f'\t\t\tx: {i * 1.5:.1f}d', '\t\t\ty: -3.0d', '\t\t\tshape: "circle"', '\t\t}']
desc = ("Let lightning strike near a hive or nest of Gale Bees and one of them may become a Thunder Bee. "
        "In a thunderstorm its hive strikes hostile mobs that come close. Collect a Thunder Comb.")
out += ['\t\t{', f'\t\t\tdependencies: ["{nest_ids["gale"]}"]', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}thunder_comb"', f'\t\t\tid: "{nid()}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 8', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:honey_treat"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 120', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', '\t\t\t\tconsume_items: false', '\t\t\t\tcount: 1L', f'\t\t\t\tid: "{nid()}"', f'\t\t\t\titem: "{MB}thunder_comb"', '\t\t\t\ttype: "item"', '\t\t\t}]',
        '\t\t\ttitle: "Caught by Lightning"', '\t\t\tx: 4.5d', '\t\t\ty: -4.5d', '\t\t\tshape: "circle"', '\t\t}']
# Batch 2 wild bees (22 Dec 2026), drawn after batch 1's ids so none of those move: three more nests in the same row
# and the Ember Bee after the Cinder Nest.
def article(name): return 'an' if name[0] in 'AEIOU' else 'a'
NESTS2 = [("cinder", "Cinder Nest", "Cinder Nests sit on netherrack and basalt in nether wastes and basalt deltas."),
          ("grave", "Grave Nest", "Grave Nests sit on soul soil in soul sand valleys."),
          ("echo", "Echo Nest", "Echo Nests sit on sculk in the deep dark.")]
for i, (key, name, where) in enumerate(NESTS2):
    qid = nid(); nest_ids[key] = qid
    desc = where + " Look at one up close to finish this quest."
    out += ['\t\t{', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}{key}_nest"', f'\t\t\tid: "{qid}"',
            '\t\t\trewards: [',
            '\t\t\t\t{', '\t\t\t\t\tcount: 2', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:bee_cage"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
            '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 80', '\t\t\t\t}', '\t\t\t]',
            '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\tobserve_type: 0', '\t\t\t\ttimer: 0L', f'\t\t\t\ttitle: "Find {article(name)} {name}"',
            f'\t\t\t\tto_observe: "{MB}{key}_nest"', '\t\t\t\ttype: "observation"', '\t\t\t}]',
            f'\t\t\ttitle: "Find {article(name)} {name}"', f'\t\t\tx: {6.0 + i * 1.5:.1f}d', '\t\t\ty: -3.0d', '\t\t\tshape: "circle"', '\t\t}']
desc = ("Keep Cinder Bees in a hive with lava within 4 blocks. Each time one comes out it may become an Ember Bee, "
        "and by its tenth trip it always does. Collect an Ember Comb.")
out += ['\t\t{', f'\t\t\tdependencies: ["{nest_ids["cinder"]}"]', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}ember_comb"', f'\t\t\tid: "{nid()}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 8', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:honey_treat"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 120', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', '\t\t\t\tconsume_items: false', '\t\t\t\tcount: 1L', f'\t\t\t\tid: "{nid()}"', f'\t\t\t\titem: "{MB}ember_comb"', '\t\t\t\ttype: "item"', '\t\t\t}]',
        '\t\t\ttitle: "Born of Lava"', '\t\t\tx: 6.0d', '\t\t\ty: -4.5d', '\t\t\tshape: "circle"', '\t\t}']
# Batch 3 (22 Dec 2026), drawn after batch 2's ids so none of those move: the Moon Nest in the nest row, the Frost Bee
# after the Rime Nest, and a row for the rare combinations.
def item_quest(title, desc, icon, task, count, reward, rcount, xp, x, y, dep=None):
    q = ['\t\t{'] + ([f'\t\t\tdependencies: ["{dep}"]'] if dep else []) + [
         f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{icon}"', f'\t\t\tid: "{nid()}"',
         '\t\t\trewards: [',
         '\t\t\t\t{', f'\t\t\t\t\tcount: {rcount}', f'\t\t\t\t\tid: "{nid()}"', f'\t\t\t\t\titem: "{reward}"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
         '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', f'\t\t\t\t\txp: {xp}', '\t\t\t\t}', '\t\t\t]',
         '\t\t\ttasks: [{', '\t\t\t\tconsume_items: false', f'\t\t\t\tcount: {count}L', f'\t\t\t\tid: "{nid()}"', f'\t\t\t\titem: "{task}"', '\t\t\t\ttype: "item"', '\t\t\t}]',
         f'\t\t\ttitle: "{esc(title)}"', f'\t\t\tx: {x:.1f}d', f'\t\t\ty: {y:.1f}d', '\t\t\tshape: "circle"', '\t\t}']
    return q
qid = nid(); nest_ids["moon"] = qid
desc = "Moon Nests are geodes high on mountain peaks and slopes, from y 120 up. Their bees only come out at night. Look at one up close to finish this quest."
out += ['\t\t{', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}moon_nest"', f'\t\t\tid: "{qid}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 2', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:bee_cage"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 80', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\tobserve_type: 0', '\t\t\t\ttimer: 0L', '\t\t\t\ttitle: "Find a Moon Nest"',
        f'\t\t\t\tto_observe: "{MB}moon_nest"', '\t\t\t\ttype: "observation"', '\t\t\t}]',
        '\t\t\ttitle: "Find a Moon Nest"', '\t\t\tx: 10.5d', '\t\t\ty: -3.0d', '\t\t\tshape: "circle"', '\t\t}']
out += item_quest("Something Colder", "Keep Rime Bees in a hive in the Twilight Forest's snowy forest or glacier, or in Aquamirae's Ice Maze. "
                  "One may come back as a Frost Bee, whose hive slows hostile mobs. Collect a Frost Comb.",
                  MB + "frost_comb", MB + "frost_comb", 1, "productivebees:honey_treat", 8, 150, 3.0, -4.5, nest_ids["rime"])
out += item_quest("A Steam Garden", "Put a water cauldron on a lit campfire within 5 blocks of a hot hive and a cold hive. "
                  "Their feud ends, and their bees bring home Mist Pollen. Load it into a Mister to keep crops Thriving.",
                  MB + "mist_pollen", MB + "mist_pollen", 4, MA + "prudentium_essence", 16, 200, 6.0, -6.0, nest_ids["cinder"])
out += item_quest("Under a Full Moon", "Keep Grave Bees and Moon Bees with their hives within 8 blocks of each other. On full-moon "
                  "nights they bring home Ghost Comb, which spins into Soulium Dust and Ectoplasm.",
                  MB + "ghost_comb", MB + "ghost_comb", 1, MA + "soulium_dust", 8, 250, 7.5, -6.0, nest_ids["grave"])
out += item_quest("The Silent Grove", "Keep an Echo Bee hive and a Moon Bee hive within 8 blocks of each other, with no other hive "
                  "that close. Their bees bring home Hush Comb, the start of the Muffling Charm.",
                  MB + "hush_comb", MB + "hush_comb", 1, "minecraft:sculk_sensor", 2, 250, 9.0, -6.0, nest_ids["echo"])
# Phase 4 (22 Dec 2026), drawn after batch 3's ids: a row for the set hybrids and the first decorations
for i, (title, seeds, desc, reward, rcount, xp) in enumerate([
        ("Fire and Nether", "cinderbloom", "Plant Fire and Nether crops side by side and keep both Thriving. A bee that visits one, "
         "then the other, can drop a Cinderbloom seed between them. Its flower is home to Cinder and Ember Bees.", "minecraft:blaze_rod", 4, 250),
        ("Water and Ice", "rimebloom", "Plant Water and Ice crops side by side and keep both Thriving. A bee that visits one, "
         "then the other, can drop a Rimebloom seed between them. Its flower is home to Rime and Frost Bees.", "minecraft:blue_ice", 4, 200),
        ("Nature and Wood", "mossbloom", "Plant Nature and Wood crops side by side and keep both Thriving. A bee that visits one, "
         "then the other, can drop a Mossbloom seed between them. Bloom and Meadow Bees take its flower.", "minecraft:moss_block", 8, 250),
        ("Soulium and Zombie", "duskshade", "Plant Soulium and Zombie crops side by side and keep both Thriving. A bee that visits "
         "one, then the other, can drop a Duskshade seed between them. Its flower is home to Grave Bees.", MA + "soulium_dust", 8, 400)]):
    out += item_quest(title, desc, MA + seeds + "_seeds", MA + seeds + "_seeds", 1, reward, rcount, xp, 3.0 + 1.5 * i, -7.5)
out += item_quest("Beeswax", "Four Productive Bees wax make a block of Smooth Beeswax. It turns into tiles, carved blocks, stairs "
                  "and slabs at a crafting table or a stonecutter.", MB + "smooth_beeswax", MB + "smooth_beeswax", 8,
                  "minecraft:honeycomb", 8, 100, 9.0, -7.5)
out += item_quest("Light Without Fire", "String on a lump of Glow Wax makes a candle that comes lit, never burns and keeps glowing "
                  "underwater. A bare hand turns it off and on.", MB + "glow_wax_candle", MB + "glow_wax_candle", 1,
                  "productivebees:honey_treat", 4, 100, 10.5, -7.5)
# Phase 5 (23 Dec 2026), drawn after phase 4's ids: the Stormforged weapons below the end of the main line, and the
# Soulforged line beneath them.
def qid_of(lines): return next(l.split('"')[1] for l in lines if l.startswith('\t\t\tid: '))
storm_end = prev
xe = 2.0 * (len(LIVE) - 1)
for k, (title, desc, item, xp) in enumerate([
        ("Thunderstrike Hammer", "Three Stormforged Ingots on two Blaze Rods. A full swing chains lightning to 3 more mobs; at full Charge, crouch and strike the ground to slam everything within 5 blocks.", "thunderstrike_hammer", 600),
        ("Tempest Spear", "Throw it like a trident and it always comes back. At full Charge it calls lightning where it lands.", "tempest_spear", 600),
        ("Stormcaller Staff", "Right-click to spend 50 Charge on chain lightning. With Iron's Spells it counts as a lightning staff.", "stormcaller_staff", 600),
        ("The Bulwark", "Five Stormforged Ingots around a Wardweave. Every block adds Charge, and a block at full Charge throws attackers back.", "stormforged_shield", 500)]):
    out += item_quest(title, desc, MB + item, MB + item, 1, MB + "storm_essence", 4, xp, xe - 3.0 + 1.5 * k, 1.5, storm_end)
ing = item_quest("The Soulforged Ingot", "A Netherite Ingot on the Infusion Altar, ringed by 2 Insanium Ingots, 2 Duskshade Essence, 2 Ectoplasm and 2 Soul Wax.",
                 MB + "soulforged_ingot", MB + "soulforged_ingot", 1, MA + "soulium_dust", 16, 800, xe - 4.5, 3.0)
out += ing
soul_ing = qid_of(ing)
chest = item_quest("Soulforged", "Kills fill your Souls; when they are full, ghost bees fight beside you. Wear the full set and once every 5 minutes "
                   "a killing blow leaves you at 4 hearts instead.", MB + "soulforged_chestplate", MB + "soulforged_chestplate", 1,
                   MB + "soulforged_ingot", 2, 1500, xe - 3.0, 3.0, soul_ing)
out += chest
soul_set = qid_of(chest)
for k, (title, desc, item) in enumerate([
        ("Soul Scythe", "A full swing cuts every hostile in front of you and heals you 1 health for each one, up to 3. Its kills give 2 Souls.", "soul_scythe"),
        ("Gravecaller Staff", "Right-click to turn every 5 Souls into a ghost bee, up to 3. With Iron's Spells it counts as a blood staff.", "gravecaller_staff"),
        ("Wailing Bow", "Arrows that hit leave a soul wisp that hunts the nearest hostile mob.", "wailing_bow"),
        ("Bone Ward", "Five Soulforged Ingots around a Wardweave. Each blocked hit gives a Soul.", "bone_ward")]):
    out += item_quest(title, desc, MB + item, MB + item, 1, MB + "ectoplasm", 4, 600, xe - 1.5 + 1.5 * k, 3.0, soul_set)
out += item_quest("Eight at Once", "The Hive Altar Core is a Crown Sigil on the Infusion Altar, ringed by the seven hybrid essences and a Nether Star. "
                  "Right-click a finished Infusion Altar (all 8 pedestals in place) with it to make a Hive Altar, which runs up to 8 of any infusion at once.", MB + "hive_altar_core", MB + "hive_altar_core", 1,
                  MA + "supremium_essence", 16, 1000, 2.0 * (len(LIVE) - 1) - 6.0, 1.5, None)
# phase 6 (owner, 23 Dec): the Ancient Bee, Heirloom Seeds, Field Notes, the Aether's Thunder Nests (new quests at the end,
# so every earlier quest id stays the same)
amber = item_quest("A Bee in the Amber", "Brush suspicious sand and gravel in desert temples, desert wells and trail ruins. Now and then "
                   "the brush turns up Ancient Amber with a bee sealed inside.", MB + "ancient_amber", MB + "ancient_amber", 1,
                   "minecraft:honeycomb", 6, 300, 2.0, 4.5)
out += amber
woke = item_quest("Woken Up", "Ancient Amber on the Infusion Altar with 2 honeycomb, 2 bone meal and 2 Torchflower seeds gives a bee "
                  "cage with an Ancient Bee. Keep a Moon Bee hive within 8 blocks so it isn't slow, and collect an Ancient Comb.",
                  MB + "ancient_comb", MB + "ancient_comb", 1, "minecraft:torchflower_seeds", 4, 400, 3.5, 4.5, qid_of(amber))
out += woke
out += item_quest("Heirloom", "Ancient Comb sometimes holds Ancient Nectar. One Nectar with any Mystical Agriculture seed on the "
                  "Infusion Altar makes an Heirloom Seed: planted Thriving, and Thriving lasts twice as long.", MB + "ancient_nectar",
                  MB + "ancient_nectar", 1, MA + "prosperity_shard", 8, 500, 5.0, 4.5, qid_of(woke))
out += item_quest("Beekeeper's Notes", "Pages from an old beekeeper's notebook turn up in dungeon and ruin chests, and the wandering "
                  "trader sometimes sells one. Use one to add it to the Field Guide.", MB + "field_notes", MB + "field_notes", 1,
                  "minecraft:emerald", 3, 150, 0.5, 4.5)
qid = nid()
desc = "With the Aether installed, Thunder Bees also live wild in nests of storm cloud on top of the Aether's clouds. Look at one up close to finish this quest."
out += ['\t\t{', f'\t\t\tdescription: ["{esc(desc)}"]', f'\t\t\ticon: "{MB}thunder_nest"', f'\t\t\tid: "{qid}"',
        '\t\t\trewards: [',
        '\t\t\t\t{', '\t\t\t\t\tcount: 2', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\titem: "productivebees:bee_cage"', '\t\t\t\t\ttype: "item"', '\t\t\t\t}',
        '\t\t\t\t{', f'\t\t\t\t\tid: "{nid()}"', '\t\t\t\t\ttype: "xp"', '\t\t\t\t\txp: 120', '\t\t\t\t}', '\t\t\t]',
        '\t\t\ttasks: [{', f'\t\t\t\tid: "{nid()}"', '\t\t\t\tobserve_type: 0', '\t\t\t\ttimer: 0L', '\t\t\t\ttitle: "Find a Thunder Nest"',
        f'\t\t\t\tto_observe: "{MB}thunder_nest"', '\t\t\t\ttype: "observation"', '\t\t\t}]',
        '\t\t\ttitle: "Nests in the Clouds"', '\t\t\tx: 6.5d', '\t\t\ty: 4.5d', '\t\t\tshape: "circle"', '\t\t}']
# phase 7 (27 Dec 2026): the Nectar Still and its tonics, and the Emberforged, Frostforged and Verdantforged sets. New quests
# at the end, so every earlier quest id stays the same. Each set is a row: the ingot, the set, then its weapons and shield.
still = item_quest("The Nectar Still", "Glass on top, a Brewing Stand between two Copper Ingots, and three Bricks underneath. "
                   "Pour in a Honey Bottle, then add an essence: about 20 seconds later it has brewed 3 tonics. Take them out with Glass Bottles.",
                   MB + "nectar_still", MB + "nectar_still", 1, "minecraft:honey_bottle", 4, 300, 0.5, 6.0)
out += still
brew = item_quest("A First Tonic", "The essence decides the tonic: Storm Essence for speed, Ember Essence for fire resistance, Frost Essence "
                  "against freezing, Echo Pollen to walk without a sound, and more. The Field Guide lists them all.",
                  MB + "tonic", MB + "tonic", 1, "minecraft:glass_bottle", 6, 200, 2.0, 6.0, qid_of(still))
out += brew
out += item_quest("Splash!", "Add Gunpowder before the essence and the batch comes out as Splash Tonics, which you throw. "
                  "Inferium Essence makes crops Thriving, Honeybloom Essence makes a hive's bees work twice as fast, and Moon Pollen keeps a hive content.",
                  MB + "splash_tonic", MB + "splash_tonic", 1, "minecraft:gunpowder", 4, 250, 3.5, 6.0, qid_of(brew))
SETS7 = [
    ("ember", "Emberforged", "Ember Essence, 2 Cinderbloom Essence and 2 Ember Honey",
     "Hits on burning mobs fill your Heat; when it is full, your next hit sets off a Flashpoint. Wear the full set for Fire Resistance that never runs out, and anything that hits you in melee catches fire.",
     "ember_essence", [
        ("Ember Greataxe", "Every hit sets the target alight. Hold right-click to wind up, then let go to spin and burn everything within 3.5 blocks.", "ember_axe"),
        ("Brazier Staff", "Right-click to throw an ember that bursts into a patch of fire. With Iron's Spells it counts as a fire staff.", "brazier_staff"),
        ("Hearth Shield", "Each blocked hit adds Heat and sets the attacker alight.", "hearth_shield"),
        ("Firebomb", "Gunpowder round Ember Honey makes 4. Thrown, the burning honey sets hostile mobs alight and slows them.", "firebomb")]),
    ("frost", "Frostforged", "Frost Essence, 2 Rimebloom Essence and 2 Hoarfrost Pollen",
     "Chilling and freezing mobs fill your Frost; three Chill freezes a mob. Wear the full set and once every 20 seconds a hit of more than 4 hearts is halved and its attacker freezes. You walk on powder snow.",
     "frost_essence", [
        ("Frost Chakram", "Right-click to throw it through every mob in its path and back. Sneak and right-click to bounce it between up to 4 mobs.", "frost_chakram"),
        ("Glacier Staff", "Right-click to raise a wall of ice that stops mobs and arrows for 6 seconds. With Iron's Spells it counts as an ice staff.", "glacier_staff"),
        ("Rimeshot Longbow", "Draws slowly but hits hard, and every arrow chills the mob it hits.", "rimeshot_longbow"),
        ("Glacier Ward", "Each blocked hit adds Frost and chills the attacker. A block at full Frost freezes every mob within 3 blocks.", "glacier_ward")]),
    ("verdant", "Verdantforged", "Verdant Pollen, 2 Mossbloom Essence and 2 Mist Pollen",
     "Melee hits fill your Bloom, faster outdoors and near flowers, and Rooted mobs can't move. Wear the full set and you and players near you regenerate, and crops near you grow faster.",
     "verdant_pollen", [
        ("Thornfang Daggers", "A dagger in each hand: very fast, short reach, and every fourth hit roots the target. Right-click to lunge.", "thornfang_daggers"),
        ("Rootwood Staff", "Right-click to plant a Grove that heals players and roots mobs. With Iron's Spells it counts as a nature staff.", "rootwood_staff"),
        ("Verdant Sickle", "Right-click a crop to harvest and replant every grown crop around it.", "verdant_sickle"),
        ("Bramble Ward", "Each blocked hit adds Bloom and roots the attacker. A block at full Bloom heals you 4 hearts.", "bramble_ward")]),
]
for row, (key, name, ring, setdesc, essence, weapons) in enumerate(SETS7):
    y = 7.5 + 1.5 * row
    ing = item_quest(f"The {name} Ingot", f"A Netherite Ingot on the Infusion Altar, ringed by 2 Insanium Ingots, 2 {ring}. "
                     "A full set of armor takes 24, so the Hive Altar's 8 at once helps here.",
                     f"{MB}{key}forged_ingot", f"{MB}{key}forged_ingot", 1, "minecraft:netherite_scrap", 2, 800, 0.5, y)
    out += ing
    chest = item_quest(name, f"Eight {name} Ingots make the chestplate, crafted like any chestplate. {setdesc}",
                       f"{MB}{key}forged_chestplate", f"{MB}{key}forged_chestplate", 1, f"{MB}{key}forged_ingot", 2, 1500, 2.0, y, qid_of(ing))
    out += chest
    for k, (title, desc, item) in enumerate(weapons):
        out += item_quest(title, desc, MB + item, MB + item, 1, MB + essence, 4, 600, 3.5 + 1.5 * k, y, qid_of(chest))
out += ['\t]', '\tsubtitle: ["Mystical Bees, from the first pollen to the storm."]', '\ttitle: "Storm and Pollen"', '}']
open(os.path.join(CH, FN + '.snbt'), 'w').write('\n'.join(out) + '\n')
print(sum(1 for l in out if l.startswith('\t\t\ttitle:')), 'quests ->', FN)
