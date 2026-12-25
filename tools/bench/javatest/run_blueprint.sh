#!/bin/sh
# compiles the Blueprints' arithmetic (no Minecraft needed) with its tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/blueprint/BlueprintRules.java "$D/BlueprintTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" BlueprintTest 2>&1 | grep -v Picked
