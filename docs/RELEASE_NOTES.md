## v3.5: Extra Dim + Night Light + Reading Mode, auto-detect

**Three features, one module — equally.** Extra Dim, Night Light and Reading Mode each get their own tile, commands and engine; the docs were rebuilt fresh in v3.5 so no feature reads as an afterthought to another.

**What's new**
- **Three tiles, one module.** Extra Dim, Night Light and Reading Mode — the NightKCAL work (KCAL warm + grayscale) is now part of ExtraDim itself, tile app v1.4.
- **Auto-detect** (`su -c 'extradim detect'`): the helper probes the device and picks the best engine per feature — KCAL, native Extra Dim / Night Light, SurfaceFlinger colour matrix, backlight scaling, or an overlay fallback (amber / dim only, no grayscale).
- **KCAL engine** for Night Light (warm amber) and Reading Mode (grayscale), with a watcher that holds the values against ROM services (e.g. LiveDisplay) that revert them every few seconds. If yours still flickers, set LiveDisplay to **Off** in Settings → Display → LiveDisplay.
- Samsung / One UI and generic no-engine devices are now covered by the same logic (KCAL is absent on stock Samsung kernels; the module falls back to SurfaceFlinger / native Night Light / overlay). **Not tested on real Samsung hardware yet** — reports welcome.
- Still: no root grant needed (idle listeners), Android 8 → 17+, systemless — nothing in framework or SystemUI is patched.

**Install:** Magisk / KernelSU / APatch → Modules → Install from storage → reboot. The three tiles are added to Quick Settings on first boot.

**Verified:** NightKCAL v1.0 was confirmed working on real hardware — Redmi Note 6 Pro (tulip), InfinityX 3.12, Android 16 — on 2026-12-02. The unified **v3.5 build itself is verified on VM only** so far; please report what you see (paste `extradim diag probe`).

Made with ❤️ by t.me/Shivraj_editx
