#!/system/bin/sh
# watch.sh — poll backstop for the unified watcher.
# Started by extradim while Extra Dim (backlight engine), Night Light or
# Reading Mode is on; stops when all three are off (the watch_on file is gone).
# Re-applies the desired state every 2 s if something (LiveDisplay, the
# backlight slider, a late colour-pipeline reset) reverted it — the KCAL probe
# showed a ~3 s revert, so a one-shot write is not enough. Cheap: the helper
# only rewrites KCAL when it drifted.
# Made with ❤️ by t.me/Shivraj_editx
MODDIR=${0%/*}
DATA=${EXTRADIM_DATA:-${NIGHTKCAL_DATA:-/data/adb/extradim}}
while [ -f "$DATA/watch_on" ]; do
  sh "$MODDIR/system/bin/extradim" reapply >/dev/null 2>&1
  sleep 2
done
exit 0
