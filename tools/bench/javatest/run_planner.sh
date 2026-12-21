# compiles the Assembler's planner (no Minecraft needed) with its tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/assembler/Planner.java "$D/PlannerTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" PlannerTest 2>&1 | grep -v Picked
