-- Alle Einstellungen des Spiels. Zahlen kannst du hier gefahrlos ändern.
-- (In Roblox Studio: ReplicatedStorage > Config)
local Config = {}

Config.LAUFTEMPO = 22
Config.WELT_ABSTAND = 190 -- Abstand der Inseln, muss zur gebauten Karte passen
Config.INSEL_RADIUS = 70
Config.MAX_BEGLEITER = 3 -- so viele laufen gleichzeitig mit
Config.AUFSTIEG_PREIS = 5000000
Config.AUFSTIEG_FAKTOR = 4 -- jeder weitere Aufstieg kostet so viel mal mehr
Config.AUFSTIEG_BONUS = 0.5 -- +50 % Münzen pro Aufstieg

Config.BLITZE_PRO_WELT = 40
Config.BLITZ_ABSTAND = 0.35 -- Sekunden zwischen zwei Einschlägen
Config.STURM_PAUSE = 240
Config.STURM_DAUER = 40
Config.STURM_FAKTOR = 2

-- chance: Gewicht, alle zusammen ergeben 100
Config.BLITZE = {
	{ name = "Funke", wert = 1, chance = 70, farbe = { 90, 200, 255 }, groesse = 1.8 },
	{ name = "Goldblitz", wert = 3, chance = 22, farbe = { 255, 220, 50 }, groesse = 2.3 },
	{ name = "Violettblitz", wert = 8, chance = 7, farbe = { 190, 90, 255 }, groesse = 2.9 },
	{ name = "Superblitz", wert = 40, chance = 1, farbe = { 255, 80, 140 }, groesse = 4 },
}

Config.WELTEN = {
	{ name = "Wolkenwiese", preis = 0, faktor = 1, uhrzeit = 13, dunst = { 199, 225, 255 } },
	{ name = "Kirschblüten-Garten", preis = 750, faktor = 2, uhrzeit = 16.8, dunst = { 255, 196, 220 } },
	{ name = "Eisgipfel", preis = 12000, faktor = 4, uhrzeit = 9, dunst = { 205, 240, 255 } },
	{ name = "Lavaschlund", preis = 200000, faktor = 8, uhrzeit = 18.1, dunst = { 255, 130, 80 } },
	{ name = "Gewitterfront", preis = 2000000, faktor = 16, uhrzeit = 21, dunst = { 80, 80, 130 } },
}

-- Fänger: mehr Kraft = mehr Energie pro Blitz, mehr Reichweite = du fängst von weiter weg
Config.FAENGER = {
	{ name = "Holzstab", preis = 0, kraft = 1, reichweite = 7, farbe = { 150, 110, 70 } },
	{ name = "Kupferstab", preis = 60, kraft = 2, reichweite = 8, farbe = { 215, 125, 70 } },
	{ name = "Eisenstab", preis = 300, kraft = 4, reichweite = 9, farbe = { 205, 210, 220 } },
	{ name = "Goldstab", preis = 1500, kraft = 8, reichweite = 10, farbe = { 255, 205, 50 } },
	{ name = "Kristallstab", preis = 7500, kraft = 16, reichweite = 11, farbe = { 110, 225, 255 } },
	{ name = "Blütenstab", preis = 35000, kraft = 32, reichweite = 12, farbe = { 255, 145, 190 } },
	{ name = "Froststab", preis = 150000, kraft = 64, reichweite = 13, farbe = { 190, 240, 255 } },
	{ name = "Magmastab", preis = 600000, kraft = 128, reichweite = 14, farbe = { 255, 95, 30 } },
	{ name = "Sturmstab", preis = 2000000, kraft = 256, reichweite = 15, farbe = { 135, 110, 255 } },
	{ name = "Donnergott-Stab", preis = 7000000, kraft = 512, reichweite = 17, farbe = { 255, 240, 120 } },
}

Config.AKKUS = {
	{ name = "Knopfzelle", preis = 0, platz = 40 },
	{ name = "Batterie", preis = 40, platz = 100 },
	{ name = "Doppelbatterie", preis = 200, platz = 250 },
	{ name = "Autobatterie", preis = 1000, platz = 700 },
	{ name = "Powerbank", preis = 5000, platz = 2000 },
	{ name = "Kraftzelle", preis = 25000, platz = 6000 },
	{ name = "Energiekern", preis = 110000, platz = 18000 },
	{ name = "Plasmatank", preis = 450000, platz = 55000 },
	{ name = "Sturmspeicher", preis = 1500000, platz = 160000 },
	{ name = "Blitzreaktor", preis = 5000000, platz = 500000 },
}

Config.SELTENHEITEN = {
	{ name = "Gewöhnlich", chance = 60, farbe = { 215, 220, 230 } },
	{ name = "Selten", chance = 28, farbe = { 90, 170, 255 } },
	{ name = "Episch", chance = 10, farbe = { 195, 100, 255 } },
	{ name = "Legendär", chance = 2, farbe = { 255, 200, 40 } },
}

-- Ein Ei pro Welt. Die vier Begleiter stehen in der Reihenfolge der Seltenheiten.
-- bonus 0.1 = +10 % Münzen beim Verkaufen
local function ei(name, preis, stufe, farbe, tiere)
	local boni = { 0.1, 0.2, 0.4, 1 }
	local liste = {}
	for i, tier in tiere do
		liste[i] = { name = tier[1], form = tier[2], farbe = tier[3], bonus = boni[i] * stufe, seltenheit = i }
	end
	return { name = name, preis = preis, farbe = farbe, tiere = liste }
end
Config.EIER = {
	ei("Wiesen-Ei", 100, 1, { 130, 215, 110 }, {
		{ "Funkelhase", "Hase", { 240, 240, 245 } }, { "Wiesenkatze", "Katze", { 245, 165, 80 } },
		{ "Donnerspatz", "Vogel", { 90, 160, 240 } }, { "Goldhase", "Hase", { 255, 205, 50 } } }),
	ei("Blüten-Ei", 1500, 1.5, { 255, 165, 200 }, {
		{ "Blütenhase", "Hase", { 255, 190, 215 } }, { "Sakura-Katze", "Katze", { 255, 130, 175 } },
		{ "Kranich", "Vogel", { 250, 250, 255 } }, { "Blütendrache", "Drache", { 235, 90, 150 } } }),
	ei("Frost-Ei", 20000, 2.5, { 150, 225, 255 }, {
		{ "Schneehase", "Hase", { 225, 245, 255 } }, { "Frostkatze", "Katze", { 130, 200, 245 } },
		{ "Eisvogel", "Vogel", { 40, 150, 220 } }, { "Frostdrache", "Drache", { 100, 215, 255 } } }),
	ei("Lava-Ei", 250000, 4, { 255, 105, 40 }, {
		{ "Gluthase", "Hase", { 200, 80, 50 } }, { "Magmakatze", "Katze", { 85, 60, 60 } },
		{ "Feuervogel", "Vogel", { 255, 130, 30 } }, { "Lavadrache", "Drache", { 235, 45, 25 } } }),
	ei("Sturm-Ei", 2500000, 6, { 120, 105, 215 }, {
		{ "Sturmhase", "Hase", { 125, 130, 175 } }, { "Gewitterkatze", "Katze", { 80, 75, 135 } },
		{ "Donnervogel", "Vogel", { 160, 110, 255 } }, { "Blitzdrache", "Drache", { 255, 225, 50 } } }),
}

return Config
