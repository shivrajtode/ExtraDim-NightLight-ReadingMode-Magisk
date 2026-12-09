# Changelog

## [v3.9] - 2026-12-09
### Added
- **Tile app is tied to the module.** The tile app (v1.7) now checks for the module before doing anything: it looks for the helper at `/system/bin/extradim`, which only exists while the module is mounted. A copy of the APK installed on its own, without the module, shows all three tiles as unavailable (subtitle "Install the module") and its taps do nothing, instead of pretending to work.
- **GitHub Actions build for the tile app.** `.github/workflows/build-app.yml` builds the tile app on GitHub (same shape as the appbackup repo's build.yml, adapted to this repo's shell build script) and uploads the APK as an artifact. The module zip ships the CI-built APK.

### Changed
- Tile app v1.6 -> v1.7 (versionCode 8 -> 9). Module v3.8 -> v3.9 (versionCode 16 -> 17).

## [v3.8] - 2026-12-09
### Added
- **Diagnose & fix.** `extradim diagnose-fix` checks the engines, the tile app, the tiles and the tile listener, fixes what it can (re-detects the engines, restarts a dead listener, re-adds missing tiles, re-applies the modes that are on), and prints a `RESULT fixed=N needs_restart=0|1 needs_systemui=0|1` line. The WebUI has a matching **Diagnose** tab and the tile app will get the same screen in a later version. `extradim restart-listener` restarts the tile listener on its own; `extradim restart-systemui` restarts SystemUI (it restarts itself when killed) so a changed tile list shows up.
- **Restart SystemUI prompt.** After a fix that changes the tile list, the WebUI shows a dialog: "Restart SystemUI to apply the changes", with **Restart SystemUI** and **Later**. The same button is in the Diagnose tab for manual use.

### Changed
- **WebUI rebuilt.** Material 3 Expressive look (light and dark themes, expressive shapes, smooth animations), tabbed layout — Extra Dim / Night Light / Reading Mode / Tiles / Diagnose — instead of one long page. Toggles now update immediately and confirm after the command runs, buttons lock while a command is running so rapid taps cannot queue up, and the Output log is append-only with timestamps: a refresh no longer clears it. All wording is plain product text.
- **Long-press no longer crashes.** The crash ("Extra dim keeps stopping") came from the old v1.3 app still running on the phone — it had not been restarted after flashing, and long-pressing its tile opened its settings screen. The v1.6 tile app has no settings screen, so long-press opens the app info instead. Restart your phone after flashing to load v1.6.
- Tile app stays v1.6 (versionCode 8). The planned Kotlin rewrite of the tile app (new package, Material 3 Expressive app, GitHub Actions build) is not in this release — it is deferred to a later version.

## [v3.7] - 2026-12-08
### Fixed
- **Extra Dim did not dim on tulip (WebUI said "Engine: native", toggle On, screen unchanged).** Root cause: `extradim detect` verified native Extra Dim by switching it on and checking the framework flag — but on tulip / InfinityX that flag flips on while the display HAL ignores the colour transform, so the framework reports Extra Dim on and the panel never dims (the original bug this module exists for; the stock tile showed On with no visible effect). Night Light's flag, by contrast, honestly stays off, which is why KCAL was picked for it and it worked. The fix: when a writable backlight node exists it is now preferred over native for Extra Dim (the backlight node writes to the panel itself — the user's own proven v3.4 workaround, `extradim engine backlight`). Native stays as the fallback when there is no backlight node. The same priority now applies before any detect file exists. `detect` re-runs at boot, so the engine switches automatically after flashing and rebooting; the WebUI should then show "Engine: backlight".
- **New tiles still not added — the mounted tile app was still v1.3.** The v3.6 video diagnosis showed the running app as versionName 1.3 / versionCode 4 (the original single-tile app: Extra Dim only), while the v3.6 zip ships v1.6 / versionCode 8. A system app only swaps at boot, so fix-tiles was adding Night/Read TileServices that did not exist in the running app — and the Action button printed "tiles fixed" even when it had failed. The fix: `extradim fix-tiles` now checks the running app's versionCode against the module's `app_version` and the registered TileServices before doing anything, and refuses with a plain "tile app is STALE — reboot now" instead of pretending. `extradim diag tiles`, `tile-diag.sh` and the WebUI (`status-json` now reports `app_version_installed` / `app_stale`) all show the same comparison, the install prints a warning at flash time when an older app is still mounted, and the Action button now prints the real result. The original v3.4 repo added its one tile the same way (`cmd statusbar add-tile` at first boot) — it worked because the mounted app actually contained that service; the mechanism was never the problem, the stale app was.

### Changed
- Tile app stays v1.6 (versionCode 8) — no app change was needed, the app was fine; the running copy was stale.

## [v3.6] - 2026-12-03
### Fixed
- **Tiles still missing after updating from v3.5 — root cause found.** v3.5 wrote `$DATA/tiles_added` even when `cmd statusbar add-tile` failed silently, so on every later update the boot script saw the marker and never retried; only the Extra Dim tile carried over from v3.4 ever appeared. v3.6 validates the marker on every boot (a stale marker is deleted and the tiles are retried), logs every add-tile exit code instead of sending it to `/dev/null`, and if add-tile still does not stick it writes the stored tile list (`settings secure sysui_qs_tiles`) directly — that list is what SystemUI actually reads. The same code runs on demand as `extradim fix-tiles`, from the WebUI's **Fix tiles** button, and from the manager's Action button (`action.sh`).
- **A diagnostic script that shows what is happening.** `tile-diag.sh` (in the module, run as root: `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'`) prints: tile app installed or not, registered TileServices, the Quick Settings list, the stale-marker state, the listener (marker, processes, and a live probe that drops a harmless word into the mailbox and checks the listener picks it up — this is what proves whether a tile tap can reach the helper at all), engines and state, boot.log tile lines, then it runs `fix-tiles` and prints the list again. Output is printed and saved to `/data/adb/extradim/tile-diag.txt`. `extradim diag tiles` prints the same tiles report without fixing anything.

### Changed
- **Settings moved from the tile app to a WebUI.** The tile app is now tiles-only (v1.6): three TileServices + the overlay service, no launcher, no settings activity. Settings live in `module/webroot/index.html`, opened from the root manager (KernelSU / KernelSU-Next / Magisk 28+ / APatch, Modules → Extra Dim → WebUI). The page runs as root through the manager's `ksu.exec` bridge, so it talks to the helper directly — no root grant for the app, no listener, no overlay prompt to change a setting. It has toggles and sliders for all three modes, engine and tile status, **Fix tiles**, **Run diagnostics**, and an overlay-permission grant button that only appears when Night Light really uses the overlay engine. The WebUI accepts the different managers' `exec` shapes (KernelSU callback form, WebUI-Next Promise form, APatch bare-string form). A QS tile cannot come from a WebUI, so the tile app stays for the tiles themselves.
- Tile app **v1.6** (versionCode 8). No engine, watcher or tile behaviour changed from v3.5.2 except the tile-adding fix above.

## [v3.5.2] - 2026-12-03
### Fixed
- **Publish no longer fails on-device with `cannot find symbol: class StatusBarManager`.** The v3.5.1 settings screen called `StatusBarManager.requestAddTileService` (Android 13) directly. That compiles against Google's platform-35 `android.jar`, but Termux's `ecj` android.jar — the one `app/build.sh` picks up on the phone — has `TileService` and passes the build script's check, yet contains no `StatusBarManager`, so `javac` failed and `publish.sh` correctly refused to ship a stale APK. The "Add tiles" prompt now reaches `requestAddTileService` through reflection (string service name `"statusbar"`, method looked up at runtime), so the app compiles against any API 24+ jar and the prompt still only runs on Android 13+, where the API exists. No behaviour change on the phone: same prompt, same one-at-a-time tile adding.
- **`app/build.sh` safety net:** if `javac` ever fails again with the local android.jar, it retries once with Google's official SDK android.jar (downloaded to `~/.android/android.jar`) instead of failing outright, and the script now documents that the ecj jar is incomplete.

### Changed
- Tile app **v1.5.1** (versionCode 7). No engine, tile or settings behaviour changed from v3.5.1.

## [v3.5.1] - 2026-12-03
### Fixed
- **Extra Dim no longer dims for one second and reverts on tulip.** Two causes, both fixed. (1) Engines are now verified, not assumed: `extradim detect` switches native Extra Dim on and checks it actually activates, and the native-failure fallback prefers the backlight node over the SurfaceFlinger matrix. On tulip the framework reports Extra Dim available but never activates it, and the display HAL ignores the SurfaceFlinger matrix, so the old fallback dimmed briefly and then the screen came back. The verified dim engine is now recorded in the config and used on every call. (2) Watcher race: the watcher started before the state file was saved, so its first reapply read the stale all-off state and undid the dim about a second after the tap. State is now saved before applying, in every path that turns a mode on or off.
- **All three tiles are added to Quick Settings.** The boot script used to write its "tiles added" marker even when `add-tile` failed silently, so only the Extra Dim tile carried over from v3.4 appeared and Night Light / Reading Mode stayed in the Edit-tiles pool. It now verifies all three against the stored tile list and retries on the next boot until they are present. The settings screen can also add a missing tile through the system prompt (Android 13+).
- **Settings no longer reports "Not detected yet".** The helper never mirrored the detected engines to the settings the app can read. Detection (engines and summary) is now mirrored on every state change and after `detect`, so the settings screen shows the real engines.
- **Overlay permission is no longer requested on devices that do not need it.** The settings screen always showed an "Open overlay permission" button, even when Night Light runs on KCAL. It is now shown only when the detected Night Light engine is the overlay fallback and the permission is not yet granted. The overlay fallback itself is unchanged (Night Light only).
- **Overlay dim tint removed from the docs.** Nothing ever used it; Extra Dim has no overlay engine.

### Changed
- Tile app **v1.5**: proper launcher icon (adaptive icon + legacy PNGs, sun and crescent moon on the module's purple), tile labels use consistent capitalisation (Extra Dim, Reading Mode).
- Module and app wording is neutral product language throughout; informal notes and promotional lines were removed from the module, the settings screen and the docs. Author credit stays in `module.prop` (`author=Shivraj_editx`).

## [v3.5] - 2026-12-02
### Added
- **Docs rebuilt fresh (same version, no version bump).** The README, HOW-IT-WORKS, RELEASE_NOTES, module README and bug-report template were rewritten so Extra Dim, Night Light and Reading Mode are documented equally — each with its own section, tile, commands, engine path and test — instead of reading as an Extra Dim module with two add-ons. New big banner: `assets/banner.svg` (1200×400, three panels for the three features) with a matching rendered `assets/banner.png`.
- **Night Light + Reading Mode, unified with Extra Dim.** Three Quick Settings tiles (Extra Dim, Night Light, Reading Mode) in one module, tile app **v1.4**. The NightKCAL work (KCAL warm + grayscale, confirmed working on real tulip hardware 2026-12-02) is now part of ExtraDim itself.
- **Auto-detect** (`extradim detect`): on every call the helper probes what the device can actually do and picks the best engine per feature — KCAL, native Extra Dim / Night Light, SurfaceFlinger colour matrix, backlight scaling, or an overlay fallback.
- **KCAL engine** for Night Light (warm amber, `kcal 256 230 160` at full warmth) and Reading Mode (grayscale, `kcal_sat 128`), writing RGB + saturation straight into the MDSS driver and bypassing SurfaceFlinger/HWC entirely — the path that works where the display driver ignores colour transforms.
- **Watcher** for the KCAL path: while Night Light or Reading Mode is on, an `inotifyd` watcher plus a 2-second poll loop re-applies the KCAL values whenever a ROM service (e.g. LiveDisplay) reverts them.
- **Overlay fallback** for devices where no other engine works: amber tint for Night Light (needs *Draw over other apps* once). Reading Mode is unavailable on those devices — an overlay cannot do grayscale.
- **`nightkcal` wrapper** for compatibility with the standalone NightKCAL v1.0 module.
- **Samsung / generic support:** the engine logic now covers One UI (KCAL absent on stock Samsung kernels — SurfaceFlinger / native Night Light instead) and devices with no working engine at all (overlay fallback).
- New commands: `extradim night`, `extradim read`, `extradim night-level N`, `extradim detect`, `extradim test night`, `extradim test read`.

### Changed
- **Renamed: `ExtraDim-Magisk` → `ExtraDim-NightLight-ReadingMode-Magisk`.** The repo, module zip (`ExtraDim-NightLight-ReadingMode-v3.5.zip`), module name (`Extra Dim, Night Light & Reading Mode`), `updateJson` URL and all links now carry all three fixes. Module id stays `extradim`, so existing installs still update. The publishable repo zip is now `extradim-repo.zip` with a single top folder `ExtraDim-NightLight-ReadingMode-Magisk/` (same layout as before: unzip, `cd` into it, `bash tools/publish.sh`).
- The tile app (v1.4) now ships three tiles instead of one; `tools/build.sh --app` expects app versionCode **5** and writes it to `module/app_version`.
- `tools/build.sh` aborts if the tile APK is missing from `module/system/app/ExtraDimTile/`, and sets the executable bit on all module scripts (`nightkcal`, `watch.sh`, `kcal-handler.sh`, `bl-handler.sh`, `cmd-handler.sh`, `fifo-loop.sh`, `service.sh`, `uninstall.sh`, `customize.sh`, `update-binary`).
- Repo description and topics updated for Night Light + Reading Mode; `tools/make-repo-zip.sh` and `PUBLISH.txt` added for publishing from Termux.

### Notes
- **Honest limits:** the unified v3.5 build is verified on VM only — the KCAL path itself was confirmed working on real tulip hardware as NightKCAL v1.0 (2026-12-02). Samsung support is expected from the engine logic, **not tested on real Samsung hardware**. Grayscale needs KCAL or SurfaceFlinger; an overlay cannot do it. The module adds its **own** Night Light / Reading Mode tiles — it does not patch framework or SystemUI, so it cannot force a stock Night Light that the framework/HAL lacks. LiveDisplay may fight the KCAL values; the watcher holds them, or set LiveDisplay to Off.

## [v3.4] - 2026-10-31
### Added
- **Backlight engine** (`extradim engine backlight`, `extradim test backlight`): for panels where neither the hardware colour transform nor GPU composition dims. Scales the panel backlight and keeps it scaled with an `inotifyd` watcher. Opt-in and experimental.
- Docs now say plainly that GPU composition cannot help on drivers that declare `SKIP_CLIENT_COLOR_TRANSFORM` (Qualcomm's does).

## [v3.3] - 2026-10-29
### Added
- **GPU-composition assist** (`extradim gpu on|off`, `extradim test gpu`, `GPU=1` in the config) for ROMs whose display driver ignores colour transforms: SurfaceFlinger holds the matrix but nothing dims, and Android's own Extra Dim / Night Light fail too. It forces GPU composition only while dimmed and only undoes what it did itself.
- `extradim diag` prints the GPU state, HWC colour-transform capability lines, the backlight nodes and a hint when the matrix is in SurfaceFlinger but the screen may not have changed.

## [v3.2] - 2026-10-28
### Added
- **Sturdier no-root path.** The boot script now searches toybox and every manager's busybox for `inotifyd`, and falls back to a blocking named-pipe listener when there is none (tile app **v1.3** pokes it). `/data/adb/extradim/boot.log` records what happened.
- `extradim diag [probe]`: one report to paste when something doesn't work. `extradim engine sf|auto`: switch engines.
- **Native engine check (Android 12+).** If the framework accepts the settings but does not activate Extra Dim, the helper switches to the SurfaceFlinger engine by itself.

## [v3.1] - 2026-10-24
### Added
- **Root is automatic.** Magisk: the boot script grants the tile app root once (never overriding your choice). **KernelSU / APatch / Magisk:** an idle `inotifyd` listener lets the tile app send commands without any root grant, so nothing has to be unhidden under *show system apps*.
- Tile app **v1.2**: sends commands through that listener, falling back to `su` when it isn't running.
- Release zip is now named `ExtraDim-NightLight-ReadingMode-<version>.zip`.

### Notes
- The one idle listener replaces the old "nothing in the background" claim. It does no polling. Opt out with `touch /data/adb/extradim/no-listener`.

## [v3.0] - 2026-10-22
### Added
- **Android 8 → 17+**: the module installs on API 26 and newer (previously Android 10/11 only).
- **Two engines**, picked automatically: the real Extra Dim settings on Android 12+ ROMs whose framework reports it as available, the SurfaceFlinger colour matrix everywhere else.
- Tile app **v1.1** reads the helper's own settings keys (`extradim_*`) first.
- `extradim status` shows engine and API; `ENGINE=sf` in the config forces the SurfaceFlinger engine.
- GitHub repo with docs, artwork, `tools/build.sh` and `tools/publish.sh`.

### Safety
- On Android 12+ the helper never writes AOSP's `reduce_bright_colors_*` keys unless `dumpsys color_display` reports the feature as available.

## [v2.0] - 2026-10-21
- Tile app bundled in the module as a systemless system app; tile added to Quick Settings on first boot.

## [v1.3] - [v1.0]
- Root helper (`extradim`) with the SurfaceFlinger matrix, `test` and `check` commands, restart-aware state (boot counter), Quick Settings tile app and a Termux build script.
