#!/system/bin/sh
# Called by inotifyd whenever a KCAL node is written:  kcal-handler.sh EVENTS FILE
# Re-applies the desired state if the write was not ours.
# (sysfs inotify is unreliable on some kernels — watch.sh polls as well.)
# Made with ❤️ by t.me/Shivraj_editx
MODDIR=${0%/*}
HELPER="$MODDIR/system/bin/extradim"
[ -x "$HELPER" ] || HELPER=extradim
sh "$HELPER" reapply >/dev/null 2>&1
exit 0
