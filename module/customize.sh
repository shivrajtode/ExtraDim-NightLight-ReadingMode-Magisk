##########################################################################################
# Extra Dim + Night Light + Reading Mode (Android 8 - 17+)
##########################################################################################

API=${API:-$(getprop ro.build.version.sdk)}

ui_print "*********************************************"
ui_print "   Extra Dim + Night Light + Reading Mode"
ui_print "   v3.8"
ui_print "*********************************************"

if ! [ "$API" -ge 26 ] 2>/dev/null; then
  abort "! Needs Android 8.0 or newer (API 26+), found API '$API'"
fi

APKDIR="$MODPATH/system/app/ExtraDimTile"
[ -f "$APKDIR/ExtraDimTile.apk" ] || abort "! ExtraDimTile.apk is missing from the zip"

ui_print "- Android API $API: the engine is picked at runtime (su -c 'extradim status')"
if [ "$API" -ge 38 ]; then
  ui_print "- API $API is newer than anything tested - after boot run: su -c 'extradim test'"
fi

ui_print "- Installing root helper: extradim (+ nightkcal compat wrapper)"
ui_print "- Installing Quick Settings tile app (systemless system app)"
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm_recursive "$APKDIR" 0 0 0755 0644 u:object_r:system_file:s0
set_perm "$MODPATH/system/bin/extradim" 0 2000 0755 u:object_r:system_file:s0
set_perm "$MODPATH/system/bin/nightkcal" 0 2000 0755 u:object_r:system_file:s0
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/cmd-handler.sh" 0 0 0755
set_perm "$MODPATH/fifo-loop.sh" 0 0 0755
set_perm "$MODPATH/bl-handler.sh" 0 0 0755
set_perm "$MODPATH/kcal-handler.sh" 0 0 0755
set_perm "$MODPATH/watch.sh" 0 0 0755
set_perm "$MODPATH/uninstall.sh" 0 0 0755
set_perm "$MODPATH/action.sh" 0 0 0755
set_perm "$MODPATH/tile-diag.sh" 0 0 0755

# Tile app v1.2+ talks to the module's idle listener (no root grant needed, any manager). Older builds
# only know "su": fine on Magisk (granted automatically), but not on KernelSU/APatch.
APPV=$(cat "$MODPATH/app_version" 2>/dev/null)
if [ "${APPV:-1}" -ge 5 ] 2>/dev/null; then
  ui_print "- Root for the tile app is automatic: Magisk gets a grant, and an idle listener"
  ui_print "  serves Magisk, KernelSU and APatch alike (nothing to unhide or grant by hand)"
else
  ui_print "- Magisk: the tile app is granted root automatically"
  ui_print "! The bundled tile app is an older build (before v1.3). KernelSU/APatch and Android 12+ ROMs"
  ui_print "  need v1.3. Rebuild it once in Termux:  bash tools/build.sh --app"
  ui_print "  (then flash the zip it puts in dist/)"
fi

# The tile app is a system app: the new APK only becomes the running one
# after a reboot. If the phone still runs an older copy, say so now instead
# of letting fix-tiles fail silently later.
if [ "$BOOTMODE" = "true" ] && command -v dumpsys >/dev/null 2>&1; then
  INST=$(dumpsys package com.extradim.tile 2>/dev/null | grep -m1 'versionCode' | grep -o '[0-9][0-9]*' | head -n 1)
  if [ -n "$INST" ] && [ -n "$APPV" ] && [ "$INST" -lt "$APPV" ] 2>/dev/null; then
    ui_print "! The app on the system is still version $INST (this module includes version $APPV)"
    ui_print "  It only updates when you restart your phone - restart now, the three tiles are added at boot"
  fi
fi

# A copy you installed by hand keeps working (same package + signature); mention it once.
if [ "$BOOTMODE" = "true" ] && command -v pm >/dev/null 2>&1; then
  case "$(pm path com.extradim.tile 2>/dev/null | head -n 1)" in
    *"/data/app/"*)
      ui_print "- Found a manually installed Extra dim app: it keeps working."
      ui_print "  For a clean module-owned copy: su -c 'pm uninstall com.extradim.tile' then reboot" ;;
  esac
fi

# Probe the engines now (best-effort: in recovery the helper cannot run, and that is fine —
# service.sh runs the same probe at boot). Never abort the install over it.
if [ -x "$MODPATH/system/bin/extradim" ]; then
  sh "$MODPATH/system/bin/extradim" detect >/dev/null 2>&1 || true
  if [ -f /data/adb/extradim/detect ]; then
    ui_print "- Detected engines:"
    ui_print "  Night Light: $(sed -n 's/^NIGHT_ENGINE=//p' /data/adb/extradim/detect 2>/dev/null)"
    ui_print "  Reading Mode: $(sed -n 's/^READ_ENGINE=//p' /data/adb/extradim/detect 2>/dev/null)"
    ui_print "  Extra Dim: $(sed -n 's/^DIM_ENGINE=//p' /data/adb/extradim/detect 2>/dev/null)"
    ui_print "  KCAL: $(sed -n 's/^KCAL=//p' /data/adb/extradim/detect 2>/dev/null) (dir: $(sed -n 's/^KCAL_DIR=//p' /data/adb/extradim/detect 2>/dev/null))"
  else
    ui_print "- Engines are probed at boot (su -c 'extradim detect' to re-run it)"
  fi
else
  ui_print "- Engines are probed at boot (su -c 'extradim detect' to re-run it)"
fi

ui_print "- Nothing in framework/SystemUI is patched; one idle listener, no polling"
ui_print "- Restart your phone, then the three tiles are added to Quick Settings (every boot until all three are present)"
ui_print "- Settings live in the module WebUI (root manager -> Modules -> Extra Dim -> WebUI)"
ui_print "- If a tile is missing: su -c 'extradim fix-tiles'  (or run tile-diag.sh to see why)"
ui_print "- Quick test after reboot:  su -c 'extradim test night'   (if it misbehaves: su -c 'extradim diag')"
