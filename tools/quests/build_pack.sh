#!/bin/bash
# Builds the questbook into the pack. Needs the item and entity lists from the PC (Claude outputs\list_items.ps1 and
# list_entities.ps1), the vanilla 1.20.1 language file and advancements, and the Monocraft glyphs.
# Usage: bash tools/quests/build_pack.sh <item_ids.txt> <entity_ids.txt> <en_us.json> <vanilla advancements dir> <characters.json>
set -e
cd "$(dirname "$0")/../.."
python3 tools/quests/build.py overrides/config/ftbquests/quests --items "$1" --entities "$2" --vanilla-lang "$3" \
  --vanilla-adv "$4" --font "$5" --images overrides/kubejs/assets \
  --item-check overrides/kubejs/server_scripts/checks/quest_item_check.js \
  --keep 35_the_fairytale_crown --keep "42_the_mystic_harvest=Bees and the Mystic Harvest" --keep 44_storm_and_pollen
