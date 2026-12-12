package com.roxy.panel;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.os.Bundle;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.view.Window;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {
    private WebView web;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private volatile boolean destroyed = false;
    private static final String HOME = "file:///android_asset/index.html";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(0xff09090d); w.setNavigationBarColor(0xff09090d);
        web = new WebView(this);
        web.setBackgroundColor(0xff09090d);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setAllowFileAccessFromFileURLs(false);
        web.getSettings().setAllowUniversalAccessFromFileURLs(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.getSettings().setSupportMultipleWindows(false);
        web.getSettings().setGeolocationEnabled(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String u) { return true; }
            private WebResourceResponse check(String url) {
                if (HOME.equals(url)) return null;
                return new WebResourceResponse("text/plain", "UTF-8", 403, "Blocked", java.util.Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return check(r.getUrl().toString()); }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, String u) { return check(u); }
        });
        web.setWebChromeClient(new WebChromeClient());
        if (android.os.Build.VERSION.SDK_INT >= 35) web.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        web.addJavascriptInterface(new Bridge(), "RoxyNative");
        setContentView(web);
        web.loadUrl(HOME);
    }
    public class Bridge {
        @JavascriptInterface public String readSettings() { return getSharedPreferences("roxy", MODE_PRIVATE).getString("state", ""); }
        @JavascriptInterface public boolean writeSettings(String value) {
            if (value == null || value.length() > 65536) return false;
            return getSharedPreferences("roxy", MODE_PRIVATE).edit().putString("state", value).commit();
        }
        @JavascriptInterface public String stats() {
            JSONObject j = new JSONObject();
            try {
                ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
                ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo(); am.getMemoryInfo(m);
                BatteryManager b = (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
                DisplayMetrics dm = getResources().getDisplayMetrics();
                j.put("availableMb", m.availMem / 1048576L); j.put("totalMb", m.totalMem / 1048576L);
                int percent = b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (percent >= 0 && percent <= 100) j.put("battery", percent);
                j.put("density", dm.densityDpi);
                j.put("refresh", Math.round(getWindowManager().getDefaultDisplay().getRefreshRate()));
            } catch (Exception ignored) { }
            return j.toString();
        }
        @JavascriptInterface public void latency() {
            if (destroyed || !busy.compareAndSet(false, true)) return;
            try { executor.execute(() -> {
                long start = SystemClock.elapsedRealtime(); long ms = -1;
                try (Socket s = new Socket()) {
                    s.connect(new InetSocketAddress("1.1.1.1", 443), 3500);
                    ms = SystemClock.elapsedRealtime() - start;
                } catch (Exception ignored) { }
                finally { busy.set(false); }
                final long result = ms;
                runOnUiThread(() -> { if (!destroyed && web != null) web.evaluateJavascript("window.roxyLatency(" + result + ")", null); });
            }); } catch (java.util.concurrent.RejectedExecutionException ignored) { busy.set(false); }
        }
    }
    @Override protected void onPause() { if (web != null) { web.evaluateJavascript("window.roxyPause && window.roxyPause()", null); web.onPause(); } super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) { web.onResume(); web.evaluateJavascript("window.roxyResume && window.roxyResume()", null); } }
    @Override protected void onDestroy() { destroyed = true; executor.shutdownNow(); if (web != null) { web.removeJavascriptInterface("RoxyNative"); web.destroy(); web = null; } super.onDestroy(); }
}
