# Handoff: Book of Dragons obedience and team friendliness (board #209), 19 Dec 2026 23:05, Main

Owner, 19 Dec 22:45: tamed Book of Dragons dragons "do not listen when using the rattle staff and make choices on
their own, also they are hostile to friendly ... they should be obedient and friendly to anyone on your team, fully
from the jump."

## Cause (read from the 1.4.2 / Fauna Engine 1.3 bytecode)
- Obedience is a score per dragon: baseline 0.3, pulled down by fear, hunger, anger and tiredness
  (`data/bookofdragons/fauna/mind.json` "obedience"). Orders go through `CommandComponent.willfulnessObeys`.
- The Rattlestaff (`CommandComponent.orderFromStaff`) refuses outright when `FaunaMind.threatFear() >= 0.5`.
- `FaunaBase.isFriendlyTarget` counts only the owner, riders and the owner's other dragons. Teammates are strangers
  to the dragon's mind (warned off, chased, fought).
- The staff only commands dragons the user personally owns (`DragonBase.isOwnedBy`, three call sites).

## What was built (Buddies 1.33.0, branch `main-session/dragon-teamwork`)
- `team/TeamRule` + `team/Teams`: the approved team rule (FTB Teams party, else `/team`, else just you). Test:
  `tools/bench/javatest/run_team.sh` (9/9).
- `compat/dragons/DragonTeamwork` (registered only with Fauna Engine installed): once a second for tamed dragons,
  `FaunaMind.forceComply(1)` (the engine's own hook: obedience = forced value, penalties skipped), and calming
  (`SocialBook.soothe`/`habituate`) toward the owner, teammates within 96 blocks and the team's pets within 32.
  Safety nets: cancel target changes to, and damage dealt to, the team and their pets.
- Mixins: `DragonCommandMixin` (no fear refusal on the staff; tamed dragons pass willfulness),
  `FaunaFriendlyMixin` (team counts as friendly), `RattlestaffTeamMixin` (teammates can aim, bind and command).
- Config `config/aof_buddies-dragons.toml`: alwaysObey, teamFriendly, teamCanCommand, protectTeam (all on).
- Bond levels are NOT changed: bond is also Book of Dragons' unlock progression (flight is owner-only). Ask the owner.

## Not verified
Nothing has run in game. Mixins are `require = 0`, so a miss is silent: check the log for mixin warnings naming
`aof_buddies.mixins.json`. Needs: owner + a teammate, staff orders while the dragon is scared, teammate near and
commanding. Teammates riding and whistle/GUI commands still owner-only (not changed).
Not released or installed: needs the owner's approval and an in-game test.
