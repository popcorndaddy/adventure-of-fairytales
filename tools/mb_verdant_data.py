"""Writes the phase 7d Verdantforged data that isn't art: lang, Field Guide entries, the Tinkers' Entangling modifier.
Owner approved the set on 26 Dec (Rooted lasting 2 seconds; the daggers with green blades, redrawn from his references).

    python3 tools/mb_verdant_data.py
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "mysticalbees-mod/res"
A = ROOT / "assets/mysticalbees"
D = ROOT / "data/mysticalbees"
GUIDE = A / "patchouli_books/field_guide/en_us"


def W(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=1, ensure_ascii=False) + "\n")


LANG = {
    "item.mysticalbees.verdantforged_helmet": "Verdantforged Helmet",
    "item.mysticalbees.verdantforged_chestplate": "Verdantforged Chestplate",
    "item.mysticalbees.verdantforged_leggings": "Verdantforged Leggings",
    "item.mysticalbees.verdantforged_boots": "Verdantforged Boots",
    "tooltip.mysticalbees.verdantforged_armor": "Full set, Verdant Grace: every 4 seconds you and players within 6 blocks get Regeneration, and crops near you grow faster.",
    "tooltip.mysticalbees.bloom_info": "Bloom: melee hits fill it, faster outdoors or near flowers, and so do kills and blocks. Verdantforged weapons spend it. Rooted mobs can't move for 2 seconds.",
    "item.mysticalbees.thornfang_daggers": "Thornfang Daggers",
    "tooltip.mysticalbees.thornfang_daggers": "Two-handed: a dagger in each hand. Very fast, short reach; every fourth hit roots the target. Right-click: Vine Lunge, a dash that cuts and roots, for 30 Bloom.",
    "item.mysticalbees.rootwood_staff": "Rootwood Staff",
    "tooltip.mysticalbees.rootwood_staff": "Right-click: plant a Grove that heals players and roots mobs for 8 seconds, for 40 Bloom. Counts as a nature staff for Iron's Spells.",
    "item.mysticalbees.verdant_sickle": "Verdant Sickle",
    "tooltip.mysticalbees.verdant_sickle": "Right-click a crop: harvest and replant every grown crop around it. Its hits can root the target.",
    "item.mysticalbees.bramble_ward": "Bramble Ward",
    "tooltip.mysticalbees.bramble_ward": "Each blocked hit adds Bloom and roots the attacker. A block at full Bloom heals you 4 hearts.",
    "message.mysticalbees.not_enough_bloom_lunge": "You need at least 30 Bloom",
    "message.mysticalbees.not_enough_bloom_grove": "You need at least 40 Bloom",
    "message.mysticalbees.daggers_two_handed": "Thornfang Daggers need both hands",
    "entity.mysticalbees.bloom_grove": "Grove",
    "modifier.mysticalbees.entangling": "Entangling",
    "modifier.mysticalbees.entangling.flavor": "Rooted to the spot!",
    "modifier.mysticalbees.entangling.description": "Melee hits have a 15% chance a level to root hostile mobs for 2 seconds.",
}
lp = A / "lang/en_us.json"
lang = json.loads(lp.read_text())
lang.update(LANG)
lp.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")

W(GUIDE / "categories/verdantforged.json", {"name": "Verdantforged", "description": "Nature gear built around Bloom and roots: armor, daggers, staff, sickle and shield.",
                                            "icon": "mysticalbees:verdantforged_chestplate", "sortnum": 13})
C = "mysticalbees:verdantforged"


def entry(eid, name, icon, sort, pages):
    W(GUIDE / f"entries/verdantforged/{eid}.json", {"name": name, "icon": icon, "category": C, "sortnum": sort, "pages": pages})


def craft(i, text=None):
    p = {"type": "patchouli:crafting", "recipe": f"mysticalbees:sets/{i}"}
    if text: p["text"] = text
    return p


entry("overview", "Verdantforged Set", "mysticalbees:verdantforged_chestplate", 0, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:verdantforged_chestplate", "title": "Nature", "link_recipe": True,
     "text": "Bark-and-leaf armor built around $(bold)Bloom$(): fight outdoors and among flowers, hold mobs in place with roots, and keep yourself and your friends on their feet."},
    {"type": "patchouli:text", "title": "In This Section",
     "text": "$(li)$(l:mysticalbees:verdantforged/ingot)The Verdantforged Ingot$(/l)$(li)$(l:mysticalbees:verdantforged/bloom)Bloom and Roots$(/l)$(li)$(l:mysticalbees:verdantforged/armor)The Armor$(/l)"
             "$(li)$(l:mysticalbees:verdantforged/daggers)Thornfang Daggers$(/l)$(li)$(l:mysticalbees:verdantforged/staff)Rootwood Staff$(/l)$(li)$(l:mysticalbees:verdantforged/sickle)Verdant Sickle$(/l)$(li)$(l:mysticalbees:verdantforged/shield)Bramble Ward$(/l)"}])
entry("ingot", "The Verdantforged Ingot", "mysticalbees:verdantforged_ingot", 1, [
    {"type": "mysticalbees:infusion", "header": "Verdantforged Ingot", "center": "minecraft:netherite_ingot", "output": "mysticalbees:verdantforged_ingot",
     "text": "Made on the $(item)Infusion Altar$(). A full set of armor takes $(bold)24$().",
     **{f"i{n + 1}": i for n, i in enumerate(["mysticalagradditions:insanium_ingot", "mysticalbees:verdant_pollen", "mysticalagriculture:mossbloom_essence", "mysticalbees:mist_pollen"] * 2)}},
    {"type": "patchouli:text", "title": "Then Craft",
     "text": "Every Verdantforged piece is crafted from these ingots like normal armor and tools. The weapons use $(item)Blaze Rods$() for handles.$(br2)Verdant Pollen comes from Bloom Combs, Mossbloom Essence from the Mossbloom cultivar, and Mist Pollen from hot and cold hives that share a steaming pot."},
    craft("verdantforged_helmet"), craft("verdantforged_leggings")])
entry("bloom", "Bloom and Roots", "minecraft:flowering_azalea", 2, [
    {"type": "patchouli:text", "title": "Bloom",
     "text": "Bloom goes from $(bold)0 to 100$() and shows as a small green bar beside a Verdantforged weapon in your hotbar or offhand.$(li)Melee hit: +3 (+5 under open sky or near flowers)$(li)Kill: +8$(li)Block with the Bramble Ward: +5$(li)Stand among flowers: +1 a second$(br)Out of a fight it fades by 1 a second."},
    {"type": "patchouli:text", "title": "Rooted",
     "text": "Verdantforged gear can $(bold)root$() hostile mobs: vines hold them in place for $(bold)2 seconds$(). A rooted mob can still swing at anything right beside it. The same mob can't be rooted again for 3 seconds after the roots let go. Bosses are only slowed."}])
entry("armor", "Verdantforged Armor", "mysticalbees:verdantforged_helmet", 3, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:verdantforged_helmet", "title": "Stats",
     "text": "Same numbers as the other sets: 36 armor in all, toughness 5 a piece, 1 heart, 10% knockback resistance and 10% less magic damage a piece. Never breaks."},
    {"type": "patchouli:text", "title": "Built In",
     "text": "The same enchantments as the other sets are built in.$(br2)With Iron's Spells: +125 mana and +5% nature spell power a piece, +25% nature spell power and +15% nature resistance for the full set. With Ars Nouveau: +50 mana a piece."},
    {"type": "patchouli:text", "title": "Full Set: Verdant Grace",
     "text": "Every 4 seconds:$(li)You and every player within 6 blocks get Regeneration$(li)Crops within 4 blocks of you may get an extra growth tick, Mystical Agriculture crops too: on average they grow about four times as fast while you stand among them"}])
entry("daggers", "Thornfang Daggers", "mysticalbees:thornfang_daggers", 4, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:thornfang_daggers", "title": "Two Blades",
     "text": "A pair of curved daggers, one in each hand, so your off hand must stay empty. They strike faster than any other weapon but reach 1 block less. Swings alternate hands, and every $(bold)fourth hit$() roots the target."},
    {"type": "patchouli:text", "title": "Vine Lunge",
     "text": "Right-click, for $(bold)30 Bloom$(), to dash a few blocks forward. Every hostile mob you pass is cut for 6 damage and rooted."},
    craft("thornfang_daggers")])
entry("staff", "Rootwood Staff", "mysticalbees:rootwood_staff", 5, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:rootwood_staff", "title": "The Grove",
     "text": "Right-click, for $(bold)40 Bloom$(), to plant a Grove where you look, up to 10 blocks away. For 8 seconds, once a second, players within 4 blocks get Regeneration II and hostile mobs inside are rooted. It never places blocks."},
    {"type": "patchouli:text", "title": "Iron's Spells", "text": "In your main hand it counts as a nature staff: +25% nature spell power, +10% spell power and +200 mana."},
    craft("rootwood_staff")])
entry("sickle", "Verdant Sickle", "mysticalbees:verdant_sickle", 6, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:verdant_sickle", "title": "Harvest",
     "text": "Right-click a crop to harvest every fully grown crop in the 3x3 patch around it and replant them, keeping one seed back for each. It works on Mystical Agriculture's essence crops too. In a fight its hits have a 1 in 3 chance to root."},
    craft("verdant_sickle")])
entry("shield", "Bramble Ward", "mysticalbees:bramble_ward", 7, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:bramble_ward", "title": "Bramble Ward",
     "text": "A shield that never breaks. Each blocked hit adds 5 Bloom and roots the attacker. A block at $(bold)full Bloom$() heals you 4 hearts and empties the bar. Built in: Thorns III."},
    craft("bramble_ward", "Its handle is woven with Wardweave.")])

W(D / "tinkering/modifiers/entangling.json", {"level_display": "tconstruct:default", "modules": []})
W(D / "recipes/tinkers/entangling.json", {
    "type": "tconstruct:modifier", "conditions": [{"type": "forge:mod_loaded", "modid": "tconstruct"}],
    "inputs": [{"item": "mysticalbees:verdant_pollen"}, {"item": "minecraft:vine"}, {"item": "mysticalbees:verdant_pollen"},
               {"item": "mysticalbees:verdant_pollen"}, {"item": "minecraft:vine"}],
    "result": "mysticalbees:entangling", "slots": {"upgrades": 1},
    "tools": [{"tag": "tconstruct:modifiable/melee/weapon"}], "allow_crystal": True, "max_level": 2})
om = GUIDE / "entries/reference/other_mods.json"
o = json.loads(om.read_text())
line = "$(li)$(bold)Entangling$() (3 Verdant Pollen and 2 Vines, up to level 2): melee hits can root the target."
if "Entangling" not in o["pages"][3]["text"]:
    o["pages"][3]["text"] += line
o["pages"][2]["text"] = o["pages"][2]["text"].replace("four weapon modifiers (the last two are on the next page)", "five weapon modifiers (the last three are on the next page)")
om.write_text(json.dumps(o, indent=1, ensure_ascii=False) + "\n")
print("verdant data written")
