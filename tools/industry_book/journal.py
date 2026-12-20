"""Writes the Artificer's Journal (Storage & Industry's book) into the mod, as a Patchouli book that the shared AOF
book screen reads. Plain English (docs/writing-standard.md). One tab per stage; Stage I is written now (board #190).

    python3 tools/industry_book/journal.py

Chapters follow the order the recipes really need: the press needs iron plates (from the anvil), and the Hearth
Smelter needs an Emberbrass plate (from the press), so "The first machine" comes before "Fire and fuel".
"""
import json
import shutil
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
NS = "aof_industry"
DATA = REPO / "industry-mod/res/data/aof_industry/patchouli_books/artificers_journal"
BOOK = REPO / "industry-mod/res/assets/aof_industry/patchouli_books/artificers_journal/en_us"

I = lambda t: "$(item)" + t + "$()"          # an item name in the accent ink
B = lambda t: "$(bold)" + t + "$()"


def text(t, title=None):
    p = {"type": "patchouli:text", "text": t}
    if title: p["title"] = title
    return p


def craft(r, r2=None, t=None):
    p = {"type": "patchouli:crafting", "recipe": f"{NS}:{r}"}
    if r2: p["recipe2"] = f"{NS}:{r2}"
    if t: p["text"] = t
    return p


def spot(item, t, title=None):
    p = {"type": "patchouli:spotlight", "item": item, "text": t, "link_recipe": True}
    if title: p["title"] = title
    return p


ENTRIES = [
    # ------------------------------------------------------------------ Chapter 1
    ("ch1_intro", "1. A Proper Bench", "aof_industry:artificers_anvil", [
        text(f"{B('Goal:')} make your first iron plate by hand.$(br2)Everything in this mod starts from plates, so this "
             f"chapter comes first. You'll need an {I("Artificer's Anvil")} and an {I("Artificer's Hammer")}.", "The First Plate"),
        text(f"Also new in this chapter: the {I("Artificer's Wrench")}, the {I('Parts Pouch')} and this journal."),
    ]),
    ("anvil", "Artificer's Anvil", "aof_industry:artificers_anvil", [
        spot("aof_industry:artificers_anvil",
             "Right-click it with an ingot to lay the ingot on top. Right-click with an empty hand to take it back.",
             "Laying Metal"),
        text(f"Hold a hammer and right-click the anvil to strike. Each strike flattens the metal, and after "
             f"{B('six')} it pops off as a plate.", "Striking"),
        text(f"{B('The beat:')} the coals in front glow brighter every 0.8 "
             f"seconds. A strike while they glow counts double, so three strikes on the beat make a plate. Nothing "
             f"ever fails: rhythm only makes it faster.", "The Beat"),
        text(f"Any ingot that has a plate works, from any mod: iron, copper, gold, Emberbrass, Moonsilver and more."
             f"$(br2)It doesn't rename or repair things like a Minecraft anvil does.", "Metals"),
        craft("artificers_anvil", t="Minecraft's anvil recipe, with two gold nuggets beside the middle ingot."),
    ]),
    ("hammers", "Hammers", "aof_industry:artificers_hammer", [
        text(f"The {I("Artificer's Hammer")} strikes once every 0.4 seconds.$(br2)Better hammers come later:"
             f"$(li){I('Emberbrass Hammer')}: strikes faster, once every 0.25 seconds."
             f"$(li){I('Moonsilver Hammer')}: just as fast, and every strike counts twice.", "Three Hammers"),
        text("Each one is made from the hammer before it and two ingots of its metal."),
        craft("artificers_hammer"),
        craft("emberbrass_hammer", "moonsilver_hammer"),
    ]),
    ("wrench", "Artificer's Wrench", "aof_industry:artificers_wrench", [
        text(f"Works on every block in this mod: crates, smelters and presses.$(li){B('Right-click a face')} to choose "
             f"what it lets through: in and out, in only, out only, or closed.$(li){B('Sneak and right-click')} to turn "
             f"the block to face you.", "Setting Faces"),
        text("Hoppers, pipes, Create funnels and Leafy all follow the faces you set."),
        text(f"While you hold it, each face of the block you look at shows a coloured frame:$(li)green: in and out"
             f"$(li)blue: in only$(li)orange: out only$(li)grey: closed", "What You See"),
        text("The face you're looking at and its mode are also written above your hotbar, in the same colour."),
        text("Lines also join each crate to the machines it feeds. A gold line means items flow; a dotted grey line "
             "means a face is stopping them."),
        craft("artificers_wrench"),
    ]),
    ("pouch", "Parts Pouch", "aof_industry:parts_pouch", [
        spot("aof_industry:parts_pouch",
             "A small pouch with nine slots for parts: plates, gears, wire, springs, dies and upgrades. Right-click "
             "to open it. It keeps small parts out of your inventory."),
        craft("parts_pouch"),
    ]),
    ("ch1_next", "Next Step", "aof_industry:iron_plate", [
        text(f"With a few iron plates you can build the {I('Mechanical Press')}, which stamps plates for you and "
             f"opens up the rest of the mod.$(br2)Read on in Chapter 2.", "What's Next"),
    ]),
    # ------------------------------------------------------------------ Chapter 2
    ("ch2_intro", "2. A First Machine", "aof_industry:mechanical_press", [
        text(f"{B('Goal:')} press your first Emberbrass ingot.$(br2)The press crushes ore, stamps plates, gears and "
             f"wire, and mixes alloys. You'll also find {I('Emberstone')}, deep underground.", "A Press of Your Own"),
    ]),
    ("press", "Mechanical Press", "aof_industry:mechanical_press", [
        text(f"Put the ingredients in, give it fuel, and choose a die. What it makes depends on the die in its die slot, "
             f"or no die at all.$(br2)Hoppers: items in the top, fuel in the sides, results out of the bottom. The "
             f"wrench can change any face.", "How It Works"),
        craft("mechanical_press", t="Needs iron plates, so make them on the anvil first."),
        text(f"Each better tier is crafted around the one before it. The Iron-bound, Emberbrass and Moonsilver presses "
             f"press 3, 5 and 7 items per stroke.", "Tiers"),
    ]),
    ("dies", "Dies", "aof_industry:plate_die", [
        text(f"Dies decide what the press makes:$(li){I('Plate Die')}: ingots into plates.$(li){I('Gear Die')}: "
             f"ingots into gears.$(li){I('Wire Die')}: ingots into wire, and wire into springs.$(li){I('Crushing Die')}"
             f": ore into dust.", "Choosing a Die"),
        text("With no die, the press mixes ingredients instead. Dies wear down as they're used."),
        craft("plate_die", "crushing_die"),
        craft("gear_die", "wire_die"),
    ]),
    ("emberstone", "Emberstone", "aof_industry:raw_emberstone", [
        text(f"{B('Where:')} deep in the Overworld, between Y -48 and Y 16, most common around Y -16. Mine it with an "
             f"iron pickaxe or better.$(br2)Emberstone can't be smelted. Crush {I('Raw Emberstone')} with a "
             f"{I('Crushing Die')} to get {I('Ember Dust')}.", "Finding Emberstone"),
        text(f"With no die, the press mixes Ember Dust two ways:$(li)with coal or charcoal: two {I('Ember Charge')}, a "
             f"fuel that burns fifteen times longer than coal$(li)with two copper ingots and a gold ingot: an "
             f"{I('Emberbrass Ingot')}", "Ember Dust"),
        text(f"Press Emberbrass with the Plate Die for {I('Emberbrass Plates')}."),
    ]),
    ("upgrades", "Upgrades", "aof_industry:speed_upgrade", [
        text(f"Upgrades go in the panel on the side of a machine's or crate's screen. All are built on an "
             f"{I('Upgrade Frame')}.", "Machine Upgrades"),
        text(f"$(li){I('Speed')}: 1.5 times faster each, but uses more fuel.$(li)"
             f"{I('Efficiency')}: fuel lasts 25% longer each.$(li){I('Auto-output')}: pushes finished items into a "
             f"touching chest.$(li){I('Reach')}: widens a crate's pickup."),
    ]),
    ("ch2_next", "Next Step", "aof_industry:emberbrass_plate", [
        text(f"An Emberbrass plate is what the {I('Hearth Smelter')} needs. Read on in Chapter 3.", "What's Next"),
    ]),
    # ------------------------------------------------------------------ Chapter 3
    ("ch3_intro", "3. Fire and Fuel", "aof_industry:hearth_smelter", [
        text(f"{B('Goal:')} smelt a batch with Ember Charge.$(br2)New here: the {I('Hearth Smelter')} and the "
             f"{I('Sorting Crate')}.", "Feeding the Fire"),
    ]),
    ("smelter", "Hearth Smelter", "aof_industry:hearth_smelter", [
        text(f"A furnace that grows. The Hearth Smelter smelts one item at a time at furnace speed. The Iron-bound, "
             f"Emberbrass and Moonsilver tiers smelt 3, 5 and 7 side by side.$(br2)Ember Charge burns fifteen times "
             f"longer than coal in it.", "A Growing Furnace"),
        craft("hearth_smelter"),
    ]),
    ("crate", "Sorting Crate", "aof_industry:sorting_crate", [
        text(f"Leafy's inbox. Drop things in the top or sides and he sorts them into your chests, leaving anything he "
             f"isn't sure about in the green bottom row.", "Leafy's Inbox"),
        text(f"A crate touching a machine feeds it: the machine takes "
             f"what it needs and sends its results back into the crate."),
        craft("sorting_crate"),
    ]),
    ("ch3_next", "Next Step", "aof_industry:emberbrass_gear", [
        text("That's the end of Stage I. The next stage, Mechanical Industry, brings water wheels, windmills and "
             "machines that run without your hands. Its pages are added here as it's built.", "What's Next"),
    ]),
]


def main():
    if BOOK.exists(): shutil.rmtree(BOOK)
    DATA.mkdir(parents=True, exist_ok=True)
    (DATA / "book.json").write_text(json.dumps({
        "name": "Artificer's Journal",
        "landing_text": f"$(bold)Plates, fire and machines.$()$(br2)This journal follows Storage & Industry one stage at a "
                        f"time. Every page is open from the start, and JEI shows every recipe.$(br2)New here? Start with "
                        f"$(l:{NS}:stage_1/ch1_intro)Chapter 1$(/l).",
        "subtitle": "Plates, fire and machines",
        "version": 1,
        "model": f"{NS}:artificers_journal",
        "book_texture": "patchouli:textures/gui/book_brown.png",
        "show_progress": False,
        "use_resource_pack": True,
        "creative_tab": f"{NS}:main",
        "header_color": "3A2418",
        "text_color": "2E2A24",
        "link_color": "A8541E",
        "link_hover_color": "E0782E",
        "pause_game": False,
        "i18n": False,
    }, indent=1) + "\n")
    (BOOK / "categories").mkdir(parents=True)
    (BOOK / "categories/stage_1.json").write_text(json.dumps({
        "name": "Stage I: The Workshop", "description": "Hand tools and heat: from your first plate to your first machines.",
        "icon": f"{NS}:artificers_anvil", "sortnum": 0}, indent=1) + "\n")
    d = BOOK / "entries/stage_1"; d.mkdir(parents=True)
    for n, (key, name, icon, pages) in enumerate(ENTRIES):
        (d / f"{key}.json").write_text(json.dumps({"name": name, "icon": icon, "category": f"{NS}:stage_1",
                                                    "sortnum": n, "pages": pages}, indent=1, ensure_ascii=False) + "\n")
    print(len(ENTRIES), "entries ->", d)


if __name__ == "__main__":
    main()
