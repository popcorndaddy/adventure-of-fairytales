#!/bin/sh
# compiles SpeciesData (no Minecraft needed) with its test and runs it on the shipped Meadow Bee file
set -e
D=$(cd "$(dirname "$0")" && pwd); R="$D/../../.."; O=$(mktemp -d)
javac --release 17 -d "$O" "$R/mysticalbees-mod/src/com/aof/mysticalbees/species/SpeciesData.java" "$D/SpeciesDataTest.java"
java -cp "$O" SpeciesDataTest "$R/mysticalbees-mod/res/data/mysticalbees/mb_species/meadow_bee.json"
