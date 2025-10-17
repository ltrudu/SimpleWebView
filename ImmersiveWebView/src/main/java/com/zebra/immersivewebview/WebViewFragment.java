package com.zebra.immersivewebview;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.fragment.app.Fragment;

import java.net.URISyntaxException;

public class WebViewFragment extends Fragment {

    private WebView webView;
    private String url = null;
    private Integer textZoom = null;
    private String SourceURLOverrideSearch = null;
    private String SourceURLOverrideReplace = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_webview, container, false);

        webView = view.findViewById(R.id.webview);

        // Load URL and text zoom only if this is a fresh creation (not a configuration change)
        if (savedInstanceState == null) {
            Log.d(Constants.TAG, "WebViewFragment::onCreateView::Fresh creation");
            // Check if URL was passed via arguments (from intent)
            Bundle args = getArguments();
            if (args != null) {
                Log.d(Constants.TAG, "WebViewFragment::onCreateView::Arguments found");
                if (args.containsKey(Constants.EXTRA_URL)) {
                    url = args.getString(Constants.EXTRA_URL);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView::Argument " + Constants.EXTRA_URL + " found with value: " + url);
                }
                else
                {
                    // Check if we have arguments from the shortcut
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: No Argument " + Constants.EXTRA_URL + " found.");
                }
                if(args.containsKey(Constants.EXTRA_TEXTZOOM))
                {
                    textZoom = args.getInt(Constants.EXTRA_TEXTZOOM);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found TextZoom = " + String.valueOf(textZoom));

                }
                if(args.containsKey(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE))
                {
                    SourceURLOverrideSearch = args.getString(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found SourceURLOverrideSearch = " + SourceURLOverrideSearch);

                }
                if(args.containsKey(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE))
                {
                    SourceURLOverrideReplace = args.getString(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found SourceURLOverrideReplace = " + SourceURLOverrideReplace);

                }
            }
            else
            {
                Log.d(Constants.TAG, "WebViewFragment::onCreateView::No arguments found");
            }

            // If no URL from intent, use the one from SharedPreferences
            if (url == null || url.isEmpty()) {
                Log.d(Constants.TAG, "WebViewFragment::onCreateView::No url to load set, using SharedPreferences URL");
                url = getUrlFromSharedPreferences();
            }

            setupWebView();
            webView.loadUrl(getReplacedURLIfNecessary(url));
        }
        else {
            setupWebView();
        }


        return view;
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // Enable zoom controls
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // Set text zoom from SharedPreferences
        if(textZoom == null)
            textZoom = getTextZoomFromSharedPreferences();
        webSettings.setTextZoom(textZoom);

        if(SourceURLOverrideSearch == null)
            SourceURLOverrideSearch = getUrlOverrideSearchFromSharedPreferences();

        if(SourceURLOverrideReplace == null)
            SourceURLOverrideReplace = getUrlOverrideReplaceFromSharedPreferences();

        // Set user agent
        webSettings.setUserAgentString(webSettings.getUserAgentString());

        // Set web view client to handle navigation within the webview
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                Log.d(Constants.TAG, "WebViewClient::shouldOverrideUrlLoading::Trying to open URL: " + url);
                // Handle intent:// scheme
                if (url.startsWith("intent://")) {
                    Log.d(Constants.TAG, "WebViewClient::shouldOverrideUrlLoading::Trying to open an intent scheme url: " + url);
                    try {
                        Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                        Log.d(Constants.TAG, "WebViewClient::shouldOverrideUrlLoading::Successfully decoded intent URL: " + intent.toString());
                        startActivity(intent);
                        return true;
                    } catch (URISyntaxException e) {
                        Log.e(Constants.TAG, "WebViewClient::shouldOverrideUrlLoading::Failed to parse intent URI: " + url, e);
                        return false;
                    } catch (Exception e) {
                        Log.e(Constants.TAG, "WebViewClient::shouldOverrideUrlLoading::Failed to start intent: " + url, e);
                        return false;
                    }
                }

              
                view.loadUrl(getReplacedURLIfNecessary(url));

                return true;
            }
        });
    }

    private String getUrlOverrideSearchFromSharedPreferences() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE, Constants.DEFAULT_URL_OVERRIDE_SEARCH_VALUE);
    }

    private String getUrlOverrideReplaceFromSharedPreferences() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE, Constants.DEFAULT_URL_OVERRIDE_REPLACE_VALUE);
    }

    private String getUrlFromSharedPreferences() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getString(Constants.SHARED_PREFERENCES_URL, Constants.DEFAULT_URL);
    }

    private int getTextZoomFromSharedPreferences() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(Constants.SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(Constants.SHARED_PREFERENCES_TEXT_ZOOM, Constants.DEFAULT_TEXT_ZOOM);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the WebView state to handle orientation changes
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    public void onViewStateRestored(Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        // Restore the WebView state after orientation change
        if (savedInstanceState != null && webView != null) {
            webView.restoreState(savedInstanceState);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    public void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    /**
     * Load a URL in the WebView
     * @param url The URL to load
     */
    public void loadUrl(String url) {
        if (webView != null && url != null && !url.isEmpty()) {
            webView.loadUrl(getReplacedURLIfNecessary(url));
        }
    }

    private String getReplacedURLIfNecessary(String url) {
        if(SourceURLOverrideSearch == null || SourceURLOverrideReplace == null ||
                SourceURLOverrideSearch.isEmpty() == true || SourceURLOverrideReplace.isEmpty() == true) {
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::SourceURLOverrideSearch is empty");
             return url;
         }
         else
         {
             String replacedURL = url.replace(SourceURLOverrideSearch, SourceURLOverrideReplace);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Overriding URL values: " + url);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Search: " + SourceURLOverrideSearch);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Replace: " + SourceURLOverrideReplace);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Result: " + replacedURL);

             return replacedURL;
         }
    }
}
