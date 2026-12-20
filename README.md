# Blitzi Essentials

Clientseitige Fabric-Mod für **Minecraft 1.21.11** (Mod-ID `blitziessentials`).
Alles läuft nur bei dir im Client – Server brauchen nichts.

## Inhalt

- [Funktionen](#funktionen)
- [Die .jar über GitHub Actions herunterladen (ohne PC)](#die-jar-über-github-actions-herunterladen-ohne-pc)
- [Installieren](#installieren)
- [Key-System](#key-system)
- [Auto-Update und neue Versionen veröffentlichen](#auto-update-und-neue-versionen-veröffentlichen)
- [Ablauf für neue Nutzer](#ablauf-für-neue-nutzer)
- [Konfigurationsdateien](#konfigurationsdateien)
- [Projektaufbau für Entwickler](#projektaufbau-für-entwickler)

## Funktionen

### Hauptmenü (Taste M)
- Taste **M** öffnet das Hauptmenü (änderbar unter *Optionen → Steuerung → Tastenbelegung → Blitzi Essentials*).
- Dunkler, halbdurchsichtiger Hintergrund, abgerundete Kacheln mit Hover-Animation, sanftes Ein- und Ausblenden.
- Große Kacheln in der Mitte. Mit dem **Mausrad** scrollst du weich nach unten (rechts ist ein Scrollbalken, den man auch ziehen kann).
- Fest unten links **Cosmetics**, unten rechts **Begleiter**, in der Mitte **Zurück/Schließen**. Diese Leiste ist in jedem Untermenü sichtbar.
- Kacheln: **Slot Lock**, **Item-Größe**, **Item Glow**, **Inventar-Kits**, **Effekte**, **Einstellungen**.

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
- Nur **Rücken-Items**: Katana, Rucksack, gekreuzte Schwerter, Bogen, Köcher, Dreizack, Streitaxt, Schild,
  Umhang (mit Physik), Gitarre und Jetpack (mit Flammen).
- Links eine große, drehbare 3D-Vorschau deines Skins, die sich sofort aktualisiert. Rechts die Items als Karten und eine Farbauswahl.
- Ein Klick auf das aktive Item legt es wieder ab.
- Nur du siehst dein Cosmetic (es wird als Ebene auf dein eigenes Spielermodell gezeichnet).

### Einstellungen
- Animationen an/aus, Deckkraft des Menü-Hintergrunds, Config neu laden, **Automatisch aktualisieren**.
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
2. Bei **IGN** den Minecraft-Namen eintragen → **Run workflow**.
3. Nach ca. 20 Sekunden den Lauf öffnen. Der Key (`BLITZI-XXXXX-…`) steht in der **Zusammenfassung**. Kopieren und dem Spieler schicken.

Am PC geht es auch lokal: `BLITZI_PRIVATE_KEY=… python3 tools/blitzi_keys.py sign <IGN>` (braucht `pip install cryptography`).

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

## Konfigurationsdateien

| Datei | Inhalt |
|---|---|
| `config/blitziessentials.json` | Alle Einstellungen (Menü, Slot Lock, Item Glow, Kit-Anzeige, Effekte, Begleiter, Cosmetics) |
| `config/blitziessentials/kits.json` | Alle gespeicherten Kits und das aktive Kit |
| `config/blitziessentials/item_sizes.json` | Item-Größen (nur geänderte Items) und eigene Presets |
| `config/blitziessentials/license.json` | Dein Key |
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
tools/blitzi_keys.py            Schlüsselpaar erzeugen, Keys und Update-Signaturen erstellen
.github/workflows/              build (Artifact), keypair (Schlüsselpaar), key (Key erstellen), release (Release veröffentlichen)
  mixin/                        Mixins (Droppen, Items am Boden, Kit-Anzeige, Angriffe, Totem-Pakete, Kamera, Tier-Einfärbung)
```

**Neue Funktion hinzufügen:**
1. Klasse anlegen, die `BlitziFeature` implementiert, und in `FeatureManager.registerAll()` eintragen.
2. In `init()` eine Kachel mit `MenuRegistry.registerTile(...)` anmelden. Für die festen Buttons gibt es `MenuRegistry.setCosmeticsFactory(...)` bzw. `setCompanionsFactory(...)`.
3. Das Menü erbt von `BlitziScreen`. Damit sind Design, Animationen und die feste Leiste automatisch dabei.
4. Einstellungen als neuen Abschnitt in `BlitziConfig` ergänzen, Texte in `de_de.json` und `en_us.json`.

**Neuer Begleiter:** in `companions/Species.java` eine Zeile ergänzen (Tierart, Seltenheit, Größe) und den Namen in die Sprachdateien eintragen.
**Neues Cosmetic:** Modell in `cosmetics/CosmeticModels.java` bauen und in `cosmetics/CosmeticItem.java` eintragen.

Lokal bauen (nur mit PC): `./gradlew build` → `build/libs/blitziessentials-<version>.jar`.

## Stand: Was fertig ist und was man noch verbessern könnte

**Fertig und im Spiel getestet:** Hauptmenü, Slot Lock, Item-Größe, Item Glow, Inventar-Kits, Effekte (Mace, Totem, Kill),
Begleiter (27 Arten), Cosmetics (11 Rücken-Items), Key-System (Eingabe, Ablehnung, Freischaltung),
Auto-Update (gefundenes Update, falsche Prüfsumme wird abgelehnt, Download + Signaturprüfung, Austausch der Datei unter Linux).

**Ideen zum Verbessern:**
- Kill-Effekte wurden nur mit der Vorschau getestet (ein zweiter echter Spieler fehlte im Test). Die Erkennung nutzt das Todes-Ereignis des Servers und die Lebenspunkte.
- Der Pixel-Zerfall könnte die echten Skin-Farben des Spielers benutzen statt fester Farben.
- Begleiter laufen nicht um Hindernisse herum (sie gleiten zur Zielposition und springen bei großer Entfernung hinterher).
- Begleiter-Tiere benutzen ihre Laufanimation. Spezielle Tier-Animationen (z. B. Sniffer schnüffeln) laufen nicht.
- Eigene Sounds für Begleiter und Cosmetics (zurzeit nur Partikel).
- Mehr Cosmetics-Animationen (z. B. Rücken-Item wackelt beim Springen) und eigene Texturen statt einfarbiger Würfel.
- Der Austausch unter Windows (Hilfsskript) und macOS konnte hier nicht getestet werden.
- Release-Notizen im Update-Banner anzeigen.
