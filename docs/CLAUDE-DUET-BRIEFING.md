# Briefing for every person and AI session working on this pack

**Before anything else, read `docs/SYNC-BOARD.md`**: it says who owns which task and which files, and how we
share branches and the PCs. Then read this. `docs/INDEX.md` lists every document and its status; `docs/SYSTEMS.md`
sums up each system.

Compiled 12 Dec 2026, refreshed 16 Dec 2026, from the owners' standing rules, the repo and the working notes. Where
this file and the owners disagree, the owners win; where it and a newer handoff note disagree, the newer note wins.

## 1. The project
- **Adventures of Fairytale**: a Forge **1.20.1 (47.4.28)** adventure modpack, about 330 CurseForge mods, for CurseForge
  publishing. Built by **Colten** (Windows) and **popcorndaddy**, as full equal collaborators on the whole pack
  (Colten, 16 Dec: "most definitely we work together on this fully"). They work from two separate accounts and
  computers. Mystical and medieval, steampunk at most
  (Create fits; nothing futuristic). Difficult but rewarding, co-op first. Goal: players should feel an insane amount of
  effort went into it.
- **Repo:** `popcorndaddy/adventure-of-fairytales` (public). Release branch `main` (mirrored to `unpack-pack`, which
  the updater falls back to). Work happens on one branch per task (board rule 2). Main still uses
  `creature-mind-integration`. All older work branches are already in `main`, except popcorndaddy's
  `feature/sentinel-animations` (open PR #3) and `feature/rootstock` (open PR #4), which stay as they are.
- **Owner's PC instance:** the CurseForge instance "Adventures of Fairytale (1)" on Colten's PC (Main knows the
  folder). `AOF TEST` is a separate test instance. Players update with `Update Pack.bat` (runs
  `overrides/aof-update.ps1`, which reads `main` from the public GitHub repo).
- **Maps:** Xaero's Minimap and World Map (FTB Chunks' map must never show instead).
- **What is installed on each PC:** see the PC line on the board. Released pack version on 16 Dec: **1.25.0**.
- **Public release:** the finished pack will be published for download (Colten, 16 Dec: "When the modpack is finished
  it will be published to the public for download. Plan for that"). Checklist: board #203 and the audit report,
  Phase 7.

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
6. **Ask before destructive actions.** On the owner's PC, delete to the Recycle Bin (old jar versions follow rule 19).
   In the repo, replaced designs and unused files are deleted outright (rule 17), once the owner has said yes to the
   list; Git history keeps them. Branches are never deleted without the owner's say.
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
20. **The Creature Mind is the only mind** (owner, 13 Dec): the fallback switch and the old fixed rules were deleted.
21. **Fold a job into what the player already has** (owner, 13 Dec): before adding a block or item, check whether an
    existing tool or block can do it (like the Wrench setting any face to in/out instead of a Buffer Chest).
22. **JEI shows everything**, with information pages for where ores are found and anything not self-explanatory.
23. **Who does what** (Colten, 16 Dec, his words): "the main claude is the main "hub" for everything. So your goal is
    to prepare the stuff, chat will give ideas and help guide issues, and main claude will double check everything
    before it is published to GitHub and my PC." Only a Claude releases, and only with approval: "Claude should be the
    only one to release anything with given approval. Chat will help with ideas and correct mistakes." Asked whether
    both his main Claude and popcorndaddy's Claude may release: "can it be both with approval?" So Main and
    popcorndaddy's Claude may release with approval, after Main's double-check; Claude Duet prepares and never
    releases; ChatGPT never commits. The full table is on the board.
24. **Checks before anything goes out** (Colten, 16 Dec): "If there's any way to run a check before something if pushed
    publicly or to either of our computers to test, it should be. I shouldn't receive a project that has issues or
    problems." The automatic checks (`.github/workflows/checks.yml`) must pass before a release; the pack zip is only
    built after they pass. Checks can't play the game, so in-game checks still go on the board.
25. **popcorndaddy's work stays** (Colten, 16 Dec): "anything he has made will stay there, we work together from two
    separate accounts and computers. We're trying to combine everything so we are all on the same page."
26. **No screens where the world will do** (Colten, 20 Dec): "i dont like always having a UI system. its nice being able to
    interact with things naturally in the world", and "that rule applies to most things as well". Machines and blocks are
    worked by right-clicking in the world; only real storage (crates, pouches, backpacks) keeps a screen. Information goes in
    Jade lines or a hover, not a screen.
27. **No dead ends** (Colten, 20 Dec): "no true dead ends unless it actually makes sense. things absolutely need to tie into
    other mods or self progression." Every item and block of ours needs a real use further on: in our own progression or in
    the pack's other mods (recipes, fuels, essences, ritual parts, quest steps). Check this for each new item before it ships,
    and fix existing ones. Owner, 20 Dec, for Mystical Bees too: "make sure claude duet knows this".

## 3. Our mods
| Mod | Folder | Notes |
|---|---|---|
| AOF: Buddies and Bosses (`aof_buddies`) | `buddies-mod/` | **1.32.0.** Bunny Courier Bramble, Leafy Traveler, Gate Knight, Ancient Gatekeeper, Withered Sentinel, Cave Dweller, classes ("Choose Your Path"), stamps, Creature Mind, Book of Creatures, the shared book screen, the Adventure Book. |
| AOF: Storage and Industry (`aof_industry`) | `industry-mod/` | **1.4.0.** Sorting Crate (tiers, channels, tuning fork, crate screen), Mechanical Press, Hearth Smelter, upgrades, machines that wear in, crates that feed machines, Emberbrass / Steel / Runesteel / Moonsilver. Being rebuilt under the 13 Dec redesign (board #190). |
| Mystical Bees (`mysticalbees`) | `mysticalbees-mod/` | **1.3.0.** Mystical Agriculture + Productive Bees add-on ending in Stormforged gear (the strongest gear in the pack). Rebuilt under the 13 Dec design: the living garden and the Garden Post with crossing are released. |
| Book library | `books-lib/` | The shared book screen code used by our books. |

Build without Gradle: `tools/build_mod.sh <mod-dir> <out.jar>` (toolchain in `gk_tc`; Buddies needs `EXTRA_CP` with
Resourceful Lib, Platform, Book of Dragons and Fauna Engine, copied to a folder without spaces in its path). Bench server: `tools/bench/` (`deploy.sh`, RCON scenarios). Data JSON for Industry is
written by the scripts under `tools/industry_art/` and `tools/industry_data/` (the old all-in-one `gen.py` is gone).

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
- Adventure Book: the pack's guide, in the questbook's order, with buttons that open each mod's own guide. The old
  story (Apollo, the Crown, Elderwyn) was removed entirely on 27 Dec; the new story is in `docs/story/` (on hold).
  End eyes come only from bosses.
- **Book text follows `docs/writing-standard.md`.** Guide pages explain plainly; letters and journals can have voice
  but read naturally.

## 5. Open work
Open work lives only on `docs/SYNC-BOARD.md`, one row per task, so it isn't kept in two places. The owner's standing
orders from 12 and 13 Dec map to these rows: Storage and Industry rebuild (#190), Industry quality pass (#193c),
Buddies quality pass (#193b), Mystical Bees later phases (#193a), the plain-English text audit (#204) and the public
release (#203).

## 6. Where to look
- Every document and its status: `docs/INDEX.md`. Systems: `docs/SYSTEMS.md`.
- Handoffs: `docs/handoff/` (newest first). Specs: `docs/superpowers/specs/`. Plans: `docs/superpowers/plans/`.
- For ChatGPT: `docs/chatgpt-sync/MASTER_CONTEXT.md` (generated).
- Art rules: `docs/art/style-guide.md`. Performance: `PERFORMANCE.md`.
- Story: the new story (on hold) is in `docs/story/`. Boss route: `tools/fairy_lore.py`; Adventure Book: `tools/fairy_book.py`.
