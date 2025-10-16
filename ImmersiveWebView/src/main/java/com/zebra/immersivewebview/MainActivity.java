package com.zebra.immersivewebview;

import android.app.ComponentCaller;
import android.content.Context;
import android.content.Intent;
import android.content.RestrictionsManager;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private String pendingUrl = null;

    private Preferences shortCutPreferences = null;

    public static MainActivity mainActivity = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        if(intent != null) {
            Log.d(Constants.TAG, "MainActivity::OnCreate::Intent Received.");

            // Check if this was a start activity to register the broadcast receiver
            String autoquit = intent.getStringExtra(Constants.EXTRA_AUTOQUIT);
            if (autoquit != null && autoquit.equalsIgnoreCase("true")) {
                finish();
            }
        }

        setContentView(R.layout.activity_main);

        // Check for managed configuration and update SharedPreferences
        checkAndApplyManagedConfiguration();

        // Enable full immersive mode
        enableImmersiveMode();

        // Extract URL from intent before creating fragment
        if(intent != null) {
            Log.d(Constants.TAG, "MainActivity::OnCreate::Intent Received.");
            if(intent.getStringExtra(Constants.EXTRA_URL) == null)
                pendingUrl = extractUrlFromIntent(intent);
            else
            {
                extractShortCutPreferencesFromIntent(intent);
            }
        }
        else
        {
            Log.d(Constants.TAG, "MainActivity::OnCreate:: No Intent Received.");
            pendingUrl = null;
        }

        // Add WebViewFragment if not already added (to handle orientation changes)
        if (savedInstanceState == null) {
            WebViewFragment webViewFragment = new WebViewFragment();


            if(shortCutPreferences != null) {
                // Pass shortcut preferences
                Bundle args = new Bundle();
                // URL has always a value
                args.putString(Constants.EXTRA_URL, shortCutPreferences.URL);
                if(shortCutPreferences.TextZoom != null)
                {
                    args.putInt(Constants.EXTRA_TEXTZOOM, shortCutPreferences.TextZoom);
                }
                if(shortCutPreferences.SourceURLOverrideSearch != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE, shortCutPreferences.SourceURLOverrideSearch);
                }
                if(shortCutPreferences.SourceURLOverrideReplace != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE, shortCutPreferences.SourceURLOverrideReplace);
                }
                webViewFragment.setArguments(args);
            }
            else

            if (pendingUrl != null) {
                // Pass the URL to the fragment if available
                Log.d(Constants.TAG, "MainActivity::OnCreate::pendingUrl is not null, sending url to webviewfragment: " + pendingUrl);
                Bundle args = new Bundle();
                args.putString(Constants.QUERY_URL, pendingUrl);
                webViewFragment.setArguments(args);
                pendingUrl = null; // Clear after passing to fragment
            }

            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, webViewFragment);
            transaction.commit();
        }
        mainActivity = this;
    }

    @Override
    protected void onResume() {
        super.onResume();
        mainActivity = this;
    }

    @Override
    protected void onPause() {
        mainActivity = null;
        super.onPause();
    }

    @Override
    public void onNewIntent(@NonNull Intent intent, @NonNull ComponentCaller caller) {
        super.onNewIntent(intent, caller);
        setIntent(intent);
        handleIntent(intent);
    }

    private void extractShortCutPreferencesFromIntent(Intent intent)
    {
        shortCutPreferences = new Preferences();

        // Update URL if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL)) {
            shortCutPreferences.URL = intent.getStringExtra(Constants.EXTRA_URL);
            pendingUrl = shortCutPreferences.URL;
        }

        if(shortCutPreferences.URL == null || shortCutPreferences.URL.isEmpty()){
            Toast.makeText(this, "URL Not found in shortcut", Toast.LENGTH_LONG).show();
            Log.e(Constants.TAG, "URL Not found in shortcut");
            return;
        }

        // Update text zoom if provided in intent
        if (intent.hasExtra(Constants.EXTRA_TEXTZOOM)) {
            int zoom = intent.getIntExtra(Constants.EXTRA_TEXTZOOM, -1);
            shortCutPreferences.TextZoom = zoom != -1 ? zoom : null;
        }

        // Update URL override search value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE)) {
            shortCutPreferences.SourceURLOverrideSearch = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE);
        }

        // Update URL override replace value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE)) {
            shortCutPreferences.SourceURLOverrideReplace = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE);
        }

    }

    /**
     * Extract URL from intent data
     * @param intent The intent to extract URL from
     * @return The URL string or null if not found
     */
    private String extractUrlFromIntent(Intent intent) {
        if (intent != null) {
            Uri data = intent.getData();
            if (data != null) {
                Log.d(Constants.TAG, "Intent data: " + data.toString());
                String path = data.getPath();
                if(path != null) {
                    Log.d(Constants.TAG, "Intent path: " + path);
                    if (path.startsWith(Constants.DEEP_LINK_PREFIX)) {
                        // This is a deeplink, expect to get the url in the URL Query
                        String url = data.getQueryParameter(Constants.QUERY_URL);
                        if (url != null && !url.isEmpty()) {
                            Log.d(Constants.TAG, "MainActivity::extractUrlFromIntent:: Found url: " + url);
                            return url;
                        } else {
                            Log.d(Constants.TAG, "MainActivity::extractUrlFromIntent:: No url found at query parameter: " + Constants.QUERY_URL);
                        }
                    }
                    else
                    {
                        return data.toString();
                    }
                }
            }
            else
            {
                String shortCutURL = intent.getStringExtra(Constants.SHORTCUT_URL);
                if(shortCutURL != null && shortCutURL.isEmpty() == false)
                {
                    // This is a shortcut intent
                    String url = data.getQueryParameter(Constants.SHORTCUT_URL);
                    return url;
                }
                Log.d(Constants.TAG, "MainActivity::extractUrlFromIntent:: Intent data is null");
            }
        }
        return null;
    }

    /**
     * Handle intent and load URL in WebView if available
     * This is used when the activity is already running (onNewIntent)
     */
    private void handleIntent(Intent intent) {
        Log.d(Constants.TAG, "MainActivity::handleIntent::");
        String url = extractUrlFromIntent(intent);
        if (url != null) {
            Log.d(Constants.TAG, "MainActivity::handleIntent:: url found: " + url);
            // Get the WebViewFragment and load the URL
            WebViewFragment webViewFragment = (WebViewFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragment_container);
            if (webViewFragment != null) {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: webviewfragment available, loading : " + url);
                webViewFragment.loadUrl(url);
            }
            else
            {
                Log.d(Constants.TAG, "MainActivity::handleIntent::WebviewFragment not available, can't load url: " + url);
            }
        }
        else
        {
            Log.d(Constants.TAG, "MainActivity::handleIntent:: no url found.");
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enableImmersiveMode();
        }
    }

    private void enableImmersiveMode() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            // For API 30 and above
            WindowInsetsController insetsController = getWindow().getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            // For API 29 and below
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }

    private void checkAndApplyManagedConfiguration() {
        RestrictionsManager restrictionsManager = (RestrictionsManager) getSystemService(Context.RESTRICTIONS_SERVICE);
        Bundle restrictions = restrictionsManager.getApplicationRestrictions();

        if (restrictions != null && !restrictions.isEmpty()) {
            SharedPreferences sharedPreferences = getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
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

            editor.apply();
        }
    }
}