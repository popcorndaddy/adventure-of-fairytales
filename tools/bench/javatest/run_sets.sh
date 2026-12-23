#!/bin/sh
# compiles SetRules (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/sets/SetRules.java" "$D/SetRulesTest.java"
java -cp "$O" SetRulesTest
