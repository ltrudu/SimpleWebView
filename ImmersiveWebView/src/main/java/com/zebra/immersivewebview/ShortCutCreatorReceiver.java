package com.zebra.immersivewebview;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import java.util.UUID;

public class ShortCutCreatorReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Constants.SHORTCUT_RECEIVER_ACTION.equals(intent.getAction())) {
            // Update shared preferences with managed configuration values
            createShortcut(context, intent);
        }
    }

    private void createShortcut(Context context, Intent intent) {
        String url = null;
        Integer textZoom = null;
        String urlOverrideSearch = null;
        String urlOverrideReplace = null;
        String short_label = null;
        String long_label = null;
        String icon_path = null;

        // Update URL if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_URL)) {
            url = intent.getStringExtra(Constants.SHORTCUT_URL);
        }

        if(url == null || url.isEmpty()){
            Toast.makeText(context, "Can\'t create a shortcut without URL.", Toast.LENGTH_LONG).show();
            Log.e(Constants.TAG, "Can\'t create a shortcut without URL.");
            return;
        }

        // Update short label value if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_SHORT_LABEL)) {
            short_label = intent.getStringExtra(Constants.SHORTCUT_SHORT_LABEL);
        }

        if(short_label == null || short_label.isEmpty())
        {
            Toast.makeText(context, "Can\'t create a shortcut without short label.", Toast.LENGTH_LONG).show();
            Log.e(Constants.TAG, "Can\'t create a shortcut without short label.");
        }

        // Update long label value if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_LONG_LABEL)) {
            long_label = intent.getStringExtra(Constants.SHORTCUT_LONG_LABEL);
        }

        if(long_label == null || long_label.isEmpty())
        {
            long_label = short_label;
        }

        // Update text zoom if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_TEXT_ZOOM)) {
            textZoom = intent.getIntExtra(Constants.SHORTCUT_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
        }

        // Update URL override search value if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_URL_OVERRIDE_SEARCH_VALUE)) {
            urlOverrideSearch = intent.getStringExtra(Constants.SHORTCUT_URL_OVERRIDE_SEARCH_VALUE);
        }

        // Update URL override replace value if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_URL_OVERRIDE_REPLACE_VALUE)) {
            urlOverrideReplace = intent.getStringExtra(Constants.SHORTCUT_URL_OVERRIDE_REPLACE_VALUE);
        }

        // Update shortcut icon path value if provided in intent
        if (intent.hasExtra(Constants.SHORTCUT_ICON_PATH)) {
            icon_path = intent.getStringExtra(Constants.SHORTCUT_ICON_PATH);
        }

        UUID uuid = UUID.randomUUID();
        String shortcutID = "ImmersiveWebView_" + uuid.toString();
        ShortCutHelper.createWithExtraShortcut(context,
                shortcutID,
                short_label,
                long_label,
                icon_path,
                url,
                textZoom,
                urlOverrideSearch,
                urlOverrideReplace);
    }
}
