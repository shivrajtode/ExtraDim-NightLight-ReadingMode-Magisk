#!/system/bin/sh
# Extra Dim v3.5 uninstall: stop the watchers, put the panel back the way it
# was, drop all state. Runs as root on module removal. Never fails because a
# node or the helper is missing.
# Made with ❤️ by t.me/Shivraj_editx
DATA=/data/adb/extradim
MODDIR=${0%/*}

# 1) stop the watchers so nothing re-applies after we restore
for p in "$DATA/watch_pid" "$DATA/kcal_ino_pid" "$DATA/bl_pid"; do
  [ -f "$p" ] && kill "$(cat "$p")" 2>/dev/null
done

# 2) let the helper restore everything it owns (KCAL defaults, SF matrix,
#    backlight, native switches) — best-effort, it may already be gone.
if [ -x "$MODDIR/system/bin/extradim" ]; then
  sh "$MODDIR/system/bin/extradim" reset >/dev/null 2>&1 || true
fi

# 3) belt and braces: restore the KCAL defaults inline from the captured
#    originals, in case the helper was missing or failed. Check the unified
#    orig file first, then the NightKCAL v1.0 one.
KCAL_DIR=""
for d in /sys/devices/platform/kcal_ctrl.0 /sys/devices/platform/*/kcal_ctrl.0 /sys/class/graphics/fb0; do
  [ -f "$d/kcal" ] && [ -f "$d/kcal_sat" ] && { KCAL_DIR=$d; break; }
done
if [ -n "$KCAL_DIR" ]; then
  ORIG=""
  [ -f "$DATA/kcal_orig" ] && ORIG="$DATA/kcal_orig"
  [ -z "$ORIG" ] && [ -f /data/adb/nightkcal/orig ] && ORIG=/data/adb/nightkcal/orig
  if [ -n "$ORIG" ]; then
    k=$(sed -n 's/^KCAL=//p' "$ORIG" 2>/dev/null)
    s=$(sed -n 's/^SAT=//p' "$ORIG" 2>/dev/null)
    e=$(sed -n 's/^EN=//p' "$ORIG" 2>/dev/null)
    [ -n "$k" ] && echo "$k" > "$KCAL_DIR/kcal" 2>/dev/null
    [ -n "$s" ] && echo "$s" > "$KCAL_DIR/kcal_sat" 2>/dev/null
    [ -n "$e" ] && echo "$e" > "$KCAL_DIR/kcal_enable" 2>/dev/null
  fi
fi

# 4) clear any SurfaceFlinger colour matrix left behind
command -v service >/dev/null 2>&1 && service call SurfaceFlinger 1015 i32 0 >/dev/null 2>&1

# 5) drop all state (unified + legacy NightKCAL)
rm -rf /data/adb/extradim /data/adb/nightkcal
exit 0
