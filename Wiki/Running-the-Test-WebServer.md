# Running the Test Web Server

This guide explains how to set up and run the Docker-based test web server included with Immersive WebView. The test server is useful for local development, testing, and demonstrating the app's capabilities without requiring internet connectivity.

## Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
  - [Required Software](#required-software)
  - [Verify Docker Installation](#verify-docker-installation)
- [Project Structure](#project-structure)
- [Configuration Files](#configuration-files)
  - [.env File](#env-file)
  - [Dockerfile](#dockerfile)
  - [docker-compose.yml](#docker-composeyml)
- [Setup Methods](#setup-methods)
  - [Method 1: Using setup-docker.bat (Windows - Recommended)](#method-1-using-setup-dockerbat-windows---recommended)
  - [Method 2: Using docker-compose (Cross-Platform)](#method-2-using-docker-compose-cross-platform)
  - [Method 3: Manual Docker Commands](#method-3-manual-docker-commands)
- [Updating Web Content](#updating-web-content)
  - [Method 1: Using update-docker.bat (Windows - Recommended)](#method-1-using-update-dockerbat-windows---recommended)
  - [Method 2: Direct File Editing (When Using Volume Mount)](#method-2-direct-file-editing-when-using-volume-mount)
  - [Method 3: Docker CP Command (Manual)](#method-3-docker-cp-command-manual)
- [Accessing the Test Server](#accessing-the-test-server)
  - [From Your Computer](#from-your-computer)
  - [From Android Emulator](#from-android-emulator)
  - [From Physical Android Device](#from-physical-android-device)
- [Managing the Container](#managing-the-container)
- [Troubleshooting](#troubleshooting)
- [Customizing the Web Server](#customizing-the-web-server)
  - [Changing the Port](#changing-the-port)
  - [Adding New Pages](#adding-new-pages)
  - [Adding Images and Assets](#adding-images-and-assets)
  - [Configuring Apache](#configuring-apache)
- [Best Practices](#best-practices)
- [Related Documentation](#related-documentation)
- [Summary](#summary)

---

## Overview

The test web server is a lightweight Apache HTTP server running in a Docker container. It serves static HTML content from the `Docker/WebSite` directory and is designed for easy setup and updates.

### What's Included

- **Apache HTTP Server 2.4** (Alpine-based for minimal footprint)
- **Sample HTML pages** for testing
- **Automated setup scripts** for Windows
- **Volume mounting** for live content updates
- **Configurable port** (default: 4000)

## Prerequisites

### Required Software

1. **Docker Desktop** - Download and install from [docker.com](https://www.docker.com/products/docker-desktop/)
   - Windows: Docker Desktop for Windows
   - Linux: Docker Engine
   - Mac: Docker Desktop for Mac

2. **Command Line Access**
   - Windows: Command Prompt or PowerShell
   - Linux/Mac: Terminal

### Verify Docker Installation

Before proceeding, verify Docker is installed and running:

```bash
docker --version
```

Expected output: `Docker version XX.XX.X, build XXXXXXX`

Check Docker is running:
```bash
docker ps
```

If Docker is not running, you'll see an error. Start Docker Desktop and try again.

## Project Structure

```
Docker/
├── .env                    # Environment configuration (port settings)
├── Dockerfile              # Docker image definition
├── docker-compose.yml      # Docker Compose configuration
├── setup-docker.bat        # Automated setup script (Windows)
├── update-docker.bat       # Content update script (Windows)
├── update-ip.bat           # IP address update script (Windows)
├── error.png               # Sample image asset
└── WebSite/                # Website content directory
    ├── index.html          # Main page
    ├── testpage.html       # Test page 1 (Intent testing)
    └── testpage2.html      # Test page 2 (Callback page)
```

## Configuration Files

### .env File

The `.env` file contains environment variables for Docker Compose:

```bash
# Docker environment configuration
# Website server port configuration (both container and host port)
SERVER_PORT=4000
```

**SERVER_PORT**: The port on which the web server will be accessible (default: 4000)

You can change this value to use a different port if 4000 is already in use.

### Dockerfile

The `Dockerfile` defines the Docker image:

```dockerfile
FROM httpd:2.4-alpine

# Copy website files to Apache document root
COPY WebSite/ /usr/local/apache2/htdocs/

# Set default port
ENV PORT=4000

# Create a script to configure and start Apache
RUN echo '#!/bin/sh' > /start-apache.sh && \
    echo 'echo "Starting Apache on port $PORT"' >> /start-apache.sh && \
    echo 'sed -i "s/Listen 80/Listen $PORT/" /usr/local/apache2/conf/httpd.conf' >> /start-apache.sh && \
    echo 'echo "ServerName localhost:$PORT" >> /usr/local/apache2/conf/httpd.conf' >> /start-apache.sh && \
    echo 'httpd-foreground' >> /start-apache.sh && \
    chmod +x /start-apache.sh

# Expose the port
EXPOSE $PORT

# Start Apache using the script
CMD ["/start-apache.sh"]
```

**Key Features**:
- Uses Alpine Linux for minimal image size
- Dynamically configures Apache port
- Copies initial content during build
- Exposes configured port

### docker-compose.yml

The `docker-compose.yml` file orchestrates the container:

```yaml
version: '3.8'

services:
  immersive_webview_test:
    build: .
    image: immersive_webview_test
    container_name: ImmersiveWebView
    environment:
      - PORT=${SERVER_PORT:-4000}
    ports:
      - "${SERVER_PORT:-4000}:${SERVER_PORT:-4000}"
    restart: unless-stopped
    volumes:
      - ./WebSite:/usr/local/apache2/htdocs
```

**Key Features**:
- Builds image from Dockerfile
- Names container "ImmersiveWebView"
- Maps host port to container port
- Mounts WebSite directory for live updates
- Automatically restarts on failure

## Setup Methods

### Method 1: Using setup-docker.bat (Windows - Recommended)

The `setup-docker.bat` script automates the entire setup process.

#### What the Script Does

1. **Checks Docker Installation**
   - Verifies Docker is installed and accessible
   - Exits with error message if Docker is not found

2. **Reads Configuration**
   - Reads `SERVER_PORT` from `.env` file
   - Falls back to default port 4000 if not specified

3. **Cleans Up Existing Installation**
   - Stops and removes any existing "ImmersiveWebView" container
   - Removes existing "immersive_webview_test" image to force rebuild

4. **Builds Docker Image**
   - Builds fresh image from Dockerfile
   - Tags image as "immersive_webview_test"

5. **Starts Container**
   - Runs container with volume mount
   - Maps configured port
   - Sets restart policy to "unless-stopped"

6. **Verifies Success**
   - Waits 3 seconds for container to start
   - Checks container status
   - Displays logs if container failed to start

#### Running the Script

1. **Navigate to Docker directory**:
   ```bash
   cd Docker
   ```

2. **Run the setup script**:
   ```bash
   setup-docker.bat
   ```

3. **Wait for completion**:
   ```
   Setting up ImmersiveWebView Docker container...
   Docker detected successfully.
   Using port: 4000
   Stopping existing container if running...
   Removing existing image to force rebuild...
   Building Docker image...
   Starting container...

   ===================================
     Setup completed successfully!
   ===================================

   Your website is now running at:
     http://localhost:4000

   Container name: ImmersiveWebView

   Useful commands:
     Stop container:    docker stop ImmersiveWebView
     Start container:   docker start ImmersiveWebView
     Remove container:  docker rm ImmersiveWebView
     View logs:         docker logs ImmersiveWebView
     Update content:    run update-docker.bat
   ```

#### Script Source Code Analysis

```batch
@echo off
echo Setting up ImmersiveWebView Docker container...

REM Check if Docker is running
docker --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Docker is not installed or not running!
    echo Please install Docker Desktop and make sure it's running.
    pause
    exit /b 1
)

echo Docker detected successfully.

REM Read port from .env file
set PORT=4000
for /f "tokens=2 delims==" %%a in ('findstr SERVER_PORT .env 2^>nul') do set PORT=%%a

echo Using port: %PORT%

REM Stop and remove existing container if it exists
echo Stopping existing container if running...
docker stop ImmersiveWebView >nul 2>&1
docker rm ImmersiveWebView >nul 2>&1

REM Remove existing image if it exists to force rebuild
echo Removing existing image to force rebuild...
docker rmi immersive_webview_test >nul 2>&1

REM Build the Docker image
echo Building Docker image...
docker build -t immersive_webview_test .

if %ERRORLEVEL% neq 0 (
    echo ERROR: Failed to build Docker image!
    pause
    exit /b 1
)

REM Run the container
echo Starting container...
docker run -d --name ImmersiveWebView -p %PORT%:%PORT% -e PORT=%PORT% -v "%CD%\WebSite:/usr/local/apache2/htdocs" --restart unless-stopped immersive_webview_test

REM Wait a moment for container to start
timeout /t 3 /nobreak >nul

REM Check if container is running
docker ps --filter "name=ImmersiveWebView" --filter "status=running" | findstr ImmersiveWebView >nul
if %ERRORLEVEL% neq 0 (
    echo WARNING: Container may not be running properly!
    echo Checking logs:
    docker logs ImmersiveWebView
    echo.
)

if %ERRORLEVEL% equ 0 (
    echo.
    echo ===================================
    echo   Setup completed successfully!
    echo ===================================
    echo.
    echo Your website is now running at:
    echo   http://localhost:%PORT%
    echo.
    echo Container name: ImmersiveWebView
    echo.
    echo Useful commands:
    echo   Stop container:    docker stop ImmersiveWebView
    echo   Start container:   docker start ImmersiveWebView
    echo   Remove container:  docker rm ImmersiveWebView
    echo   View logs:         docker logs ImmersiveWebView
    echo   Update content:    run update-docker.bat
    echo.
) else (
    echo ERROR: Failed to start the container!
    echo Check the error messages above.
)

pause
```

**Key Features**:
- Error handling at each step
- Automatic cleanup of previous installations
- Port configuration from .env
- Volume mounting for live updates
- Status verification
- User-friendly output

---

### Method 2: Using docker-compose (Cross-Platform)

For Linux/Mac users or those preferring docker-compose:

1. **Navigate to Docker directory**:
   ```bash
   cd Docker
   ```

2. **Build and start services**:
   ```bash
   docker-compose up -d --build
   ```

3. **Verify container is running**:
   ```bash
   docker-compose ps
   ```

4. **View logs**:
   ```bash
   docker-compose logs
   ```

---

### Method 3: Manual Docker Commands

For maximum control, you can run Docker commands manually:

1. **Navigate to Docker directory**:
   ```bash
   cd Docker
   ```

2. **Build the image**:
   ```bash
   docker build -t immersive_webview_test .
   ```

3. **Run the container**:
   ```bash
   docker run -d \
     --name ImmersiveWebView \
     -p 4000:4000 \
     -e PORT=4000 \
     -v "$(pwd)/WebSite:/usr/local/apache2/htdocs" \
     --restart unless-stopped \
     immersive_webview_test
   ```

   **Windows (Command Prompt)**:
   ```cmd
   docker run -d --name ImmersiveWebView -p 4000:4000 -e PORT=4000 -v "%CD%\WebSite:/usr/local/apache2/htdocs" --restart unless-stopped immersive_webview_test
   ```

4. **Verify it's running**:
   ```bash
   docker ps
   ```

---

## Updating Web Content

### Method 1: Using update-docker.bat (Windows - Recommended)

The `update-docker.bat` script updates the website content in a running container.

#### What the Script Does

1. **Checks Docker Installation**
   - Verifies Docker is accessible

2. **Verifies Container Status**
   - Checks if "ImmersiveWebView" container exists and is running
   - Exits with error if container is not running

3. **Copies Updated Content**
   - Uses `docker cp` to copy all files from `WebSite/` to the running container
   - Updates `/usr/local/apache2/htdocs/` in the container

4. **Confirms Success**
   - Displays success message
   - Shows URL for testing

#### Running the Script

1. **Modify files in `Docker/WebSite/`**:
   - Edit `index.html`, `testpage.html`, etc.
   - Add new HTML files
   - Add images or other assets

2. **Run the update script**:
   ```bash
   update-docker.bat
   ```

3. **Verify update**:
   ```
   Updating ImmersiveWebView Test website content...
   Container is running. Updating website content...

   ===================================
     Content updated successfully!
   ===================================

   Your updated website is available at:
     http://localhost:4000

   The changes are now live in the running container.
   No restart required - refresh your browser to see updates.
   ```

4. **Refresh browser** to see changes

#### Script Source Code Analysis

```batch
@echo off
echo Updating ImmersiveWebView Test website content...

REM Check if Docker is running
docker --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Docker is not installed or not running!
    echo Please install Docker Desktop and make sure it's running.
    pause
    exit /b 1
)

REM Check if container exists and is running
docker ps --filter "name=ImmersiveWebView" --filter "status=running" | findstr ImmersiveWebView >nul
if %ERRORLEVEL% neq 0 (
    echo ERROR: Container 'ImmersiveWebView' is not running!
    echo Please run setup-docker.bat first to start the container.
    pause
    exit /b 1
)

echo Container is running. Updating website content...

REM Copy updated files from WebSite folder to running container
docker cp WebSite/. ImmersiveWebView:/usr/local/apache2/htdocs/

if %ERRORLEVEL% equ 0 (
    echo.
    echo ===================================
    echo   Content updated successfully!
    echo ===================================
    echo.
    echo Your updated website is available at:
    for /f "tokens=2 delims==" %%a in ('findstr SERVER_PORT .env') do set PORT=%%a
    if not defined PORT set PORT=4000
    echo   http://localhost:%PORT%
    echo.
    echo The changes are now live in the running container.
    echo No restart required - refresh your browser to see updates.
    echo.
) else (
    echo ERROR: Failed to update website content!
    echo Check the error messages above.
)

pause
```

**Key Features**:
- Validates container is running before updating
- Preserves container state (no restart needed)
- Instant updates visible on refresh
- Error handling

**Note**: Because the `WebSite/` directory is mounted as a volume, changes are actually reflected immediately without running this script. The script is useful for understanding the update process or if you're not using volume mounting.

---

### Method 2: Direct File Editing (When Using Volume Mount)

Since the `WebSite/` directory is mounted as a volume:

1. **Edit files directly** in `Docker/WebSite/`
2. **Save changes**
3. **Refresh browser** - changes appear immediately

No script or command needed! This is the fastest method for iterative development.

---

### Method 3: Docker CP Command (Manual)

To manually copy files to a running container:

```bash
docker cp Docker/WebSite/. ImmersiveWebView:/usr/local/apache2/htdocs/
```

---

## Accessing the Test Server

### From Your Computer

Open a web browser and navigate to:
```
http://localhost:4000
```

Or use the configured port from `.env`.

### From Android Emulator

Android emulators use a special IP address to access the host machine:

```
http://10.0.2.2:4000
```

Configure Immersive WebView to use this URL:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://10.0.2.2:4000"
```

### From Physical Android Device

Find your computer's local IP address and use it:

**Windows**:
```bash
ipconfig
```
Look for "IPv4 Address" (e.g., 192.168.1.100)

**Linux/Mac**:
```bash
ip addr
# or
ifconfig
```

Then access:
```
http://192.168.1.100:4000
```

**Important**: Ensure your device and computer are on the same network.

Configure Immersive WebView:
```bash
adb shell am broadcast -a android.app.action.IMMERSIVEWEBVIEW_SETUP_CHANGED --es url "http://192.168.1.100:4000"
```

---

## Managing the Container

### Check Container Status

```bash
docker ps
```

Look for container named "ImmersiveWebView".

### View Container Logs

```bash
docker logs ImmersiveWebView
```

For real-time logs:
```bash
docker logs -f ImmersiveWebView
```

### Stop Container

```bash
docker stop ImmersiveWebView
```

### Start Container

```bash
docker start ImmersiveWebView
```

### Restart Container

```bash
docker restart ImmersiveWebView
```

### Remove Container

```bash
docker stop ImmersiveWebView
docker rm ImmersiveWebView
```

### Remove Image

```bash
docker rmi immersive_webview_test
```

### Complete Cleanup

```bash
docker stop ImmersiveWebView
docker rm ImmersiveWebView
docker rmi immersive_webview_test
```

---

## Troubleshooting

### Docker Not Running

**Error**: `Docker is not installed or not running!`

**Solution**:
- Start Docker Desktop
- Wait for it to fully initialize (whale icon in system tray)
- Try command again

### Port Already in Use

**Error**: `Error starting userland proxy: listen tcp 0.0.0.0:4000: bind: address already in use`

**Solution 1** - Change port in `.env`:
```bash
SERVER_PORT=4001
```

**Solution 2** - Find and stop conflicting service:

**Windows**:
```cmd
netstat -ano | findstr :4000
taskkill /PID <process_id> /F
```

**Linux/Mac**:
```bash
lsof -i :4000
kill <process_id>
```

### Cannot Access from Android Device

**Issue**: Device can't connect to server

**Solutions**:
1. **Verify network connectivity**:
   - Ensure device and computer are on same Wi-Fi network
   - Ping computer from device (if possible)

2. **Check firewall**:
   - Windows Firewall may block incoming connections
   - Add exception for port 4000
   - Or temporarily disable firewall for testing

3. **Verify IP address**:
   - Ensure you're using correct computer IP
   - IP addresses can change (DHCP)

4. **Check port**:
   - Verify container is actually listening on 4000
   - `docker ps` should show `0.0.0.0:4000->4000/tcp`

### Container Exits Immediately

**Issue**: Container starts then immediately stops

**Solution**:
1. **Check logs**:
   ```bash
   docker logs ImmersiveWebView
   ```

2. **Common causes**:
   - Port already in use
   - Invalid configuration
   - Missing WebSite directory

3. **Rebuild image**:
   ```bash
   docker stop ImmersiveWebView
   docker rm ImmersiveWebView
   docker rmi immersive_webview_test
   ```
   Then run `setup-docker.bat` again

### Volume Mount Not Working

**Issue**: File changes not reflected in container

**Solution**:
1. **Verify volume mount**:
   ```bash
   docker inspect ImmersiveWebView
   ```
   Look for "Mounts" section

2. **Restart container**:
   ```bash
   docker restart ImmersiveWebView
   ```

3. **Recreate container with volume**:
   Run `setup-docker.bat` again

### Permission Denied Errors

**Issue**: Cannot read/write files in WebSite directory

**Windows Solution**:
- Run Command Prompt as Administrator

**Linux/Mac Solution**:
- Check file permissions: `ls -la Docker/WebSite`
- Fix ownership: `sudo chown -R $USER:$USER Docker/WebSite`

---

## Customizing the Web Server

### Changing the Port

1. **Edit `.env` file**:
   ```bash
   SERVER_PORT=8080
   ```

2. **Rebuild and restart**:
   ```bash
   setup-docker.bat
   ```

### Adding New Pages

1. **Create HTML file** in `Docker/WebSite/`:
   ```html
   <!-- newpage.html -->
   <!DOCTYPE html>
   <html>
   <head>
       <title>New Page</title>
   </head>
   <body>
       <h1>New Test Page</h1>
   </body>
   </html>
   ```

2. **Access immediately** (if using volume mount):
   ```
   http://localhost:4000/newpage.html
   ```

### Adding Images and Assets

1. **Copy files to `Docker/WebSite/`**:
   - Images: `logo.png`, `banner.jpg`
   - CSS: `styles.css`
   - JavaScript: `script.js`

2. **Reference in HTML**:
   ```html
   <img src="logo.png" alt="Logo">
   <link rel="stylesheet" href="styles.css">
   <script src="script.js"></script>
   ```

### Configuring Apache

To customize Apache configuration:

1. **Create custom httpd.conf**
2. **Update Dockerfile** to copy it
3. **Rebuild image**

---

## Best Practices

1. **Use Volume Mounts**: Always mount `WebSite/` directory for easy content updates
2. **Version Control**: Keep WebSite content in git
3. **Port Management**: Use `.env` file for port configuration
4. **Regular Cleanup**: Periodically remove unused images and containers
5. **Log Monitoring**: Check logs when troubleshooting issues
6. **Backup Content**: Keep backups of WebSite directory before major changes

---

## Related Documentation

- [Quickstart Guide](Quickstart-Guide.md) - Complete setup including Docker
- [Setup with Intent](Setup-with-Intent.md) - Configure app to use test server
- [Testing with Intent Receiver](Testing-with-Intent-Receiver.md) - Test intent handling and callbacks
- [Home](Home.md) - Main documentation hub

---

## Summary

The test web server provides a convenient way to develop and test Immersive WebView without requiring external hosting. Key advantages:

- **Fast Setup**: Automated scripts handle all configuration
- **Live Updates**: Volume mounting enables instant content changes
- **Portable**: Docker ensures consistency across environments
- **Isolated**: Runs in container without affecting host system
- **Configurable**: Easy port and content customization

For production deployments, consider using a proper web hosting solution or enterprise infrastructure.
