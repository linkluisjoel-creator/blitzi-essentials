-- Start: lune run test/regeln
local C = require("../src/Config")
local R = require("../src/Regeln")

local function summe(liste) local s = 0 for _, e in liste do s += e.chance end return s end
assert(summe(C.BLITZE) == 100 and summe(C.SELTENHEITEN) == 100, "Chancen müssen 100 ergeben")
assert(#C.EIER == #C.WELTEN)

local d = R.neu()
assert(R.fangen(d, 1, 1, false, C) == 1 and R.fangen(d, 1, 1, true, C) == 2 and d.energie == 3)
assert(R.fangen(d, 1, 2, false, C) == 0, "gesperrte Welt")
assert(R.fangen(d, 4, 1, false, C) == 37 and R.fangen(d, 1, 1, false, C) == 0, "Akku läuft nicht über")
assert(R.verkaufen(d, C) == 40 and d.muenzen == 40 and d.energie == 0)
assert(R.kaufen(d, "akku", C) and d.muenzen == 0 and d.akku == 2)
assert(not R.kaufen(d, "faenger", C) and not R.kaufen(d, "muenzen", C) and d.muenzen == 0)
d.muenzen = 1e12
assert(R.eiOeffnen(d, 2, 0, C) == nil and R.eiOeffnen(d, 1, 0, C) == "1-1" and R.eiOeffnen(d, 1, 0.999, C) == "1-4")
assert(R.eiOeffnen(d, 1, 0.7, C) == "1-2" and R.eiOeffnen(d, 1, 0.99, C) == "1-4" and #d.angelegt == 3)
assert(not R.anlegen(d, "1-4", C))
R.besteAnlegen(d, C)
assert(table.concat(d.angelegt, ",") == "1-4,1-4,1-2" and math.abs(R.bonus(d, C) - 3.2) < 1e-9)
assert(R.ablegen(d, "1-4") and not R.ablegen(d, "9-9") and not R.anlegen(d, "9-9", C) and not R.anlegen(d, {}, C))
for _ = 1, 20 do R.kaufen(d, "faenger", C) R.kaufen(d, "welt", C) end
assert(d.faenger == #C.FAENGER and d.welt == #C.WELTEN)
assert(R.aufsteigen(d, C) and d.faenger == 1 and d.muenzen == 0 and d.aufstiege == 1 and next(d.begleiter))
local kopie = R.laden(d, C)
assert(kopie.aufstiege == 1 and #kopie.angelegt == #d.angelegt)
local k = R.laden({ akku = 99, welt = 0, muenzen = 0 / 0, begleiter = { quatsch = 3, ["1-1"] = 1 }, angelegt = { "1-1", "1-1", 5 } }, C)
assert(k.akku == #C.AKKUS and k.welt == 1 and k.muenzen == 0 and #k.angelegt == 1)
assert(R.kurz(999) == "999" and R.kurz(1500) == "1,5 Tsd" and R.kurz(2e6) == "2 Mio", R.kurz(1500))

-- Tempo: ein einfacher Bot spielt, bis er zum ersten Mal aufsteigen kann
local function lauf(startwert)
	math.randomseed(startwert)
	local s, zeit, marken, eier = R.neu(), 0, {}, {}
	while s.muenzen < R.aufstiegPreis(s, C) and zeit < 86400 do
		repeat
			zeit += 1 / (0.8 + 0.1 * s.faenger)
		until R.fangen(s, R.ziehen(C.BLITZE, math.random()), s.welt, zeit % 280 > 240, C) == 0 or s.energie >= C.AKKUS[s.akku].platz
		zeit += 6
		R.verkaufen(s, C)
		repeat
			local gekauft = false
			if R.kaufen(s, "welt", C) then gekauft = true marken[s.welt] = zeit // 60 end
			for _, was in { "akku", "faenger" } do
				if R.kaufen(s, was, C) then gekauft = true end
			end
			if s.muenzen > C.EIER[s.welt].preis * 2 and (eier[s.welt] or 0) < 5 then
				eier[s.welt] = (eier[s.welt] or 0) + 1
				R.eiOeffnen(s, s.welt, math.random(), C)
				R.besteAnlegen(s, C)
				gekauft = true
			end
		until not gekauft
	end
	return zeit / 60, marken
end
for i = 1, 3 do
	local minuten, m = lauf(i)
	print(string.format("Bot %d: Welt 2/3/4/5 nach %s/%s/%s/%s min, erster Aufstieg nach %d min", i, tostring(m[2]), tostring(m[3]), tostring(m[4]), tostring(m[5]), minuten))
end
print("Alle Regel-Tests bestanden")
