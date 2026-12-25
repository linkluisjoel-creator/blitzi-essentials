-- Alle Einstellungen des Spiels an einem Ort. Hier kannst du gefahrlos Zahlen ändern.
-- (In Roblox Studio: ReplicatedStorage > Config)
local Config = {}

Config.LETZTES_LEVEL = 30 -- Checkpoint 31 ist das Ziel
Config.LAUFTEMPO = 16
Config.SPRUNGHOEHE = 7.2
Config.TEMPO_BONUS = 4 -- zusätzliches Tempo mit den Turbo-Schuhen
Config.FALLHOEHE = 30 -- so tief unter dem Checkpoint gilt man als abgestürzt
Config.RESPAWN_ZEIT = 1

Config.MUENZEN_PRO_MUENZE = 5
Config.MUENZEN_PRO_LEVEL = 5
Config.MUENZEN_FUER_SIEG = 150

-- Blitz-Plattformen (Sekunden)
Config.BLITZ_PERIODE = 3.4
Config.BLITZ_WARNUNG = 1.2
Config.BLITZ_DAUER = 0.35

-- Verschwindende Plattformen (Sekunden)
Config.VERSCHWINDEN_NACH = 0.8
Config.WIEDER_DA_NACH = 2.5

Config.WELTEN = {
	{ name = "Wolkenwiese", uhrzeit = 13, dunst = { 199, 225, 255 }, dichte = 0.22 },
	{ name = "Kirschblüten-Garten", uhrzeit = 16.8, dunst = { 255, 196, 220 }, dichte = 0.28 },
	{ name = "Eisgipfel", uhrzeit = 9, dunst = { 205, 240, 255 }, dichte = 0.34 },
	{ name = "Lavaschlund", uhrzeit = 18.1, dunst = { 255, 130, 80 }, dichte = 0.36 },
	{ name = "Gewitterfront", uhrzeit = 21, dunst = { 80, 80, 130 }, dichte = 0.34 },
}
Config.LEVEL_PRO_WELT = 6

function Config.weltVon(level: number): number
	return math.clamp(math.ceil(level / Config.LEVEL_PRO_WELT), 1, #Config.WELTEN)
end

-- typ "Spur" = Leuchtspur hinter dem Spieler, typ "Kraft" = dauerhafte Fähigkeit
Config.SHOP = {
	{ id = "SpurBlitz", name = "Blitz-Spur", preis = 50, typ = "Spur", farben = { { 255, 226, 60 }, { 255, 255, 255 } } },
	{ id = "SpurKirsche", name = "Kirschblüten-Spur", preis = 100, typ = "Spur", farben = { { 255, 130, 180 }, { 255, 225, 238 } } },
	{ id = "SpurEis", name = "Eis-Spur", preis = 150, typ = "Spur", farben = { { 70, 200, 255 }, { 235, 252, 255 } } },
	{ id = "SpurLava", name = "Lava-Spur", preis = 200, typ = "Spur", farben = { { 255, 70, 20 }, { 255, 190, 40 } } },
	{ id = "Turbo", name = "Turbo-Schuhe", preis = 300, typ = "Kraft", text = "Du läufst schneller" },
	{ id = "Doppelsprung", name = "Doppelsprung", preis = 500, typ = "Kraft", text = "In der Luft nochmal springen" },
}

return Config
