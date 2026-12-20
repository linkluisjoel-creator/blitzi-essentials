# Blitzi Essentials

Clientseitige Fabric-Mod für **Minecraft 1.21.11**.
Mod-ID: `blitziessentials` · Taste **M** öffnet das Hauptmenü (änderbar unter Optionen → Steuerung → Tastenbelegung → „Blitzi Essentials“).

## Funktionen
- **Hauptmenü (Hub)** mit einem Button pro Funktion. Neue Funktionen trägst du in `hub/HubCategories.java` ein.
- **Slot Lock**: Inventar-Slots (Hotbar 1–9 und das normale Inventar) sperren.
  - Ein gesperrtes Item lässt sich weder mit Q noch mit Strg+Q droppen und auch nicht, indem man es aufnimmt und außerhalb des Fensters klickt.
  - Verschieben geht ganz normal (Klicken, Shift-Klick, Zifferntasten).
  - Im offenen Inventar: **zweimal schnell Q** über dem Item → wird doch gedroppt (Zeitfenster 150–1000 ms einstellbar).
- Einstellungen werden in `config/blitziessentials.json` gespeichert.

## Bauen (die .jar erzeugen)
1. **Java 21 (JDK)** installieren, z. B. von https://adoptium.net (Temurin 21, „JDK“ auswählen).
   Prüfen im Terminal: `java -version` → muss `21` anzeigen.
2. Diesen Projektordner irgendwo entpacken, z. B. `C:\Mods\blitziessentials`.
3. Terminal im Projektordner öffnen
   (Windows: im Explorer in die Adresszeile `cmd` tippen und Enter drücken).
4. Bauen:
   - Windows: `gradlew.bat build`
   - macOS/Linux: `./gradlew build`

   Beim ersten Mal lädt Gradle Minecraft, Fabric und alle Bibliotheken herunter (dauert ein paar Minuten).
   Am Ende steht `BUILD SUCCESSFUL`.
5. Die fertige Mod liegt in **`build/libs/blitziessentials-1.0.0.jar`**.

## Installieren
1. Fabric Loader für 1.21.11 installieren (https://fabricmc.net/use/installer/).
2. **Fabric API** für 1.21.11 herunterladen (Modrinth oder CurseForge).
3. Beide `.jar`-Dateien (Fabric API + blitziessentials) in den Ordner `.minecraft/mods` kopieren.
4. Minecraft mit dem Fabric-Profil starten.

## Testen ohne Installation (optional)
`gradlew.bat runClient` (bzw. `./gradlew runClient`) startet ein Test-Minecraft mit der Mod.

## Projektstruktur
```
build.gradle, settings.gradle, gradle.properties   Build-Konfiguration (Versionen)
src/main/resources/
  fabric.mod.json                                   Mod-Beschreibung für Fabric
  blitziessentials.mixins.json                      Liste der Mixins
  assets/blitziessentials/lang/de_de.json, en_us.json   Texte
src/main/java/de/blitzi/blitziessentials/
  BlitziEssentialsClient.java     Einstiegspunkt (Taste M, Events)
  config/BlitziConfig.java        Laden/Speichern der JSON-Config
  gui/                            Design: Farben, abgerundete Buttons, Slider, Basis-Menü
  hub/                            Hauptmenü + Kategorien-Liste (hier neue Funktionen eintragen)
  slotlock/                       Slot-Lock-Menü, Logik, Hinweis-Anzeige
  mixin/                          Mixins, die das Droppen abfangen
```

## Neue Funktion hinzufügen
1. Neue Klasse, die von `BlitziScreen` erbt (Vorlage: `slotlock/SlotLockScreen.java`).
2. In `hub/HubCategories.registerDefaults()` ein `register(new HubCategory(...))` ergänzen (ein auskommentiertes Beispiel steht schon drin).
3. Texte in `de_de.json` und `en_us.json` eintragen.
