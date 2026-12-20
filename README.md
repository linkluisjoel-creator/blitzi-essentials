# Blitzi Essentials

Clientseitige Fabric-Mod für **Minecraft 1.21.11** (Mod-ID `blitziessentials`).
Alles läuft nur bei dir im Client – Server brauchen nichts.

## Inhalt

- [Funktionen](#funktionen)
- [Die .jar über GitHub Actions herunterladen (ohne PC)](#die-jar-über-github-actions-herunterladen-ohne-pc)
- [Installieren](#installieren)
- [Konfigurationsdateien](#konfigurationsdateien)
- [Projektaufbau für Entwickler](#projektaufbau-für-entwickler)

## Funktionen

### Hauptmenü (Taste M)
- Taste **M** öffnet das Hauptmenü (änderbar unter *Optionen → Steuerung → Tastenbelegung → Blitzi Essentials*).
- Dunkler, halbdurchsichtiger Hintergrund, abgerundete Kacheln mit Hover-Animation, sanftes Ein- und Ausblenden.
- Große Kacheln in der Mitte. Mit dem **Mausrad** scrollst du weich nach unten (rechts ist ein Scrollbalken, den man auch ziehen kann).
- Fest unten links **Cosmetics**, unten rechts **Begleiter**, in der Mitte **Zurück/Schließen**. Diese Leiste ist in jedem Untermenü sichtbar.
- Kacheln: **Slot Lock**, **Item-Darstellung**, **Inventar-Kits**, **Effekte**, **Einstellungen**.

### Slot Lock
- Raster wie dein Inventar: Ein Klick sperrt oder entsperrt einen Slot (oranger Rahmen und Schloss).
- Gesperrte Items lassen sich **nicht droppen**: weder mit Q noch mit Strg+Q noch durch Klicken neben das Inventar.
- Verschieben im Inventar geht ganz normal (Klicken, Shift-Klick, Zifferntasten).
- **Ausnahme:** Im offenen Inventar mit der Maus über dem Item **zweimal schnell Q** drücken → wird doch gedroppt. Beim ersten Druck erscheint ein Hinweis.
- Die Doppel-Q-Zeit stellst du per Schieberegler ein (150–1000 ms). Ein Schalter schaltet die ganze Funktion an oder aus.

### Item-Darstellung
- Größe von Items am Boden einstellbar (0,25× bis 4×): für **alle Items** oder **pro Item** (z. B. Elytra 3×).
- **Glow-Umriss** an/aus mit Farbwahl (Farbpalette oder Hex-Code wie `#3DE0FF`).
- Pro-Item-Regeln: Item-ID eintippen (z. B. `elytra`) und **+** drücken, oder mit **Hand** das Item in deiner Hand übernehmen.
  Pro Regel: Größe, Glow (*wie Standard / An / Aus*) und eigene Farbe.

### Inventar-Kits
- **„Aktuelles Inventar als Kit speichern“** mit Namensfeld. Gespeichert werden alle 41 Slots (Hotbar, Inventar, Rüstung, Zweithand) mit Item, Anzahl und allen Verzauberungen samt Stufe.
- Kit-Liste mit **Aktivieren/Deaktivieren, Umbenennen, Überschreiben, Löschen, Vorschau** und **Exportieren**. Es ist immer nur ein Kit aktiv. Doppelklick auf ein Kit öffnet die Vorschau.
- Bei aktivem Kit im Inventar:
  - **Geister-Items:** Fehlende Items erscheinen halbdurchsichtig im leeren Slot. Bei einem falschen Item ist das Soll-Item klein oben rechts im Slot zu sehen.
  - **Rahmen:** grün = richtig, rot = falsches Item, orange = richtiges Item, aber Verzauberungen falsch.
  - **Tooltip:** zeigt das Soll-Item mit Verzauberungen. Fehlende Verzauberungen oder solche mit falscher Stufe sind rot markiert.
  - Oben eine Anzeige: **„Kit: <Name> – 31/36 richtig“** (zählt alle Slots, die im Kit belegt sind).
- **Export/Import als Text-Code** (beginnt mit `BLITZIKIT1:`). Beim Exportieren wird der Code automatisch kopiert. Beim Importieren gibt es einen Button **Einfügen** für die Zwischenablage.

### Effekte
Neue Kachel **Effekte** mit drei Reitern: **Mace**, **Totem-Pop**, **Kill**. Jeder Effekt hat einen An/Aus-Schalter, einen
**Vorschau**-Button (schließt das Menü und spielt den Effekt 5 Blöcke vor dir ab), eine **Farbwahl** und einen **Lautstärkeregler**.
Rechts kannst du jeden Bestandteil einzeln an- und ausschalten. Alles sind nur Partikel, Sounds und Grafik, die nur du siehst.
- **Mace** (bei einem Smash-Treffer aus der Luft): Schockwellen-Ring am Boden, Bodenriss mit hochspringenden Blockpartikeln,
  optischer Blitz, Aufprall-Flash mit **Kamerawackeln** (Stärke einstellbar).
- **Totem-Pop** (bei dir und anderen Spielern; „Auch bei anderen“ abschaltbar): Vanilla-Effekt (abschaltbar), goldene Funken,
  Seelen-Wirbel, farbige Schockwelle, Herz-Burst und ein **Pop-Zähler** über dem Kopf („Pop #3“). Der Zähler wird beim Tod zurückgesetzt.
- **Kill** (wenn ein Spieler stirbt, den du in den letzten 10 Sekunden zuletzt getroffen hast): Schockwelle, große **3D-„67“**
  (steigt auf, dreht sich, verblasst), optischer Blitz, Feuerwerk in deiner Farbe, aufsteigende Seelen, Pixel-Zerfall in kleine
  Würfel, schwebender drehender Kopf des Spielers. Mit **Zufallsmodus** wird jedes Mal nur ein zufälliger Bestandteil gezeigt.

### Begleiter (Button unten rechts)
- Raster aller Begleiter mit **drehender 3D-Vorschau** und **Seltenheits-Rahmen** (Gewöhnlich grau, Selten blau, Episch lila, Legendär gold).
  Rechts eine große Vorschau, die du mit dem Finger/der Maus drehen kannst. **Doppelklick** = direkt auswählen.
- **Samurai-Männchen** mit eigenem Modell: Samurai, Rōnin (Strohhut), Ninja (Kapuze), Shōgun (Goldhelm, Umhang).
- **Mini-Samurai-Tiere** mit eigenem Kabuto-Helm und Mini-Katana auf dem Rücken: Huhn, Schwein, Schaf, Hase, Frosch, Ziege, Katze,
  Fuchs, Wolf, Biene, Papagei, Schildkröte, Ozelot, Gürteltier, Panda, Axolotl, Schneefuchs, Roter Panda, Allay, Kamel-Baby,
  Sniffer-Baby, **Drachenbaby** (eigenes Modell mit Flügelschlag) und **Phönix** (feuriger Papagei mit Flammen).
- Verhalten: folgt dir weich, schaut dich an, Idle-Animationen (hinsetzen, umschauen, hüpfen), **jubelt bei einem Kill**,
  **zieht bei deinem Totem-Pop kurz das Katana**.
- Einstellungen: eigener Name (wird **nur im Menü** angezeigt, nicht in der Welt), Rüstungsfarbe, Größe, Position (links/rechts/hinter dir), Partikelspur.
- Der Begleiter ist kein echtes Wesen. Er wird nur bei dir gezeichnet, andere Spieler sehen ihn nicht.

### Cosmetics (Button unten links)
- Drei Reiter: **Flügel**, **Kopf**, **Rücken**. Links eine große, drehbare 3D-Vorschau deines Skins, die sich sofort aktualisiert.
- **Flügel** schlagen und schlagen stärker beim Laufen oder Fliegen: Engel, Dämon, Drache, Schmetterling, Feuer (mit Flammen),
  Kristall, Elektro (mit Funken).
- **Kopf:** Samurai-Helm, Krone, Heiligenschein, Teufelshörner, Katzenohren, Hexenhut, Zylinder, Wikingerhelm, Cap, schwebender Kristall.
- **Rücken:** Katana-Scheide, zwei gekreuzte Schwerter, Umhang mit Physik, Rucksack, Köcher, Gitarre, Jetpack mit Flammen, Schild.
- Pro Kategorie ist ein Gegenstand aktiv, jeweils mit eigener Farbe.
- Optional: Flügel bei angezogener **Elytra** ausblenden und Kopfbedeckung bei **Helm** ausblenden.
- Nur du siehst deine Cosmetics (sie werden als Ebene auf dein eigenes Spielermodell gezeichnet).

### Einstellungen
- Animationen an/aus, Deckkraft des Menü-Hintergrunds, Config neu laden.
- Kits: Geister-Items, Kit-Anzeige oben und Kit-Tooltips jeweils an/aus.

## Die .jar über GitHub Actions herunterladen (ohne PC)

Bei jedem Push baut GitHub die Mod automatisch (Workflow `.github/workflows/build.yml`).

1. Öffne dein Repository auf GitHub im Handy-Browser. In der GitHub-App gibt es keine Artifacts, nimm also den Browser und dort am besten die Desktop-Ansicht.
2. Tippe oben auf den Reiter **Actions**.
3. Tippe auf den obersten Durchlauf mit grünem Haken ✅ (Workflow **Build**).
4. Scrolle ganz nach unten zu **Artifacts** und tippe auf **blitziessentials-jar**.
5. Du bekommst eine **.zip-Datei**. Öffne sie in der Dateien-App und entpacke sie. Darin liegt `blitziessentials-1.0.0.jar`.

> Hinweis: Artifacts kann man nur herunterladen, wenn man bei GitHub eingeloggt ist. Sie werden nach 90 Tagen automatisch gelöscht.
> Einen neuen Build startest du ohne Code-Änderung so: **Actions → Build → „Run workflow“**.

## Installieren

1. Fabric Loader für **1.21.11** installieren. Auf Android geht das z. B. mit dem Fabric-Installer deines Launchers (PojavLauncher, ZalithLauncher …).
2. **Fabric API** für 1.21.11 herunterladen (Modrinth oder CurseForge).
3. Beide `.jar`-Dateien in den Ordner `mods` deiner Minecraft-Instanz legen.
4. Minecraft mit dem Fabric-Profil starten und **M** drücken.

## Konfigurationsdateien

| Datei | Inhalt |
|---|---|
| `config/blitziessentials.json` | Alle Einstellungen (Menü, Slot Lock, Item-Darstellung, Kit-Anzeige, Effekte, Begleiter, Cosmetics) |
| `config/blitziessentials/kits.json` | Alle gespeicherten Kits und das aktive Kit |

Ältere Config-Dateien der ersten Version werden automatisch übernommen.

## Projektaufbau für Entwickler

```
src/main/java/de/blitzi/blitziessentials/
  BlitziEssentialsClient.java   Einstiegspunkt: Config laden, Funktionen starten, Taste M
  core/                         BlitziFeature (Schnittstelle) + FeatureManager (Liste aller Funktionen)
  config/BlitziConfig.java      Einstellungen mit einem Abschnitt pro Funktion
  menu/                         MenuRegistry (Kacheln + feste Buttons), HubScreen, Platzhalter, Texteingabe
  gui/                          Design: Farben, Animationen, Scrollen, BlitziScreen (Basis aller Menüs), Widgets
  slotlock/                     Slot Lock
  itemdisplay/                  Item-Darstellung
  kits/                         Inventar-Kits
  settings/                     Einstellungen
  render/                       VoxelModel (eigene 3D-Modelle aus Würfeln), ModelPartUtil (Kopf/Körper in Tiermodellen finden)
  fx/                           Welt-Effekte: Ringe, Blitze, Bodenriss, 3D-Text, Würfel, Kopf, Flash/Kamerawackeln
  effects/                      Mace-, Totem- und Kill-Effekte, Kill-Erkennung, Effekte-Menü
  companions/                   Begleiter: Arten, Modelle (Kabuto, Katana, Drache, Samurai), Steuerung, Menüs
  cosmetics/                    Cosmetics: Modelle, Spieler-Ebene, Partikel, Menü
  mixin/                        Mixins (Droppen, Items am Boden, Kit-Anzeige, Angriffe, Totem-Pakete, Kamera, Tier-Einfärbung)
```

**Neue Funktion hinzufügen** (z. B. Key-System, Auto-Update):
1. Klasse anlegen, die `BlitziFeature` implementiert, und in `FeatureManager.registerAll()` eintragen.
2. In `init()` eine Kachel mit `MenuRegistry.registerTile(...)` anmelden. Für die festen Buttons gibt es `MenuRegistry.setCosmeticsFactory(...)` bzw. `setCompanionsFactory(...)`.
3. Das Menü erbt von `BlitziScreen`. Damit sind Design, Animationen und die feste Leiste automatisch dabei.
4. Einstellungen als neuen Abschnitt in `BlitziConfig` ergänzen, Texte in `de_de.json` und `en_us.json`.

**Neuer Begleiter:** in `companions/Species.java` eine Zeile ergänzen (Tierart, Seltenheit, Größe) und den Namen in die Sprachdateien eintragen.
**Neues Cosmetic:** Modell in `cosmetics/CosmeticModels.java` bauen und in `cosmetics/CosmeticItem.java` eintragen.

Lokal bauen (nur mit PC): `./gradlew build` → `build/libs/blitziessentials-<version>.jar`.

## Stand: Was fertig ist und was man noch verbessern könnte

**Fertig und im Spiel getestet:** Hauptmenü, Slot Lock, Item-Darstellung, Inventar-Kits, Effekte (Mace, Totem, Kill),
Begleiter (27 Arten), Cosmetics (7 Flügel, 10 Kopfbedeckungen, 8 Rücken-Items).

**Ideen zum Verbessern:**
- Kill-Effekte wurden nur mit der Vorschau getestet (ein zweiter echter Spieler fehlte im Test). Die Erkennung nutzt das Todes-Ereignis des Servers und die Lebenspunkte.
- Der Pixel-Zerfall könnte die echten Skin-Farben des Spielers benutzen statt fester Farben.
- Begleiter laufen nicht um Hindernisse herum (sie gleiten zur Zielposition und springen bei großer Entfernung hinterher).
- Begleiter-Tiere benutzen ihre Laufanimation. Spezielle Tier-Animationen (z. B. Sniffer schnüffeln) laufen nicht.
- Eigene Sounds für Begleiter und Cosmetics (zurzeit nur Partikel).
- Mehr Cosmetics-Animationen (z. B. Hut wackelt beim Springen) und eigene Texturen statt einfarbiger Würfel.
