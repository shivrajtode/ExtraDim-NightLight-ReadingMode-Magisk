package com.extradim.tile;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile: Reading Mode (grayscale). State is read from
 * Settings.Secure (no root). No overlay here: an overlay cannot make the
 * screen grayscale, so Reading Mode only works via KCAL / SurfaceFlinger.
 */
public class ReadTileService extends TileService {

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
                final String out = Root.run(getApplicationContext(), "read toggle");
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        refresh(out);
                    }
                });
            }
        }).start();
    }

    private void refresh(String out) {
        Tile t = getQsTile();
        if (t == null) {
            return;
        }
        if (!State.isModuleInstalled()) {
            t.setState(Tile.STATE_UNAVAILABLE);
            t.setLabel("Reading Mode");
            State.setSubtitle(t, "Module not installed");
            t.updateTile();
            return;
        }
        boolean on = State.readOn(this);
        if (out != null) {
            String last = out.substring(out.lastIndexOf('\n') + 1).trim();
            if (last.startsWith("read 1")) {
                on = true;
            } else if (last.startsWith("read 0")) {
                on = false;
            }
        }
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setLabel("Reading Mode");
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Tile.class.getMethod("setSubtitle", CharSequence.class)
                        .invoke(t, on ? "Grayscale" : "Off");
            } catch (Exception ignored) {
                // subtitle is cosmetic
            }
        }
        t.updateTile();
    }
}
