#!/bin/sh
# prints one ritual's set piece, tick by tick, as JSON lines (for tools/quality/rework_b3/scene_preview.py)
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineRules.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineScenes.java" "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineDragon.java" "$D/ShrineScenesDump.java" 1>&2
java -cp "$O" ShrineScenesDump "$1"
