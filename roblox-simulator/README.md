# Blitz-Simulator (Roblox)

Fange Blitze, fülle deinen Akku, verkaufe die Energie und schalte neue Welten und Begleiter frei.

**Fertige Datei:** `BlitzSimulator.rbxl`

## Spielen und veröffentlichen

Du brauchst [Roblox Studio](https://create.roblox.com) (kostenlos, nur Windows oder Mac).

1. `BlitzSimulator.rbxl` herunterladen und in Roblox Studio öffnen.
2. **F5** drücken, um zu testen.
3. **Datei → In Roblox veröffentlichen** auswählen. Erst danach werden Spielstände gespeichert.

## So funktioniert es

- **Fangen:** Lauf in die Nähe der Kugeln, die ein Blitz hinterlässt. Es gibt vier Sorten, der Superblitz (1 %) ist am meisten wert.
- **Verkaufen:** Ist der Akku voll, zeigt ein gelber Strahl zum grünen Feld.
- **Shop:** 10 Fänger (mehr Kraft und Reichweite) und 10 Akkus.
- **Welten:** 5 Inseln, jede gibt doppelt so viel Energie wie die davor.
- **Begleiter:** 5 Eier mit je 4 Tieren. Drei dürfen mitlaufen und bringen mehr Münzen.
- **Gewittersturm:** Alle 4 Minuten 40 Sekunden lang doppelte Energie und mehr Blitze.
- **Aufstieg:** Neu anfangen, Begleiter behalten und dauerhaft +50 % Münzen bekommen.

## Ändern

Preise, Chancen, Zeiten und Namen stehen in Studio unter `ReplicatedStorage > Config`.
Die Karte liegt unter `Workspace > Karte`.

Wer lieber hier im Ordner arbeitet, baut mit [Lune](https://github.com/lune-org/lune) neu. Das **überschreibt**
`BlitzSimulator.rbxl`, also auch Änderungen aus Studio.

```
cd roblox-simulator
lune run test/regeln   # Regeln und Spieltempo
lune run bauen/baue    # Datei bauen
lune run test/spiel    # Server und Client in einem Mini-Roblox durchspielen
```
