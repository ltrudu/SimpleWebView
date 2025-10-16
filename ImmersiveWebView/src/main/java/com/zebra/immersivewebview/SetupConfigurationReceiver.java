package com.zebra.immersivewebview;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

public class SetupConfigurationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Constants.SETUP_RECEIVER_ACTION.equals(intent.getAction())) {
            Log.d(Constants.TAG, "Received setup intent.");
            // Update shared preferences with managed configuration values
            updateSharedPreferences(context, intent);

            // Restart MainActivity to apply new configuration
            restartMainActivity(context);
        }
    }

    private void restartMainActivity(Context context) {
        if(MainActivity.mainActivity != null) {
            Intent intent = new Intent(context, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        }
    }

    private void updateSharedPreferences(Context context, Intent intent) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Update URL if provided in intent
        if (intent.hasExtra(Constants.SHARED_PREFERENCES_URL)) {
            String url = intent.getStringExtra(Constants.SHARED_PREFERENCES_URL);
            if (url != null && !url.isEmpty()) {
                Log.d(Constants.TAG, "Received setup intent url: " + url);
                editor.putString(Constants.SHARED_PREFERENCES_URL, url);
            }
        }

        // Update text zoom if provided in intent
        if (intent.hasExtra(Constants.SHARED_PREFERENCES_TEXT_ZOOM)) {
            int textZoom = intent.getIntExtra(Constants.SHARED_PREFERENCES_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
            Log.d(Constants.TAG, "Received setup intent textzoom: " + String.valueOf(textZoom));
            editor.putInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, textZoom);
        }

        // Update URL override search value if provided in intent
        if (intent.hasExtra(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE)) {
            String urlOverrideSearch = intent.getStringExtra(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE);
            if (urlOverrideSearch != null) {
                Log.d(Constants.TAG, "Received setup intent urlOverrideSearch: " + urlOverrideSearch);
                editor.putString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE, urlOverrideSearch);
            }
        }

        // Update URL override replace value if provided in intent
        if (intent.hasExtra(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE)) {
            String urlOverrideReplace = intent.getStringExtra(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE);
            if (urlOverrideReplace != null) {
                Log.d(Constants.TAG, "Received setup intent urlOverrideReplace: " + urlOverrideReplace);
                editor.putString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE, urlOverrideReplace);
            }
        }

        editor.apply();
    }
}
