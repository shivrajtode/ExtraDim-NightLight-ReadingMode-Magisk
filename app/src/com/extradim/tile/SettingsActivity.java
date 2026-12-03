package com.extradim.tile;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Settings for all three tiles. Opened by long-pressing any tile
 * (QS_TILE_PREFERENCES) or from the app launcher.
 *
 * The overlay permission section is shown only when the detected Night Light
 * engine is the overlay fallback. On devices using KCAL, native or
 * SurfaceFlinger engines it is not shown.
 */
public class SettingsActivity extends Activity {

    private Switch swDim;
    private Switch swDimKeep;
    private SeekBar barDim;
    private TextView lblDim;

    private Switch swNight;
    private Switch swNightKeep;
    private SeekBar barNight;
    private TextView lblNight;

    private Switch swRead;
    private Switch swReadKeep;

    private TextView lblDetected;

    private Button btnTiles;
    private TextView tilesNote;

    private TextView overlayNote;
    private Button btnOverlay;

    private boolean updating;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Extra Dim, Night Light & Reading Mode");
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        int halfPad = pad / 2;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        // Tiles missing from Quick Settings: the system prompt adds them.
        btnTiles = new Button(this);
        btnTiles.setText("Add tiles to Quick Settings");
        root.addView(btnTiles);
        btnTiles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestMissingTiles();
            }
        });

        tilesNote = new TextView(this);
        tilesNote.setText("Quick Settings > Edit tiles lists Extra Dim, Night Light and Reading Mode.");
        tilesNote.setPadding(0, halfPad, 0, 0);
        tilesNote.setAlpha(0.6f);
        root.addView(tilesNote);

        // (a) Extra Dim
        root.addView(section("Extra Dim"));

        swDim = new Switch(this);
        swDim.setText("Use Extra Dim");
        swDim.setTextSize(18);
        root.addView(swDim);

        lblDim = new TextView(this);
        lblDim.setPadding(0, pad, 0, 0);
        root.addView(lblDim);

        barDim = new SeekBar(this);
        barDim.setMax(100);
        root.addView(barDim);

        TextView dimHint = new TextView(this);
        dimHint.setText("Intensity: higher values dim the screen more.");
        dimHint.setAlpha(0.6f);
        root.addView(dimHint);

        swDimKeep = new Switch(this);
        swDimKeep.setText("Keep on after device restarts");
        swDimKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swDimKeep);

        // (b) Night Light
        root.addView(section("Night Light"));

        swNight = new Switch(this);
        swNight.setText("Night Light");
        swNight.setTextSize(18);
        root.addView(swNight);

        lblNight = new TextView(this);
        lblNight.setPadding(0, pad, 0, 0);
        root.addView(lblNight);

        barNight = new SeekBar(this);
        barNight.setMax(100);
        root.addView(barNight);

        TextView nightHint = new TextView(this);
        nightHint.setText("Warmth: higher values remove more blue light.");
        nightHint.setAlpha(0.6f);
        root.addView(nightHint);

        swNightKeep = new Switch(this);
        swNightKeep.setText("Keep on after device restarts");
        swNightKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swNightKeep);

        // (c) Reading Mode
        root.addView(section("Reading Mode"));

        swRead = new Switch(this);
        swRead.setText("Reading Mode");
        swRead.setTextSize(18);
        root.addView(swRead);

        swReadKeep = new Switch(this);
        swReadKeep.setText("Keep on after device restarts");
        swReadKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swReadKeep);

        TextView readNote = new TextView(this);
        readNote.setText("Reading Mode requires KCAL or SurfaceFlinger. It cannot be produced by an overlay.");
        readNote.setPadding(0, halfPad, 0, 0);
        readNote.setAlpha(0.6f);
        root.addView(readNote);

        // (d) Engines detected on this device
        root.addView(section("Engines"));

        lblDetected = new TextView(this);
        root.addView(lblDetected);

        // (e) Overlay fallback permission: only when Night Light is actually
        // driven by the overlay engine and the permission is not yet granted.
        overlayNote = new TextView(this);
        overlayNote.setText("Night Light uses the overlay engine on this device. Grant \u2018Draw over other apps\u2019 once.");
        overlayNote.setPadding(0, pad, 0, halfPad);
        overlayNote.setAlpha(0.6f);
        root.addView(overlayNote);

        btnOverlay = new Button(this);
        btnOverlay.setText("Open overlay permission");
        root.addView(btnOverlay);
        btnOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        setContentView(scroll);

        swDim.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bg(checked ? "on" : "off");
                }
            }
        });
        swDimKeep.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bg("persist " + (checked ? 1 : 0));
                }
            }
        });
        barDim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                lblDim.setText("Intensity: " + p + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) { }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
                if (!updating) {
                    bg("level " + s.getProgress());
                }
            }
        });

        swNight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bgNight(checked);
                }
            }
        });
        swNightKeep.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bg("night-persist " + (checked ? 1 : 0));
                }
            }
        });
        barNight.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                lblNight.setText("Warmth: " + p + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) { }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
                if (!updating) {
                    bg("night-level " + s.getProgress());
                }
            }
        });

        swRead.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bg(checked ? "read on" : "read off");
                }
            }
        });
        swReadKeep.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton v, boolean checked) {
                if (!updating) {
                    bg("read-persist " + (checked ? 1 : 0));
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updating = true;
        swDim.setChecked(DimTileService.isOn(this));
        swDimKeep.setChecked(DimTileService.keepOn(this));
        barDim.setProgress(DimTileService.level(this));
        lblDim.setText("Intensity: " + DimTileService.level(this) + "%");
        swNight.setChecked(State.nightOn(this));
        swNightKeep.setChecked(State.keepOn(this));
        barNight.setProgress(State.nightLevel(this));
        lblNight.setText("Warmth: " + State.nightLevel(this) + "%");
        swRead.setChecked(State.readOn(this));
        swReadKeep.setChecked(State.keepOn(this));
        lblDetected.setText(State.detectSummary(this));
        updating = false;
        refreshTilesSection();
        refreshOverlaySection();
    }

    private TextView section(String title) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(18);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        t.setPadding(0, pad, 0, pad / 2);
        return t;
    }

    /** True when the named tile service is in the stored Quick Settings list. */
    private boolean tilePresent(String service) {
        String tiles = Settings.Secure.getString(getContentResolver(), "sysui_qs_tiles");
        return tiles != null && tiles.contains(service);
    }

    private boolean anyTileMissing() {
        return !tilePresent("DimTileService")
                || !tilePresent("NightTileService")
                || !tilePresent("ReadTileService");
    }

    private void refreshTilesSection() {
        boolean missing = anyTileMissing();
        if (Build.VERSION.SDK_INT >= 33) {
            btnTiles.setVisibility(missing ? View.VISIBLE : View.GONE);
            tilesNote.setVisibility(missing ? View.VISIBLE : View.GONE);
        } else {
            btnTiles.setVisibility(View.GONE);
            tilesNote.setVisibility(missing ? View.VISIBLE : View.GONE);
        }
    }

    private void refreshOverlaySection() {
        boolean show = State.isNightOverlay(this) && !Settings.canDrawOverlays(this);
        overlayNote.setVisibility(show ? View.VISIBLE : View.GONE);
        btnOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private int drawableId(String name) {
        return getResources().getIdentifier(name, "drawable", getPackageName());
    }

    /**
     * Adds each missing tile through the system prompt, one at a time.
     *
     * {@code StatusBarManager.requestAddTileService} is an Android 13 (API 33)
     * API. It is called through reflection, not a direct reference, so this
     * file still compiles against the older android.jar Termux ships with
     * ecj — that jar has TileService but no StatusBarManager, and a direct
     * reference made publish.sh fail on-device with "cannot find symbol:
     * class StatusBarManager". At runtime the call only runs on API 33+,
     * where the class and method exist.
     */
    private void requestMissingTiles() {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        // "statusbar" is the literal value of Context.STATUS_BAR_SERVICE.
        Object sbm = getSystemService("statusbar");
        if (sbm == null) {
            return;
        }
        requestNextTile(sbm);
    }

    private void requestNextTile(final Object sbm) {
        String[] services = {"DimTileService", "NightTileService", "ReadTileService"};
        String[] drawables = {"ic_extradim", "ic_night", "ic_read"};
        String[] labels = {"Extra Dim", "Night Light", "Reading Mode"};
        for (int i = 0; i < services.length; i++) {
            if (tilePresent(services[i])) {
                continue;
            }
            ComponentName cn = new ComponentName(getPackageName(), getPackageName() + "." + services[i]);
            int iconId = drawableId(drawables[i]);
            Icon icon = iconId != 0 ? Icon.createWithResource(this, iconId) : null;
            try {
                Method addTile = sbm.getClass().getMethod("requestAddTileService",
                        ComponentName.class, CharSequence.class, Icon.class,
                        Executor.class, Consumer.class);
                Executor mainExecutor = new Executor() {
                    private final Handler handler = new Handler(Looper.getMainLooper());
                    @Override
                    public void execute(Runnable r) {
                        handler.post(r);
                    }
                };
                addTile.invoke(sbm, cn, labels[i], icon, mainExecutor,
                        new Consumer<Integer>() {
                            @Override
                            public void accept(Integer result) {
                                requestNextTile(sbm);
                            }
                        });
            } catch (Exception ignored) {
                // The system declined the prompt, or the API is absent on
                // this ROM; the tiles stay addable from Quick Settings >
                // Edit tiles.
            }
            return;
        }
        refreshTilesSection();
    }

    private void bg(final String args) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Root.run(getApplicationContext(), args);
            }
        }).start();
    }

    /** Night Light toggle from settings: same as the tile, including the overlay fallback. */
    private void bgNight(final boolean checked) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Root.run(getApplicationContext(), checked ? "night on" : "night off");
                NightTileService.syncOverlay(getApplicationContext());
            }
        }).start();
    }
}
