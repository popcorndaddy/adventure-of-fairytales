#!/usr/bin/env bash
# Rebuilds the Adventure Book from tools/fairy_book.py, then the startup script that installs it. Run after every edit:
# the game rewrites patchouli_books from that script at each launch, so a change made only to the json is lost.
set -e
cd "$(dirname "$0")/.."
(cd tools && python3 fairy_book.py ../overrides && python3 book_installer_js.py ../overrides)
node --check overrides/kubejs/startup_scripts/book/install_adventure_book.js
