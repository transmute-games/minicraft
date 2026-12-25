#!/bin/bash
# Compiles and runs the capture scenes against the game's client classes.
# Usage: capture/run.sh build   (once, after a Gradle run that wrote cp.txt)
#        capture/run.sh <MainClass> <homeName> [args...]   (each run keeps its own saves)
# Set MINICRAFT_CAPTURE_DIR to choose where classes, saves and frames go (default: build/capture in the repo).
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
T="${MINICRAFT_CAPTURE_DIR:-$HERE/../../../build/capture}"
JBIN="${JAVA_HOME:+$JAVA_HOME/bin/}"
if [ "$1" = build ]; then
  mkdir -p "$T/out/all"
  "${JBIN}javac" -nowarn -cp "$(cat "$T/cp.txt")" -d "$T/out/all" "$HERE"/*.java
  exit 0
fi
C="$1"; H="$2"; shift 2
rm -rf "$T/homes/$H"; mkdir -p "$T/homes/$H"
"${JBIN}java" -Xmx1500m -Djava.awt.headless=true -Duser.home="$T/homes/$H" -cp "$T/out/all:$(cat "$T/cp.txt")" games.transmute.minicraft.$C "$@" 2>&1 | grep -E "^(PASS|FAIL|INFO|seed|items)|Exception|at games"
