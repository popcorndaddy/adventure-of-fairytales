# Sound credits

Every sound in our mods, where it comes from and its licence. Our sounds are built from these sources by
`tools/sound/design.py`; the raw packs are in `assets-src/sound-library/`.

| Mod | Sound | Built from | Source | Licence |
|---|---|---|---|---|
| Storage & Industry | Press stamps | impactMining_000, impactMetal_heavy_000 | Kenney, Impact Sounds | CC0 |
| Storage & Industry | Press lifts | drawKnife3 | Kenney, RPG Audio | CC0 |
| Storage & Industry | Crate lid opens | metalClick (RPG Audio), impactPlate_light_000 (Impact Sounds) | Kenney | CC0 |
| Storage & Industry | Crate lid shuts | impactPlate_medium_002 (Impact Sounds), metalLatch (RPG Audio) | Kenney | CC0 |
| Storage & Industry | Tuning Fork rings | impactBell_heavy_000 | Kenney, Impact Sounds | CC0 |
| Buddies and Bosses | Welcome fanfare (`welcome/fanfare.ogg`) | Our own score (`tools/sound/welcome_fanfare.py`) played with the Fluid R3 GM instruments | Frank Wen, Fluid R3 GM, via gleitz/midi-js-soundfonts | CC BY 3.0 |
| Storage & Industry | The twelve Music Cylinder songs (`sounds/music/*.ogg`) and the Kettle's whistle | Our own tunes (`tools/industry_art/rework/batch9/cog.py`, `starlit.py`, `songs.py`) played with the Fluid R3 GM soundfont through FluidSynth | Frank Wen, Fluid R3 GM (Debian/Ubuntu package `fluid-soundfont-gm`) | MIT |

## Sources
- **Fluid R3 GM** soundfont file as packaged by Debian and Ubuntu, Copyright (c) 2000-2002, 2008 Frank Wen, MIT licence: full text in `/usr/share/doc/fluid-soundfont-gm/copyright`, copied to `industry-mod/res/licenses/FluidR3_GM.txt`.
- **Fluid R3 GM** soundfont by Frank Wen, per-note recordings from https://github.com/gleitz/midi-js-soundfonts, CC BY 3.0 (https://creativecommons.org/licenses/by/3.0/).
- **Kenney**, Impact Sounds and RPG Audio, https://kenney.nl, CC0 1.0 (https://creativecommons.org/publicdomain/zero/1.0/).

## AOF Weather
Wind, gust, blizzard, sandstorm and tornado sounds are our own, made from filtered noise by `tools/weather_art/sounds.py`.
