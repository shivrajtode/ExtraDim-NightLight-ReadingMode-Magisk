#!/usr/bin/env bash
# Zips the whole repo tree (for moving it to Termux to publish) into
# ../extradim-repo.zip, or $OUT if given as $1.
#
# The zip contains ONE top folder, ExtraDim-NightLight-ReadingMode-Magisk/,
# with the full repo inside it (README.md, module/, app/ incl. the vector
# drawables res/drawable/ic_*.xml, tools/, docs/, assets/*.png, LICENSE,
# CHANGELOG.md, .gitattributes, .github/, .gitignore, PUBLISH.txt) — the
# same layout Shiv publishes from: unzip, cd <top folder>, bash tools/publish.sh
#
# Excludes: .git, dist/, app/build/, *.zip
#
#   bash tools/make-repo-zip.sh              -> ../extradim-repo.zip
#   bash tools/make-repo-zip.sh /path/out.zip -> that file
#
# Made with ❤️ by t.me/Shivraj_editx
set -eu

OUT=${1:-../extradim-repo.zip}
case "$OUT" in
  /*) ;;
  *)  OUT="$PWD/$OUT" ;;
esac

ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

TOPDIR=ExtraDim-NightLight-ReadingMode-Magisk

command -v zip >/dev/null 2>&1 || { echo "zip is missing - install it first (Termux: pkg install zip)" >&2; exit 1; }

STAGE=$(mktemp -d)
trap 'rm -rf "$STAGE"' EXIT
mkdir -p "$STAGE/$TOPDIR"
# Copy the full repo (including the vector drawables, assets and docs),
# minus build outputs and version control.
cp -a . "$STAGE/$TOPDIR/"
rm -rf "$STAGE/$TOPDIR/.git" "$STAGE/$TOPDIR/dist" "$STAGE/$TOPDIR/app/build"
find "$STAGE/$TOPDIR" -name '*.zip' -delete

rm -f "$OUT"
( cd "$STAGE" && zip -qr -X "$OUT" "$TOPDIR" )

echo "✔ $OUT ($(wc -c < "$OUT") bytes)"
echo "  Top folder: $TOPDIR/"
echo "  In Termux: unzip, cd $TOPDIR, then:  bash tools/publish.sh"
