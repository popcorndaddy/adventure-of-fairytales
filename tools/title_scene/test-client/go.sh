#!/bin/bash
# go.sh <out.png> <w> <h> <seconds> [jvm args]: build, run, one screenshot
cd /home/claude/fg/mod; export JAVA_HOME=/home/claude/fg/jdk17 PATH=/home/claude/fg/jdk17/bin:$PATH TZ=UTC
../gradle-8.8/bin/gradle --no-daemon --offline build > g.log 2>&1 || { grep -A3 "error:" g.log | head -30; exit 1; }
cp build/libs/aof_title-1.0.0.jar ../run/mods/; O=$1 W=$2 H=$3 S=$4; shift 4; cd ..; rm -f run/logs/latest.log
(./run.sh $((S+25)) $W $H "$@" &) ; for i in $(seq $S); do sleep 1; grep -q "Created: .*gui.png-atlas\|Sound engine started" run/logs/latest.log 2>/dev/null && [ $i -gt 25 ] && { sleep 22; break; }; done
for o in $O; do DISPLAY=:99 ffmpeg -y -loglevel error -f x11grab -video_size ${W}x${H} -i :99 -frames:v 1 $o; done
grep -E "aof_title|title screen|dragon" run/logs/latest.log | grep -vE "Found mod|mixin|Loading|DISPLAYTEST" | cut -c1-260 | head -20
