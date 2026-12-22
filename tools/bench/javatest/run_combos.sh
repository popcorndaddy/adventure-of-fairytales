#!/bin/sh
# compiles ComboRules and Relations (no Minecraft needed) with their test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/combos/ComboRules.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/Relations.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/jobs/JobRules.java" "$D/ComboRulesTest.java"
java -cp "$O" ComboRulesTest
