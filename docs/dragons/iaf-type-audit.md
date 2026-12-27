# Ice and Fire dragon-type audit (new dragon types, 26-27 Dec 2026)

Done by Main for the four new types (Dune, Astral, Thorn, Umbral) built on Ice and Fire 2.1.13-beta-5's dragon.
How a new type works: our own `EntityDragonBase` subclass with its own `DragonType` (e.g. `new DragonType("dune")`),
our own entity type, Ice and Fire's renderer on the body it borrows (`RenderDragonBase` + its base Tabula model), our
textures. What Ice and Fire does with a type or dragon class it doesn't know:

| Where | What it checks | Unknown type gets | What we do |
|---|---|---|---|
| `IafDragonDestructionManager.destroyAreaBreath` | `dragonType ==` | returns: no damage, no block effects | our own breath effects (`DuneBreath`) |
| `DragonType.getIntFromType`, `getEntity` | `==` | fire (0, fire dragon) | not used by our types (own eggs, skulls) |
| `EnumDragonEgg`, `EntityDragonEgg`, `ModelDragonEgg` | type, colour | fire | our own eggs (full build) |
| `GuiDragonForge`, `BlockDragonforgeInput`, `TileEntityDragonforgeInput` | type | fire forge | our own forges (full build) |
| `ItemScaleArmor` | type | fire | our own scale armour (full build) |
| `EnumDragonTextures.getTextureFromDragon` / `getEyeTextureFromDragon` | class | fire textures | `IafTextureMixin` returns ours (`NewDragon`) |
| `LayerDragonEyes` | class (which cubes glow) | fire body's eye cubes | right for Dune; Astral, Thorn, Umbral need a mixin (by `NewDragon.body()`) |
| `LayerDragonRider` `offsetPerDragonType` | `== LIGHTNING` | default seat | right for Dune, Thorn, Umbral; Astral needs the lightning seat (mixin) |
| `LayerDragonArmor`, `EntityDragonBase.updateAttributes` | `getName()` in armour texture paths | missing texture | mixin to use the body's armour textures (full build) |
| `IafDragonFlightManager` | `instanceof EntityIceDragon` | land/air flight | right: our types don't swim |
| `ItemAlchemySword` | class | no bonus | fine (bonus is for Ice and Fire's own elements) |
| `FrozenData`, `DragonAITargetItems`, `BlockIceSpikes` | class | nothing | fine |

Compile note: Ice and Fire and Citadel are compiled against Minecraft's SRG names. To subclass `EntityDragonBase`,
compile Buddies against copies remapped to Mojang names (`tools/iaf_compile_jars.sh`); the normal build then remaps
our jar back to SRG. Without them, javac can't see Ice and Fire's implementations of vanilla methods.

Technical test (server, 27 Dec): the Dune dragon registers, summons, saves, dies (leaves a corpse like Ice and Fire's),
takes off and flies on its own, picks fights (it attacked a fire dragon), and its breath and sand burst damage (by
stage), blind, slow, wear armour, pack sand into sandstone, scour plants, coarsen soil, and respect mob griefing.
Not testable on a server: riding, the renderer, textures, eyes and particles (need a game client).
