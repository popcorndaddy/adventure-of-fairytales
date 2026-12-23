"""Chapter 15's game files: the Scrying Orb's icons (scrying_orb.py), its item model (the attuned look by a model override), its recipes
(crafted; attuned on the Rune Table), its Curios charm slot, and the English text for it, its key and the Quarry's done notes.
    python3 orb_data.py            (from anywhere; writes into industry-mod/res)"""
import json, os, subprocess, sys
H = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(H, '..', '..', '..', 'industry-mod', 'res'))
A = ROOT + '/assets/aof_industry'; D = ROOT + '/data'; M = 'aof_industry'
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'w').write(json.dumps(obj, indent=2) + '\n')
def tag(path, values):
    f = f'{D}/{path}.json'
    t = json.load(open(f)) if os.path.exists(f) else {"replace": False, "values": []}
    for v in values:
        if v not in t["values"]: t["values"].append(v)
    w(f, t)

subprocess.run([sys.executable, H + '/scrying_orb.py', A], check=True)
w(f'{A}/models/item/scrying_orb_dimensional.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/scrying_orb_dimensional"}})
w(f'{A}/models/item/scrying_orb.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/scrying_orb"},
    "overrides": [{"predicate": {f"{M}:attuned": 1}, "model": f"{M}:item/scrying_orb_dimensional"}]})
# made: the glass ball over a Resonance block's light, on a brass stand
w(f'{D}/{M}/recipes/scrying_orb.json', {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" G ", "GRG", "BBB"],
    "key": {"G": {"item": "minecraft:purple_stained_glass"}, "R": {"item": f"{M}:resonance_block"}, "B": {"item": f"{M}:emberbrass_ingot"}},
    "result": {"item": f"{M}:scrying_orb"}})
# attuned to every dimension on the Rune Table: the orb in the middle, two eyes of ender, an echo shard and a crying obsidian
w(f'{D}/{M}/recipes/rune_ritual/scrying_orb_attuned.json', {"type": f"{M}:rune_ritual", "centre": {"item": f"{M}:scrying_orb"},
    "pedestals": [{"item": "minecraft:ender_eye"}, {"item": "minecraft:ender_eye"}, {"item": "minecraft:echo_shard"}, {"item": "minecraft:crying_obsidian"}],
    "resonance": 12000, "result": {"item": f"{M}:scrying_orb"}})
# the Curios charm slot
w(f'{D}/{M}/curios/slots/charm.json', {})
w(f'{D}/{M}/curios/entities/scrying_orb.json', {"entities": ["player"], "slots": ["charm"]})
tag('curios/tags/items/charm', [f"{M}:scrying_orb"])

LANG15 = {
  "item.aof_industry.scrying_orb": "Scrying Orb",
  "item.aof_industry.scrying_orb.linked": "Linked to the Rune Core at %s, %s, %s",
  "item.aof_industry.scrying_orb.unlinked": "Sneak-right-click a Rune Core to link the orb to it",
  "item.aof_industry.scrying_orb.other_world": "Your Rune Core is in another dimension: attune the orb on the Rune Table to reach it",
  "item.aof_industry.scrying_orb.lost": "The orb can't find its Rune Core",
  "item.aof_industry.scrying_orb.asleep": "Your Rune Core is asleep",
  "item.aof_industry.scrying_orb.sent": "Sent %s items to the Rune Core",
  "item.aof_industry.scrying_orb.nothing_sent": "Nothing to send (your hotbar and armour stay with you)",
  "item.aof_industry.scrying_orb.none": "You have no Scrying Orb on you",
  "item.aof_industry.scrying_orb.tip_unlinked": "Not linked: sneak-right-click a Rune Core",
  "item.aof_industry.scrying_orb.tip_linked": "Linked to the Rune Core at %s, %s, %s (%s)",
  "item.aof_industry.scrying_orb.tip_one_world": "Works anywhere in the same dimension",
  "item.aof_industry.scrying_orb.tip_attuned": "Attuned: works from every dimension",
  "item.aof_industry.scrying_orb.tip_use": "Right-click: look into your Core. Sneak-right-click: send your inventory to it",
  "key.categories.aof_industry": "Storage and Industry",
  "key.aof_industry.scrying_orb": "Look into the Scrying Orb",
  "curios.identifier.charm": "Charm",
  "toast.aof_industry.quarry.done": "Quarry done",
  "toast.aof_industry.quarry.stopped": "Quarry stopped",
  "toast.aof_industry.quarry.dug": "%s x %s dug out, %s items",
}
f = f'{A}/lang/en_us.json'; lang = json.load(open(f)); lang.update(LANG15)
open(f, 'w').write(json.dumps(lang, indent=2, ensure_ascii=False) + '\n')
print("Chapter 15 data written")
