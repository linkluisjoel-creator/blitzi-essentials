-- Baut die fertige Roblox-Datei:  lune run bauen/baue
-- Erzeugt alle Level, prüft jeden Sprung auf Machbarkeit und packt die Skripte dazu.
local fs = require("@lune/fs")
local process = require("@lune/process")
local roblox = require("@lune/roblox")
local serde = require("@lune/serde")
local Config = require("../src/Config")

local Instance, Vector3, CFrame, Color3 = roblox.Instance, roblox.Vector3, roblox.CFrame, roblox.Color3
local Enum, UDim2 = roblox.Enum, roblox.UDim2
local M = Enum.Material
local rgb = Color3.fromRGB

local STUFE_LAENGE, STUFE_HOEHE, DREHUNG = 60, 8, math.rad(36)
local PAD_R, DICKE = 7, 1.5
local ANFANG, ENDE = 7, 53 -- Bereich zwischen zwei Checkpoints

local STIL = {
	{ boden = rgb(98, 190, 88), platte = { rgb(255, 214, 90), rgb(90, 180, 255), rgb(255, 128, 110) }, material = M.SmoothPlastic, fels = rgb(126, 98, 74) },
	{ boden = rgb(255, 176, 205), platte = { rgb(255, 236, 243), rgb(240, 120, 165), rgb(180, 140, 225) }, material = M.SmoothPlastic, fels = rgb(120, 86, 92) },
	{ boden = rgb(232, 246, 255), platte = { rgb(130, 214, 255), rgb(190, 236, 255), rgb(86, 160, 235) }, material = M.Ice, fels = rgb(120, 150, 185) },
	{ boden = rgb(74, 60, 62), platte = { rgb(112, 92, 90), rgb(150, 82, 58), rgb(92, 76, 84) }, material = M.Slate, fels = rgb(54, 42, 44) },
	{ boden = rgb(74, 74, 116), platte = { rgb(98, 98, 158), rgb(128, 108, 190), rgb(76, 112, 172) }, material = M.Metal, fels = rgb(44, 44, 70) },
}
local ROT = rgb(255, 40, 60)

-- Ersatz für CFrame.lookAt, das in Lune 0.10.4 eine falsche Drehung liefert
local function blickAuf(von, nach)
	local z = (von - nach).Unit
	local x = Vector3.new(0, 1, 0):Cross(z).Unit
	local cf = CFrame.fromMatrix(von, x, z:Cross(x), z)
	assert((cf * Vector3.new(0, 0, -(nach - von).Magnitude) - nach).Magnitude < 0.05, "Steg zeigt falsch")
	return cf
end

local game = Instance.new("DataModel")
local welt = game:GetService("Workspace")
local karte = Instance.new("Folder")
karte.Name = "Karte"
karte.Parent = welt

local anzahl = 0
local function teil(eltern, name, cf, groesse, farbe, material, extra)
	local p = Instance.new((extra and extra.klasse) or "Part")
	p.Name, p.CFrame, p.Size, p.Color, p.Material = name, cf, groesse, farbe, material or M.SmoothPlastic
	p.Anchored = true
	p.TopSurface, p.BottomSurface = Enum.SurfaceType.Smooth, Enum.SurfaceType.Smooth
	if extra then
		if extra.form then p.Shape = extra.form end
		if extra.geist then p.CanCollide, p.CanTouch = false, false end
		if extra.tag then p:AddTag(extra.tag) end
		for k, v in extra.attr or {} do p:SetAttribute(k, v) end
	end
	p.Parent = eltern
	anzahl += 1
	return p
end
local LIEGEND = CFrame.Angles(0, 0, math.rad(90))
local function scheibe(eltern, name, cf, hoehe, durchmesser, farbe, material, extra)
	extra = extra or {}
	extra.form = Enum.PartType.Cylinder
	return teil(eltern, name, cf * LIEGEND, Vector3.new(hoehe, durchmesser, durchmesser), farbe, material, extra)
end
local function kugel(eltern, name, cf, d, farbe, material)
	return teil(eltern, name, cf, Vector3.new(d, d, d), farbe, material, { form = Enum.PartType.Ball, geist = true })
end
local function schild(eltern, cf, text, breite, hoehe, farbe)
	local anker = teil(eltern, "Schild", cf, Vector3.new(1, 1, 1), farbe, nil, { geist = true })
	anker.Transparency = 1
	local b = Instance.new("BillboardGui")
	b.Size = UDim2.new(breite, 0, hoehe, 0)
	b.MaxDistance = 220
	b.Parent = anker
	local t = Instance.new("TextLabel")
	t.Size = UDim2.new(1, 0, 1, 0)
	t.BackgroundTransparency = 1
	t.Text, t.TextScaled, t.FontFace = text, true, roblox.Font.fromEnum(Enum.Font.GothamBold)
	t.TextColor3, t.TextStrokeColor3, t.TextStrokeTransparency = farbe, rgb(24, 26, 44), 0
	t.Parent = b
end

-- Sprungprüfung: wie weit kommt man bei diesem Höhenunterschied?
local G = 196.2
local function reichweite(steigung, v0)
	v0 = v0 or math.sqrt(2 * G * Config.SPRUNGHOEHE)
	local rest = v0 * v0 - 2 * G * steigung
	if rest <= 0 then return 0 end
	return Config.LAUFTEMPO * (v0 + math.sqrt(rest)) / G
end

-- Ein Level: S sammelt Plattformen in Laufrichtung (z), damit sie geprüft werden können
local function stufe(frame, nr)
	local ordner = Instance.new("Folder")
	ordner.Name = string.format("Level%02d", nr)
	ordner.Parent = karte
	local w = Config.weltVon(nr)
	local S = { ordner = ordner, frame = frame, stil = STIL[w], welt = w, nr = nr, weg = {}, farbe = nr, muenzen = 0 }
	function S.cf(x, y, z) return frame * CFrame.new(x, y, -z) end
	function S.merke(z1, z2, y1, y2, x, b, wurf)
		table.insert(S.weg, { z1 = z1, z2 = z2, y1 = y1, y2 = y2 or y1, x = x or 0, b = b or 8, wurf = wurf })
	end
	function S.platte(z1, z2, y, x, b, extra)
		S.farbe += 1
		S.merke(z1, z2, y, y, x, b)
		local l = z2 - z1
		return teil(ordner, "Plattform", S.cf(x or 0, y - DICKE / 2, (z1 + z2) / 2), Vector3.new(b or 8, DICKE, l),
			S.stil.platte[S.farbe % 3 + 1], S.stil.material, extra)
	end
	-- Steg zwischen zwei Punkten (x, y, z), auch schräg
	function S.steg(a, b, breite, extra)
		S.farbe += 1
		local p1, p2 = S.cf(a[1], a[2], a[3]), S.cf(b[1], b[2], b[3])
		local cf = blickAuf((p1.Position + p2.Position) / 2, p2.Position)
		return teil(ordner, "Steg", cf * CFrame.new(0, -DICKE / 2, 0),
			Vector3.new(breite, DICKE, (p2.Position - p1.Position).Magnitude + 0.4), S.stil.platte[S.farbe % 3 + 1],
			S.stil.material, extra), cf
	end
	function S.tod(cf, groesse, tag, attr)
		local p = teil(ordner, "Laser", cf, groesse, ROT, M.Neon, { tag = "Tod", geist = true, attr = attr })
		if tag then p:AddTag(tag) end
		return p
	end
	function S.muenze(x, y, z)
		S.muenzen += 1
		scheibe(ordner, "Muenze", S.cf(x, y + 3, z) * CFrame.Angles(math.rad(90), 0, 0), 0.4, 2.4, rgb(255, 205, 40), M.Neon,
			{ tag = "Muenze", geist = true, attr = { Id = nr .. "-" .. S.muenzen } })
	end
	return S
end

-- n Plattformen mit Lücke g gleichmäßig verteilen; ruft f(i, z1, z2, y) auf
local function reihe(n, g, f)
	local l = (ENDE - ANFANG - (n + 1) * g) / n
	assert(l >= 2, "Plattformen zu kurz")
	for i = 1, n do
		local z1 = ANFANG + g * i + l * (i - 1)
		f(i, z1, z1 + l, STUFE_HOEHE * i / (n + 1))
	end
end

local T = {}
function T.sprung(S, o)
	reihe(o.n, o.luecke, function(i, z1, z2, y)
		local x = (o.seite or 0) * (if i % 2 == 0 then 1 else -1)
		S.platte(z1, z2, y, x, o.breite or 7)
		if i == 2 or i == o.n then S.muenze(x, y, (z1 + z2) / 2) end
	end)
end
function T.rampe(S, o)
	local extra = o.band and { tag = "Laufband", attr = { Tempo = o.band } }
	local steg, cf = S.steg({ 0, 0, 6 }, { 0, STUFE_HOEHE, 54 }, 10, extra)
	if o.band then
		steg.Color, steg.Material = rgb(60, 110, 200), M.DiamondPlate
	end
	S.merke(6, 54, 0, STUFE_HOEHE)
	for i = 1, o.laser do
		local z = 24 - 48 * i / (o.laser + 1)
		S.tod(cf * CFrame.new(0, 0.9, z), Vector3.new(10, 1.8, 1.2))
	end
	S.muenze(3, 2.8, 24)
	S.muenze(-3, 5.6, 40)
end
function T.balken(S, o)
	local punkte = { { 0, 0, 6 } }
	for i = 1, o.n do
		table.insert(punkte, { if i % 2 == 0 then -o.seite else o.seite, STUFE_HOEHE * i / (o.n + 1), 6 + 48 * i / (o.n + 1) })
	end
	table.insert(punkte, { 0, STUFE_HOEHE, 54 })
	for i = 2, #punkte do
		S.steg(punkte[i - 1], punkte[i], o.breite)
		if i < #punkte then
			local p = punkte[i]
			scheibe(S.ordner, "Knoten", S.cf(p[1], p[2] - 0.7, p[3]), DICKE, 5, S.stil.boden, S.stil.material)
			if i <= 3 then S.muenze(p[1], p[2], p[3]) end
		end
	end
	S.merke(6, 54, 0, STUFE_HOEHE)
end
function T.beweger(S, o)
	reihe(o.n, o.luecke, function(i, z1, z2, y)
		S.platte(z1, z2, y, 0, o.breite, { tag = "Beweger", attr = { Weite = o.weite, Periode = o.periode, Phase = i * 0.3 } })
		if i <= 2 then S.muenze(0, y, (z1 + z2) / 2) end
	end)
end
function T.verschwinden(S, o)
	reihe(o.n, o.luecke, function(i, z1, z2, y)
		local p = S.platte(z1, z2, y, 0, o.breite, { tag = "Verschwindet" })
		p.Material = M.Glass
		if i == 2 or i == o.n then S.muenze(0, y, (z1 + z2) / 2) end
	end)
end
function T.dreher(S, o)
	reihe(2, 3.4, function(i, z1, z2, y)
		local z, d = (z1 + z2) / 2, z2 - z1
		S.merke(z1, z2, y)
		scheibe(S.ordner, "Drehscheibe", S.cf(0, y - DICKE / 2, z), DICKE, d, S.stil.platte[i], S.stil.material)
		scheibe(S.ordner, "Achse", S.cf(0, y + 1.5, z), 3, 2, S.stil.fels, M.Metal)
		S.tod(S.cf(0, y + 0.9, z), Vector3.new(d - 1, 1, 1), "Dreher", { Tempo = if i == 1 then o.tempo else -o.tempo })
		S.muenze(d / 2 - 2.5, y, z)
	end)
end
function T.turm(S, o)
	S.platte(11, 16, 1)
	teil(S.ordner, "Leiter", S.cf(0, 7, 17), Vector3.new(2, 12, 2), S.stil.fels, M.Metal, { klasse = "TrussPart" })
	S.platte(18, 26, 12)
	S.weg[#S.weg].leiter = true
	S.platte(26 + o.luecke, 38, 11, -2)
	S.platte(38 + o.luecke, 48, 9.5, 2)
	S.muenze(0, 12, 22)
	S.muenze(-2, 11, 36)
	if o.laser then S.tod(S.cf(0, 12.9, 22), Vector3.new(8, 1.8, 1)) end
end
function T.trampolin(S, o)
	S.platte(11, 18, 1)
	S.weg[#S.weg].wurf = o.kraft
	scheibe(S.ordner, "Sprungbrett", S.cf(0, 1.15, 15.5), 0.4, 4.5, rgb(90, 255, 140), M.Neon, { tag = "Sprungbrett", geist = true, attr = { Kraft = o.kraft } })
	S.platte(28, 38, 10, 0, 10)
	S.platte(38 + o.luecke, 49, 9)
	S.muenze(0, 14, 24)
	S.muenze(0, 9, 47)
end
function T.blitz(S, o)
	reihe(o.n, o.luecke, function(i, z1, z2, y)
		local p = S.platte(z1, z2, y, 0, o.breite, { tag = "Blitz", attr = { Phase = (i * o.versatz) % 1 } })
		if o.weg then p:AddTag("Verschwindet") end
		if i == 2 or i == o.n then S.muenze(0, y, (z1 + z2) / 2) end
	end)
end

local PLAN = {
	-- Wolkenwiese
	{ T.sprung, { n = 5, luecke = 3.5 } }, { T.sprung, { n = 5, luecke = 4, seite = 3 } }, { T.rampe, { laser = 2 } },
	{ T.balken, { n = 2, seite = 4, breite = 3 } }, { T.trampolin, { kraft = 115, luecke = 4 } }, { T.sprung, { n = 5, luecke = 5, breite = 5 } },
	-- Kirschblüten-Garten
	{ T.beweger, { n = 3, luecke = 4, breite = 9, weite = 5, periode = 6 } }, { T.sprung, { n = 5, luecke = 5, seite = 4.5, breite = 6 } }, { T.turm, { luecke = 5 } },
	{ T.verschwinden, { n = 5, luecke = 3.6, breite = 8 } }, { T.rampe, { laser = 4 } }, { T.balken, { n = 3, seite = 5, breite = 2 } },
	-- Eisgipfel
	{ T.rampe, { laser = 0, band = 8 } }, { T.verschwinden, { n = 5, luecke = 4.6, breite = 6 } }, { T.dreher, { tempo = 1.3 } },
	{ T.trampolin, { kraft = 112, luecke = 6 } }, { T.beweger, { n = 4, luecke = 4.5, breite = 7, weite = 7, periode = 5 } }, { T.sprung, { n = 4, luecke = 6.4, breite = 4 } },
	-- Lavaschlund
	{ T.rampe, { laser = 5 } }, { T.dreher, { tempo = 1.9 } }, { T.rampe, { laser = 3, band = 7 } },
	{ T.turm, { luecke = 6, laser = true } }, { T.verschwinden, { n = 5, luecke = 5.4, breite = 4 } }, { T.beweger, { n = 4, luecke = 5.5, breite = 6, weite = 8, periode = 4.4 } },
	-- Gewitterfront
	{ T.blitz, { n = 4, luecke = 3.6, breite = 9, versatz = 0.5 } }, { T.balken, { n = 4, seite = 6, breite = 1.3 } }, { T.blitz, { n = 5, luecke = 4.6, breite = 6, versatz = 0.3 } },
	{ T.dreher, { tempo = 2.3 } }, { T.blitz, { n = 5, luecke = 4.8, breite = 6, versatz = 0.4, weg = true } }, { T.blitz, { n = 5, luecke = 5.8, breite = 5, versatz = 0.35 } },
}
assert(#PLAN == Config.LETZTES_LEVEL, "PLAN passt nicht zu Config.LETZTES_LEVEL")

local function pruefen(S)
	local vor = { z2 = 6.5, y2 = 0, x = 0, b = 8 }
	table.insert(S.weg, { z1 = 53.5, y1 = STUFE_HOEHE, x = 0, b = 8 })
	for i, p in S.weg do
		if not p.leiter then
			local seitlich = math.max(0, math.abs(p.x - vor.x) - (p.b + vor.b) / 2)
			local luecke = math.sqrt(math.max(0, p.z1 - vor.z2) ^ 2 + seitlich ^ 2)
			local max = reichweite(p.y1 - vor.y2, vor.wurf)
			assert(luecke <= max * 0.92, string.format("Level %d, Sprung %d: Lücke %.1f, möglich %.1f", S.nr, i, luecke, max))
		end
		vor = p
	end
	assert(S.muenzen == 2, "Level " .. S.nr .. " braucht 2 Münzen")
end

-- Deko: kleine Insel mit Baum, Kristall, Lavastein oder Laterne
local function deko(eltern, cf, w, mass)
	local function k(x, y, z) return cf * CFrame.new(x * mass, y * mass, z * mass) end
	if w <= 2 then
		local laub = if w == 1 then rgb(70, 165, 75) else rgb(255, 150, 190)
		scheibe(eltern, "Stamm", k(0, 3, 0), 6 * mass, 1.4 * mass, rgb(110, 76, 52), M.Wood)
		kugel(eltern, "Laub", k(0, 7.5, 0), 6 * mass, laub, M.Grass)
		kugel(eltern, "Laub", k(2.2, 6.4, 1), 4.2 * mass, laub, M.Grass)
		kugel(eltern, "Laub", k(-2, 6.6, -1), 4.4 * mass, laub, M.Grass)
	elseif w == 3 then
		for i, h in { 8, 5, 4 } do
			teil(eltern, "Kristall", k((i - 2) * 1.8, h / 2 - 0.5, i % 2) * CFrame.Angles(0.1 * i, i, 0.16 * (i - 2)),
				Vector3.new(1.5, h, 1.5) * mass, rgb(130, 220, 255), M.Glass, { geist = true })
		end
	elseif w == 4 then
		kugel(eltern, "Lavastein", k(0, 1, 0), 5 * mass, rgb(50, 40, 42), M.Slate)
		kugel(eltern, "Glut", k(0.8, 2.6, 0.5), 3 * mass, rgb(255, 110, 20), M.Neon)
	else
		scheibe(eltern, "Mast", k(0, 4, 0), 8 * mass, 0.7 * mass, rgb(50, 50, 80), M.Metal)
		kugel(eltern, "Lampe", k(0, 8.6, 0), 2 * mass, rgb(255, 226, 60), M.Neon)
	end
end
local function insel(eltern, cf, d, stil)
	scheibe(eltern, "Fels", cf * CFrame.new(0, -2.4, 0), 2.8, d * 0.86, stil.fels, M.Slate)
	scheibe(eltern, "Fels", cf * CFrame.new(0, -5, 0), 3, d * 0.6, stil.fels, M.Slate)
	scheibe(eltern, "Fels", cf * CFrame.new(0, -7.6, 0), 3, d * 0.3, stil.fels, M.Slate)
end

local function checkpoint(frame, nr)
	local w = Config.weltVon(nr)
	local stil = STIL[w]
	scheibe(karte, "Checkpoint" .. nr, frame * CFrame.new(0, -0.5, 0), 1, PAD_R * 2, stil.boden, stil.material,
		{ tag = "Checkpoint", attr = { Nummer = nr } })
	insel(karte, frame, PAD_R * 2, stil)
	-- Level 1 startet hinten in der Lobby
	local s = teil(karte, "Start" .. nr, frame * CFrame.new(0, 0.05, if nr == 1 then 34 else 0), Vector3.new(6, 0.3, 6),
		rgb(235, 235, 245), M.Neon, { klasse = "SpawnLocation", geist = true, tag = "Startpunkt", attr = { Nummer = nr } })
	s.Neutral, s.Duration = true, 0
	if nr > 1 then
		local seite = frame * CFrame.new(15, -1, 2)
		scheibe(karte, "Insel", seite * CFrame.new(0, -0.5, 0), 1, 10, stil.boden, stil.material)
		insel(karte, seite, 10, stil)
		deko(karte, seite, w, 1)
	end
	if nr <= Config.LETZTES_LEVEL then
		schild(karte, frame * CFrame.new(-6, 4, -2), tostring(nr), 4, 3, rgb(255, 255, 255))
		if (nr - 1) % Config.LEVEL_PRO_WELT == 0 then
			for _, x in { -5.5, 5.5 } do
				teil(karte, "Tor", frame * CFrame.new(x, 5, -2), Vector3.new(1.4, 10, 1.4), stil.platte[2], M.SmoothPlastic)
			end
			teil(karte, "Tor", frame * CFrame.new(0, 10.6, -2), Vector3.new(14, 1.4, 1.8), stil.platte[1], M.SmoothPlastic)
			schild(karte, frame * CFrame.new(0, 14, -2), Config.WELTEN[w].name, 22, 4, rgb(255, 226, 60))
		end
	end
end

-- Karte bauen: Spirale nach oben
local frame = CFrame.new(0, 100, 0)
local start, summe = frame, Vector3.new(0, 0, 0)
for nr = 1, Config.LETZTES_LEVEL do
	if nr <= 10 then summe += frame.Position end
	checkpoint(frame, nr)
	local S = stufe(frame, nr)
	PLAN[nr][1](S, PLAN[nr][2])
	pruefen(S)
	frame = frame * CFrame.new(0, STUFE_HOEHE, -STUFE_LAENGE) * CFrame.Angles(0, DREHUNG, 0)
end
checkpoint(frame, Config.LETZTES_LEVEL + 1)
local mitte = Vector3.new(summe.X / 10, 0, summe.Z / 10)

-- Lobby
local lobby = start * CFrame.new(0, 0, 31)
scheibe(karte, "Lobby", lobby * CFrame.new(0, -0.6, 0), 1, 52, STIL[1].boden, M.Grass)
insel(karte, lobby, 52, STIL[1])
for i = 1, 8 do
	local a = math.rad(35 + (i - 1) * 290 / 7)
	deko(karte, lobby * CFrame.new(-math.sin(a) * 21, 0, -math.cos(a) * 21) * CFrame.Angles(0, i, 0), if i % 2 == 0 then 1 else 2, 0.9 + (i % 3) * 0.2)
end
schild(karte, start * CFrame.new(0, 21, 0), "BLITZ-OBBY", 40, 8, rgb(255, 226, 60))

-- Zielinsel mit Pokal
local ziel = frame * CFrame.new(0, 0, -24)
scheibe(karte, "Zielinsel", ziel * CFrame.new(0, -0.6, 0), 1, 40, rgb(240, 240, 255), M.SmoothPlastic)
insel(karte, ziel, 40, STIL[5])
local gold = rgb(255, 200, 40)
scheibe(karte, "Sockel", ziel * CFrame.new(0, 1, 0), 3, 9, rgb(60, 60, 95), M.Marble)
scheibe(karte, "Pokal", ziel * CFrame.new(0, 4, 0), 4, 1.6, gold, M.Neon)
scheibe(karte, "Pokal", ziel * CFrame.new(0, 7.5, 0), 4, 6, gold, M.Neon)
schild(karte, ziel * CFrame.new(0, 16, 0), "GESCHAFFT!", 26, 6, rgb(255, 226, 60))

-- Riesiger Blitz in der Mitte und Gewitterwolken darüber
local deckel = 100 + STUFE_HOEHE * Config.LETZTES_LEVEL + 45
local punkte, y, seite = {}, 60, 1
while y < deckel do
	table.insert(punkte, mitte + Vector3.new(seite * 14, y, 0))
	seite, y = -seite, y + (if seite > 0 then 14 else 46)
end
for i = 2, #punkte do
	local a, b = punkte[i - 1], punkte[i]
	teil(karte, "Riesenblitz", blickAuf((a + b) / 2, b), Vector3.new(7, 7, (b - a).Magnitude + 5), rgb(255, 220, 70), M.Neon, { geist = true })
end
for i = 1, 16 do
	local a, r = i * 2.4, 10 + (i % 4) * 14
	kugel(karte, "Wolke", CFrame.new(mitte + Vector3.new(math.cos(a) * r, deckel + (i % 3) * 7, math.sin(a) * r)), 34 + (i % 5) * 6,
		if i % 2 == 0 then rgb(70, 72, 104) else rgb(96, 98, 134), M.SmoothPlastic)
end

-- Einstellungen des Spiels
welt.Gravity = G
welt.StreamingEnabled = false
welt.FallenPartsDestroyHeight = -200
local starter = game:GetService("StarterPlayer")
starter.CharacterWalkSpeed = Config.LAUFTEMPO
starter.CharacterUseJumpPower = false
starter.CharacterJumpHeight = Config.SPRUNGHOEHE
local licht = game:GetService("Lighting")
licht.ClockTime, licht.Brightness, licht.GlobalShadows = 13, 2.5, true
licht.Ambient, licht.OutdoorAmbient = rgb(90, 90, 110), rgb(140, 140, 160)
local luft = Instance.new("Atmosphere")
luft.Density, luft.Haze, luft.Color = 0.22, 1, rgb(199, 225, 255)
luft.Parent = licht
local bloom = Instance.new("BloomEffect")
bloom.Intensity, bloom.Size, bloom.Threshold = 0.5, 20, 1.6
bloom.Parent = licht
game:GetService("Players").CharacterAutoLoads = false

-- Skripte
local function skript(klasse, name, datei, eltern)
	local s = Instance.new(klasse)
	s.Name = name
	s.Source = fs.readFile("src/" .. datei)
	s.Parent = eltern
end
local rs, sss = game:GetService("ReplicatedStorage"), game:GetService("ServerScriptService")
local clientOrdner = Instance.new("StarterPlayerScripts")
clientOrdner.Parent = starter
skript("ModuleScript", "Config", "Config.luau", rs)
skript("ModuleScript", "Spielstand", "Spielstand.luau", sss)
skript("Script", "Server", "Server.server.luau", sss)
skript("LocalScript", "Hindernisse", "Hindernisse.client.luau", clientOrdner)
skript("LocalScript", "Anzeige", "Anzeige.client.luau", clientOrdner)
local remotes = Instance.new("Folder")
remotes.Name = "Remotes"
remotes.Parent = rs
for _, name in { "Treffer", "Checkpoint", "Muenze", "Neustart", "Meldung", "Shop" } do
	local r = Instance.new(if name == "Shop" then "RemoteFunction" else "RemoteEvent")
	r.Name = name
	r.Parent = remotes
end

fs.writeFile("BlitzObby.rbxl", roblox.serializePlace(game))
print(string.format("BlitzObby.rbxl gebaut: %d Level, %d Teile, alle Sprünge machbar", #PLAN, anzahl))

-- Optional: Teile als JSON für eine Vorschau (lune run bauen/baue vorschau.json)
if process.args[1] then
	local liste = {}
	for _, p in karte:GetDescendants() do
		if p:IsA("BasePart") and p.Transparency < 1 then
			local form = if p.ClassName == "Part" then p.Shape.Name else "Block"
			table.insert(liste, { n = p.Name, f = form, s = { p.Size.X, p.Size.Y, p.Size.Z }, m = { p.CFrame:GetComponents() },
				c = { p.Color.R, p.Color.G, p.Color.B }, neon = p.Material == M.Neon })
		end
	end
	fs.writeFile(process.args[1], serde.encode("json", liste))
end
