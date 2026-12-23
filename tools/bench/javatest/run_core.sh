# compiles Chapter 12's rules (no Minecraft needed) with their tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/runecore/CoreRules.java "$D/CoreRulesTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" CoreRulesTest 2>&1 | grep -v Picked
