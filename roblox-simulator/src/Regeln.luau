-- Reine Spielregeln ohne Roblox-Dienste. Server und Client benutzen dieselben Formeln,
-- entscheiden darf aber nur der Server. Tests: test/regeln.luau
local Regeln = {}

function Regeln.neu(): any
	return { muenzen = 0, energie = 0, faenger = 1, akku = 1, welt = 1, aufstiege = 0, begleiter = {}, angelegt = {} }
end

function Regeln.tier(Config, id: any): any
	if type(id) ~= "string" then
		return nil
	end
	local e, t = string.match(id, "^(%d+)-(%d+)$")
	local ei = Config.EIER[tonumber(e)]
	return ei and ei.tiere[tonumber(t)]
end

-- Gespeicherte Daten prüfen und übernehmen
function Regeln.laden(roh: any, Config): any
	local d = Regeln.neu()
	if type(roh) ~= "table" then
		return d
	end
	local grenzen = { muenzen = 1e300, energie = 1e300, aufstiege = 1e6, faenger = #Config.FAENGER, akku = #Config.AKKUS, welt = #Config.WELTEN }
	for feld, max in grenzen do
		local wert = roh[feld]
		if type(wert) == "number" and wert == wert then
			d[feld] = math.clamp(math.floor(wert), d[feld], max)
		end
	end
	d.energie = math.min(d.energie, Config.AKKUS[d.akku].platz)
	if type(roh.begleiter) == "table" then
		for id, menge in roh.begleiter do
			if Regeln.tier(Config, id) and type(menge) == "number" and menge >= 1 then
				d.begleiter[id] = math.floor(menge)
			end
		end
	end
	if type(roh.angelegt) == "table" then
		for _, id in roh.angelegt do
			Regeln.anlegen(d, id, Config)
		end
	end
	return d
end

function Regeln.bonus(d, Config): number
	local summe = 1
	for _, id in d.angelegt do
		summe += Regeln.tier(Config, id).bonus
	end
	return summe * (1 + d.aufstiege * Config.AUFSTIEG_BONUS)
end

-- Gibt die gefangene Energie zurück (0 = Akku voll)
function Regeln.fangen(d, blitz: number, welt: number, sturm: boolean, Config): number
	local frei = Config.AKKUS[d.akku].platz - d.energie
	if frei <= 0 or welt > d.welt then
		return 0
	end
	local menge = Config.BLITZE[blitz].wert * Config.FAENGER[d.faenger].kraft * Config.WELTEN[welt].faktor
	if sturm then
		menge *= Config.STURM_FAKTOR
	end
	menge = math.min(menge, frei)
	d.energie += menge
	return menge
end

function Regeln.verkaufen(d, Config): number
	local gewinn = math.floor(d.energie * Regeln.bonus(d, Config))
	d.energie = 0
	d.muenzen += gewinn
	return gewinn
end

local function bezahlen(d, preis: number): (boolean, string)
	if d.muenzen < preis then
		return false, "Dir fehlen " .. Regeln.kurz(preis - d.muenzen) .. " Münzen"
	end
	d.muenzen -= preis
	return true, ""
end

-- was = "faenger", "akku" oder "welt": kauft immer die nächste Stufe
function Regeln.kaufen(d, was: string, Config): (boolean, string)
	local listen = { faenger = Config.FAENGER, akku = Config.AKKUS, welt = Config.WELTEN }
	local liste = listen[was]
	if not liste then
		return false, "Gibt es nicht"
	end
	local naechste = liste[d[was] + 1]
	if not naechste then
		return false, "Schon das Beste!"
	end
	local ok, fehler = bezahlen(d, naechste.preis)
	if not ok then
		return false, fehler
	end
	d[was] += 1
	return true, naechste.name .. (if was == "welt" then " freigeschaltet!" else " gekauft!")
end

-- wuerfel: Zahl von 0 bis 1. Gibt die Nummer des gezogenen Eintrags zurück.
function Regeln.ziehen(liste, wuerfel: number): number
	local rest = wuerfel * 100
	for i, eintrag in liste do
		rest -= eintrag.chance
		if rest < 0 then
			return i
		end
	end
	return 1
end

-- Gibt die Id des neuen Begleiters zurück oder nil und den Grund
function Regeln.eiOeffnen(d, nummer: number, wuerfel: number, Config): (string?, string)
	local ei = Config.EIER[nummer]
	if not ei or nummer > d.welt then
		return nil, "Diese Welt ist noch gesperrt"
	end
	local ok, fehler = bezahlen(d, ei.preis)
	if not ok then
		return nil, fehler
	end
	local id = nummer .. "-" .. Regeln.ziehen(Config.SELTENHEITEN, wuerfel)
	d.begleiter[id] = (d.begleiter[id] or 0) + 1
	Regeln.anlegen(d, id, Config) -- klappt nur, wenn noch ein Platz frei ist
	return id, ""
end

local function anzahl(liste, id): number
	local n = 0
	for _, wert in liste do
		if wert == id then
			n += 1
		end
	end
	return n
end

function Regeln.anlegen(d, id: any, Config): boolean
	if type(id) ~= "string" or #d.angelegt >= Config.MAX_BEGLEITER or anzahl(d.angelegt, id) >= (d.begleiter[id] or 0) then
		return false
	end
	table.insert(d.angelegt, id)
	return true
end

function Regeln.ablegen(d, id: any): boolean
	local stelle = table.find(d.angelegt, id)
	if stelle then
		table.remove(d.angelegt, stelle)
	end
	return stelle ~= nil
end

function Regeln.sortiert(d, Config): { string }
	local ids = {}
	for id in d.begleiter do
		table.insert(ids, id)
	end
	table.sort(ids, function(a, b)
		local x, y = Regeln.tier(Config, a).bonus, Regeln.tier(Config, b).bonus
		return if x == y then a < b else x > y
	end)
	return ids
end

function Regeln.besteAnlegen(d, Config)
	d.angelegt = {}
	for _, id in Regeln.sortiert(d, Config) do
		while Regeln.anlegen(d, id, Config) do
		end
	end
end

function Regeln.aufstiegPreis(d, Config): number
	return Config.AUFSTIEG_PREIS * Config.AUFSTIEG_FAKTOR ^ d.aufstiege
end

-- Alles außer den Begleitern beginnt von vorne, dafür gibt es dauerhaft mehr Münzen
function Regeln.aufsteigen(d, Config): (boolean, string)
	local ok, fehler = bezahlen(d, Regeln.aufstiegPreis(d, Config))
	if not ok then
		return false, fehler
	end
	d.muenzen, d.energie, d.faenger, d.akku, d.welt = 0, 0, 1, 1, 1
	d.aufstiege += 1
	return true, "Aufstieg " .. d.aufstiege .. "! Du bekommst jetzt mehr Münzen"
end

function Regeln.kurz(zahl: number): string
	local endungen = { "", " Tsd", " Mio", " Mrd", " Bio", " Brd" }
	local stufe = 1
	while zahl >= 1000 and stufe < #endungen do
		zahl /= 1000
		stufe += 1
	end
	if stufe == 1 then
		return tostring(math.floor(zahl))
	end
	local text = string.format("%.1f", math.floor(zahl * 10) / 10)
	return (string.gsub(string.gsub(text, "%.0$", ""), "%.", ",")) .. endungen[stufe]
end

return Regeln
