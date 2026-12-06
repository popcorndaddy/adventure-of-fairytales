# The Cave Dweller: from the Meshy model to the game

| File | What it does |
|---|---|
| `cave_dweller.bbmodel` | **Open this in Blockbench**: the block model (Bedrock entity) with its texture and all 6 animations |
| `Cave_Dweller_Preview.mp4` | the preview reel: idle, crawl, chase, scream, claw slam, death |
| `cd_inspect.py` | Blender: imports the Meshy GLB (`meshy/`, not in git: 200 MB), decimates it to `meshy/work.blend`, renders reference views |
| `cd_dump.py` | Blender: dumps the mesh, its UVs and textures to `data/mesh.npz` |
| `cd_rig.py` | the skeleton (16 bones) and which part of the mesh each bone carries |
| `cd_export.py` | voxelises each bone's part into 2/3-px boxes, paints them from the model's texture, then writes the geo, texture, glowmask and the .bbmodel |
| `cd_anim.py` | the animations (idle, walk, run, attack, scream, death) sampled every tick |
| `cd_render.py` | preview stills and the reel (uses `../sentinel_knight/tools/geckolib_blender.py` to import) |

Rebuild (after putting the GLB back in `meshy/`):
```
py -3 cd_anim.py   ../../buddies-mod/res/assets/aof_buddies
py -3 cd_export.py ../../buddies-mod/res/assets/aof_buddies cave_dweller.bbmodel
```
The attack's hit lands on tick 10 (`ATTACK_HIT` in CaveDwellerEntity.java). If you change it in `cd_anim.py`, change the Java too.
