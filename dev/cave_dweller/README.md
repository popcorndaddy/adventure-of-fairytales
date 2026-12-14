# The Cave Dweller: from the Meshy model to the game (no Blender)

Everything reads popcorndaddy's Meshy GLB directly. Its shape, UVs and its own base colour texture are used as Meshy made them.

| File | What it does |
|---|---|
| `cave_dweller.bbmodel` | **Open this in Blockbench**: the block model (Bedrock entity) with its texture and all 6 animations |
| `cd_glb.py` | reads `meshy/cave_dweller_v2.glb` (Meshy v2, not in git) and writes `data/mesh.npz` and `data/basecolor.jpg` |
| `cd_rig.py` | the skeleton (16 bones) and which part of the mesh each bone carries |
| `cd_export.py` | fills each bone's part with half-pixel boxes, then colours each box face with the texture pixel you see on the Meshy model from that side. Writes the geo, texture, glowmask and .bbmodel |
| `cd_clean.py` | **the current builder**: the Meshy model on the plain Minecraft grid. Whole-pixel blocks with no rotation (a pixel is solid when it is mostly inside the model; head, jaw and hands keep thinner teeth and claws), merged into as few big blocks per bone as possible, painted at 4 texels per pixel in a 28-colour palette from Meshy's texture. Writes the geo, texture, glowmask and `cave_dweller.bbmodel` with all 6 animations |
| `cd_smooth.py` | the 1.27.1 builder (half-pixel blocks, 16 texels per pixel; looked like a pile of chunks): fills the mesh, splits it per bone, merges it into blocks lined up with each bone's own block direction (found from Meshy's faces), keeps the mouth and the gaps between teeth open, drops buried faces, then paints every face at 16 texels per pixel from what you see on the Meshy model, white eye windows included in the glowmask. Same arguments as `cd_export.py` |
| `cd_views.py` | Blender stills (3/4, front, side, back, head) of an imported block model or, with `--mesh`, of the Meshy model, for side-by-side checks |
| `cd_anim.py` | the animations (idle, walk, run, attack, scream, death), sampled every tick |
| `cd_preview.py` | `preview/compare.png`: the Meshy model (left) next to the block model (right), from 3 angles |

Rebuild (after putting the GLB back in `meshy/`):
```
py -3 cd_glb.py meshy/cave_dweller_v2.glb
py -3 cd_anim.py   ../../buddies-mod/res/assets/aof_buddies
py -3 cd_clean.py ../../buddies-mod/res/assets/aof_buddies cave_dweller.bbmodel    # about a minute
py -3 cd_preview.py ../../buddies-mod/res/assets/aof_buddies/geo/cave_dweller.geo.json ../../buddies-mod/res/assets/aof_buddies/textures/entity/cave_dweller.png preview/compare.png
```
The attack's hit lands on tick 10 (`ATTACK_HIT` in CaveDwellerEntity.java). If you change it in `cd_anim.py`, change the Java too.
