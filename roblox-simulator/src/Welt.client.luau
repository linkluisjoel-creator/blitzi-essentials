-- Client: Blitz-Effekte, Begleiter, Tore und Himmel.
local Lighting = game:GetService("Lighting")
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local RunService = game:GetService("RunService")
local TweenService = game:GetService("TweenService")

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Regeln = require(ReplicatedStorage:WaitForChild("Regeln"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")
local karte = workspace:WaitForChild("Karte")
local blitzOrdner = workspace:WaitForChild("Blitze")
local player = Players.LocalPlayer

local function rgb(farbe)
	return Color3.fromRGB(table.unpack(farbe))
end
local effekte = Instance.new("Folder")
effekte.Name = "Effekte"
effekte.Parent = workspace

local function teil(eltern, groesse, farbe, material)
	local p = Instance.new("Part")
	p.Size, p.Color, p.Material = groesse, farbe, material
	p.Anchored, p.CanCollide, p.CanTouch, p.CanQuery, p.CastShadow = true, false, false, false, false
	p.Parent = eltern
	return p
end
local function sound(id, lautstaerke, tempo)
	local s = Instance.new("Sound")
	s.SoundId, s.Volume, s.PlaybackSpeed = id, lautstaerke, tempo
	s.Parent = workspace
	return s
end
local pling = sound("rbxasset://sounds/electronicpingshort.wav", 0.35, 1.5)
local kasse = sound("rbxasset://sounds/electronicpingshort.wav", 0.6, 0.8)

local function meineWurzel()
	local char = player.Character
	return char and char:FindFirstChild("HumanoidRootPart")
end

-- Gezackter Blitz vom Himmel bis zum Einschlag
local function blitzStrahl(ziel, farbe, dicke)
	local von = ziel + Vector3.new(math.random(-12, 12), 80, math.random(-12, 12))
	local punkt = von
	for i = 1, 6 do
		local naechster = von:Lerp(ziel, i / 6)
		if i < 6 then
			naechster += Vector3.new(math.random(-5, 5), 0, math.random(-5, 5))
		end
		local p = teil(effekte, Vector3.new(dicke, dicke, (naechster - punkt).Magnitude), farbe, Enum.Material.Neon)
		p.CFrame = CFrame.lookAt((punkt + naechster) / 2, naechster)
		TweenService:Create(p, TweenInfo.new(0.35), { Transparency = 1 }):Play()
		task.delay(0.4, p.Destroy, p)
		punkt = naechster
	end
end
blitzOrdner.ChildAdded:Connect(function(kugel)
	local root = meineWurzel()
	if root and kugel:IsA("BasePart") and (root.Position - kugel.Position).Magnitude < 130 then
		blitzStrahl(kugel.Position, kugel.Color, kugel.Size.X / 3)
	end
end)

Remotes.Gefangen.OnClientEvent:Connect(function(position, art)
	local root = meineWurzel()
	if not root then
		return
	end
	pling:Play()
	local info = Config.BLITZE[art]
	local kugel = teil(effekte, Vector3.one * info.groesse, rgb(info.farbe), Enum.Material.Neon)
	kugel.Shape = Enum.PartType.Ball
	kugel.Position = position
	TweenService:Create(kugel, TweenInfo.new(0.2), { Position = root.Position, Size = Vector3.one * 0.4 }):Play()
	task.delay(0.22, kugel.Destroy, kugel)
end)
Remotes.Meldung.OnClientEvent:Connect(function(art)
	if art == "verkauft" then
		kasse:Play()
	end
end)

-- Tore öffnen und den Weg zum Verkaufen zeigen
local stand = nil
local strahl = Instance.new("Beam")
strahl.Width0, strahl.Width1, strahl.FaceCamera = 1.2, 1.2, true
strahl.Color = ColorSequence.new(Color3.fromRGB(255, 220, 50))
strahl.LightEmission = 1
strahl.Transparency = NumberSequence.new(0.2)
strahl.Enabled = false
strahl.Parent = effekte
local zielPunkt = Instance.new("Attachment")

Remotes.Stand.OnClientEvent:Connect(function(neu)
	stand = neu
	for i = 2, #Config.WELTEN do
		local tor = karte:FindFirstChild("Tor" .. i)
		if tor then
			local offen = i <= neu.welt
			tor.CanCollide = not offen
			tor.Transparency = if offen then 1 else 0.35
			for _, ding in tor:GetDescendants() do
				if ding:IsA("ProximityPrompt") or ding:IsA("BillboardGui") then
					ding.Enabled = not offen
				end
			end
		end
	end
end)

-- Begleiter: aus Blöcken gebaut, jeder Client bewegt sie selbst
local function tierBauen(tier)
	local modell = Instance.new("Model")
	local farbe = rgb(tier.farbe)
	local dunkel = farbe:Lerp(Color3.new(0, 0, 0), 0.35)
	local glanz = if tier.seltenheit == 4 then Enum.Material.Neon else Enum.Material.SmoothPlastic
	local function block(x, y, z, sx, sy, sz, f, drehung, material)
		local p = teil(modell, Vector3.new(sx, sy, sz), f, material or Enum.Material.SmoothPlastic)
		p.CFrame = CFrame.new(x, y, z) * (drehung or CFrame.new())
		return p
	end
	local koerper = block(0, 0, 0, 1.8, 1.7, 1.8, farbe)
	modell.PrimaryPart = koerper
	for _, s in { -1, 1 } do
		block(s * 0.45, 0.2, -0.92, 0.32, 0.5, 0.1, Color3.fromRGB(25, 25, 35))
		block(s * 0.4, 0.32, -0.98, 0.12, 0.16, 0.06, Color3.new(1, 1, 1))
		block(s * 0.5, -1, -0.35, 0.5, 0.4, 0.6, dunkel)
		if tier.form == "Hase" then
			block(s * 0.45, 1.6, 0, 0.42, 1.6, 0.35, farbe, CFrame.Angles(0, 0, -s * 0.12), glanz)
			block(s * 0.45, 1.6, -0.19, 0.2, 1.1, 0.06, Color3.fromRGB(255, 170, 190), CFrame.Angles(0, 0, -s * 0.12))
		elseif tier.form == "Katze" then
			block(s * 0.55, 0.95, -0.2, 0.55, 0.55, 0.35, dunkel, CFrame.Angles(0, 0, math.rad(45)), glanz)
		else
			block(s * 1.35, 0.3, 0.2, 1.2, 0.9, 0.2, dunkel, CFrame.Angles(0, s * -0.3, s * 0.45), glanz)
			if tier.form == "Drache" then
				block(s * 0.5, 1.15, 0, 0.25, 0.7, 0.25, Color3.fromRGB(250, 240, 210), CFrame.Angles(0.4, 0, -s * 0.2))
			end
		end
	end
	if tier.form == "Vogel" then
		block(0, -0.15, -1.1, 0.5, 0.3, 0.5, Color3.fromRGB(255, 170, 40))
	else
		block(0, -0.2, -0.95, 0.25, 0.16, 0.12, Color3.fromRGB(255, 130, 150))
	end
	if tier.form == "Hase" then
		block(0, -0.3, 1, 0.6, 0.6, 0.5, Color3.new(1, 1, 1))
	else
		block(0, 0.1, 1.3, 0.3, 0.3, 1.1, dunkel, CFrame.Angles(-0.5, 0, 0), glanz)
	end
	return modell
end

local begleiter = {} -- [Player] = { liste = "1-1,1-2", modelle = { ... } }
local function begleiterWeg(besitzer)
	local alt = begleiter[besitzer]
	if alt then
		for _, b in alt.modelle do
			b.modell:Destroy()
		end
		begleiter[besitzer] = nil
	end
end
local function begleiterPruefen(besitzer)
	local liste = besitzer:GetAttribute("Begleiter") or ""
	local alt = begleiter[besitzer]
	if alt and alt.liste == liste then
		return alt
	end
	begleiterWeg(besitzer)
	local neu = { liste = liste, modelle = {} }
	for _, id in string.split(liste, ",") do
		local tier = Regeln.tier(Config, id)
		if tier then
			local modell = tierBauen(tier)
			modell.Parent = effekte
			table.insert(neu.modelle, { modell = modell, lage = nil })
		end
	end
	begleiter[besitzer] = neu
	return neu
end
Players.PlayerRemoving:Connect(begleiterWeg)

local PLAETZE = { CFrame.new(-4, 0, 5), CFrame.new(4, 0, 5), CFrame.new(0, 0, 7.5) }
local aktuelleWelt = 0
RunService.RenderStepped:Connect(function(dt)
	local t = os.clock()
	for _, besitzer in Players:GetPlayers() do
		local char = besitzer.Character
		local root = char and char:FindFirstChild("HumanoidRootPart")
		local eintrag = begleiterPruefen(besitzer)
		if root then
			for i, b in eintrag.modelle do
				local huepfen = math.abs(math.sin(t * 5 + i)) * 0.7
				local ziel = root.CFrame * PLAETZE[(i - 1) % #PLAETZE + 1] * CFrame.new(0, huepfen - 1.6, 0)
				local weit = b.lage == nil or (b.lage.Position - ziel.Position).Magnitude > 60
				b.lage = if weit then ziel else b.lage:Lerp(ziel, math.min(1, dt * 8))
				b.modell:PivotTo(b.lage)
			end
		end
	end

	local root = meineWurzel()
	if not root then
		return
	end
	local welt = math.clamp(math.floor(-root.Position.Z / Config.WELT_ABSTAND + 0.5) + 1, 1, #Config.WELTEN)
	if welt ~= aktuelleWelt then
		aktuelleWelt = welt
		local info = Config.WELTEN[welt]
		TweenService:Create(Lighting, TweenInfo.new(2), { ClockTime = info.uhrzeit }):Play()
		local luft = Lighting:FindFirstChildOfClass("Atmosphere")
		if luft then
			TweenService:Create(luft, TweenInfo.new(2), { Color = rgb(info.dunst) }):Play()
		end
		zielPunkt.Parent = karte:FindFirstChild("Verkauf" .. welt)
	end
	local voll = stand ~= nil and stand.energie >= Config.AKKUS[stand.akku].platz
	strahl.Enabled = voll
	if voll then
		strahl.Attachment0 = root:FindFirstChildOfClass("Attachment")
		strahl.Attachment1 = zielPunkt
	end
end)
