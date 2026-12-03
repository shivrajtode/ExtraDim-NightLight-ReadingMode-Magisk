#!/system/bin/sh
# Action button (root manager -> Modules -> Extra Dim -> Action).
# Runs as root: re-adds the three Quick Settings tiles and logs the result.
# For full settings, open the module's WebUI in the manager instead.
MODDIR=${0%/*}
DATA=/data/adb/extradim
mkdir -p "$DATA" 2>/dev/null
{
  echo "== action $(date) =="
  sh "$MODDIR/system/bin/extradim" fix-tiles 2>&1
} >> "$DATA/boot.log" 2>&1
echo "tiles fixed (see boot.log) - open the WebUI for settings"
