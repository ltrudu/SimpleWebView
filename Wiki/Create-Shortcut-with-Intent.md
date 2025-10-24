# Create Shortcut with Intent

Immersive WebView includes a powerful feature that allows you to dynamically create home screen shortcuts via broadcast intents. Each shortcut can have its own URL, text zoom, URL override settings, labels, and custom icon.

## Table of Contents

- [Create Shortcut with Intent](#create-shortcut-with-intent)
  - [Table of Contents](#table-of-contents)
  - [Overview](#overview)
  - [Receiver Details](#receiver-details)
  - [Shortcut Parameters](#shortcut-parameters)
    - [shortcut\_url (String)](#shortcut_url-string)
    - [shortcut\_short\_label (String)](#shortcut_short_label-string)
    - [shortcut\_long\_label (String)](#shortcut_long_label-string)
    - [shortcut\_icon\_path (String)](#shortcut_icon_path-string)
    - [shortcut\_text\_zoom (Integer)](#shortcut_text_zoom-integer)
    - [shortcut\_url\_override\_search (String)](#shortcut_url_override_search-string)
    - [shortcut\_url\_override\_replace (String)](#shortcut_url_override_replace-string)
  - [ADB Command Examples](#adb-command-examples)
    - [Basic Shortcut Creation](#basic-shortcut-creation)
      - [Simple Shortcut (URL + Label)](#simple-shortcut-url--label)
      - [Shortcut with Long Label](#shortcut-with-long-label)
      - [Shortcut with Custom Text Zoom](#shortcut-with-custom-text-zoom)
    - [Shortcut with Custom Icon](#shortcut-with-custom-icon)
    - [Shortcut with URL Override](#shortcut-with-url-override)
    - [Complete Shortcut with All Options](#complete-shortcut-with-all-options)
  - [Real-World Use Cases](#real-world-use-cases)
    - [Use Case 1: Multiple Department Dashboards](#use-case-1-multiple-department-dashboards)
    - [Use Case 2: Warehouse Application with Large Text](#use-case-2-warehouse-application-with-large-text)
    - [Use Case 3: Development vs. Production Environments](#use-case-3-development-vs-production-environments)
    - [Use Case 4: Kiosk with Multiple Applications](#use-case-4-kiosk-with-multiple-applications)
    - [Use Case 5: Batch Shortcut Deployment](#use-case-5-batch-shortcut-deployment)
  - [Programmatic Usage (Android App)](#programmatic-usage-android-app)
    - [Java Example](#java-example)
    - [Kotlin Example](#kotlin-example)
  - [Custom Icons Guidelines](#custom-icons-guidelines)
    - [Icon Specifications](#icon-specifications)
    - [Recommended Icon Locations](#recommended-icon-locations)
    - [Preparing Icons](#preparing-icons)
    - [Icon Design Tips](#icon-design-tips)
  - [Shortcut Management](#shortcut-management)
    - [Viewing Created Shortcuts](#viewing-created-shortcuts)
    - [Removing Shortcuts](#removing-shortcuts)
    - [Updating Shortcuts](#updating-shortcuts)
  - [Troubleshooting](#troubleshooting)
    - [Shortcut Not Created](#shortcut-not-created)
    - [Custom Icon Not Showing](#custom-icon-not-showing)
    - [Shortcut Opens Wrong URL](#shortcut-opens-wrong-url)
    - [Multiple Duplicate Shortcuts](#multiple-duplicate-shortcuts)
  - [Best Practices](#best-practices)
  - [Implementation Reference](#implementation-reference)
  - [Related Documentation](#related-documentation)
  - [Support](#support)

## Overview

The `ShortcutCreatorReceiver` listens for broadcast intents and creates home screen shortcuts with custom configurations. This is useful for:
- Creating quick-access links to different web applications
- Providing users with pre-configured shortcuts to internal tools
- Automating deployment of shortcuts across multiple devices
- Creating branded shortcuts with custom icons

Each shortcut launches Immersive WebView with its own specific configuration, allowing multiple shortcuts with different settings to coexist on the same device.

## Receiver Details

**Class**: `ShortcutCreatorReceiver`

**File**: `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/ShortcutCreatorReceiver.java`

**Action**: `android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED`

**Package**: `com.zebra.immersivewebview`

**Component**: `com.zebra.immersivewebview/.ShortcutCreatorReceiver`

## Shortcut Parameters

All parameters are optional, but you should provide at least `shortcut_url` and `shortcut_short_label` for a meaningful shortcut.

### shortcut_url (String)

**Extra Key**: `shortcut_url` (from `Constants.SHORTCUT_URL`)

**Type**: String

**Description**: The URL that will be loaded when the shortcut is launched

**Required**: Recommended (shortcut won't be useful without it)

**Example**:
```bash
--es shortcut_url "https://dashboard.company.com"
```

---

### shortcut_short_label (String)

**Extra Key**: `shortcut_short_label` (from `Constants.SHORTCUT_SHORT_LABEL`)

**Type**: String

**Description**: Short name displayed under the shortcut icon (typically 10-15 characters)

**Required**: Recommended

**Example**:
```bash
--es shortcut_short_label "Dashboard"
```

---

### shortcut_long_label (String)

**Extra Key**: `shortcut_long_label` (from `Constants.SHORTCUT_LONG_LABEL`)

**Type**: String

**Description**: Full name displayed in long-press menu or app drawer

**Required**: Optional (defaults to short_label if not provided)

**Example**:
```bash
--es shortcut_long_label "Company Dashboard"
```

---

### shortcut_icon_path (String)

**Extra Key**: `shortcut_icon_path` (from `Constants.SHORTCUT_ICON_PATH`)

**Type**: String

**Description**: Absolute file path to a custom icon image (PNG, JPG supported)

**Required**: Optional (uses default app icon if not provided)

**Example**:
```bash
--es shortcut_icon_path "/sdcard/Download/dashboard_icon.png"
```

**Note**: The icon file must be accessible to the app. Place icons in public directories like `/sdcard/Download/` or use `adb push` to transfer them.

---

### shortcut_text_zoom (Integer)

**Extra Key**: `shortcut_text_zoom` (from `Constants.SHORTCUT_TEXT_ZOOM`)

**Type**: Integer

**Description**: Text zoom percentage for this specific shortcut

**Default**: `100`

**Valid Range**: 50 - 200

**Example**:
```bash
--ei shortcut_text_zoom 125
```

---

### shortcut_url_override_search (String)

**Extra Key**: `shortcut_url_override_search` (from `Constants.SHORTCUT_URL_OVERRIDE_SEARCH_VALUE`)

**Type**: String

**Description**: Search pattern to find in URLs for replacement

**Default**: Empty string (disabled)

**Example**:
```bash
--es shortcut_url_override_search "webapp.local"
```

---

**Example for ShortCutCreationService**:
```bash
adb shell am broadcast -a android.app.action.SHORTCUT_CREATOR_SERVICE_CREATE --es shortcut_uuid_prefix IWPrefix --es shortcut_component_package com.zebra.immersivewebview --es shortcut_component_activity com.zebra.immersivewebview.MainActivity --es shortcut_short_label "Google" --es shortcut_url "https://www.google.com" --ei shortcut_text_zoom 150
```

### shortcut_url_override_replace (String)

**Extra Key**: `shortcut_url_override_replace` (from `Constants.SHORTCUT_URL_OVERRIDE_REPLACE_VALUE`)

**Type**: String

**Description**: Replacement string when search pattern is found

**Default**: Empty string (disabled)

**Example**:
```bash
--es shortcut_url_override_replace "192.168.1.50:8080"
```

---

## ADB Command Examples

### Basic Shortcut Creation

#### Simple Shortcut (URL + Label)

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://www.google.com" --es shortcut_short_label "Google"
```

#### Shortcut with Long Label

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://dashboard.company.com" --es shortcut_short_label "Dashboard" --es shortcut_long_label "Company Dashboard"
```

#### Shortcut with Custom Text Zoom

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://intranet.company.com" --es shortcut_short_label "Intranet" --ei shortcut_text_zoom 150
```

### Shortcut with Custom Icon

First, push the icon to the device:
```bash
adb push my_icon.png /sdcard/Download/my_icon.png
```

Then create the shortcut:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://app.company.com" --es shortcut_short_label "Company App" --es shortcut_icon_path "/sdcard/Download/my_icon.png"
```

### Shortcut with URL Override

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "http://webapp.local" --es shortcut_short_label "WebApp" --es shortcut_url_override_search "webapp.local" --es shortcut_url_override_replace "192.168.1.100:8080"
```

### Complete Shortcut with All Options

```bash
adb push custom_icon.png /sdcard/Download/custom_icon.png

adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "http://internal.app.local" --es shortcut_short_label "Internal" --es shortcut_long_label "Internal Application" --es shortcut_icon_path "/sdcard/Download/custom_icon.png" --ei shortcut_text_zoom 120 --es shortcut_url_override_search "internal.app.local" --es shortcut_url_override_replace "10.0.1.50:3000"
```

---

## Real-World Use Cases

### Use Case 1: Multiple Department Dashboards

**Scenario**: Create shortcuts for different department dashboards on shared devices.

```bash
# HR Dashboard
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://hr.company.com" --es shortcut_short_label "HR" --es shortcut_long_label "HR Dashboard"

# Finance Dashboard
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://finance.company.com" --es shortcut_short_label "Finance" --es shortcut_long_label "Finance Dashboard"

# IT Dashboard
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://it.company.com" --es shortcut_short_label "IT" --es shortcut_long_label "IT Dashboard"
```

---

### Use Case 2: Warehouse Application with Large Text

**Scenario**: Create shortcuts for warehouse workers who need larger text for readability.

```bash
adb push warehouse_icon.png /sdcard/Download/warehouse_icon.png

adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://warehouse.company.com" --es shortcut_short_label "Warehouse" --es shortcut_long_label "Warehouse Management" --es shortcut_icon_path "/sdcard/Download/warehouse_icon.png" --ei shortcut_text_zoom 175
```

---

### Use Case 3: Development vs. Production Environments

**Scenario**: Create separate shortcuts for development and production environments.

```bash
# Development Shortcut (with URL override to localhost)
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "http://app.company.local" --es shortcut_short_label "Dev App" --es shortcut_long_label "Development Application" --es shortcut_url_override_search "app.company.local" --es shortcut_url_override_replace "localhost:3000"

# Production Shortcut
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://app.company.com" --es shortcut_short_label "Prod App" --es shortcut_long_label "Production Application"
```

---

### Use Case 4: Kiosk with Multiple Applications

**Scenario**: Setup a kiosk device with shortcuts to multiple web-based applications.

```bash
# Push all icons first
adb push app1_icon.png /sdcard/Download/app1_icon.png
adb push app2_icon.png /sdcard/Download/app2_icon.png
adb push app3_icon.png /sdcard/Download/app3_icon.png

# Create Application 1 Shortcut
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://app1.kiosk.com" --es shortcut_short_label "App 1" --es shortcut_icon_path "/sdcard/Download/app1_icon.png"

# Create Application 2 Shortcut
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://app2.kiosk.com" --es shortcut_short_label "App 2" --es shortcut_icon_path "/sdcard/Download/app2_icon.png"

# Create Application 3 Shortcut
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED --es shortcut_url "https://app3.kiosk.com" --es shortcut_short_label "App 3" --es shortcut_icon_path "/sdcard/Download/app3_icon.png"
```

---

### Use Case 5: Batch Shortcut Deployment

**Scenario**: Deploy multiple shortcuts across many devices using a script.

Create a script file `deploy-shortcuts.sh`:

```bash
#!/bin/bash

# Define shortcuts
declare -A SHORTCUTS

SHORTCUTS[1_URL]="https://dashboard.company.com"
SHORTCUTS[1_SHORT]="Dashboard"
SHORTCUTS[1_LONG]="Company Dashboard"
SHORTCUTS[1_ICON]="dashboard.png"

SHORTCUTS[2_URL]="https://inventory.company.com"
SHORTCUTS[2_SHORT]="Inventory"
SHORTCUTS[2_LONG]="Inventory Management"
SHORTCUTS[2_ICON]="inventory.png"

SHORTCUTS[3_URL]="https://reports.company.com"
SHORTCUTS[3_SHORT]="Reports"
SHORTCUTS[3_LONG]="Reporting System"
SHORTCUTS[3_ICON]="reports.png"

# Get list of connected devices
devices=$(adb devices | grep -v "List" | grep "device$" | awk '{print $1}')

# Deploy to each device
for device in $devices; do
    echo "Deploying shortcuts to device: $device"

    # Push icons
    adb -s $device push dashboard.png /sdcard/Download/
    adb -s $device push inventory.png /sdcard/Download/
    adb -s $device push reports.png /sdcard/Download/

    # Create shortcut 1
    adb -s $device shell am broadcast \
        -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED \
        --es shortcut_url "${SHORTCUTS[1_URL]}" \
        --es shortcut_short_label "${SHORTCUTS[1_SHORT]}" \
        --es shortcut_long_label "${SHORTCUTS[1_LONG]}" \
        --es shortcut_icon_path "/sdcard/Download/${SHORTCUTS[1_ICON]}"

    # Create shortcut 2
    adb -s $device shell am broadcast \
        -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED \
        --es shortcut_url "${SHORTCUTS[2_URL]}" \
        --es shortcut_short_label "${SHORTCUTS[2_SHORT]}" \
        --es shortcut_long_label "${SHORTCUTS[2_LONG]}" \
        --es shortcut_icon_path "/sdcard/Download/${SHORTCUTS[2_ICON]}"

    # Create shortcut 3
    adb -s $device shell am broadcast \
        -a android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED \
        --es shortcut_url "${SHORTCUTS[3_URL]}" \
        --es shortcut_short_label "${SHORTCUTS[3_SHORT]}" \
        --es shortcut_long_label "${SHORTCUTS[3_LONG]}" \
        --es shortcut_icon_path "/sdcard/Download/${SHORTCUTS[3_ICON]}"

    echo "Done deploying to $device"
done

echo "All shortcuts deployed!"
```

Run the script:
```bash
chmod +x deploy-shortcuts.sh
./deploy-shortcuts.sh
```

---

## Programmatic Usage (Android App)

If you're building another Android application that needs to create shortcuts for Immersive WebView:

### Java Example

```java
Intent intent = new Intent();
intent.setAction("android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED");
intent.putExtra("shortcut_url", "https://www.example.com");
intent.putExtra("shortcut_short_label", "Example");
intent.putExtra("shortcut_long_label", "Example Website");
intent.putExtra("shortcut_icon_path", "/sdcard/Download/example_icon.png");
intent.putExtra("shortcut_text_zoom", 120);
intent.putExtra("shortcut_url_override_search", "example.com");
intent.putExtra("shortcut_url_override_replace", "192.168.1.100");
context.sendBroadcast(intent);
```

### Kotlin Example

```kotlin
val intent = Intent().apply {
    action = "android.app.action.IMMERSIVEWEBVIEW_SHORTCUT_CREATOR_CALLED"
    putExtra("shortcut_url", "https://www.example.com")
    putExtra("shortcut_short_label", "Example")
    putExtra("shortcut_long_label", "Example Website")
    putExtra("shortcut_icon_path", "/sdcard/Download/example_icon.png")
    putExtra("shortcut_text_zoom", 120)
    putExtra("shortcut_url_override_search", "example.com")
    putExtra("shortcut_url_override_replace", "192.168.1.100")
}
context.sendBroadcast(intent)
```

---

## Custom Icons Guidelines

### Icon Specifications

- **Format**: PNG or JPG (PNG recommended for transparency)
- **Size**: 192x192 pixels or larger (will be scaled down)
- **Aspect Ratio**: Square (1:1)
- **Background**: Can be transparent or solid
- **File Location**: Must be in a publicly accessible directory

### Recommended Icon Locations

1. `/sdcard/Download/` - Accessible to all apps
2. `/sdcard/Pictures/` - For image files
3. `/sdcard/Documents/` - For organized storage

### Preparing Icons

**From a computer**:
```bash
adb push my_icon.png /sdcard/Download/my_icon.png
```

**Verify the icon exists**:
```bash
adb shell ls -l /sdcard/Download/my_icon.png
```

### Icon Design Tips

- Use clear, recognizable symbols
- Avoid excessive detail (icons are small)
- Ensure good contrast
- Test on actual device screens
- Consider using adaptive icons for Android 8+

---

## Shortcut Management

### Viewing Created Shortcuts

Shortcuts appear on the device's home screen. They can be:
- Long-pressed to view details
- Dragged to different positions
- Removed by dragging to "Remove" area
- Accessed from the app drawer (on some launchers)

### Removing Shortcuts

Shortcuts can be removed manually by the user:
1. Long-press the shortcut
2. Drag to "Remove" or "Uninstall" area
3. Release to remove

**Note**: There's no programmatic way to remove shortcuts created this way. Users must remove them manually.

### Updating Shortcuts

To update a shortcut, simply create a new one with the same or different parameters. Each shortcut gets a unique ID (UUID-based), so you'll end up with multiple shortcuts if you run the command multiple times.

---

## Troubleshooting

### Shortcut Not Created

**Issue**: Intent sent but no shortcut appears on home screen.

**Solutions**:
- Verify the app is installed: `adb shell pm list packages | grep immersivewebview`
- Check Android version supports dynamic shortcuts (API 25+)
- Some launchers may require user approval - check notification area
- Try with minimal parameters first (just shortcut_url and shortcut_short_label)
- Check logs: `adb logcat | grep ImmersiveWV`

### Custom Icon Not Showing

**Issue**: Shortcut created but uses default icon.

**Solutions**:
- Verify icon file exists: `adb shell ls -l /sdcard/Download/icon.png`
- Check file path is absolute (starts with `/`)
- Ensure file permissions allow reading: `adb shell chmod 644 /sdcard/Download/icon.png`
- Verify icon format is PNG or JPG
- Try without custom icon first to isolate the issue

### Shortcut Opens Wrong URL

**Issue**: Shortcut launches but loads different URL than specified.

**Solutions**:
- Check if URL override parameters are interfering
- Verify URL is properly formatted (include `http://` or `https://`)
- Test URL in a regular browser first
- Check if Managed Configuration is overriding the URL

### Multiple Duplicate Shortcuts

**Issue**: Running the command multiple times creates many identical shortcuts.

**Explanation**: This is expected behavior. Each invocation creates a new shortcut with a unique ID. Users should manually remove unwanted duplicates.

**Prevention**: Test on a single device first before mass deployment.

---

## Best Practices

1. **Test Icons First**: Verify custom icons display correctly on one device before mass deployment
2. **Keep Labels Short**: Home screen space is limited - use concise labels
3. **Provide Long Labels**: Include descriptive long labels for better context
4. **Organize Icons**: Use a consistent naming scheme and icon design language
5. **Document Shortcuts**: Keep a record of what shortcuts were created and their configurations
6. **Use Scripts**: Automate shortcut creation for consistency and reproducibility
7. **Version Control**: Store deployment scripts and icons in version control

---

## Implementation Reference

The `ShortcutCreatorReceiver` implementation can be found at:

**File**: `ImmersiveWebView/src/main/java/com/zebra/immersivewebview/ShortcutCreatorReceiver.java:18-73`

Key points:
- Generates unique shortcut ID using UUID
- Extracts parameters from intent extras
- Delegates to `ShortcutHelper.createWithExtraShortcut()` for creation
- Each shortcut maintains its own configuration

---

## Related Documentation

- [Setup with Intent](Setup-with-Intent.md) - Configure the main app settings
- [Managed Configuration](Managed-Configuration.md) - Enterprise configuration options
- [Quickstart Guide](Quickstart-Guide.md) - Installation and basic setup

---

## Support

For issues or questions about shortcut creation, visit the [GitHub repository](https://github.com/ltrudu/ImmersiveWebView).
