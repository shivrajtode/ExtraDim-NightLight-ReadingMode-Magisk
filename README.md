<div align="center">

<img src="assets/banner.png" alt="Extra Dim - the real Extra Dim for Android 8 to 17+" width="100%">

<br>

[![Release](https://img.shields.io/github/v/release/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk?style=for-the-badge&color=FFC857&labelColor=1D1B4B&logo=github&logoColor=white)](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/releases/latest)
[![Android](https://img.shields.io/badge/Android-8%20%E2%86%92%2017%2B-3DDC84?style=for-the-badge&labelColor=1D1B4B&logo=android&logoColor=white)](#-compatibility)
[![Root managers](https://img.shields.io/badge/Magisk%20%C2%B7%20KernelSU%20%C2%B7%20APatch-module-00AF9C?style=for-the-badge&labelColor=1D1B4B)](#-install)
[![License](https://img.shields.io/github/license/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk?style=for-the-badge&color=6C5CE7&labelColor=1D1B4B)](LICENSE)
[![Telegram](https://img.shields.io/badge/Telegram-Shivraj__editx-26A5E4?style=for-the-badge&labelColor=1D1B4B&logo=telegram&logoColor=white)](https://t.me/Shivraj_editx)

### 🌙 The real Extra Dim — now with Night Light and Reading Mode — for ROMs that don't have them

Stock and custom ROMs that skipped Android 12's *Extra dim* (or never exposed it) get it back,<br>
plus a **Night Light** and a **Reading Mode** that work even where the stock ones are dead:<br>
proper **colour-matrix dimming, not an overlay**, **three Quick Settings tiles**,<br>
and **no root grant to fiddle with**.

</div>

---

## ✨ Highlights

| | |
|---|---|
| 🎨 **Real dimming, not an overlay** | The same compositor-level colour matrix AOSP uses for Extra Dim and Night Light. No "draw over apps", no screen-overlay warnings. |
| 🌙 **Night Light + Reading Mode** | A warm amber screen for the evening and a grayscale screen for reading — the module's **own** tiles, so they work even on ROMs whose stock Night Light / Reading Mode do nothing. |
| 🧩 **Three tiles + sliders** | **Extra Dim**, **Night Light** and **Reading Mode** tiles. Tap to toggle, long-press for intensity / warmth and *Keep on after restart*. |
| 🔋 **Battery-aware** | `extradim check` tells you whether the dim stays on the display controller or falls back to the GPU. No polling: the only things left running are idle listeners that wake when you tap a tile. |
| 🔑 **No root grant needed** | Magisk gets the grant automatically. On **KernelSU and APatch** (which hide system apps in their root list and have no command to grant root) the tiles talk to the module's idle listeners instead, so there is nothing to unhide or allow. |
| ♻️ **Restart = back to normal** | After any restart the dim, the warm screen and the grayscale are gone and the tiles read Off, unless you enable *Keep on after restart* (same as AOSP). |
| 🧠 **Picks the right engine** | On every call the helper probes what the device can actually do — KCAL, native Extra Dim / Night Light, SurfaceFlinger, backlight, or a plain overlay — and uses the best path that works. See [docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md). |
| 🛡️ **Systemless** | Nothing in framework or SystemUI is patched. The tiles are a plain app shipped as a systemless system app. |

<div align="center">
<img src="assets/ui-preview.png" alt="Quick Settings tiles and intensity page (illustration)" width="88%">
</div>

## 📲 Install

1. Download **`ExtraDim-NightLight-ReadingMode-v3.5.zip`** from [Releases](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/releases/latest).
2. **Magisk / KernelSU / APatch → Modules → Install from storage**, pick the zip, reboot.
3. After boot the **Extra Dim**, **Night Light** and **Reading Mode** tiles are added to Quick Settings (first boot only). Tap one. That's it: no root prompt, nothing to enable under *show system apps*.

> [!TIP]
> Don't want the idle listeners? `touch /data/adb/extradim/no-listener` and reboot. The tiles then fall back to `su`, which needs a root grant (automatic on Magisk, manual on KernelSU/APatch).

> [!NOTE]
> Already installed the tile app by hand? It keeps working (same package and signature). For a clean module-owned copy run `su -c 'pm uninstall com.extradim.tile'` and reboot.

## 🧪 Verify in 30 seconds

```sh
su -c 'extradim detect'      # what this device can do: KCAL / native / SF / backlight / overlay
su -c 'extradim test'         # dims for 3 s, then restores itself
su -c 'extradim test night'   # warm screen for a few seconds, then restores
su -c 'extradim test read'    # grayscale for a few seconds, then restores
su -c 'extradim check'        # battery check: display controller or GPU?
su -c 'extradim status'       # engines, states, Android API
su -c 'extradim diag'         # full report to paste into an issue
```

If `test` doesn't dim the screen, please [open an issue](https://github.com/shivrajtode/ExtraDim-NightLight-ReadingMode-Magisk/issues/new?template=bug_report.md) with the output of `su -c 'extradim diag probe'`.

## 🎚️ Use

| Command | What it does |
|---|---|
| `extradim on [0-100]` | Turn Extra Dim on, optionally set intensity (higher = dimmer) |
| `extradim off` / `toggle` | Turn Extra Dim off / flip |
| `extradim level N` | Change Extra Dim intensity, applied live if on |
| `extradim night` | Toggle Night Light (warm amber screen) |
| `extradim read` | Toggle Reading Mode (grayscale screen) |
| `extradim night-level N` | Set Night Light warmth (0–100), applied live if on |
| `extradim persist 0\|1` | Keep on after restart (default **0**) |
| `extradim status` | States, engines, API |
| `extradim detect` | Probe the device and print which engine each feature will use |
| `extradim test` / `check` | 3-second dim test / battery check |
| `extradim test night` / `test read` | Short Night Light / Reading Mode test, then restore |
| `extradim engine sf\|auto` | Force the SurfaceFlinger engine, or let it choose |
| `extradim gpu on\|off` | Force GPU composition while dimmed (for drivers that ignore colour transforms) |
| `extradim engine backlight` | Scale the panel backlight instead of the colours (last resort, experimental) |
| `extradim diag [probe]` | Diagnostic report (add `probe` for a 1-second raw SurfaceFlinger test) |

Everything is also on the tiles: **tap** = on/off, **long-press** = intensity / warmth slider + *Keep on after restart*.

## 📱 Compatibility

| Device / Android | API | Engine | Status |
|---|---|---|---|
| 8.0 – 8.1 | 26–27 | SurfaceFlinger | 🧪 expected to work |
| 9 | 28 | SurfaceFlinger | 🧪 expected to work |
| 10 – 11 | 29–30 | SurfaceFlinger | ✅ verified on Android 11 |
| 12 – 17+ | 31+ | **Native** when the framework reports Extra Dim as available, otherwise SurfaceFlinger | 🧪 expected to work |
| Redmi Note 6 Pro (tulip), InfinityX 3.12, Android 16 | 36 | **KCAL** for Night Light + Reading Mode, backlight for Extra Dim | ✅ verified on real hardware — NightKCAL v1.0 confirmed working 2026-12-02; the unified v3.5 build is verified on VM only so far |
| Samsung, One UI | 31+ | SurfaceFlinger for Extra Dim; native Night Light if the framework has it; **KCAL is absent on stock Samsung kernels**, so Night Light / Reading Mode fall back to SurfaceFlinger or overlay | 🧪 expected, **not tested on real Samsung hardware** |
| Generic device with no working engine | any | Overlay fallback (amber / dim only — no grayscale) | 🧪 expected to work |

> [!NOTE]
> 🧪 means the logic is covered by automated simulation of each Android version but not yet confirmed on real hardware. Reports (working or not) are very welcome.

**Android 12+ ROMs where Extra Dim is "not available":** the module never writes AOSP's `reduce_bright_colors_*` settings there (the framework hasn't set its colour transform up, so doing so could blank the screen). It uses the SurfaceFlinger engine and its own settings keys instead. The tile app must be **v1.4 or newer** for the three tiles; the zip published by `tools/publish.sh` already contains it, and when building from source run `bash tools/build.sh --app` once.

**Samsung / One UI:** stock Samsung kernels have no KCAL sysfs, so Night Light and Reading Mode cannot use the KCAL path there. What usually works instead is the SurfaceFlinger colour matrix (the same path as Extra Dim), and on many One UI builds the stock Night Light is present anyway. The module adds its **own** Night Light and Reading Mode tiles — it does **not** patch the framework or SystemUI, so it cannot fix or force the stock Night Light. Samsung support is expected from the engine logic, but it has **not been tested on real Samsung hardware** — please report what you see.

**Devices with no working engine:** if KCAL, native, SurfaceFlinger and backlight all fail, the module falls back to a plain overlay for Night Light (amber tint) and Extra Dim (dim tint). Grayscale cannot be done with an overlay, so Reading Mode is unavailable on those devices. The overlay needs *Draw over other apps* granted once to the tile app.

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

Android's own Extra Dim ends in one call: a colour matrix pushed to SurfaceFlinger. The SurfaceFlinger engine makes that same call from a root helper, so the result is the real thing without patching the framework. On devices where the display driver ignores colour transforms entirely, KCAL writes RGB and saturation straight into the display driver instead — which is how Night Light and Reading Mode work on the Redmi Note 6 Pro. Details, sources and the numbers behind the intensity curve are in **[docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md)**.

## ⚠️ Limitations

> [!WARNING]
> - **Not tested on real Samsung hardware.** Samsung support (SurfaceFlinger / native Night Light, no KCAL) is expected from the engine logic only. If you try it on a Samsung, please report the result.
> - **Grayscale needs KCAL or SurfaceFlinger — an overlay cannot do it.** On a device where only the overlay fallback works, Reading Mode is unavailable.
> - **The module cannot patch framework Night Light.** It adds its **own** Night Light and Reading Mode tiles and engines. If the stock Night Light is broken on your ROM because the framework or HAL lacks it, the stock toggle stays broken — use this module's tiles instead.
> - **LiveDisplay may fight KCAL.** On ROMs with a LiveDisplay service (Lineage-based), it can re-apply the default KCAL values every few seconds. A watcher re-applies the module's values while a mode is on, so it holds — or set LiveDisplay to **Off** in Settings → Display → LiveDisplay to stop the fight.
> - **SurfaceFlinger engine:** Night Light, colour inversion and colour correction share the same matrix slot. Changing one replaces the dim until you toggle Extra Dim off and on. (The native engine on Android 12+ composes them properly.)
> - Auto-brightness is not re-tuned for the dim (native Android 12+ does that).
> - If `extradim check` says **WARNING**, your panel pipeline dims on the GPU: extra power, and DRM video may go black. AOSP hides Extra Dim on such devices for the same reason.
> - The no-grant path needs `inotifyd` or `mkfifo` (toybox or the manager's busybox); if neither works the tile falls back to `su`.
> - **Backlight engine (opt-in):** it dims by lowering the panel backlight, so it only suits panels with a writable backlight node, you may see a brief flash at wake-up before it re-applies, and very low backlight values can flicker on PWM panels.
> - `extradim gpu on` costs battery: every frame is composed on the GPU while the dim is on (`extradim check` will say so).
> - The SurfaceFlinger engine writes its matrix from outside the system, so a ROM feature that re-sends its own matrices (Display White Balance, Night Light) can replace it.
> - Verified on Android 11 with Magisk, and on the Redmi Note 6 Pro (tulip, InfinityX 3.12, Android 16) for the KCAL Night Light / Reading Mode path via NightKCAL v1.0. The unified v3.5 build itself is verified on VM only so far (see the table above).

## ❓ FAQ

<details>
<summary><b>It says on, but the screen doesn't dim</b></summary>

Run `su -c 'extradim diag probe'`.

- If the *SurfaceFlinger colour transform* lines show your dim (for example `0.742` on the diagonal) but the screen didn't change, the **display driver ignores colour transforms**. Android's own Extra Dim, Night Light and reading modes fail on such ROMs too. Two workarounds, try them in this order:
  1. `su -c 'extradim test gpu'`. If it dims, `su -c 'extradim gpu on'` forces GPU composition while dimmed so SurfaceFlinger applies the dim itself (same switch as Developer options → *Disable HW overlays*). It costs GPU work, and it does **not** help on Qualcomm drivers, which tell SurfaceFlinger never to apply the transform itself.
  2. `su -c 'extradim test backlight'`. If it dims, `su -c 'extradim engine backlight'` scales the panel backlight instead of the colours (experimental, see below).
- If the native engine is in use on an Android 12+ ROM, the helper already switches to the SurfaceFlinger engine when the framework doesn't activate Extra Dim. You can force it: `su -c 'extradim engine sf'`.
- Still nothing? Paste the `diag probe` output in an issue.
</details>

<details>
<summary><b>Night Light / Reading Mode turn on, then the screen goes back to normal after a few seconds</b></summary>

That is a ROM service (usually LiveDisplay on Lineage-based ROMs) re-applying the default KCAL values. The module runs a watcher while a mode is on that re-applies the warm / grayscale values whenever they drift, so it should hold — check with `su -c 'extradim status'` that the watcher is running. If you still see flicker, set LiveDisplay to **Off** in Settings → Display → LiveDisplay; stopping the fight is cleaner than winning it every two seconds.
</details>

<details>
<summary><b>Why doesn't it just fix the stock Night Light toggle?</b></summary>

It can't, not as a systemless module. The stock Night Light lives in the framework (`ColorDisplayService`) and the display HAL; fixing it would mean patching framework or SystemUI, which this module deliberately never does. Instead it adds its **own** Night Light and Reading Mode tiles with their own engines (KCAL, SurfaceFlinger, backlight or overlay), so they work even where the stock feature is dead.
</details>

<details>
<summary><b>Is this an overlay?</b></summary>

No — except as a last resort. The KCAL, native, SurfaceFlinger and backlight engines change the screen output itself, exactly like Night Light does, so there are no "screen overlay detected" dialogs and no extra window. Only when none of those engines works does the module fall back to a plain overlay (amber / dim tint, no grayscale), and that needs *Draw over other apps* granted once.
</details>

<details>
<summary><b>Why is the strongest dim capped?</b></summary>

By default (`CURVE=nonlinear`) the strongest setting scales each colour channel to about 0.29, which can't black the screen out. If 100% isn't dim enough on your panel, put `CURVE=linear` into `/data/adb/extradim/config` for AOSP's linear-space curve (a safety floor `MINF=100` still applies).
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
bash tools/build.sh            # -> dist/ExtraDim-NightLight-ReadingMode-v3.5.zip
bash tools/build.sh --app      # rebuild the tile app from app/ first (needs the Termux build tools)
sh app/build.sh --no-install   # only the APK -> ~/ExtraDimTile.apk
bash tools/publish.sh          # build, push to GitHub and publish a release
```

Repo layout: `module/` (what Magisk flashes) · `app/` (tile app source) · `tools/` (build + publish) · `docs/` · `assets/`.

## 🙏 Credits

Research notes and links to the AOSP sources this is based on are in [docs/HOW-IT-WORKS.md](docs/HOW-IT-WORKS.md). Released under the [MIT License](LICENSE).

<div align="center">

<sub>Made with ❤️ by <a href="https://t.me/Shivraj_editx">t.me/Shivraj_editx</a></sub>

</div>
