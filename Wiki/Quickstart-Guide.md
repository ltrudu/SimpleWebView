# Quickstart Guide

This guide will help you get started with Immersive WebView quickly, from installation to testing with the included Docker web server.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Installation](#installation)
  - [Method 1: Build from Source](#method-1-build-from-source)
  - [Method 2: Install Pre-built APK](#method-2-install-pre-built-apk)
- [First Launch](#first-launch)
- [Using the Docker Test Server](#using-the-docker-test-server)
  - [Quick Docker Setup](#quick-docker-setup)
  - [Quick Access URLs](#quick-access-urls)
  - [Updating Content](#updating-content)
  - [Need Help?](#need-help)
- [Configuring the App to Use Your Test Server](#configuring-the-app-to-use-your-test-server)
  - [Method 1: Using ADB Intent (Temporary)](#method-1-using-adb-intent-temporary)
  - [Method 2: Using Setup Intent (Persistent)](#method-2-using-setup-intent-persistent)
- [Testing Key Features](#testing-key-features)
  - [Test Intent Schemes](#test-intent-schemes)
  - [Test as Default Browser](#test-as-default-browser)
  - [Test Custom Links](#test-custom-links)
- [Troubleshooting](#troubleshooting)
  - [App Not Loading Content](#app-not-loading-content)
  - [Cannot Connect to Docker Server from Device](#cannot-connect-to-docker-server-from-device)
  - [App Crashes on Launch](#app-crashes-on-launch)
- [Next Steps](#next-steps)
- [Support](#support)

## Prerequisites

- **Android Device or Emulator** running Android 10 (API 29) or higher
- **ADB (Android Debug Bridge)** installed on your development machine
- **Docker Desktop** (optional, for local testing with the included web server)

## Installation

### Method 1: Build from Source

1. **Clone the repository**:
   ```bash
   git clone https://github.com/ltrudu/ImmersiveWebView.git
   cd ImmersiveWebView
   ```

2. **Build the application**:
   ```bash
   ./gradlew.bat build
   ```

3. **Build the debug APK**:
   ```bash
   ./gradlew.bat ImmersiveWebView:assembleDebug
   ```

4. **Install to connected device**:
   ```bash
   ./gradlew.bat ImmersiveWebView:installDebug
   ```

### Method 2: Install Pre-built APK

If you have a pre-built APK file:

```bash
adb install path/to/ImmersiveWebView.apk
```

## First Launch

After installation:

1. **Launch the application** from your device's app drawer
2. The app will open in **full immersive mode** displaying the default URL (https://www.zebra.com)
3. The app operates in **fullscreen** with no system UI elements visible

## Using the Docker Test Server

The project includes a Docker-based Apache web server for local testing. This is useful for testing the application with your own HTML content without requiring an internet connection.

For complete details about the test server, including detailed script explanations, troubleshooting, and customization options, see the [**Running the Test Web Server**](Running-the-Test-WebServer.md) guide.

### Quick Docker Setup

**Windows**:
```bash
cd Docker
setup-docker.bat
```

**Linux/Mac** (using docker-compose):
```bash
cd Docker
docker-compose up -d --build
```

The server will be available at `http://localhost:4000`

### Quick Access URLs

- **From your computer**: `http://localhost:4000`
- **From Android emulator**: `http://10.0.2.2:4000`
- **From physical device**: `http://YOUR_COMPUTER_IP:4000`

### Updating Content

**Windows**:
```bash
cd Docker
update-docker.bat
```

Or simply edit files in `Docker/WebSite/` - changes are reflected immediately due to volume mounting.

### Need Help?

See the complete [Running the Test Web Server](Running-the-Test-WebServer.md) guide for:
- Detailed script explanations
- Troubleshooting common issues
- Custom configuration options
- Manual Docker commands
- Best practices

## Configuring the App to Use Your Test Server

### Method 1: Using ADB Intent (Temporary)

Send an intent to change the URL:

```bash
adb shell am start -n com.zebra.immersivewebview/.MainActivity -d "http://10.0.2.2:4000"
```

### Method 2: Using Setup Intent (Persistent)

Configure the app to remember the URL:

```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED -n com.zebra.immersivewebview/.SetupConfigurationReceiver --es url "http://10.0.2.2:4000"
```

This will:
- Save the URL to shared preferences
- Restart the app with the new configuration

For more details on configuration options, see [Setup with Intent](Setup-with-Intent.md).

## Testing Key Features

### Test Intent Schemes

The Docker test pages include examples of intent:// scheme handling. These allow web pages to trigger Android intents.

### Test as Default Browser

1. Open a URL in another app (e.g., messaging app)
2. Android will prompt you to choose a browser
3. Select **Immersive WebView** and optionally set as default

### Test Custom Links

The app is configured to handle links with the pattern:
```
http://www.immersivewebview.com/applinks/*
https://www.immersivewebview.com/applinks/*
intent://www.immersivewebview.com/applinks/*
```

## Troubleshooting

### App Not Loading Content
- Check internet connectivity if using external URLs
- Verify Docker container is running: `docker ps`
- Ensure firewall isn't blocking port 4000

### Cannot Connect to Docker Server from Device
- Verify your computer's IP address
- Ensure device and computer are on the same network
- Check firewall settings

### App Crashes on Launch
- Check logs: `adb logcat | grep ImmersiveWV`
- Verify device meets minimum requirements (Android 10+)

## Next Steps

- Learn about [Managed Configuration](Managed-Configuration.md) for enterprise deployment
- Configure the app using [Setup with Intent](Setup-with-Intent.md)
- Create custom shortcuts with [Create Shortcut with Intent](Create-Shortcut-with-Intent.md)

## Support

For issues, feature requests, or contributions, visit the [GitHub repository](https://github.com/ltrudu/ImmersiveWebView).
