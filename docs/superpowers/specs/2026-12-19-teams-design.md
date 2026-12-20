> **Status (19 Dec 2026):** APPROVED 19 Dec 21:37 by Colten ("yes"). Owner, 19 Dec 21:32: "everything should always be
> accessible to all players on your team regardless, nothing should be player based unless they are not on your team."
> A rule for all our mods (Buddies, Storage & Industry, Mystical Bees), now and later.

# Teams: everything belongs to the team

## The rule
Anything one of our mods saves or protects for "a player" belongs to that player's **team** instead. Teammates can
open, use, command, change and break each other's things exactly as if they had made them. Players outside the team
are kept out where something is protected (Ward sigil, Rune Core, Moonsilver channels, tamed companions).

## What counts as a team
1. **FTB Teams** (in the pack): its party is the team. Read through its API only when it's installed.
2. **Without FTB Teams:** Minecraft's own scoreboard teams (`/team`).
3. **Neither:** each player is a team of one, so single player and small servers work with no setup.

One shared helper (`Teams.same(a, b)`, `Teams.of(player)`) in each mod, so every feature asks the same question.
When a player joins or leaves a team, what they made goes with the team they were in, and their own new things go to
their new team. Nothing is ever deleted when teams change.

## What changes in what's already built
| Mod | Today (one player) | Becomes (the team) |
|---|---|---|
| Industry | Moonsilver channels belong to whoever tuned the crate | The team's channels: teammates' crates on the same colours share one inventory. Old worlds: a player's channels move to their team; if two teammates already used the same colours, both inventories are kept and merged as space allows, with nothing lost (the rest waits in the crate's unsure row) |
| Buddies | Only Leafy's owner can use the staff on him; crates are shown only to the owner's Leafies | Any teammate can command any of the team's Leafies and show them crates |
| Buddies | Only Bramble's owner can feed and command him; errands go to one player | Teammates share Bramble; letters still go to whoever they're for, but any teammate can call him |
| Buddies | A hired knight follows only the player who paid | The whole team can give him orders |
| Buddies | Book of Creatures pages unlock per player | Unlocked for the whole team at once (like FTB Quests' team progress) |
| Buddies | Story letters and the Adventure Book's boss pages unlock per player | Unlocked for the whole team (FTB Quests already shares its quest progress by team) |

## Everything new is built this way from the start
Rune Core and its storage, Core Keys, Assembler recipes and crafts, Ward sigils, seasoning
("made by" shows the team), plaques, Resonance blocks, Mystical Bees' breeding records.

## What stays personal
- **Pop-ups:** only the player who caused them sees them (owner, 19 Dec 21:33).
- **Your class (path), its ability and cooldown.** It's who your character is, so each teammate picks their own
  (owner, 19 Dec 21:36).

## Testing
Unit tests for the helper (FTB Teams present, vanilla teams, none); bench scenarios with two players on a team and
one outside it for every protected thing; a two-player check on the owner's PC.
