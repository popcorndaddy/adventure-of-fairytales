# compiles the Mixing Vat's rules (no Minecraft needed) with their test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R"/industry-mod/src/com/aof/industry/vat/VatRules.java "$D/VatRulesTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" VatRulesTest 2>&1 | grep -v Picked
