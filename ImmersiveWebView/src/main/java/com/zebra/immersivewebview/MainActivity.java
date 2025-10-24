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

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private Settings appExtraSettings = new Settings();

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

            // Check if this is a deeplink URL with Query elements
            if(isDeepLinkURL(intent))
            {
                Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Settings using deeplink values");
                appExtraSettings = extractSettingsFromDeeplLink(intent, null);
            }
            else
            {
                Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Settings using extra data");
                // Try to extract settings from extra data
                appExtraSettings = extractSettingsFromIntentExtras(intent, null);
            }
            if(appExtraSettings.URL == null || appExtraSettings.URL.isEmpty())
            {
                Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Trying to get URI from Intent Data");
                // Try to extract directly the URL from intent data
                appExtraSettings = extractURLIfWellFormed(intent, null);
            }
        }

        // Update unset values from settings using shared preferences
        appExtraSettings = updateSettingsWthSharedPreferences(appExtraSettings);

        // Add WebViewFragment if not already added (to handle orientation changes)
        if (savedInstanceState == null) {
            WebViewFragment webViewFragment = new WebViewFragment();

            if(appExtraSettings != null) {
                // Pass shortcut preferences
                Bundle args = new Bundle();
                // URL has always a value
                args.putString(Constants.EXTRA_URL, appExtraSettings.URL);
                if(appExtraSettings.TextZoom != null)
                {
                    args.putInt(Constants.EXTRA_TEXTZOOM, appExtraSettings.TextZoom);
                }
                if(appExtraSettings.SourceURLOverrideSearch != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE, appExtraSettings.SourceURLOverrideSearch);
                }
                if(appExtraSettings.SourceURLOverrideReplace != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE, appExtraSettings.SourceURLOverrideReplace);
                }
                webViewFragment.setArguments(args);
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

    private Settings updateSettingsWthSharedPreferences(Settings source)
    {
        Settings returnSettings = source;
        if(returnSettings == null)
            returnSettings = new Settings();

        SharedPreferences sharedPreferences = this.getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);

        if(returnSettings.URL == null || returnSettings.URL.isEmpty())
        {
            returnSettings.URL = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL, Constants.DEFAULT_URL);
        }
        if(returnSettings.TextZoom == null)
        {
            returnSettings.TextZoom = sharedPreferences.getInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
        }
        if(returnSettings.SourceURLOverrideSearch == null || returnSettings.SourceURLOverrideSearch.isEmpty())
        {
            returnSettings.SourceURLOverrideSearch = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE, Constants.DEFAULT_URL_OVERRIDE_SEARCH_VALUE);
        }
        if(returnSettings.SourceURLOverrideReplace == null || returnSettings.SourceURLOverrideReplace.isEmpty())
        {
            returnSettings.SourceURLOverrideReplace = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE, Constants.DEFAULT_URL_OVERRIDE_REPLACE_VALUE);
        }
        return returnSettings;
    }


    private Settings extractSettingsFromIntentExtras(Intent intent, Settings source)
    {
        if(intent == null)
            return source;

        Settings returnSettings = source;
        if(returnSettings == null)
            returnSettings = new Settings();

        // Update URL if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL)) {
            returnSettings.URL = intent.getStringExtra(Constants.EXTRA_URL);
        }
        else if(intent.hasExtra(Constants.EXTRA_URL_LC)) {
            returnSettings.URL = intent.getStringExtra(Constants.EXTRA_URL_LC);
        }

        if(returnSettings.URL == null || returnSettings.URL.isEmpty()){
            Log.w(Constants.TAG, "URL Not found in extras");
        }

        // Update text zoom if provided in intent
        if (intent.hasExtra(Constants.EXTRA_TEXTZOOM)) {
            int zoom = intent.getIntExtra(Constants.EXTRA_TEXTZOOM, -1);
            returnSettings.TextZoom = zoom != -1 ? zoom : null;
        }

        // Update URL override search value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE)) {
            returnSettings.SourceURLOverrideSearch = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE);
        }

        // Update URL override replace value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE)) {
            returnSettings.SourceURLOverrideReplace = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE);
        }

        return returnSettings;
    }

    private boolean isDeepLinkURL(Intent intent)
    {
        if(intent != null)
        {
            Uri data = intent.getData();
            if (data != null) {
                Log.d(Constants.TAG, "Intent data: " + data.toString());
                String path = data.getPath();
                if (path != null) {
                    if (path.startsWith(Constants.DEEP_LINK_PREFIX))
                        return true;
                }
            }
        }
        return false;
    }

    private Settings extractSettingsFromDeeplLink(Intent intent, Settings source)
    {
        Settings returnSettings = source;
        if(returnSettings == null)
            returnSettings = new Settings();

        if(intent != null) {
            Uri data = intent.getData();
            if (data != null) {
                if (data.getQueryParameter(Constants.QUERY_URL) != null)
                    returnSettings.URL = data.getQueryParameter(Constants.QUERY_URL);

                if (data.getQueryParameter(Constants.QUERY_TEXTZOOM) != null)
                    returnSettings.TextZoom = Integer.valueOf(data.getQueryParameter(Constants.QUERY_TEXTZOOM));

                if (data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_SEARCH_VALUE) != null)
                    returnSettings.SourceURLOverrideSearch = data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_SEARCH_VALUE);

                if (data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_REPLACE_VALUE) != null)
                    returnSettings.SourceURLOverrideReplace = data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_REPLACE_VALUE);
            }
        }
        return returnSettings;
    }

    private Settings extractURLIfWellFormed(Intent intent, Settings source)
    {
        Settings returnSettings = source;
        if(returnSettings == null)
            returnSettings = new Settings();

        if(intent != null)
        {
            Uri data = intent.getData();
            if(data != null)
            {
                String url = data.toString();
                if (url == null || url.isEmpty()) {
                    return returnSettings;
                }
                else {
                    // Quick protocol check
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        return returnSettings;
                    }
                    else {

                        try {
                            // Check URL structure
                            URL urlObj = new URL(url);

                            // Verify it can be converted to URI (stricter validation)
                            urlObj.toURI();

                            // Verify protocol
                            String protocol = urlObj.getProtocol();
                            if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) {
                                return returnSettings;
                            }
                            else {
                                if(urlObj.getHost() != null && !urlObj.getHost().isEmpty())
                                {
                                    returnSettings.URL = url;
                                }
                            }
                        } catch (MalformedURLException | URISyntaxException e) {
                            return returnSettings;
                        }
                    }
                }
            }
        }
        return returnSettings;
    }

    /**
     * Handle intent and load URL in WebView if available
     * This is used when the activity is already running (onNewIntent)
     */
    private void handleIntent(Intent intent) {
        Log.d(Constants.TAG, "MainActivity::handleIntent::");

        Settings valuesFromIntent = new Settings();

        // Check if this is a deeplink URL with Query elements
        if(isDeepLinkURL(intent))
        {
            Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Settings using deeplink values");
            valuesFromIntent = extractSettingsFromDeeplLink(intent, null);
        }
        else
        {
            Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Settings using extra data");
            // Try to extract settings from extra data
            valuesFromIntent = extractSettingsFromIntentExtras(intent, null);
        }
        if(appExtraSettings.URL == null || appExtraSettings.URL.isEmpty())
        {
            Log.d(Constants.TAG, "MainActivity::onCreateView::OnCreate Trying to get URI from Intent Data");
            // Try to extract directly the URL from intent data
            valuesFromIntent = extractURLIfWellFormed(intent, null);
        }

        Log.d(Constants.TAG, "MainActivity::handleIntent:: url found: " + appExtraSettings.URL);
        // Get the WebViewFragment and load the URL
        WebViewFragment webViewFragment = (WebViewFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_container);
        if (webViewFragment != null) {
            if(valuesFromIntent.TextZoom != null)
            {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: webviewfragment available, setting zoom parameter : " + valuesFromIntent.TextZoom);
                webViewFragment.setTextZoom(valuesFromIntent.TextZoom);
            }
            if(valuesFromIntent.URL != null) {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: webviewfragment available, loading : " + valuesFromIntent.URL);
                webViewFragment.loadUrl(valuesFromIntent.URL);
            }
        }
        else
        {
            Log.d(Constants.TAG, "MainActivity::handleIntent::WebviewFragment not available, can't process intent");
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