#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh world with the mod loaded.
# Needs Xvfb and a Java 25 or newer JVM to run Gradle. Removes the local capture world first.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf run/saves/bd-capture
rm -f run/screenshots/preparation.png \
  run/screenshots/starting-conditions.png \
  run/screenshots/starter-kit.png \
  run/screenshots/rule-presets.png \
  run/screenshots/day-one.png
BEFORE_DAYONE_CAPTURE=1 timeout 600 xvfb-run -a -s "-screen 0 1920x1080x24" \
  nice ./gradlew --no-daemon runClient
mkdir -p docs/screenshots
for shot in preparation starting-conditions starter-kit rule-presets day-one; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
