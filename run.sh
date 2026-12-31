#!/usr/bin/env bash
# Compiles the project (backend + Swing UI) and launches the Pune Metro GUI.
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p out
find src -name '*.java' > out/.sources
javac -d out @out/.sources
rm -f out/.sources

exec java -cp out ui.MetroApp
