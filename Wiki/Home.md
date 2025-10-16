# Immersive WebView

Welcome to the documentation for **Immersive WebView**, an Android application designed to provide a fully immersive web browsing experience with support for intent schemes and enterprise configuration capabilities.

## Overview

Immersive WebView is a specialized Android application that displays web content in a distraction-free, fullscreen environment. It's designed for kiosk deployments, digital signage, dedicated web applications, and enterprise environments where a focused browsing experience is essential.

## Main Functionalities

### Immersive Experience
- **Full immersive mode** with no system UI elements (status bar, navigation bar)
- **No toolbars or browser chrome** - pure content display
- Perfect for kiosk mode and dedicated device deployments

### Intent Scheme Support
- **intent:// scheme support** for advanced web-to-app communication
- **Custom link registration** - can handle specific URL patterns
- **Deep linking support** via custom path prefixes (`/applinks/`)
- Can be **set as default browser** for HTTP/HTTPS links

### Customizable Display
- **Text zoom customizable** - adjust text size from 50% to 200%
- **Default page customizable** - set any URL as the startup page
- **URL search/replace functionality** - useful for DNS-less environments where domain names need to be replaced with static IP addresses

### Configuration Options
- **Managed Configuration support** - enterprise administrators can remotely configure app settings
- **Intent-based configuration** - settings can be changed via broadcast intents
- **Dynamic shortcut creation** - create home screen shortcuts with custom URLs and settings via intents

## Table of Contents

### 1. [Quickstart Guide](Quickstart-Guide.md)
Learn how to install the application and get started quickly with basic configuration.

### 2. [Managed Configuration](Managed-Configuration.md)
Comprehensive guide to all managed configuration parameters available for enterprise deployment and EMM/MDM systems.

### 3. [Setup with Intent](Setup-with-Intent.md)
Details about the `SetupConfigurationReceiver` and how to configure the application using broadcast intents, including ADB command examples.

### 4. [Create Shortcut with Intent](Create-Shortcut-with-Intent.md)
Complete documentation for the `ShortcutCreatorReceiver` that allows dynamic creation of home screen shortcuts with custom settings.

### 5. [Running the Test Web Server](Running-the-Test-WebServer.md)
Complete guide to setting up and using the Docker-based test web server, including detailed explanations of the setup and update scripts.

### 6. [Testing with the Intent Receiver Application](Testing-with-Intent-Receiver.md)
Learn how to test ImmersiveWebView's intent handling and callback functionality using Deep Link Mode and Browser Mode with the Intent Receiver test application.

## Quick Links

- **Repository**: [GitHub - ImmersiveWebView](https://github.com/ltrudu/ImmersiveWebView)
- **Target Platform**: Android 10+ (API 29+)
- **License**: Check repository for license information

## Getting Started

If you're new to Immersive WebView, we recommend starting with the [Quickstart Guide](Quickstart-Guide.md) to get the application up and running quickly.

For enterprise deployments, review the [Managed Configuration](Managed-Configuration.md) documentation to understand all available configuration options.
