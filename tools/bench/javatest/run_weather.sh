#!/bin/sh
# compiles AOF Weather's storm, wind and whirl maths against Minecraft's classes and checks them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d); TC=${TC:-/home/claude/gk_tc}
MC="$TC/moj/mc-moj.jar"; LIBS="$TC/lib"
[ -f "$MC" ] || { LIBS="$HOME/.gradle/caches"; MC=$(find "$LIBS" -name 'forge-1.20.1*mapped_official_1.20.1.jar' 2>/dev/null | head -1); }
if [ -z "$MC" ]; then echo "SKIPPED: Minecraft's classes aren't on this machine (build a mod with ForgeGradle first); not counted as a pass or a failure"; exit 0; fi
CP="$MC"
for n in 'fastutil-8*' 'datafixerupper*' 'guava-3*' 'netty-buffer*' 'netty-common*' 'logging-1*' 'slf4j-api*' 'joml*'; do CP="$CP:$(find "$LIBS" -name "$n.jar" ! -name '*sources*' | head -1)"; done
javac -nowarn --release 17 -cp "$CP" -d "$O" "$R"/weather-mod/src/com/aof/weather/storm/Storm.java "$R"/weather-mod/src/com/aof/weather/storm/StormType.java \
  "$R"/weather-mod/src/com/aof/weather/storm/Wind.java "$R"/weather-mod/src/com/aof/weather/storm/Whirl.java "$D/WeatherTest.java"
java -cp "$O:$CP" WeatherTest
