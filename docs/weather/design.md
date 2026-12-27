# AOF Weather: design (owner's brief, 26 Dec 2026)

Our own weather mod (`aof_weather`, folder `weather-mod/`), because no Forge 1.20.1 weather mod ties into Serene Seasons
while staying light. Owner's words: "this should feel like real weather but in minecraft, every single detail matters".

## Rules from the owner
- Tied to Serene Seasons: winter blizzards, spring and summer rainstorms, summer tornadoes, autumn fog and wind.
- Rare but "semi feared". Effects mild, leaning slightly toward looks, but they matter if you aren't prepared.
- Light on low-end PCs. A storm must never be able to crash-loop a save: every storm fades in over about 30 seconds after
  you join, effects have hard particle budgets, and a broken effect switches itself off instead of crashing.
- Tornadoes and dust devils throw players, mobs and loose items; they never break blocks.
- Lanterns sway within about 24 blocks (switch in the config, off on Low). Banners move with the wind.
- Its own config, like a true mod: presets, a switch per effect, frequency per storm. Not overcomplicated.

## How it works
- **Wind** (every dimension with weather): a direction and a strength that drift slowly, with gusts. Always on, gentle by
  default: leaves drift from trees, banners and lanterns move. Seasons set how windy it gets (autumn windiest).
- **Storms** are regional, not world-wide: each has a type, a centre, a radius, and drifts with the wind. It grows in
  slowly over 30 to 60 seconds so you can get ready, holds, and fades out; a whole storm lasts 2 to 3 minutes
  (owner, 26 Dec 20:38). Short storms form around you, a little upwind, and drift over. They're saved with the world. Only a few exist at once, near players.
  | Storm | Where | Season | What you notice | What it does |
  |---|---|---|---|---|
  | Blizzard | where it snows | winter (rare in late autumn / early spring) | white-out snow streaks, white fog, frost on the screen edges, cold breath, howling wind | slowly freezes you outside unless you wear leather/fur, stand near heat or get under cover |
  | Rainstorm | where it rains | spring, summer | heavy rain, dark sky, close grey fog, lightning flashes and thunder | shorter sight only |
  | High wind | anywhere | autumn, spring | leaves streaming across the land, gusting sound, banners and lanterns swinging hard | a light push now and then |
  | Sandstorm | deserts, badlands | any (summer most) | orange fog, sand streaming past, dust devils, tumbleweeds | slower and shorter sight outside |
  | Dust devil | deserts, badlands, savanna | summer, clear days and sandstorms | a small spinning column of sand | lifts and spins whoever it touches |
  | Tornado | plains, savanna, forests | late spring, summer, only during a rainstorm; very rare | a funnel from the clouds to the ground, debris, roar you hear from far | throws players, mobs and items; never breaks blocks |
- **Cold breath**: any player in a cold place (snowy biome, winter cold, blizzard) breathes small puffs.
- **Season line** under Xaero's minimap coordinates ("Early Winter"; tropical biomes show the wet or dry season).
- Commands (operators): `/aofweather status`, `start <storm>`, `stop`, `wind <degrees> <strength>`.
