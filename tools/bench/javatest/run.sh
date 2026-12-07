#!/bin/sh
# compiles CarryTracker (no Minecraft needed) with its test and runs it
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/buddies-mod/src/com/aof/buddies/leafy/CarryTracker.java" "$D/CarryTrackerTest.java" 2>&1 | grep -v Picked || true
java -cp "$O" CarryTrackerTest 2>&1 | grep -v Picked
