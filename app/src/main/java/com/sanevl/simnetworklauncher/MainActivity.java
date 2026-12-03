package com.sanevl.simnetworklauncher;

import android.Manifest;
import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_PHONE_STATE = 41;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("SIM Network Quick Settings Tiles");
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText("Use these buttons to request the SIM 1 and SIM 2 tiles. Android displays its own confirmation before adding each tile.");
        description.setTextSize(15);
        description.setPadding(0, pad, 0, pad);

        Button sim1 = new Button(this);
        sim1.setText("Add SIM 1 Network tile");
        sim1.setOnClickListener(v -> requestTile(Sim1TileService.class, "SIM 1 Network"));

        Button sim2 = new Button(this);
        sim2.setText("Add SIM 2 Network tile");
        sim2.setOnClickListener(v -> requestTile(Sim2TileService.class, "SIM 2 Network"));

        status = new TextView(this);
        status.setTextSize(14);
        status.setPadding(0, pad, 0, 0);
        status.setText("Install once. If a tile disappears after a system update, open this app and request it again.");

        root.addView(title);
        root.addView(description);
        root.addView(sim1);
        root.addView(sim2);
        root.addView(status);
        setContentView(root);
    }

    private void requestTile(Class<?> serviceClass, String label) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            status.setText("Automatic tile-add requests require Android 13 or later. Open Quick Settings Edit and add " + label + " manually.");
            return;
        }

        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_PHONE_STATE);
            status.setText("Allow Phone permission, then tap the tile-add button again.");
            return;
        }

        StatusBarManager manager = getSystemService(StatusBarManager.class);
        if (manager == null) {
            status.setText("Quick Settings tile requests are unavailable on this device. Add the tile from Quick Settings Edit.");
            return;
        }

        ComponentName component = new ComponentName(this, serviceClass);
        manager.requestAddTileService(
                component,
                label,
                Icon.createWithResource(this, R.drawable.ic_sim_tile),
                getMainExecutor(),
                result -> {
                    String message;
                    switch (result) {
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED:
                            message = label + " was added.";
                            break;
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED:
                            message = label + " is already in Quick Settings.";
                            break;
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED:
                            message = label + " was not added. Approve the Android prompt to add it.";
                            break;
                        default:
                            message = "Tile request finished (result " + result + ").";
                            break;
                    }
                    status.setText(message);
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                }
        );
        status.setText("Android is asking whether to add " + label + ". Approve the system prompt.");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PHONE_STATE) {
            String message = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    ? "Permission granted. Tap the SIM 1 or SIM 2 button to add its tile."
                    : "Phone permission is required for a tile to identify its SIM slot.";
            status.setText(message);
        }
    }
}
