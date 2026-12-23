#!/bin/sh
# compiles Relations and JobRules (no Minecraft needed) with their test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/Relations.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/jobs/JobRules.java" "$D/RelationsTest.java"
java -cp "$O" RelationsTest
