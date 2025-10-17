# Setup with Intent

Immersive WebView can be configured dynamically using Android broadcast intents. This provides an alternative to Managed Configuration and is useful for scripting, automation, or integration with other applications.

## Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Receiver Details](#receiver-details)
- [Configuration Parameters](#configuration-parameters)
  - [url (String)](#url-string)
  - [text_zoom (Integer)](#text_zoom-integer)
  - [url_override_search (String)](#url_override_search-string)
  - [url_override_replace (String)](#url_override_replace-string)
- [ADB Command Examples](#adb-command-examples)
  - [Basic Setup Commands](#basic-setup-commands)
  - [Combined Configuration Commands](#combined-configuration-commands)
- [Real-World Use Cases](#real-world-use-cases)
  - [Use Case 1: Kiosk Mode Setup](#use-case-1-kiosk-mode-setup)
  - [Use Case 2: Digital Signage with Large Text](#use-case-2-digital-signage-with-large-text)
  - [Use Case 3: Private Network with DNS Override](#use-case-3-private-network-with-dns-override)
  - [Use Case 4: Development Environment Switching](#use-case-4-development-environment-switching)
  - [Use Case 5: Batch Device Configuration](#use-case-5-batch-device-configuration)
- [Programmatic Usage (Android App)](#programmatic-usage-android-app)
  - [Java Example](#java-example)
  - [Kotlin Example](#kotlin-example)
- [Verifying Configuration](#verifying-configuration)
  - [Check SharedPreferences](#check-sharedpreferences)
  - [Check App Logs](#check-app-logs)
- [Troubleshooting](#troubleshooting)
  - [Intent Not Received](#intent-not-received)
  - [Configuration Not Persisting](#configuration-not-persisting)
  - [App Doesn't Restart Automatically](#app-doesnt-restart-automatically)
  - [URL Override Not Working](#url-override-not-working)
- [Comparison: Setup Intent vs. Managed Configuration](#comparison-setup-intent-vs-managed-configuration)
- [Best Practices](#best-practices)
- [Related Documentation](#related-documentation)
- [Implementation Reference](#implementation-reference)
- [Support](#support)

## Overview

The `SetupConfigurationReceiver` listens for broadcast intents and updates the app's configuration based on the provided parameters. Unlike temporary intent launches, these settings are **persistent** and saved to SharedPreferences.

When a setup intent is received, the app will:
1. Update SharedPreferences with the provided values
2. Automatically restart MainActivity to apply the new configuration

## Prerequisites

Before using intent-based configuration, the application must be launched at least once. Due to Android security restrictions, broadcast receivers cannot receive intents if the application has never been started or if it has been force-stopped.

### Initial App Launch

To launch the app and immediately close MainActivity (without keeping it running), use the following ADB command:

```bash
adb shell am start -n com.zebra.immersivewebview/.MainActivity --es autoquit true
```

**What this does**:
- Launches MainActivity with the `autoquit` parameter set to `true`
- The activity starts and immediately closes itself
- The app process remains alive in the background
- Broadcast receivers are now active and ready to receive configuration intents

### Why This Is Necessary

Android's security model prevents apps from receiving broadcast intents in the following scenarios:
- **Never launched**: Apps that have never been started cannot receive broadcasts
- **Force-stopped**: Apps that have been force-stopped (via Settings or task manager) are in a "stopped state" and won't receive broadcasts

**Best Practice**: Always launch the app with `autoquit=true` before sending configuration intents. This ensures:
1. The app is registered with the Android system
2. Broadcast receivers are enabled
3. Configuration intents will be received successfully
4. MainActivity doesn't stay open unnecessarily

**Example workflow**:
```bash
# Step 1: Launch app (autoquit)
adb shell am start -n com.zebra.immersivewebview/.MainActivity --es autoquit true

# Step 2: Send configuration intent
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://www.example.com" --ei text_zoom 120

# Step 3: Launch with configured settings
adb shell am start -n com.zebra.immersivewebview/.MainActivity
```

## Receiver Details

**Class**: `SetupConfigurationReceiver`

**File**: `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/SetupConfigurationReceiver.java`

**Action**: `android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED`

**Package**: `com.zebra.immersivewebview`

**Component**: `com.zebra.immersivewebview/.SetupConfigurationReceiver`

## Configuration Parameters

All parameters are optional. Only include the parameters you want to update.

### url (String)

**Extra Key**: `url` (from `Constants.SHARED_PREFERENCES_URL`)

**Type**: String

**Description**: The URL to load when the app starts

**Default**: `https://www.zebra.com`

**Example**:
```bash
--es url "https://www.example.com"
```

---

### text_zoom (Integer)

**Extra Key**: `text_zoom` (from `Constants.SHARED_PREFERENCES_TEXT_ZOOM`)

**Type**: Integer

**Description**: Text zoom percentage for the WebView

**Default**: `100`

**Example**:
```bash
--ei text_zoom 150
```

---

### url_override_search (String)

**Extra Key**: `url_override_search` (from `Constants.SHARED_PREFERENCES_URL_OVERRIDE_SEARCH_VALUE`)

**Type**: String

**Description**: Search pattern to find in URLs for replacement

**Default**: Empty string (disabled)

**Example**:
```bash
--es url_override_search "www.example.com"
```

---

### url_override_replace (String)

**Extra Key**: `url_override_replace` (from `Constants.SHARED_PREFERENCES_URL_OVERRIDE_REPLACE_VALUE`)

**Type**: String

**Description**: Replacement string when search pattern is found

**Default**: Empty string (disabled)

**Example**:
```bash
--es url_override_replace "192.168.1.100:8080"
```

---

## ADB Command Examples

### Basic Setup Commands

#### Set URL Only

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://www.google.com"
```

#### Set Text Zoom Only

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --ei text_zoom 125
```

#### Set URL Override (Search & Replace)

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url_override_search "myapp.local" --es url_override_replace "192.168.1.50:8080"
```

### Combined Configuration Commands

#### Configure URL and Text Zoom

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://dashboard.company.com" --ei text_zoom 110
```

#### Complete Configuration with URL Override

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://webapp.local" --ei text_zoom 100 --es url_override_search "webapp.local" --es url_override_replace "192.168.1.100:3000"
```

#### Configure for Local Testing (Emulator)

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://10.0.2.2:4000" --ei text_zoom 100
```

#### Configure for Local Testing (Physical Device)

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://192.168.1.100:4000" --ei text_zoom 100
```

## Real-World Use Cases

### Use Case 1: Kiosk Mode Setup

**Scenario**: Configure a device for kiosk display with a specific dashboard.

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://kiosk.company.com/dashboard" --ei text_zoom 100
```

---

### Use Case 2: Digital Signage with Large Text

**Scenario**: Setup digital signage that needs larger text for viewing from a distance.

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://signage.company.com" --ei text_zoom 175
```

---

### Use Case 3: Private Network with DNS Override

**Scenario**: Access an internal web application using a domain name that resolves to a specific IP.

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://internal.webapp.local" --es url_override_search "internal.webapp.local" --es url_override_replace "10.0.1.50:8080"
```

---

### Use Case 4: Development Environment Switching

**Scenario**: Quickly switch between development, staging, and production environments.

**Development**:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://dev.example.com" --es url_override_search "dev.example.com" --es url_override_replace "localhost:3000"
```

**Staging**:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://staging.example.com" --ei text_zoom 100
```

**Production**:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "https://www.example.com" --ei text_zoom 100
```

---

### Use Case 5: Batch Device Configuration

**Scenario**: Configure multiple devices with a script.

Create a script file `configure-devices.sh`:

```bash
#!/bin/bash

# Configuration variables
TARGET_URL="https://company-app.local"
TEXT_ZOOM=120
SEARCH_PATTERN="company-app.local"
REPLACE_IP="192.168.10.50:8080"

# Get list of connected devices
devices=$(adb devices | grep -v "List" | grep "device$" | awk '{print $1}')

# Configure each device
for device in $devices; do
    echo "Configuring device: $device"
    adb -s $device shell am broadcast \
        -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED \
        --es url "$TARGET_URL" \
        --ei text_zoom $TEXT_ZOOM \
        --es url_override_search "$SEARCH_PATTERN" \
        --es url_override_replace "$REPLACE_IP"
    echo "Done configuring $device"
done

echo "All devices configured!"
```

Run the script:
```bash
chmod +x configure-devices.sh
./configure-devices.sh
```

---

## Programmatic Usage (Android App)

If you're building another Android application that needs to configure Immersive WebView, you can send intents programmatically:

### Java Example

```java
Intent intent = new Intent();
intent.setAction("android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED");
intent.setComponent(new ComponentName(
    "com.zebra.immersivewebview",
    "com.zebra.immersivewebview.SetupConfigurationReceiver"
));
intent.putExtra("url", "https://www.example.com");
intent.putExtra("text_zoom", 120);
intent.putExtra("url_override_search", "example.com");
intent.putExtra("url_override_replace", "192.168.1.100");
context.sendBroadcast(intent);
```

### Kotlin Example

```kotlin
val intent = Intent().apply {
    action = "android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED"
    component = ComponentName(
        "com.zebra.immersivewebview",
        "com.zebra.immersivewebview.SetupConfigurationReceiver"
    )
    putExtra("url", "https://www.example.com")
    putExtra("text_zoom", 120)
    putExtra("url_override_search", "example.com")
    putExtra("url_override_replace", "192.168.1.100")
}
context.sendBroadcast(intent)
```

---

## Verifying Configuration

After sending a configuration intent, you can verify the settings were applied:

### Check SharedPreferences

```bash
adb shell "run-as com.zebra.immersivewebview cat /data/data/com.zebra.immersivewebview/shared_prefs/simple_webview.xml"
```

Expected output:
```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="url">https://www.example.com</string>
    <int name="text_zoom" value="120" />
    <string name="url_override_search">example.com</string>
    <string name="url_override_replace">192.168.1.100</string>
</map>
```

### Check App Logs

```bash
adb logcat | grep ImmersiveWV
```

Look for log messages indicating the configuration was received and applied.

---

## Troubleshooting

### Intent Not Received

**Issue**: Broadcast intent doesn't trigger configuration update.

**Solutions**:
- Verify the app is installed: `adb shell pm list packages | grep immersivewebview`
- Check the action name is exactly: `android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED`
- Ensure component name is correct: `com.zebra.immersivewebview/.SetupConfigurationReceiver`
- Try adding the `-f 0x01000000` flag to include stopped apps:
  ```bash
  adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED -f 0x01000000 --es url "https://www.example.com"
  ```

### Configuration Not Persisting

**Issue**: Settings revert after app restart.

**Solutions**:
- Verify SharedPreferences were updated (see Verifying Configuration above)
- Check file permissions on the device
- Ensure the app has storage permissions

### App Doesn't Restart Automatically

**Issue**: Configuration changes but app doesn't restart to apply them.

**Explanation**: The receiver calls `restartMainActivity()` automatically. If it doesn't work:
- Manually restart the app after configuration
- Check logs for errors: `adb logcat | grep ImmersiveWV`
- Verify MainActivity is not locked by another process

### URL Override Not Working

**Issue**: URL rewriting doesn't occur as expected.

**Solutions**:
- Both `url_override_search` and `url_override_replace` must be set
- Search pattern is case-sensitive and must match exactly
- Test with a simple pattern first
- Check that the URL being loaded actually contains the search pattern

---

## Comparison: Setup Intent vs. Managed Configuration

| Feature | Setup Intent | Managed Configuration |
|---------|--------------|----------------------|
| **Configuration Method** | Broadcast Intent | EMM/MDM System |
| **Requires EMM** | No | Yes |
| **Remote Configuration** | No (requires ADB/app) | Yes |
| **Best For** | Development, Testing, Automation | Enterprise Deployment |
| **Persistence** | Yes | Yes |
| **Ease of Use** | Moderate (requires ADB knowledge) | Easy (GUI-based) |
| **Scalability** | Manual or scripted | Automatic mass deployment |

---

## Best Practices

1. **Test Locally First**: Always test your configuration on a single device before batch deployment
2. **Use Scripts for Multiple Devices**: Automate configuration for consistency
3. **Validate Parameters**: Ensure URLs are accessible and zoom values are reasonable
4. **Document Your Setup**: Keep records of configuration commands used
5. **Version Control Scripts**: Store configuration scripts in version control
6. **Handle Errors**: In scripts, check for command success and log results

---

## Related Documentation

- [Managed Configuration](Managed-Configuration.md) - Enterprise configuration via EMM/MDM
- [Create Shortcut with Intent](Create-Shortcut-with-Intent.md) - Creating shortcuts with custom settings
- [Quickstart Guide](Quickstart-Guide.md) - Installation and basic setup

---

## Implementation Reference

The `SetupConfigurationReceiver` implementation can be found at:

**File**: `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/SetupConfigurationReceiver.java:28-63`

Key methods:
- `onReceive()` - Entry point for broadcast intents
- `updateSharedPreferences()` - Saves configuration to SharedPreferences
- `restartMainActivity()` - Restarts the app to apply changes

---

## Support

For issues or questions about intent-based configuration, visit the [GitHub repository](https://github.com/ltrudu/ImmersiveWebView).
