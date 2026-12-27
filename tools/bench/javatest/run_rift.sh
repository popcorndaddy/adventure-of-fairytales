#!/bin/sh
# checks the Rift Blade's rift motion (no Minecraft needed); with a file argument, also writes samples for the preview
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/buddies-mod/src/com/aof/buddies/rift/RiftMotion.java" "$D/RiftMotionTest.java"
java -cp "$O" RiftMotionTest "$@"
