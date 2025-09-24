package com.zebra.simplewebview;

import android.app.Application;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;

public class MainApplication extends Application {

    private ManagedConfigurationReceiver managedConfigurationReceiver;

    @Override
    public void onCreate() {
        super.onCreate();

        // Register the managed configuration receiver dynamically
        managedConfigurationReceiver = new ManagedConfigurationReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.app.action.APPLICATION_RESTRICTIONS_CHANGED");

        // For Android 15+ (API 35+), use RECEIVER_EXPORTED flag for external MDM calls
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            registerReceiver(managedConfigurationReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            // For older versions, use standard registration
            registerReceiver(managedConfigurationReceiver, filter);
        }
    }

    @Override
    public void onTerminate() {
        super.onTerminate();

        // Unregister the receiver when app terminates
        if (managedConfigurationReceiver != null) {
            try {
                unregisterReceiver(managedConfigurationReceiver);
            } catch (IllegalArgumentException e) {
                // Receiver was already unregistered, ignore
            }
        }
    }
}