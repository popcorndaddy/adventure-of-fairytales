#!/bin/sh
# compiles GardenRules (no Minecraft needed) with its test and runs it; exits non-zero on any failure
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/garden/GardenRules.java" "$D/GardenRulesTest.java"
java -cp "$O" GardenRulesTest
