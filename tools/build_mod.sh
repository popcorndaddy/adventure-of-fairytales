#!/usr/bin/env bash
# Build one of the pack's Java mods without Gradle (no network needed beyond what the toolchain already holds).
#   tools/build_mod.sh <mod-dir> <out-jar>      e.g.  tools/build_mod.sh buddies-mod aof_buddies-1.6.6.jar
# <mod-dir> holds src/ (Java, Mojang names), res/ (assets + data) and META-INF/mods.toml (bump version= first).
# Compile-time stand-ins for Forge access transformers (run once per toolchain):
#   python3 tools/patch_inner.py $TC/moj/mc-moj.jar 'net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier'
# Needs the toolchain at $TC (default /home/claude/gk_tc): cp.txt (classpath of Forge/MC libs), moj/*.jar
# (Mojang-mapped MC, Forge and mod jars to compile against), stubs/classes, moj2srg.tsrg, lib/ (Maven libs incl.
# ForgeAutoRenamingTool 0.1.25 and ASM), linkchk/ (LinkCheck). Steps: javac -> jar -> remap Mojang->SRG -> link check.
set -euo pipefail
MOD=$(realpath "$1"); OUT=$(realpath -m "$2"); TC=${TC:-/home/claude/gk_tc}; W=$(mktemp -d)
CP="$(cat $TC/cp.txt):$(ls $TC/moj/*.jar | tr '\n' ':')$TC/stubs/classes:$(find $TC/lib -name 'mixin*.jar' -o -name 'joml*.jar' -o -name 'lwjgl-glfw*.jar' -o -name 'lwjgl-3*.jar' | tr '\n' ':')"
mkdir -p $W/classes $W/pkg
javac -nowarn --release 17 -cp "$CP${EXTRA_CP:+:$EXTRA_CP}" -d $W/classes $(find $MOD/src -name '*.java')
cp -r $W/classes/. $W/pkg/; cp -r $MOD/res/. $W/pkg/; cp -r $MOD/META-INF $W/pkg/
(cd $W/pkg && zip -qr $W/mod-moj.jar .)
L=""; for j in $TC/moj/*.jar; do L="$L --lib $j"; done          # every moj jar as --lib, or inherited fields stay unmapped
for j in $(echo "${EXTRA_CP:-}" | tr ':' ' '); do L="$L --lib $j"; done   # other mods we compile against (their class hierarchy)
java -jar $(find $TC/lib -name 'ForgeAutoRenamingTool-*-all.jar' | head -1) --input $W/mod-moj.jar --output $OUT --map $TC/moj2srg.tsrg $L >/dev/null
# Link check against the real SRG runtime; expected leftovers: Locale.ROOT, Dist.CLIENT
LIBS=$(find $TC/lib -name '*.jar' | grep -E "forge-1.20.1-.*-(client|universal)|client-1.20.1-.*-srg|fmlloader|logging-1|fmlcore|javafmllanguage|forgespi|eventbus|datafixer|brigadier|authlib|netty|guava|slf4j|log4j-api|fastutil|joml|mixin|lwjgl" | tr '\n' ' ')
java -cp $TC/linkchk:$(find $TC/lib -name 'asm-9*.jar' | head -1) LinkCheck $OUT $LIBS ${EXTRA_LIBS:-} | tail -5 || true
echo "built $OUT"
