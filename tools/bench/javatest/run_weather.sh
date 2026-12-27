#!/bin/sh
# compiles AOF Weather's storm, wind and whirl maths against Minecraft's classes and checks them
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d); TC=${TC:-/home/claude/gk_tc}
CP="$TC/moj/mc-moj.jar:$(find $TC/lib -name 'fastutil*.jar' | head -1):$(find $TC/lib -name 'datafixerupper*.jar' | head -1):$(find $TC/lib -name 'guava-*.jar' | head -1):$(find $TC/lib -name 'netty-buffer*.jar' | head -1):$(find $TC/lib -name 'netty-common*.jar' | head -1):$(find $TC/lib -name 'logging-1*.jar' | head -1):$(find $TC/lib -name 'slf4j-api*.jar' | head -1):$(find $TC/lib -name 'joml*.jar' | head -1)"
javac -nowarn --release 17 -cp "$CP" -d "$O" "$R"/weather-mod/src/com/aof/weather/storm/Storm.java "$R"/weather-mod/src/com/aof/weather/storm/StormType.java \
  "$R"/weather-mod/src/com/aof/weather/storm/Wind.java "$R"/weather-mod/src/com/aof/weather/storm/Whirl.java "$D/WeatherTest.java"
java -cp "$O:$CP" WeatherTest
