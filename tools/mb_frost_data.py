"""Writes the phase 7c Frostforged data that isn't art: lang, Field Guide entries, the Tinkers' Frostbite modifier, tags.
Owner approved the set on 26 Dec ("Yes build it", with the Frost Chakram as the main weapon).

    python3 tools/mb_frost_data.py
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
    "item.mysticalbees.frostforged_helmet": "Frostforged Helmet",
    "item.mysticalbees.frostforged_chestplate": "Frostforged Chestplate",
    "item.mysticalbees.frostforged_leggings": "Frostforged Leggings",
    "item.mysticalbees.frostforged_boots": "Frostforged Boots",
    "tooltip.mysticalbees.frostforged_armor": "Full set, Frost Shell: once every 20 seconds a hit of more than 4 hearts is halved and its attacker freezes. You walk on powder snow and never freeze.",
    "tooltip.mysticalbees.frost_info": "Frost: chilling and freezing mobs, blocking and being hit fill it. Frostforged weapons spend it. Three Chill freezes a mob for 1.5 seconds.",
    "item.mysticalbees.frost_chakram": "Frost Chakram",
    "tooltip.mysticalbees.frost_chakram": "Fast hits that add Chill. Right-click: throw it through every mob in its path and back. Sneak and right-click: bounce it between up to 4 mobs, for 40 Frost.",
    "item.mysticalbees.glacier_staff": "Glacier Staff",
    "tooltip.mysticalbees.glacier_staff": "Right-click: raise a wall of ice that stops mobs and arrows for 6 seconds, for 30 Frost. Counts as an ice staff for Iron's Spells.",
    "item.mysticalbees.rimeshot_crossbow": "Rimeshot Crossbow",
    "tooltip.mysticalbees.rimeshot_crossbow": "Bolts pass through one mob and add 2 Chill to each mob they hit.",
    "item.mysticalbees.glacier_ward": "Glacier Ward",
    "tooltip.mysticalbees.glacier_ward": "Each blocked hit adds Frost and chills the attacker. A block at full Frost freezes every mob within 3 blocks.",
    "message.mysticalbees.not_enough_frost_ricochet": "You need at least 40 Frost",
    "message.mysticalbees.not_enough_frost_wall": "You need at least 30 Frost",
    "entity.mysticalbees.frost_chakram": "Frost Chakram",
    "entity.mysticalbees.ice_wall": "Ice Wall",
    "modifier.mysticalbees.frostbite": "Frostbite",
    "modifier.mysticalbees.frostbite.flavor": "Cold to the touch!",
    "modifier.mysticalbees.frostbite.description": "Melee hits add Chill to hostile mobs. Three Chill freezes a mob for 1.5 seconds.",
}
lp = A / "lang/en_us.json"
lang = json.loads(lp.read_text())
lang.update(LANG)
lp.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")

# ---- Field Guide ----
W(GUIDE / "categories/frostforged.json", {"name": "Frostforged", "description": "Ice gear built around Chill and Frost: armor, chakram, staff, crossbow and shield.",
                                          "icon": "mysticalbees:frostforged_chestplate", "sortnum": 12})
C = "mysticalbees:frostforged"


def entry(eid, name, icon, sort, pages):
    W(GUIDE / f"entries/frostforged/{eid}.json", {"name": name, "icon": icon, "category": C, "sortnum": sort, "pages": pages})


def craft(i, text=None):
    p = {"type": "patchouli:crafting", "recipe": f"mysticalbees:sets/{i}"}
    if text: p["text"] = text
    return p


entry("overview", "Frostforged Set", "mysticalbees:frostforged_chestplate", 0, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:frostforged_chestplate", "title": "Ice", "link_recipe": True,
     "text": "Ice-blue and silver armor built around $(bold)Chill$(): stack it on mobs until they freeze solid, and spend the $(bold)Frost$() you build on walls of ice and bouncing throws."},
    {"type": "patchouli:text", "title": "In This Section",
     "text": "$(li)$(l:mysticalbees:frostforged/ingot)The Frostforged Ingot$(/l)$(li)$(l:mysticalbees:frostforged/chill)Chill and Frost$(/l)$(li)$(l:mysticalbees:frostforged/armor)The Armor$(/l)"
             "$(li)$(l:mysticalbees:frostforged/chakram)Frost Chakram$(/l)$(li)$(l:mysticalbees:frostforged/staff)Glacier Staff$(/l)$(li)$(l:mysticalbees:frostforged/crossbow)Rimeshot Crossbow$(/l)$(li)$(l:mysticalbees:frostforged/shield)Glacier Ward$(/l)"}])
entry("ingot", "The Frostforged Ingot", "mysticalbees:frostforged_ingot", 1, [
    {"type": "mysticalbees:infusion", "header": "Frostforged Ingot", "center": "minecraft:netherite_ingot", "output": "mysticalbees:frostforged_ingot",
     "text": "Made on the $(item)Infusion Altar$(). A full set of armor takes $(bold)24$().",
     **{f"i{n + 1}": i for n, i in enumerate(["mysticalagradditions:insanium_ingot", "mysticalbees:frost_essence", "mysticalagriculture:rimebloom_essence", "mysticalbees:hoarfrost_pollen"] * 2)}},
    {"type": "patchouli:text", "title": "Then Craft",
     "text": "Every Frostforged piece is crafted from these ingots like normal armor and tools. The weapons use $(item)Blaze Rods$() for handles.$(br2)Frost Essence comes from spinning Frost Combs in a centrifuge, Thriving Rimebloom crops sometimes drop Hoarfrost Pollen at harvest, and Rimebloom Essence from the Rimebloom cultivar."},
    craft("frostforged_helmet"), craft("frostforged_leggings")])
entry("chill", "Chill and Frost", "minecraft:blue_ice", 2, [
    {"type": "patchouli:text", "title": "Chill",
     "text": "Frostforged weapons add $(bold)Chill$() to hostile mobs, and frost forms on them. At $(bold)3 Chill$() a mob freezes for 1.5 seconds: it can't move or attack.$(br2)Chill fades 4 seconds after the last stack. A mob that has just thawed can't be chilled for 2 seconds. Bosses are only slowed."},
    {"type": "patchouli:text", "title": "Frost",
     "text": "Frost goes from $(bold)0 to 100$() and shows as a small ice-blue bar beside a Frostforged weapon in your hotbar or offhand.$(li)Chill a mob: +5$(li)Freeze a mob: +10$(li)Block with the Glacier Ward: +8$(li)Get hit: +6$(br)Out of a fight it melts by 1 a second, and by 3 beside fire."}])
entry("armor", "Frostforged Armor", "mysticalbees:frostforged_helmet", 3, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:frostforged_helmet", "title": "Stats",
     "text": "Same numbers as the other sets: 36 armor in all, toughness 5 a piece, 1 heart, 10% knockback resistance and 10% less magic damage a piece. Never breaks."},
    {"type": "patchouli:text", "title": "Built In",
     "text": "The same enchantments as the other sets are built in.$(br2)With Iron's Spells: +125 mana and +5% ice spell power a piece, +25% ice spell power and +15% ice resistance for the full set. With Ars Nouveau: +50 mana a piece."},
    {"type": "patchouli:text", "title": "Full Set: Frost Shell",
     "text": "$(li)Once every 20 seconds, a hit of more than 4 hearts is cut in half and whatever dealt it freezes$(li)You walk on powder snow without sinking$(li)You never freeze"}])
entry("chakram", "Frost Chakram", "mysticalbees:frost_chakram", 4, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:frost_chakram", "title": "A Ring of Ice",
     "text": "A bladed ring that strikes fast. Every melee hit adds 1 Chill."},
    {"type": "patchouli:text", "title": "Throwing It",
     "text": "Right-click to throw it. It flies out $(bold)12 blocks$(), cuts every hostile mob in its path for 10 damage and 1 Chill, then comes back to your hand. A wall stops it early.$(br2)Sneak and right-click, for $(bold)40 Frost$(), to throw it at the mob you are looking at: it bounces between up to $(bold)4 mobs$(), adding 2 Chill to each, then comes back."},
    craft("frost_chakram")])
entry("staff", "Glacier Staff", "mysticalbees:glacier_staff", 5, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:glacier_staff", "title": "Walls of Ice",
     "text": "Right-click, for $(bold)30 Frost$(), to raise a wall of ice $(bold)3 blocks wide and 2 high$() where you look, up to 8 blocks away. Mobs can't walk through it and arrows stop in it. It cracks after 4 seconds and shatters after 6, and never leaves blocks behind."},
    {"type": "patchouli:text", "title": "Iron's Spells", "text": "In your main hand it counts as an ice staff: +25% ice spell power, +10% spell power and +200 mana."},
    craft("glacier_staff")])
entry("crossbow", "Rimeshot Crossbow", "mysticalbees:rimeshot_crossbow", 6, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:rimeshot_crossbow", "title": "Frozen Bolts",
     "text": "A crossbow that never breaks. Its bolts pass through one mob, and every mob they hit gets $(bold)2 Chill$(), so two hits freeze it. Built in: Piercing I, Quick Charge I."},
    craft("rimeshot_crossbow", "Shaped like a vanilla crossbow.")])
entry("shield", "Glacier Ward", "mysticalbees:glacier_ward", 7, [
    {"type": "patchouli:spotlight", "item": "mysticalbees:glacier_ward", "title": "Glacier Ward",
     "text": "A shield that never breaks. Each blocked hit adds 8 Frost and 1 Chill to the attacker. A block at $(bold)full Frost$() freezes every hostile mob within 3 blocks and empties the bar. Built in: Thorns III."},
    craft("glacier_ward", "Its handle is woven with Wardweave.")])

# Tinkers' Frostbite: the module list is empty because the Chill comes from this mod's code, which reads the modifier off the tool
W(D / "tinkering/modifiers/frostbite.json", {"level_display": "tconstruct:single_level", "modules": []})
W(D / "recipes/tinkers/frostbite.json", {
    "type": "tconstruct:modifier", "conditions": [{"type": "forge:mod_loaded", "modid": "tconstruct"}],
    "inputs": [{"item": "mysticalbees:frost_essence"}, {"item": "minecraft:blue_ice"}, {"item": "mysticalbees:frost_essence"},
               {"item": "mysticalbees:frost_essence"}, {"item": "minecraft:blue_ice"}],
    "result": "mysticalbees:frostbite", "slots": {"upgrades": 1},
    "tools": [{"tag": "tconstruct:modifiable/melee/weapon"}], "allow_crystal": True, "max_level": 1})
om = GUIDE / "entries/reference/other_mods.json"
o = json.loads(om.read_text())
p = o["pages"][3]
line = "$(li)$(bold)Frostbite$() (3 Frost Essence and 2 Blue Ice): melee hits add Chill."
if "Frostbite" not in p["text"]:
    p["text"] += line
o["pages"][2]["text"] = o["pages"][2]["text"].replace("three weapon modifiers (the third is on the next page)", "four weapon modifiers (the last two are on the next page)")
om.write_text(json.dumps(o, indent=1, ensure_ascii=False) + "\n")
print("frost data written")
