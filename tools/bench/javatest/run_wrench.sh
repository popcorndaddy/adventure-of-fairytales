# compiles the Artificer's Wrench face rules (no Minecraft needed) with their tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/wrench/FaceMode.java "$R"/industry-mod/src/com/aof/industry/wrench/Faces.java "$D/WrenchTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" WrenchTest 2>&1 | grep -v Picked
