#!/bin/sh
# compiles the creature mind (no Minecraft needed) with its tests and runs them
set -e
D=$(cd "$(dirname "$0")" && pwd); R=$(cd "$D/../../.." && pwd); O=$(mktemp -d)
cd "$R" # MindTest reads some files by paths from the repo root
javac --release 17 -Xlint:all -sourcepath "$R/buddies-mod/src:$D" -cp "$O" -d "$O" $(find "$R/buddies-mod/src/com/aof/buddies/mind" -name '*.java' -not -path '*/mc/*') "$D/MindTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" MindTest "$R/buddies-mod/res/data/aof_buddies/aof_species" 2>&1 | grep -v Picked
