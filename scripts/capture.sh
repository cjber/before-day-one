#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh fixed-seed world with the mod loaded.
# Runs the client on its own Xvfb display and never on the user's desktop.
# "scripts/capture.sh lead" takes only the lead image.
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -z "${JAVA_HOME:-}" ] && [ -x /usr/lib/jvm/java-27-openjdk/bin/java ]; then
  export JAVA_HOME=/usr/lib/jvm/java-27-openjdk
fi

scenes="${1:-all}"
case "$scenes" in
  all)
    shots=(
      lead
      camp-crate
      preparation
      starting-conditions
      starter-kit
      rule-presets
      world-rules
      settings
    )
    ;;
  lead) shots=(lead camp-crate) ;;
  *)
    echo "Usage: scripts/capture.sh [lead]" >&2
    exit 2
    ;;
esac
rm -rf run/saves/bd-capture
rm -f run/config/before-dayone.json
mkdir -p run/screenshots run/logs docs/screenshots media/candidates
for shot in "${shots[@]}"; do
  rm -f "run/screenshots/${shot}.png"
done
rm -f run/screenshots/lead-alt.png media/candidates/lead-alt.png

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

setsid env BEFORE_DAYONE_CAPTURE="$scenes" LIBGL_ALWAYS_SOFTWARE=1 SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=null \
  timeout --signal=TERM --kill-after=15s 900s \
  xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1600x900x24" nice ./gradlew --no-daemon :fabric:1.21.1:runCaptureClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 100 run/capture.log >&2
  exit 1
fi
pid=

if grep -q 'Capture failed' run/capture.log \
  || ! grep -q 'Before Day One screenshots captured' run/capture.log; then
  tail -n 100 run/capture.log >&2
  echo "Capture run did not finish" >&2
  exit 1
fi

for shot in "${shots[@]}"; do
  if [ ! -s "run/screenshots/${shot}.png" ]; then
    echo "Missing capture run/screenshots/${shot}.png" >&2
    exit 1
  fi
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
if [ ! -s run/screenshots/lead-alt.png ]; then
  echo "Missing capture run/screenshots/lead-alt.png" >&2
  exit 1
fi
mv run/screenshots/lead-alt.png media/candidates/lead-alt.png
echo "Captured ${shots[*]} (plus candidate media/candidates/lead-alt.png)"
