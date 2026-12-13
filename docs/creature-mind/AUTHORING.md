# Adding a creature to the Creature Mind

A creature's mind comes from one species file. Code is only needed for a new kind of behaviour or a special body
action. Start from `TEMPLATE.json` in this folder, save it as `data/<namespace>/aof_species/<name>.json`, run
`/reload`, then `/creature species check`.

## The 25 points every species answers
| # | Field | What to decide |
|---|---|---|
| 1 | `entity` | The entity type id this mind belongs to |
| 2 | `name` | The name shown in the Book of Creatures |
| 3 | `family` | A grouping for the book (woodland, underdark, ...) |
| 4 | `traits` | A [min, max] range for each of the 16 traits. Every individual is born inside each range |
| 5 | `interpret` | The verb this species uses for a trait (fear is "hide_in_pack" for Leafy, territory is "scream" for the Cave Dweller) |
| 6 | `instincts` | What it is at heart: prey, predator, territorial, hunting, curiosity, ... |
| 7 | `emotions` | The feelings it can have. Anything not listed never rises |
| 8 | `needs` | How fast each need grows per minute (0 to 1) |
| 9 | `habitat.biomes` | Where it lives (biome ids or #tags) |
| 10 | `habitat.time`, `light`, `elevation` | When and where it is comfortable |
| 11 | `habitat.rest`, `nest` | Where it rests |
| 12 | `habitat.discomfort`, `enrichment` | What bothers it and what it enjoys |
| 13 | `diet.type` | none, herbivore, carnivore, omnivore, insectivore, magical or mineral |
| 14 | `diet.primary`, `secondary` | Everyday food |
| 15 | `diet.treats`, `favorites` | What it gets excited about |
| 16 | `diet.harmful`, `taming` | What hurts it, what tames it |
| 17 | `social.structure`, `group` | solitary, pair, family, herd, pack, colony, swarm or flock, and group size |
| 18 | `social.shares` | The news it calls out to its own kind: danger, food, storage, home |
| 19 | `modules` | The behaviour sets it has (below). Nothing is inherited by default |
| 20 | `capabilities` | What its body can do (hide, sort, carry_backpack, fly, ...). `tamed_by_own_code` marks a creature tamed by its own code (hiring, carrots) rather than the companion module |
| 21 | `weights` | Optional tuning of a behaviour's inputs (`territory.radius`, `stalk.players`) |
| 22 | `guide.description` | One short paragraph for the book, written like a naturalist |
| 23 | `guide.danger`, `role`, `activity` | harmless / low / moderate / high / deadly / boss, its role, when it's about |
| 24 | `guide.tame`, `bonding` | How it's tamed and what bonding brings (shown once befriended) |
| 25 | `guide.abilities`, `strengths`, `weaknesses`, `facts` | Short lines for the book |

## Modules
| Module | Gives | Needs |
|---|---|---|
| (always) | wander, look around, rest (with an energy need), eat (with a hunger need), investigate (with the curiosity or exploration instinct) | |
| `prey` | hide (with the hide capability), flee, watch someone approaching carefully | the fear emotion |
| `predator` | stalk, attack, retreat when badly hurt | a hunger need, or it only hunts when angry |
| `territorial` | warn once, then drive out; patrol | a territory need for patrols |
| `social` | seek kin, greet friends, play | a social need |
| `companion` | follow, stay, greet the owner, run to the owner when scared | |
| `inventory_companion` | sort chests | `companion` and the `sort` capability |

A new module is Java: `Modules.register("id", species -> List.of(behaviours...))`. Each behaviour has a tier
(REFLEX, URGENT, TASK, NEED, IDLE), a score from 0 up that reads the mind (traits, feelings, needs, memories,
what it sees), and an intent for the body. Higher tiers win when they score above zero; within a tier the best
score wins, with a bonus for carrying on and for going back to interrupted work.

## Checklist before shipping a species
- `tools/creature_check.sh path/to/your_species.json` passes. It needs no Minecraft: it validates the file and prints the book page at each knowledge level plus a few wild individuals, so you can read how it comes across.
- If the creature has a GeckoLib model in this mod, rerun `BOOK_ART=/path/to/book-phase1 python3 tools/creature_book/export_assets.py` so the Book of Creatures gets its glimpsed sketch. Give a boss `"family": "boss"` so it goes under the book's Bosses tab.
- `/creature species check` shows no errors and no warnings you didn't expect.
- `tools/bench/javatest/run_mind.sh` passes (add a scenario for the new species: what should it do near a stranger, a hostile, its owner, its own kind?).
- `/creature inspect` on two individuals shows different traits, and their behaviour differs in the ways the ranges suggest.
- The book page reads well at each knowledge level (glimpsed, studied, befriended).
- Attacks deal damage from the entity's own hit timing, never from an animation playing.
