package com.extradim.tile;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;

import java.io.File;

/**
 * State for Night Light / Reading Mode, shared by both tiles (the WebUI
 * reads the same state through `extradim status-json`). Read from
 * Settings.Secure (no root). Extra Dim state lives in DimTileService.
 *
 * Detection contract with the root helper: the helper cannot hand the app a
 * file (the app cannot read /data/adb), so after every boot / probe the helper
 * mirrors what it found into Settings.Secure keys the app CAN read:
 *   extradim_night_engine  - engine driving Night Light, e.g. "kcal",
 *                            "surfaceflinger" or "overlay"
 *   extradim_read_engine   - engine driving Reading Mode, same values
 *   extradim_detect_summary - one human-readable line, e.g.
 *                            "Night: KCAL, Reading: KCAL" or whatever the
 *                            helper detected; written by the helper only.
 * If none of those keys exist yet, nothing has been detected (usually: the
 * device has not been rebooted once since the module was installed).
 */
final class State {
    static final String KEY_NIGHT = "nightkcal_night_on";
    static final String KEY_READ = "nightkcal_read_on";
    static final String KEY_LEVEL = "nightkcal_level";
    static final String KEY_PERSIST = "nightkcal_persist";
    static final String KEY_BOOT = "nightkcal_boot";

    // Detection keys mirrored by the root helper (see the contract above).
    static final String KEY_NIGHT_ENGINE = "extradim_night_engine";
    static final String KEY_READ_ENGINE = "extradim_read_engine";
    static final String KEY_DETECT_SUMMARY = "extradim_detect_summary";

    static final String ENGINE_OVERLAY = "overlay";

    private State() { }

    static int secure(Context c, String key, int def) {
        return Settings.Secure.getInt(c.getContentResolver(), key, def);
    }

    static String secureString(Context c, String key, String def) {
        String v = Settings.Secure.getString(c.getContentResolver(), key);
        return v == null ? def : v;
    }

    /** On only if it was turned on during this boot (or "keep on after restart" is set). */
    static boolean isOn(Context c, String key) {
        if (secure(c, key, 0) != 1) {
            return false;
        }
        if (secure(c, KEY_PERSIST, 0) == 1) {
            return true;
        }
        int saved = secure(c, KEY_BOOT, -1);
        int now = Settings.Global.getInt(c.getContentResolver(), "boot_count", -1);
        return saved == -1 || now == -1 || saved == now;
    }

    static boolean nightOn(Context c) { return isOn(c, KEY_NIGHT); }
    static boolean readOn(Context c) { return isOn(c, KEY_READ); }

    /** Night Light warmth 0-100, default 100 (full warm). */
    static int nightLevel(Context c) {
        int l = secure(c, KEY_LEVEL, -1);
        return l == -1 ? 100 : l;
    }

    /** Alias of nightLevel(), kept so tile code can call either name. */
    static int level(Context c) { return nightLevel(c); }

    /** Shared "keep on after restart" flag for Night Light and Reading Mode. */
    static boolean keepOn(Context c) {
        return secure(c, KEY_PERSIST, 0) == 1;
    }

    /** Engine string the helper mirrored for Night Light, or null if not detected yet. */
    static String nightEngine(Context c) {
        return secureString(c, KEY_NIGHT_ENGINE, null);
    }

    /** The module's helper, as mounted by Magisk / KernelSU / APatch. */
    static final String HELPER_PATH = "/system/bin/extradim";

    /**
     * True only when the module is installed and active. The root manager
     * overlays the module's system/ files onto /system, so the helper only
     * exists at this path while the module is mounted. A copy of this APK
     * installed on its own, without the module, finds nothing here - its
     * tiles stay unavailable instead of pretending to work.
     */
    static boolean isModuleInstalled() {
        return new File(HELPER_PATH).exists();
    }

    /** Set a tile subtitle on Android 10+, ignored on older versions. */
    static void setSubtitle(Tile t, String s) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Tile.class.getMethod("setSubtitle", CharSequence.class).invoke(t, s);
            } catch (Exception ignored) {
                // subtitle is cosmetic
            }
        }
    }

    /** Engine string the helper mirrored for Reading Mode, or null if not detected yet. */
    static String readEngine(Context c) {
        return secureString(c, KEY_READ_ENGINE, null);
    }

    /** True when Night Light on this device is driven by the overlay fallback. */
    static boolean isNightOverlay(Context c) {
        return ENGINE_OVERLAY.equals(nightEngine(c));
    }

    /** Human-readable detection summary (shown by the WebUI). */
    static String detectSummary(Context c) {
        String s = secureString(c, KEY_DETECT_SUMMARY, null);
        if (s != null && s.trim().length() > 0) {
            return s;
        }
        String n = nightEngine(c);
        String r = readEngine(c);
        if (n != null || r != null) {
            return "Night Light: " + displayEngine(n) + "\nReading Mode: " + displayEngine(r);
        }
        return "Detection pending.";
    }

    private static String displayEngine(String e) {
        if (e == null) {
            return "Unknown";
        }
        if ("kcal".equals(e)) {
            return "KCAL";
        }
        return e.substring(0, 1).toUpperCase() + e.substring(1);
    }
}
