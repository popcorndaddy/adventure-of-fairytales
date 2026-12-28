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

## Structure: 20 chapters
The Journey (main path): I First Days, II Iron and Industry, III Into the Nether, IV Legends of the Deep, V The End.
Each ends in a milestone that opens the next chapter and that stage's mod chapters.
- After I: Hearth and Harvest; Home and Storage; Villages and the Wild
- After II: Gears and Machines; Forge and Steel; Bees and the Mystic Harvest; Far Horizons
- After III: The Arcane; Relics and Artifacts
- After IV: Other Realms; The Depths; Dragons; Bestiary
- After V: The End and Beyond
- The Fairytale Crown (story, later)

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
