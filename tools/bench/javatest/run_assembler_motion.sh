# compiles the industry mod's animation core (no Minecraft needed) with the Assembler motion tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/anim/*.java "$D/AssemblerMotionTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" AssemblerMotionTest 2>&1 | grep -v Picked
