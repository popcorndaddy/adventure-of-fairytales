#!/bin/sh
# prints the Hive Altar's upgrade, tick by tick, as JSON lines (for tools/quality/rework_b4/upgrade_preview.py)
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/altar/HiveAltarForming.java" "$D/FormingDump.java" 1>&2
java -cp "$O" FormingDump "$@"
