# compiles the Mixing Vat's paddle motion (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/vat/VatMotion.java "$D/VatMotionTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" VatMotionTest 2>&1 | grep -v Picked
