#!/bin/sh
# compiles ShrineRules (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineRules.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineScenes.java" "$R/mysticalbees-mod/src/com/aof/mysticalbees/shrine/ShrineDragon.java" "$D/ShrineRulesTest.java"
java -cp "$O" ShrineRulesTest
