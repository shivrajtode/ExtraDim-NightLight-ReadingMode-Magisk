package com.extradim.tile;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings tile: Night Light (warm). State is read from Settings.Secure (no root). */
public class NightTileService extends TileService {

    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    public void onTileAdded() {
        refresh(null);
    }

    @Override
    public void onStartListening() {
        refresh(null);
    }

    @Override
    public void onClick() {
        if (!State.isModuleInstalled()) {
            refresh(null);
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Context ctx = getApplicationContext();
                final String out = Root.run(ctx, "night toggle");
                // Overlay fallback: the helper only sets the flag; the warm
                // tint itself is drawn by OverlayService, so mirror it here.
                syncOverlay(ctx);
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        refresh(out);
                    }
                });
            }
        }).start();
    }

    /** Start the warm overlay when Night Light is on via the overlay engine, stop it otherwise. */
    static void syncOverlay(Context ctx) {
        if (!State.isNightOverlay(ctx)) {
            return;
        }
        if (State.nightOn(ctx)) {
            OverlayService.start(ctx, OverlayService.MODE_NIGHT);
        } else {
            OverlayService.stop(ctx);
        }
    }

    private void refresh(String out) {
        Tile t = getQsTile();
        if (t == null) {
            return;
        }
        if (!State.isModuleInstalled()) {
            t.setState(Tile.STATE_UNAVAILABLE);
            t.setLabel("Night Light");
            State.setSubtitle(t, "Module not installed");
            t.updateTile();
            return;
        }
        boolean on = State.nightOn(this);
        int lvl = State.nightLevel(this);
        if (out != null) {
            String last = out.substring(out.lastIndexOf('\n') + 1).trim();
            if (last.startsWith("night 1")) {
                on = true;
            } else if (last.startsWith("night 0")) {
                on = false;
            }
        }
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setLabel("Night Light");
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Tile.class.getMethod("setSubtitle", CharSequence.class)
                        .invoke(t, on ? (lvl + "% warm") : "Off");
            } catch (Exception ignored) {
                // subtitle is cosmetic
            }
        }
        t.updateTile();
    }
}
