Extra Dim, Night Light & Reading Mode v3.6 (Android 8-17+)
Magisk / KernelSU / APatch module

Three Quick Settings tiles in one module: Extra Dim (dim below minimum
brightness), Night Light (warm amber screen) and Reading Mode (grayscale
screen), for ROMs that lack them or ship them broken.

Flash it, reboot. The Extra Dim, Night Light and Reading Mode tiles are
added to Quick Settings on every boot until all three are present.
Settings live in the module WebUI (root manager -> Modules -> Extra Dim
-> WebUI), which runs as root and talks to the helper directly. The
tiles need no root grant: the tile app talks to the helper through an
idle listener. If a tile is missing, run: su -c 'extradim fix-tiles'.

The helper detects the working engine for each feature on the device:
Extra Dim uses verified native Extra Dim, backlight scaling or the
SurfaceFlinger colour matrix; Night Light and Reading Mode use verified
native Night Light, KCAL, SurfaceFlinger or, for Night Light only, an
overlay fallback. Engines are verified, not assumed: a framework feature
that reports available but never activates is not used.

  su -c 'extradim detect'       show the detected engines for this device
  su -c 'extradim status'       state and engines
  su -c 'extradim test'         dim for 3 seconds, then restore
  su -c 'extradim test night'   warm screen for 10 seconds, then restore
  su -c 'extradim test read'    grayscale for 10 seconds, then restore
  su -c 'extradim diag'         diagnostic report
  su -c 'extradim diag tiles'   tiles only: app, tile list, listener
  su -c 'extradim fix-tiles'   add the three tiles now
  su -c 'sh /data/adb/modules/extradim/tile-diag.sh'  full tile report
  su -c 'extradim help'         all commands

Source and releases: https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk
