package com.zebra.immersivewebview;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

public class ContextInfoLogger {
    public static void logContext(Context context)
    {
        if(context == null)
            return;

        Log.i(Constants.TAG, "-------------------- App Context Log -------------------");
        Log.i(Constants.TAG, "Package Name: " + context.getPackageName());

        // Application Version Information
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            Log.i(Constants.TAG, "Version Code: " + packageInfo.versionCode);
            Log.i(Constants.TAG, "Version Name: " + packageInfo.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(Constants.TAG, "Failed to get package info", e);
        }

        // Build Configuration
        Log.i(Constants.TAG, "Build Type: " + (BuildConfig.DEBUG ? "DEBUG" : "RELEASE"));

        // Android API Information
        Log.i(Constants.TAG, "Android API Level: " + Build.VERSION.SDK_INT);
        Log.i(Constants.TAG, "Android Version: " + Build.VERSION.RELEASE);

        // Device Information
        Log.i(Constants.TAG, "Device Manufacturer: " + Build.MANUFACTURER);
        Log.i(Constants.TAG, "Device Model: " + Build.MODEL);
        Log.i(Constants.TAG, "Device Brand: " + Build.BRAND);
        Log.i(Constants.TAG, "Device Product: " + Build.PRODUCT);

        // Memory Information
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
            activityManager.getMemoryInfo(memoryInfo);

            long availableMB = memoryInfo.availMem / (1024 * 1024);
            long totalMB = memoryInfo.totalMem / (1024 * 1024);
            long usedMB = totalMB - availableMB;

            Log.i(Constants.TAG, "Memory - Available: " + availableMB + " MB");
            Log.i(Constants.TAG, "Memory - Total: " + totalMB + " MB");
            Log.i(Constants.TAG, "Memory - Used: " + usedMB + " MB");
            Log.i(Constants.TAG, "Memory - Low Memory: " + memoryInfo.lowMemory);
            Log.i(Constants.TAG, "Memory - Threshold: " + (memoryInfo.threshold / (1024 * 1024)) + " MB");
        }

        // Runtime Memory (Java Heap)
        Runtime runtime = Runtime.getRuntime();
        long maxMemoryMB = runtime.maxMemory() / (1024 * 1024);
        long totalMemoryMB = runtime.totalMemory() / (1024 * 1024);
        long freeMemoryMB = runtime.freeMemory() / (1024 * 1024);
        long usedMemoryMB = totalMemoryMB - freeMemoryMB;

        Log.i(Constants.TAG, "Heap - Max: " + maxMemoryMB + " MB");
        Log.i(Constants.TAG, "Heap - Total: " + totalMemoryMB + " MB");
        Log.i(Constants.TAG, "Heap - Used: " + usedMemoryMB + " MB");
        Log.i(Constants.TAG, "Heap - Free: " + freeMemoryMB + " MB");

        // Call Stack Information
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        Log.i(Constants.TAG, "Call Stack Depth: " + stackTrace.length);
        Log.i(Constants.TAG, "Call Stack (last 10 frames):");

        // Log the last 10 stack frames (excluding getStackTrace and logContext itself)
        int startIndex = 3; // Skip getStackTrace, logContext, and the immediate caller
        int endIndex = Math.min(startIndex + 10, stackTrace.length);
        for (int i = startIndex; i < endIndex; i++) {
            Log.i(Constants.TAG, "  at " + stackTrace[i].toString());
        }

        Log.i(Constants.TAG, "--------------------------------------------------------");
    }
}
