# Blitz-Obby (Roblox)

Ein Hindernisparcours rund um einen riesigen Blitz: 30 Level in 5 Welten, vom Startgarten bis über die Gewitterwolken.

**Fertige Datei:** `BlitzObby.rbxl`

## Spielen und veröffentlichen

Du brauchst [Roblox Studio](https://create.roblox.com) (kostenlos, nur Windows oder Mac).

1. `BlitzObby.rbxl` herunterladen und in Roblox Studio öffnen.
2. **F5** drücken, um zu testen.
3. **Datei → In Roblox veröffentlichen** auswählen und einen Namen eingeben.
4. Im [Creator Hub](https://create.roblox.com/dashboard/creations) einstellen, wer spielen darf.

Spielstände werden erst nach dem Veröffentlichen gespeichert. Damit das auch beim Testen in Studio geht, in den
Spieleinstellungen unter **Sicherheit** den Studio-Zugriff auf API-Dienste einschalten.

## Was drin ist

| Welt | Level | Neu dabei |
|---|---|---|
| Wolkenwiese | 1–6 | Sprünge, Laser, Balken, Sprungbrett |
| Kirschblüten-Garten | 7–12 | fahrende und verschwindende Plattformen, Kletterturm |
| Eisgipfel | 13–18 | Laufband gegen dich, Drehlaser |
| Lavaschlund | 19–24 | alles schneller und enger |
| Gewitterfront | 25–30 | Plattformen, in die der Blitz einschlägt (Gelb = weg da!) |

Dazu Checkpoints, 60 Münzen, ein Shop (4 Leuchtspuren, Turbo-Schuhe, Doppelsprung), Siege-Rangliste und Speichern.

## Ändern

- Preise, Belohnungen und Zeiten: in Studio unter `ReplicatedStorage > Config`.
- Teile verschieben oder umfärben: direkt in Studio unter `Workspace > Karte`.
- Ganze Level umbauen: `PLAN` in `bauen/baue.luau`, danach mit [Lune](https://github.com/lune-org/lune) neu bauen.
  Das **überschreibt** `BlitzObby.rbxl`, also auch Änderungen aus Studio.

```
cd roblox
lune run test/spielstand   # Spielregeln testen
lune run bauen/baue        # Datei bauen, prüft auch jeden Sprung
```
