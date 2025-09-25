package com.zebra.simplewebview;

import android.app.Application;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import androidx.core.content.ContextCompat;

public class MainApplication extends Application {

    private ManagedConfigurationReceiver managedConfigurationReceiver;

    @Override
    public void onCreate() {
        super.onCreate();

        // Register the managed configuration receiver dynamically
        managedConfigurationReceiver = new ManagedConfigurationReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.app.action.APPLICATION_RESTRICTIONS_CHANGED");

        // Use ContextCompat for proper compatibility across all Android versions
        ContextCompat.registerReceiver(this, managedConfigurationReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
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