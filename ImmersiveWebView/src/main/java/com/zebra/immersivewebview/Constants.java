package com.zebra.immersivewebview;

public class Constants {
    public static final String TAG = "ImmersiveWV";

    //public static final String DEFAULT_URL = "https://www.zebra.com";
    //public static final String  DEFAULT_URL = "http://192.168.1.188:4000";
    public static final String DEFAULT_URL = "https://pos.prprod.adeiz.com/login";

    public static final String  SHARED_PREFERENCES_NAME = "simple_webview";
    public static final String SHARED_PREFERENCES_URL = "url";
    public static final int     DEFAULT_TEXT_ZOOM = 100;
    public static final String  SHARED_PREFERENCES_TEXT_ZOOM = "text_zoom";

    //public static final String DEFAULT_URL_OVERRIDE_SEARCH_VALUE = "";
    public static final String DEFAULT_URL_OVERRIDE_SEARCH_VALUE = "www.immersivewebview.com";
    public static final String SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE = "url_override_search";

    public static final String DEFAULT_URL_OVERRIDE_REPLACE_VALUE = "pos.prprod.adeiz.com";
    //public static final String DEFAULT_URL_OVERRIDE_REPLACE_VALUE = "";
    //public static final String DEFAULT_URL_OVERRIDE_REPLACE_VALUE = "192.168.1.188:4000";
    public static final String SHARED_PREFERENCES_URL_OVERRIDE_RELACE_VALUE = "url_override_replace";


    public static final String QUERY_URL = "URL";

    public static final String EXTRA_URL = "URL";
    public static final String EXTRA_TEXTZOOM = "text_zoom";
    public static final String EXTRA_AUTOQUIT = "autoquit";
    public static final String EXTRA_URL_OVERRIDE_SEARCH_VALUE =    "url_override_search";
    public static final String EXTRA_URL_OVERRIDE_REPLACE_VALUE =   "url_override_replace";
    // Intent parameters
    public static final String DEEP_LINK_PREFIX = "/applinks/";

    // Broadcast Receivers Constants
    public static final String MANAGED_CONFIGURATION_RECEIVER_ACTION = "android.app.action.APPLICATION_RESTRICTIONS_CHANGED";
    public static final String SETUP_RECEIVER_ACTION = "android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED";
    public static final String SHORTCUT_RECEIVER_ACTION = "android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED";

    // Shortcut receiver parameters
    public static final String SHORTCUT_URL = "shortcut_url";
    public static final String SHORTCUT_ICON_PATH = "shortcut_icon_path";
    public static final String SHORTCUT_TEXT_ZOOM = "shortcut_text_zoom";
    public static final String SHORTCUT_SHORT_LABEL = "shortcut_short_label";
    public static final String SHORTCUT_LONG_LABEL = "shortcut_long_label";
    public static final String SHORTCUT_URL_OVERRIDE_SEARCH_VALUE = "shortcut_url_override_search";
    public static final String SHORTCUT_URL_OVERRIDE_REPLACE_VALUE = "shortcut_url_override_replace";




}
