-- Reine Spielregeln: verändert nur Tabellen und nutzt keine Roblox-Dienste.
-- Dadurch lässt sich alles außerhalb von Roblox testen (test/spielstand.luau).
local Spielstand = {}

function Spielstand.neu()
	return { level = 1, muenzen = 0, siege = 0, besitzt = {}, spur = "", gesammelt = {} }
end

-- Gespeicherte Daten übernehmen; fehlende oder kaputte Felder werden ersetzt.
function Spielstand.laden(roh: any, Config)
	local d = Spielstand.neu()
	if type(roh) ~= "table" then
		return d
	end
	for _, feld in { "level", "muenzen", "siege" } do
		local wert = roh[feld]
		if type(wert) == "number" and wert == wert then
			d[feld] = math.max(d[feld], math.floor(wert))
		end
	end
	d.level = math.min(d.level, Config.LETZTES_LEVEL + 1)
	for _, feld in { "besitzt", "gesammelt" } do
		if type(roh[feld]) == "table" then
			for schluessel, wert in roh[feld] do
				if type(schluessel) == "string" and wert == true then
					d[feld][schluessel] = true
				end
			end
		end
	end
	if type(roh.spur) == "string" and d.besitzt[roh.spur] then
		d.spur = roh.spur
	end
	return d
end

-- Gibt "level", "ziel" oder nil (ungültig) zurück.
function Spielstand.checkpoint(d, nummer, Config)
	if nummer ~= d.level + 1 or nummer > Config.LETZTES_LEVEL + 1 then
		return nil
	end
	d.level = nummer
	if nummer == Config.LETZTES_LEVEL + 1 then
		d.siege += 1
		d.muenzen += Config.MUENZEN_FUER_SIEG
		return "ziel"
	end
	d.muenzen += Config.MUENZEN_PRO_LEVEL
	return "level"
end

function Spielstand.muenze(d, id, Config)
	if d.gesammelt[id] then
		return false
	end
	d.gesammelt[id] = true
	d.muenzen += Config.MUENZEN_PRO_MUENZE
	return true
end

function Spielstand.neustart(d, Config)
	if d.level ~= Config.LETZTES_LEVEL + 1 then
		return false
	end
	d.level = 1
	d.gesammelt = {}
	return true
end

-- Kaufen oder (bei bereits gekauften Spuren) an- und ausziehen.
function Spielstand.shop(d, id, Config)
	for _, ware in Config.SHOP do
		if ware.id == id then
			if not d.besitzt[id] then
				if d.muenzen < ware.preis then
					return false, "Dir fehlen " .. (ware.preis - d.muenzen) .. " Münzen"
				end
				d.muenzen -= ware.preis
				d.besitzt[id] = true
				if ware.typ == "Spur" then
					d.spur = id
				end
				return true, ware.name .. " gekauft!"
			elseif ware.typ == "Spur" then
				d.spur = if d.spur == id then "" else id
				return true, ware.name .. (if d.spur == id then " angelegt" else " abgelegt")
			end
			return false, "Hast du schon"
		end
	end
	return false, "Gibt es nicht"
end

return Spielstand
