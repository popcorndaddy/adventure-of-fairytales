#!/bin/sh
# compiles FrostRules and ChakramMotion (no Minecraft needed) with their test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/frost/FrostRules.java" "$R/mysticalbees-mod/src/com/aof/mysticalbees/frost/ChakramMotion.java" "$D/FrostRulesTest.java"
java -cp "$O" FrostRulesTest
