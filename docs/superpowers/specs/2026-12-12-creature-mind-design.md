# AOF Creature Mind: framework design (Phase 2)

> **Status (16 Dec 2026):** IMPLEMENTED and RELEASED: the mind is the only way creatures think (the fallback switch was deleted 13 Dec). TESTED: MindTest 149 passed 16 Dec. Not VERIFIED IN-GAME. The approval date is not recorded here.

Date: 2026-12-12. Builds on `2026-12-12-creature-mind-audit.md`. Owner's prompt is the requirement.
Departments: game design, combat and bosses, animation, UI/UX, optimization, multiplayer, QA (Master Academy).

## 1. Shape of the system

```
Shared core (pure Java, com.aof.buddies.mind)          Minecraft adapter (com.aof.buddies.mind.mc)
  SpeciesProfile  <- data/<ns>/aof_species/*.json        SpeciesReloader (datapack reload)
  Personality (stable)   Emotions (fast)   Needs          MindGoal: one vanilla Goal that runs the brain
  Memory: episodic / relationships / places / prefs      Perceiver: bounded sampling -> Percepts
  Appraisal: percept + personality + memory -> emotion   MindNbt: Tree <-> CompoundTag
  Behaviours (from Modules) -> Arbiter (tiers+utility)   Capability goals (follow, hide, sort...) gated by the brain
  Learning (provenance-aware)   Social (claims, kin)      CreatureRecords SavedData + sync for the field guide
  Trace (why it did that)                                /creature debug command, F3-style overlay later
```

Each creature = **shared core + species profile + individual personality + current state + memories + modules +
relationships**. The 10 separations the brief asks for map to real classes:

| # | Concern | Class |
|---|---|---|
| 1 | perceives | `Percept`, `Perception` (filled by `mc.Perceiver`) |
| 2 | remembers | `Memory` (`Episodes`, `Relationships`, `Places`, `Preferences`) |
| 3 | needs | `Needs` |
| 4 | interprets | `Appraisal` |
| 5 | personality colours interpretation | `Personality` + species `interpret` weights used inside `Appraisal` and scoring |
| 6 | goals considered | `Behavior.score()` from each `Module` |
| 7 | goal chosen | `Arbiter` |
| 8 | capabilities | `Capability` flags the adapter grants (backpack, sort, melee, fly...) |
| 9 | execution | adapter capability goals (vanilla `Goal`s), driven by `Mind.current()` |
| 10 | learns from result | `Behavior.onResult()` → `Learning` / `Memory` |

## 2. Species profile (data-driven)

`data/aof_buddies/aof_species/leafy_traveler.json` (one file per species; Java modules named in it):

```json
{ "entity": "aof_buddies:leafy_traveler", "family": "sylvan",
  "traits": { "curiosity": [0.55, 0.9], "fearfulness": [0.5, 0.85], "sociability": [0.6, 0.95], ... },
  "interpret": { "curiosity": "peek", "fearfulness": "hide_in_pack" },
  "instincts": ["prey", "social_bonding", "curiosity", "resource_gathering", "escape"],
  "emotions": ["curiosity","fear","contentment","affection","excitement","loneliness","satisfaction","playfulness"],
  "needs": { "safety": 1.0, "social": 0.8, "energy": 0.4, "play": 0.5 },
  "habitat": { "biomes": ["#minecraft:is_forest","minecraft:meadow"], "time": "day", "light": [7,15], "rest": "under_leaves" },
  "diet": { "type": "herbivore", "primary": ["minecraft:sweet_berries"], "treats": ["minecraft:glow_berries"], "harmful": [] },
  "social": { "structure": "band", "group": [3,6], "hierarchy": false, "shares": ["storage_location"] },
  "modules": ["prey", "social", "companion", "inventory_companion"],
  "guide": { "danger": "harmless", "role": "forager", "tame": "berries, approached slowly", "facts": 3 } }
```

Trait ranges keep individuals coherent: an individual's traits are drawn inside the range with a bell-shaped spread,
seeded from its UUID (same creature = same personality after a reload, even if NBT is lost).
`interpret` lets two species read the same trait differently: a curious Leafy *peeks from cover*, a curious Cave
Dweller *stalks*, a curious dragon *circles overhead*. Behaviours read the trait **through** the species verb.

A `SpeciesValidator` rejects bad profiles at load (unknown trait, inverted range, unknown module, missing guide
fields) with one clear log line each, so authoring mistakes show up immediately.

## 3. Individual identity

`Individual`: UUID, species id, given name (optional), birth personality (16 traits, 0–1), current personality
(drifts at most ±0.15 from birth, slowly, only from strong repeated experience), emotional baseline derived from
traits, preferences, memories, relationships. Stored in entity NBT under `AofMind`; a copy of the record (for tamed
or named creatures) goes to `CreatureRecords` SavedData so the field guide can show creatures that are unloaded.

## 4. Emotions and needs

- Emotions: intensity 0–1 each, decay toward a **personality baseline** every state update (e.g. fearful creatures
  rest at a higher fear baseline). Only emotions the species lists exist.
- Appraisal rules turn percepts and events into emotion changes, scaled by traits and by relationship with the
  source: a threat raises fear × fearfulness × (1 − confidence), lowered if its trusted owner is close; the owner
  returning raises affection and excitement × sociability; a new item/place raises curiosity × curiosity.
- Needs rise at species rates and are met by behaviours (rest, eat, socialize, play, feel safe).
- Expression: the adapter maps the dominant emotion to GeckoLib animation choices and sounds (`Expression` enum:
  CALM, CURIOUS, EXCITED, AFRAID, CONTENT, LONELY, ALERT, PLAYFUL). Animations follow state, never timers.

## 5. Memory and learning

| Store | Bound | Retention |
|---|---|---|
| Episodes | 32 | importance-weighted decay; trivial repeats merge into one with a count |
| Relationships | 24 entities | LRU by last contact; familiarity, trust, affection, fear, rivalry (−1…1); slow decay of fear, slower of trust |
| Places | 16 | valence (danger…comfort), confidence; decays unless re-confirmed |
| Preferences | 64 | value + `Provenance` + confidence |

`Provenance`, strongest first: PLAYER_RULE > PLAYER_CORRECTION > PLAYER_TRAINING > OBSERVED > INFERRED >
INDIVIDUAL_START > SPECIES_DEFAULT > TEMPORARY. **A weaker source can never overwrite a stronger one.** A
correction replaces an older correction (the player changed their mind); inference never touches either.

## 6. Decisions: tiers + utility + hysteresis

Each module contributes `Behavior`s. Every decision pass the `Arbiter`:
1. Picks the highest **tier** that has a candidate above zero: REFLEX (flee, hide, defend) > URGENT (owner in danger,
   starving) > TASK (assigned jobs) > NEED (eat, rest, socialize) > IDLE (explore, play, wander).
2. Inside the tier, the best utility wins; utility = Σ(weight × input) from traits, emotions, needs, memories,
   relationships, plus a **commitment bonus** for the running behaviour (stops dithering) and a minimum run time.
3. A higher tier **interrupts**; the interrupted task is pushed on a short resume stack (depth 2) and resumed when the
   higher tier ends. So a sorting Leafy still hides from a zombie, then goes back to the chest.
4. The `Trace` keeps the last pass's candidates, scores and the reason for any interruption.

Schedule (bounded, jittered per creature so 30 Leafys don't think on the same tick):
- reflex check: on events (hurt, threat percept) + every 5 ticks (cheap);
- state update (emotions, needs): every 10 ticks;
- decision: every 20 ticks, or immediately after a reflex/interrupt;
- memory consolidation and drift: every 600 ticks;
- perception sampling: every 10 ticks near players, every 40 when no player within 48 blocks.

## 7. Social

- Relationship memory works for creatures too (by UUID).
- `SocialBoard` (per level, pure): task **claims** with expiry (replaces each Leafy scanning others), plus a shared
  "known storage" list. Kin share only what the species allows (`social.shares`): Leafys tell each other where
  storage is, never the owner's private sorting rules.
- Group behaviour: band members drift toward each other when lonely, greet familiar kin, avoid working the same chest.

## 8. Modules

Built now: `prey`, `predator`, `territorial`, `social`, `companion`, `inventory_companion`.
Planned: `pack`, `guardian`, `mount`, `magical`, `scavenger`, `boss` (perception + memory of players, phase intent;
attack logic stays the boss's own Java). Modules are opt-in per species; nothing is inherited by default.

## 9. Leafy's sorting, split

- **`ItemFacts`** (adapter builds it: id, namespace, tags, kind flags such as `enchanted_book`, `spellbook`,
  `placeable_food`, `potion`, `light_source`).
- **`SemanticClassifier`** (pure, rule table, tags first): fixes the named cases — enchanted books vs spellbooks,
  vanilla gems vs modded gems, placeable food is food, potions stay consumables, light sources by tag/kind.
  Items get a primary category plus secondary ones; unknown confidence → `unknown`.
- **`DestinationRules`** per owner (stored in `LeafyMemory`, now owner-scoped): item rules and category rules, each
  with provenance.
- **`DestinationResolver`** precedence: explicit item rule → item correction → explicit category rule → strong learned
  → species default → semantic category → nothing (keep / unsure row). Never a random chest.
- **Overflow**: target full → another storage with the same rule or label → same category theme → same family →
  hold (never an unrelated chest). No circular moves: a stack never goes to a chest it was taken from this trip.
- **Unknown items**: kept in the pack or the crate's unsure row; the player's next deliberate placement becomes a
  PLAYER_TRAINING rule.
- **Transactions**: unchanged `move()` code (simulate, then commit, return the remainder).
- **Storage index**: one per level, cached; invalidated by block place/break and container close; Leafys read it.

## 10. Persistence and networking

- Entity: `AofMind` compound (traits, emotions, needs, memory, prefs, trace off). Versioned (`v:1`).
- `CreatureRecords` (SavedData): records of tamed or named creatures, keyed by UUID, owner-indexed.
- `LeafyMemory` v2: per owner; old world-level homes migrate as PLAYER_TRAINING rules under a "legacy" owner that
  every owner reads below their own rules.
- Network: one channel `aof_buddies:mind`, two packets: `RequestRecords` (client opens the book) → `Records`
  (owner's creatures, compact). Expression state rides one `SynchedEntityData` byte. Nothing streams per tick.

## 11. Book of Creatures

A dedicated **Book of Creatures** item and screen (not inside Patchouli, which can't show live individual data):
- Species tab per registered profile, automatic from the species registry; text generated by `FieldGuideWriter`
  (pure) which turns trait ranges, habitat, diet and instincts into field-journal prose ("Shy with strangers, but
  quick to trust a patient hand"). Sections unlock as the player observes (seen, fed, tamed, watched it hide...).
- Individuals tab: each of the player's creatures with a personality sheet comparing it to its species ("The species
  is curious; this one is unusually cautious"), bond, favourite foods, learned behaviours, notable memories.
- Look: parchment, ribbons, page turns, live model; matches the planned Adventure Book style.

## 12. Authoring contract

`docs/creature-mind/AUTHORING.md` with the 25-point template from the brief, a JSON template, an example module,
the validator, and a checklist Claude follows whenever asked for a new creature.

## 13. Testing strategy

- Pure core: unit tests + **scenario simulations** in `tools/bench/javatest` (run here, every commit):
  Leafy vs Cave Dweller in the same scenario must choose different behaviours; two Leafys with different
  personalities must differ; sorting precedence, corrections, overflow, unknown items, provenance, persistence
  round-trip, bounded memory, schedule load.
- Adapter: compile + link check on the PC toolchain, then bench server scenarios, then the owner's in-game check.

## 14. What can be built where

| Part | Here (cloud) | Needs PC toolchain |
|---|---|---|
| Core, sorting logic, field-guide writer, validator, tests | yes, compiled + tested | – |
| Species JSON, docs, authoring toolkit | yes | – |
| Adapter (goal, perceiver, NBT, reload, commands, network, screen) | written | compile, link check, bench, in-game |

Adapter code lives in `buddies-mod/src-pending/` until it compiles, so the mod's normal build keeps working.
