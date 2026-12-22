#!/bin/sh
# compiles EggGlow and EggRules (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/EggGlow.java" "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/EggRules.java" "$D/EggGlowTest.java"
java -cp "$O" EggGlowTest
