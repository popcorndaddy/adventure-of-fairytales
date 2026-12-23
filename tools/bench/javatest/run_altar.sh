#!/bin/sh
# compiles HiveAltarRules (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/altar/HiveAltarRules.java" "$D/HiveAltarRulesTest.java"
java -cp "$O" HiveAltarRulesTest
