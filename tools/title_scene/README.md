# Campfire title screen (#208): preview renderer
Run from a work folder holding these scripts, everything in `art/`, `skin.png` (any 64x64 player skin, slim arms) and
`tbl/` (Ice and Fire's `lightningdragon_*.tbl` flight poses, read from the installed jar). The skin and the `.tbl`
files are not committed.

- `gcc -O3 -march=native -ffast-math -shared -fPIC -o r.so r.c -lm`
- `python3 comp.py still 9.9` (one moment), `python3 comp.py run 0 2 a0.mp4` (half the loop), `sheet.py` (contact sheets)
- `clean.py`, `prep.py`: paint the old logo, figure, dragon and flames out of the owner's picture (LaMa) and make the
  skyline mask. `logo.py`, `logo2.py`: cut the stone logo out of `create_world_background.png`.
- `player.py`: the player model with elbows, knees and a curving back. `acting.py`: the beat sheet, as eased tracks.
- `comp.py`: scene, dragon flight, fire, lights. Everything repeats exactly every 24 seconds.
