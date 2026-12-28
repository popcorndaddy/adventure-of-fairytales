#!/bin/bash
# run.sh <seconds> <w> <h> [extra jvm args]: starts the client on a virtual screen, screenshots to shots/
export JAVA_HOME=/home/claude/fg/jdk17 PATH=/home/claude/fg/jdk17/bin:$PATH TZ=UTC LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
S=$1; W=$2; H=$3; shift 3; A=(); for x in "$@"; do A+=(--jvm-arg="$x"); done
pkill -f Xvfb; rm -f /tmp/.X99-lock; Xvfb :99 -screen 0 ${W}x${H}x24 +extension GLX >/dev/null 2>&1 & sleep 1; export DISPLAY=:99
cd /home/claude/fg/run; timeout $S env -u _JAVA_OPTIONS portablemc --output machine --main-dir /home/claude/mc start --mc-dir /home/claude/fg/run --jvm $JAVA_HOME/bin/java --resolution ${W}x${H} -u IzBlissy "${A[@]}" forge::1.20.1-47.4.28 > /home/claude/fg/out.log 2>&1
