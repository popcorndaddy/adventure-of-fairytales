# compiles Chapter 9's rules (no Minecraft needed) with their tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/resonance/ResonanceRules.java "$D/ResonanceTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" ResonanceTest 2>&1 | grep -v Picked
