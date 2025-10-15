# Simple Webview

A minimal Android application that displays a webpage in a WebView with full immersive mode support.

## Features

- Displays any webpage in a fullscreen WebView
- Immersive mode for distraction-free browsing
- Configurable default URL and text zoom
- Managed configuration support for enterprise deployment
- Handles orientation changes gracefully
- Handles intent URI Schemes

## Test URI Scheme
- Extract the source code:
https://github.com/ltrudu/SimpleWebView.git

## Customization

Developers can customize the app by modifying the constants in `SimpleWebView/src/main/java/com/zebra/simplewebview/Constants.java`:

```java
public class Constants {
    public static final String DEFAULT_URL = "https://www.google.com";
    public static final String URL_SHARED_PREFERENCES = "url";
    public static final String SHARED_PREFERENCES_NAME = "simple_webview";
    public static final int TEXT_ZOOM_DEFAULT = 100;
    public static final String SHARED_PREFERENCES_TEXT_ZOOM = "text_zoom";
}
```

### How Constants are Used

- **DEFAULT_URL**: The webpage loaded when the app starts (default: Google)
- **TEXT_ZOOM_DEFAULT**: Default text zoom level percentage (default: 100%)
- Other constants define SharedPreferences keys for storing user settings

These values are applied when the WebView is initialized and can be overridden through managed configuration.

## Managed Configuration

The application supports Android's managed configuration feature, allowing IT administrators to remotely configure:

- **url**: Override the default webpage URL
- **text_zoom**: Set the text zoom level (percentage)

Configuration is applied automatically when the app starts, making it suitable for enterprise deployments where consistent settings across devices are required.

## Build

```bash
./gradlew.bat build
```

## Requirements

- Android API 29+ (Android 10)
- Target SDK: 36
