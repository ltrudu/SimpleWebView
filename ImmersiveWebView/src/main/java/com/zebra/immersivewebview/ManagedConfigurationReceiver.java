package com.zebra.immersivewebview;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.RestrictionsManager;
import android.content.SharedPreferences;
import android.os.Bundle;

public class ManagedConfigurationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Constants.MANAGED_CONFIGURATION_RECEIVER_ACTION.equals(intent.getAction())) {
            // Get the restrictions manager
            RestrictionsManager restrictionsManager = (RestrictionsManager) context.getSystemService(Context.RESTRICTIONS_SERVICE);
            Bundle restrictions = restrictionsManager.getApplicationRestrictions();

            // Update shared preferences with managed configuration values
            updateSharedPreferences(context, restrictions);

            // Restart MainActivity to apply new configuration
            restartMainActivity(context);
        }
    }

    private void updateSharedPreferences(Context context, Bundle restrictions) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Update URL if provided in managed configuration
        if (restrictions.containsKey(Constants.SHARED_PREFERENCES_URL)) {
            String url = restrictions.getString(Constants.SHARED_PREFERENCES_URL);
            if (url != null && !url.isEmpty()) {
                editor.putString(Constants.SHARED_PREFERENCES_URL, url);
            }
        }

        // Update text zoom if provided in managed configuration
        if (restrictions.containsKey(Constants.SHARED_PREFERENCES_TEXT_ZOOM)) {
            int textZoom = restrictions.getInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
            editor.putInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, textZoom);
        }

        // Update URL override search value if provided in managed configuration
        if (restrictions.containsKey(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE)) {
            String urlOverrideSearch = restrictions.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE);
            if (urlOverrideSearch != null) {
                editor.putString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE, urlOverrideSearch);
            }
        }

        // Update URL override replace value if provided in managed configuration
        if (restrictions.containsKey(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE)) {
            String urlOverrideReplace = restrictions.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE);
            if (urlOverrideReplace != null) {
                editor.putString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE, urlOverrideReplace);
            }
        }

        editor.apply();
    }

    private void restartMainActivity(Context context) {
        if(MainActivity.mainActivity != null) {
            Intent intent = new Intent(context, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        }
    }
}