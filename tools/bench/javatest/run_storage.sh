# compiles the Storage Index core (no Minecraft needed) with its tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -sourcepath "$R/buddies-mod/src:$D" -d "$O" $(find "$R/buddies-mod/src/com/aof/buddies/mind/storage" -name '*.java' -not -path '*/mc/*' 2>/dev/null) "$R/buddies-mod/src/com/aof/buddies/mind/Tree.java" "$D/StorageTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" StorageTest 2>&1 | grep -v Picked
