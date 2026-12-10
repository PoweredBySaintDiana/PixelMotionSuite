package dev.pixelsuite;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.provider.Settings;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import dev.pixelmotion.a10.recents.AppPickerActivity;
import dev.pixelmotion.a10.recents.DockSelectionStore;
import dev.pixelambient.aod.AodControls;
import dev.pixelsuite.network.NetworkTileService;
import dev.pixelsuite.location.LocationStatusProvider;
import org.json.JSONObject;
import java.lang.ref.WeakReference;
import java.util.Map;

public final class SettingsActivity extends Activity {
    private static final String ASSET_ROOT = "file:///android_asset/";
    private static volatile WeakReference<SettingsActivity> active = new WeakReference<>(null);
    private WebView webView;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        active = new WeakReference<>(this);
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (BuildCompat.isAtLeastM()) {
            int color = night == Configuration.UI_MODE_NIGHT_YES ? 0xff151a18 : 0xfff4f7f5;
            getWindow().setStatusBarColor(color);
            getWindow().setNavigationBarColor(color);
            int flags = getWindow().getDecorView().getSystemUiVisibility() & ~(0x2000 | 0x10);
            if (night != Configuration.UI_MODE_NIGHT_YES) flags |= 0x2000 | 0x10;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setBlockNetworkLoads(true);
        webView.setBackgroundColor(0xfff4f7f5);
        webView.addJavascriptInterface(new Bridge(), "PixelSuite");
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (request.isForMainFrame() && ("https://github.com/PoweredBySaintDiana/PixelMotionSuite".equals(url)
                        || "https://www.coolapk.com/u/39629892".equals(url))) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, request.getUrl()).addCategory(Intent.CATEGORY_BROWSABLE));
                    } catch (ActivityNotFoundException e) {
                        Toast.makeText(SettingsActivity.this, "没有可打开此链接的应用", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return !allowed(url);
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !allowed(url);
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
                return allowed(url) ? null : new WebResourceResponse("text/plain", "UTF-8", null);
            }

        });
        setContentView(webView, new ViewGroup.LayoutParams(-1, -1));
        webView.loadUrl(ASSET_ROOT + "suite/index.html");
    }

    private static boolean allowed(String url) {
        if (url == null || !url.startsWith(ASSET_ROOT)) return false;
        String path = url.substring(ASSET_ROOT.length());
        return !path.startsWith("/") && !path.contains("..") && !path.contains(":");
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        active = new WeakReference<>(this);
        if (webView != null && allowed(webView.getUrl()))
            webView.evaluateJavascript("window.onPixelScopeRestartState && window.onPixelScopeRestartState("
                    + ScopeRestarter.busy() + ")", null);
    }

    @Override protected void onDestroy() {
        if (active.get() == this) active.clear();
        if (webView != null) {
            webView.removeJavascriptInterface("PixelSuite");
            webView.stopLoading();
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private final class Bridge {
        @JavascriptInterface public boolean isScopeRestarting() { return ScopeRestarter.busy(); }

        @JavascriptInterface public String restartScope(String target) {
            return ScopeRestarter.request(target, SettingsActivity::restartFinished);
        }

        @JavascriptInterface public String readSettings() {
            SharedPreferences preferences = ModulePreferences.features(SettingsActivity.this, false);
            Map<String, ?> values = preferences.getAll();
            Bundle ambient = AodControls.request(SettingsActivity.this, AodControls.READ, false);
            return "{"
                    + pair(FeatureConfig.MOTION_ICON, preferences.getBoolean(FeatureConfig.MOTION_ICON, true)) + ","
                    + pair(FeatureConfig.MOTION_CONTENT_SCALE, preferences.getBoolean(FeatureConfig.MOTION_CONTENT_SCALE, true)) + ","
                    + pair(FeatureConfig.MOTION_WALLPAPER, preferences.getBoolean(FeatureConfig.MOTION_WALLPAPER, true)) + ","
                    + pair(FeatureConfig.SPLASH_LAYERS, preferences.getBoolean(FeatureConfig.SPLASH_LAYERS, true)) + ","
                    + pair(FeatureConfig.MOTION_WORKSPACE, preferences.getBoolean(FeatureConfig.MOTION_WORKSPACE, true)) + ","
                    + "\"" + FeatureConfig.MOTION_WORKSPACE_MIN_DP + "\":"
                    + FeatureConfig.workspaceMinDp(preferences.getAll().get(FeatureConfig.MOTION_WORKSPACE_MIN_DP)) + ","
                    + pair(FeatureConfig.MOTION_PAGE, preferences.getBoolean(FeatureConfig.MOTION_PAGE, true)) + ","
                    + pair(FeatureConfig.CLASSIC_BACK, preferences.getBoolean(FeatureConfig.CLASSIC_BACK, true)) + ","
                    + pair(FeatureConfig.CLASSIC_STATUS, preferences.getBoolean(FeatureConfig.CLASSIC_STATUS, true)) + ","
                    + pair(FeatureConfig.CLASSIC_TILE_ICONS, preferences.getBoolean(FeatureConfig.CLASSIC_TILE_ICONS, false)) + ","
                    + pair(FeatureConfig.CLASSIC_NAVIGATION, preferences.getBoolean(FeatureConfig.CLASSIC_NAVIGATION, true)) + ","
                    + pair(FeatureConfig.CLASSIC_CLOCK, preferences.getBoolean(FeatureConfig.CLASSIC_CLOCK, true)) + ","
                    + pair(FeatureConfig.CLASSIC_ASSIST, preferences.getBoolean(FeatureConfig.CLASSIC_ASSIST, true)) + ","
                    + pair(FeatureConfig.CLASSIC_ROUNDING, preferences.getBoolean(FeatureConfig.CLASSIC_ROUNDING, true)) + ","
                    + "\"" + FeatureConfig.CORNER_RADIUS_DP + "\":"
                    + FeatureConfig.cornerRadiusDp(values.get(FeatureConfig.CORNER_RADIUS_DP)) + ","
                    + "\"" + FeatureConfig.LAUNCHER_ICON_RADIUS_DP + "\":"
                    + FeatureConfig.launcherIconRadiusDp(values) + ","
                    + "\"" + FeatureConfig.PORTRAIT_VOLUME_OFFSET_DP + "\":"
                    + FeatureConfig.portraitVolumeOffsetDp(preferences.getAll().get(FeatureConfig.PORTRAIT_VOLUME_OFFSET_DP)) + ","
                    + "\"" + FeatureConfig.PORTRAIT_VOLUME_LENGTH_DP + "\":"
                    + FeatureConfig.portraitVolumeLengthDp(preferences.getAll().get(FeatureConfig.PORTRAIT_VOLUME_LENGTH_DP)) + ","
                    + pair(FeatureConfig.GOOGLE_BLUE_THEME, preferences.getBoolean(FeatureConfig.GOOGLE_BLUE_THEME, true)) + ","
                    + pair(FeatureConfig.GOOGLE_CELL_LOCATION, preferences.getBoolean(FeatureConfig.GOOGLE_CELL_LOCATION, false)) + ","
                    + pair(FeatureConfig.RECENTS_DOCK, preferences.getBoolean(FeatureConfig.RECENTS_DOCK, true)) + ","
                    + pair(FeatureConfig.RECENTS_FLOAT, preferences.getBoolean(FeatureConfig.RECENTS_FLOAT, true)) + ","
                    + pair(FeatureConfig.AOD_RESTORE, ambient.getBoolean(AodControls.WALLPAPER)) + ","
                    + pair(FeatureConfig.AOD_VISIBILITY, ambient.getBoolean(AodControls.SHADE, true)) + ","
                    + pair(FeatureConfig.AOD_GAIN, ambient.getBoolean(AodControls.GAIN, true)) + ","
                    + "\"recents_custom_apps\":" + DockSelectionStore.isEnabled(SettingsActivity.this) + ","
                    + "\"ambient_status\":\"" + ambient.getString("status", "unavailable") + "\"}";
        }

        @JavascriptInterface public String setFeature(String key, boolean enabled) {
            if (FeatureConfig.AOD_RESTORE.equals(key) || FeatureConfig.AOD_VISIBILITY.equals(key) || FeatureConfig.AOD_GAIN.equals(key)) {
                return AodControls.request(SettingsActivity.this, FeatureConfig.AOD_RESTORE.equals(key)
                        ? AodControls.WALLPAPER : FeatureConfig.AOD_GAIN.equals(key) ? AodControls.GAIN : AodControls.SHADE, enabled).getString("status", "unavailable");
            }
            if (!FeatureConfig.isMotionKey(key)) return "invalid";
            try {
                return ModulePreferences.features(SettingsActivity.this, true).edit()
                        .putBoolean(key, enabled).commit() ? "saved" : "failed";
            } catch (SecurityException unavailable) {
                return "sharing_unavailable";
            } catch (RuntimeException failure) {
                return "failed";
            }
        }

        @JavascriptInterface public String setWorkspaceMinimum(int dp) {
            if (dp < FeatureConfig.WORKSPACE_MIN_DP || dp > FeatureConfig.WORKSPACE_MAX_DP) return "invalid";
            try {
                return ModulePreferences.features(SettingsActivity.this, true).edit()
                        .putInt(FeatureConfig.MOTION_WORKSPACE_MIN_DP, dp).commit() ? "saved" : "failed";
            } catch (SecurityException unavailable) {
                return "sharing_unavailable";
            } catch (RuntimeException failure) {
                return "failed";
            }
        }

        @JavascriptInterface public String setCornerRadius(int dp) {
            if (!FeatureConfig.validCornerRadius(dp)) return "invalid";
            return saveInteger(FeatureConfig.CORNER_RADIUS_DP, dp);
        }

        @JavascriptInterface public String setLauncherIconRadius(int dp) {
            if (!FeatureConfig.validCornerRadius(dp)) return "invalid";
            return saveInteger(FeatureConfig.LAUNCHER_ICON_RADIUS_DP, dp);
        }

        @JavascriptInterface public String setPortraitVolumeOffset(int dp) {
            if (!FeatureConfig.validPortraitVolumeOffset(dp)) return "invalid";
            return saveInteger(FeatureConfig.PORTRAIT_VOLUME_OFFSET_DP, dp);
        }

        @JavascriptInterface public String setPortraitVolumeLength(int dp) {
            if (!FeatureConfig.validPortraitVolumeLength(dp)) return "invalid";
            return saveInteger(FeatureConfig.PORTRAIT_VOLUME_LENGTH_DP, dp);
        }

        @JavascriptInterface public String setPortraitVolume(int offsetDp, int lengthDp) {
            if (!FeatureConfig.validPortraitVolumeOffset(offsetDp)
                    || !FeatureConfig.validPortraitVolumeLength(lengthDp)) return "invalid";
            try {
                return ModulePreferences.features(SettingsActivity.this, true).edit()
                        .putInt(FeatureConfig.PORTRAIT_VOLUME_OFFSET_DP, offsetDp)
                        .putInt(FeatureConfig.PORTRAIT_VOLUME_LENGTH_DP, lengthDp)
                        .commit() ? "saved" : "failed";
            } catch (SecurityException unavailable) {
                return "sharing_unavailable";
            } catch (RuntimeException failure) {
                return "failed";
            }
        }

        private String saveInteger(String key, int value) {
            try {
                SharedPreferences preferences = ModulePreferences.features(SettingsActivity.this, true);
                synchronized (preferences) {
                    SharedPreferences.Editor editor = preferences.edit();
                    if (FeatureConfig.CORNER_RADIUS_DP.equals(key)) {
                        // Preserve the previous icon radius when upgrading from a shared setting.
                        editor.putInt(FeatureConfig.LAUNCHER_ICON_RADIUS_DP,
                                FeatureConfig.launcherIconRadiusDp(preferences.getAll()));
                    }
                    return editor.putInt(key, value).commit() ? "saved" : "failed";
                }
            } catch (SecurityException unavailable) {
                return "sharing_unavailable";
            } catch (RuntimeException failure) {
                return "failed";
            }
        }

        @JavascriptInterface public boolean setCustomAppsEnabled(boolean enabled) {
            try {
                DockSelectionStore.setEnabled(SettingsActivity.this, enabled);
                return true;
            } catch (Throwable failure) { return false; }
        }

        @JavascriptInterface public void openAppPicker() {
            runOnUiThread(() -> startActivity(new Intent(SettingsActivity.this, AppPickerActivity.class)));
        }

        @JavascriptInterface public void addNetworkTile() {
            runOnUiThread(() -> {
                try {
                    int drawable = getResources().getIdentifier("pixel_network", "drawable", getPackageName());
                    getSystemService(StatusBarManager.class).requestAddTileService(
                            new ComponentName(SettingsActivity.this, NetworkTileService.class), "网络模式",
                            Icon.createWithResource(SettingsActivity.this, drawable), getMainExecutor(), result -> {
                                String message = result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ? "已添加网络模式磁贴"
                                        : result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ? "磁贴已存在，可在控制中心查看"
                                        : "可在控制中心编辑界面添加网络模式磁贴";
                                Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_LONG).show();
                            });
                } catch (RuntimeException error) {
                    Toast.makeText(SettingsActivity.this, "请在控制中心编辑界面添加网络模式磁贴", Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface public void openNetworkSettings() {
            runOnUiThread(() -> {
                try { startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)); }
                catch (ActivityNotFoundException error) {
                    Toast.makeText(SettingsActivity.this, "请从系统设置打开移动网络", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface public String readLocationStatus() {
            try {
                Bundle state = getContentResolver().call(Uri.parse(LocationStatusProvider.URI), "status", null, null);
                int boot = Settings.Global.getInt(getContentResolver(), Settings.Global.BOOT_COUNT, -1);
                long version = getPackageManager().getPackageInfo("com.google.android.gms", 0).getLongVersionCode();
                JSONObject json = new JSONObject();
                json.put("supported", version == 264632035L || version == 264831035L);
                boolean current = state != null && state.getInt("boot", -2) == boot;
                json.put("state", current
                        ? state.getString("state", "NOT_INJECTED") : "NOT_INJECTED");
                json.put("reason", current ? state.getString("reason", "none") : "none");
                return json.toString();
            } catch (Exception error) { return "{\"state\":\"UNAVAILABLE\",\"supported\":false}"; }
        }

        private String pair(String key, boolean value) {
            return "\"" + key + "\":" + value;
        }
    }

    private static void restartFinished(String scope, String result) {
        SettingsActivity current = active.get();
        if (current == null) return;
        current.runOnUiThread(() -> {
            SettingsActivity visible = active.get();
            if (visible == null || visible.isDestroyed() || visible.webView == null || !allowed(visible.webView.getUrl())) return;
            visible.webView.evaluateJavascript("window.onPixelScopeRestarted && window.onPixelScopeRestarted("
                    + JSONObject.quote(scope) + "," + JSONObject.quote(result) + ")", null);
        });
    }

    private static final class BuildCompat {
        static boolean isAtLeastM() { return android.os.Build.VERSION.SDK_INT >= 23; }
    }
}
