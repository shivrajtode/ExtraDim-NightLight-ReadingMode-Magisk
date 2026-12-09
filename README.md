<div align="center">

<img src="assets/banner.svg" alt="Extra Dim • Night Light • Reading Mode — three tiles, one module, for ROMs that lack them" width="100%">

<br>

[![Release](https://img.shields.io/github/v/release/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk?style=for-the-badge&color=FFC857&labelColor=1D1B4B&logo=github&logoColor=white)](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/releases/latest)
[![Android](https://img.shields.io/badge/Android-8%20%E2%86%92%2017%2B-3DDC84?style=for-the-badge&labelColor=1D1B4B&logo=android&logoColor=white)](#-compatibility)
[![Root managers](https://img.shields.io/badge/Magisk%20%C2%B7%20KernelSU%20%C2%B7%20APatch-module-00AF9C?style=for-the-badge&labelColor=1D1B4B)](#-install)
[![License](https://img.shields.io/github/license/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk?style=for-the-badge&color=6C5CE7&labelColor=1D1B4B)](LICENSE)
[![Telegram](https://img.shields.io/badge/Telegram-Shivraj__editx-26A5E4?style=for-the-badge&labelColor=1D1B4B&logo=telegram&logoColor=white)](https://t.me/Shivraj_editx)

### 🌙 Extra Dim · Night Light · Reading Mode — three tiles, one module

Stock and custom ROMs that skipped these features — or ship them broken — get all three back:<br>
a screen that **dims below minimum brightness**, a **warm amber** screen for the evening,<br>
and a **grayscale** screen for reading. Each one gets its own Quick Settings tile,<br>
its own engine, and **no root grant to fiddle with**.

</div>

---

## ✨ Three features, one module

### 🔆 Extra Dim — dim below minimum brightness

Your screen at night is still too bright, even on the lowest brightness. Extra Dim
scales the colour output down further, so the panel goes darker than the brightness
slider allows.

| | |
|---|---|
| **Tile** | **Extra Dim** — tap to toggle, long-press for intensity |
| **Commands** | `extradim on [0-100]` · `extradim off` / `toggle` · `extradim level N` |
| **Test it** | `su -c 'extradim test'` — dims for 3 s, then restores itself |
| **Battery check** | `su -c 'extradim check'` — does the dim stay on the display controller, or fall back to the GPU? |
| **Engines** | Native Extra Dim (Android 12+, verified by activation) → backlight scaling → SurfaceFlinger colour matrix |
| **Intensity** | 0–100, higher = dimmer. Default curve is non-linear (gamma-safe); the strongest setting scales each colour channel to about 0.29, so it can't black the screen out |

### 🌇 Night Light — a warm amber screen for the evening

Blue light at night keeps you awake. Night Light cuts the blue out, so the screen
turns warm amber. This module ships its **own** Night Light tile and engine, so it
works even on ROMs whose stock Night Light tile does nothing.

| | |
|---|---|
| **Tile** | **Night Light** — tap to toggle, long-press for warmth |
| **Commands** | `extradim night` (toggle) · `extradim night on` / `off` · `extradim night-level N` (warmth 0–100) |
| **Test it** | `su -c 'extradim test night'` — warm screen for a few seconds, then restores |
| **Engines** | Native Night Light (verified by activation) → KCAL warm (`kcal 256 230 160` at full warmth) → SurfaceFlinger warm matrix → overlay amber tint |
| **Warmth** | 0–100. At 100 the screen is `256 230 160` (verified amber on tulip); at 50 it is `256 243 208`. Red stays at 256 |

### 📖 Reading Mode — a grayscale screen for reading

Reading Mode strips the colour out of the screen, so long reads are easier on the
eyes and less distracting. This module ships its **own** Reading Mode tile and engine,
so it works even on ROMs whose stock reading mode does nothing.

| | |
|---|---|
| **Tile** | **Reading Mode** — tap to toggle |
| **Commands** | `extradim read` (toggle) · `extradim read on` / `off` |
| **Test it** | `su -c 'extradim test read'` — grayscale for a few seconds, then restores |
| **Engines** | KCAL saturation (`kcal_sat 128`) → SurfaceFlinger saturation matrix. **No overlay engine exists for this one** — an overlay tint cannot make a screen grayscale, so on devices where neither KCAL nor SurfaceFlinger works, Reading Mode is unavailable |
| **Composes with Night Light** | Reading Mode keeps the current warm `kcal` values, so Night Light + Reading Mode together give a warm grayscale screen |

---

## ✨ Highlights

| | |
|---|---|
| 🔆 **Extra Dim** | Real dimming below minimum brightness — the same compositor-level colour matrix AOSP uses. No "draw over apps", no screen-overlay warnings. |
| 🌇 **Night Light** | A warm amber screen for the evening — the module's **own** tile, so it works even on ROMs whose stock Night Light does nothing. |
| 📖 **Reading Mode** | A grayscale screen for reading — the module's **own** tile, so it works even on ROMs whose stock reading mode does nothing. |
| 🧩 **Three tiles + sliders** | **Extra Dim**, **Night Light** and **Reading Mode** tiles. Tap to toggle, long-press for intensity / warmth and *Keep on after restart*. |
| 🧠 **Picks the right engine** | On every call the helper probes what the device can actually do — KCAL, native Extra Dim / Night Light, SurfaceFlinger, backlight, or a plain overlay — and uses the best path that works **per feature**. Run `su -c 'extradim detect'` to see what your device can do. See [docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md). |
| 🔋 **Battery-aware** | `extradim check` tells you whether the dim stays on the display controller or falls back to the GPU. No polling, except the KCAL watcher — and only while Night Light or Reading Mode is on. |
| 🔑 **No root grant needed** | Magisk gets the grant automatically. On **KernelSU and APatch** (which hide system apps in their root list and have no command to grant root) the tiles talk to the module's idle listeners instead, so there is nothing to unhide or allow. |
| ♻️ **Restart = back to normal** | After any restart the dim, the warm screen and the grayscale are gone and the tiles read Off, unless you enable *Keep on after restart* (same as AOSP). |
| 🛡️ **Systemless** | Nothing in framework or SystemUI is patched. The tiles are a plain app shipped as a systemless system app. |

<div align="center">
<img src="assets/ui-preview.png" alt="Extra Dim: Quick Settings tile and intensity page (illustration)" width="88%">
<img src="assets/ui-preview-night.png" alt="Night Light: Quick Settings tile and warmth page (illustration)" width="88%">
<img src="assets/ui-preview-read.png" alt="Reading Mode: Quick Settings tile and grayscale page (illustration)" width="88%">
</div>

## 📲 Install

1. Download **`ExtraDim-NightLight-ReadingMode-v3.9.zip`** from [Releases](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/releases/latest).
2. **Magisk / KernelSU / APatch → Modules → Install from storage**, pick the zip, reboot.
3. After boot the **Extra Dim**, **Night Light** and **Reading Mode** tiles are added to Quick Settings. Tap one. That's it: no root prompt, nothing to enable under *show system apps*.

> [!TIP]
> Don't want the idle listeners? `touch /data/adb/extradim/no-listener` and reboot. The tiles then fall back to `su`, which needs a root grant (automatic on Magisk, manual on KernelSU/APatch).

> [!NOTE]
> Already installed the tile app by hand? It keeps working (same package and signature). For a clean module-owned copy run `su -c 'pm uninstall com.extradim.tile'` and reboot.

## 🧪 Verify in 30 seconds

```sh
su -c 'extradim detect'      # what this device can do: KCAL / native / SF / backlight / overlay
su -c 'extradim test'         # Extra Dim: dims for 3 s, then restores itself
su -c 'extradim test night'   # Night Light: warm screen for a few seconds, then restores
su -c 'extradim test read'    # Reading Mode: grayscale for a few seconds, then restores
su -c 'extradim check'        # battery check: display controller or GPU?
su -c 'extradim status'       # engines, states, Android API
su -c 'extradim diag'         # full report to paste into an issue
```

If a test doesn't change the screen, please [open an issue](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/issues/new?template=bug_report.md) with the output of `su -c 'extradim diag probe'` — and say **which feature** (Extra Dim, Night Light or Reading Mode) failed.

## 🎚️ Use

### Extra Dim

| Command | What it does |
|---|---|
| `extradim on [0-100]` | Turn Extra Dim on, optionally set intensity (higher = dimmer) |
| `extradim off` / `toggle` | Turn Extra Dim off / flip |
| `extradim level N` | Change Extra Dim intensity, applied live if on |
| `extradim test` | Dim for 3 s, then restore |
| `extradim check` | Battery check: display controller or GPU? |
| `extradim engine sf\|auto\|backlight` | Force the SurfaceFlinger engine, let it choose, or scale the panel backlight instead (last resort, experimental) |
| `extradim gpu on\|off` | Force GPU composition while dimmed (for drivers that ignore colour transforms) |

### Night Light

| Command | What it does |
|---|---|
| `extradim night` | Toggle Night Light (warm amber screen) |
| `extradim night on` / `off` | Turn Night Light on / off |
| `extradim night-level N` | Set Night Light warmth (0–100), applied live if on |
| `extradim test night` | Warm screen for a few seconds, then restore |

### Reading Mode

| Command | What it does |
|---|---|
| `extradim read` | Toggle Reading Mode (grayscale screen) |
| `extradim read on` / `off` | Turn Reading Mode on / off |
| `extradim test read` | Grayscale for a few seconds, then restore |

### Shared (all three)

| Command | What it does |
|---|---|
| `extradim status` | States, engines, API |
| `extradim detect` | Probe the device and print which engine each feature will use |
| `extradim persist 0\|1` | Keep on after restart (default **0**) — Extra Dim; Night Light and Reading Mode have their own persist keys in the tile settings |
| `extradim diag [probe]` | Diagnostic report (add `probe` for a 1-second raw SurfaceFlinger test) |

Everything is also on the tiles: **tap** = on/off. Settings (intensity, warmth, *Keep on after restart*) live in the module WebUI — long-pressing a tile opens the app info.

## 📱 Compatibility

| Feature | Device / Android | Engine | Status |
|---|---|---|---|
| Extra Dim | 8.0 – 8.1 (API 26–27) | SurfaceFlinger | 🧪 expected to work |
| Extra Dim | 9 (API 28) | SurfaceFlinger | 🧪 expected to work |
| Extra Dim | 10 – 11 (API 29–30) | SurfaceFlinger | ✅ verified on Android 11 |
| Extra Dim | 12 – 17+ (API 31+) | **Native** when the framework reports Extra Dim as available, otherwise SurfaceFlinger | 🧪 expected to work |
| Night Light + Reading Mode | Redmi Note 6 Pro (tulip), InfinityX 3.12, Android 16 (API 36) | **KCAL** (warm + grayscale), backlight for Extra Dim | ✅ verified on real hardware — NightKCAL v1.0 confirmed working 2026-12-02; the unified v3.6 build is verified on VM only so far |
| Night Light + Reading Mode | Samsung, One UI (API 31+) | SurfaceFlinger for both; native Night Light if the framework has it; **KCAL is absent on stock Samsung kernels** | 🧪 expected, **not tested on real Samsung hardware** |
| Night Light | Generic device with no working engine | Overlay fallback (amber tint only) | 🧪 expected to work |
| Reading Mode | Generic device with no working engine | **Unavailable** — an overlay cannot do grayscale | — |
| Extra Dim | Generic device with no working engine | Overlay fallback (dim tint) | 🧪 expected to work |

> [!NOTE]
> 🧪 means the logic is covered by automated simulation of each Android version but not yet confirmed on real hardware. Reports (working or not) are very welcome.

**Android 12+ ROMs where Extra Dim is "not available":** the module never writes AOSP's `reduce_bright_colors_*` settings there (the framework hasn't set its colour transform up, so doing so could blank the screen). It uses the SurfaceFlinger engine and its own settings keys instead. The tile app must be **v1.4 or newer** for the three tiles; the zip published by `tools/publish.sh` already contains it, and when building from source run `bash tools/build.sh --app` once.

**Samsung / One UI:** stock Samsung kernels have no KCAL sysfs, so Night Light and Reading Mode cannot use the KCAL path there. What usually works instead is the SurfaceFlinger colour matrix (the same path as Extra Dim), and on many One UI builds the stock Night Light is present anyway. The module adds its **own** Night Light and Reading Mode tiles — it does **not** patch the framework or SystemUI, so it cannot fix or force the stock Night Light. Samsung support is expected from the engine logic, but it has **not been tested on real Samsung hardware** — please report what you see.

**Devices with no working engine:** if KCAL, native and SurfaceFlinger all fail, Night Light falls back to a plain amber overlay tint. Grayscale cannot be done with an overlay, so Reading Mode is unavailable on those devices. The overlay needs *Draw over other apps* granted once to the tile app; the permission is only requested in that case.

## 🔍 How it works

```mermaid
flowchart LR
    T["🔆 Quick Settings tiles<br/>Extra Dim · Night Light · Reading Mode"] --> H["su → extradim<br/>root helper"]
    H --> D{"detect:<br/>what can this<br/>device do?"}
    D -- "KCAL present" --> K["KCAL<br/>MDSS RGB + saturation"]
    D -- "Android 12+ and the framework<br/>says available" --> N["Real Extra Dim settings<br/>→ ColorDisplayService"]
    D -- "otherwise" --> SF["SurfaceFlinger<br/>colour matrix · code 1015"]
    D -- "colour transforms ignored" --> B["Backlight<br/>scale the panel"]
    D -- "nothing else works" --> O["Overlay<br/>amber / dim tint"]
    K --> P["📱 Panel warmed /<br/>grayscaled / dimmed"]
    N --> P
    SF --> P
    B --> P
    O --> P
    classDef a fill:#6C5CE7,stroke:#6C5CE7,color:#fff
    classDef b fill:#FFC857,stroke:#FFC857,color:#0B1020
    classDef c fill:#00AF9C,stroke:#00AF9C,color:#fff
    class T,P a
    class H,D b
    class K,N,SF,B,O c
```

Each feature takes its own path through that flow:

- **Extra Dim** ends in a colour matrix pushed to SurfaceFlinger — the same call Android's own Extra Dim makes. The SurfaceFlinger engine makes that call from a root helper, so the result is the real thing without patching the framework.
- **Night Light** warms the screen by cutting blue: KCAL writes RGB multipliers straight into the display driver, or the SurfaceFlinger engine sends a warm matrix, or the native framework Night Light is used when it is available.
- **Reading Mode** removes saturation: KCAL writes `kcal_sat 128`, or the SurfaceFlinger engine sends a saturation matrix.

On devices where the display driver ignores colour transforms entirely, KCAL writes RGB and saturation straight into the display driver instead — which is how Night Light and Reading Mode work on the Redmi Note 6 Pro. Details, sources and the numbers behind the intensity curve are in **[docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md)**.

### The tulip story (why this module exists)

On the Redmi Note 6 Pro (InfinityX 3.12, Android 16) the stock Night Light and Reading Mode tiles showed up in Quick Settings but did nothing: they send a colour matrix to SurfaceFlinger and the Qualcomm display HAL silently ignores it — the matrix showed up in `dumpsys SurfaceFlinger` (0.500 on the diagonal) while the panel never changed. Extra Dim had the same problem and was fixed with backlight scaling, which dims but cannot warm or grayscale. KCAL was the remaining path: warm `256 230 160` went amber and `kcal_sat 128` went grayscale — but only for ~3 seconds, because LiveDisplay re-applies the defaults. So the module runs a watcher (inotifyd + a 2-second poll) that re-applies the KCAL values while a mode is on. That is the whole fix, and it is why `extradim detect` exists: no two devices fail in the same way.

## ⚠️ Limitations

### Extra Dim

- **SurfaceFlinger engine:** Night Light, colour inversion and colour correction share the same matrix slot. Changing one replaces the dim until you toggle Extra Dim off and on. (The native engine on Android 12+ composes them properly.)
- Auto-brightness is not re-tuned for the dim (native Android 12+ does that).
- If `extradim check` says **WARNING**, your panel pipeline dims on the GPU: extra power, and DRM video may go black. AOSP hides Extra Dim on such devices for the same reason.
- **Backlight engine (opt-in):** it dims by lowering the panel backlight, so it only suits panels with a writable backlight node, you may see a brief flash at wake-up before it re-applies, and very low backlight values can flicker on PWM panels.
- `extradim gpu on` costs battery: every frame is composed on the GPU while the dim is on (`extradim check` will say so).
- Why is the strongest dim capped? By default (`CURVE=nonlinear`) the strongest setting scales each colour channel to about 0.29, which can't black the screen out. If 100% isn't dim enough on your panel, put `CURVE=linear` into `/data/adb/extradim/config` for AOSP's linear-space curve (a safety floor `MINF=100` still applies).

### Night Light

- **LiveDisplay may fight KCAL.** On ROMs with a LiveDisplay service (Lineage-based), it can re-apply the default KCAL values every few seconds. A watcher re-applies the module's values while Night Light is on, so it holds — or set LiveDisplay to **Off** in Settings → Display → LiveDisplay to stop the fight.
- **The module cannot patch framework Night Light.** It adds its **own** Night Light tile and engine. If the stock Night Light is broken on your ROM because the framework or HAL lacks it, the stock toggle stays broken — use this module's tile instead.
- The SurfaceFlinger engine writes its matrix from outside the system, so a ROM feature that re-sends its own matrices (Display White Balance, Night Light) can replace it.

### Reading Mode

- **Grayscale needs KCAL or SurfaceFlinger — an overlay cannot do it.** On a device where only the overlay fallback works, Reading Mode is unavailable.
- **LiveDisplay may fight KCAL** the same way as Night Light (see above) — the same watcher holds the grayscale values while Reading Mode is on.

### All three

- **Not tested on real Samsung hardware.** Samsung support (SurfaceFlinger / native Night Light, no KCAL) is expected from the engine logic only. If you try it on a Samsung, please report the result.
- The no-grant path needs `inotifyd` or `mkfifo` (toybox or the manager's busybox); if neither works the tile falls back to `su`.
- Verified on Android 11 with Magisk, and on the Redmi Note 6 Pro (tulip, InfinityX 3.12, Android 16) for the KCAL Night Light / Reading Mode path via NightKCAL v1.0. The unified v3.6 build itself is verified on VM only so far (see the table above).

## ❓ FAQ

<details>
<summary><b>Extra Dim: it says on, but the screen doesn't dim</b></summary>

Run `su -c 'extradim diag probe'`.

- If the *SurfaceFlinger colour transform* lines show your dim (for example `0.742` on the diagonal) but the screen didn't change, the **display driver ignores colour transforms**. Android's own Extra Dim, Night Light and reading modes fail on such ROMs too. Two workarounds, try them in this order:
  1. `su -c 'extradim test gpu'`. If it dims, `su -c 'extradim gpu on'` forces GPU composition while dimmed so SurfaceFlinger applies the dim itself (same switch as Developer options → *Disable HW overlays*). It costs GPU work, and it does **not** help on Qualcomm drivers, which tell SurfaceFlinger never to apply the transform itself.
  2. `su -c 'extradim test backlight'`. If it dims, `su -c 'extradim engine backlight'` scales the panel backlight instead of the colours (experimental, see below).
- If the native engine is in use on an Android 12+ ROM, the helper already switches to the SurfaceFlinger engine when the framework doesn't activate Extra Dim. You can force it: `su -c 'extradim engine sf'`.
- Still nothing? Paste the `diag probe` output in an issue.
</details>

<details>
<summary><b>Night Light: it turns on, but the screen isn't warm</b></summary>

Run `su -c 'extradim detect'` and `su -c 'extradim test night'`.

- If `detect` says Night Light is using the **overlay** engine, you will only get a faint amber tint — the real warm path (KCAL / native / SurfaceFlinger) isn't available on this device. That is the honest limit of the overlay.
- If `detect` says **KCAL** but the warmth fades after a few seconds, LiveDisplay is fighting it — see the LiveDisplay note under Limitations. Check with `su -c 'extradim status'` that the watcher is running.
- If `detect` says **SurfaceFlinger** and the matrix shows in `diag probe` but the screen doesn't change, the display driver ignores colour transforms (same as the Extra Dim answer above) — KCAL or backlight can't warm a screen, so on that device Night Light can only fall back to the overlay tint.
- Still nothing? Paste the `detect` and `diag probe` output in an issue, and say Night Light failed.
</details>

<details>
<summary><b>Reading Mode: it turns on, but the screen isn't grayscale</b></summary>

Run `su -c 'extradim detect'` and `su -c 'extradim test read'`.

- If `detect` says Reading Mode has **no engine**, the device has neither KCAL nor a working SurfaceFlinger path, and an overlay cannot do grayscale — Reading Mode is genuinely unavailable on that device. Nothing to force; say so in an issue with your `detect` output and it may help the engine table.
- If `detect` says **KCAL** but the grayscale fades after a few seconds, LiveDisplay is fighting it — same watcher / LiveDisplay answer as Night Light.
- If it goes grayscale and stays grayscale, but Night Light warmth disappears at the same time, the two modes are sharing one SurfaceFlinger matrix slot — toggle Reading Mode off and on again after changing Night Light, or use the KCAL engine where the two compose properly.
</details>

<details>
<summary><b>Night Light / Reading Mode turn on, then the screen goes back to normal after a few seconds</b></summary>

That is a ROM service (usually LiveDisplay on Lineage-based ROMs) re-applying the default KCAL values. The module runs a watcher while a mode is on that re-applies the warm / grayscale values whenever they drift, so it should hold — check with `su -c 'extradim status'` that the watcher is running. If you still see flicker, set LiveDisplay to **Off** in Settings → Display → LiveDisplay; stopping the fight is cleaner than winning it every two seconds.
</details>

<details>
<summary><b>The tiles don't appear in Quick Settings</b></summary>

They are added on every boot until all three are present. **Restart your phone first after flashing:** the tile app is a system app, so the new version only becomes the running one at boot — v3.6 was tested on tulip while the phone still ran the old v1.3 app (Extra Dim tile only), so Night Light and Reading Mode could not be added at all. If a tile is missing, run `su -c 'extradim fix-tiles'` (or tap **Fix tiles** in the module WebUI, or the manager's Action button) — it now checks the running app's version first and asks for a restart instead of pretending it worked, then tries `cmd statusbar add-tile` and, if that does not stick, writes the stored tile list directly. To see why they are missing, run `su -c 'sh /data/adb/modules/extradim/tile-diag.sh'` and paste `/data/adb/extradim/tile-diag.txt`. If none of the three is listed in Quick Settings > Edit tiles at all, check the tile app is installed: `su -c 'pm path com.extradim.tile'` should print a path under `/system/app/ExtraDimTile/`. If it doesn't, re-flash the module zip and restart your phone. Or use the WebUI's **Diagnose & fix** tab — it checks everything and offers to restart SystemUI when the tile list changes.
</details>

<details>
<summary><b>Why doesn't it just fix the stock Night Light / Reading Mode toggle?</b></summary>

It can't, not as a systemless module. The stock features live in the framework (`ColorDisplayService`) and the display HAL; fixing them would mean patching framework or SystemUI, which this module deliberately never does. Instead it adds its **own** tiles with their own engines (KCAL, SurfaceFlinger, backlight or overlay), so they work even where the stock feature is dead.
</details>

<details>
<summary><b>Samsung: does it work on One UI?</b></summary>

Expected to, but **not tested on real Samsung hardware yet**. Stock Samsung kernels have no KCAL, so Night Light and Reading Mode use the SurfaceFlinger matrix (or the native Night Light where One UI has it), and Extra Dim uses SurfaceFlinger too. If you try it on a Samsung, please report the result — especially `su -c 'extradim detect'` and which of the three tiles worked.
</details>

<details>
<summary><b>Is this an overlay?</b></summary>

No — except as a last resort. The KCAL, native, SurfaceFlinger and backlight engines change the screen output itself, exactly like Night Light does, so there are no "screen overlay detected" dialogs and no extra window. Only when none of those engines works does the module fall back to a plain overlay (amber / dim tint, no grayscale), and that needs *Draw over other apps* granted once.
</details>

<details>
<summary><b>Will it stay on after a restart?</b></summary>

Not by default, same as AOSP. A restart always returns the screen to normal and the tiles read Off immediately. Switch on *Keep on after restart* (long-press a tile, or `extradim persist 1`) if you want it back.
</details>

<details>
<summary><b>Does it drain the battery?</b></summary>

Nothing polls, except the KCAL watcher — and only while Night Light or Reading Mode is on, where it re-checks the KCAL values every 2 seconds. The Extra Dim path still leaves just one idle `inotifyd` listener that only wakes when a tile writes a command. The real cost is how your display pipeline applies the matrix: run `su -c 'extradim check'`. If layers stay on the display controller there is no extra GPU work.
</details>

<details>
<summary><b>KernelSU / APatch?</b></summary>

They have no command to grant root to an app from a module (this is a [long-standing request](https://github.com/tiann/KernelSU/issues/1695)), and they hide system apps from their root list. So the tiles don't use `su`: the module starts idle root listeners (`inotifyd`, or a blocking pipe reader on ROMs without it), and the app drops a one-line command into its own private folder, which a validating handler runs. `su -c 'extradim diag'` shows which listeners are running; `/data/adb/extradim/boot.log` says why if none is. It is a plain systemless module, so it is expected to work, but only Magisk has been used so far, so please report what you see.
</details>

## 🛠️ Build from source (Termux, no PC needed)

```sh
bash tools/build.sh            # -> dist/ExtraDim-NightLight-ReadingMode-v3.9.zip
bash tools/build.sh --app      # rebuild the tile app from app/ first (needs the Termux build tools)
sh app/build.sh --no-install   # only the APK -> ~/ExtraDimTile.apk
bash tools/publish.sh          # build, push to GitHub and publish a release
```

Repo layout: `module/` (what Magisk flashes, incl. `webroot/` WebUI, `action.sh`, `tile-diag.sh`) · `app/` (tiles-only app source: three TileServices + OverlayService) · `tools/` (build + publish + make-repo-zip) · `docs/` · `assets/` (banner.svg / banner.png, icon, social preview).

## 🙏 Credits

Research notes and links to the AOSP sources this is based on are in [docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md). Released under the [MIT License](LICENSE).

[![@Shivraj_editx on Telegram: the live profile picture](https://t.me/i/userpic/320/Shivraj_editx.jpg)](https://t.me/Shivraj_editx) [![Made by @Shivraj_editx on Telegram, creator of ExtraDim](assets/author-card.svg)](https://t.me/Shivraj_editx) If ExtraDim fixed your display, drop a ⭐ on the repo. It really helps!
