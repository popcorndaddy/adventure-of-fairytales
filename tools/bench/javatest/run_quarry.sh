# compiles Chapter 14's Quarry and tank rules (no Minecraft needed) with their tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/quarry/QuarryRules.java "$R"/industry-mod/src/com/aof/industry/tank/TankRules.java "$D/QuarryRulesTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" QuarryRulesTest 2>&1 | grep -v Picked
