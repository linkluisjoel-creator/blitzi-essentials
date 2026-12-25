-- Start: lune run test/spielstand
local Config = require("../src/Config")
local S = require("../src/Spielstand")

local d = S.neu()
assert(S.checkpoint(d, 3, Config) == nil, "Level überspringen muss scheitern")
for n = 2, Config.LETZTES_LEVEL do
	assert(S.checkpoint(d, n, Config) == "level")
	assert(S.checkpoint(d, n, Config) == nil, "doppelter Checkpoint")
end
assert(not S.neustart(d, Config), "Neustart erst am Ziel")
assert(S.checkpoint(d, Config.LETZTES_LEVEL + 1, Config) == "ziel" and d.siege == 1)
assert(S.checkpoint(d, Config.LETZTES_LEVEL + 2, Config) == nil)
local vorher = d.muenzen
assert(S.muenze(d, "1-1", Config) and not S.muenze(d, "1-1", Config))
assert(d.muenzen == vorher + Config.MUENZEN_PRO_MUENZE)
assert(S.neustart(d, Config) and d.level == 1 and S.muenze(d, "1-1", Config))

d.muenzen = 60
assert(S.shop(d, "SpurBlitz", Config) and d.muenzen == 10 and d.spur == "SpurBlitz")
assert(S.shop(d, "SpurBlitz", Config) and d.spur == "" and d.muenzen == 10)
assert(not S.shop(d, "Turbo", Config) and d.muenzen == 10 and not d.besitzt.Turbo)
assert(not S.shop(d, "Quatsch", Config))

local g = S.laden({ level = 999, muenzen = -5, spur = "SpurEis", besitzt = { Turbo = true, x = 1 } }, Config)
assert(g.level == Config.LETZTES_LEVEL + 1 and g.muenzen == 0 and g.spur == "" and g.besitzt.Turbo and not g.besitzt.x)
assert(S.laden(nil, Config).level == 1)
print("Alle Spielregel-Tests bestanden")
