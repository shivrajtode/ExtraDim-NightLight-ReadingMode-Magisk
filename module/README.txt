Extra Dim, Night Light & Reading Mode v3.5 (Android 8 - 17+)  -  Magisk / KernelSU / APatch module
Made with ❤️ by t.me/Shivraj_editx

Three tiles, one module — Extra Dim (dim below minimum brightness),
Night Light (warm amber screen) and Reading Mode (grayscale screen) —
for ROMs that lack them or ship them broken.
Flash it, reboot. The "Extra dim", "Night Light" and "Reading Mode" tiles
are added to Quick Settings on first boot (long-press a tile for intensity /
warmth + "keep on after restart"). No root grant needed. The helper probes
the device and picks the best engine it can use: KCAL, native, SurfaceFlinger,
backlight, or an overlay fallback.

  su -c 'extradim detect'       what this device can do (KCAL / native / SF / ...)
  su -c 'extradim test'         dims for 3 seconds, then restores
  su -c 'extradim test night'   warm screen for a few seconds, then restores
  su -c 'extradim test read'    grayscale for a few seconds, then restores
  su -c 'extradim check'        battery check: is the dim done by the display controller?
  su -c 'extradim status'       engines / states
  su -c 'extradim help'         all commands

Opt out of the idle listeners: touch /data/adb/extradim/no-listener  (then reboot)

Full docs, source and releases: https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk
