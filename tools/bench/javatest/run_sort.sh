# compiles the Sorting Station's rules and motion (no Minecraft needed) with their tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/sorting/SortRules.java "$R"/industry-mod/src/com/aof/industry/sorting/SortMotion.java "$D/SortRulesTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" SortRulesTest 2>&1 | grep -v Picked
