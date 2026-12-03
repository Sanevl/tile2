package com.sanevl.simnetworklauncher;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.widget.Toast;

abstract class SimSlotTileService extends TileService {
    abstract int getSlotIndex();
    abstract String getSlotLabel();

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel(getSlotLabel() + " Network");
            tile.setState(Tile.STATE_ACTIVE);
            tile.updateTile();
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Open SIM Network Tile Manager and allow Phone permission first.", Toast.LENGTH_LONG).show();
            Intent app = new Intent(this, MainActivity.class);
            app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapseCompat(app, 900 + getSlotIndex());
            return;
        }

        try {
            SubscriptionManager manager = getSystemService(SubscriptionManager.class);
            SubscriptionInfo info = manager.getActiveSubscriptionInfoForSimSlotIndex(getSlotIndex());
            if (info == null) {
                Toast.makeText(this, getSlotLabel() + " is not active or available.", Toast.LENGTH_LONG).show();
                return;
            }

            Intent settings = new Intent("android.settings.NETWORK_OPERATOR_SETTINGS");
            settings.putExtra("android.provider.extra.SUB_ID", info.getSubscriptionId());
            settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivityAndCollapseCompat(settings, 1000 + getSlotIndex());
        } catch (Exception e) {
            Toast.makeText(this, "Could not open " + getSlotLabel() + " network settings.", Toast.LENGTH_LONG).show();
        }
    }

    private void startActivityAndCollapseCompat(Intent intent, int requestCode) {
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
