package com.zebra.immersivewebview;

import android.content.Intent;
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
    private Settings webViewConfiguration;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.i(Constants.TAG, "WebViewFragment::onCreateView");
        ContextInfoLogger.logContext(this.getContext());

        View view = inflater.inflate(R.layout.fragment_webview, container, false);

        webView = view.findViewById(R.id.webview);

        // Load URL and text zoom only if this is a fresh creation (not a configuration change)
        if (savedInstanceState == null) {
            Log.d(Constants.TAG, "WebViewFragment::onCreateView::Fresh creation");
            // Check if URL was passed via arguments (from intent)
            Bundle args = getArguments();
            if (args != null) {
                Log.d(Constants.TAG, "WebViewFragment::onCreateView::Arguments found");
                IntentDumper.dumpBundleContent(args);
                if (args.containsKey(Constants.EXTRA_URL)) {
                    if(webViewConfiguration == null)
                        webViewConfiguration = new Settings();
                    webViewConfiguration.URL = args.getString(Constants.EXTRA_URL);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView::Argument " + Constants.EXTRA_URL + " found with value: " + webViewConfiguration.URL);
                }
                else
                {
                    // Check if we have arguments from the shortcut
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: No Argument " + Constants.EXTRA_URL + " found.");
                }
                if(args.containsKey(Constants.EXTRA_TEXTZOOM))
                {
                    if(webViewConfiguration == null)
                        webViewConfiguration = new Settings();
                    webViewConfiguration.TextZoom = args.getInt(Constants.EXTRA_TEXTZOOM);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found TextZoom = " + String.valueOf(webViewConfiguration.TextZoom));

                }
                if(args.containsKey(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE))
                {
                    if(webViewConfiguration == null)
                        webViewConfiguration = new Settings();
                    webViewConfiguration.SourceURLOverrideSearch = args.getString(Constants.EXTRA_URL_OVERRIDE_SEARCH_VALUE);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found SourceURLOverrideSearch = " + webViewConfiguration.SourceURLOverrideSearch);

                }
                if(args.containsKey(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE))
                {
                    if(webViewConfiguration == null)
                        webViewConfiguration = new Settings();
                    webViewConfiguration.SourceURLOverrideReplace = args.getString(Constants.EXTRA_URL_OVERRIDE_REPLACE_VALUE);
                    Log.d(Constants.TAG, "WebViewFragment::onCreateView:: found SourceURLOverrideReplace = " + webViewConfiguration.SourceURLOverrideReplace);

                }
            }
            else
            {
                Log.d(Constants.TAG, "WebViewFragment::onCreateView::No arguments found");
            }

            setupWebView();
            webView.loadUrl(getReplacedURLIfNecessary(webViewConfiguration.URL));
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


        if(webViewConfiguration != null && webViewConfiguration.TextZoom != null)
            webSettings.setTextZoom(webViewConfiguration.TextZoom);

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
                        IntentDumper.dump(intent);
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


    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.i(Constants.TAG, "WebViewFragment::onSaveInstanceState");
        // Save the WebView state to handle orientation changes
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    public void onViewStateRestored(Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        Log.i(Constants.TAG, "WebViewFragment::onViewStateRestored");
        // Restore the WebView state after orientation change
        if (savedInstanceState != null && webView != null) {
            webView.restoreState(savedInstanceState);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.i(Constants.TAG, "WebViewFragment::onPause");
        if (webView != null) {
            webView.onPause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.i(Constants.TAG, "WebViewFragment::onResume");
        if (webView != null) {
            webView.onResume();
        }
    }

    @Override
    public void onDestroy() {
        Log.i(Constants.TAG, "WebViewFragment::onDestroy");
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
        Log.i(Constants.TAG, "WebViewFragment::loadUrl = " + url);
        if (webView != null && url != null && !url.isEmpty()) {
            webView.loadUrl(getReplacedURLIfNecessary(url));
        }
    }

    public void setTextZoom(Integer textZoom)
    {
        Log.i(Constants.TAG, "WebViewFragment::setTextZoom = " + (textZoom == null ? "null" : String.valueOf(textZoom)));
        if(textZoom != null) {
            webViewConfiguration.TextZoom = textZoom;
            WebSettings webSettings = webView.getSettings();
            webSettings.setTextZoom(webViewConfiguration.TextZoom);
        }
    }

    public void setSourceURLOverrideSearch(String SourceURLOverrideSearch)
    {
        Log.i(Constants.TAG, "WebViewFragment::SourceURLOverrideSearch = " + SourceURLOverrideSearch);
        webViewConfiguration.SourceURLOverrideSearch = SourceURLOverrideSearch;
    }

    public void setSourceURLOverrideReplace(String SourceURLOverrideReplace)
    {
        Log.i(Constants.TAG, "WebViewFragment::SourceURLOverrideReplace = " + SourceURLOverrideReplace);
        webViewConfiguration.SourceURLOverrideReplace = SourceURLOverrideReplace;
    }

    private String getReplacedURLIfNecessary(String url) {
        Log.i(Constants.TAG, "WebViewFragment::getReplacedURLIfNecessary Url = " + url);
        if(webViewConfiguration == null || webViewConfiguration.SourceURLOverrideSearch == null || webViewConfiguration.SourceURLOverrideReplace == null ||
                webViewConfiguration.SourceURLOverrideSearch.isEmpty() == true || webViewConfiguration.SourceURLOverrideReplace.isEmpty() == true) {
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::SourceURLOverrideSearch is empty");
             return url;
         }
         else
         {
             String replacedURL = url.replace(webViewConfiguration.SourceURLOverrideSearch, webViewConfiguration.SourceURLOverrideReplace);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Overriding URL values: " + url);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Search: " + webViewConfiguration.SourceURLOverrideSearch);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Replace: " + webViewConfiguration.SourceURLOverrideReplace);
             Log.d(Constants.TAG, "WebViewClient::getReplacedURLIfNecessary::Result: " + replacedURL);

             return replacedURL;
         }
    }
}
