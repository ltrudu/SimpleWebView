# Managed Configuration

Immersive WebView supports Android's Managed Configuration (also known as App Restrictions or App Configuration) feature, which allows enterprise administrators to remotely configure the application through EMM/MDM systems.

## Table of Contents

- [Overview](#overview)
- [Configuration Parameters](#configuration-parameters)
  - [url (String)](#url-string)
  - [text_zoom (Integer)](#text_zoom-integer)
  - [url_override_search (String)](#url_override_search-string)
  - [url_override_replace (String)](#url_override_replace-string)
- [Configuration Example Scenarios](#configuration-example-scenarios)
  - [Scenario 1: Basic Kiosk Setup](#scenario-1-basic-kiosk-setup)
  - [Scenario 2: Digital Signage with Large Text](#scenario-2-digital-signage-with-large-text)
  - [Scenario 3: Local Network with DNS Override](#scenario-3-local-network-with-dns-override)
  - [Scenario 4: Development/Testing Environment](#scenario-4-developmenttesting-environment)
- [EMM/MDM Configuration](#emmmdm-configuration)
  - [Step 1: Add the App to Your EMM Console](#step-1-add-the-app-to-your-emm-console)
  - [Step 2: Define Configuration Schema](#step-2-define-configuration-schema)
  - [Step 3: Assign Configuration to Devices](#step-3-assign-configuration-to-devices)
  - [Step 4: Verify Configuration](#step-4-verify-configuration)
- [Testing Managed Configuration](#testing-managed-configuration)
  - [Set Restrictions via ADB](#set-restrictions-via-adb)
- [Implementation Details](#implementation-details)
  - [Receiver Class](#receiver-class)
  - [Constants](#constants)
- [Troubleshooting](#troubleshooting)
  - [Configuration Not Applied](#configuration-not-applied)
  - [URL Override Not Working](#url-override-not-working)
  - [App Restarting Unexpectedly](#app-restarting-unexpectedly)
- [Best Practices](#best-practices)
- [Related Documentation](#related-documentation)
- [Support](#support)

## Overview

Managed Configuration enables IT administrators to:
- Deploy the app with pre-configured settings
- Update configuration remotely without user interaction
- Ensure consistent settings across multiple devices
- Lock down specific URLs or behaviors

When managed configuration changes are received, the app automatically:
1. Updates the stored preferences
2. Restarts the MainActivity to apply the new settings

## Configuration Parameters

The following parameters can be configured through your EMM/MDM system:

### url (String)

**Description**: The URL that will be loaded when the application starts.

**Key**: `url` (matches `Constants.SHARED_PREFERENCES_URL`)

**Type**: String

**Default**: `https://www.zebra.com`

**Example Values**:
- `https://www.example.com`
- `http://192.168.1.100:8080`
- `http://10.0.2.2:4000` (for emulator testing)

**Usage**: Set this to the webpage you want displayed in the immersive webview. This can be any valid HTTP or HTTPS URL.

---

### text_zoom (Integer)

**Description**: The text zoom percentage for the WebView.

**Key**: `text_zoom` (matches `Constants.SHARED_PREFERENCES_TEXT_ZOOM`)

**Type**: Integer

**Default**: `100`

**Example Values**:
- `50` - Very small text (50% of normal size)
- `100` - Normal text size (default)
- `150` - Large text (150% of normal size)
- `200` - Very large text (200% of normal size)

**Usage**: Adjust text size for readability on different screen sizes or viewing distances. Particularly useful for kiosk displays or accessibility requirements.

---

### url_override_search (String)

**Description**: A search string to find in URLs before they are loaded. Used in conjunction with `url_override_replace`.

**Key**: `url_override_search` (matches `Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE`)

**Type**: String

**Default**: Empty string (disabled)

**Example Values**:
- `www.example.com`
- `api.production.com`
- `mydomain.local`

**Usage**: This feature is useful when you need to replace domain names in URLs with IP addresses, particularly in environments where DNS resolution is not available or where you need to redirect requests to a specific server.

---

### url_override_replace (String)

**Description**: The replacement string to use when `url_override_search` is found in a URL.

**Key**: `url_override_replace` (matches `Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE`)

**Type**: String

**Default**: Empty string (disabled)

**Example Values**:
- `192.168.1.100:8080`
- `10.0.2.2:4000`
- `172.16.1.50`

**Usage**: When combined with `url_override_search`, this enables URL rewriting. For example:
- Search: `www.immersivewebview.com`
- Replace: `192.168.1.188:4000`
- Result: All URLs containing `www.immersivewebview.com` will be modified to use `192.168.1.188:4000` instead

---

## Configuration Example Scenarios

### Scenario 1: Basic Kiosk Setup

**Objective**: Display a specific company dashboard on all devices.

**Configuration**:
```json
{
  "url": "https://dashboard.company.com",
  "text_zoom": 100
}
```

---

### Scenario 2: Digital Signage with Large Text

**Objective**: Display content with larger text for viewing from a distance.

**Configuration**:
```json
{
  "url": "https://signage.company.com",
  "text_zoom": 150
}
```

---

### Scenario 3: Local Network with DNS Override

**Objective**: Access a web application using a domain name that needs to be resolved to a local IP address.

**Configuration**:
```json
{
  "url": "http://webapp.local",
  "text_zoom": 100,
  "url_override_search": "webapp.local",
  "url_override_replace": "192.168.1.50:8080"
}
```

**Result**: The app will load `http://192.168.1.50:8080` instead, and any links within the page containing `webapp.local` will also be rewritten.

---

### Scenario 4: Development/Testing Environment

**Objective**: Point all production URLs to a test server without modifying web content.

**Configuration**:
```json
{
  "url": "https://www.production-site.com",
  "text_zoom": 100,
  "url_override_search": "www.production-site.com",
  "url_override_replace": "test-server.local:3000"
}
```

**Result**: All URLs will be rewritten from production to test server automatically.

---

## EMM/MDM Configuration

### Step 1: Add the App to Your EMM Console

1. Upload the APK to your EMM/MDM system (e.g., VMware Workspace ONE, Microsoft Intune, Google EMM)
2. Create a new app configuration profile

### Step 2: Define Configuration Schema

Most EMM systems support importing an app configuration schema. Here's the schema for Immersive WebView:

```xml
<managedAppConfiguration>
  <bundleArray>
    <bundle>
      <string name="url">
        <title>Default URL</title>
        <description>The URL to display when the app starts</description>
        <defaultValue>https://www.zebra.com</defaultValue>
      </string>

      <integer name="text_zoom">
        <title>Text Zoom Level</title>
        <description>Text zoom percentage</description>
        <defaultValue>100</defaultValue>
      </integer>

      <string name="url_override_search">
        <title>URL Override Search String</title>
        <description>String to search for in URLs for replacement</description>
        <defaultValue></defaultValue>
      </string>

      <string name="url_override_replace">
        <title>URL Override Replace String</title>
        <description>Replacement string when search string is found</description>
        <defaultValue></defaultValue>
      </string>
    </bundle>
  </bundleArray>
</managedAppConfiguration>
```

### Step 3: Assign Configuration to Devices

1. Create a configuration profile with your desired values
2. Assign the profile to device groups or users
3. Deploy the app with the configuration

### Step 4: Verify Configuration

After deployment:
1. The app will receive the configuration automatically
2. The `ManagedConfigurationReceiver` will process the settings
3. The app will restart with the new configuration applied

## Testing Managed Configuration

You can test managed configuration without an EMM system using ADB:

### Set Restrictions via ADB

```bash
# Set URL
adb shell am broadcast -a android.app.action.APPLICATION_RESTRICTIONS_CHANGED -n com.zebra.immersivewebview/.ManagedConfigurationReceiver --es url "https://www.example.com"

# Set text zoom
adb shell am broadcast -a android.app.action.APPLICATION_RESTRICTIONS_CHANGED -n com.zebra.immersivewebview/.ManagedConfigurationReceiver --ei text_zoom 150

# Set URL override
adb shell am broadcast -a android.app.action.APPLICATION_RESTRICTIONS_CHANGED -n com.zebra.immersivewebview/.ManagedConfigurationReceiver --es url_override_search "example.com" --es url_override_replace "192.168.1.100"

# Set all parameters at once
adb shell am broadcast -a android.app.action.APPLICATION_RESTRICTIONS_CHANGED -n com.zebra.immersivewebview/.ManagedConfigurationReceiver --es url "http://webapp.local" --ei text_zoom 120 --es url_override_search "webapp.local" --es url_override_replace "192.168.1.50:8080"
```

## Implementation Details

### Receiver Class

The managed configuration is handled by `ManagedConfigurationReceiver.java`:

**File**: `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/ManagedConfigurationReceiver.java`

**Action**: `android.app.action.APPLICATION_RESTRICTIONS_CHANGED`

**Behavior**:
1. Receives configuration from Android's `RestrictionsManager`
2. Validates and stores values in SharedPreferences
3. Automatically restarts MainActivity to apply changes

### Constants

Configuration keys are defined in `Constants.java`:

```java
public static final String SHARED_PREFERENCES_URL = "url";
public static final String SHARED_PREFERENCES_TEXT_ZOOM = "text_zoom";
public static final String SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE = "url_override_search";
public static final String SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE = "url_override_replace";
```

## Troubleshooting

### Configuration Not Applied

**Issue**: Changes made in EMM console don't appear in the app.

**Solutions**:
- Verify the app is installed and running on the device
- Check that the device is properly enrolled in the EMM system
- Confirm the configuration profile is assigned to the device
- Force a sync from the EMM agent on the device
- Check device logs: `adb logcat | grep ImmersiveWV`

### URL Override Not Working

**Issue**: URLs are not being rewritten as expected.

**Solutions**:
- Verify both `url_override_search` and `url_override_replace` are set
- Check that the search string exactly matches the URL pattern
- Remember that URL matching is case-sensitive
- Test with a simple example first

### App Restarting Unexpectedly

**Issue**: App restarts when configuration changes.

**Explanation**: This is expected behavior. When managed configuration changes, the app automatically restarts to apply the new settings immediately.

## Best Practices

1. **Test First**: Always test your configuration on a few devices before mass deployment
2. **Document Settings**: Keep a record of configuration values for different deployment groups
3. **Use URL Override Sparingly**: Only use URL override when necessary, as it can complicate troubleshooting
4. **Set Reasonable Zoom**: Text zoom values between 100-150 work well for most scenarios
5. **Validate URLs**: Ensure URLs are accessible from your device network before deploying

## Related Documentation

- [Setup with Intent](Setup-with-Intent.md) - Alternative configuration method using broadcast intents
- [Quickstart Guide](Quickstart-Guide.md) - Installation and basic setup
- [Create Shortcut with Intent](Create-Shortcut-with-Intent.md) - Creating shortcuts with custom configurations

## Support

For EMM-specific configuration issues, consult your EMM provider's documentation. For app-related issues, visit the [GitHub repository](https://github.com/ltrudu/ImmersiveWebView).
