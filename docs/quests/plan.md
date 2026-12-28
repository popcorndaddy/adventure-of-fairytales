# Questbook rebuild (owner, 27 Dec 2026)

Status: IN PROGRESS (Main). Approved in chat with Colten.

## Rules
- Leaner, about 350 quests or fewer. Every quest has a purpose: it moves the pack's progression or a mod's progression
  forward (first crafting table, first pickaxe, a mod's first machine, the item that opens a mod's next tier, a boss
  that drops a progression item). No filler: no "get a boat and explore", taming a horse, making a compass, sleeping
  in a bed, visiting a structure or trading with a villager.
- Mods grouped by where they matter in progression, not one chapter per mod; no duplicates.
- Text plain and clear, laid out like the big packs' questbooks (docs/writing-standard.md).
- Story quests (the crown, the bosses on the way to the End) wait for the new Adventure Book story.

## Structure: four big chapters (owner, 27 Dec, replaces the 20-chapter plan)
"Condensing a bunch of chapters to make a few really big ones is ideal", linear and in the order a player plays,
"without any real hard locks", at most 400 quests in all (300 is plenty; a few in-between quests are fine).
- I First Days (start to the Nether portal; 72), II Into the Nether (Nether, magic, brass Create, the late Storage and
  Industry chapters; 60), III Legends of the Deep (realms, caves, sea, bosses, dragons; 69), IV The End and Beyond
  (the twelve boss eyes, the Gatekeeper, the End; 25).
- Each chapter: the main path straight up the middle from a gear hub to a gold goal hexagon; each mod's row starts
  beside the main-path quest where a player is ready for it. No quest needs another chapter. Rows of things that can be
  done in any order (bosses, eyes, biomes) only need the main-path quest (`row(..., free=True)`).
- Kept as they are until rebuilt: 42 The Mystic Harvest and 44 Storm and Pollen (wait for Mystical Bees to be done),
  35 The Fairytale Crown (waits for the new story). Total now 306.
- Build into the pack: `bash tools/quests/build_pack.sh ...` (writes the chapters, the groups, the chapter images and
  the KubeJS item check, and removes old chapter files). Previews: `tools/quests/preview.py`; the owner no longer
  wants previews of chapters that follow this outline.

## Looks (mock: tools/quests/chapter_mock.py)
- Straight chains get straight lines; lines only bend or fan where a quest really forks (owner, 27 Dec).
- A gear hub in the middle; branches with their own sub-hubs; hexagon milestones; bigger quests for the important
  steps; a section label per branch; a ribbon banner per chapter (tools/quests/banners.py; scenes on hold).
- Colour: dusk-blue background with a warm glow; each section has its own colour on rims, lines and label; gold for
  the hub and goals. Done with a resource pack (extra quest shapes, quest theme) plus chapter images.
- Custom quest icons where no item fits.

## Rewards
Reward crates in four tiers (common, rare, epic, legendary) with stage-fitting loot; path rank progress on big
quests; hand-picked items that help with the next step; XP.
