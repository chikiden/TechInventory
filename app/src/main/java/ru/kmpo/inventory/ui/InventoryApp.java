package ru.kmpo.inventory.ui;
import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
public class InventoryApp extends Application {
    @Override public void onCreate(){super.onCreate();AppCompatDelegate.setDefaultNightMode(getSharedPreferences("settings",MODE_PRIVATE).getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));}
}
