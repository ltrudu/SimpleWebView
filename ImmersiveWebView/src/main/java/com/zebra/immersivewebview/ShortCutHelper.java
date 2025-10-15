package com.zebra.immersivewebview;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.util.Collections;

public class ShortCutHelper {

    /**
     * Creates and publishes a single dynamic app shortcut.
     * * @param context The application context.
     * @param shortcutId A unique, stable identifier for the shortcut (e.g., "user_profile").
     * @param shortLabel The short text displayed on the launcher (max 10 characters).
     * @param longLabel The long text displayed when the user long-presses the app icon.
     * @param iconResId The resource ID of the icon drawable (e.g., R.drawable.ic_shortcut_icon).
     * @param url The target URL or deep link for the shortcut.
     */
    public static void createURLShortcut(
            Context context,
            String shortcutId,
            String shortLabel,
            String longLabel,
            int iconResId,
            String url) {

        // Check if the Android version supports App Shortcuts (API 25/7.1 or newer)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            Toast.makeText(context, "App Shortcuts are not supported on this Android version.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Get the system service
        ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);

        // Safety check: ensure manager is available and max shortcuts limit is not exceeded
        if (shortcutManager == null || shortcutManager.getDynamicShortcuts().size() >= shortcutManager.getMaxShortcutCountPerActivity()) {
            // Optional: Log an error or handle the limit case
            Toast.makeText(context, "Shortcut limit reached or manager unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Define the Intent (what happens when the shortcut is tapped)
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

        // Add flags to ensure the app is launched correctly
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // 3. Build the ShortcutInfo object
        ShortcutInfo shortcut = new ShortcutInfo.Builder(context, shortcutId)
                .setShortLabel(shortLabel)
                .setLongLabel(longLabel)
                .setIcon(Icon.createWithResource(context, iconResId))
                .setIntent(intent)
                .build();

        // 4. Publish (set or update) the dynamic shortcut
        try {
            shortcutManager.setDynamicShortcuts(Collections.singletonList(shortcut));
            // Optional: Show success message or log
            Toast.makeText(context, "Shortcut created for: " + shortLabel, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Handle potential SecurityException or other issues
            Toast.makeText(context, "Failed to create shortcut.", Toast.LENGTH_SHORT).show();
        }
    }

    public static void createWithExtraShortcut(
            Context context,
            String shortcutId,
            String shortLabel,
            String longLabel,
            String iconPath,
            String urlToOpen,
            Integer zoomFactor,
            String overrideSearchValue,
            String overrideReplaceValue) {

        // Check if the Android version supports App Shortcuts (API 25/7.1 or newer)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            Toast.makeText(context, "App Shortcuts are not supported on this Android version.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 0. Get the system service
        ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);

        // Safety check: ensure manager is available and max shortcuts limit is not exceeded
        if (shortcutManager == null || shortcutManager.getDynamicShortcuts().size() >= shortcutManager.getMaxShortcutCountPerActivity()) {
            // Optional: Log an error or handle the limit case
            Toast.makeText(context, "Shortcut limit reached or manager unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Define the Intent
        Intent intent = new Intent(Intent.ACTION_VIEW);

        // Explicitly set the Component (Activity) to launch
        // Replace 'TargetActivity.class' with the actual Activity class in your app
        intent.setComponent(new ComponentName(context, MainActivity.class));

        // Add flags to ensure the app is launched correctly
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // 2. Attach the Qualified Parameters (Intent Extras)
        if(urlToOpen != null && urlToOpen.isEmpty() == false)
            intent.putExtra(Constants.SHORTCUT_URL, urlToOpen);

        if(zoomFactor != null && zoomFactor > 0)
            intent.putExtra(Constants.SHORTCUT_TEXT_ZOOM, zoomFactor);

        if(overrideSearchValue != null && overrideSearchValue.isEmpty() == false)
            intent.putExtra(Constants.SHORTCUT_URL_OVERRIDE_SEARCH_VALUE, overrideSearchValue);

        if(overrideReplaceValue != null && overrideReplaceValue.isEmpty() == false)
            intent.putExtra(Constants.SHORTCUT_URL_OVERRIDE_REPLACE_VALUE, overrideReplaceValue);

        // Create shortcut icon
        Icon shortcutIcon;
        File iconFile = null;
        if(iconPath != null && iconPath.isEmpty() == false)
        {
            iconFile = new File(iconPath);
        }

        if (iconFile !=null && iconFile.exists()) {
            // Use the icon from the specified file path
            shortcutIcon = Icon.createWithFilePath(iconPath);
        } else {
            // Fallback: If the file doesn't exist, use a default resource icon
            // R.drawable.ic_default_icon must exist in your project's drawable folder!
            shortcutIcon = Icon.createWithResource(context, R.drawable.ic_launcher_foreground);
        }

        // 3. Build the ShortcutInfo object
        ShortcutInfo shortcut = new ShortcutInfo.Builder(context, shortcutId)
                .setShortLabel(shortLabel)
                .setLongLabel(longLabel)
                .setIcon(shortcutIcon)
                .setIntent(intent) // Intent with ComponentName and Extras is attached here
                .build();

        // 4. Publish (set or update) the dynamic shortcut
        try {
            if(shortcutManager.isRequestPinShortcutSupported())
            {
                shortcutManager.requestPinShortcut(shortcut, null);
            }
            else {
                shortcutManager.setDynamicShortcuts(Collections.singletonList(shortcut));
            }
            // Optional: Show success message or log
            Toast.makeText(context, "Shortcut created for: " + shortcutId, Toast.LENGTH_SHORT).show();
            Log.d(Constants.TAG, "Shortcut created for: " + shortcutId);
        } catch (Exception e) {
            // Handle potential SecurityException or other issues
            Toast.makeText(context, "Failed to create shortcut.", Toast.LENGTH_SHORT).show();
        }
    }
}