# Pack Studio

Handy-App zum Erstellen von Minecraft Texture Packs (Java `.zip` und Bedrock `.mcpack`). Alles läuft auf dem Gerät.

- `web/` ist die ganze App (HTML/CSS/JS, kein Build-Schritt). Zum Testen im Browser: `python3 -m http.server -d packstudio/web`
  - `art.js` eigene Vorlagen und Katalog (deutsche Namen, Java- und Bedrock-Pfade)
  - `fx.js` Umfärben, „Realistisch“ (64er-Texturen), Effekte, PNG lesen/schreiben
  - `view3d.js` 3D-Welt mit Sonne und Schatten, Ansicht „Im Spiel“ (WebGL2)
  - `packs.js` Speicher, Extras, Import und Export
  - `app.js` Oberfläche
- `android/` ist die Android-Hülle (WebView, ab Android 10). Sie nimmt `web/` direkt als Assets.

APK bauen (braucht das Android SDK 35): `cd packstudio/android && gradle assembleRelease`
mit `PACKSTUDIO_KEYSTORE` (Pfad) und `PACKSTUDIO_PASS`. Der Schlüssel gehört **nie** ins Repository; Updates
lassen sich nur installieren, wenn sie mit demselben Schlüssel signiert sind.

Es sind keine Mojang-Texturen enthalten. Die Originale lädt die App auf Wunsch direkt von Mojang aufs Gerät.
Schriften: Pixelify Sans und Figtree (SIL Open Font License). ZIP: fflate (MIT).
