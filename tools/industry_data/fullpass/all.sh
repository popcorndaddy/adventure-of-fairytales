#!/usr/bin/env bash
# Redraws nothing: takes the art already drawn by tools/industry_art/rework into $AOF_ART and writes every batch into industry-mod/res.
set -e; cd "$(dirname "$0")"; export PYTHONDONTWRITEBYTECODE=1
for b in ${@:-b*.py}; do python3 -W ignore "$b"; echo "$b"; done
python3 ../../art_checks/zfight.py --fix ../../../industry-mod/res/assets/aof_industry/models | tail -1
