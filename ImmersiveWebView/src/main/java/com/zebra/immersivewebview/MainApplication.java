package com.zebra.immersivewebview;

import android.app.Application;
import android.content.IntentFilter;

import androidx.core.content.ContextCompat;

public class MainApplication extends Application {

    private ManagedConfigurationReceiver managedConfigurationReceiver;
    private SetupConfigurationReceiver setupConfigurationReceiver;
    private ShortCutCreatorReceiver shortCutCreatorReceiver;

    @Override
    public void onCreate() {
        super.onCreate();

        // Register the managed configuration receiver dynamically
        managedConfigurationReceiver = new ManagedConfigurationReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Constants.MANAGED_CONFIGURATION_RECEIVER_ACTION);

        // Use ContextCompat for proper compatibility across all Android versions
        ContextCompat.registerReceiver(this, managedConfigurationReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);

        setupConfigurationReceiver = new SetupConfigurationReceiver();
        IntentFilter setupFilter = new IntentFilter();
        setupFilter.addAction(Constants.SETUP_RECEIVER_ACTION);

        ContextCompat.registerReceiver(this, setupConfigurationReceiver, setupFilter, ContextCompat.RECEIVER_EXPORTED);

        shortCutCreatorReceiver = new ShortCutCreatorReceiver();
        IntentFilter shortcutFilter = new IntentFilter();
        shortcutFilter.addAction(Constants.SHORTCUT_RECEIVER_ACTION);

        ContextCompat.registerReceiver(this, shortCutCreatorReceiver, shortcutFilter, ContextCompat.RECEIVER_EXPORTED);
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

        // Unregister the receiver when app terminates
        if (setupConfigurationReceiver != null) {
            try {
                unregisterReceiver(setupConfigurationReceiver);
            } catch (IllegalArgumentException e) {
                // Receiver was already unregistered, ignore
            }
        }
        // Unregister the receiver when app terminates
        if (shortCutCreatorReceiver != null) {
            try {
                unregisterReceiver(shortCutCreatorReceiver);
            } catch (IllegalArgumentException e) {
                // Receiver was already unregistered, ignore
            }
        }
    }
}