#!/bin/sh
# compiles SwarmRules and SwarmMotion (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/swarm/SwarmRules.java" \
    "$R/mysticalbees-mod/src/com/aof/mysticalbees/swarm/SwarmMotion.java" "$D/SwarmRulesTest.java"
java -cp "$O" SwarmRulesTest
