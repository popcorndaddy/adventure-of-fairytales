#!/bin/sh
# compiles the Buddies team rule (no Minecraft needed) with its tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/buddies-mod/src/com/aof/buddies/team/TeamRule.java "$D/TeamRuleTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" TeamRuleTest 2>&1 | grep -v Picked
