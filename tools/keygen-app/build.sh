#!/bin/bash
# Baut den Blitzi Key-Generator als App: Android (APK) und Windows (EXE).
# Beide Apps enthalten nur tools/blitzi-keygen.html – KEINEN privaten Schlüssel.
# Der Schlüssel wird beim ersten Start in der App eingegeben und bleibt nur auf dem Gerät.
#
# Braucht: Java 17+, Python 3 mit Pillow, mono-mcs (+ libmono-system-windows-forms4.0-cil), curl.
# Ausgabe: build/apps/Blitzi-Keygen.apk und build/apps/Blitzi-Keygen-Windows.zip
# App-Signierschlüssel (Android): build/app-signing/blitzi-keygen-app.p12 – gut aufheben,
# sonst lassen sich spätere Versionen nicht über die alte App installieren.
set -e
cd "$(dirname "$0")/../.."
ROOT=$(pwd)
T=tools/keygen-app
OUT="$ROOT/build/apps"
mkdir -p build/keygen-app/dl build/keygen-app/cls "$OUT" build/app-signing
cd build/keygen-app

# Werkzeuge (nur beim ersten Mal): android.jar zum Kompilieren, dx (Java -> Dalvik), apksig (Signieren)
[ -f dl/android.jar ] || curl -sSL -o dl/android.jar https://raw.githubusercontent.com/Sable/android-platforms/master/android-30/android.jar
[ -f dl/dx.jar ] || curl -sSL -o dl/dx.jar https://repo1.maven.org/maven2/com/jakewharton/android/repackaged/dalvik-dx/16.0.1/dalvik-dx-16.0.1.jar
[ -f dl/apksig.jar ] || curl -sSL -o dl/apksig.jar https://repo1.maven.org/maven2/com/android/tools/build/apksig/2.3.0/apksig-2.3.0.jar

# ---------- Android ----------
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
open('index_android.html', 'w', encoding='utf-8').write(t[:i] + patch + t[i + 7:])
im = Image.open(root + '/src/main/resources/assets/blitziessentials/icon.png').convert('RGBA')
im.resize((192, 192), Image.NEAREST).save('icon.png')
im.resize((256, 256), Image.NEAREST).save('icon.ico', sizes=[(16, 16), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
PY
javac -source 8 -target 8 -bootclasspath dl/android.jar -d cls "$ROOT/$T/android/src/de/blitzi/keygen/MainActivity.java"
java -cp dl/dx.jar com.android.dx.command.Main --dex --min-sdk-version=24 --output=classes.dex cls
python3 "$ROOT/$T/android/mkapk.py" classes.dex index_android.html icon.png unsigned.apk
KS="$ROOT/build/app-signing/blitzi-keygen-app.p12"
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storetype PKCS12 -storepass blitziapp -keypass blitziapp -alias blitzi \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Blitzi Keygen"
javac -cp dl/apksig.jar -d . "$ROOT/$T/android/Sign.java"
java --add-exports java.base/sun.security.x509=ALL-UNNAMED --add-exports java.base/sun.security.pkcs=ALL-UNNAMED \
    -cp dl/apksig.jar:. Sign unsigned.apk "$OUT/Blitzi-Keygen.apk" blitziapp "$KS"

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
