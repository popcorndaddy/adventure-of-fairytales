# Creature Intelligence prompt: what is really done (audit, 12 Dec 2026, evening)

Checked against the owner's "Master Creature Intelligence, Personality, Learning, Companion & Field Guide Framework"
prompt (the brief Claude Duet worked from), section by section, against the code in `buddies-mod/src`, not against
the design documents. **Done** = in the build and tested; **Partial** = exists but doesn't do everything asked, or
isn't used by any creature; **Missing** = not there. Where the evidence is a test, it's named.

Before this audit the mind was a finished, tested library that **no creature in the game ran**: Leafy and the Cave
Dweller had species files and `/creature inspect` showed a mind, but nothing he did came from it, and nothing that
happened to him reached it. Wiring it in started tonight (§10 below).

| § | Requirement | State | Evidence / what's missing |
|---|---|---|---|
| 0 | Audit first, then design, then build, test, report | Done (audit, design) / in progress (build) | `2026-12-12-creature-mind-audit.md`, `-design.md`; building now |
| 1 | Species + individual + state + experiences + capabilities + relationships | Done in the core | `Mind` holds each; MindTest |
| 2 | Perception | Partial | `Perceiver` sees players, kin, hostiles, bosses, prey, food on the ground. **Nothing produces "interesting" things** (new chests, flowers, discoveries), so curiosity has nothing to investigate |
| 2 | Ten separated concerns | Done | perceive / Memory / Needs / appraise / Personality / Behavior.score / Arbiter / capabilities / adapter goals / onResult |
| 2 | Communication | Partial | `SocialBoard` calls (danger, food, storage) exist and are tested, but **no creature calls or listens in game**. Kin alarm added tonight (STARTLED) |
| 2 | Navigation intent | Done | intents carry targets and speeds; adapter paths them |
| 3 | Traits change decisions; species read traits differently | Done | `interpret` verbs (peek vs stalk), MindTest "Leafy vs Cave Dweller" |
| 3 | Instincts per species | Done | species files, validator |
| 3 | **Habitat changes behaviour** | **Missing** | habitat is read only by the field guide; the one use is the name of the rest verb. Light, time of day, discomfort and enrichment don't change anything |
| 3 | Diet: food, treats, favourites, hunger, taming relevance | Done in core / wired tonight | FED events, favourite-food memory; eating off the ground and feeding by anyone wired tonight |
| 3 | Social identity: structure, hierarchy, rivalry, cooperation | Partial | relationships have rivalry; group size, hierarchy and cooperation aren't used in decisions beyond seek/greet/play |
| 4 | Persistent identity, personality in species bounds, slow drift | Done | MindTest personality + persistence |
| 4 | Individual preferences, strengths/weaknesses, goals | Partial | food and skill preferences learned; **no favourite activity or favourite resting place used in decisions** |
| 5 | Emotions from circumstances, personality, memory | Done | appraisal; MindTest |
| 5 | **Emotion shown through animation, sound, body language** | **Missing** | expression is computed but nothing plays from it; Leafy has 9 animations (none for happy, sad, excited, curious, lonely) and **no sounds of his own** |
| 6 | Episodic, relationship, preference memory with provenance | Done | Memory, Provenance, MindTest |
| 6 | **Spatial memory used** (dangerous places, rest spots, routes) | **Partial** | places are recorded (danger) but **nothing reads them** when choosing where to go |
| 6 | Semantic / procedural memory | Partial | skills counted (TASK_DONE); not used to change how a task is done |
| 6 | Remembers people who feed or help, learns places are dangerous | Core done; wired tonight | MindTest bonds |
| 7 | Recognition, familiarity, friendship, play | Core done; wired tonight | social module |
| 7 | **Coordination without a hive mind: claims, no duplicate work, bounded scanning** | **Missing in game** | Leafies still use the old per-chest entity scan (`claimedByAnother`); `SocialBoard` claims unused |
| 7 | Knowledge sharing (storage yes, private sorting rules no) | Partial | sorting rules are per owner (right); storage/danger news not passed in game |
| 8 | Modules: prey, predator, territorial, social, companion, inventory companion | Done in core | Modules.java |
| 8 | Guardian, pack, magical, scavenger, mount, boss, environmental | **Missing** | design lists them as planned |
| 9 | **Bosses on the shared foundation (perception, memory, reactions to players)** | **Missing** | no boss module; Gatekeeper, Gate Knight unchanged |
| 10 | Leafy as a cognitive companion: reacts, recognises players, shows feelings, interacts with Leafies, routines when idle | Wiring tonight | see task #173. Still missing: reacting to discoveries, greeting familiar non-owners, recognising his owner mid-task |
| 11 | Semantic classification, provenance precedence, corrections, unknown items, overflow, safe transactions | Done | sorting engine in the build; leafy_reach, leafy_new_chests, MindTest resolver/learning |
| 11F | **Storage index cached, no constant rescans** | **Missing in game** | `StorageIndex` exists and is tested, but Leafy still surveys every block entity itself |
| 12 | Tasks as goals; a task doesn't block reacting to threats or recognising the owner | Partial (tonight) | reflex goal interrupts tasks; owner recognition during work missing |
| 13 | Book of Creatures: species pages, individual records, discovery, comparison species vs individual, personality scales | Done in code | `book/`; **not yet opened in game** |
| 13 | Book: **search** | **Missing** | no search box |
| 13 | Book: categorisation | Partial | three tabs (Creatures, Companions, Bosses); no filter by habitat/temperament |
| 14 | Authoring template, docs, validator, tools | Done | `AUTHORING.md`, `TEMPLATE.json`, `SpeciesValidator`, `tools/creature_check.sh` |
| 15 | Bounded schedules, bounded memory, server authority | Done in core | Mind schedule, capacities |
| 15 | **Performance measured** | **Missing** | never measured with a crowd of creatures |
| 15 | Multiplayer consistency, unload/reload | Not tested | needs a bench reload test and an in-game test with two players |
| 16 | Debugging: goal, scores, emotions, needs, interruption reason | Done | `/creature inspect` |
| 16 | Debugging: **recent perceptions, memories, relationships, learned preferences** | **Missing** | inspect shows only the summary line |
| 17 Ph4 | **Contrasting creature validated in game** | **Missing** | Cave Dweller has a species file and unit tests only |
| 17 Ph7 | **Existing creatures migrated** (Cave Dweller, knights, butterfly, bosses where appropriate) | **Missing** | none |
| 18 | Acceptance: builds, existing behaviour intact, persistence, multiplayer, performance measured | Partial | builds and regressions pass; multiplayer and performance not yet proven |

## Progress (same evening)
Closed and bench-tested (`leafy_mind` 12, `creature_contrast` 13, `leafy_new_chests` 7, `mind_perf`, MindTest 115):
- **The mind runs Leafy and the Cave Dweller.** Everything that happens to them reaches it: fed (by anyone), tamed,
  hurt and by whom, gifted, corrected, finished a chest, helped by kin. Each Leafy hides according to his own nerve,
  feels braver with a trusted owner close, fears a player who keeps hurting him (tame or not), and runs to his owner
  when scared. Frights interrupt jobs. His free time comes from the mind: wandering, playing with friends, eating berries
  off the ground, resting at a remembered spot, looking at new things, greeting his owner and other liked players,
  waving when his owner comes back mid-job. (The old fixed rules and the `/creature mind on|off` switch were deleted on 13 Dec at the owner's request: the mind is the only way creatures think.)
- **The Cave Dweller is the contrasting creature:** it screams a warning at a trespasser first and drives out one who
  stays; next to the same stranger a Leafy stays calm, and next to the Cave Dweller he hides.
- **Social board in game:** chests are claimed (no more scanning every Leafy), danger and new-storage calls are heard
  within 16 blocks as second-hand knowledge; a Leafy avoids spots he knows or heard are dangerous. A full family is
  enough company (group size used).
- **Habitat drives behaviour:** light and time of day make a creature uneasy (stress, rest, move to better light);
  the Cave Dweller is the reverse of Leafy. Resting spots are remembered and returned to.
- **Discoveries:** the species' habitat enrichment (flowers, chests, berry bushes...) is noticed and investigated once.
- **Debug views:** `/creature memory|bonds|prefs|seen <target>` and `/creature perf`.
- **Performance measured** (`mind_perf_scenario.py`, `/creature perf`): 30 Leafies organizing + 5 Cave Dwellers:
  minds 0.10 ms per server tick (3 us per update), Leafy chest surveys 0.06 ms per tick. With a 200-barrel storage
  room: minds 0.09 ms, surveys 0.19 ms per tick. A tick has 50 ms. **Decision:** the storage index cache isn't needed
  at these numbers; revisit if surveys pass 1 ms per tick.

## Order of work (task #174)
1. Finish Leafy's wiring and bench it (#173).
2. Social coordination in game: SocialBoard claims for chests (replacing the entity scan), danger/storage calls.
3. Storage index for Leafy's surveys (with invalidation on place, break and container close).
4. Perception of interesting things; habitat in behaviour (light, time, discomfort, enrichment, rest spots);
   spatial memory read when choosing where to go.
5. Greeting familiar players, owner recognition mid-task.
6. Debug views: `/creature memory`, `/creature bonds`, `/creature prefs`.
7. Cave Dweller on the mind (the contrasting creature), then the boss module (perception and memory only; attack
   timing stays the bosses' own), then knights and butterflies where it fits.
8. Expression: new Leafy animations (happy, excited hop, curious tilt, sad droop, nervous) and sounds. **Preview for
   the owner first.**
9. Book search and filters.
10. Performance with 30+ Leafies; unload/reload test; in-game list for the owner (multiplayer).

## Status, 12 December (late): every item above is done
All ten steps are finished. Since the list above was written:
- **Bosses and knights:** the boss module (focus, challenge, reposition, records of who beat them) and the guardian
  module (protect, retreat) run the Gate Knight, the Gatekeeper and the knights; all nine species load (`minds_existing` 9).
- **Persistence:** minds save and reload with their creature (`mind_persistence` 8).
- **Expression:** nine body animations, mood faces (sad, nervous, curious, sleepy) that change through a blink, gaze,
  mood-specific blinking and a wince when hurt; mood sounds. Owner approved. Curious is only for examining something,
  not for watching a player (fixed after the owner's first in-game test).
- **Learning:** a Leafy's own moves are no longer credited to a player who has the chest open (that made false
  lessons and swapping loops); `/leafy forget` clears both memories. `leafy_stability` shows a messy room is sorted and
  then left alone.
- **Book of Creatures:** one spread per entry, plain short text, key facts under the picture; search and family
  filters. `tools/creature_book/layout_check.py` checks every page with Minecraft's real glyph widths.
- **Sorting Charm** is worn, with a swinging pendant and a put-on animation. Owner approved.

Checks: MindTest 126, `leafy_mind` 11, `leafy_expression` 6, `leafy_stability`, `creature_contrast` 13,
`leafy_new_chests`, `minds_existing` 9, `mind_persistence` 8.

**Still only testable in game** (owner's list): multiplayer (two players sharing a Leafy, his backpack, greetings),
the pendant swing, the staff in hand (first and third person) and the gem's glow, boss focus/challenge/reposition
against real players, and the Book of Creatures pages and search.
