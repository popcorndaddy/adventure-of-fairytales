#!/bin/sh
# samples the chakram's flight from the mod's own ChakramMotion (no Minecraft needed)
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/frost/ChakramMotion.java" "$R/mysticalbees-mod/src/com/aof/mysticalbees/frost/FrostRules.java" "$D/ChakramSample.java"
java -cp "$O" ChakramSample
