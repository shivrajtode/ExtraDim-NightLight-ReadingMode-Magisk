package com.extradim.tile;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Unified settings for all three tiles. Opened by long-pressing any tile
 * (QS_TILE_PREFERENCES) or from the app drawer.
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

    private boolean updating;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Extra dim");
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        int halfPad = pad / 2;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        // (a) Extra Dim
        root.addView(section("Extra dim"));

        swDim = new Switch(this);
        swDim.setText("Use extra dim");
        swDim.setTextSize(18);
        root.addView(swDim);

        lblDim = new TextView(this);
        lblDim.setPadding(0, pad, 0, 0);
        root.addView(lblDim);

        barDim = new SeekBar(this);
        barDim.setMax(100);
        root.addView(barDim);

        TextView dimHint = new TextView(this);
        dimHint.setText("Higher = dimmer");
        dimHint.setAlpha(0.6f);
        root.addView(dimHint);

        swDimKeep = new Switch(this);
        swDimKeep.setText("Keep on after device restarts");
        swDimKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swDimKeep);

        // (b) Night Light
        root.addView(section("Night Light"));

        swNight = new Switch(this);
        swNight.setText("Night Light (warm)");
        swNight.setTextSize(18);
        root.addView(swNight);

        lblNight = new TextView(this);
        lblNight.setPadding(0, pad, 0, 0);
        root.addView(lblNight);

        barNight = new SeekBar(this);
        barNight.setMax(100);
        root.addView(barNight);

        TextView nightHint = new TextView(this);
        nightHint.setText("Warmth: higher = warmer (less blue)");
        nightHint.setAlpha(0.6f);
        root.addView(nightHint);

        swNightKeep = new Switch(this);
        swNightKeep.setText("Keep on after device restarts");
        swNightKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swNightKeep);

        // (c) Reading Mode
        root.addView(section("Reading mode"));

        swRead = new Switch(this);
        swRead.setText("Reading mode (grayscale)");
        swRead.setTextSize(18);
        root.addView(swRead);

        swReadKeep = new Switch(this);
        swReadKeep.setText("Keep on after device restarts");
        swReadKeep.setPadding(0, halfPad, 0, 0);
        root.addView(swReadKeep);

        TextView readNote = new TextView(this);
        readNote.setText("Grayscale needs KCAL or SurfaceFlinger on this device \u2014 an overlay cannot make the screen grayscale.");
        readNote.setPadding(0, halfPad, 0, 0);
        readNote.setAlpha(0.6f);
        root.addView(readNote);

        // (d) Detected on this device
        root.addView(section("Detected on this device"));

        lblDetected = new TextView(this);
        root.addView(lblDetected);

        // (e) Overlay fallback permission
        TextView overlayNote = new TextView(this);
        overlayNote.setText("If Night Light uses the overlay fallback, grant \u2018Draw over other apps\u2019 once.");
        overlayNote.setPadding(0, pad, 0, halfPad);
        overlayNote.setAlpha(0.6f);
        root.addView(overlayNote);

        Button btnOverlay = new Button(this);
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

        // (f) Credit
        TextView credit = new TextView(this);
        credit.setText("Made with \u2764\uFE0F by t.me/Shivraj_editx");
        credit.setPadding(0, pad * 2, 0, 0);
        credit.setAlpha(0.6f);
        root.addView(credit);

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
    }

    private TextView section(String title) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(18);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        t.setPadding(0, pad, 0, pad / 2);
        return t;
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
