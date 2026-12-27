#!/bin/sh
# the Hive Altar upgrade's script (HiveAltarForming) and the two tiers' batch rules
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/altar/HiveAltarForming.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/altar/HiveAltarRules.java" "$D/HiveAltarFormingTest.java"
java -cp "$O" HiveAltarFormingTest
