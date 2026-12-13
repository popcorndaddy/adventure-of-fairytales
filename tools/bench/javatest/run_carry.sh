# CarryTracker (what counts as the player teaching Leafy) with its tests; no Minecraft needed
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/buddies-mod/src/com/aof/buddies/leafy/CarryTracker.java" "$D/CarryTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" CarryTest 2>&1 | grep -v Picked
