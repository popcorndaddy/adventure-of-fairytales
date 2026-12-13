# Briefing for Claude Duet (and any Claude working on this pack)

**Before anything else, read `docs/SYNC-BOARD.md`**: it says who owns which task and which files, and how we
share branches and the owner's PC. Then read this.

Compiled 12 Dec 2026 (updated 13 Dec) from the owner's standing rules, the repo and the working notes. Read this first, then the docs it
points to. Where this file and the owner disagree, the owner wins; where it and a newer handoff note disagree, the newer
note wins.

## 1. The project
- **Adventures of Fairytale**: a Forge **1.20.1 (47.4.28)** adventure modpack, about 330 CurseForge mods, for CurseForge
  publishing. Built by **Colten** (Windows) with his friend **popcorndaddy**. Mystical and medieval, steampunk at most
  (Create fits; nothing futuristic). Difficult but rewarding, co-op first. Goal: players should feel an insane amount of
  effort went into it.
- **Repo:** `popcorndaddy/adventure-of-fairytales`. Release branch `main` (mirrored to `unpack-pack`). Work branches:
  `creature-mind-integration` (newest: Creature Mind, Book of Creatures, Leafy changes, Industry Phase 1 motion),
  `book-phase1`, `storage-industry`, `crate-tiers`, `leafy-quartermaster`.
- **Owner's PC instance:** `C:\Users\Colten\curseforge\minecraft\Instances\Adventures of Fairytale (1)`.
  `AOF TEST` is a separate test instance. Players update with `Update Pack.bat` (runs `overrides/aof-update.ps1`).
- **Maps:** Xaero's Minimap and World Map (FTB Chunks' map must never show instead).
- **Installed on the PC (13 Dec):** Buddies 1.30.0, Industry 1.1.3, Mystical Bees 1.1.5. Then Buddies 1.31.1 and Industry 1.1.4
  were installed (13 Dec 13:25).

## 2. Standing rules (owner)
1. **Writing: explain it like a Minecraft mod.** Medieval setting or not, every mod in this pack is a Minecraft mod and
   must be explained properly: plain, clear, modern English, never fake old English or broken, clipped prose. This
   covers **books included**, tooltips, JEI pages, quests, chat messages, README, changelogs and docs. Story text
   (letters, journals, lore books) may have voice, but must read like a real person wrote it. Full standard with
   examples: **`docs/writing-standard.md`**.
2. **Push finished changes to GitHub** without asking.
3. **Ask before any in-game test on the owner's PC**, between phases or when something needs testing. It depends on
   whether he's home and how much usage credit he has. He is usage-conscious: don't redo work or iterate blindly.
4. **Visual work: preview first** (image/GIF), wait for approval before installing.
5. **Never claim something was tested in game unless a log or screenshot shows it.** Say plainly what is untested.
6. **Ask before destructive actions.** Delete to the Recycle Bin, never hard-delete.
7. **Never swap a mod jar while the game runs** (check `Get-Process javaw`; use the hidden waiter `logs\aof_swap.ps1`).
8. **Don't copy all-rights-reserved assets.** Keep popcorndaddy's Ancient Gatekeeper.
9. **Build our own code when the vision needs it**; don't settle for a limited workaround. Full effort, every ability.
10. **Art:** research first (vanilla, Create, the pack's own mods), then hand-place pixels; follow
    `docs/art/style-guide.md`. Redraw from scratch from references rather than reworking rejected art.
11. **Master Academy skill** for all work: pick departments, follow its rules, write handoff notes, list changed files.
12. **Creative standard:** `docs/creative-directive.md`. Work as a designer and creative director, challenge weak ideas
    with better ones, give every feature a reason a player would care.
13. **Animation:** every animation follows `docs/animation-directive.md` (owner's professional animation
    engineering directive, 12 Dec 2026; benchmark Book of Dragons). Plan beats, sample between keys, review for
    weight, timing and character, preview to the owner, never "done because it compiles".
14. **Structures are paused** (no changes until the owner says so). **The Hollow is on hold** (its design bible is
    kept; don't build it yet).
15. **Leafy is a living character, not a pet or a tool** (owner, 12 Dec 2026). He has emotions and feelings like a
    person, and everything about him should treat him that way: his face (expressions that change through a blink,
    eyes that glance, meet yours and wince; see `LeafyTravelerRenderer.Model`), his voice, body language, behaviour
    and how text talks about him. Anyone can open his backpack or upgrade it, not only his main owner. His usual
    face already reads as happy, so happiness shows in his body, not a separate face.
16. **Do as told** (owner, 13 Dec, his words): "you need to do as you're told and follow the prompts directly as they
    make sense, don't assume and guess and make executive decisions on your own. If you are unsure, ask me before you
    make a choice on your own."
17. **Delete, don't keep** (owner, 13 Dec): old or replaced systems and leftover unused code and files are deleted
    outright, not kept "just in case". Things in the Recycle Bin that belong to the pack are erased too.
18. **Simple, never overwhelming** (owner, 13 Dec): systems should be fun, interactive and worked towards, and may be a
    little involved, but they must never be confusing or overwhelming.
19. **Recycle Bin backups** (owner, 13 Dec): keep exactly one previous version of each of our jars in the Recycle Bin;
    older ones may be permanently deleted without asking.
21. **Fold a job into what the player already has** (owner, 13 Dec): before adding a block or item, check whether an
    existing tool or block can do it (like the Wrench setting any face to in/out instead of a Buffer Chest).
22. **JEI shows everything**, with information pages for where ores are found and anything not self-explanatory.
20. **The Creature Mind is the only mind** (owner, 13 Dec): the fallback switch and the old fixed rules were deleted.

## 3. Our mods
| Mod | Folder | Notes |
|---|---|---|
| AOF: Buddies and Bosses (`aof_buddies`) | `buddies-mod/` | Bunny Courier Bramble, Leafy Traveler, Gate Knight, Ancient Gatekeeper, Withered Sentinel, classes ("Choose Your Path"), stamps, Creature Mind, Book of Creatures. 1.30.0 installed; 1.31.1 installed (simplified storage, the ledger, no mind fallback). |
| AOF: Storage and Industry (`aof_industry`) | `industry-mod/` | Sorting Crate (4 tiers, channels, tuning fork), Mechanical Press, Hearth Smelter, upgrades, Emberbrass / Steel / Runesteel / Moonsilver. 1.1.4 = 1.1.3 plus the crate's waiting lamp. The source folder holds unreleased, unapproved 1.2.0 Phase 1 work (motion, hinged lid): it goes into the #190 redesign, not into a release on its own. |
| Mystical Bees (`mysticalbees`) | `mysticalbees-mod/` | Mystical Agriculture + Productive Bees add-on ending in Stormforged gear (the strongest gear in the pack). Full redesign planned after Storage and Industry. |

Build without Gradle: `tools/build_mod.sh <mod-dir> <out.jar>` (toolchain in `gk_tc`; Buddies needs `EXTRA_CP` with
Resourceful Lib and Platform). Bench server: `tools/bench/` (`deploy.sh`, RCON scenarios). Data JSON for Industry comes
from `tools/industry_data/gen.py`.

## 4. Current direction and decisions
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
- Phase 1 plan: `docs/superpowers/plans/2026-12-12-industry-phase1-foundation.md`. Done: machine animation states,
  press and smelter motion, hinged crate lid. Next: VFX sprites (owner previews first), outline renderer, sounds
  (vanilla placeholders), client config, `/aofi testscene`.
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
- **Every book is styled like the Book of Creatures**: the Adventure Book (still to finish), the Mystical Bees book,
  and the future Storage and Industry book. The `book-phase1` "look v2" is not the target.
- The owner loves the Mystical Bees book's eye icon that shows a 3D hologram of a multiblock; use it more, especially
  for Storage and Industry's multiblocks.
- Adventure Book: author Apollo Thorne. Story letters live only in the book; unread ones stay hidden until earned.
  Bramble the Bunny Courier delivers recovered letters. End eyes come only from bosses.
- **Book text follows `docs/writing-standard.md`.** Guide pages explain plainly; letters and journals can have voice
  but read naturally.

## 5. Open work (13 Dec 2026): see `docs/SYNC-BOARD.md` for owners
The owner's latest order (13 Dec, 12:49): finish the ledger and the crate lamp, then the **full redesign and proper
rebuild of Storage and Industry** (follow its original prompt exactly; fun, interactive, worked towards, simple, never
overwhelming), a **new crafting recipe for the Traveler's Staff**, a **redesign of Bramble's horn** with the new icon
skills, and a **quality pass**: redo any block or item, in any of our mods, below the current standard.

Earlier list (12 Dec), still standing after those:
1. Finish Storage and Industry (redesign under full authority, then the remaining Phase 1 tasks and later phases).
2. Finish the Adventure Book in the Book of Creatures style.
3. Leafy redesign and the Creature Mind (the switch is gone: the mind is the only path).
4. Mystical Bees: full redesign and in-depth progression analysis, treated as a fully built mod.
5. **Text audit:** read every book, tooltip, JEI page and quest against `docs/writing-standard.md` and rewrite anything
   that reads like a costume.

## 6. Where to look
- Handoffs: `docs/handoff/` (newest first). Specs: `docs/superpowers/specs/`. Plans: `docs/superpowers/plans/`.
- Art rules: `docs/art/style-guide.md`. Performance: `PERFORMANCE.md`.
- Story sources: `tools/fairy_lore.py`, `tools/fairy_book.py`, `tools/lore_books.py`, `tools/city_journals.py`.
