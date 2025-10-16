# Immersive Webview

A minimal Android application that displays a webpage in a WebView with full immersive mode support.

## Documentation

For complete documentation, including setup guides, configuration options, and usage examples, see the [**Wiki Documentation**](wiki/Home.md).

## Features

- Displays any webpage in a fullscreen WebView
- Immersive mode for distraction-free browsing
- Configurable default URL and text zoom
- Managed configuration support for enterprise deployment
- Intent-based configuration support
- Dynamic shortcut creation via intents
- URL override/rewriting capabilities
- Handles orientation changes gracefully
- Handles intent URI Schemes
- Can be set as default browser
- Custom link registration support

## Test URI Scheme
- Extract the source code:
https://github.com/ltrudu/ImmersiveWebView.git

## Customization

Developers can customize the app by modifying the constants in `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/Constants.java`:

```java
public class Constants {
    public static final String DEFAULT_URL = "https://www.zebra.com";
    public static final String SHARED_PREFERENCES_URL = "url";
    public static final String SHARED_PREFERENCES_NAME = "simple_webview";
    public static final int DEFAULT_TEXT_ZOOM = 100;
    public static final String SHARED_PREFERENCES_TEXT_ZOOM = "text_zoom";

    public static final String DEFAULT_URL_OVERRIDE_SEARCH_VALUE = "";
    public static final String SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE = "url_override_search";

    public static final String DEFAULT_URL_OVERRIDE_REPLACE_VALUE = "";
    public static final String SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE = "url_override_replace";
}
```

### How Constants are Used

- **DEFAULT_URL**: The webpage loaded when the app starts (default: https://www.zebra.com)
- **DEFAULT_TEXT_ZOOM**: Default text zoom level percentage (default: 100%)
- **DEFAULT_URL_OVERRIDE_SEARCH_VALUE**: Search pattern for URL rewriting (default: empty/disabled)
- **DEFAULT_URL_OVERRIDE_REPLACE_VALUE**: Replacement value for URL rewriting (default: empty/disabled)
- Other constants define SharedPreferences keys for storing user settings

### URL Override Feature

The URL override feature allows you to rewrite URLs before they are loaded. This is particularly useful in environments where:
- DNS resolution is not available
- You need to redirect domain names to specific IP addresses
- Testing requires pointing production URLs to development servers

**How it works**:
1. Set `SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE` to the text pattern you want to find in URLs
2. Set `SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE` to the replacement text
3. When any URL is loaded, if it contains the search pattern, that pattern will be replaced with the replacement value

**Example**:
```java
// Configuration
SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE = "www.example.com"
SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE = "192.168.1.100:8080"

// URL rewriting
Original URL:  https://www.example.com/page.html
Rewritten URL: https://192.168.1.100:8080/page.html

Original URL:  https://api.www.example.com/data
Rewritten URL: https://api.192.168.1.100:8080/data
```

This feature can be configured via:
- Direct code modification (edit Constants.java)
- Managed Configuration (EMM/MDM systems)
- Intent-based setup (broadcast intents)

These values are applied when the WebView is initialized and can be overridden through managed configuration or intent-based setup.

## Quick Start

### Installation

```bash
# Clone the repository
git clone https://github.com/ltrudu/ImmersiveWebView.git
cd ImmersiveWebView

# Build the project
./gradlew.bat build

# Build and install debug APK
./gradlew.bat ImmersiveWebView:assembleDebug
./gradlew.bat ImmersiveWebView:installDebug
```

### Configuration Options

The application supports multiple configuration methods:

1. **Managed Configuration** - Enterprise EMM/MDM deployment
2. **Intent-based Setup** - Dynamic configuration via broadcast intents
3. **Direct Code Customization** - Modify constants in source code

For detailed configuration instructions, see:
- [Managed Configuration Guide](wiki/Managed-Configuration.md)
- [Setup with Intent Guide](wiki/Setup-with-Intent.md)
- [Create Shortcuts Guide](wiki/Create-Shortcut-with-Intent.md)

## Requirements

- Android API 29+ (Android 10)
- Target SDK: 36

## Documentation Index

- [**Home**](wiki/Home.md) - Overview and main documentation hub
- [**Quickstart Guide**](wiki/Quickstart-Guide.md) - Installation and basic setup
- [**Managed Configuration**](wiki/Managed-Configuration.md) - Enterprise configuration
- [**Setup with Intent**](wiki/Setup-with-Intent.md) - Intent-based configuration
- [**Create Shortcut with Intent**](wiki/Create-Shortcut-with-Intent.md) - Dynamic shortcuts
- [**Running the Test Web Server**](wiki/Running-the-Test-WebServer.md) - Docker setup and usage
- [**Testing with Intent Receiver**](wiki/Testing-with-Intent-Receiver.md) - Intent handling and callback testing
