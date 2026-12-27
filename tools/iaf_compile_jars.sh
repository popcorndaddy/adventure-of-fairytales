#!/usr/bin/env bash
# Copies of Ice and Fire and Citadel remapped from SRG to Mojang names, only for compiling Buddies' dragon types
# (docs/dragons/iaf-type-audit.md). Usage: tools/iaf_compile_jars.sh <dir with iceandfire-*.jar and citadel-*.jar> <out dir>
# then build with EXTRA_CP pointing at the remapped copies instead of the originals.
set -euo pipefail
IN=$1; OUT=$2; TC=${TC:-/home/claude/gk_tc}; LIBS=${LIBS:-/home/claude/testbench/gametest/libraries}
mkdir -p "$OUT"
ART=$(find "$TC/lib" -name 'ForgeAutoRenamingTool-*-all.jar' | head -1)
MC=$(find "$LIBS" -name 'client-1.20.1-*-srg.jar' | head -1); FORGE=$(find "$LIBS" -name 'forge-1.20.1-*-universal.jar' | head -1)
CIT=$(ls "$IN"/citadel-*.jar | head -1)
for j in "$IN"/iceandfire-*.jar "$CIT"; do
  java -jar "$ART" --input "$j" --output "$OUT/$(basename "$j" .jar)-moj.jar" --map "$TC/srg2moj.tsrg" --lib "$MC" --lib "$FORGE" --lib "$CIT" >/dev/null
done
ls "$OUT"
