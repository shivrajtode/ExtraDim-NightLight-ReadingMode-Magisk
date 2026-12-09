#!/system/bin/sh
# tile-diag.sh - see what is happening with the Quick Settings tiles.
#
# Run as root, in Termux:
#   su -c 'sh /data/adb/modules/extradim/tile-diag.sh'
#
# It prints a report, tries to fix the tiles, prints the report again, and
# saves the whole thing to /data/adb/extradim/tile-diag.txt - paste that file
# when something still does not work. It does not change any dim / night /
# reading state, and it never touches the repo or the module itself.
MODDIR=${EXTRADIM_MODDIR:-${0%/*}}
[ -d "$MODDIR/system/bin" ] || MODDIR=/data/adb/modules/extradim
DATA=${EXTRADIM_DATA:-/data/adb/extradim}
OUT=$DATA/tile-diag.txt
PKG=com.extradim.tile
DE=/data/user_de/0/$PKG/files

[ "$(id -u)" = "0" ] || { echo "run as root: su -c 'sh $0'"; exit 1; }
mkdir -p "$DATA" 2>/dev/null
# Everything below prints to the screen AND is saved to tile-diag.txt.
main() {
echo "== tile-diag $(date) =="
echo "module: $(sed -n 's/^version=//p' "$MODDIR/module.prop" 2>/dev/null) / app_version $(cat "$MODDIR/app_version" 2>/dev/null)"
echo "android: $(getprop ro.build.version.release) (API $(getprop ro.build.version.sdk)) $(getprop ro.product.manufacturer) $(getprop ro.product.device) / $(getprop ro.build.display.id)"
echo

echo "--- 1. tile app installed? ---"
pm path $PKG 2>&1 | head -n 2
dumpsys package $PKG 2>/dev/null | grep -m2 -E 'versionName|versionCode'
INST=$(dumpsys package $PKG 2>/dev/null | grep -m1 'versionCode' | grep -o '[0-9][0-9]*' | head -n 1)
SHIP=$(cat "$MODDIR/app_version" 2>/dev/null)
if [ -n "$INST" ] && [ -n "$SHIP" ] && [ "$INST" -lt "$SHIP" ] 2>/dev/null; then
  echo "App update pending: installed version $INST, this module includes version $SHIP - restart your phone, the new app only loads at boot"
fi
echo "uid: $(stat -c %u /data/data/$PKG 2>/dev/null || echo unknown)"
echo "apk in module: $(ls -l "$MODDIR/system/app/ExtraDimTile/ExtraDimTile.apk" 2>/dev/null || echo missing)"
echo

echo "--- 2. tile services registered? ---"
cmd package query-services -a android.service.quicksettings.action.QS_TILE 2>&1 | grep -i extradim || echo "(none listed)"
echo

echo "--- 3. Quick Settings list ---"
echo "sysui_qs_tiles: $(settings get secure sysui_qs_tiles 2>/dev/null)"
echo "marker tiles_added: $([ -f "$DATA/tiles_added" ] && echo yes || echo no)"
echo

echo "--- 4. listener (how a tile tap reaches root) ---"
echo "dir: $(ls -ld "$DE" 2>/dev/null || echo missing)"
echo "marker: $(cat "$DE/.listener" 2>/dev/null || echo none)"
echo "procs: $( (ps -A 2>/dev/null || ps 2>/dev/null) | grep -E 'inotifyd|fifo-loop' | grep -v grep | head -n 3 | tr -s ' ' | tr '\n' ';')"
echo "last cmd: $(cat "$DATA/last-command" 2>/dev/null || echo none)"
# Live probe: drop a harmless word the listener will pick up and log
# (cmd-handler only runs whitelisted words, "status" is not one - it just
# proves the listener is watching the folder). No dim/night/read state changes.
if [ -f "$DE/.listener" ]; then
  before=$(cat "$DATA/last-command" 2>/dev/null)
  echo "status" > "$DE/cmd" 2>/dev/null
  if [ "$(cat "$DE/.listener" 2>/dev/null)" = "fifo" ] && [ -p "$DE/cmd.fifo" ]; then
    exec 3<>"$DE/cmd.fifo" 2>/dev/null && { echo >&3 2>/dev/null; exec 3>&- 2>/dev/null; } || true
  fi
  sleep 2
  after=$(cat "$DATA/last-command" 2>/dev/null)
  if [ "$after" != "$before" ] && [ -n "$after" ]; then
    echo "listener probe: ALIVE ($after)"
  else
    echo "listener probe: NO RESPONSE - the tile tap cannot reach the helper (this is why a tile does nothing when tapped)"
  fi
  rm -f "$DE/cmd" 2>/dev/null
else
  echo "listener probe: skipped - no .listener marker (service.sh did not start one; check boot.log)"
fi
echo

echo "--- 5. engines + state ---"
sh "$MODDIR/system/bin/extradim" status 2>&1
sh "$MODDIR/system/bin/extradim" detect 2>&1 | head -n 5
echo

echo "--- 6. boot.log (tiles lines + last 15 lines) ---"
grep -i -E 'tile' "$DATA/boot.log" 2>/dev/null | tail -n 10
tail -n 15 "$DATA/boot.log" 2>/dev/null
echo

echo "--- 7. trying to fix the tiles now ---"
sh "$MODDIR/system/bin/extradim" fix-tiles 2>&1
echo
echo "sysui_qs_tiles after fix: $(settings get secure sysui_qs_tiles 2>/dev/null)"
echo
echo "== saved to $OUT - paste it when asking for help =="
}

if command -v tee >/dev/null 2>&1; then
  main 2>&1 | tee "$OUT"
else
  main
fi
