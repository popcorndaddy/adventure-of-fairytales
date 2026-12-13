#!/bin/bash
# deploy.sh <jar> [<jar>...]: stop the bench server cleanly, replace our mod jars by id prefix, start again
M=/home/claude/testbench/server/mods
python3 /home/claude/adventure-of-fairytales/tools/bench/rcon.py "save-all flush" "stop" >/dev/null 2>&1; sleep 8; pkill -f unix_args; sleep 2
for j in "$@"; do id=$(basename "$j" | sed 's/-dev.*//; s/-[0-9].*//; s/\.jar$//'); rm -f $M/${id}-*.jar; cp "$j" $M/${id}-dev.jar; done
/home/claude/testbench/start.sh 30
