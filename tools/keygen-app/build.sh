#!/bin/bash
# Baut den Blitzi Key-Generator als App: Android (APK) und Windows (EXE).
# Beide Apps enthalten nur tools/blitzi-keygen.html – KEINEN privaten Schlüssel.
# Der Schlüssel wird beim ersten Start in der App eingegeben und bleibt nur auf dem Gerät.
#
# Braucht: Java 17+, Python 3 mit Pillow, mono-mcs (+ libmono-system-windows-forms4.0-cil),
#         aapt, zipalign, apksigner, dalvik-exchange, android-sdk-platform-23 (alles per apt-get).
# Ausgabe: build/apps/Blitzi-Keygen.apk und build/apps/Blitzi-Keygen-Windows.zip
# App-Signierschlüssel (Android): build/app-signing/blitzi-keygen-app.p12 – gut aufheben,
# sonst lassen sich spätere Versionen nicht über die alte App installieren.
set -e
cd "$(dirname "$0")/../.."
ROOT=$(pwd)
T=tools/keygen-app
OUT="$ROOT/build/apps"
mkdir -p build/keygen-app/cls "$OUT" build/app-signing
cd build/keygen-app

# Android-Werkzeuge aus dem Ubuntu-Archiv:
#   apt-get install aapt zipalign apksigner dalvik-exchange android-sdk-platform-23
PLATFORM=/usr/lib/android-sdk/platforms/android-23/android.jar

# ---------- Android ----------
mkdir -p android/assets android/res/drawable-xxhdpi
python3 - "$ROOT" <<'PY'
import sys
from PIL import Image
root = sys.argv[1]
t = open(root + '/tools/blitzi-keygen.html', encoding='utf-8').read()
patch = '''<script>
// App-Version: Kopieren und Speichern über die Android-App (BlitziApp)
if (window.BlitziApp) {
  try { Object.defineProperty(navigator, 'clipboard', { value: { writeText: t => { BlitziApp.copy(t); return Promise.resolve(); } } }); } catch (e) {}
  download = function (name, text, type) { BlitziApp.save(name, type, text); };
}
</script>
</body>'''
i = t.rindex('</body>')
open('android/assets/index.html', 'w', encoding='utf-8').write(t[:i] + patch + t[i + 7:])
im = Image.open(root + '/src/main/resources/assets/blitziessentials/icon.png').convert('RGBA')
im.resize((192, 192), Image.NEAREST).save('android/res/drawable-xxhdpi/icon.png')
im.resize((256, 256), Image.NEAREST).save('icon.ico', sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
PY
javac -source 8 -target 8 -bootclasspath $PLATFORM -d cls "$ROOT/$T/android/src/de/blitzi/keygen/MainActivity.java"
dalvik-exchange --dex --min-sdk-version=24 --output=classes.dex cls
aapt package -f -M "$ROOT/$T/android/AndroidManifest.xml" -S android/res -A android/assets -I $PLATFORM \
    --min-sdk-version 24 --target-sdk-version 30 -F unsigned.apk
aapt add unsigned.apk classes.dex > /dev/null
zipalign -f -p 4 unsigned.apk aligned.apk
KS="$ROOT/build/app-signing/blitzi-keygen-app.p12"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storetype PKCS12 -storepass blitziapp -keypass blitziapp -alias blitzi \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Blitzi Keygen"
apksigner sign --ks "$KS" --ks-type PKCS12 --ks-pass pass:blitziapp --ks-key-alias blitzi \
    --v1-signing-enabled true --v2-signing-enabled true --v4-signing-enabled false --out "$OUT/Blitzi-Keygen.apk" aligned.apk
apksigner verify "$OUT/Blitzi-Keygen.apk"

# ---------- Windows ----------
cp "$ROOT/tools/blitzi-keygen.html" index.html
mcs -sdk:4.5 -target:winexe -platform:anycpu -optimize+ -win32icon:icon.ico -resource:index.html,index.html \
    -r:System.Windows.Forms.dll -out:"Blitzi Keygen.exe" "$ROOT/$T/windows/BlitziKeygen.cs"
python3 - "$OUT/Blitzi-Keygen-Windows.zip" "$ROOT/$T/LIES-MICH.txt" <<'PY'
import sys, zipfile
z = zipfile.ZipFile(sys.argv[1], 'w', zipfile.ZIP_DEFLATED)
z.write('Blitzi Keygen.exe', 'Blitzi Keygen/Blitzi Keygen.exe')
z.write(sys.argv[2], 'Blitzi Keygen/LIES-MICH.txt')
z.close()
PY
echo "fertig: build/apps/Blitzi-Keygen.apk  build/apps/Blitzi-Keygen-Windows.zip"
