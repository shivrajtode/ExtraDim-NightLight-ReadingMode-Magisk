#!/system/bin/sh
# Action button (root manager -> Modules -> Extra Dim -> Action).
# Runs as root: re-adds the three Quick Settings tiles and logs the result.
# For full settings, open the module's WebUI in the manager instead.
# The result printed here is the real one: if fix-tiles did not finish,
# this says so instead of claiming success.
MODDIR=${0%/*}
DATA=/data/adb/extradim
mkdir -p "$DATA" 2>/dev/null
OUT=$(sh "$MODDIR/system/bin/extradim" fix-tiles 2>&1); RC=$?
{
  echo "== action $(date) =="
  echo "$OUT"
} >> "$DATA/boot.log" 2>&1
if [ "$RC" = "0" ]; then
  echo "tiles fixed - open the WebUI for settings"
else
  case "$OUT" in
    *App\ update\ pending*) echo "App update pending - restart your phone, then run the Action again" ;;
    *) echo "tiles not fixed - see boot.log (or run tile-diag.sh)" ;;
  esac
fi
