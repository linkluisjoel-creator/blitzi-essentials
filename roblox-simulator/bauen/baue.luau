-- Baut die fertige Roblox-Datei:  lune run bauen/baue
-- Mit Dateiname dahinter werden zusätzlich alle Teile als JSON für eine Vorschau gespeichert.
local fs = require("@lune/fs")
local process = require("@lune/process")
local roblox = require("@lune/roblox")
local serde = require("@lune/serde")
local Config = require("../src/Config")
local Regeln = require("../src/Regeln")

local Instance, Vector3, CFrame, Color3 = roblox.Instance, roblox.Vector3, roblox.CFrame, roblox.Color3
local Enum, UDim2 = roblox.Enum, roblox.UDim2
local M = Enum.Material
local rgb = Color3.fromRGB
local v3 = Vector3.new
local R = Config.INSEL_RADIUS

local STIL = {
	{ boden = rgb(98, 190, 88), weg = rgb(222, 200, 150), material = M.Grass, fels = rgb(126, 98, 74) },
	{ boden = rgb(255, 176, 205), weg = rgb(255, 232, 240), material = M.Grass, fels = rgb(120, 86, 92) },
	{ boden = rgb(228, 244, 255), weg = rgb(140, 205, 245), material = M.Snow, fels = rgb(120, 150, 185) },
	{ boden = rgb(78, 62, 62), weg = rgb(255, 120, 40), material = M.Basalt, fels = rgb(54, 42, 44) },
	{ boden = rgb(78, 78, 122), weg = rgb(130, 115, 210), material = M.Slate, fels = rgb(44, 44, 70) },
}
local GELB, DUNKEL = rgb(255, 220, 50), rgb(24, 26, 44)

local game = Instance.new("DataModel")
local welt = game:GetService("Workspace")
local function ordner(name)
	local o = Instance.new("Folder")
	o.Name = name
	o.Parent = welt
	return o
end
local karte = ordner("Karte")
ordner("Blitze")

local anzahl = 0
local function teil(name, cf, groesse, farbe, material, geist, form)
	local p = Instance.new("Part")
	p.Name, p.CFrame, p.Size, p.Color, p.Material = name, cf, groesse, farbe, material or M.SmoothPlastic
	p.Anchored = true
	p.TopSurface, p.BottomSurface = Enum.SurfaceType.Smooth, Enum.SurfaceType.Smooth
	if form then p.Shape = form end
	if geist then p.CanCollide, p.CanTouch, p.CanQuery = false, false, false end
	p.Parent = karte
	anzahl += 1
	return p
end
local LIEGEND = CFrame.Angles(0, 0, math.rad(90))
local function scheibe(name, cf, hoehe, d, farbe, material, geist)
	return teil(name, cf * LIEGEND, v3(hoehe, d, d), farbe, material, geist, Enum.PartType.Cylinder)
end
local function kugel(name, cf, d, farbe, material)
	return teil(name, cf, v3(d, d, d), farbe, material, true, Enum.PartType.Ball)
end
local function schild(eltern, versatz, breite, hoehe, zeilen, weite)
	local b = Instance.new("BillboardGui")
	b.Size, b.StudsOffset, b.MaxDistance = UDim2.new(breite, 0, hoehe, 0), v3(0, versatz, 0), weite or 160
	b.Parent = eltern
	local gesamt, y = 0, 0
	for _, z in zeilen do gesamt += z[3] end
	for _, z in zeilen do
		local t = Instance.new("TextLabel")
		t.Position, t.Size = UDim2.new(0, 0, y / gesamt, 0), UDim2.new(1, 0, z[3] / gesamt, 0)
		t.BackgroundTransparency = 1
		t.Text, t.TextScaled, t.FontFace = z[1], true, roblox.Font.fromEnum(Enum.Font.GothamBold)
		t.TextColor3, t.TextStrokeColor3, t.TextStrokeTransparency = z[2], DUNKEL, 0
		t.Parent = b
		y += z[3]
	end
end
local function prompt(eltern, aktion, objekt, attribut, wert)
	local p = Instance.new("ProximityPrompt")
	p.ActionText, p.ObjectText = aktion, objekt
	p.HoldDuration, p.MaxActivationDistance, p.RequiresLineOfSight = 0.2, 14, false
	p:SetAttribute(attribut, wert)
	p.Parent = eltern
end

local function deko(cf, w, mass)
	local function k(x, y, z) return cf * CFrame.new(x * mass, y * mass, z * mass) end
	if w <= 2 then
		local laub = if w == 1 then rgb(70, 165, 75) else rgb(255, 150, 190)
		scheibe("Stamm", k(0, 3, 0), 6 * mass, 1.4 * mass, rgb(110, 76, 52), M.Wood)
		kugel("Laub", k(0, 7.5, 0), 6 * mass, laub, M.Grass)
		kugel("Laub", k(2.2, 6.4, 1), 4.2 * mass, laub, M.Grass)
		kugel("Laub", k(-2, 6.6, -1), 4.4 * mass, laub, M.Grass)
	elseif w == 3 then
		for i, h in { 8, 5, 4 } do
			teil("Kristall", k((i - 2) * 1.8, h / 2 - 0.5, i % 2) * CFrame.Angles(0.1 * i, i, 0.16 * (i - 2)), v3(1.5, h, 1.5) * mass, rgb(130, 220, 255), M.Glass)
		end
	elseif w == 4 then
		scheibe("Vulkan", k(0, 1.5, 0), 3 * mass, 9 * mass, rgb(50, 40, 42), M.Basalt)
		scheibe("Vulkan", k(0, 4, 0), 2.4 * mass, 6 * mass, rgb(60, 46, 46), M.Basalt)
		scheibe("Glut", k(0, 5.3, 0), 0.4 * mass, 4 * mass, rgb(255, 110, 20), M.Neon)
	else
		scheibe("Mast", k(0, 5, 0), 10 * mass, 0.8 * mass, rgb(50, 50, 80), M.Metal)
		for i = 1, 3 do scheibe("Spule", k(0, 4 + i * 1.6, 0), 0.5 * mass, 3 * mass, rgb(150, 110, 255), M.Neon) end
		kugel("Lampe", k(0, 11, 0), 2.4 * mass, GELB, M.Neon)
	end
end

for i, info in Config.WELTEN do
	local stil = STIL[i]
	local m = CFrame.new(0, 0, -(i - 1) * Config.WELT_ABSTAND)
	scheibe("Insel" .. i, m * CFrame.new(0, -1.5, 0), 3, R * 2, stil.boden, stil.material)
	for k = 1, 4 do
		scheibe("Fels", m * CFrame.new(0, -3 - k * 5, 0), 6, R * 2 * (1 - k * 0.2), stil.fels, M.Slate)
	end
	teil("Weg", m * CFrame.new(0, 0.02, 0), v3(10, 0.2, R * 2 - 6), stil.weg, M.SmoothPlastic, true)

	-- Deko am Rand, vorne und hinten bleibt der Weg frei
	for k = 0, 13 do
		local a = math.rad(k * 360 / 14 + 360 / 28)
		if math.abs(math.sin(a)) > 0.35 then
			deko(m * CFrame.new(math.sin(a) * (R - 7), 0, math.cos(a) * (R - 7)) * CFrame.Angles(0, k, 0), i, 1 + (k % 3) * 0.25)
		end
	end
	local titel = teil("Titel", m * CFrame.new(0, 24, 0), v3(1, 1, 1), GELB, nil, true)
	titel.Transparency = 1
	schild(titel, 0, 46, 11, { { info.name, GELB, 3 }, { "Energie x" .. info.faktor, rgb(255, 255, 255), 2 } }, 260)

	-- Verkaufsstelle
	local v = m * CFrame.new(-28, 0, 15)
	scheibe("Rand", v * CFrame.new(0, 0.15, 0), 0.5, 16, DUNKEL, M.Metal)
	local pad = scheibe("Verkauf" .. i, v * CFrame.new(0, 0.3, 0), 0.5, 14, rgb(90, 230, 130), M.Neon)
	schild(pad, 11, 18, 6, { { "VERKAUFEN", rgb(120, 255, 160), 3 }, { "Einfach draufstellen", rgb(255, 255, 255), 2 } })
	for _, x in { -7, 7 } do
		scheibe("Pfosten", v * CFrame.new(x, 4, -5), 8, 0.8, DUNKEL, M.Metal)
		kugel("Lampe", v * CFrame.new(x, 8.4, -5), 1.8, GELB, M.Neon)
	end

	-- Ei
	local ei = Config.EIER[i]
	local e = m * CFrame.new(28, 0, 15)
	scheibe("Sockel", e * CFrame.new(0, 1, 0), 2, 9, DUNKEL, M.Metal)
	scheibe("Sockel", e * CFrame.new(0, 2.1, 0), 0.3, 7.5, GELB, M.Neon)
	local schale = teil("Ei" .. i, e * CFrame.new(0, 5.6, 0), v3(5.2, 7, 5.2), rgb(table.unpack(ei.farbe)))
	local mesh = Instance.new("SpecialMesh")
	mesh.MeshType = Enum.MeshType.Sphere
	mesh.Parent = schale
	local zeilen = { { ei.name .. ": " .. Regeln.kurz(ei.preis) .. " Münzen", GELB, 1.4 } }
	for k, tier in ei.tiere do
		local s = Config.SELTENHEITEN[k]
		table.insert(zeilen, { tier.name .. "  " .. s.chance .. " %", rgb(table.unpack(s.farbe)), 1 })
	end
	schild(schale, 9, 17, 9, zeilen, 90)
	prompt(schale, "Öffnen", ei.name, "Ei", i)

	-- Brücke und Tor zur nächsten Welt
	local naechste = Config.WELTEN[i + 1]
	if naechste then
		local mitte = m * CFrame.new(0, 0, -Config.WELT_ABSTAND / 2)
		local laenge = Config.WELT_ABSTAND - 2 * R + 6
		teil("Bruecke", mitte * CFrame.new(0, -0.75, 0), v3(14, 1.5, laenge), rgb(150, 110, 75), M.WoodPlanks)
		for _, x in { -6.6, 6.6 } do
			teil("Gelaender", mitte * CFrame.new(x, 1.5, 0), v3(0.8, 3, laenge), rgb(120, 85, 58), M.Wood)
			teil("Torpfosten", mitte * CFrame.new(x, 8, 0), v3(2, 16, 2), DUNKEL, M.Metal)
			kugel("Lampe", mitte * CFrame.new(x, 17, 0), 2.6, GELB, M.Neon)
		end
		teil("Torbogen", mitte * CFrame.new(0, 16, 0), v3(15, 1.6, 1.6), DUNKEL, M.Metal)
		local tor = teil("Tor" .. (i + 1), mitte * CFrame.new(0, 7.6, 0), v3(12, 15.2, 1), STIL[i + 1].weg, M.Glass)
		tor.Transparency = 0.35
		schild(tor, 4, 14, 6, { { naechste.name, GELB, 3 }, { Regeln.kurz(naechste.preis) .. " Münzen", rgb(255, 255, 255), 2 } })
		prompt(tor, "Freischalten", naechste.name, "Welt", i + 1)
	end
end

-- Großer Blitz am Ende der letzten Insel, Wolken über der Gewitterfront
local ende = CFrame.new(0, 0, -(#Config.WELTEN - 1) * Config.WELT_ABSTAND)
local function blickAuf(von, nach) -- CFrame.lookAt liefert in Lune 0.10.4 eine falsche Drehung
	local z = (von - nach).Unit
	local x = v3(0, 1, 0):Cross(z).Unit
	return CFrame.fromMatrix(von, x, z:Cross(x), z)
end
local punkte = { v3(9, 74, -55), v3(-7, 46, -55), v3(7, 40, -55), v3(-5, 18, -55), v3(5, 14, -55), v3(0, -1, -55) }
for i = 2, #punkte do
	local a, b = ende * punkte[i - 1], ende * punkte[i]
	teil("Riesenblitz", blickAuf((a + b) / 2, b), v3(5, 5, (b - a).Magnitude + 3), GELB, M.Neon, true)
end
for i = 1, 14 do
	local a, r = i * 2.4, 12 + (i % 4) * 14
	kugel("Wolke", ende * CFrame.new(math.cos(a) * r, 84 + (i % 3) * 6, math.sin(a) * r - 20), 28 + (i % 5) * 5,
		if i % 2 == 0 then rgb(70, 72, 104) else rgb(96, 98, 134))
end

local start = Instance.new("SpawnLocation")
start.Name, start.Anchored, start.Neutral, start.Duration = "Start", true, true, 0
start.Size, start.CFrame, start.Color, start.Material = v3(10, 0.4, 10), CFrame.new(0, 0.2, 45), rgb(235, 235, 245), M.Neon
start.TopSurface = Enum.SurfaceType.Smooth
start.Parent = karte
local logo = teil("Logo", CFrame.new(0, 40, 0), v3(1, 1, 1), GELB, nil, true)
logo.Transparency = 1
schild(logo, 0, 60, 12, { { "BLITZ-SIMULATOR", rgb(120, 215, 255), 1 } }, 260)

-- Einstellungen
welt.StreamingEnabled = false
welt.FallenPartsDestroyHeight = -300
local starter = game:GetService("StarterPlayer")
starter.CharacterWalkSpeed = Config.LAUFTEMPO
local licht = game:GetService("Lighting")
licht.ClockTime, licht.Brightness, licht.GlobalShadows = 13, 2.5, true
licht.Ambient, licht.OutdoorAmbient = rgb(90, 90, 110), rgb(140, 140, 160)
local luft = Instance.new("Atmosphere")
luft.Density, luft.Haze, luft.Color = 0.26, 1, rgb(199, 225, 255)
luft.Parent = licht
local bloom = Instance.new("BloomEffect")
bloom.Intensity, bloom.Size, bloom.Threshold = 0.5, 20, 1.6
bloom.Parent = licht

local function skript(klasse, name, datei, eltern)
	local s = Instance.new(klasse)
	s.Name = name
	s.Source = fs.readFile("src/" .. datei)
	s.Parent = eltern
end
local rs = game:GetService("ReplicatedStorage")
local client = Instance.new("StarterPlayerScripts")
client.Parent = starter
skript("ModuleScript", "Config", "Config.luau", rs)
skript("ModuleScript", "Regeln", "Regeln.luau", rs)
skript("Script", "Server", "Server.server.luau", game:GetService("ServerScriptService"))
skript("LocalScript", "Welt", "Welt.client.luau", client)
skript("LocalScript", "Anzeige", "Anzeige.client.luau", client)
local remotes = Instance.new("Folder")
remotes.Name = "Remotes"
remotes.Parent = rs
for _, name in { "Aktion", "Stand", "Meldung", "Gefangen" } do
	local r = Instance.new("RemoteEvent")
	r.Name = name
	r.Parent = remotes
end

fs.writeFile("BlitzSimulator.rbxl", roblox.serializePlace(game))
print(string.format("BlitzSimulator.rbxl gebaut: %d Welten, %d Teile", #Config.WELTEN, anzahl))

if process.args[1] then
	local liste = {}
	for _, p in karte:GetDescendants() do
		if p:IsA("BasePart") and p.Transparency < 1 then
			local form = if p.ClassName == "Part" then p.Shape.Name else "Block"
			if p:FindFirstChildOfClass("SpecialMesh") then form = "Ei" end
			table.insert(liste, { n = p.Name, f = form, s = { p.Size.X, p.Size.Y, p.Size.Z }, m = { p.CFrame:GetComponents() },
				c = { p.Color.R, p.Color.G, p.Color.B }, neon = p.Material == M.Neon })
		end
	end
	fs.writeFile(process.args[1], serde.encode("json", liste))
end
