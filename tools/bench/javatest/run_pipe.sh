# compiles the Item Pipe's route finder (with a one-line stand-in for the Minecraft interface Link uses) and its tests
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d); mkdir -p "$O/s/net/minecraft/util"
echo 'package net.minecraft.util; public interface StringRepresentable { String getSerializedName(); }' > "$O/s/net/minecraft/util/StringRepresentable.java"
javac --release 17 -d "$O" "$O"/s/net/minecraft/util/*.java "$R/industry-mod/src/com/aof/industry/pipe/Link.java" "$R/industry-mod/src/com/aof/industry/pipe/Routes.java" "$D/PipeTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" PipeTest 2>&1 | grep -v Picked
