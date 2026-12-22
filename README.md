# Blitzi Essentials

Clientseitige Fabric-Mod für **Minecraft 1.21.11** (Mod-ID `blitziessentials`).
Alles läuft nur bei dir im Client – Server brauchen nichts.

## Inhalt

- [Funktionen](#funktionen)
- [Alle Tasten](#alle-tasten)
- [Eigene Sounds und Himmel hinzufügen](#eigene-sounds-und-himmel-hinzufügen)
- [Die .jar über GitHub Actions herunterladen (ohne PC)](#die-jar-über-github-actions-herunterladen-ohne-pc)
- [Installieren](#installieren)
- [Key-System](#key-system)
- [Auto-Update und neue Versionen veröffentlichen](#auto-update-und-neue-versionen-veröffentlichen)
- [Ablauf für neue Nutzer](#ablauf-für-neue-nutzer)
- [Sprache (Englisch / Deutsch)](#sprache-englisch--deutsch)
- [Konfigurationsdateien](#konfigurationsdateien)
- [Projektaufbau für Entwickler](#projektaufbau-für-entwickler)

## Funktionen

### Hauptmenü (Taste M)
- Taste **M** öffnet das Hauptmenü (änderbar unter *Optionen → Steuerung → Tastenbelegung → Blitzi Essentials*).
- Ein ruhiges, halbtransparentes Fenster in der Bildschirmmitte (die Welt bleibt sichtbar), mit Kirschblüten-Zweigen in den oberen Ecken und langsam fallenden Blütenblättern hinter den Kacheln (abschaltbar: **Einstellungen → Partikel im Menü**).
- Oben groß **Blitzi Essentials** („Blitzi“ im Farbverlauf des Themes), darunter „by Blitzi · Version“ und eine **Suchleiste** über die ganze Breite.
- Darunter ein Raster aus 4 gleich großen Kacheln pro Zeile (Symbol oben, Name darunter). Beim Draufzeigen hebt sich die Kachel leicht an und bekommt einen Rand in Akzentfarbe; die Beschreibung erscheint als Tooltip. Auf kleinen Bildschirmen werden die Kacheln kompakter, und das Raster scrollt.
- Der kleine **Punkt oben rechts** auf einer Kachel zeigt An (grün) / Aus (grau) – antippen schaltet die Funktion direkt um.
- Die **Suche** findet Funktionen und einzelne Einstellungen; ein Klick springt hin und lässt die Einstellung kurz aufleuchten.
- Unten im Fenster: **Einstellungen**, **Design** und **Begleiter**, darunter der Lizenz-Status. Oben rechts ein **X** zum Schließen. Escape leert zuerst die Suche, dann schließt es.
- In allen Untermenüs ist unten fest **Einstellungen** (links), **Zurück/Schließen** (Mitte) und **Begleiter** (rechts). **Cosmetics** ist jetzt eine eigene Kachel im Hauptmenü.
- Kacheln: **Slot Lock**, **Item Glow**, **Item-Größe**, **Zoom**, **Hit Color**, **Treffer-Sounds**, **HUD-Editor**,
  **Custom Sky**, **Fullbright**, **Inventar-Kits**, **Effekte**, **Styles** (extra Key), **Einstellungen**.

### Blitzi Styles (Kachel „Styles“, extra Key)
- Texturen aus **40 Texture Packs**, aufgeteilt nach Items: für **jedes Item einzeln** wählen, aus welchem Pack die Textur kommt
  (z. B. Enderperle aus Pack A, Totem aus Pack B, Schwert aus Pack C).
- Reiter: **PvP, Waffen, Rüstung, Am Körper, Werkzeuge, Oberfläche** (Herzen, Fadenkreuz, Hotbar, Leisten …), **Welt** (Himmel, Feuer, Blöcke …), **Items** und **Packs**.
- Rechts die Packs mit Vorschau; **„Standard“** = normale Minecraft-Textur. Im Reiter **Packs** übernimmt **„Ganzes Pack übernehmen“** ein Pack für alle seine Items.
- **„Anwenden“** baut daraus das Ressourcenpack *Blitzi Styles* (ganz oben in der Liste) und lädt die Texturen neu. Himmel werden als Custom Sky gesetzt.
- Packs für ältere Minecraft-Versionen sind markiert („evtl. unvollständig“).
- Braucht einen **eigenen Key** (siehe Key-System) – der normale Key schaltet Styles nicht frei. Ohne Styles-Key zeigt die Kachel ein Schloss.
- Neue Packs hinzufügen: `python3 tools/styles_build.py <ordner-mit-zips> <vanilla-ordner> <de_de.json>` (Details oben im Skript).

### Slot Lock
- Raster wie dein Inventar: Ein Klick sperrt oder entsperrt einen Slot (oranger Rahmen und Schloss).
- Gesperrte Items lassen sich **nicht droppen**: weder mit Q noch mit Strg+Q noch durch Klicken neben das Inventar.
- Verschieben im Inventar geht ganz normal (Klicken, Shift-Klick, Zifferntasten).
- **Ausnahme:** Im offenen Inventar mit der Maus über dem Item **zweimal schnell Q** drücken → wird doch gedroppt. Beim ersten Druck erscheint ein Hinweis.
- Die Doppel-Q-Zeit stellst du per Schieberegler ein (150–1000 ms). Ein Schalter schaltet die ganze Funktion an oder aus.

### Item-Größe
- Größe jedes Items am Boden einstellbar, von **0,25×** bis **5×**. Nur optisch, das Aufheben bleibt gleich.
- **Allgemein:** Hauptschalter, Größe für alle Items (Schieberegler + Feld für einen genauen Wert), Extra-Größe für
  verzauberte Items, **Alles zurücksetzen**.
- **Raster mit allen Items** (direkt aus der Item-Registry, also auch neue Items), Mausrad oder Scrollbalken.
  Mit **Live-Suche** nach deutschem oder englischem Namen und nach ID, z. B. `perle`, `pearl` oder `ender_pearl`.
- **Reiter:** Alle, Kampf, Werkzeuge, Rüstung, Blöcke, Essen, Tränke, Redstone, Sonstiges, Geändert.
- **Klick auf ein Item:**
  - Größe (Regler + genauer Wert)
  - „Eigene Größe“ an/aus (aus = globale Größe)
  - „Schweben“ an/aus (aus = Item liegt still und dreht sich nicht)
  - Höhe über dem Boden
  - „Zurücksetzen“
  - **Live-Vorschau:** das Item auf einem Grasblock, drehend, neben einem normal großen Item.
- Geänderte Items haben einen **gelben Rahmen** und ihre Größe (z. B. `2.5x`). **Rechtsklick** setzt ein Item zurück.
- **Presets:**
  - **PvP:** Totem 2×, Elytra 2,5×, End-Kristall 2×, Enderperle 1,8×, Goldapfel 1,8×, Seelenanker 1,5×, Netherit-Rüstung 1,5×.
  - **Wertvoll:** Netherit- und Diamant-Items und verzauberte Items größer.
  - **Klein:** alles 0,6×.
  - **Eigene…:** aktuelle Größen unter einem Namen speichern, anwenden, als Code kopieren, löschen.
  - **Code / Import:** alle Größen als Text-Code (`BLITZI-SIZE:…`) teilen.
- Der Glow-Umriss wächst automatisch mit der Größe mit.
- Gespeichert in `config/blitziessentials/item_sizes.json` (nur geänderte Items). Größen aus der alten
  „Item-Darstellung“ werden beim ersten Start automatisch übernommen.

### Item Glow
- **Glow-Umriss** für Items am Boden an/aus, mit Farbwahl (Farbpalette oder Hex-Code wie `#3DE0FF`).
- Pro-Item-Regeln: Item-ID eintippen (z. B. `elytra`) und **+** drücken, oder mit **Hand** das Item in deiner Hand übernehmen.
  Pro Regel: Glow (*wie Standard / An / Aus*) und eigene Farbe.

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
  Würfel, schwebender drehender Kopf des Spielers. Neu (zum Einschalten): **Kirschblüten-Explosion, Schwarzes Loch, Wirbelsturm,
  Lichtsäule, Schwerthieb (X), Eis-Explosion, Konfetti, 3D-„K.O.“**. Mit **Zufallsmodus** wird jedes Mal nur ein zufälliger Bestandteil gezeigt.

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

### Cosmetics (Kachel im Hauptmenü)
- Große, drehbare 3D-Vorschau deines Skins; rechts drei Reiter, jeweils mit Farbauswahl:
  - **Rücken:** Katana, Rucksack, gekreuzte Schwerter, Bogen, Köcher, Dreizack, Streitaxt, Schild, Umhang, Gitarre, Jetpack.
  - **Flügel:** Engel, Dämon, Schmetterling, Kristall, Sakura – als saubere Pixel-Art. Im Stand bewegen sie sich ruhig,
    beim Laufen etwas mehr, beim Fliegen/Gleiten schlagen sie kräftig, beim Schleichen werden sie angelegt.
    Sakura-Flügel verlieren ab und zu ein Blütenblatt.
  - **Fuß-Spuren:** Kirschblüten, Flammen, Seelenfeuer, Funken, Lichtpunkte, Noten, Regenbogen, Schnee, Verzauberung, eigene Farbe – nur beim Laufen.
- Nur du siehst deine Cosmetics (rein clientseitig).

### Zoom (Taste C)
- **C** gedrückt halten (oder umschalten, einstellbar) zoomt weich hinein. Stärke 2× bis 50×.
- Mit dem **Mausrad** während des Zooms stärker/schwächer zoomen (auf Wunsch fürs nächste Mal merken).
- Maus wird beim Zoomen langsamer (Stärke einstellbar), Hand ausblenden, dunkler Rand (Vignette), Anzeige der Zoom-Stufe.
- Animationsdauer einstellbar (0 = sofort).

### Hit Color
- Färbt Spieler/Mobs beim Treffer in deiner Farbe statt im normalen Rot – getrennt für **andere Spieler**, **mich** und **Mobs**.
- Farbe per Farbkreis oder Hex-Code, Deckkraft, Dauer, optionaler **Umriss**.
- Modi: **Einfarbig**, **Regenbogen**, **Pulsieren**, **Nach Leben** (grün → gelb → rot).
- Vorschau-Spieler im Menü und **Test**-Button.

### Treffer-Sounds
- Eigener Sound pro Ereignis: Spieler getroffen, kritischer Treffer, Kill, Gegner-Totem, eigenes Totem, Schild gebrochen, ich bekomme Schaden.
- Eingebaute Sounds (Ding, Pling, Klick, Glocke, Bass, Laser, Münze, Pop, Vanilla) oder **eigene .ogg-Dateien**.
- Pro Ereignis Lautstärke und Tonhöhe, Mindestabstand zwischen zwei Sounds, Vanilla-Treffersound stummschalten.

### HUD-Editor (Taste H)
- **H** (oder die Kachel) öffnet den Editor direkt im Spiel. Das Spiel wird abgedunkelt.
- **Ziehen** = verschieben, **Mausrad** = Größe, **Rechtsklick** = Einstellungen des Elements:
  Größe, Farbe (Palette oder Hex), Hintergrund an/aus, Transparenz, Schatten, Ausrichtung (links/Mitte/rechts), Anzeige (z. B. Rüstung als Zahl oder Balken), Ausblenden.
- **Hilfslinien und Einrasten** an Bildschirmrändern, Bildschirmmitte und an anderen Elementen (Shift halten = frei ziehen).
  Positionen werden in **Prozent** gespeichert, das Layout passt also auf jede Bildschirmgröße.
- **Elemente** (jedes mit eigenem Schalter in der Liste „Elemente“):
  Rüstung mit Haltbarkeit (Zahl oder Balken, farbig nach Zustand), Item in der Hand mit Haltbarkeit, Totem-Zähler,
  Zähler für Kristalle, Enderperlen, Goldäpfel, Obsidian, Seelenanker, Glowstone, Trank-Effekte mit Restzeit,
  FPS, Ping, CPS (links | rechts), Koordinaten mit Richtung und Biom, Uhrzeit, Sitzungszeit,
  Geschwindigkeit (Blöcke pro Sekunde), Keystrokes (WASD, Leertaste, Maustasten), Server-IP.
- **Profile:** „PvP“, „Clean“, „Aufnahme“ und eigene (Button „Profil“ wechselt, „Neues Profil“ kopiert das aktuelle).
- **Export/Import** als Text-Code (`BLITZI-HUD:…`) zum Teilen, **Standard-Layout wiederherstellen**, Hauptschalter „HUD: An/Aus“.

### Custom Sky
- Eigener Himmel in der Oberwelt. Eingebaut: **Sonnenuntergang**, **Nachthimmel** (Sterne + Milchstraße),
  **Polarlicht** (animiert), **Weltraum** (Nebel und Planeten), **Blitzi-Himmel** (weiß-grün), **Klarer Tag**, **Lila Dämmerung**.
- Auswahl mit **Vorschaubildern** (Rundumblick).
- **Modus:** „Immer gleicher Himmel“ oder „Wechsel nach Tageszeit“ (eigener Himmel für Tag, Abend/Morgen und Nacht, weich überblendet).
- Drehgeschwindigkeit, Helligkeit, Sonne & Mond an/aus, Wolken an/aus, eigene Wolkenfarbe, **Nebelfarbe passend zum Himmel**.
- **Nether** und **End** getrennt einstellbar (standardmäßig aus).
- Eigene Bilder: siehe [Eigene Sounds und Himmel hinzufügen](#eigene-sounds-und-himmel-hinzufügen).

### Fullbright (Taste G)
- **G** schaltet um, über der Hotbar erscheint „Fullbright an“ bzw. „Fullbright aus“.
- Funktioniert über die **Lightmap** – kein Nachtsicht-Effekt und keine Gamma-Änderung (andere Mods/Shader bleiben unberührt).
- Stufe **0–100 %** getrennt für **Oberwelt**, **Nether** und **End**, sanftes Überblenden (Dauer einstellbar).
- Nebel wird mit aufgehellt, **bessere Sicht unter Wasser** (Wasser-Nebel weiter weg).

### Design (Button im Hauptmenü oder *Einstellungen → Design öffnen*)
Alle Änderungen gelten **sofort** und werden automatisch gespeichert. Rechts zeigt eine **Live-Vorschau** das Ergebnis.
- **Themes:** Sakura (dunkles Violett mit rosa Kirschblüten, Standard), Blitzi (Weiß-Grün), Dunkel, Hell, Ozean, Sunset, Samurai und Eigenes. Das aktive Theme hat einen Rahmen und einen Haken.
- **Farben:** Hintergrund, Panels, Akzent, Akzent 2, Text und Rahmen mit dem Farbwähler (Farbkreis, Helligkeit, HEX, zuletzt benutzte Farben). Akzent einfarbig, als Verlauf oder als Regenbogen (Tempo einstellbar). „Als eigenes Theme speichern“ legt die Farben unter einem Namen ab.
- **Layout:** Menü-Größe (75 – 125 %, wird beim Loslassen übernommen), Ecken-Radius, Kompakt-Modus, feste Buttons unten ein/aus.
- **Effekte:** Unschärfe hinter dem Menü (an/aus und Stärke), Panel-Deckkraft, Hintergrund-Abdunklung, Animationen an/aus und Tempo, Hover-Effekt, Übergang (Gleiten, Blenden, Keiner).
- **Teilen:** Theme als Code exportieren (`BLITZI-THEME:…`) und importieren, gespeicherte Themes laden, umbenennen und löschen, „Design auf Standard zurücksetzen“ (mit Bestätigung).

### Einstellungen
Reiter **Allgemein · Tasten · Profile · Backups · Über**:
- **Allgemein:** ganz oben **Language / Sprache** und **Design öffnen**, dann **Leistungsmodus** (für schwache Geräte wie Handys: Menü-Animationen, Unschärfe und animierte Himmel aus), Animationen, Hintergrund-Abdunklung, Config neu laden, Kit-Anzeigen und **Automatisch aktualisieren**.
- **Tasten:** alle Tasten der Mod auf einer Seite (Hauptmenü, Zoom, HUD-Editor, Fullbright, dazu die Wegwerf-Taste für Slot Lock). Antippen und neue Taste drücken, Escape entfernt die Belegung. **Doppelt belegte Tasten sind rot**; der Tooltip sagt, womit sie sich überschneiden (F3-Kombinationen zählen nicht). Hinweis: Minecraft belegt G standardmäßig auch mit „Schnellaktionen“, deshalb ist Fullbright (G) dort rot, bis du eine der beiden Tasten änderst.
- **Profile:** aktuelle Einstellungen als Profil speichern (z. B. „PvP“, „Aufnahme“), Profile laden und löschen, alle Einstellungen als Code exportieren/importieren (`BLITZI-CFG:…`, z. B. für ein anderes Gerät) und **Alles zurücksetzen** (mit Bestätigung). Der Lizenz-Key ist nie in Profilen, Codes oder Backups enthalten.
- **Backups:** Bei jedem Start wird automatisch gesichert, die letzten 5 bleiben erhalten und können wiederhergestellt werden.
- **Über:** Version, Update-Status (mit „Nach Updates suchen“), Key-Status („Aktiviert für <IGN>“), aktives Profil und Sprache.

### Bedienung in allen Menüs
- **Tooltips:** Jede Einstellung erklärt sich selbst. Kurz mit der Maus drüberfahren (oder antippen und halten), dann erscheint der Tooltip in der eingestellten Sprache (Englisch oder Deutsch).
- **Diese Seite zurücksetzen:** oben rechts in jedem Einstellungsmenü. Erster Klick fragt „Sicher?“, der zweite setzt nur diese Seite auf Standard zurück. Was erhalten bleibt:
  - bei Kits: die gespeicherten Kits
  - bei Item-Größe: die eigenen Presets
  - in den Einstellungen: Sprache, Favoriten und Profilname
- **Escape** geht immer eine Ebene zurück: Zuerst schließt es ein offenes Popup oder Dropdown, dann geht es zurück ins vorherige Menü und zuletzt ins Spiel.
- **Handy / PojavLauncher:** Alle Knöpfe sind mindestens 20 Pixel hoch und gut antippbar. Ist der Bildschirm sehr klein, verkleinern sich die Menüs automatisch so weit, dass nichts unter die Leiste unten rutscht.
- Ist ein Popup oder Dropdown offen, bekommt es alle Klicks. Dahinter wird nichts aus Versehen ausgelöst.

## Alle Tasten

Alle Tasten lassen sich unter *Optionen → Steuerung → Tastenbelegung → Blitzi Essentials* ändern.

| Taste | Funktion |
|---|---|
| **M** | Hauptmenü öffnen |
| **C** | Zoom (halten oder umschalten) |
| **H** | HUD-Editor öffnen |
| **G** | Fullbright an/aus |
| **Q** zweimal schnell | gesperrtes Item trotzdem droppen (im Inventar, Maus über dem Item) |
| **Escape** | eine Ebene zurück (im HUD-Editor: erst Panel schließen, dann Editor) |

## Eigene Sounds und Himmel hinzufügen

Am Handy mit PojavLauncher findest du den Ordner `config` im Spielordner (über einen Dateimanager oder
in PojavLauncher unter *Spielordner öffnen*). Am PC geht es auch über die Buttons im Menü („Ordner öffnen“).

**Eigene Treffer-Sounds**
1. Sound als **.ogg** speichern (Ogg Vorbis; MP3/WAV z. B. mit einer Konverter-App oder Audacity umwandeln).
2. Datei nach `config/blitziessentials/sounds/` kopieren, z. B. `Mein Hit.ogg`.
3. Im Menü **Treffer-Sounds** auf „Ordner neu laden“ drücken – der Sound erscheint in der Liste und kann jedem Ereignis zugewiesen werden.
   Kurze Sounds (unter 1 Sekunde) klingen am besten.

**Eigene Himmel**
- **Panorama:** ein PNG im Seitenverhältnis **2:1** (z. B. 4096×2048, „equirektangular“, wie 360°-Fotos)
  nach `config/blitziessentials/skies/` kopieren, z. B. `Mein Himmel.png`. Die **Bildmitte zeigt nach Norden**.
- **Würfel (6 Bilder):** einen Ordner anlegen, z. B. `config/blitziessentials/skies/Mein Würfel/`, darin
  `north.png`, `south.png`, `east.png`, `west.png`, `up.png`, `down.png` (quadratisch, alle gleich groß).
  Bei `up.png` liegt Norden am oberen Bildrand, bei `down.png` am unteren.
- Im Menü **Custom Sky** auf „Neu laden“ drücken. Der Himmel erscheint mit Vorschaubild in der Auswahl.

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

## Key-System

Ohne gültigen Key bleiben Menü, Slot Lock, Item-Größe, Item Glow, Kits, Effekte, Begleiter und Cosmetics gesperrt.
Nach dem Betreten einer Welt (oder beim Drücken von **M**) erscheint das Fenster
„Bitte gib deinen Blitzi-Essentials-Key ein“.

- Ein Key gehört zu **einem Minecraft-Namen** (Groß-/Kleinschreibung egal) und gilt für immer.
- Die Prüfung läuft **offline** in der Mod: Der Key ist eine Ed25519-Signatur des Namens.
  In der Mod steckt nur der **öffentliche** Schlüssel, mit dem man Keys prüfen, aber nicht erzeugen kann.
- Der **private** Schlüssel liegt nur im GitHub-Secret `BLITZI_PRIVATE_KEY` und kommt **niemals** ins Repository.
- Gespeichert wird der Key in `config/blitziessentials/license.json`.
- Solange noch kein öffentlicher Schlüssel eingebaut ist, ist alles frei (praktisch zum Testen).

### Einmalig: Schlüsselpaar erzeugen (am Handy)

Am sichersten ist Weg A: Der private Schlüssel wird dabei nie angezeigt.

**Weg A – mit Admin-Token (empfohlen, auch für öffentliche Repositories):**
1. Im Handy-Browser (Desktop-Ansicht) auf GitHub: Profilbild → **Settings → Developer settings →
   Personal access tokens → Fine-grained tokens → Generate new token**.
2. Name z. B. `blitzi-admin`, Ablauf 7 Tage. Bei **Repository access** „Only select repositories“ und dein Mod-Repository wählen.
3. Bei **Permissions → Repository permissions** „**Secrets**: Read and write“ einstellen. → **Generate token**. Den Token kopieren.
4. In deinem Repository: **Settings → Secrets and variables → Actions → New repository secret**.
   Name: `BLITZI_ADMIN_TOKEN`, Secret: einfügen → **Add secret**.
5. **Actions → „Schlüsselpaar erzeugen“ → Run workflow → Run workflow**.
6. Fertig: Der private Schlüssel steht jetzt als Secret `BLITZI_PRIVATE_KEY` da, der öffentliche wurde automatisch in die Mod eingetragen
   (`src/main/resources/assets/blitziessentials/license/public_key.txt`). Das Secret `BLITZI_ADMIN_TOKEN` kannst du danach löschen.

**Weg B – ohne Token (nur bei PRIVATEM Repository):**
1. **Actions → „Schlüsselpaar erzeugen“ → Run workflow**.
2. Den Lauf öffnen. In der **Zusammenfassung** steht der private Schlüssel genau einmal. Lange darauf tippen → Kopieren.
3. **Settings → Secrets and variables → Actions → New repository secret**, Name `BLITZI_PRIVATE_KEY`, einfügen → **Add secret**.
4. Den Lauf löschen: **Actions → den Lauf öffnen → ⋯ → Delete workflow run**.

> Den Workflow nur **einmal** benutzen! Ein neues Schlüsselpaar macht alle bisher verteilten Keys ungültig
> (darum muss man zum Ersetzen extra „ueberschreiben“ anhaken).

### Key für einen Spieler erstellen
1. **Actions → „Key erstellen“ → Run workflow**.
2. Bei **IGN** den Minecraft-Namen eintragen, bei **Produkt** „Blitzi Essentials“ oder „Blitzi Styles (extra Key)“ wählen → **Run workflow**.
3. Nach ca. 20 Sekunden den Lauf öffnen. Der Key (`BLITZI-XXXXX-…`) steht in der **Zusammenfassung**. Kopieren und dem Spieler schicken.

Am PC geht es auch lokal: `BLITZI_PRIVATE_KEY=… python3 tools/blitzi_keys.py sign <IGN>` bzw. `sign-styles <IGN>` für den Styles-Key (braucht `pip install cryptography`).

**Ohne GitHub, am PC im Browser:** `tools/blitzi-keygen.html` doppelklicken (Chrome, Firefox oder Edge). Läuft komplett offline.

**As an app (Android + Windows):** `bash tools/keygen-app/build.sh` builds `build/apps/Blitzi-Keygen.apk` (Android 7+, built with aapt, zipalign and apksigner from the Ubuntu archive) and `build/apps/Blitzi-Keygen-Windows.zip` (Windows 10/11, opens as a separate window via Edge). Both make keys for Blitzi Essentials and Blitzi Styles. The apps contain **no** private key: you enter it on first launch, and it stays on that device only. Keep the Android signing key `build/app-signing/blitzi-keygen-app.p12` safe, because later updates must be signed with the same key.
- Beim ersten Start: **„Meinen Schlüssel erstellen“** → **„Sicherung speichern“** → den angezeigten Code (öffentlicher Schlüssel) in die Mod eintragen lassen.
- Danach: oben **Blitzi Essentials** oder **Blitzi Styles** wählen, Minecraft-Namen eintippen → **„Key erstellen“** – der Key ist sofort kopiert.
- Unter **„Mehr“**: Key prüfen, Sicherung nochmal speichern, alle Keys als Liste speichern.
Der Browser merkt sich den Schlüssel nur auf diesem PC; mit der Sicherungsdatei („Ich habe schon einen Schlüssel“) holst du ihn zurück.

> Ehrlicher Hinweis: Jede Mod-Datei kann man auseinandernehmen. Das Key-System hält normale Nutzer ab,
> aber jemand mit Java-Kenntnissen könnte die Prüfung aus der .jar entfernen. Keys selbst kann ohne
> den privaten Schlüssel niemand fälschen.

## Auto-Update und neue Versionen veröffentlichen

Beim Start fragt die Mod bei GitHub nach der neuesten Version (`releases/latest`). Ist sie neuer, erscheint im
Hauptmenü **„Update verfügbar: vX.Y“** mit dem Button **„Jetzt aktualisieren“**. Ist **„Automatisch aktualisieren“** an
(Standard), lädt sie das Update gleich im Hintergrund.

- Geprüft wird die **SHA-256-Prüfsumme** und, sobald ein öffentlicher Schlüssel eingebaut ist, auch die **Signatur**
  (nur wer `BLITZI_PRIVATE_KEY` hat, kann gültige Updates veröffentlichen). Passt etwas nicht, wird das Update verworfen.
- Die geprüfte Datei wird in `config/blitziessentials/update/` bereitgelegt und **beim Beenden** von Minecraft gegen die alte .jar
  im `mods`-Ordner getauscht. Beim nächsten Start läuft die neue Version.
  - Linux, macOS und **PojavLauncher/Android**: direkt beim Beenden.
  - **Windows**: Dort ist die laufende .jar gesperrt. Ein kleines Hilfsskript wartet, bis Minecraft zu ist, und tauscht dann aus.
  - Es liegen nie zwei Blitzi-Jars gleichzeitig im `mods`-Ordner.
- Auto-Update funktioniert nur mit Jars aus dem Release-Workflow, denn nur dort ist das Release-Repository eingetragen.
  Jars aus dem normalen **Build**-Workflow prüfen nicht auf Updates.

### Muss das Repository öffentlich sein?
Die Mod fragt GitHub **ohne Anmeldung** ab. Bei einem **privaten** Repository bekommt sie keine Antwort und findet keine Updates.
Du hast zwei Möglichkeiten:

1. **Code-Repository öffentlich machen.** Das ist am einfachsten, und der private Schlüssel bleibt trotzdem geheim (er ist ein Secret).
   Dann musst du nichts weiter einstellen.
2. **Code privat lassen und ein zweites, öffentliches Repository nur für Releases anlegen** (empfohlen, wenn der Code privat bleiben soll):
   1. Neues **öffentliches** Repository anlegen, z. B. `blitziessentials-releases`, mit Haken bei „Add a README file“
      (es braucht mindestens einen Commit).
   2. Token erstellen (wie oben bei Weg A): Zugriff nur auf `blitziessentials-releases`, Berechtigung „**Contents**: Read and write“.
   3. Im **Code-Repository**: **Settings → Secrets and variables → Actions**
      - Reiter **Secrets** → New repository secret: `RELEASE_TOKEN` = der Token
      - Reiter **Variables** → New repository variable: `UPDATE_REPO` = `deinname/blitziessentials-releases`
   4. Ab jetzt landen alle Releases im öffentlichen Repository, der Code bleibt privat.

### Neue Version veröffentlichen
**Am Handy:** **Actions → „Release veröffentlichen“ → Run workflow** → bei *version* z. B. `1.2.0` eintragen → **Run workflow**.
**Am PC:** `git tag v1.2.0 && git push origin v1.2.0`.

Der Workflow baut die Mod mit dieser Versionsnummer und erstellt das Release `v1.2.0` mit drei Dateien:
- `blitziessentials-1.2.0.jar`
- `blitziessentials-1.2.0.jar.sha256` (Prüfsumme)
- `blitziessentials-1.2.0.jar.sig` (Signatur)

Die Versionsnummer muss immer **größer** sein als die vorige (1.2.0 → 1.2.1 → 1.3.0 …).

## Ablauf für neue Nutzer

1. Fabric Loader 1.21.11 und Fabric API installieren (siehe [Installieren](#installieren)).
2. Die neueste `blitziessentials-x.y.z.jar` aus den **Releases** herunterladen (GitHub → Releases → Assets) und in `mods` legen.
3. Minecraft starten, eine Welt oder einen Server betreten. Das Key-Fenster erscheint.
4. Dir (dem Besitzer) den **Minecraft-Namen** schicken. Du erstellst mit „Key erstellen“ den Key und schickst ihn zurück.
5. Key kopieren → im Fenster **Einfügen → Aktivieren**. Es erscheint „Aktiviert für <Name>“ und das Hauptmenü öffnet sich.
6. Ab jetzt kommen Updates automatisch: Sie werden heruntergeladen, geprüft und beim nächsten Beenden installiert.

## Sprache (Englisch / Deutsch)

- Die Mod hat ein **eigenes Sprachsystem**, unabhängig von der Minecraft-Sprache. Beim allerersten Start ist sie **immer auf Englisch**.
- Umstellen: *Settings → Language / Sprache*. Dort gibt es zwei große Karten mit Flagge: **English (Standard)** und **Deutsch**. Die aktive Sprache hat einen gelben Rahmen und einen Haken.
- Ein Klick wechselt die ganze Mod **sofort** (ohne Neustart, das Menü bleibt offen). Danach kommt die Meldung „Language changed to English“ bzw. „Sprache auf Deutsch geändert“.
- Schnell umschalten: kleiner **EN/DE**-Button oben rechts im Hauptmenü.
- Die Wahl steht in `config/blitziessentials.json` unter `"general": { "language": "en" }` und bleibt nach Neustarts und Updates erhalten.
- Fehlt ein Text in einer Sprache, wird automatisch der englische angezeigt.
- Nur die Namen der Tastenbelegungen in Minecrafts *Optionen → Steuerung* folgen der Minecraft-Sprache (das verlangt Minecraft).

**Wo liegen die Texte?**
- `src/main/resources/assets/blitziessentials/blitzi_lang/en.json`: Englisch (Hauptsprache und Rückfall)
- `src/main/resources/assets/blitziessentials/blitzi_lang/de.json`: Deutsch
- `src/main/resources/assets/blitziessentials/lang/en_us.json` und `de_de.json`: nur die Tastenbelegungen für Minecraft

Im Code stehen nur Schlüssel (z. B. `Component.translatable("blitziessentials.hub.title")`). Alle Schlüssel, die mit `blitziessentials.` beginnen, liest die Klasse `lang/BlitziLang` aus den eigenen Dateien. Für reinen Text gibt es `BlitziLang.tr("schlüssel", argumente…)`.

**Neue Sprache hinzufügen (z. B. Französisch):**
1. `en.json` kopieren, als `blitzi_lang/fr.json` speichern und die Texte übersetzen (die Schlüssel links bleiben gleich). Fehlende Zeilen sind kein Problem: Dafür wird Englisch angezeigt.
2. In `lang/BlitziLang.java` in der Liste `LANGUAGES` eine Zeile ergänzen, zum Beispiel:
   `new Lang("fr", "Français", "French", new Flag(new int[]{0xFF0055A4, 0xFFFFFFFF, 0xFFEF4135}, true, false))`
   (Code, Name in der Sprache selbst, englischer Name, Flagge: Streifenfarben, `true` = senkrechte Streifen).
3. Bauen. Die neue Sprache erscheint automatisch als Karte im Sprach-Menü und im EN/DE-Button.

Neue Texte für Entwickler: `python3 tools/lang_merge.py neu.json` mit dem Format `{"blitziessentials.beispiel": ["Deutsch", "English"]}` trägt sie in beide Dateien ein.

## Konfigurationsdateien

| Datei | Inhalt |
|---|---|
| `config/blitziessentials.json` | Alle Einstellungen (Menü, Slot Lock, Item Glow, Kit-Anzeige, Effekte, Begleiter, Cosmetics, Zoom, Hit Color, Treffer-Sounds, Custom Sky, Fullbright) |
| `config/blitziessentials/hud.json` | HUD-Profile mit allen Positionen und Element-Einstellungen |
| `config/blitziessentials/sounds/` | Eigene Treffer-Sounds (.ogg) |
| `config/blitziessentials/skies/` | Eigene Himmel (Panorama-PNG oder Ordner mit 6 Bildern) |
| `config/blitziessentials/kits.json` | Alle gespeicherten Kits und das aktive Kit |
| `config/blitziessentials/item_sizes.json` | Item-Größen (nur geänderte Items) und eigene Presets |
| `config/blitziessentials/license.json` | Dein Key |
| `config/blitziessentials/profiles/` | Gespeicherte Config-Profile |
| `config/blitziessentials/backups/` | Automatische Backups (die letzten 5) |
| `config/blitziessentials/update/` | Bereitgelegtes Update (wird nach der Installation gelöscht) |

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
  itemdisplay/                  Item Glow
  itemsize/                     Item-Größe: Daten + Cache, Item-Liste mit Kategorien/Suche, Presets, Menü mit Vorschau
  kits/                         Inventar-Kits
  settings/                     Einstellungen
  render/                       VoxelModel (eigene 3D-Modelle aus Würfeln), ModelPartUtil (Kopf/Körper in Tiermodellen finden)
  fx/                           Welt-Effekte: Ringe, Blitze, Bodenriss, 3D-Text, Würfel, Kopf, Flash/Kamerawackeln
  effects/                      Mace-, Totem- und Kill-Effekte, Kill-Erkennung, Effekte-Menü
  companions/                   Begleiter: Arten, Modelle (Kabuto, Katana, Drache, Samurai), Steuerung, Menüs
  cosmetics/                    Cosmetics (Rücken-Items): Modelle, Spieler-Ebene, Partikel, Menü
  license/                      Key-System: Prüfung (Ed25519), Speicherung, Key-Fenster
  update/                       Auto-Update: Prüfung, Download + Verifikation, Austausch beim Beenden, Banner
  zoom/                         Zoom: Steuerung (Animation, Mausrad), HUD (Vignette, Stufe), Menü
  hitcolor/                     Hit Color: Farben in der Overlay-Textur, Gruppen (andere/ich/Mobs), Menü mit Vorschau
  hitsounds/                    Treffer-Sounds: Ereignisse, eingebaute + eigene .ogg-Sounds, Menü
  hud/                          HUD-Editor: Elemente, Profile/Config, Zeichnen, Editor (Ziehen, Einrasten, Panels), CPS
  sky/                          Custom Sky: Himmel-Erzeugung (prozedural), eigene PNGs, Würfel-Texturen, Renderer, Auswahl
  fullbright/                   Fullbright: Taste G, Überblenden, Menü (Lightmap/Nebel über Mixins)
tools/blitzi_keys.py            Schlüsselpaar erzeugen, Keys und Update-Signaturen erstellen
.github/workflows/              build (Artifact), keypair (Schlüsselpaar), key (Key erstellen), release (Release veröffentlichen)
  mixin/                        Mixins (Droppen, Items am Boden, Kit-Anzeige, Angriffe, Totem-Pakete, Kamera, Tier-Einfärbung,
                                Zoom/Sichtfeld, Maus, Treffer-Farbe, Sounds, Himmel, Wolken, Nebel, Lightmap)
```

**Neue Funktion hinzufügen:**
1. Klasse anlegen, die `BlitziFeature` implementiert, und in `FeatureManager.registerAll()` eintragen.
2. In `init()` eine Kachel mit `MenuRegistry.registerTile(...)` anmelden. Für die festen Buttons gibt es `MenuRegistry.setCosmeticsFactory(...)` bzw. `setCompanionsFactory(...)`.
3. Das Menü erbt von `BlitziScreen`. Damit sind Design, Animationen und die feste Leiste automatisch dabei.
4. Einstellungen als neuen Abschnitt in `BlitziConfig` ergänzen, Texte in `blitzi_lang/en.json` und `blitzi_lang/de.json`.

**Neuer Begleiter:** in `companions/Species.java` eine Zeile ergänzen (Tierart, Seltenheit, Größe) und den Namen in die Sprachdateien eintragen.
**Neues Cosmetic:** Modell in `cosmetics/CosmeticModels.java` bauen und in `cosmetics/CosmeticItem.java` eintragen.
**Neues HUD-Element:** Klasse von `HudElement` ableiten (Zeilen über `lines()` oder eigenes `draw()`), in `hud/HudElements.ALL` eintragen, Namen `blitziessentials.hud.el.<id>` in die Sprachdateien.
**Neuer eingebauter Himmel:** in `sky/BuiltinSkies.java` eine `SkyDefinition` schreiben (Farbe pro Blickrichtung), in `ALL` eintragen, Namen `blitziessentials.sky.name.<id>` ergänzen.

Lokal bauen (nur mit PC): `./gradlew build` → `build/libs/blitziessentials-<version>.jar`.

## Stand: Was fertig ist und was man noch verbessern könnte

**Fertig und im Spiel getestet:** Hauptmenü, Slot Lock, Item-Größe, Item Glow, Inventar-Kits, Effekte (Mace, Totem, Kill),
Begleiter (27 Arten), Cosmetics (11 Rücken-Items), Key-System (Eingabe, Ablehnung, Freischaltung),
Auto-Update (gefundenes Update, falsche Prüfsumme wird abgelehnt, Download + Signaturprüfung, Austausch der Datei unter Linux),
Zoom, Hit Color (Mobs, Vorschau), Treffer-Sounds (eigene .ogg wird gefunden und dekodiert), HUD-Editor (alle Elemente,
Ziehen mit Einrasten, Element-Panel, Elemente-Liste, Export/Import, Balken-Modus), Custom Sky (alle 7 Himmel, eigenes Panorama
mit richtiger Ausrichtung, Tageszeit-Wechsel, Nether, Vorschaubilder), Fullbright (Nacht, Unterwasser, Überblenden), Sprachsystem (Englisch beim ersten Start auch bei deutschem Minecraft,
sofortiger Wechsel auf Deutsch und zurück, Tastenbelegungen bleiben in der Minecraft-Sprache), Design-Menü (alle 7 Themes,
Farben, Layout, Effekte, Export/Import, gespeicherte Themes, Menü-Größe und Unschärfe), Einstellungen (Tasten mit
Doppelbelegungs-Anzeige, Profile speichern/laden, Export/Import, Backups beim Start, Über-Seite), Bedienung in allen Menüs
(ein Selbsttest öffnet jedes Menü und findet keine Einstellung ohne Tooltip, „Seite zurücksetzen“ mit Bestätigung,
Darstellung auf sehr kleinem Bildschirm).

**Ideen zum Verbessern:**
- Design: Schriftgröße lässt sich noch nicht einstellen (die Menü-Größe skaliert Schrift und Elemente zusammen). Ein paar Ziergrafiken behalten im hellen Theme ihre eigenen Farben, zum Beispiel das Podest bei den Cosmetics und die Flaggen bei der Sprache.
- Kill-Effekte wurden nur mit der Vorschau getestet (ein zweiter echter Spieler fehlte im Test). Die Erkennung nutzt das Todes-Ereignis des Servers und die Lebenspunkte.
- Der Pixel-Zerfall könnte die echten Skin-Farben des Spielers benutzen statt fester Farben.
- Begleiter laufen nicht um Hindernisse herum (sie gleiten zur Zielposition und springen bei großer Entfernung hinterher).
- Begleiter-Tiere benutzen ihre Laufanimation. Spezielle Tier-Animationen (z. B. Sniffer schnüffeln) laufen nicht.
- Eigene Sounds für Begleiter und Cosmetics (zurzeit nur Partikel).
- Mehr Cosmetics-Animationen (z. B. Rücken-Item wackelt beim Springen) und eigene Texturen statt einfarbiger Würfel.
- Der Austausch unter Windows (Hilfsskript) und macOS konnte hier nicht getestet werden.
- Release-Notizen im Update-Banner anzeigen.
- Treffer-Sounds konnten im Test-Container nicht angehört werden (kein Audiogerät); das Laden und Dekodieren ist geprüft.
- Hit Color und Treffer-Sounds gegen echte Spieler wurden nur mit Mobs bzw. der Vorschau getestet.
- HUD: weitere Elemente (z. B. Kompass-Leiste, Durability-Warnung als Popup, Ziel-Info des anvisierten Spielers).
- Custom Sky: OptiFine-Himmelsformat (3×2-Raster) zusätzlich unterstützen; animierte eigene Himmel (mehrere Bilder).
- Custom Sky im Nether ist nur über dem Nether-Dach oder durch Lücken sichtbar, weil der Nether-Nebel sehr dicht ist.
- Fullbright: eigene Stufe für Höhlen/Unterwasser getrennt einstellbar.
