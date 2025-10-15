# Quickstart Guide

This guide will help you get started with Immersive WebView quickly, from installation to testing with the included Docker web server.

## Prerequisites

- **Android Device or Emulator** running Android 10 (API 29) or higher
- **ADB (Android Debug Bridge)** installed on your development machine
- **Docker Desktop** (optional, for local testing with the included web server)

## Installation

### Method 1: Build from Source

1. **Clone the repository**:
   ```bash
   git clone https://github.com/ltrudu/SimpleWebView.git
   cd SimpleWebView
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

### Docker Setup

#### Step 1: Install Docker Desktop

If you haven't already, download and install [Docker Desktop](https://www.docker.com/products/docker-desktop/) for your operating system.

#### Step 2: Navigate to Docker Directory

```bash
cd Docker
```

#### Step 3: Run Setup Script

**On Windows**:
```bash
setup-docker.bat
```

**On Linux/Mac**, create a similar script or run manually:
```bash
docker build -t simple_webview_test .
docker run -d --name SimpleWebView -p 4000:4000 -v "$(pwd)/WebSite:/usr/local/apache2/htdocs" --restart unless-stopped simple_webview_test
```

The script will:
- Check if Docker is installed and running
- Stop and remove any existing container
- Build the Docker image
- Start the container on port 4000 (default)
- Mount the `WebSite` folder for live content updates

#### Step 4: Verify Server is Running

Open a web browser and navigate to:
```
http://localhost:4000
```

You should see the test website.

### Accessing from Android Device

To access the Docker server from your Android device or emulator:

#### For Emulator:
Use the special IP address `10.0.2.2`:
```
http://10.0.2.2:4000
```

#### For Physical Device:
Use your computer's local IP address (e.g., `192.168.1.100`):
```
http://192.168.1.100:4000
```

To find your computer's IP address:
- **Windows**: `ipconfig` (look for IPv4 Address)
- **Linux/Mac**: `ifconfig` or `ip addr`

### Updating Test Content

The `Docker/WebSite` folder contains the web content served by the Apache server. You can modify these files:

- `index.html` - Main page
- `testpage.html` - Test page 1
- `testpage2.html` - Test page 2

After modifying files, run the update script:

**On Windows**:
```bash
update-docker.bat
```

**Manual update**:
```bash
docker cp WebSite/. SimpleWebView:/usr/local/apache2/htdocs/
```

No restart required - simply refresh your browser to see changes.

### Docker Management Commands

```bash
# Stop the container
docker stop SimpleWebView

# Start the container
docker start SimpleWebView

# View logs
docker logs SimpleWebView

# Remove the container (when done)
docker stop SimpleWebView
docker rm SimpleWebView
```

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

For issues, feature requests, or contributions, visit the [GitHub repository](https://github.com/ltrudu/SimpleWebView).
