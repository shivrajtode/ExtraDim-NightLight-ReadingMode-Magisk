package com.extradim.tile;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.View;
import android.view.WindowManager;

/**
 * Draws a translucent full-screen overlay, used ONLY when the helper reports
 * engine=overlay for Night Light (warm amber tint) or as an Extra Dim fallback
 * (black tint). Started/stopped by NightTileService (and the settings screen)
 * when the mode is toggled.
 *
 * This is a plain started Service, not a foreground service, so it needs no
 * notification. On some ROMs the system may kill it while the device is under
 * memory pressure; the tile re-starts it on the next toggle. The overlay is
 * not touchable and never takes focus, so it cannot intercept taps.
 */
public class OverlayService extends Service {

    static final String EXTRA_MODE = "mode";
    static final String MODE_NIGHT = "night";
    static final String MODE_DIM = "dim";

    // Semi-transparent warm amber for Night Light, 40% black for Extra Dim.
    private static final int COLOR_NIGHT = 0x33FF8800;
    private static final int COLOR_DIM = 0x66000000;

    private WindowManager wm;
    private View overlay;
    private String currentMode;

    /** Show the overlay in the given mode ("night" or "dim"). No-op without overlay permission. */
    static void start(Context ctx, String mode) {
        if (!Settings.canDrawOverlays(ctx)) {
            return;
        }
        Intent i = new Intent(ctx, OverlayService.class);
        i.putExtra(EXTRA_MODE, mode);
        ctx.startService(i);
    }

    /** Hide the overlay, if showing. */
    static void stop(Context ctx) {
        ctx.stopService(new Intent(ctx, OverlayService.class));
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra(EXTRA_MODE)) {
            currentMode = intent.getStringExtra(EXTRA_MODE);
        }
        if (currentMode == null) {
            currentMode = MODE_NIGHT;
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        show();
        return START_STICKY;
    }

    private void show() {
        if (wm == null) {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        }
        hide();
        View v = new View(this);
        v.setBackgroundColor(MODE_DIM.equals(currentMode) ? COLOR_DIM : COLOR_NIGHT);
        int type;
        if (Build.VERSION.SDK_INT >= 26) {
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            // API 24-25: TYPE_APPLICATION_OVERLAY does not exist yet.
            type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
        }
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        wm.addView(v, p);
        overlay = v;
    }

    private void hide() {
        if (wm != null && overlay != null) {
            try {
                wm.removeView(overlay);
            } catch (Exception ignored) {
                // view was already removed
            }
            overlay = null;
        }
    }

    @Override
    public void onDestroy() {
        hide();
        super.onDestroy();
    }
}
