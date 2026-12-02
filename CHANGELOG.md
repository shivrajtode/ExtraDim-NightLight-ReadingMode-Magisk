# Changelog

All notable changes to this project. Made with ❤️ by t.me/Shivraj_editx

## [v3.5] - 2026-12-02
### Added
- **Docs rebuilt fresh (same version, no version bump).** The README, HOW-IT-WORKS, RELEASE_NOTES, module README and bug-report template were rewritten so Extra Dim, Night Light and Reading Mode are documented equally — each with its own section, tile, commands, engine path and test — instead of reading as an Extra Dim module with two add-ons. New big banner: `assets/banner.svg` (1200×400, three panels for the three features) with a matching rendered `assets/banner.png`.
- **Night Light + Reading Mode, unified with Extra Dim.** Three Quick Settings tiles (Extra Dim, Night Light, Reading Mode) in one module, tile app **v1.4**. The NightKCAL work (KCAL warm + grayscale, confirmed working on real tulip hardware 2026-12-02) is now part of ExtraDim itself.
- **Auto-detect** (`extradim detect`): on every call the helper probes what the device can actually do and picks the best engine per feature — KCAL, native Extra Dim / Night Light, SurfaceFlinger colour matrix, backlight scaling, or an overlay fallback.
- **KCAL engine** for Night Light (warm amber, `kcal 256 230 160` at full warmth) and Reading Mode (grayscale, `kcal_sat 128`), writing RGB + saturation straight into the MDSS driver and bypassing SurfaceFlinger/HWC entirely — the path that works where the display driver ignores colour transforms.
- **Watcher** for the KCAL path: while Night Light or Reading Mode is on, an `inotifyd` watcher plus a 2-second poll loop re-applies the KCAL values whenever a ROM service (e.g. LiveDisplay) reverts them.
- **Overlay fallback** for devices where no other engine works: amber tint for Night Light, dim tint for Extra Dim (needs *Draw over other apps* once). Reading Mode is unavailable on those devices — an overlay cannot do grayscale.
- **`nightkcal` wrapper** for compatibility with the standalone NightKCAL v1.0 module.
- **Samsung / generic support:** the engine logic now covers One UI (KCAL absent on stock Samsung kernels — SurfaceFlinger / native Night Light instead) and devices with no working engine at all (overlay fallback).
- New commands: `extradim night`, `extradim read`, `extradim night-level N`, `extradim detect`, `extradim test night`, `extradim test read`.

### Changed
- **Renamed: `ExtraDim-NightLight-ReadingMode-Magisk` → `ExtraDim-NightLight-ReadingMode-Magisk`.** The repo, module zip (`ExtraDim-NightLight-ReadingMode-v3.5.zip`), module name (`Extra Dim, Night Light & Reading Mode`), `updateJson` URL and all links now carry all three fixes. Module id stays `extradim`, so existing installs still update. The publishable repo zip is now `extradim-repo.zip` with a single top folder `ExtraDim-NightLight-ReadingMode-Magisk/` (same layout as before: unzip, `cd` into it, `bash tools/publish.sh`).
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
