#!/usr/bin/env bash
# In-game tests for Storage and Industry: starts Forge's own automatic test mode (no players, no normal server) with our
# mod and Create, builds each scene in a real world and reports pass or fail.
#   tools/bench/gametest/run.sh <folder with the Create jar> [our built jar]
# Needs the toolchain ($TC), Java 17 ($JRE) and Minecraft 1.20.1's data files ($MCDATA: misode/mcmeta, branch 1.20.1-data, plus assets/minecraft/lang/en_us.json).
set -euo pipefail
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=
H=$(cd "$(dirname "$0")" && pwd); R=$(cd "$H/../../.." && pwd); JARS=$(realpath "$1"); TC=${TC:-/home/claude/gk_tc}
JRE=${JRE:-/home/claude/testbench/jre}; MCDATA=${MCDATA:-/home/claude/testbench/mcdata}; W=${W:-/home/claude/testbench/gametest}
MC=1.20.1; FV=$MC-47.4.28; MCP=20230612.114412; mkdir -p "$W/mods"; L="$W/libraries"
if [ ! -d "$L" ]; then       # lay the toolchain's libraries out the way a Forge server expects them
  cp -r "$TC/lib" "$L"; S="$L/net/minecraft/server/$MC-$MCP"; mkdir -p "$S"
  cp "$L/net/minecraft/client/$MC-$MCP/client-$MC-$MCP-srg.jar" "$S/server-$MC-$MCP-srg.jar"
  cp "$L/net/minecraftforge/forge/$FV/forge-$FV-client.jar" "$L/net/minecraftforge/forge/$FV/forge-$FV-server.jar"
  (cd "$MCDATA" && zip -qr "$S/server-$MC-$MCP-extra.jar" data assets)
  V=$(mktemp -d); cat > "$V/version.json" <<'J'
{"id":"1.20.1","name":"1.20.1","world_version":3465,"series_id":"main","protocol_version":763,"pack_version":{"resource":15,"data":15},"build_time":"2023-06-12T13:23:26+00:00","java_component":"java-runtime-gamma","java_version":17,"stable":true,"use_editor":false}
J
  mkdir -p "$V/data" "$V/assets"; touch "$V/data/.mcassetsroot" "$V/assets/.mcassetsroot"      # how the game finds its own data
  (cd "$V" && zip -qr "$S/server-$MC-$MCP-extra.jar" version.json data assets)
fi
JAR=${2:-}; [ -n "$JAR" ] || { JAR="$W/aof_industry-test.jar"; bash "$R/tools/build_mod.sh" "$R/industry-mod" "$JAR" >/dev/null 2>&1; }
# the tests, compiled against our mod in Mojang names, then converted like any mod
B=$(mktemp -d); CP="$(cat "$TC/cp.txt"):$(ls "$TC"/moj/*.jar | tr '\n' ':')$TC/stubs/classes:$(find "$TC/lib" \( -name 'mixin*.jar' -o -name 'joml*.jar' -o -name 'lwjgl*.jar' \) | tr '\n' ':')"
mkdir -p "$B/mod" "$B/t"
javac -nowarn --release 17 -cp "$CP:$B/reg" -d "$B/mod" $(find "$R/industry-mod/src" -name '*.java') 2>/dev/null
(cd "$B" && mkdir -p reg && cd reg && unzip -qo "$JARS"/create-*.jar 'META-INF/jarjar/Registrate*' && unzip -qo META-INF/jarjar/Registrate*.jar)
javac -nowarn --release 17 -cp "$B/mod:$CP:$B/reg" -d "$B/t" $(find "$H/src" -name '*.java') 2>&1 | grep -v '^Note' || true
[ -f "$B/t/com/aof/industry/tests/TestMod.class" ] || { echo "The tests did not compile"; exit 1; }
cp -r "$H/META-INF" "$B/t/"; mkdir -p "$B/t/data/aof_industry_tests/structures"
echo '{"pack":{"pack_format":15,"description":"tests"}}' > "$B/t/pack.mcmeta"
# A bare stone floor just below the scenes. The game data this bench uses lists the normal dimensions as data files, which
# beat level-type and world presets, so the overworld is replaced the same way. Before this, gravel and cave water fell into
# scenes and failed tests now and then.
mkdir -p "$B/t/data/minecraft/dimension"; cat > "$B/t/data/minecraft/dimension/overworld.json" <<'J'
{"type":"minecraft:overworld","generator":{"type":"minecraft:flat","settings":{"biome":"minecraft:the_void","features":false,"lakes":false,"structure_overrides":[],
"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:stone","height":3}]}}}
J
python3 - "$B/t/data/aof_industry_tests/structures/empty.nbt" <<'P'
import gzip, struct, sys                                  # an empty 7x7x7 structure: every test builds its own scene
s = lambda t: struct.pack('>H', len(t)) + t.encode()
d = b'\x0a' + s('') + b'\x03' + s('DataVersion') + struct.pack('>i', 3465) + b'\x09' + s('size') + b'\x03' + struct.pack('>iiii', 3, 7, 7, 7)
d += b'\x09' + s('entities') + b'\x00' + struct.pack('>i', 0) + b'\x09' + s('blocks') + b'\x00' + struct.pack('>i', 0)
d += b'\x09' + s('palette') + b'\x0a' + struct.pack('>i', 1) + b'\x08' + s('Name') + s('minecraft:air') + b'\x00' + b'\x00'
gzip.open(sys.argv[1], 'wb').write(d)
P
(cd "$B/mod" && zip -qr "$B/mod.jar" .); (cd "$B/t" && zip -qr "$B/t.jar" .)
LB="--lib $B/mod.jar"; for j in "$TC"/moj/*.jar; do LB="$LB --lib $j"; done
rm -rf "$W"/mods/* "$W/world" "$W/logs" "$W"/crash-reports
java -jar $(find "$TC/lib" -name 'ForgeAutoRenamingTool-*-all.jar' | head -1) --input "$B/t.jar" --output "$W/mods/aof_industry_tests.jar" --map "$TC/moj2srg.tsrg" $LB >/dev/null
cp "$JAR" "$W/mods/aof_industry.jar"; if [ -n "${NO_CREATE:-}" ]; then rm "$W/mods/aof_industry_tests.jar"; else cp "$JARS"/create-*.jar "$W/mods/"; fi   # NO_CREATE=1: only check that the mod starts alone
for j in ${WITH:-}; do cp "$j" "$W/mods/"; done   # WITH="a.jar b.jar": more mods to load beside it
cd "$L"; p() { find . -name "$1" | sed 's|^\./|libraries/|' | head -1; }
MP=$(for n in bootstraplauncher-*.jar securejarhandler-*.jar asm-9*.jar asm-commons-*.jar asm-tree-*.jar asm-util-*.jar asm-analysis-*.jar JarJarFileSystems-*.jar; do p "$n"; done | paste -sd:)
LC=$(find . -name '*.jar' | grep -vE 'net/minecraft/|/forge/1|ForgeAutoRenaming|fmlcore|javafmllanguage|lowcodelanguage|/mclanguage|lwjgl|text2speech|blocklist|patchy|linux|earlydisplay' | sed 's|^\./|libraries/|' | paste -sd:)
# Minecraft's EULA (aka.ms/MinecraftEULA): whoever runs this must have agreed to it. Colten did for this test server, 20 Dec 2026.
[ "${EULA:-}" = true ] || { echo "Set EULA=true if you agree to Minecraft's EULA (https://aka.ms/MinecraftEULA)"; exit 1; }
echo eula=true > "$W/eula.txt"
cd "$W"; printf 'online-mode=false\n' > server.properties
timeout ${LIMIT:-900} "$JRE/bin/java" -Xmx3G -Djava.net.preferIPv6Addresses=system -DignoreList=$(echo "$MP" | tr ':' '\n' | xargs -n1 basename | paste -sd,) -DlibraryDirectory=libraries -DlegacyClassPath="$LC" \
  -Dforge.enableGameTest=true -Dforge.gameTestServer=true -Dforge.enabledGameTestNamespaces=aof_industry_tests \
  -p "$MP" --add-modules ALL-MODULE-PATH --add-opens java.base/java.util.jar=cpw.mods.securejarhandler --add-opens java.base/java.lang.invoke=cpw.mods.securejarhandler \
  --add-exports java.base/sun.security.util=cpw.mods.securejarhandler --add-exports jdk.naming.dns/com.sun.jndi.dns=java.naming \
  cpw.mods.bootstraplauncher.BootstrapLauncher --launchTarget forgeserver --fml.forgeVersion 47.4.28 --fml.mcVersion $MC --fml.forgeGroup net.minecraftforge --fml.mcpVersion $MCP > console.log 2>&1 || echo "exit code $?"
[ -n "${NO_CREATE:-}" ] || python3 -c "
import gzip; d = gzip.open('world/level.dat').read()
if b'minecraft:the_void' not in d: print('WARNING: the test world is not flat, so results can vary')"
grep -E 'GameTest|passed|failed|required tests' console.log | grep -vE 'DEBUG|\[[ +xX]*\]$|	at ' | tail -${LINES_OUT:-40} | cut -c1-260
