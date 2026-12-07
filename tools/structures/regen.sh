#!/bin/bash
# Rebuild every structure of AOF: Buddies and Bosses from the generators, then check it the way a player would.
#   SRC  - the original data (structures + worldgen JSONs as jigsaw templates)
#   D    - the mod's data/aof_buddies folder
# Steps: castles -> sea ruins and camps -> blend into the land -> repair (beds, doors, ladders, chests, people,
# waterlogging) -> custom structure JSONs -> loot tables (ids verified) -> audit (must report TOTAL {}).
set -e
S=$(dirname "$0"); SRC=${SRC:-/tmp/orig/buddies-mod/res/data/aof_buddies}; D=${D:-/home/claude/aof_buddies/res/data/aof_buddies}
rm -rf $D/structures $D/worldgen && cp -r $SRC/structures $SRC/worldgen $D/
(cd $S && python3 castles_export.py && python3 deep_export.py)
(cd $D && python3 $S/blend.py .)
python3 $S/repair.py $(find $D/structures -name "*.nbt" | sort)
python3 $S/finish.py $(find $D/structures -name "*.nbt" | sort)
rm -rf $D/worldgen/template_pool && cp ${BLENDED:-/tmp/blended_jsons}/*.json $D/worldgen/structure/
python3 $S/worldgen_settings.py $D
python3 $S/../structure_loot.py $D ${WHITELIST:-/tmp/whitelist.txt}
python3 $S/audit.py $(dirname $D)
