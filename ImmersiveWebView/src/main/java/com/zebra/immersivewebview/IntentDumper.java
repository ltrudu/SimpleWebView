package com.zebra.immersivewebview;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import java.util.Set;

public class IntentDumper {

    private static final String TAG = "IntentDumper";

    /**
     * Dumps all contents of an Intent to Logcat (priority: Debug).
     * * @param intent The Intent object to inspect.
     */
    public static void dump(Intent intent) {
        if (intent == null) {
            Log.d(TAG, "Intent is null.");
            return;
        }

        Log.d(TAG, "------------------------------ Intent Dump Start ------------------------------");

        // --- Core Intent Properties ---
        Log.d(TAG, "Action: " + (intent.getAction() != null ? intent.getAction() : "N/A"));
        Log.d(TAG, "Data (URI): " + (intent.getDataString() != null ? intent.getDataString() : "N/A"));
        Log.d(TAG, "Type (MIME): " + (intent.getType() != null ? intent.getType() : "N/A"));

        // Flags are often important, so display them in hex format
        Log.d(TAG, "Flags: 0x" + Integer.toHexString(intent.getFlags()));
        Log.d(TAG, "Component: " + (intent.getComponent() != null ? intent.getComponent().toShortString() : "N/A"));

        // --- Categories ---
        Set<String> categories = intent.getCategories();
        if (categories != null && !categories.isEmpty()) {
            Log.d(TAG, "Categories: " + categories.toString());
        } else {
            Log.d(TAG, "Categories: N/A");
        }

        // --- Extras (Bundle) ---
        Bundle extras = intent.getExtras();
        if (extras != null) {
            Log.d(TAG, "--- Extras (Bundle) Content Start ---");
            dumpBundle(extras);
            Log.d(TAG, "--- Extras (Bundle) Content End ---");
        } else {
            Log.d(TAG, "No Extras (Bundle) found.");
        }

        Log.d(TAG, "------------------------------ Intent Dump End  ------------------------------");
    }

    public static void dumpBundleContent(Bundle bundle)
    {
        Log.d(TAG, "------------------------------ Bundle Dump Start  ------------------------------");
        dumpBundle(bundle);
        Log.d(TAG, "------------------------------ Bundle Dump End  ------------------------------");
    }

    /**
     * Recursively dumps all key-value pairs in a Bundle to Logcat.
     * * @param bundle The Bundle object to inspect.
     */
    private static void dumpBundle(Bundle bundle) {
        Set<String> keys = bundle.keySet();
        for (String key : keys) {
            Object value = bundle.get(key);

            if (value instanceof Bundle) {
                // Handle nested Bundles recursively
                Log.d(TAG, "Key: **" + key + "** (Type: Nested Bundle)");
                Log.d(TAG, "------ Nested Bundle In: " + key + " ------");
                dumpBundle((Bundle) value);
                Log.d(TAG, "------ Nested Bundle Out: " + key + " ------");
            } else {
                // Log the key, value, and type
                String typeName = value != null ? value.getClass().getSimpleName() : "null";
                Log.d(TAG, "Key: **" + key + "** (Type: " + typeName + "), Value: " + value);
            }
        }
    }
}