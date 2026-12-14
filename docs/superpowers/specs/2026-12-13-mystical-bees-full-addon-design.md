# Mystical Bees: the full add-on (design, 13 Dec 2026)

Status: **draft for the owner's approval.** Nothing here is built. Board task: #193 grows into this (Duet owns it;
Main builds, releases and bumps versions).

## 0. What the owner asked for (13 Dec, his words)

> "i want this to be more than a re design, it needs more clean features and simple mechanics and items and item re
> design especially the stake, make this a full mod just like the storage and industry mod as well, obviously not as
> in depth since its an add one, but it needs to be something players seriously consider adding to their modpack for
> its features and content, make something a player would enjoy with strong progression and cool mechanics that
> combine the two mods seamlessly, with a bunch of new content as well"

His answers to the two questions so far:
- **What players spend most of their time doing:** "A mix of both": tending a bee garden early, a few simple
  machines late.
- **Do the machines need Storage and Industry:** "Faster with Industry": they run on their own, and run faster where
  Industry's rotation is connected.

Standing rules that apply to everything below:
- Informational text (the field guide, tooltips, JEI pages) is written plainly, not in a medieval voice.
- Every animation follows `docs/animation-directive.md`.
- Art is researched first, hand-drawn, checked at true size, and shown as a preview before it goes in.
- Previews and questions go to the owner; no executive decisions on his behalf.
- Replaced code and files are deleted, not kept.
- "Wrench logic" (owner, 13 Dec): before adding a new block or item, check whether something the player already has
  can do the job. Here that also means: never rebuild something Mystical Agriculture or Productive Bees already has.

## 1. Intent

Mystical Bees is the bridge between **Mystical Agriculture** (crops that grow resources) and **Productive Bees**
(bees that make resources). Today it has a good start (bees visit crops, the matching bee gives extra essence) and a
good end (the Stormforged gear), but the middle is mostly crafting parts, and the Cross Stake is the only block you
place. The goal is an add-on with its own clear journey, where a player's farm and their bees grow into one garden,
and where every stage gives them something new to place, see and decide.

**What success looks like:**
- A player who has both base mods would choose to add Mystical Bees for what it adds, not just for the bridge.
- Someone can describe the mod in one sentence: "your bees and your magic crops become one garden that you grow,
  cross and finally crown."
- Each stage has a moment the player remembers (the first cross completing, the first queen).

**Goals**
- Five stages, one new idea each, paced from early Mystical Agriculture to its endgame.
- Simple mechanics: every rule fits in one sentence of the field guide.
- New blocks to place in the field, a few small machines, new items with real uses.
- A rebuilt Cross Stake as the centrepiece.
- Works alone with the two base mods; runs better alongside Storage and Industry.

**Non-goals**
- A second machine mod. Industry is the machine mod; our machines stay few, small and garden-shaped.
- Replacing anything the base mods already do: Productive Bees' centrifuge, breeding chamber, incubator, bee cage,
  gene system and hives; Mystical Agriculture's infusion altar, harvester, growth accelerator and watering cans.
- Bee genetics or stats screens. Productive Bees already has genes.

**Anti-goals (would be a failure even if it works)**
- A grind: waiting hours for a percentage to tick up with nothing to do or see.
- Anything that makes the base mods' own features pointless (for example, a machine that replaces bees entirely).
- A wall of new items with no use beyond crafting the next item.
- Screens full of numbers. State is shown in the world (glow, blooms, particles) first, numbers second.

## 2. Constraints

- Forge 1.20.1, built with `tools/build_mod.sh` (no Gradle), GeckoLib 4 available for animated models.
- **Mystical Agriculture is required. Productive Bees is optional but expected.** Without Productive Bees, vanilla
  bees still do Stages 1 to 3; the crosses and queens name Productive Bees species, so they need it. The field guide
  says this on its first page.
- **GeckoLib becomes required** (my call, 13 Dec): the animated stake, still and cradle need it, Buddies already
  requires it, and it's one of the most common library mods.
- **Mystical Agradditions stays optional** (my call): today the Stormforged chain only loads with it. When it's missing,
  the endgame recipes fall back to Mystical Agriculture's own Supremium items, so the final reward exists in any pack.
- **Storage and Industry is optional.** Its rotation (shafts) is part of Industry's Stage II, which is not built yet.
  The speed-up hooks in once Main has shafts; until then the machines simply run at their normal speed. We agree the
  connection with Main on the sync board before writing it.
- The pack's FTB Quests chapter lives in the pack files, not the mod. A Mystical Bees chapter is listed in §9 but
  needs Main's agreement on who writes it.
- Everything that changes balance has a setting in `mysticalbees-common.toml`, as today.

## 3. Approaches considered

| Approach | What it is | Trade-off |
|---|---|---|
| **A. Garden** | Everything happens in the field: hives, stakes, flowers | Most distinctive, but the late game has little new to build |
| **B. Machines** | Feeders, incubators, pipes | Duplicates Productive Bees and Industry; plays like a second machine mod |
| **C. Mix (chosen)** | Garden play in Stages 1 to 3, a few small machines in Stages 4 and 5 | Keeps the garden identity and gives the late game something to build. Chosen by the owner, 13 Dec |

Machines and Industry:

| Option | Trade-off |
|---|---|
| Stand alone | Any pack can use them, but no tie to the rest of this pack |
| Need Industry | Strong tie, but other packs can't use the late game |
| **Faster with Industry (chosen)** | Any pack can use them; in this pack, connecting a shaft makes them run twice as fast. Chosen by the owner, 13 Dec |

## 4. The journey

Each stage has: one new idea, what you get, and the hands-on moment. The Mystical Agriculture tier is where a player
usually is when the stage opens.

| Stage | New idea | Opens around | New things | Hands-on moment |
|---|---|---|---|---|
| 1. Wild Garden | Bees work your crops | Inferium (tier 1) | Pollen Brush, Garden Skep, Beekeeper's Lens | Set a skep in your Inferium rows and watch its bees fly out to the crops |
| 2. Crossing | Choose what two things make together | Tier 2 to 3 (Iron, Obsidian crops) | Rebuilt Cross Stake (wood, copper, gilded), 2 new crosses | The stake's lantern fills as the bees visit, then flashes when the cross is ready |
| 3. Garden Health | A varied garden grows better | Tier 3 | Garden health, Wildflower Mix, the four cultivar crops get a job here | A plain field fills with small blooms as you add variety |
| 4. The Apiary | Small machines turn bee work into stronger things | Tier 4 to 5 | Nectar Still, Pollen Mister, nectars | The still bubbles and drips your first nectar |
| 5. The Royal Hive | Raise a queen | Tier 5 to 6 (Supremium) | Queen Cradle, queens, Royal Jelly, tonics, then the Stormforged upgrade | Place your first queen in a skep and see her colony double |

### Stage 1: Wild Garden

What already exists and stays: any bee visits a half-grown Mystical Agriculture crop within 6 blocks; the matching
bee (Iron Bee on Iron crops) gives a chance at +1 essence at harvest; a vanilla bee on Inferium gives a chance at
Bloom Pollen.

New:
- **Pollen Brush** (tool). Use it on a half-grown Mystical Agriculture crop to pollinate it yourself, as a vanilla bee
  would. It puffs pollen and the crop sparkles. 64 uses. Recipe: stick, string, wool or feather (early game). Why it
  matters: a player gets their first Bloom Pollen before they have bees, so the mod starts on day one.
- **Garden Skep** (block, a woven straw hive). Holds up to 3 bees (vanilla or Productive Bees, put in by hand, or by
  a bee flying home to it). Its bees only visit crops within 4 blocks of it (a 9x9 field) and visit twice as often as
  wandering bees. It makes honeycomb like a vanilla nest. Why it matters: it turns "bees somewhere nearby" into "this
  field's bees", which every later stage builds on. Productive Bees' own hives keep working exactly as now.
- **Beekeeper's Lens** (handheld). Use it on a crop to see, in the action bar, who pollinated it, the visit count, the
  cross it's part of and (Stage 3) its garden health. This is for players without Jade; Jade keeps showing the same.

### Stage 2: Crossing

What exists: three crosses inside a Cross Stake's 7x7 area (Redstone Bee on Iron gives Charged Pollen, Amethyst Bee
on Obsidian gives Warding Pollen, Storm Bee on Wardlace gives Sovereign Pollen). Only the named bee may pollinate
crops in the area, and each crop needs a set number of visits.

**The Cross Stake, rebuilt** (see §5 for the look):
- Still 3 blocks tall, still placed in the middle of the crops.
- It finds its cross on its own from the crops around it, as today. The hanging tag shows that cross's pollen, so you
  can see from a distance what each stake is working on. If the crops around it belong to no cross, the tag hangs
  blank.
- A glass lantern on top fills with the pollen's colour as the bees' visits add up across the area, from empty to
  full. When every crop in the area has its visits, the lantern flashes and the stake gives off a puff of matching
  sparks. That is the moment to harvest.
- **Three tiers, upgraded in place** (use the material on the placed stake; no need to break it):

| Tier | Upgrade with | Area | Visits needed |
|---|---|---|---|
| Wooden | (crafted) | 7x7 | as the cross lists |
| Copper | 4 copper ingots | 9x9 | one fewer (minimum 1) |
| Gilded | 4 gold ingots + 1 Bloom Pollen | 11x11 | one fewer, and the first cross pollen per crop is doubled |

- **Two new crosses** (new pollens with uses in Stages 3 to 5):
  - **Dewdrop Pollen:** Nature Bee on Water crops. Used by the Pollen Mister and the Wildflower Mix.
  - **Ember Pollen:** Nether Bee on Fire crops. Fuels the Nectar Still and goes into the Storm and Ember tonics.

### Stage 3: Garden Health

One new rule: **a crop grows better in a varied garden.** For each crop, count the different kinds of Mystical
Agriculture crops and flowers within 2 blocks of it (a 5x5 around it).

| Kinds nearby | Garden health | Effect |
|---|---|---|
| 1 | 1 | normal |
| 2 to 3 | 2 | matching-bee bonus chance +5% |
| 4 to 5 | 3 | +10%, and pollination marks last twice as long |
| 6 or more | 4 | +15%, and a small chance of a second Bloom Pollen |

- **What counts as a kind** (my call): each different Mystical Agriculture crop is one kind. Vanilla flowers count
  as one kind per species, but **at most 2 kinds from vanilla flowers** in total, so flowers help but can't reach the
  top level alone. The four cultivar crops (Honeybloom, Stormbloom, Wardlace, Crownflower) and their flower blocks
  count as two kinds each, which gives them a real job in a garden.
- At health 2 and up, small blooms appear on the crop's leaves, so a healthy field looks healthy.
- **Wildflower Mix** (item): bone meal + Bloom Pollen + Dewdrop Pollen. Use it on grass to grow a random patch of
  flowers, an easy way to add variety.
- Numbers are starting values and live in the settings file.

### Stage 4: The Apiary

Two small machines. Both work with no power at a normal speed. **With Storage and Industry installed, a shaft
connected to the back makes them run twice as fast** (the connection is added once Industry's shafts exist; §2).

- **Nectar Still** (block). A copper pot over a small fire box. Put in a cultivar comb (from Productive Bees'
  centrifuge chain, or straight from a cultivar bee) plus Ember Pollen as fuel. It slowly distills **nectars**:
  Bloom Nectar, Storm Nectar, Ward Nectar and Royal Nectar. It bubbles, steams, and drips into a bottle on the side.
  This is not a second centrifuge: the centrifuge still gives the resins and wax; the still makes something the
  centrifuge can't.
- **Nectars** have two uses:
  - Feed one to a Garden Skep: for the next Minecraft day its bees visit twice as fast (shown by a drip of colour on
    the skep).
  - Ingredient for the Stage 5 tonics.
- **Pollen Mister** (block). A brass sprinkler head on a short post. Load Dewdrop Pollen. Every 30 seconds it mists
  the 9x9 around it: pollination marks there don't fade, and its area counts one garden health level higher. It does
  not pollinate crops by itself, so bees stay the heart of the farm.

### Stage 5: The Royal Hive

- **Royal Jelly** (item): Royal Nectar + Nursery Wax at the Nectar Still. Replaces the plain "Crown Bee comb into
  Royal Resin" route as the step that leads into queens. Royal Resin stays for the Stormforged chain.
- **Queen Cradle** (block). A wax cradle under a small glass dome. Put in a bee in a Productive Bees bee cage
  (Productive Bees is needed for queens; no new bee-catching item) and 4 Royal Jelly. After one Minecraft day she comes out as a **Queen** of that species
  (an item), with a short crowning animation. This is not breeding: the species doesn't change; she is that
  species' queen.
- **A queen in a Garden Skep:**
  - the skep holds 6 bees instead of 3
  - its bees visit twice as often
  - crops in its field matching her species get +10% on the matching-bee bonus
  - one queen per skep; she can be taken out again
- **Tonics** (drinks, brewed at the Nectar Still from a nectar + a resin):
  - **Bloom Tonic:** Haste and Saturation for 3 minutes
  - **Ward Tonic:** Resistance and Fire Resistance for 3 minutes
  - **Storm Tonic:** Speed, and lightning can't hurt you, for 3 minutes
  - **Royal Tonic:** Regeneration and Absorption for 1 minute
- **The Stormforged upgrade stays the final reward**, unchanged in how it works, with its art already being redone in
  the quality pass. The Crown Sigil step now asks for Royal Jelly instead of a second Royal Resin, so it sits after
  the first queen.

## 5. The Cross Stake's new look

Today: a plain wooden post with copper bands and a copper arm, with two honeycomb tags. The owner wants it redesigned
especially.

Proposal (previews come with this document; the owner picks before anything is modelled):
- **Shape:** a garden post with a crosspiece near the top, like a scarecrow's frame without the scarecrow. From one
  end of the crosspiece hangs the **tag**: a small wooden plaque that shows the active cross's pollen. From the other
  end hangs the **lantern**: a glass jar that fills with the pollen's colour as visits add up.
- **Tiers read at a glance:** the wooden stake has twine bindings and a clay jar; copper has copper bands and a copper
  lantern cage that greens slightly; gilded has gold caps and a gold cage with a small crown finial.
- **Motion** (to the animation directive): the tag and lantern sway gently in the wind, more in rain; bees that land
  on the stake make the tag swing a little; when the cross completes, the lantern flashes, the tag spins once and
  settles, and sparks in the pollen's colour drift out over the area.

## 6. What changes in existing content

| Thing | Change |
|---|---|
| Cross Stake | Rebuilt (§2, §5). The old models and textures are deleted. Existing placed stakes become wooden stakes |
| Bloom, Charged, Warding, Sovereign Pollen | Kept; new art from the quality pass |
| The four cultivar crops, flowers and bees | Kept; they gain the Stage 3 job |
| Resins, Nursery Wax, Wardweave | Kept, new art; Nursery Wax gains a use (Royal Jelly) |
| Crown Sigil recipe | Uses Royal Jelly instead of a second Royal Resin |
| The 27 bees | Kept; their own looks are a later batch of the quality pass |
| Stormforged gear | Kept as the final reward; light art adjustments as agreed |
| Field guide | Rewritten as one section per stage (§8) |

Nothing is removed outright; old save data keeps working.

## 7. Full list of new content

Blocks (6): Garden Skep, Cross Stake (rebuilt; copper and gilded are block states, not new blocks), Nectar Still,
Pollen Mister, Queen Cradle, plus the Wildflower patches use vanilla flowers.

Items (about 20): Pollen Brush, Beekeeper's Lens, Dewdrop Pollen, Ember Pollen, Wildflower Mix, 4 nectars, Royal
Jelly, Queen (one item, the species stored inside it, with a tinted icon per species), 4 tonics.

New crosses: 2. New mechanics: garden skep fields, stake tiers and lantern, garden health, nectar feeding, the
mister, queens.

## 7a. How the machines are used (my call)

The Nectar Still, Pollen Mister and Queen Cradle have **no menus**. You use them in the world like a campfire or
cauldron: right-click to put things in or take them out, and the block shows what it holds (the comb in the pot,
pollen in the mister's hopper, the bee under the dome). Hoppers can feed them and take their output, so they can be
automated without extra screens. The still's recipes (nectars, Royal Jelly, tonics) show in JEI.

## 8. The field guide and JEI

- One section per stage, in plain words, each opening with "what you get from this stage" and its hands-on moment.
- The eye-icon 3D holograms (which the owner likes in this book) show: a starter skep field, a stake setup per cross,
  a health-4 garden, the apiary corner.
- JEI gets an information page for anything a recipe can't show: garden health, the stake tiers, the skep, the
  mister, queens.

## 9. Build order

| Phase | Contents | Proof before moving on |
|---|---|---|
| A. Design approved | This document, the stake look picked | The owner's yes |
| B. Stages 1 and 2 | Brush, skep, lens, rebuilt stake with tiers and lantern, 2 new crosses, field guide sections | Bench checks for counts and visits; the owner plays it on his PC |
| C. Stage 3 | Garden health, blooms on crops, Wildflower Mix | Bench numbers; PC look |
| D. Stage 4 | Nectar Still, nectars, Pollen Mister | Bench; PC. Industry speed-up added once Industry's shafts exist |
| E. Stage 5 | Royal Jelly, Queen Cradle, queens, tonics, Crown Sigil change | Bench; PC |
| F. Finish | Quest chapter (if agreed with Main), JEI pages, full art pass | Owner's play-through |

Each phase: previews of every new texture and model first, then code. Duet commits to its work branch and updates the
sync board; Main builds, releases and bumps the version. PC testing is asked for ahead of time.

## 10. Left to the builder

- Exact recipes for each new item (shown to the owner as crafting-grid images before they're written).
- Exact visit counts and timings beyond the starting values here; all go in the settings file.
- Model and texture details within the look the owner approves.
