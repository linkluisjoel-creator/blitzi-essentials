package de.blitzi.keygen;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;

/**
 * Blitzi Key-Generator als Android-App: zeigt den Keygen (assets/index.html) in einer WebView.
 * Der private Schlüssel steckt NICHT in der App – er wird beim ersten Start eingegeben
 * und nur im Speicher der App auf diesem Handy gehalten (localStorage).
 *
 * Falls etwas schiefgeht, zeigt die App die Fehlermeldung an (statt einfach zu schließen),
 * damit man sie kopieren und weitergeben kann.
 */
public class MainActivity extends Activity {
    private static final int SAVE = 7;
    private static final String PREFS = "blitzi", CRASH = "crash";
    private WebView web;
    private String pendingText;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        installCrashHandler();
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        String last = p.getString(CRASH, null);
        if (last != null) {
            p.edit().remove(CRASH).commit();
            showError(last);
            return;
        }
        try {
            startWeb(state);
        } catch (Throwable t) {
            showError(trace(t));
        }
    }

    private void startWeb(Bundle state) {
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(22, 15, 32));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("file:")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient()); // für confirm()-Abfragen
        web.addJavascriptInterface(new Bridge(this), "BlitziApp");
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    /** Merkt sich einen Absturz, damit er beim nächsten Start angezeigt wird. */
    private void installCrashHandler() {
        final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread th, Throwable e) {
                try {
                    getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(CRASH, trace(e)).commit();
                } catch (Throwable ignored) { }
                if (old != null) old.uncaughtException(th, e);
            }
        });
    }

    private static String trace(Throwable t) {
        StringWriter w = new StringWriter();
        t.printStackTrace(new PrintWriter(w));
        return w.toString();
    }

    /** Einfache Fehlerseite mit Kopieren-Knopf. */
    private void showError(final String text) {
        Log.e("BlitziKeygen", text);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 60, 40, 40);
        box.setBackgroundColor(Color.rgb(22, 15, 32));
        TextView title = new TextView(this);
        title.setText("Blitzi Keygen: Fehler beim Start\nBitte \"Kopieren\" drücken und den Text an Claude schicken.");
        title.setTextColor(Color.rgb(255, 111, 181));
        title.setTextSize(17);
        box.addView(title);
        Button copy = new Button(this);
        copy.setText("Kopieren");
        copy.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Fehler", text));
                Toast.makeText(MainActivity.this, "Kopiert", Toast.LENGTH_SHORT).show();
            }
        });
        box.addView(copy);
        Button again = new Button(this);
        again.setText("Nochmal versuchen");
        again.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { recreate(); }
        });
        box.addView(again);
        TextView body = new TextView(this);
        body.setText(text);
        body.setTextColor(Color.WHITE);
        body.setTextSize(12);
        body.setTextIsSelectable(true);
        ScrollView sv = new ScrollView(this);
        sv.addView(body);
        box.addView(sv);
        setContentView(box);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    void saveFile(String name, String mime, String text) {
        pendingText = text;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType(mime);
        i.putExtra(Intent.EXTRA_TITLE, name);
        try { startActivityForResult(i, SAVE); }
        catch (Exception e) { Toast.makeText(this, "Speichern geht hier nicht", Toast.LENGTH_LONG).show(); }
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

    /** Wird aus JavaScript aufgerufen: Kopieren und Dateien speichern. */
    public static class Bridge {
        private final MainActivity a;

        Bridge(MainActivity a) { this.a = a; }

        @JavascriptInterface
        public void copy(final String text) {
            a.runOnUiThread(new Runnable() {
                public void run() {
                    ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("Blitzi", text));
                }
            });
        }

        @JavascriptInterface
        public void save(final String name, final String mime, final String text) {
            a.runOnUiThread(new Runnable() {
                public void run() { a.saveFile(name, mime, text); }
            });
        }
    }
}
