# compiles the conveyor's curves and mesh (no Minecraft needed) with their tests and runs them; arguments go to the test
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d); C="$R/industry-mod/src/com/aof/industry/conveyor"
javac --release 17 -d "$O" "$C/BeltPath.java" "$C/BeltMesh.java" "$D/ConveyorTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" ConveyorTest "$@" 2>&1 | grep -v Picked
