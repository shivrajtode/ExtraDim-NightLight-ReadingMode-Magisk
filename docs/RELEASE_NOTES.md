## v3.9: Tile app tied to the module, GitHub Actions build

**Added:** the tile app (v1.7) now only works when the module is installed: it checks for the helper at `/system/bin/extradim`, which only exists while the module is mounted. An APK installed on its own shows the tiles as unavailable ("Module not installed") instead of pretending to work. The tile app is now built by GitHub Actions (`.github/workflows/build-app.yml`, adapted from the appbackup repo's build.yml) and the module zip ships that CI-built APK.

**Install:** flash the module zip, **restart your phone**, then check the three tiles and try the WebUI's Diagnose tab. If a tile is still missing after the restart, run `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'` and paste `/data/adb/extradim/tile-diag.txt`.

## v3.8: Diagnose & fix, rebuilt WebUI, long-press crash gone

**Added:** Diagnose & fix — `extradim diagnose-fix` (or the WebUI's Diagnose tab) checks the engines, the app, the tiles and the listener, fixes what it can, and says what still needs a restart. After a fix that changes the tile list, a dialog asks to restart SystemUI to apply the changes. `extradim restart-systemui` and `extradim restart-listener` are available on their own too.

**Changed:** the WebUI is rebuilt — Material 3 Expressive, light and dark themes, tabs (Extra Dim / Night Light / Reading Mode / Tiles / Diagnose) instead of one long page, smooth animations. Toggles update immediately, and the Output log no longer disappears on refresh. The long-press crash is gone: it came from the old v1.3 app still running (the phone had not been restarted after flashing); the v1.6 tile app has no settings screen, so long-press opens the app info. Tile app stays v1.6. The Kotlin app rewrite is deferred to a later version.

**Install:** flash the module zip, **restart your phone**, then check the three tiles and try the WebUI's Diagnose tab. If a tile is still missing after the restart, run `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'` and paste `/data/adb/extradim/tile-diag.txt`.

## v3.7: Extra Dim really dims, tiles refuse to lie about a stale app

**Fixed:** two things the v3.6 video proved on real tulip hardware. (1) Extra Dim did nothing in the WebUI even though it said "Engine: native" and On — the framework flag flips on, but tulip's display HAL ignores the colour transform, so the panel never dims. Detect now prefers the backlight node (the proven v3.4 engine) whenever it is writable; native is only the fallback when there is no backlight node. After flashing and rebooting, the WebUI should show "Engine: backlight" and the toggle should visibly dim. (2) The new tiles never appeared because the phone still ran the old v1.3 tile app (Extra Dim tile only) — a system app only swaps at boot. `fix-tiles` now checks the running app's version before doing anything and says "reboot" instead of pretending, the WebUI shows the same warning, the installer warns at flash time, and the Action button prints the real result instead of "tiles fixed" on failure. Tile app stays v1.6 — it was never the problem.

**Install:** flash the module zip, **reboot**, then check the three tiles and the Extra Dim toggle in the WebUI. If a tile is still missing after the reboot, run `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'` and paste `/data/adb/extradim/tile-diag.txt`.

## v3.6: Tiles actually fixed, settings moved to a WebUI

**Fixed:** the tiles still missing after v3.5.1/v3.5.2. Root cause: v3.5 wrote the "tiles added" marker even when `add-tile` failed, so later updates never retried. v3.6 validates that marker on every boot, logs every add-tile result, and falls back to writing the stored tile list directly if add-tile does not stick. Same fix on demand: `su -c 'extradim fix-tiles'`, the WebUI's **Fix tiles** button, or the manager's Action button. New diagnostic: `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'` — it shows whether the app is installed, whether the tiles are registered, whether the listener that carries a tile tap to root is alive, then tries the fix and saves everything to `/data/adb/extradim/tile-diag.txt`.

**Changed:** settings moved out of the tile app into a WebUI (root manager → Modules → Extra Dim → WebUI). It runs as root, so toggles, sliders, detect, fix-tiles and diagnostics work without any root grant for the app. The tile app is now tiles-only (v1.6) — a WebUI cannot create a Quick Settings tile, so the app stays for the tiles themselves. Tile app v1.6. Nothing else changed from v3.5.2.

**Install:** Magisk / KernelSU / APatch → Modules → Install from storage → reboot. The three tiles are added to Quick Settings.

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

