Batch 1 preview scripts (row 234). Reference textures are read from a local clone of vanilla 1.20.1 assets and from the
mod's own textures; nothing from them is kept here. Paths at the top of base.py and tex.py point to the cloud session's
folders: change them to run elsewhere. Output: aof-previews/industry/rework/batch1_power_and_pipes_v1.png (project files).

## v2 (detail pass, 29 Dec)
`v2/v2.py` draws every texture as a hand-placed tone grid (8-tone ramps for iron, spruce, copper, water, glass) with
explicit UVs, and builds deeper models: the Gearbox gets iron frame beams with rivets, recessed spruce boards (vanilla
spruce planks turned upright, with nail heads) and a bearing boss on every face; shafts get bolted collars; the
Flywheel gets a 3-thick riveted octagon rim, spokes and a bolted copper hub; the Fluid Pipe gets bolted iron flanges
and raised copper rings round a glass window. `v2/render_v2.py` renders with `base.ao_image` (smooth-lighting corner
shadows). Preview-only; paths point to the cloud session folders.
