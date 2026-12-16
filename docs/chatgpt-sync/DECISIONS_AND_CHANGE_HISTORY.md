# Decisions and recent changes

Generated: 2026-12-16 by `tools/chatgpt_snapshot.py`, from commit `23a4f7a` on `claude/project-thread-zl1zd7`. Do not edit by hand.
Pack version: 1.25.0 (Minecraft 1.20.1, forge-47.4.28). Our mods: AOF: Buddies and Bosses 1.32.0, AOF: Storage and Industry 1.4.0, Mystical Bees 1.3.0.
Sources: `docs/CLAUDE-DUET-BRIEFING.md §4`, `spec status lines`, `README.md`.
Not yet seen working in game (UNVERIFIED in game): see the list in `ROADMAP_AND_ACTIVE_TASKS.md`.

---

## Current direction and decisions

### Storage and Industry
- **Approved redesign (13 Dec): `docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`**, read it first;
  the 8 Dec design stands wherever it says nothing. 15 paced chapters, the Artificer's Journal and Artificer's Logbook,
  no Mekanism support at all, sounds only from CC0 libraries once the owner opens network access.
- Governing docs: `docs/industrial-fantasy-directive.md` and the design bible
  `docs/superpowers/specs/2026-12-08-industrial-fantasy-design-bible.md`. The owner has given full authority to redesign
  it so it is fun, has realistic progression and works as a standalone mod.
- Rulings: machines run on fire-box fuel, no electricity; the press may also run on rotation (ours or Create), the
  smelter stays fuel-only. Late-game ore doubling allowed. Any mod whose machines could make our items gets those
  recipes in its own category, shown in JEI. Mekanism and AE2 are inspiration only. Alloy Crucible OK if it has a purpose.
  Screens keep the vanilla gray look with upgrade tabs on the side. Machines look robust and Create-like with smooth
  animation. Recipes mix in vanilla ingredients. One Speed upgrade works everywhere.
- Phase A plan: `docs/superpowers/plans/2026-12-12-industry-phase1-foundation.md`; its progress ledger at the end says
  what is done. What is left is on the board (#190).
### Leafy Traveler and the Creature Mind
- Leafy is a home quartermaster: dump a haul into a Sorting Crate and he sorts it into the right chests. He learns only
  from deliberate player moves, never from messy existing chests.
- **Storage, as simplified on 13 Dec (final, owner's decisions):** no rooms, networks, overflow chests or lesson scopes
  (all deleted). Sneak-use the staff on a chest to mark or unmark it; while the staff is held, marked chests show a thin
  white outline. Everything is shared by all players. A chest's purpose is optional: an item frame, or the ledger.
  Leafy thinks like a player, not a sorting machine. He places things by lessons and labels, then a shape chest, then
  the chest for the item's kind (the one with that exact item, then the one most like it, then the nearest), then what
  it most resembles (bamboo goes with the plants), then a related kind or family, and only as the last resort an empty
  chest; otherwise it waits in the crate. A full chest spills into the nearby chest most like it. From the crate he
  takes items with a known place first. Nearby players get a message when items are left behind, and the crate's last
  gauge lamp breathes amber while items wait. Design: `docs/superpowers/specs/2026-12-13-storage-index-design.md` §9.
- **Storage Ledger** (one page, approved mock-ups `dev/storage_ledger/`): sneak-use the staff in the air or on a
  non-chest. Left page: your chests and what each is for. Right page: what Leafy learned (Forget), or the chosen chest
  (What it's for, Rename, Unmark), or the "What is it for?" list.
- He has a main owner (staff commands), but **anyone can feed him, open his backpack, or give him a new or upgraded one**.
- Modes on the staff: Follow, Stay, Organize, Free. Organizing, he works across 32 blocks but idles by his chests;
  Free, he wanders and leaves chests alone.
- He adopts new, empty storage of any kind (vanilla, Quark, Sophisticated Storage tiers, Farmer's Delight cabinets,
  Storage Delight drawers, or the `aof_buddies:leafy_storage` tag). **Stamped storage is never touched or learned from.**
- Creature Mind design: `docs/superpowers/specs/2026-12-12-creature-mind-design.md`, handoff in `docs/creature-mind/`.
### Books
- **Every book is styled like the Book of Creatures**: the Adventure Book (released in 1.24.0, not yet seen in game), the Mystical Bees book,
  and the future Storage and Industry book. The `book-phase1` "look v2" is not the target.
- The owner loves the Mystical Bees book's eye icon that shows a 3D hologram of a multiblock; use it more, especially
  for Storage and Industry's multiblocks.
- Adventure Book: author Apollo Thorne. Story letters live only in the book; unread ones stay hidden until earned.
  Bramble the Bunny Courier delivers recovered letters. End eyes come only from bosses.
- **Book text follows `docs/writing-standard.md`.** Guide pages explain plainly; letters and journals can have voice
  but read naturally.


## Design documents and their status
- `docs/superpowers/specs/2026-12-06-adventure-book-design.md`: SUPERSEDED by `2026-12-12-aof-book-style.md`: the Adventure Book was built in that one book style and released in pack 1.24.0. On the list of replaced designs to delete, waiting for Colten's yes (board #202).
- `docs/superpowers/specs/2026-12-06-leafy-quartermaster-design.md`: Partly SUPERSEDED: storage was simplified on 13 Dec (Leafy sorts by resemblance, one-page ledger, board #188; see `2026-12-13-storage-index-design.md`). Main to say which parts still hold before anything is cut.
- `docs/superpowers/specs/2026-12-07-crate-tiers-design.md`: APPROVED 7 Dec (owner's words above). IMPLEMENTED and RELEASED in Industry (bench crate_tiers 29, crate_channel 11, stamp 12). Revised where `2026-12-13-storage-industry-redesign.md` speaks (the crate grows through five tiers there). Not VERIFIED IN-GAME.
- `docs/superpowers/specs/2026-12-07-storage-and-industry-foundation-design.md`: APPROVED 7 Dec. IMPLEMENTED and RELEASED (Industry materials and machines). Revised by `2026-12-13-storage-industry-redesign.md`, which wins where the two differ.
- `docs/superpowers/specs/2026-12-08-arcane-industry-plan.md`: SUPERSEDED 8 Dec (banner below). On the list of replaced designs to delete, waiting for Colten's yes (board #202).
- `docs/superpowers/specs/2026-12-08-arcane-industry-roster.md`: SUPERSEDED 8 Dec (banner below). On the list of replaced designs to delete, waiting for Colten's yes (board #202).
- `docs/superpowers/specs/2026-12-08-industrial-fantasy-design-bible.md`: In force only where `2026-12-13-storage-industry-redesign.md` (APPROVED 13 Dec) says nothing. Read that first.
- `docs/superpowers/specs/2026-12-12-aof-book-style.md`: IMPLEMENTED and RELEASED: the shared book screen shipped in pack 1.24.0. The line below saying nothing is built is out of date. Not VERIFIED IN-GAME.
- `docs/superpowers/specs/2026-12-12-creature-mind-audit.md`: Reference only: the Phase 1 audit of 12 Dec. Its tables describe Buddies 1.27.5 and are out of date; `2026-12-12-creature-mind-design.md` is the current design.
- `docs/superpowers/specs/2026-12-12-creature-mind-design.md`: IMPLEMENTED and RELEASED: the mind is the only way creatures think (the fallback switch was deleted 13 Dec). TESTED: MindTest 149 passed 16 Dec. Not VERIFIED IN-GAME. The approval date is not recorded here.
- `docs/superpowers/specs/2026-12-13-mystical-bees-rebuild-design.md`: APPROVED 13 Dec. Phases 1 and 2 IMPLEMENTED and RELEASED in Mystical Bees 1.3.0 (the line below saying nothing is built is out of date). Later phases not built. Not VERIFIED IN-GAME.
- `docs/superpowers/specs/2026-12-13-storage-index-design.md`: Phase 1 IMPLEMENTED and RELEASED (Storage Ledger, board #188; StorageTest 48 passed 16 Dec). Parts were replaced by the 13 Dec storage simplification; Main to say which parts still hold.
- `docs/superpowers/specs/2026-12-13-storage-industry-redesign.md`: APPROVED 13 Dec. IN PROGRESS (board #190): built up to Industry 1.4.0; the Wrench, Workbench, Artificer's Journal, learning from your hands and Brimstone are still to come.

## The last five releases
### New in 1.25.0
**Mystical Bees 1.3.0: the living garden.** Bees now tend your crops. Two bee visits (or one from the crop's own bee) make a Mystical Agriculture crop Thriving for 10 minutes, twice as long with three or more kinds of crop nearby. Thriving crops can grow an extra stage and sometimes drop an extra essence, and a purple shimmer shows which ones are Thriving. Wheat, carrots, potatoes, beetroot, melons and pumpkins grow faster after bee visits too. Jade shows each crop's state.

**The Garden Post replaces the Cross Stake.** It's a 3-block-tall post that holds one charm, and the charm works on crops in a 7x7 area around it. The Honeycomb Wreath gives extra growth, the Bloom Bundle makes Thriving last longer, the essence charms add essence at harvest, and hybrid pollen makes its own cross more likely. Hybrid flowers now come from crossing: a bee that visits two different Thriving crops side by side can leave a hybrid seed between them. Old Cross Stakes turn into Garden Posts, and the Thunder Bell is gone (old ones turn into bells). Mystical Bees 1.3.0 can't join a server running an older version.

**New crate screen.** Storage & Industry 1.4.0. The crate screen grows to fit the crate instead of scrolling. It has a search box (type @ and a mod name to search by mod), a Sort button with four modes (Name, Mod, Count, Tags), and Take out and Put in buttons (hold Shift to move everything). The upgrade slots sit in an Upgrades tab on the left, on the machines too. The crate lid now opens while you have the crate open, like a chest, and its top is no longer dark under a light.

**Adventure Book:** a Map of Elderwyn page that fills in as story bosses fall.

### New in 1.24.1
**The Hearth Smelter has a real furnace mouth.** Storage & Industry 1.3.5. The front of every smelter now has an arched firebox with a grate, and a fire flickers behind the grate while it works. The rest of the machine looks the same as before. Run Update Pack.bat to get it.

### New in 1.24.0
**A new look for the Adventure Book.** Buddies & Bosses 1.32.0. The Adventure Book and the Mystical Bees Field Guide now open in our own book screen, with side tabs and a clearer reading font. The Adventure Book has 13 chapters, a page for every story boss in route order (where to find it, how the fight starts and what it drops toward the Crown), pages for our own mobs and bosses, and a Book of Dragons section with a page for each tamable dragon. To get the old Patchouli book back, set `classicBook=true` in `config/aof_books.properties`.

**Redesigns.** The Traveler's Staff has a new recipe: leaves, an emerald, two gold nuggets and two sticks. Bramble's Courier Horn has a new icon: a goat horn with his two copper bells on a gold chain. Mystical Bees 1.1.6 has new textures for the Stormforged Plate, Storm Charge, Storm Core, Royal Seal, Crown Sigil and Thunder Bell.

**Storage & Industry 1.3.4.** Sorting Crates have a new design built around their lid: it pops open with a click when items arrive, and its latch flips. With something on top, like a backpack, the lid only rattles, so nothing clips through. Crates touching a machine now feed it ingredients and fuel and collect what it makes (1, 2, 4 or 6 machines by crate tier). Machines wear in: after 500, 5,000 and 25,000 items made they work 5% faster each time, and they keep that when broken and placed again. New sounds for the press, the crate lid and the Tuning Fork, and new item and ore textures.

### New in 1.23.1
**The Cave Dweller, cleaned up.** Buddies & Bosses 1.31.2. He's rebuilt as a proper Blockbench model: whole-pixel blocks on the Minecraft grid, no tilted pieces, 852 clean blocks instead of thousands of little chunks, and a sharp pixel-art texture in his own colours. His mouth, teeth, claws and back spikes are all still there, and his eyes still glow. Same size, same animations, same fight. His GeckoLib Blockbench project is `dev/cave_dweller/cave_dweller_geckolib.bbmodel`.

### New in 1.23.0
**Leafy has a mind of his own.** Buddies & Bosses 1.31.1. Leafy now has moods, and his face and body show them: he can be happy, sad, nervous, curious or sleepy. He remembers who has been kind to him, learns what he likes, and grows braver around friends. He hides when he's truly scared, not at every noise. The Cave Dweller now warns you before it drives you out, and the Gate Knight remembers who has challenged it. The new Book of Creatures describes every creature, with search and filters.

**Simple storage with Leafy.** Sneak and use the Traveler's Staff on a chest to mark it for Leafy; marked chests show a thin white outline while you hold the staff. Everyone on the server shares the same marks. Sneak and use the staff in the air to open the Storage Ledger: your chests and what each is for on the left, and what Leafy has learned on the right, with buttons to rename, unmark, set what a chest is for, or make him forget something. Leafy sorts like a player would: things go with their own kind, then with whatever they're most like (bamboo goes with the plants), and an empty chest is his last resort. Anything he can't place waits in the Sorting Crate, he tells nearby players, and the crate's last gauge lamp breathes amber until it's sorted. He also leans into chests properly when he works.

**Storage & Industry 1.2.0.** The Mechanical Press now stamps with weight: the head drops, lands with a shudder and lifts again, and its gear spins up and coasts down. The Hearth Smelter's gear turns while it works, and crate lids pop open when something is delivered. Hold a Tuning Fork to see every Moonsilver crate nearby, and lines linking the crates that share a channel. JEI has new information pages: where to find Emberstone and Moonsilver ore, what each press die makes, how to make Ember Charge, and what each upgrade does. A new settings file, `config/aof_industry-client.toml`, can turn down the extra machine motion on slower computers.
