## v3.5.2: Publish build fix (no behaviour change)

**Fixed:** `bash tools/publish.sh` failed on-device in v3.5.1 with `javac` errors — `cannot find symbol: class StatusBarManager`. Termux's `ecj` android.jar has `TileService` but no `StatusBarManager`, so the direct Android 13 `requestAddTileService` call in the settings screen would not compile on the phone (it compiled on the VM against the platform-35 SDK jar). The call now goes through reflection, so the tile app builds with the Termux jar and the "Add tiles" prompt works exactly as before on Android 13+. `app/build.sh` also retries once with the official SDK jar if compilation ever fails again. Tile app v1.5.1. Nothing else changed from v3.5.1.

**Install:** Magisk / KernelSU / APatch → Modules → Install from storage → reboot. The three tiles are added to Quick Settings.

## v3.5.1: Verified engines, all three tiles, no overlay prompt

**Fixed:** Extra Dim no longer dims for one second and reverts on tulip — engines are now verified, not assumed (`detect` checks native Extra Dim actually activates; the fallback prefers backlight over the SurfaceFlinger matrix the HAL ignores). All three tiles are now added to Quick Settings (verified against the stored tile list, retried on boot; the settings screen can also add a missing tile). Settings shows the detected engines instead of "Not detected yet". The overlay permission prompt appears only when Night Light really uses the overlay engine.

**Install:** Magisk / KernelSU / APatch → Modules → Install from storage → reboot. The three tiles are added to Quick Settings.

## v3.5: Extra Dim + Night Light + Reading Mode, auto-detect

**Three features, one module — equally.** Extra Dim, Night Light and Reading Mode each get their own tile, commands and engine; the docs were rebuilt fresh in v3.5 so no feature reads as an afterthought to another.

**What's new**
- **Three tiles, one module.** Extra Dim, Night Light and Reading Mode — the NightKCAL work (KCAL warm + grayscale) is now part of ExtraDim itself, tile app v1.4.
- **Auto-detect** (`su -c 'extradim detect'`): the helper probes the device and picks the best engine per feature — KCAL, native Extra Dim / Night Light, SurfaceFlinger colour matrix, backlight scaling, or an overlay fallback for Night Light (amber only, no grayscale).
- **KCAL engine** for Night Light (warm amber) and Reading Mode (grayscale), with a watcher that holds the values against ROM services (e.g. LiveDisplay) that revert them every few seconds. If yours still flickers, set LiveDisplay to **Off** in Settings → Display → LiveDisplay.
- Samsung / One UI and generic no-engine devices are now covered by the same logic (KCAL is absent on stock Samsung kernels; the module falls back to SurfaceFlinger / native Night Light / overlay). **Not tested on real Samsung hardware yet** — reports welcome.
- Still: no root grant needed (idle listeners), Android 8 → 17+, systemless — nothing in framework or SystemUI is patched.

**Install:** Magisk / KernelSU / APatch → Modules → Install from storage → reboot. The three tiles are added to Quick Settings.

**Verified:** NightKCAL v1.0 was confirmed working on real hardware — Redmi Note 6 Pro (tulip), InfinityX 3.12, Android 16 — on 2026-12-02. The unified **v3.5.1 build itself is verified on VM only** so far; please report what you see (paste `extradim diag probe`).

