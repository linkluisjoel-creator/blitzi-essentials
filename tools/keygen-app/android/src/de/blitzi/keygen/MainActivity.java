package de.blitzi.keygen;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * Blitzi Key-Generator als Android-App: zeigt den Keygen (assets/index.html) in einer WebView.
 * Der private Schlüssel steckt NICHT in der App – er wird beim ersten Start eingegeben
 * und nur im Speicher der App auf diesem Handy gehalten (localStorage).
 */
public class MainActivity extends Activity {
    private static final int SAVE = 7;
    private WebView web;
    private String pendingText;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(22, 15, 32));
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(22, 15, 32));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("file:")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient()); // für confirm()-Abfragen
        web.addJavascriptInterface(new Bridge(), "BlitziApp");
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    /** Wird aus JavaScript aufgerufen: Kopieren und Dateien speichern. */
    private class Bridge {
        @JavascriptInterface
        public void copy(final String text) {
            runOnUiThread(new Runnable() {
                public void run() {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("Blitzi", text));
                }
            });
        }

        @JavascriptInterface
        public void save(final String name, final String mime, final String text) {
            runOnUiThread(new Runnable() {
                public void run() {
                    pendingText = text;
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType(mime);
                    i.putExtra(Intent.EXTRA_TITLE, name);
                    try { startActivityForResult(i, SAVE); }
                    catch (Exception e) { Toast.makeText(MainActivity.this, "Speichern geht hier nicht", Toast.LENGTH_LONG).show(); }
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != SAVE || res != RESULT_OK || data == null || data.getData() == null || pendingText == null) return;
        try {
            OutputStream o = getContentResolver().openOutputStream(data.getData());
            o.write(pendingText.getBytes(Charset.forName("UTF-8")));
            o.close();
            Toast.makeText(this, "Gespeichert", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Fehler beim Speichern", Toast.LENGTH_LONG).show();
        }
        pendingText = null;
    }
}
