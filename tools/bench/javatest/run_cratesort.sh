# compiles the Sorting Crate's sort core (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/industry-mod/src/com/aof/industry/crate/CrateSort.java" "$D/CrateSortTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" CrateSortTest 2>&1 | grep -v Picked
