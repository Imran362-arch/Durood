package com.durood.reminder;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;\nimport android.os.Build;\nimport android.content.pm.PackageManager;
import android.provider.Settings;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        WebView web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "DuroodNative");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    public class Bridge {
        @JavascriptInterface public boolean getUnlockEnabled() {
            return getSharedPreferences("durood",0).getBoolean("unlock",true);
        }
        @JavascriptInterface public boolean getAppsEnabled() {
            return getSharedPreferences("durood",0).getBoolean("apps",true);
        }
        @JavascriptInterface public void setUnlockEnabled(boolean v) {
            getSharedPreferences("durood",0).edit().putBoolean("unlock",v).apply();
        }
        @JavascriptInterface public void setAppsEnabled(boolean v) {
            getSharedPreferences("durood",0).edit().putBoolean("apps",v).apply();
        }
        @JavascriptInterface public void play() {
            startService(new Intent(MainActivity.this,DuroodAudioService.class).setAction("PLAY"));
        }
        @JavascriptInterface public void stop() {
            startService(new Intent(MainActivity.this,DuroodAudioService.class).setAction("STOP"));
        }
        @JavascriptInterface public void accessibilitySettings() {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        }
    }
}
