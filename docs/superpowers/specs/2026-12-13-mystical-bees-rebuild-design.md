# Mystical Bees, rebuilt (design, 13 Dec 2026)

Status: **draft for the owner's approval.** Nothing here is built. Board task #193 grows into this: Duet owns the
design, art and code; Main builds, releases and bumps versions. This replaces the earlier five-stage draft
(`2026-12-13-mystical-bees-full-addon-design.md`, deleted), which the owner set aside to start from scratch.

## 0. What the owner asked for (13 Dec, his words)

> "what i really want, is for these two mods to be interlinked and work together, bees helping pollinate and provide
> more, and new essence, changing things like growth time and maybe even crop health and stuff. i want the bees to
> have new additions and uses, newer bees that combine well and progression that feels worth it, with new armor and
> tool and machines even, honestly even things that stretch beyond just these two mods, adding things that can make
> tinkers more interesting and fun, irons spells, ars, create and even base minecraft. it like quark, and
> supplementary they add so many useful and fun quality of life changes and additions, this is that mod. making two
> mods feel unified and engaging. making other mods feel connected and alive. and fun to explore with a challenge that
> makes really hard long term goals super worth it when you get there."

On the proposal that followed:

> "sounds good enough, keep the storm gear though, i think its really cool and like the way it works and looks. my
> friend really likes the idea of multiple sets based on different elements having different uses. giving you a
> "path" to go down if you choose, or you could make them all! giving the mod more reason to be used. this needs to be
> the BEST gear in the game, but also the hardest to get, you shouldnt feel unkillable, but extremely difficult to be.
> especially with really hard modded bosses like T.O bosses"

Earlier answers that still hold: players spend their time on "a mix of both" (tending a garden early, a few simple
machines late), and machines run "faster with Industry" (they work alone, and faster on rotation).

Standing rules for everything below:
- Informational text (field guide, tooltips, JEI pages, quests) is written plainly, not in a medieval voice.
- Animations follow `docs/animation-directive.md`.
- Art is researched first, hand-drawn, checked at true size and shown as a preview before it goes in. Rejected art is
  redrawn from scratch.
- Previews and questions go to the owner; no executive decisions on his behalf.
- Replaced code and files are deleted, not kept.
- Wrench logic: before adding a block or item, check whether something the player already has can do the job. Here
  that means never rebuilding what Mystical Agriculture (MA) or Productive Bees (PB) already has.

## 1. Intent

**One sentence:** your bees and your magic crops become one living garden, and that garden powers the strongest gear
in the pack.

Today MA crops and PB bees sit side by side and barely notice each other. Mystical Bees makes them depend on each
other: bees make crops grow better and give more, crops feed bees new pollen, and the two together make things
neither mod can make alone. Around that core sit small, useful additions in the spirit of Quark and Supplementaries,
and light links that make Tinkers', Iron's Spells, Ars Nouveau, Create, The Bumblezone and vanilla feel connected to
the garden.

**What success looks like**
- A player with both base mods would add Mystical Bees for what it adds, not only for the bridge.
- The first time a crop goes from plain to Thriving with bees around it, the player sees it and understands why.
- A player chooses an elemental path, works toward it for a long time, and the day the set is finished feels earned.
- Wearing a finished set makes hard bosses beatable with skill, never trivial.

**Goals**
- Bees and crops affect each other in ways you can see in the world.
- New bees that combine well, new essences that only the garden can make.
- Progression that follows MA's tiers from Inferium to Insanium, each tier adding one new idea.
- Elemental gear paths, with Storm as the first, as the pack's best and hardest gear.
- A few small machines that run alone and run faster on rotation.
- Optional links to other mods, each only active when that mod is installed.

**Non-goals**
- A machine mod. Industry and Create are the machine mods; ours stay few and garden-shaped.
- Replacing what the base mods do: PB's centrifuge, breeding, incubator, bee cage, genes and hives; MA's infusion
  altar, harvester, growth accelerator and watering cans. We feed into these instead.
- A bee genetics screen. PB already has genes.

**Anti-goals (a failure even if it works)**
- Making existing MA farms worse for players who never touch bees, unless the owner chooses that (question Q3).
- Grinding: waiting a long time for a percentage with nothing to do or see.
- Items whose only use is crafting the next item.
- Gear that makes the wearer unkillable.

## 2. The core: bees and crops together

Each rule fits in one sentence of the field guide.

### 2.1 Crop health

Every MA essence crop has one of three health states. The state shows on the crop itself.

| State | How it looks | What it does |
|---|---|---|
| Wilting | crop leans and greys slightly, a few falling-leaf particles | grows slower, never gives bonus essence |
| Healthy | MA's normal crop | MA's normal behaviour, unchanged |
| Thriving | faint golden shimmer, a bee or two drifting over it now and then | grows faster, better chance of bonus essence |

How a crop's state changes:
- **Pollination raises it.** A bee visiting a grown-enough crop moves it one step toward Thriving.
- **Variety raises it.** A crop with at least three different crops nearby stays Thriving longer.
- **Neglect lowers it.** A crop no bee has visited for a long time slowly falls back to Healthy.
- **Crowding** (one crop planted in a large block of the same crop) is the only way to reach Wilting. Whether this
  exists at all is the owner's choice (Q3), because it would slow down existing farms.

First numbers, to be tuned on the bench: Thriving grows about 50% faster and adds a 10% bonus-essence chance on top
of everything else; Wilting grows about 30% slower. A crop stays Thriving for about 10 minutes after its last visit.

How the state is stored: in a per-chunk record, like the current pollination data (`PollinationData.java`), so MA's
crop blocks are not changed. The shimmer and lean are particles and a client-side tint where MA's crops already use a
tint, so no texture of MA's is replaced.

### 2.2 Bees tend crops

- Any bee (vanilla or PB) visits nearby MA crops and pollinates them (this exists today within 6 blocks).
- **The matching bee bonus stays:** the bee that matches a crop's essence gives the extra essence it gives today
  (45/40/35/30/25% by tier).
- **Matching bees also make crops Thriving faster** (two steps per visit instead of one).
- Vanilla bees help vanilla crops too: a pollinated wheat, carrot, potato, beetroot or melon/pumpkin stem grows faster
  for a while. No health states for vanilla crops, so vanilla farming stays simple.

### 2.3 Crossing: new essences

When a bee pollinates a Thriving crop right after another kind of Thriving crop, there is a chance a **hybrid seed**
drops between them. Hybrids are new crops with new essences that MA does not have. Each hybrid has a use the player
can see before they start chasing it (in the field guide and JEI).

The four existing cultivars become the first hybrids, and new ones are added for each elemental path:

| Hybrid | Parents (first idea) | Used for |
|---|---|---|
| Honeybloom | Inferium + any flower crop | early bees, Apiarist gear, Bloom Pollen |
| Wardlace | Iron + Obsidian | defensive gear parts, the Bastion path |
| Stormbloom | Air + Redstone | the Storm path (exists today) |
| Cinderbloom | Fire + Nether | the Ember path |
| Tidebloom | Water + Prismarine | the Tide path |
| Stonebloom | Earth + Deepslate | the Bastion path |
| Crownflower | two Thriving hybrids under the Grand Apiary | the Crowned Essence every finished set needs |

**Honeybloom keeps its infusion recipe** (my call): it is the first hybrid and Apiarist gear needs it at Prudentium,
so the early game never depends on a chance drop. Every later hybrid is found by crossing first; the Grafting Press
(section 5) then makes it reliable. The other cultivars' infusion recipes are removed.

Parents are placeholders: each pair is checked against MA's real crop list (with Agradditions and Adaptations) when
the plan is written, so every pair is plantable in this pack.

Where crossing happens is a question for the owner (Q4): in the open field between neighbouring crops, or on the
Cross Stake as today.

### 2.4 New bees that combine well

- **Elemental bees.** Air, Earth and Fire bees already exist in our list; a Water bee is added. Each gets a clear
  job: it makes the matching elemental crop Thriving fastest, and it carries the pollen for that element's hybrid.
- **Cultivar bees** (one per hybrid, four exist today). They are bred through PB's own breeding (our existing
  `bee_breeding` recipes), so no new breeding block.
- **Bee pairs.** A PB hive that holds a matched pair of bees sometimes makes a **synergy comb**. Synergy combs open in
  PB's own centrifuge (our existing `centrifuge` recipes) into materials nothing else makes. First pairs:

| Pair | Comb | Gives |
|---|---|---|
| Fire + Water | Steam Comb | Steam Wax: fuels the Nectar Still, Create/Industry link item |
| Air + Redstone | Charged Comb | Charged Pollen (Storm path) |
| Earth + Iron | Ore Comb | Ore Dust: small chance of extra metal essence when sprinkled |
| Nature + Water | Moss Comb | Garden Moss: makes a crop count as "varied" for health |
| Fire + Nether | Ember Comb | Ember Resin (Ember path) |
| Water + Prismarine | Brine Comb | Tide Resin (Tide path) |
| Earth + Deepslate | Bedrock Comb | Stone Resin (Bastion path) |

The full list of 23 existing bees is reviewed in the plan: each one either gets a job here or is removed.

## 3. Progression

Each MA tier adds one new idea, so nothing arrives all at once.

| MA tier | New idea | The moment |
|---|---|---|
| Inferium | bees pollinate crops; Thriving | first golden shimmer on your farm |
| Prudentium | Apiarist gear; matching bees | bees stop stinging you and follow you through the farm |
| Tertium | crossing; hybrids beyond Honeybloom | a seed you've never seen drops between two crops |
| Imperium | bee pairs and synergy combs; small machines | the centrifuge gives something new |
| Supremium | elemental hybrids; first elemental set parts | you pick your first path |
| Insanium (Agradditions) | the Grand Apiary; Crowned Essence; finished sets | the whole garden glows, and a set is finished |

Without Mystical Agradditions installed, the Insanium step falls back to Supremium (my call: the pack has
Agradditions, but the mod should still work without it).

## 4. Gear

### 4.1 Apiarist gear (mid game, utility)

A four-piece set made from Honeybloom and wax, upgraded through the tiers with MA essences at a Smithing Table.

- Bees never attack the wearer (any piece).
- Looking at a crop shows its health state and how long it stays that way (helmet).
- With all four pieces, up to three of your bees follow you and pollinate crops you walk past.
- At the last upgrade, those bees also sting things that attack you (small damage, a short poison).

It is not combat armour: its defence stays around iron. It is the tool that makes the garden work.

### 4.2 Elemental sets (endgame, the paths)

Each element is a "path": a full armour set, a signature weapon and one utility item, each with a clear use. A player
can finish one path, or work toward all of them.

| Path | Element | Role | Signature (first ideas) |
|---|---|---|---|
| **Storm** | Air | crowds and bursts | exists: lightning on hit and when struck, chain lightning, Thunder Bell knockback, shield Bulwark, longbow and Stormcharged Arrows |
| **Ember** | Fire | steady damage | hits build heat; at full heat the next hit erupts; immune to fire and lava; a flame dash |
| **Tide** | Water | healing and movement | heals a little after each hit taken, more in rain or water; fast swimming; a returning trident-like weapon |
| **Bastion** | Earth | holding the line | a stone shell that absorbs one big hit then recharges; a ground slam that stuns; cannot be knocked back |

**The Storm gear stays as it looks and works** (owner, 13 Dec). Its recipe chain moves to the new progression (Crowned
Essence instead of the current parts where they no longer exist), and its numbers are measured against the bosses
(4.3). Any change to its numbers is shown to the owner before it goes in.

**Rules shared by every path**
- A set's bonus needs all four armour pieces. Pieces from two paths never combine their bonuses.
- Every strong effect has a cooldown, shown on the item's bar, so it can be timed and missed.
- Each path's last step needs its element's hybrid essence, Crowned Essence from the Grand Apiary, and a trophy from a
  hard boss of a matching theme (Q2 names the bosses). This is what makes the sets the hardest gear to get, and it
  sends players into the rest of the pack.
- Sets are unbreakable, like Storm today, so the long road isn't undone by repairs.
- Sets keep three MA augment slots, like Storm (my call, so all paths work the same way). The bench tests in 4.3
  include the strongest augment loadouts.
- How much each new path contains (Storm's full kit of armour, five tools and weapons, arrows and the Thunder Bell, or
  armour plus one weapon and one utility item) is question Q5.

### 4.3 Balance: best in the pack, never unkillable

Benchmarks in this pack today (from the configs in `overrides/config/traveloptics/`):
- The strongest Traveloptics armours are set to 6/11/9/6 defence (32 total) with 4 toughness per piece.
- Traveloptics' Nightwarden takes at most 20 damage per hit, and several of its attacks deal a share of the player's
  maximum health. Bosses like this already stop flat defence from making anyone unkillable.
- Stormforged today: 8/15/12/9 defence (44), 6 toughness per piece, +4 health, 25% knockback resistance and 15% magic
  resistance per piece, built-in Protection V and Blast Protection V, unbreakable.

Rules for every set:
- **Defence ceiling:** raw defence and toughness sit a little above the best boss armour in the pack, not far above
  it. The sets are better because of what they do, not because of bigger numbers.
- **Damage that ignores armour still lands.** No set reduces a boss's share-of-health attacks below about half.
- **Resistances, not immunities**, except each set's own element (Ember ignores fire, Tide never drowns).
- **Measured, not guessed.** Before release each set is tested on the bench against the hardest bosses in the pack
  (Traveloptics, L_Ender's Cataclysm, Bosses of Mass Destruction and others the owner names): how many hits a full set
  survives, and how long a fight takes. The numbers go in `tools/bench/` and to the owner.

The pack runs AttributeFix and Apothic Attributes, which lift the armour cap and change how armour and Protection
reduce damage, so raw totals (44 against 32) don't show how much damage a set really stops. Storm is therefore
measured first, by how many hits a full set survives against each boss. If it lands above the ceiling, the owner sees
the numbers and decides before anything changes (the owner allowed "slight adjustments" on 13 Dec, but this is a set
he likes).

## 5. Small machines

Three machines, each placed in the garden and used in the world: right-click to load, hoppers and pipes can feed and
empty them, and no menu screen (my call: carried over from the earlier builder check, and it keeps them small).
Each runs on its own, and runs faster when given rotation from Create or, once Industry's rotation is built, from
Storage and Industry.

| Machine | What it does | Why it exists |
|---|---|---|
| **Pollen Mister** | spends pollen to keep every crop in its range Healthy, and Thriving when it has rare pollen | big farms without a bee on every block |
| **Nectar Still** | honey + essence → tonics: crop tonics (splash on crops for an instant Thriving) and player tonics (short buffs tied to the essence) | gives honey and essence a use beyond crafting |
| **Grafting Press** | two seeds + pollen → the hybrid seed they cross into, every time | late-game reliability once a hybrid has been found by chance once |

Each machine shows its state in the world: the Mister puffs pollen, the Still bubbles and glows by its tonic's
colour, the Press's plates come down with weight. All follow the animation directive.

## 6. The Grand Apiary (the long-term goal)

A multiblock hive built from frames of every essence tier (Inferium up to Insanium), comb glass and a Crown Hive core.
It shows in the field guide with the 3D hologram eye, like the Mystical Bees book does today.

When it is built and stocked with bees:
- Every crop within its range (about 16 blocks) is always Thriving.
- It turns two Thriving hybrids into Crownflower, and Crownflower into **Crowned Essence**, the essence every finished
  set needs.
- It looks like the payoff: bees circling in a slow loop, the comb glass filling with light as it works.

## 7. Links to other mods (each only when that mod is installed)

These are first ideas. Each mod gets its own short design round with the owner after the core and gear are built.

| Mod | Link |
|---|---|
| Tinkers' Construct | a honey-based material and a **Swarm** modifier (hits sometimes send bees at the target) |
| Iron's Spells | a **Bee Swarm** spell scroll, and hybrid essences as spell-crafting reagents |
| Ars Nouveau | a **Pollinate** glyph that raises crop health in an area |
| Create | honey and tonics as fluids; deployers can use the pollen brush; machines run on rotation |
| The Bumblezone | hybrid seeds as rare finds there; the Bee Queen trades for our rarest pollen |
| Vanilla | bees help vanilla crops (2.2); small touches in the spirit of Quark and Supplementaries, picked in their round |

## 8. Existing content

| Today | Plan |
|---|---|
| Matching-bee bonus, bees visiting crops | kept as the base of 2.2 |
| Stormforged gear and Thunder Bell | kept as the Storm path; recipe chain moves to the new progression |
| Four cultivars, their flowers and bees | kept as the first hybrids |
| Bloom Pollen, Charged/Warding/Sovereign Pollen | kept where 2.3 and 2.4 use them, removed where they don't |
| Resins, Nursery Wax, Wardweave, Royal Seal, Crown Sigil | each kept only if the new progression uses it; the rest deleted |
| Cross Stake | depends on Q4 |
| 23 bees | each given a job or removed (2.4) |
| Field guide and quest chapter `44_storm_and_pollen` | rewritten for the new progression, plainly worded |

**Existing worlds** (my call): items that keep a role keep their id. Items that are removed are remapped when a
world loads to a small refund of what made them (essence or honey), so nobody's chest fills with missing items. If
the Cross Stake is removed, placed stakes drop their materials.

The materials art preview from earlier today stays on hold until this design settles which materials survive.

## 9. Dependencies

- Mystical Agriculture: required.
- Productive Bees: depends on Q1. Today `mods.toml` marks it optional, but bee pairs, cultivar bees and the Grand
  Apiary all run on PB.
- GeckoLib: required, for bee and machine animations (my call; the pack already has it).
- Mystical Agradditions: optional, with the Supremium fallback (my call).
- Every mod in section 7: optional.

## 10. Build order

1. Crop health and bees tending crops (2.1, 2.2), with the field guide pages. Shown to the owner in game before more.
2. Crossing and the first hybrids (2.3), bee jobs and pairs (2.4).
3. Apiarist gear, the three machines.
4. The Grand Apiary.
5. The Ember, Tide and Bastion paths, one at a time, each with art previews first; Storm's recipe chain moved.
6. Balance testing against the bosses (4.3).
7. One short design round and build per mod link (section 7).
8. Quests and field guide finished.

Each step ends with art previews and a test on Colten's PC (asked first), and Main builds and releases.

## 11. Questions for the owner

- **Q1.** Is Mystical Bees only for this pack, or should it also work in other packs (like Storage and Industry)? If
  other packs, it needs fallbacks wherever it relies on Productive Bees or a boss from another mod.
- **Q2.** "T.O bosses": is that Traveloptics? I'll propose which boss each path's trophy comes from when we get there.
- **Q3.** Should crowding exist (Wilting), or should bees only ever add, so existing farms never slow down?
- **Q4.** Should crossing happen in the open field, or keep using the Cross Stake?
- **Q5.** Should each new path be as big as Storm (armour, five tools and weapons, arrows, a bell), or armour plus one
  weapon and one utility item?
- **Q6.** Are Air, Fire, Water and Earth the right four paths, or are there other elements you want?
