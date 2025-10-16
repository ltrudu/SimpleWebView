# Testing with the Intent Receiver Application

This guide explains how to test ImmersiveWebView's intent handling and callback functionality using an Intent Receiver test application. The test setup demonstrates bidirectional communication between ImmersiveWebView and another Android application.

## Table of Contents

- [Overview](#overview)
- [About the Intent Receiver Test Application](#about-the-intent-receiver-test-application)
  - [Purpose](#purpose)
  - [Registered Intent Schemes](#registered-intent-schemes)
  - [How the App Processes Intents](#how-the-app-processes-intents)
  - [Intent Processing Examples](#intent-processing-examples)
  - [Key Features Summary](#key-features-summary)
- [Prerequisites](#prerequisites)
- [Initial Setup: Update IP Addresses](#initial-setup-update-ip-addresses)
  - [Automatic Update (Recommended)](#automatic-update-recommended)
  - [Manual Update](#manual-update)
  - [Automatic Update During Setup](#automatic-update-during-setup)
- [Updating IP Addresses with update-ip.bat](#updating-ip-addresses-with-update-ipbat)
  - [What the Script Does](#what-the-script-does)
  - [How to Use](#how-to-use)
  - [What Gets Updated](#what-gets-updated)
  - [Virtual Adapter Filtering](#virtual-adapter-filtering)
  - [Troubleshooting the Script](#troubleshooting-the-script)
  - [Script Output Example](#script-output-example)
  - [When to Run the Script](#when-to-run-the-script)
  - [Integration with Other Scripts](#integration-with-other-scripts)
- [Mode 1: Deep Link Mode](#mode-1-deep-link-mode)
  - [How It Works](#how-it-works)
  - [Configuration](#configuration)
  - [Testing Deep Link Mode](#testing-deep-link-mode)
  - [Deep Link URL Structure](#deep-link-url-structure)
- [Mode 2: Browser Mode](#mode-2-browser-mode)
  - [How It Works](#how-it-works-1)
  - [Configuration](#configuration-1)
  - [Testing Browser Mode - Direct URL Callback](#testing-browser-mode---direct-url-callback)
  - [Testing Browser Mode - With URL Override](#testing-browser-mode---with-url-override)
- [Test Buttons Reference](#test-buttons-reference)
- [Troubleshooting](#troubleshooting)
- [Advanced Testing](#advanced-testing)
  - [Testing on Android Emulator](#testing-on-android-emulator)
  - [Testing on Physical Device](#testing-on-physical-device)
  - [Custom Port Configuration](#custom-port-configuration)
- [Summary](#summary)
- [Related Documentation](#related-documentation)

---

## Overview

ImmersiveWebView can exchange data with other Android applications through two main modes:

1. **Deep Link Mode** - Uses intent:// schemes with callback query parameters
2. **Browser Mode** - Uses HTTP/HTTPS URLs with ImmersiveWebView set as the default browser

Both modes allow ImmersiveWebView to send data to another application and receive a callback response that navigates to a specified URL.

---

## About the Intent Receiver Test Application

The **Intent Receiver Test Application** (package: `com.zebra.intentreceivetest`) is a specialized test application designed to verify intent processing and browser integration capabilities of ImmersiveWebView. It acts as a receiving endpoint that processes intent data and can send callback responses.

### Purpose

This test application serves as a companion tool to validate:
- Intent scheme handling and deep linking
- Data extraction from intent extras
- Callback URL processing (both deep links and HTTP URLs)
- Default browser integration
- Bidirectional communication between applications

### Registered Intent Schemes

The Intent Receiver Test App registers the following schemes in its `AndroidManifest.xml`:

1. **Deep Link Scheme**: `www.intentreceivetest.com`
   - **Pattern**: `intent://www.intentreceivetest.com/applinks/...`
   - **Usage**: Receives intent-based deep links with custom data and callback parameters
   - **Path Prefix**: `/applinks/`

2. **Custom Intent Scheme**: `intentviewerzebradata`
   - **Pattern**: `intent://...#Intent;scheme=intentviewerzebradata;...`
   - **Usage**: Receives standard Android intent extras (Strings, Integers, Booleans)
   - **Package**: Explicitly targets `com.zebra.intentreceivetest`

### How the App Processes Intents

When the Intent Receiver Test App receives an intent, it follows this processing flow:

#### 1. Data Extraction

The app attempts to extract data from the **`DATA`** query parameter:

```
intent://www.intentreceivetest.com/applinks/?DATA=H4slAAAA...&CALLBACK_APP_URL=...
                                              ^^^^^^^^^^^^
                                              Extracts and displays this value
```

- If a `DATA` parameter is present, it decodes and displays the content
- This allows testing of custom data payloads sent from ImmersiveWebView

#### 2. Callback URL Processing

The app searches for the **`CALLBACK_APP_URL`** query parameter:

```
intent://www.intentreceivetest.com/applinks/?DATA=...&CALLBACK_APP_URL=<callback_url>
                                                       ^^^^^^^^^^^^^^^^
                                                       Processes callback
```

The callback URL can be in two formats:

**Format 1: ImmersiveWebView Deep Link** (with nested URL query parameter)
```
CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/?URL=http://192.168.1.100:4000/testpage2.html
```

When the callback contains an ImmersiveWebView deep link:
- The app will directly broadcast this intent to ImmersiveWebView
- The ImmersiveWebView will look for a URL query parameter, and if found will load this URL.

**Format 2: Direct HTTP/HTTPS URL**
```
CALLBACK_APP_URL=http://192.168.1.100:4000/testpage2.html
```

When the callback is a standard HTTP/HTTPS URL:
- The app opens the URL using the default browser (via `ACTION_VIEW` intent)
- If ImmersiveWebView is set as the default browser, it will handle the URL
- Otherwise, the system default browser opens

#### 3. User Interface and Countdown Feature

The Intent Receiver Test App has a main screen with a **"Close After Countdown"** checkbox:

**Checkbox Unchecked** (Default):
- App receives the intent and displays the data
- Processes and displays the callback URL (if present)
- **Remains open** for manual inspection

**Checkbox Checked**:
- App receives the intent and displays the data
- If a `CALLBACK_APP_URL` is specified:
  - Starts a **5-second countdown**
  - Automatically triggers the callback URL
  -**Closes automatically** after the countdown completes
- This enables automated testing without manual intervention

### Intent Processing Examples

#### Example 1: Deep Link with Callback Query

**Intent URL**:
```
intent://www.intentreceivetest.com/applinks/
  ?DATA=H4slAAAA...
  &CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/?URL=http://192.168.1.100:4000/testpage2.html
```

**Processing**:
1. Extracts and displays `DATA` content
2. Detects `CALLBACK_APP_URL` is an ImmersiveWebView deep link
3. Extracts nested `URL` query parameter: `http://192.168.1.100:4000/testpage2.html`
4. Sends intent to ImmersiveWebView with the extracted URL
5. If "Close After Countdown" is checked, closes after 5 seconds

**Result**: ImmersiveWebView receives the callback and navigates to `testpage2.html`

#### Example 2: Browser Mode with HTTP Callback

**Intent URL**:
```
intent://www.intentreceivetest.com/applinks/
  ?DATA=H4slAAAA...
  &CALLBACK_APP_URL=http://192.168.1.100:4000/testpage2.html
```

**Processing**:
1. Extracts and displays `DATA` content
2. Detects `CALLBACK_APP_URL` is a standard HTTP URL
3. Opens the URL using `ACTION_VIEW` intent (default browser)
4. If "Close After Countdown" is checked, closes after 5 seconds

**Result**: Android routes the HTTP URL to the default browser (ImmersiveWebView if configured)

#### Example 3: Custom Intent Scheme with Bundled Data

**Intent URL**:
```
intent://test_path#Intent;
  scheme=intentviewerzebradata;
  package=com.zebra.intentreceivetest;
  S.extra_string=Sample_Text_Data;
  i.extra_integer=42;
  B.extra_boolean=true;
  end
```

**Processing**:
1. Receives intent with explicit package targeting
2. Extracts standard Android extras:
   - String: `extra_string` = "Sample_Text_Data"
   - Integer: `extra_integer` = 42
   - Boolean: `extra_boolean` = true
3. Displays all extracted values
4. No callback URL, so remains open for inspection

**Result**: Data is displayed in the Intent Receiver app

### Key Features Summary

| Feature | Description |
|---------|-------------|
| **DATA Extraction** | Decodes and displays custom data payloads |
| **Callback Detection** | Identifies and processes `CALLBACK_APP_URL` parameter |
| **Deep Link Support** | Handles nested ImmersiveWebView deep links with URL queries |
| **HTTP URL Support** | Opens standard HTTP/HTTPS URLs via default browser |
| **Auto-Close Feature** | Optional 5-second countdown for automated testing |
| **Multiple Schemes** | Supports both deep links and custom intent schemes |

---

## Prerequisites

Before testing, ensure you have:

1. **ImmersiveWebView installed** on your Android device or emulator
2. **Intent Receiver test application** installed (separate test app for receiving intents)
3. **Docker test server running** - See [Running the Test Web Server](Running-the-Test-WebServer.md)
4. **Network connectivity** between your Android device and the Docker host computer

---

## Initial Setup: Update IP Addresses

The test pages contain hardcoded IP addresses that need to be updated to match your local network configuration.

### Automatic Update (Recommended)

Run the `update-ip.bat` script to automatically detect and update your local IP address:

```bash
cd Docker
update-ip.bat
```

This script will:
- Detect your local IP address (Ethernet first, then Wi-Fi if Ethernet is not connected)
- Update all callback URLs in `testpage.html` to use your detected IP
- Preserve the configured port number (default: 4000)

The script updates two types of URLs:
1. **Query parameter callbacks**: `intent://www.immersivewebview.com/applinks/?URL=http://[IP]:4000/testpage2.html`
2. **Direct URI callbacks**: `CALLBACK_APP_URL=http://[IP]:4000/testpage2.html`

### Manual Update

If you prefer to update the IP manually or the automatic script doesn't work:

1. Open `Docker/WebSite/testpage.html` in a text editor
2. Find all instances of `192.168.1.188` (the default placeholder IP)
3. Replace with your computer's actual IP address
4. Save the file

To find your IP address:

**Windows**:
```bash
ipconfig
```
Look for "IPv4 Address" under your active network adapter.

**Linux/Mac**:
```bash
ip addr
# or
ifconfig
```

### Automatic Update During Setup

The `setup-docker.bat` script automatically calls `update-ip.bat` during the Docker container setup process, so your IP addresses are updated whenever you rebuild the container.

---

## Updating IP Addresses with update-ip.bat

The `update-ip.bat` script is a powerful utility that automates the process of updating IP addresses in your test pages. Understanding how this script works will help you maintain your testing environment efficiently.

### What the Script Does

The `update-ip.bat` script performs the following operations:

1. **Detects Local IP Address**
   - Scans network adapters for physical connections (Ethernet or Wi-Fi)
   - **Filters out virtual adapters** and VPN tunnels (NordLynx, WireGuard, OpenVPN, etc.)
   - Excludes loopback (127.x.x.x) and APIPA (169.254.x.x) addresses
   - Prioritizes 192.168.x.x range, falls back to 10.x.x.x if needed

2. **Updates testpage.html**
   - Replaces IP addresses in two specific patterns:
     - `applinks/?URL=http://[IP]:port/testpage2.html` - Deep link callbacks
     - `CALLBACK_APP_URL=http://[IP]:port/testpage2.html` - Direct HTTP callbacks
   - **Preserves** `www.immersivewebview.com` URLs (used for URL override testing)
   - Maintains port numbers during replacement

3. **Adds Cache-Busting Comment**
   - Appends a timestamped HTML comment to force browser cache refresh
   - Example: `<!-- Cache bust: 16/10/2025 13:14:32,05 -->`

4. **Updates Docker Container** (if running)
   - Checks if the ImmersiveWebView container is active
   - Copies the updated file directly into the running container
   - Skips update if container is not running (shows informative message)

### How to Use

**Standalone Execution**:
```bash
cd Docker
update-ip.bat
```

**Silent Mode** (used by other scripts):
```bash
update-ip.bat silent
```

Silent mode suppresses user prompts and verbose output, making it suitable for automation.

### What Gets Updated

✅ **Will be updated**:
```html
<!-- Button 2: Send URI Intent with Callback QUERY -->
CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/?URL=http://192.168.1.188:4000/testpage2.html
                                                                    ↑ IP updated here

<!-- Button 3: Send URI Intent with Callback URI -->
CALLBACK_APP_URL=http://192.168.1.188:4000/testpage2.html
                       ↑ IP updated here
```

❌ **Will NOT be updated** (preserved for URL override testing):
```html
<!-- Button 4: Send URI Intent with Callback URI (Need Override Setup) -->
CALLBACK_APP_URL=http://www.immersivewebview.com/testpage2.html
                       ↑ Domain name preserved
```

### Virtual Adapter Filtering

The script **automatically filters out** these types of network adapters:
- **VPN Tunnels**: NordLynx, WireGuard, OpenVPN, Cisco VPN
- **Virtual Adapters**: Hyper-V, VMware, VirtualBox, TAP adapters
- **Container Networks**: Docker, WSL (Windows Subsystem for Linux)
- **Tunnel Interfaces**: Generic tunnel adapters

This ensures that only your **physical network IP address** (Ethernet or Wi-Fi) is detected, preventing issues where VPN or virtual adapter IPs would break local network connectivity.

### Troubleshooting the Script

**Issue: "Could not detect local IP address"**

**Causes**:
- Not connected to any physical network (Ethernet or Wi-Fi)
- Only VPN connection active (script filters these out)
- Network adapter name doesn't match expected patterns

**Solutions**:
1. Connect to a physical network (Ethernet or Wi-Fi)
2. Temporarily disconnect VPN during IP update
3. Manually find your IP:
   ```bash
   ipconfig
   ```
   Look for IPv4 Address under "Ethernet adapter" or "Wireless LAN adapter Wi-Fi"

**Issue: Browser shows old IP addresses**

**Cause**: Browser cache hasn't been refreshed

**Solutions**:
1. Hard refresh the page: **Ctrl+Shift+R** (Windows/Linux) or **Cmd+Shift+R** (Mac)
2. Clear browser cache entirely
3. Open page in incognito/private mode

**Issue: Docker container not updated**

**Cause**: Container not running when script executed

**Solution**:
1. Check if container is running:
   ```bash
   docker ps
   ```
2. If not running, start it:
   ```bash
   cd Docker
   setup-docker.bat
   ```

### Script Output Example

**Standalone Mode**:
```
Updating IP address in testpage.html...
Detected IP address: 192.168.1.150

Updating Docker container...
Docker container updated successfully.

===================================
  IP Address Updated Successfully!
===================================

Updated IP address to: 192.168.1.150
File: WebSite\testpage.html

The test page is now ready to use with your local network.

IMPORTANT: Clear your browser cache or use Ctrl+Shift+R to force refresh.
```

**Silent Mode** (called by setup-docker.bat):
```
Updated test page IP to: 192.168.1.150
Docker container updated successfully.
```

### When to Run the Script

You should run `update-ip.bat` when:

1. **Your IP address changes** (DHCP reassignment, network switch)
2. **Setting up a new testing environment**
3. **Switching between Ethernet and Wi-Fi**
4. **After disconnecting from VPN** to get your real local IP
5. **Before starting a new testing session** to ensure IPs are current

### Integration with Other Scripts

The `update-ip.bat` script is automatically called by:

- **setup-docker.bat**: Runs during initial Docker container setup
- Can be called manually at any time for IP updates

The script is designed to be **idempotent** - you can run it multiple times safely without side effects.

---

## Mode 1: Deep Link Mode

In Deep Link Mode, ImmersiveWebView handles custom intent:// URLs that include callback parameters. This mode works without setting ImmersiveWebView as the default browser.

### How It Works

1. User clicks a link with `intent://` scheme in ImmersiveWebView
2. Android opens the Intent Receiver app with the intent data
3. Intent Receiver processes the data
4. Intent Receiver sends a callback intent to ImmersiveWebView with a URL
5. ImmersiveWebView navigates to the callback URL

### Configuration

No special configuration is required for this mode. ImmersiveWebView handles `intent://` schemes by default.

### Testing Deep Link Mode

1. **Ensure IP addresses are updated**:
   ```bash
   cd Docker
   update-ip.bat
   ```

2. **Configure ImmersiveWebView** to use the test server:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://10.0.2.2:4000"
   ```

   Replace `10.0.2.2` with your actual IP if using a physical device:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://192.168.1.100:4000"
   ```

3. **Open the test page** in ImmersiveWebView:
   - The app should load `index.html`
   - Click the **"Open Test Page"** button to navigate to `testpage.html`

4. **Trigger the deep link test**:
   - Click the **"Send URI Intent with Callback QUERY"** button

   This button uses the following intent URL format:
   ```
   intent://www.intentreceivetest.com/applinks/?DATA=[encoded_data]&CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/?URL=http://[YOUR_IP]:4000/testpage2.html
   ```

5. **Observe the flow**:
   - Android launches the Intent Receiver app
   - Intent Receiver processes the DATA parameter
   - Intent Receiver sends the callback intent
   - ImmersiveWebView receives the callback and navigates to `testpage2.html`

### Deep Link URL Structure

The deep link callback uses a nested intent structure:

```
intent://www.intentreceivetest.com/applinks/
  ?DATA=H4slAAAA...                          # Compressed/encoded data for receiver
  &CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/
    ?URL=http://192.168.1.100:4000/testpage2.html  # Callback URL
```

**Key components**:
- `DATA`: Encoded payload for the Intent Receiver app
- `CALLBACK_APP_URL`: The intent URL that ImmersiveWebView should handle on callback
- `URL`: Query parameter containing the final destination URL

---

## Mode 2: Browser Mode

In Browser Mode, ImmersiveWebView is set as the default browser, allowing it to handle standard HTTP/HTTPS URLs triggered by intents from other applications.

### How It Works

1. User clicks a link in ImmersiveWebView
2. Intent Receiver app is launched
3. Intent Receiver sends an HTTP/HTTPS URL intent as a callback
4. Android routes the HTTP intent to ImmersiveWebView (as the default browser)
5. ImmersiveWebView navigates to the URL

### Configuration

To use Browser Mode, you must set ImmersiveWebView as the default browser application.

#### Setting as Default Browser

1. **Open Android Settings** on your device
2. **Navigate to Apps** → **ImmersiveWebView**
3. **Tap "Open by default"** or **"Set as default"**
4. **Select "Browser app"**
5. **Choose "ImmersiveWebView"** as your default browser

Alternatively, the first time you trigger a browser intent, Android may prompt you to choose a browser. Select **ImmersiveWebView** and tap **"Always"**.

### Testing Browser Mode - Direct URL Callback

This test uses direct HTTP callback URLs without URL override.

1. **Set ImmersiveWebView as default browser** (see configuration above)

2. **Ensure IP addresses are updated**:
   ```bash
   cd Docker
   update-ip.bat
   ```

3. **Verify the IP in testpage.html** is correct:
   - Open `Docker/WebSite/testpage.html`
   - Find the button **"Send URI Intent with Callback URI"**
   - Verify the `CALLBACK_APP_URL` contains your correct IP address

4. **Configure ImmersiveWebView** to use the test server:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://10.0.2.2:4000"
   ```

5. **Open the test page** and navigate to `testpage.html`

6. **Click "Send URI Intent with Callback URI"**:

   This button uses:
   ```
   intent://www.intentreceivetest.com/applinks/
     ?DATA=[encoded_data]
     &CALLBACK_APP_URL=http://[YOUR_IP]:4000/testpage2.html
   ```

7. **Observe the flow**:
   - Intent Receiver app launches
   - Intent Receiver sends HTTP callback
   - Android routes to ImmersiveWebView (default browser)
   - ImmersiveWebView navigates to `testpage2.html`

### Testing Browser Mode - With URL Override

This advanced test demonstrates ImmersiveWebView's URL override feature, which allows replacing domain names with IP addresses in URLs before loading them. This is useful in DNS-less environments or for local testing.

#### Why Use URL Override?

The button **"Send URI Intent with Callback URI (Need Override Setup)"** uses a callback URL with the domain name:
```
CALLBACK_APP_URL=http://www.immersivewebview.com/testpage2.html
```

Since `www.immersivewebview.com` is not a real domain pointing to your Docker server, ImmersiveWebView needs to replace it with your actual IP address.

#### Setup URL Override

1. **Configure ImmersiveWebView** with URL override settings:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://www.immersivewebview.com" --es url_override_search "www.immersivewebview.com" --es url_override_replace "192.168.1.100:4000"
   ```

   Replace `192.168.1.100` with your actual Docker host IP address.

   **Parameters explained**:
   - `url`: The initial URL to load (using the domain name)
   - `url_override_search`: The text to search for in all URLs ("www.immersivewebview.com")
   - `url_override_replace`: The replacement text (your IP and port)

2. **How it works**:
   - When ImmersiveWebView receives a URL like `http://www.immersivewebview.com/testpage2.html`
   - It searches for `www.immersivewebview.com`
   - Replaces it with `192.168.1.100:4000`
   - Final URL becomes: `http://192.168.1.100:4000/testpage2.html`

3. **Test the override**:
   - Navigate to `testpage.html` in ImmersiveWebView
   - Click **"Send URI Intent with Callback URI (Need Override Setup)"**
   - The callback URL will be transformed before loading:
     - Original: `http://www.immersivewebview.com/testpage2.html`
     - Transformed: `http://192.168.1.100:4000/testpage2.html`

---

## Test Buttons Reference

The `testpage.html` file contains four test buttons:

### 1. Send URI Intent
- **Purpose**: Basic intent test without callback
- **Mode**: Works in both modes
- **Intent**: Sends data to Intent Receiver with no callback

### 2. Send URI Intent with Callback QUERY ⭐
- **Purpose**: Deep link mode test with nested intent callback
- **Mode**: Deep Link Mode (recommended)
- **Requires**: IP address update via `update-ip.bat`
- **Intent Format**:
  ```
  intent://.../?DATA=...&CALLBACK_APP_URL=intent://www.immersivewebview.com/applinks/?URL=http://[IP]:4000/testpage2.html
  ```

### 3. Send URI Intent with Callback URI
- **Purpose**: Browser mode test with direct HTTP callback
- **Mode**: Browser Mode
- **Requires**:
  - ImmersiveWebView set as default browser
  - IP address update via `update-ip.bat`
- **Intent Format**:
  ```
  intent://.../?DATA=...&CALLBACK_APP_URL=http://[IP]:4000/testpage2.html
  ```

### 4. Send URI Intent with Callback URI (Need Override Setup)
- **Purpose**: Browser mode with URL override demonstration
- **Mode**: Browser Mode + URL Override
- **Requires**:
  - ImmersiveWebView set as default browser
  - URL override configuration (see "Testing Browser Mode - With URL Override")
- **Intent Format**:
  ```
  intent://.../?DATA=...&CALLBACK_APP_URL=http://www.immersivewebview.com/testpage2.html
  ```
- **Note**: Uses domain name that gets replaced by URL override

### 5. Send Intent With Bundled Data
- **Purpose**: Test standard Android intent extras (String, Integer, Boolean)
- **Mode**: Works in both modes
- **Intent Format**:
  ```
  intent://test_path#Intent;scheme=intentviewerzebradata;package=com.zebra.intentreceivetest;S.extra_string=Sample_Text_Data;i.extra_integer=42;B.extra_boolean=true;end
  ```

---

## Troubleshooting

### Issue: "Can't reach this page" or "Connection refused"

**Cause**: IP address mismatch or Docker container not running

**Solutions**:
1. Verify Docker container is running:
   ```bash
   docker ps
   ```
2. Run `update-ip.bat` to refresh IP addresses
3. Verify your device and computer are on the same network
4. Check firewall settings (Windows Firewall may block incoming connections)

### Issue: Callback doesn't trigger ImmersiveWebView

**Deep Link Mode**:
- Verify the callback URL format includes `intent://www.immersivewebview.com/applinks/?URL=...`
- Check that ImmersiveWebView is installed and handles the custom app link

**Browser Mode**:
- Verify ImmersiveWebView is set as default browser (Settings → Apps → ImmersiveWebView → Open by default → Browser app)
- Try triggering a web URL in another app to confirm default browser setting

### Issue: URL Override not working

**Solutions**:
1. Verify URL override configuration:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url_override_search "www.immersivewebview.com" --es url_override_replace "192.168.1.100:4000"
   ```
2. Check that the search string exactly matches the domain in the URL
3. Restart ImmersiveWebView after configuration changes

### Issue: IP address keeps changing

**Cause**: DHCP assigns dynamic IP addresses

**Solutions**:
1. Set a static IP for your computer in your router settings
2. Re-run `update-ip.bat` whenever your IP changes
3. Consider using a hostname instead of IP (requires DNS setup)

---

## Advanced Testing

### Testing on Android Emulator

When using an Android emulator, use the special IP `10.0.2.2` to access the host machine:

```bash
# Configure ImmersiveWebView for emulator
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://10.0.2.2:4000"
```

**Note**: The `update-ip.bat` script detects your actual network IP, which won't work from an emulator. You'll need to manually edit `testpage.html` to use `10.0.2.2` for emulator testing.

### Testing on Physical Device

For physical devices, both the device and computer must be on the same network:

1. Connect both to the same Wi-Fi network
2. Run `ipconfig` (Windows) or `ip addr` (Linux/Mac) to find your computer's IP
3. Run `update-ip.bat` to update test pages
4. Configure ImmersiveWebView with your actual IP:
   ```bash
   adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://192.168.1.100:4000"
   ```

### Custom Port Configuration

If you changed the Docker port from the default 4000:

1. Update `.env` file:
   ```
   SERVER_PORT=8080
   ```
2. Rebuild the container:
   ```bash
   setup-docker.bat
   ```
3. The `update-ip.bat` script preserves the port number when updating IPs

---

## Summary

This testing guide covers two integration modes:

| Feature | Deep Link Mode | Browser Mode | Browser Mode + Override |
|---------|----------------|--------------|-------------------------|
| **ImmersiveWebView as default browser** | Not required | Required | Required |
| **Best for** | App-to-app communication | Web-based callbacks | DNS-less environments |
| **Callback URL type** | `intent://` | `http://` with direct IP | `http://` with domain name |
| **Test button** | "Send URI Intent with Callback QUERY" | "Send URI Intent with Callback URI" | "Send URI Intent with Callback URI (Need Override Setup)" |
| **Configuration** | None | Set as default browser | Set as default browser + URL override |

For most testing scenarios, **Deep Link Mode** is recommended as it provides the most reliable app-to-app communication without requiring browser configuration.

---

## Related Documentation

- [Quickstart Guide](Quickstart-Guide.md) - Initial setup and installation
- [Setup with Intent](Setup-with-Intent.md) - Configuration via broadcast intents
- [Running the Test Web Server](Running-the-Test-WebServer.md) - Docker server setup
- [Managed Configuration](Managed-Configuration.md) - EMM/MDM configuration parameters
- [Home](Home.md) - Main documentation hub
