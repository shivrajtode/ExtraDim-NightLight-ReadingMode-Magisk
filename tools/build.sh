#!/usr/bin/env bash
# Builds dist/ExtraDim-NightLight-ReadingMode-<version>.zip from module/  (+ update.json when OWNER/REPO are known)
#
#   bash tools/build.sh          zip only (uses the tile APK already in module/)
#   bash tools/build.sh --app    FULL rebuild first: tile app from app/ (java +
#                                vector drawables ic_*.xml), then the module zip.
#                                --app now FAILS instead of keeping a stale APK
#                                if the app rebuild fails. publish.sh always
#                                runs --app (unless NO_APP=1 is set explicitly).
#
# Made with ❤️ by t.me/Shivraj_editx
set -eu
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"
command -v zip >/dev/null 2>&1 || { echo "zip missing (pkg install zip)" >&2; exit 1; }

if [ "${1:-}" = "--app" ]; then
  echo "▸ rebuilding the tile app from app/ (java + vector drawables ic_*.xml) ..."
  if sh app/build.sh --no-install && [ -f "$HOME/ExtraDimTile.apk" ]; then
    cp "$HOME/ExtraDimTile.apk" module/system/app/ExtraDimTile/ExtraDimTile.apk
    sed -n 's/.*android:versionCode="\([0-9][0-9]*\)".*/\1/p' app/AndroidManifest.xml | head -n 1 > module/app_version
    echo "✔ tile app rebuilt (versionCode $(cat module/app_version))"
    if [ "$(cat module/app_version)" != "5" ]; then
      echo "✘ expected tile app versionCode 5 (v1.4), got $(cat module/app_version)" >&2
      exit 1
    fi
  else
    # Full rebuild is the point of --app (publish.sh calls it every time):
    # never silently ship a stale APK. Use plain `bash tools/build.sh`
    # (no --app) only if you deliberately want the bundled APK.
    echo "✘ tile app rebuild failed - refusing to build with a stale APK" >&2
    exit 1
  fi
fi

# The zip is useless without the tile app - refuse to build one.
[ -f module/system/app/ExtraDimTile/ExtraDimTile.apk ] \
  || { echo "tile APK missing: module/system/app/ExtraDimTile/ExtraDimTile.apk (run: bash tools/build.sh --app)" >&2; exit 1; }

VER=$(sed -n 's/^version=//p' module/module.prop | head -n 1)
VC=$(sed -n 's/^versionCode=//p' module/module.prop | head -n 1)
[ -n "$VER" ] && [ -n "$VC" ] || { echo "module/module.prop needs version and versionCode" >&2; exit 1; }
OUT="dist/ExtraDim-NightLight-ReadingMode-$VER.zip"

STAGE=$(mktemp -d)
trap 'rm -rf "$STAGE"' EXIT
cp -a module/. "$STAGE/"
# a shipped zip must not contain unfilled placeholders
if grep -q '{{' "$STAGE/module.prop"; then sed -i '/{{/d' "$STAGE/module.prop"; fi
if grep -q '{{' "$STAGE/README.txt"; then sed -i '/{{/d' "$STAGE/README.txt"; fi
for f in system/bin/extradim system/bin/nightkcal watch.sh kcal-handler.sh bl-handler.sh \
         cmd-handler.sh fifo-loop.sh service.sh uninstall.sh customize.sh \
         META-INF/com/google/android/update-binary; do
  if [ -f "$STAGE/$f" ]; then
    chmod 755 "$STAGE/$f"
  else
    echo "! missing in module/: $f (skipping chmod)" >&2
  fi
done

mkdir -p dist
rm -f "$ROOT/$OUT"
( cd "$STAGE" && zip -qr -X "$ROOT/$OUT" . )

if [ -n "${OWNER:-}" ] && [ -n "${REPO:-}" ]; then
  B=${BRANCH:-main}
  cat > update.json <<JSON
{
  "version": "$VER",
  "versionCode": $VC,
  "zipUrl": "https://github.com/$OWNER/$REPO/releases/download/$VER/$(basename "$OUT")",
  "changelog": "https://raw.githubusercontent.com/$OWNER/$REPO/$B/CHANGELOG.md"
}
JSON
fi
echo "✔ built $OUT ($(wc -c < "$OUT") bytes)"
