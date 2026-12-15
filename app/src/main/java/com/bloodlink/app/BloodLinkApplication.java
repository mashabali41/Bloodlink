package com.bloodlink.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.bloodlink.app.utils.NotificationHelper;
import com.bloodlink.app.utils.PrefsManager;

import org.osmdroid.config.Configuration;

/**
 * Application entry point that initializes theme preference, notification channels,
 * and OpenStreetMap configuration before any Activity starts.
 */
public class BloodLinkApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        PrefsManager prefsManager = new PrefsManager(this);
        AppCompatDelegate.setDefaultNightMode(
                prefsManager.isDarkMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        NotificationHelper.createNotificationChannel(this);

        // Required by osmdroid tile servers to identify the client app
        Configuration.getInstance().load(
                this,
                getSharedPreferences(PrefsManager.PREFS_NAME, MODE_PRIVATE)
        );
        Configuration.getInstance().setUserAgentValue(getPackageName());
    }
}
