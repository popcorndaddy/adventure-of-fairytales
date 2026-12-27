# Art credits

Art in our mods is drawn for this pack unless listed here.

- **Artificer's Hammer** (Storage & Industry, all tiers): its silhouette and shading follow Tinkers' Construct's sledge hammer
  (SlimeKnights, MIT licence), recoloured with our own silver, Emberbrass and Moonsilver heads and an oak handle.

## Rare dragon skins (AOF: Buddies and Bosses)
The Obsidian, Sunforged, Aurora, Glacier, Stormcloud, Tempest and Thunder dragon skins in
`buddies-mod/res/assets/aof_buddies/textures/dragon/` are recoloured from Ice and Fire's own dragon textures
(Ice and Fire: Community Edition, by Alexthe666 and the Ice and Fire team, GNU LGPL), with our own glow layers.
The new dragon types (Dune and the rest) use Ice and Fire's dragon models and animations, and
`buddies-mod/src/com/aof/buddies/compat/iaf/dragon/EntityNewDragon.java` adapts attack and breath logic from
Ice and Fire's `EntityFireDragon`, `EntityIceDragon` and `EntityLightningDragon`; that file is available under the GNU LGPL v3.0 like the code it adapts. The same
holds for the other files in `compat/iaf/dragon/` and the `mixin/IafNewDragon*` files that say so in their header
(egg, items, roosts and the Umbral cave, breath armour, JEI forge page, dragon armour and eye layers, forge core): each adapts a little of Ice and
Fire's own code so our dragon types work exactly like its own. Every texture of the new types' items, blocks, forge
screen, eggs and armour (`buddies-mod/res/assets/iceandfire/textures/`) is Ice and Fire's own texture for its fire set,
recoloured by `tools/dragon_art/type_items.py`, and the models, blockstates, recipes, loot tables and tags are its own
files for that set, renamed by `tools/dragon_art/type_data.py`; they are LGPL like the files they come from.
Made by `tools/dragon_art/skins.py`.

## Welcome title card
The logo on the first-join card (`buddies-mod/res/assets/aof_buddies/textures/gui/welcome/logo.png`) is cut out of the
pack's own title art (`overrides/config/fancymenu/assets/create_world_background.png`, the owners'). The crown, gold
rule and vignette are our own, drawn by `tools/art/welcome_card.py`.
