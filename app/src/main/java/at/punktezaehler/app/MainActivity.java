package at.punktezaehler.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends Activity {

    private static final String HOME = "file:///android_asset/index.html";
    private static final String ASSET_PREFIX = "file:///android_asset/";
    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    private static final int MAX_TEXT_CHARS = 100_000;

    private WebView web;
    private volatile boolean trustedPage = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0D3B66);
        web = new WebView(this);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        applyInsets(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);           // localStorage für Spielstand/Spielerlisten
        s.setAllowFileAccess(false);            // android_asset bleibt trotzdem erreichbar
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setGeolocationEnabled(false);
        s.setSupportMultipleWindows(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        WebView.setWebContentsDebuggingEnabled(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return handleNavigation(req.getUrl());
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                trustedPage = url != null && url.startsWith(ASSET_PREFIX);
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl(HOME);
    }

    /** Nur eigene Assets im WebView; https/WhatsApp-Links extern öffnen; alles andere blockieren. */
    private boolean handleNavigation(Uri u) {
        String url = u.toString();
        if (url.startsWith(ASSET_PREFIX)) return false;
        String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase();
        if (scheme.equals("https") || scheme.equals("whatsapp")) {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, u);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                startActivity(i);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Keine App zum Öffnen gefunden", Toast.LENGTH_SHORT).show();
            }
        }
        return true; // intent:, file:, content:, http: usw. werden nicht geladen
    }

    private void applyInsets(View root) {
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            int l, t, r, b;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()
                        | WindowInsets.Type.displayCutout());
                l = i.left; t = i.top; r = i.right; b = i.bottom;
            } else {
                l = ins.getSystemWindowInsetLeft(); t = ins.getSystemWindowInsetTop();
                r = ins.getSystemWindowInsetRight(); b = ins.getSystemWindowInsetBottom();
            }
            v.setPadding(l, t, r, b);
            return ins;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        web.evaluateJavascript("(window.pzBack&&window.pzBack())?'1':'0'", res -> {
            if (!"\"1\"".equals(res)) super.onBackPressed();
        });
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.removeJavascriptInterface("Android");
            web.destroy();
        }
        super.onDestroy();
    }

    /** Minimale Brücke zur Web-App: nur Teilen und Kopieren. */
    private class Bridge {
        @android.webkit.JavascriptInterface
        public void shareText(String text) {
            if (!trustedPage || text == null) return;
            final String t = text.length() > MAX_TEXT_CHARS ? text.substring(0, MAX_TEXT_CHARS) : text;
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, t);
                startActivity(Intent.createChooser(i, "Teilen"));
            });
        }

        @android.webkit.JavascriptInterface
        public void shareImage(String base64Png) {
            if (!trustedPage || base64Png == null) return;
            byte[] data;
            try {
                data = Base64.decode(base64Png, Base64.DEFAULT);
            } catch (IllegalArgumentException e) {
                return;
            }
            if (data.length == 0 || data.length > MAX_IMAGE_BYTES) return;
            // PNG-Signatur prüfen
            if (data.length < 8 || (data[0] & 0xFF) != 0x89 || data[1] != 'P' || data[2] != 'N' || data[3] != 'G') return;
            try {
                File dir = new File(getCacheDir(), "share");
                if (!dir.exists() && !dir.mkdirs()) return;
                File f = new File(dir, "statistik.png");
                try (FileOutputStream out = new FileOutputStream(f)) { out.write(data); }
                Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".files", f);
                runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("image/png");
                    i.putExtra(Intent.EXTRA_STREAM, uri);
                    i.setClipData(ClipData.newRawUri("statistik", uri));
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(i, "Statistik teilen"));
                });
            } catch (IOException | IllegalArgumentException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Bild konnte nicht erstellt werden", Toast.LENGTH_SHORT).show());
            }
        }

        /** Eigene installierte APK weitergeben (Quick Share, WhatsApp, Bluetooth …). */
        @android.webkit.JavascriptInterface
        public void shareApp() {
            if (!trustedPage) return;
            new Thread(() -> {
                try {
                    File src = new File(getApplicationInfo().sourceDir);
                    File dir = new File(getCacheDir(), "share");
                    if (!dir.exists() && !dir.mkdirs()) throw new IOException("cache");
                    File out = new File(dir, "Punktezaehler.apk");
                    java.nio.file.Files.copy(src.toPath(), out.toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".files", out);
                    runOnUiThread(() -> {
                        Intent i = new Intent(Intent.ACTION_SEND);
                        i.setType("application/vnd.android.package-archive");
                        i.putExtra(Intent.EXTRA_STREAM, uri);
                        i.setClipData(ClipData.newRawUri("Punktezaehler.apk", uri));
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(i, "App weitergeben"));
                    });
                } catch (IOException | IllegalArgumentException e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Weitergabe nicht möglich", Toast.LENGTH_SHORT).show());
                }
            }).start();
        }

        @android.webkit.JavascriptInterface
        public void copy(String text) {
            if (!trustedPage || text == null) return;
            final String t = text.length() > MAX_TEXT_CHARS ? text.substring(0, MAX_TEXT_CHARS) : text;
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Punktezähler", t));
                    Toast.makeText(MainActivity.this, "Kopiert", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
