> **Status (19 Dec 2026):** APPROVED 19 Dec by Colten ("ok") (board #190). Chapter 1 of the approved redesign
> (`2026-12-13-storage-industry-redesign.md` §3, Stage I). Waiting for the owner.

# Storage & Industry, Chapter 1: "A proper bench"

Goal of the chapter: **make your first iron plate by hand**. Everything after it (smelter, press, crates) starts
from plates, so this is the player's first hour with the mod.

## What's new (five things, as approved)

### Artificer's Workbench (block)
- A sturdy oak bench with an iron anvil plate on top.
- **Use:** right-click it with an ingot to lay the ingot on the anvil plate, where you can see it. Right-click with
  an empty hand to take it back.
- **Hammering:** right-click the bench while holding the Artificer's Hammer to strike. Each strike flattens the metal
  you can see, in steps from ingot to plate, with sparks and a clang. When it's flat, the plate pops up.
- **The metal is a real 3D shape** (owner, 19 Dec: "fully 3D ... and need to flatten each time"): a proper ingot (a wide
  base with a narrower top) that spreads wider and thinner with every strike until it is a plate. It wears the real
  item's colours (owner, 19 Dec: the textures must match the metal on it through every phase), taken from the ingot's
  own texture and then the plate's. It glows hot from the forge and
  cools with each strike, so its own texture shows through by the end.
- **Look:** our own anvil (a polished striking face with a hardy hole, dark iron sides, waist, feet and a horn;
  owner, 19 Dec: "a plate you would hit things on similar to an anvil"), a small brick forge in the back corner, a tool board, a drawer and rails.
- **The beat:** the bench's ember glows brighter for a moment every 0.8 seconds, with a soft tick. A strike on the
  glow counts double. Six strikes make a plate, or three on the beat. Nothing ever fails; rhythm just makes it faster.
- **Metals:** iron, copper and gold, plus ours once they exist (Emberbrass, Moonsilver). Any ingot whose plate exists
  in the pack works, so Create's sheets count too (the pack already treats them as the same plate).
- **Later:** the Assembler (Chapter 8) learns recipes from what you do on this bench. Nothing for that yet.

### Artificer's Hammer (tool), in three tiers (owner, 19 Dec: "different tiers that hit faster or twice at once and
have more durability")
| Hammer | Arrives | Strikes | Each strike counts | Uses |
|---|---|---|---|---|
| Artificer's Hammer (iron) | Ch 1 | one every 0.4 s | 1 (2 on the beat) | 256 |
| Emberbrass Hammer | Ch 2 | one every 0.25 s | 1 (2 on the beat) | 640 |
| Moonsilver Hammer | Ch 10 | one every 0.25 s | 2 (4 on the beat) | 1500 |
- Each tier is crafted from the one before it plus two of its metal's ingots.
- All three are also weak weapons (like a stone axe), so they aren't useless in a pinch.
- Icons: a silver head with an oak handle (owner, 19 Dec), in each metal for the higher tiers.

### Artificer's Wrench (tool)
The Buffer Chest was merged into it (owner, 13 Dec). It works on every block of ours: crates, smelters, presses and
everything that comes later.
- **Right-click a face** to cycle it: Both (default) → In only → Out only → Closed. Hoppers, pipes, Create funnels and
  Leafy all respect it.
- **Shift + right-click** turns the block to face you.
- **While you hold it:**
  - each face of the block you look at shows a thin coloured frame: green for Both, blue for In, orange for Out and
    grey for Closed;
  - a link line joins each crate to the machines it feeds, using the same lines and colours as the Tuning Fork.
- The Tuning Fork keeps doing Moonsilver channels. The Wrench takes over the "which machines does this crate feed"
  lines from it.

### Parts Pouch (item)
- A small leather pouch with 9 slots that only take parts: dies, upgrades, plates, gears, wire and springs.
- Right-click to open it. It keeps your inventory from filling with small parts.

### The Artificer's Journal (book)
- Opens in the same book screen as the Adventure Book and the Field Guide, so it looks and reads the same.
- One chapter per stage. Stage I is written now: a page for each Chapter 1–3 item (what it does and how to use it)
  and a short "next step" at the end of each chapter. The later stages are added as they're built.
- All pages are readable from the start (JEI already shows everything).

## Recipe changes
- **Mechanical Press:** iron plates instead of iron ingots on the top row, so the bench comes first.
- **New recipes:**

  | Item | Recipe |
  |---|---|
  | Workbench | three smooth stone slabs over a crafting table between two planks, with two planks below |
  | Hammer | two iron ingots and a stick |
  | Wrench | three iron ingots in a wrench shape, plus an iron nugget |
  | Pouch | leather and string |
  | Journal | a book and an iron nugget, shapeless |

  The Hearth Smelter already needs iron plates, so it naturally comes after the bench.

## Art and motion (each previewed for approval before it goes in)
- **Workbench:** a block model with a texture per face; the four flattening steps of the metal; the ember glow.
- **Hammer, Wrench, Pouch and Journal:** item icons. Plate and outline rules follow the style guide; edges are the
  material's darker shade, not harsh black.
- **The hammer strike:** planned beat by beat in `tools/industry_art/ch1/strike.py` (impact, rebound, work, settle,
  sparks; bigger on the beat), per `docs/animation-directive.md`, with sparks and a clang from the sound library.

## Old worlds
- No existing ids change.
- Players who already have a press keep it.
- Only the press recipe changes.
