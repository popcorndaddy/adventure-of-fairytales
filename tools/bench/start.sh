#!/bin/bash
# start the bench server and wait until it is up or has died; print the outcome
cd /home/claude/testbench/server
pkill -f unix_args 2>/dev/null; sleep 2
rm -f console.log
(./run.sh > console.log 2>&1 &)
for i in $(seq 1 ${1:-90}); do
  sleep 10
  if grep -q "Done (" console.log; then grep "Done (" console.log; exit 0; fi
  if grep -q "Crash report saved" console.log || ! pgrep -f unix_args >/dev/null; then pkill -f unix_args; echo "DIED after $((i*10))s"; C=$(ls -t crash-reports/*.txt | head -1); grep -E "Failure message:|Mod File:|Description:" $C | sort -u | head -20; exit 1; fi
done
echo "still starting after ${1:-90}0s"; tail -3 console.log
