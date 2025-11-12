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

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private Settings appExtraConfiguration = new Settings();

    public static MainActivity mainActivity = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ContextInfoLogger.logContext(this);

        Intent intent = getIntent();
        if(intent != null) {
            Log.d(Constants.TAG, "MainActivity::OnCreate::Intent Received.");

            IntentDumper.dump(intent);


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
                Log.d(Constants.TAG, "MainActivity::OnCreate ExtraConfiguration using deeplink values");
                appExtraConfiguration = extractSettingsFromDeeplLink(intent, null);
            }
            else if(hasIntentExtrasURL(intent))
            {
                Log.d(Constants.TAG, "MainActivity::OnCreate ExtraConfiguration using extra data");
                // Try to extract settings from extra data
                appExtraConfiguration = extractSettingsFromIntentExtras(intent, null);
            }
            if(appExtraConfiguration.URL == null || appExtraConfiguration.URL.isEmpty())
            {
                Log.d(Constants.TAG, "MainActivity::OnCreate appExtraConfiguration.URL is null or empty. Trying to get URI from Intent Data if available. appExtraConfiguration value:" + appExtraConfiguration.toString());
                if(hasIntentData(intent)) {
                    Log.d(Constants.TAG, "MainActivity::OnCreate appExtraConfiguration.URL is null or empty. Intend data found, trying to extract url.");
                    // Try to extract directly the URL from intent data
                    appExtraConfiguration = extractURLIfWellFormed(intent, appExtraConfiguration);
                    Log.d(Constants.TAG, "MainActivity::OnCreate appExtraConfiguration after trying to extract URL from intent: " + appExtraConfiguration.toString());
                }
                else
                {
                    Log.d(Constants.TAG, "MainActivity::OnCreate appExtraConfiguration.URL is null or empty. Intend data not found.");
                }
            }
        }

        // Update unset values from settings using shared preferences
        Log.d(Constants.TAG, "MainActivity::Update ExtraConfiguration with values from SharedPreferences if necessary");
        Log.d(Constants.TAG, "MainActivity::ExtraConfiguration before UPDATE : " + appExtraConfiguration.toString());
        appExtraConfiguration = updateSettingsWthSharedPreferences(appExtraConfiguration);
        Log.d(Constants.TAG, "MainActivity::ExtraConfiguration after update: " + appExtraConfiguration.toString());

        // Add WebViewFragment if not already added (to handle orientation changes)
        if (savedInstanceState == null) {
            Log.d(Constants.TAG, "MainActivity::savedInstanceState is null, new creation of the webviewfragment");
            WebViewFragment webViewFragment = new WebViewFragment();

            if(appExtraConfiguration != null) {
                Log.d(Constants.TAG, "MainActivity::appExtraConfiguration is not null, using its parameters to pass to the webview as extra arguments, using Settings: " + appExtraConfiguration.toString());
                // Pass shortcut preferences
                Bundle args = new Bundle();
                // URL has always a value
                args.putString(Constants.EXTRA_URL, appExtraConfiguration.URL);
                if(appExtraConfiguration.TextZoom != null)
                {
                    args.putInt(Constants.EXTRA_TEXTZOOM, appExtraConfiguration.TextZoom);
                }
                if(appExtraConfiguration.SourceURLOverrideSearch != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE, appExtraConfiguration.SourceURLOverrideSearch);
                }
                if(appExtraConfiguration.SourceURLOverrideReplace != null)
                {
                    args.putString(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE, appExtraConfiguration.SourceURLOverrideReplace);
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
        Log.i(Constants.TAG, "MainActivity::OnResume()");
        ContextInfoLogger.logContext(this);
    }

    @Override
    protected void onPause() {
        mainActivity = null;
        Log.i(Constants.TAG, "MainActivity::onPause()");
        ContextInfoLogger.logContext(this);
        super.onPause();
    }

    @Override
    public void onNewIntent(@NonNull Intent intent, @NonNull ComponentCaller caller) {
        super.onNewIntent(intent, caller);
        Log.i(Constants.TAG, "MainActivity::onNewIntent()");
        IntentDumper.dump(intent);
        ContextInfoLogger.logContext(this);
        setIntent(intent);
        handleIntent(intent);
    }

    private Settings updateSettingsWthSharedPreferences(Settings source)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::updateSettingsWthSharedPreferences BEGIN ----------------------------");
        Settings returnSettings = source;
        if(returnSettings == null) {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: No source settings provided starting with fresh settings.");
            returnSettings = new Settings();
        }
        else
        {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: Source settings provided: " + returnSettings.toString());
        }

        SharedPreferences sharedPreferences = this.getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);

        if(returnSettings.URL == null || returnSettings.URL.isEmpty())
        {
            returnSettings.URL = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL, Constants.DEFAULT_URL);
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.URL is null or empty, using shared preferences : " + returnSettings.URL);
        }
        else
        {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.URL is already defined, keeping original value : " + returnSettings.URL);
        }

        if(returnSettings.TextZoom == null)
        {
            returnSettings.TextZoom = sharedPreferences.getInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.TextZoom is null or empty, using shared preferences : " + returnSettings.TextZoom);
        }
        else
        {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.TextZoom is already defined, keeping original value : " + returnSettings.TextZoom);
        }

        if(returnSettings.SourceURLOverrideSearch == null || returnSettings.SourceURLOverrideSearch.isEmpty())
        {
            returnSettings.SourceURLOverrideSearch = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE, Constants.DEFAULT_URL_OVERRIDE_SEARCH_VALUE);
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.SourceURLOverrideSearch is null or empty, using shared preferences : " + returnSettings.SourceURLOverrideSearch);
        }
        else
        {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.SourceURLOverrideSearch is already defined, keeping original value : " + returnSettings.SourceURLOverrideSearch);
        }

        if(returnSettings.SourceURLOverrideReplace == null || returnSettings.SourceURLOverrideReplace.isEmpty())
        {
            returnSettings.SourceURLOverrideReplace = sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE, Constants.DEFAULT_URL_OVERRIDE_REPLACE_VALUE);
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.SourceURLOverrideReplace is null or empty, using shared preferences : " + returnSettings.SourceURLOverrideReplace);
        }
        else
        {
            Log.i(Constants.TAG, "updateSettingsWthSharedPreferences:: settings.SourceURLOverrideReplace is already defined, keeping original value : " + returnSettings.SourceURLOverrideReplace);
        }
        Log.i(Constants.TAG, "-------------------------MaiActivity::updateSettingsWthSharedPreferences END ----------------------------");
        return returnSettings;
    }

    private boolean hasIntentExtrasURL(Intent intent)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::hasIntentExtrasURL----------------------------");
        boolean hasIntentExtras = false;
        Log.d(Constants.TAG, "hasIntentExtrasURL:: intent.hasExtra(Constants.EXTRA_URL) = " + (intent.hasExtra(Constants.EXTRA_URL) ? "true" : "false"));
        hasIntentExtras = hasIntentExtras || intent.hasExtra(Constants.EXTRA_URL);
        Log.d(Constants.TAG, "hasIntentExtrasURL:: intent.hasExtra(Constants.EXTRA_URL_LC) = " + (intent.hasExtra(Constants.EXTRA_URL_LC) ? "true" : "false"));
        hasIntentExtras = hasIntentExtras || intent.hasExtra(Constants.EXTRA_URL_LC);
        Log.d(Constants.TAG, "hasIntentExtrasURL:: function will return value = " + (hasIntentExtras ? "true" : "false"));
        return hasIntentExtras;
    }

    private boolean hasIntentExtrasURLOrTextZoom(Intent intent)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::hasIntentExtrasURLOrTextZoom----------------------------");
        boolean hasIntentExtras = false;
        Log.d(Constants.TAG, "hasIntentExtrasURLOrTextZoom:: intent.hasExtra(Constants.EXTRA_URL) = " + (intent.hasExtra(Constants.EXTRA_URL) ? "true" : "false"));
        hasIntentExtras = hasIntentExtras || intent.hasExtra(Constants.EXTRA_URL);
        Log.d(Constants.TAG, "hasIntentExtrasURLOrTextZoom:: intent.hasExtra(Constants.EXTRA_URL_LC) = " + (intent.hasExtra(Constants.EXTRA_URL_LC) ? "true" : "false"));
        hasIntentExtras = hasIntentExtras || intent.hasExtra(Constants.EXTRA_URL_LC);
       Log.d(Constants.TAG, "hasIntentExtrasURLOrTextZoom:: intent.hasExtra(Constants.EXTRA_TEXTZOOM) = " + (intent.hasExtra(Constants.EXTRA_TEXTZOOM) ? "true" : "false"));
        hasIntentExtras = hasIntentExtras || intent.hasExtra(Constants.EXTRA_TEXTZOOM);
        Log.d(Constants.TAG, "hasIntentExtrasURLOrTextZoom:: function will return value = " + (hasIntentExtras ? "true" : "false"));
        return hasIntentExtras;
    }

    private Settings extractSettingsFromIntentExtras(Intent intent, Settings source)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::extractSettingsFromIntentExtras----------------------------");
        if(intent == null)
        {
            Log.d(Constants.TAG, "extractSettingsFromIntentExtras:: Intent == null, returning Source settings.");
            return source;
        }

        Settings returnSettings = source;
        if(returnSettings == null) {
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: No source settings provided starting with fresh settings.");
            returnSettings = new Settings();
        }
        else
        {
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: Source settings provided: " + returnSettings.toString());
        }

        // Update URL if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL)) {
            returnSettings.URL = intent.getStringExtra(Constants.EXTRA_URL);
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: EXTRA_URL provided: " + returnSettings.URL);
        }
        else if(intent.hasExtra(Constants.EXTRA_URL_LC)) {
            returnSettings.URL = intent.getStringExtra(Constants.EXTRA_URL_LC);
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: EXTRA_URL_LC provided: " + returnSettings.URL);
        }

        if(returnSettings.URL == null || returnSettings.URL.isEmpty()){
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: URL Not found in extras");
        }

        // Update text zoom if provided in intent
        if (intent.hasExtra(Constants.EXTRA_TEXTZOOM)) {
            int zoom = intent.getIntExtra(Constants.EXTRA_TEXTZOOM, -1);
            returnSettings.TextZoom = zoom != -1 ? zoom : null;
        }

        if(returnSettings.TextZoom == null){
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: TextZoom Not found in extras");
        }
        else
        {
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: TextZoom found in extras " + returnSettings.TextZoom.toString());
        }

        // Update URL override search value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE)) {
            returnSettings.SourceURLOverrideSearch = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE);
        }

        if(returnSettings.SourceURLOverrideSearch == null || returnSettings.SourceURLOverrideSearch.isEmpty()){
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: SourceURLOverrideSearch Not found in extras");
        }
        else
        {
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: SourceURLOverrideSearch found in extras: " + returnSettings.SourceURLOverrideSearch);
        }

        // Update URL override replace value if provided in intent
        if (intent.hasExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE)) {
            returnSettings.SourceURLOverrideReplace = intent.getStringExtra(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE);
        }

        if(returnSettings.SourceURLOverrideReplace == null || returnSettings.SourceURLOverrideReplace.isEmpty()){
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: SourceURLOverrideReplace Not found in extras");
        }
        else
        {
            Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: SourceURLOverrideReplace found in extras: " + returnSettings.SourceURLOverrideReplace);
        }

        Log.i(Constants.TAG, "extractSettingsFromIntentExtras:: Returned settings: " + returnSettings.toString());

        return returnSettings;
    }

    private boolean isDeepLinkURL(Intent intent)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::isDeepLinkURL----------------------------");
        if(intent != null)
        {
            Uri data = intent.getData();
            if (data != null) {
                Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL::Intent data: " + data.toString());
                String path = data.getPath();
                if (path != null) {
                    if (path.startsWith(Constants.DEEP_LINK_PREFIX)) {
                        Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL::Intent is deep link: " + path);
                        Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL:: Returning true");
                        return true;
                    }
                    else
                    {
                        Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL::Intent is not deep link: " + path);
                    }
                }
                else
                {
                    Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL::Intent path is null in data: " + data.toString());
                }
            }
            else
            {
                Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL::Intent has no data: " + intent.toString());
            }
        }
        Log.d(Constants.TAG, "MaiActivity::isDeepLinkURL:: returning false");
        return false;
    }

    private Settings extractSettingsFromDeeplLink(Intent intent, Settings source)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::extractSettingsFromDeeplLink----------------------------");
        Settings returnSettings = source;
        if(returnSettings == null) {
            returnSettings = new Settings();
            Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: Source settings is null creating new settings: " + returnSettings.toString());
        }
        else
        {
            Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: Source settings provided: " + returnSettings.toString());
        }

        if(intent != null) {
            Uri data = intent.getData();
            if (data != null) {
                if (data.getQueryParameter(Constants.QUERY_URL) != null) {
                    returnSettings.URL = data.getQueryParameter(Constants.QUERY_URL);
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: found  QUERY_URL" + returnSettings.URL);
                }
                else
                {
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: QUERY_URL not found");
                }

                if (data.getQueryParameter(Constants.QUERY_TEXTZOOM) != null) {
                    returnSettings.TextZoom = Integer.valueOf(data.getQueryParameter(Constants.QUERY_TEXTZOOM));
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: found  QUERY_TEXTZOOM" + returnSettings.TextZoom);
                }
                else
                {
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: QUERY_TEXTZOOM not found");
                }

                if (data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_SEARCH_VALUE) != null) {
                    returnSettings.SourceURLOverrideSearch = data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_SEARCH_VALUE);
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: found  QUERY_URL_OVERRIDE_SEARCH_VALUE" + returnSettings.SourceURLOverrideSearch);
                }
                else
                {
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: QUERY_URL_OVERRIDE_SEARCH_VALUE not found");
                }

                if (data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_REPLACE_VALUE) != null) {
                    returnSettings.SourceURLOverrideReplace = data.getQueryParameter(Constants.QUERY_URL_OVERRIDE_REPLACE_VALUE);
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: found  QUERY_URL_OVERRIDE_REPLACE_VALUE" + returnSettings.SourceURLOverrideReplace);
                }
                else
                {
                    Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: QUERY_URL_OVERRIDE_REPLACE_VALUE not found");
                }
            }
            else
            {
                Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: data is null.");
            }
        }
        else
        {
            Log.i(Constants.TAG, "MaiActivity::extractSettingsFromDeeplLink:: Intent is null.");
        }
        return returnSettings;
    }

    private boolean hasIntentData(Intent intent)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::hasIntentData----------------------------");
        Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: hasIntentData: " + (intent.getData() != null ? "true" : "false"));
        return intent.getData() != null;
    }

    private Settings extractURLIfWellFormed(Intent intent, Settings source)
    {
        Log.i(Constants.TAG, "-------------------------MaiActivity::extractURLIfWellFormed----------------------------");
        Settings returnSettings = source;
        if(returnSettings == null) {
            returnSettings = new Settings();
            Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: Source settings is null creating new settings: " + returnSettings.toString());
        }
        else
        {
            Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: Source settings provided: " + returnSettings.toString());
        }

        if(intent != null)
        {
            Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: intent is not null : " + intent.toString());
            Uri data = intent.getData();
            if(data != null)
            {
                String url = data.toString();
                Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: data is not null : " + url);
                if (url == null || url.isEmpty()) {
                    Log.e(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: ERROR data.toString is null or empty in intent : " + intent.toString());
                    return returnSettings;
                }
                else {
                    // Quick protocol check
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: url is not http or https : " + url + "\nReturning original settings: " + returnSettings.toString());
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
                                Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: protocol is not http or https : " + url + "\nReturning original settings: " + returnSettings.toString());
                                return returnSettings;
                            }
                            else {
                                Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: protocol http or https found on : " + url);
                                if(urlObj.getHost() != null && !urlObj.getHost().isEmpty())
                                {
                                    Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: gethost is not empty on url : " + url + "\nUpdating original settings: " + returnSettings.toString());
                                    returnSettings.URL = url;
                                    Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: New settings: " + returnSettings.toString());
                                }
                            }
                        } catch (MalformedURLException e)
                        {
                            Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: MalformedURLException on url : " + url + "\nReturning original settings: " + returnSettings.toString() + "\nException message: " + e.getMessage());
                            e.printStackTrace();
                            return returnSettings;
                        } catch(URISyntaxException e) {
                            Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: URISyntaxException on url : " + url + "\nReturning original settings: " + returnSettings.toString() + "\nException message: " + e.getMessage());
                            e.printStackTrace();
                            return returnSettings;
                        }
                    }
                }
            }
        }
        Log.i(Constants.TAG, "MaiActivity::extractURLIfWellFormed:: End of method, returning settings: " + returnSettings.toString());
        return returnSettings;
    }

    /**
     * Handle intent and load URL in WebView if available
     * This is used when the activity is already running (onNewIntent)
     */
    private void handleIntent(Intent intent) {
        Log.i(Constants.TAG, "-------------------------MaiActivity::handleIntent----------------------------");

        Settings valuesFromIntent = new Settings();

        // Check if this is a deeplink URL with Query elements
        if(isDeepLinkURL(intent))
        {
            Log.d(Constants.TAG, "MainActivity::handleIntent Settings using deeplink values");
            valuesFromIntent = extractSettingsFromDeeplLink(intent, valuesFromIntent);
        }
        else if(hasIntentExtrasURLOrTextZoom(intent))
        {
            Log.d(Constants.TAG, "MainActivity::handleIntent Settings using extra data");
            // Try to extract settings from extra data
            valuesFromIntent = extractSettingsFromIntentExtras(intent, valuesFromIntent);
        }
        if(appExtraConfiguration.URL == null || appExtraConfiguration.URL.isEmpty())
        {
            Log.d(Constants.TAG, "MainActivity::handleIntent appExtraConfiguration.URL is null or empty, Trying to get URI from Intent Data\nSettings before:" + valuesFromIntent.toString());
            // Try to extract directly the URL from intent data
            valuesFromIntent = extractURLIfWellFormed(intent, valuesFromIntent);
            Log.d(Constants.TAG, "MainActivity::handleIntent Settings after:" + valuesFromIntent.toString());
        }

        Log.d(Constants.TAG, "MainActivity::handleIntent:: url found: " + appExtraConfiguration.URL);
        // Get the WebViewFragment and load the URL
        WebViewFragment webViewFragment = (WebViewFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_container);
        if (webViewFragment != null) {
            Log.d(Constants.TAG, "MainActivity::handleIntent::WebviewFragment available, processing intent");

            if(valuesFromIntent.TextZoom != null)
            {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: setting zoom parameter : " + valuesFromIntent.TextZoom);
                webViewFragment.setTextZoom(valuesFromIntent.TextZoom);
            }
            if(valuesFromIntent.SourceURLOverrideSearch != null && valuesFromIntent.SourceURLOverrideSearch.isEmpty() == false)
            {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: setting SourceURLOverrideSearch parameter : " + valuesFromIntent.SourceURLOverrideSearch);
                webViewFragment.setSourceURLOverrideSearch(valuesFromIntent.SourceURLOverrideSearch);
            }
           if(valuesFromIntent.SourceURLOverrideReplace != null && valuesFromIntent.SourceURLOverrideReplace.isEmpty() == false)
            {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: setting SourceURLOverrideReplace parameter : " + valuesFromIntent.SourceURLOverrideReplace);
                webViewFragment.setSourceURLOverrideReplace(valuesFromIntent.SourceURLOverrideReplace);
            }
            if(valuesFromIntent.URL != null) {
                Log.d(Constants.TAG, "MainActivity::handleIntent:: loading url : " + valuesFromIntent.URL);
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