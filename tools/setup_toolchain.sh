#!/usr/bin/env bash
# Finish a freshly unpacked toolchain (aof_build_toolchain.tar.gz from the PC) so every mod of ours compiles.
#   tools/setup_toolchain.sh <folder with mod jars copied from the instance's mods folder>
# Converts JEI, Create, FTB Teams/Library, Tinkers, Better Archeology, Patchouli, Curios and Iron's Spells to Mojang names in $TC/moj, patches
# the Forge access-transformer stand-ins, and adds the two JetBrains annotations our code mentions.
set -euo pipefail
U=$(realpath "$1"); TC=${TC:-/home/claude/gk_tc}; HERE=$(cd "$(dirname "$0")" && pwd); S=$(mktemp -d)
python3 "$HERE/patch_inner.py" "$TC/moj/mc-moj.jar" 'net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier'
ART=$(find "$TC/lib" -name 'ForgeAutoRenamingTool-*-all.jar' | head -1)
L=()   # the remapper crashes on classes that extend Minecraft's unless it can see Minecraft and Forge
while read -r j; do L+=(--lib "$j"); done < <(find "$TC/lib" -name '*.jar' | grep -E "forge-1.20.1-.*-(client|universal)|client-1.20.1-.*-srg|fmlloader|fmlcore|javafmllanguage|forgespi|eventbus")
for p in jei:jei- create:create- ftblibrary:ftb-library ftbteams:ftb-teams tconstruct:TConstruct betterarch:betterarch patchouli:Patchouli curios:curios-forge irons:irons_spellbooks; do
  f=$(find "$U" -maxdepth 1 -name "${p##*:}*.jar" | head -1); [ -n "$f" ] || { echo "missing: ${p##*:}*.jar"; continue; }
  java -jar "$ART" --input "$f" --output "$TC/moj/${p%%:*}-moj.jar" --map "$TC/srg2moj.tsrg" "${L[@]}" >/dev/null; echo "ok ${p%%:*}"
done
# Create's own libraries ship inside its jar; its classes mention Ponder's
C=$(find "$U" -maxdepth 1 -name 'create-*.jar' | head -1)
if [ -n "$C" ]; then
  mkdir -p "$S/jij"; unzip -qo "$C" 'META-INF/jarjar/[Pp]onder*.jar' -d "$S/jij"
  java -jar "$ART" --input "$(find "$S/jij" -name '*.jar' | head -1)" --output "$TC/moj/ponder-moj.jar" --map "$TC/srg2moj.tsrg" "${L[@]}" >/dev/null; echo "ok ponder"
fi
mkdir -p "$S/org/jetbrains/annotations"
for a in Nullable NotNull; do
  echo "package org.jetbrains.annotations; public @interface $a { String value() default \"\"; }" > "$S/org/jetbrains/annotations/$a.java"
done
javac --release 17 -d "$TC/stubs/classes" "$S"/org/jetbrains/annotations/*.java
