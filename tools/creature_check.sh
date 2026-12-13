#!/bin/sh
# Checks creature species files the way the game does and shows the Book of Creatures page each one gives.
#   tools/creature_check.sh                       every species file in the mod
#   tools/creature_check.sh path/to/new.json ...  just these files
#   tools/creature_check.sh --sample              JSON for the book mock-ups (tools/creature_book/mockup.py)
# Needs only Java 17; no Minecraft.
set -e
R=$(cd "$(dirname "$0")/.." && pwd); D="$R/tools/bench/javatest"; O=$(mktemp -d)
SPECIES="$R/buddies-mod/res/data/aof_buddies/aof_species"
javac --release 17 -sourcepath "$R/buddies-mod/src:$D" -d "$O" $(find "$R/buddies-mod/src/com/aof/buddies/mind" -name '*.java' -not -path '*/mind/mc/*') "$D/CreatureBook.java" 2>&1 | grep -v Picked || true
if [ "$1" = "--sample" ]; then exec java -cp "$O" CreatureBook sample "$SPECIES"; fi
if [ "$1" = "--pages" ]; then exec java -cp "$O" CreatureBook pages "$SPECIES"; fi
if [ $# -eq 0 ]; then set -- "$SPECIES"/*.json; fi
exec java -cp "$O" CreatureBook check "$@"
