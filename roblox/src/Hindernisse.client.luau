-- Client: bewegt alle Hindernisse und erkennt, was der eigene Spieler berührt.
-- Alles läuft nach der Server-Uhr, deshalb sehen alle Spieler dasselbe.
local CollectionService = game:GetService("CollectionService")
local Lighting = game:GetService("Lighting")
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local RunService = game:GetService("RunService")
local TweenService = game:GetService("TweenService")
local UserInputService = game:GetService("UserInputService")

if not game:IsLoaded() then
	game.Loaded:Wait()
end

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")
local player = Players.LocalPlayer
local karte = workspace:WaitForChild("Karte")

local GELB = Color3.fromRGB(255, 226, 60)

local function sound(id, eltern, lautstaerke, tempo)
	local s = Instance.new("Sound")
	s.SoundId = id
	s.Volume = lautstaerke
	s.PlaybackSpeed = tempo
	s.RollOffMaxDistance = 90
	s.Parent = eltern
	return s
end
local pling = sound("rbxasset://sounds/electronicpingshort.wav", workspace, 0.5, 1.4)

-- Funktion für jedes Teil mit dem Tag aufrufen, auch wenn es erst später ankommt
local function fuerAlle(tag, aktion)
	CollectionService:GetInstanceAddedSignal(tag):Connect(aktion)
	for _, teil in CollectionService:GetTagged(tag) do
		aktion(teil)
	end
end

local bewegte, dreher, blitze, muenzen = {}, {}, {}, {}

fuerAlle("Beweger", function(teil)
	table.insert(bewegte, {
		teil = teil,
		mitte = teil.CFrame,
		weite = teil:GetAttribute("Weite"),
		tempo = 2 * math.pi / teil:GetAttribute("Periode"),
		phase = teil:GetAttribute("Phase") * 2 * math.pi,
	})
end)
fuerAlle("Dreher", function(teil)
	table.insert(dreher, { teil = teil, mitte = teil.CFrame, tempo = teil:GetAttribute("Tempo") })
end)
fuerAlle("Laufband", function(teil)
	teil.AssemblyLinearVelocity = -teil.CFrame.LookVector * teil:GetAttribute("Tempo")
end)
fuerAlle("Muenze", function(teil)
	muenzen[teil] = teil.CFrame
end)
fuerAlle("Blitz", function(teil)
	local strahl = Instance.new("Part")
	strahl.Name = "Strahl"
	strahl.Anchored, strahl.CanCollide, strahl.CanQuery, strahl.CanTouch = true, false, false, false
	strahl.Material = Enum.Material.Neon
	strahl.Color = Color3.fromRGB(255, 250, 200)
	strahl.Size = Vector3.new(1.6, 70, 1.6)
	strahl.CFrame = teil.CFrame * CFrame.new(0, 35, 0)
	strahl.Transparency = 1
	strahl.Parent = teil
	table.insert(blitze, {
		teil = teil,
		strahl = strahl,
		farbe = teil.Color,
		material = teil.Material,
		phase = teil:GetAttribute("Phase"),
		knall = sound("rbxasset://sounds/snap.mp3", teil, 0.8, 0.5),
		zustand = "ruhe",
	})
end)

RunService.PreSimulation:Connect(function()
	local t = workspace:GetServerTimeNow()
	for _, b in bewegte do
		local winkel = t * b.tempo + b.phase
		b.teil.CFrame = b.mitte * CFrame.new(b.weite * math.sin(winkel), 0, 0)
		-- Geschwindigkeit setzen, damit der Spieler auf der Plattform mitfährt
		b.teil.AssemblyLinearVelocity = b.mitte.RightVector * (b.weite * b.tempo * math.cos(winkel))
	end
	for _, d in dreher do
		d.teil.CFrame = d.mitte * CFrame.Angles(0, (t * d.tempo) % (2 * math.pi), 0)
	end
	for _, b in blitze do
		local zeit = (t + b.phase * Config.BLITZ_PERIODE) % Config.BLITZ_PERIODE
		local einschlag = Config.BLITZ_PERIODE - Config.BLITZ_DAUER
		local neu = "ruhe"
		if zeit >= einschlag then
			neu = "einschlag"
		elseif zeit >= einschlag - Config.BLITZ_WARNUNG then
			neu = "warnung"
			local anteil = (zeit - einschlag + Config.BLITZ_WARNUNG) / Config.BLITZ_WARNUNG
			b.teil.Color = b.farbe:Lerp(GELB, anteil)
		end
		if neu ~= b.zustand then
			b.zustand = neu
			b.teil.Material = if neu == "ruhe" then b.material else Enum.Material.Neon
			b.strahl.Transparency = if neu == "einschlag" then 0 else 1
			if neu == "ruhe" then
				b.teil.Color = b.farbe
			elseif neu == "einschlag" then
				b.knall:Play()
			end
		end
	end
	for teil, mitte in muenzen do
		teil.CFrame = mitte * CFrame.Angles(0, 0, t * 2 % (2 * math.pi))
	end
end)

-- Münzen ausblenden, die man schon hat, und Checkpoints einfärben
local gemeldet = {}
local function muenzenZeigen()
	local liste = player:GetAttribute("Gesammelt") or ""
	for teil in muenzen do
		local id = teil:GetAttribute("Id")
		local weg = string.find(liste, ";" .. id .. ";", 1, true) ~= nil
		teil.Transparency = if weg then 1 else 0
		teil.CanQuery = not weg
	end
end
player:GetAttributeChangedSignal("Gesammelt"):Connect(muenzenZeigen)
muenzenZeigen()

local function levelZeigen()
	local level = player:GetAttribute("Level") or 1
	for _, teil in CollectionService:GetTagged("Startpunkt") do
		local erreicht = teil:GetAttribute("Nummer") <= level
		teil.Color = if erreicht then Color3.fromRGB(90, 255, 140) else Color3.fromRGB(235, 235, 245)
	end
	local welt = Config.WELTEN[Config.weltVon(level)]
	local dauer = TweenInfo.new(3)
	TweenService:Create(Lighting, dauer, { ClockTime = welt.uhrzeit }):Play()
	local luft = Lighting:FindFirstChildOfClass("Atmosphere")
	if luft then
		TweenService:Create(luft, dauer, {
			Color = Color3.fromRGB(table.unpack(welt.dunst)),
			Density = welt.dichte,
		}):Play()
	end
end
player:GetAttributeChangedSignal("Level"):Connect(levelZeigen)
levelZeigen()

local function verschwinden(teil)
	if teil:GetAttribute("Weg") then
		return
	end
	teil:SetAttribute("Weg", true)
	TweenService:Create(teil, TweenInfo.new(Config.VERSCHWINDEN_NACH), { Transparency = 0.8 }):Play()
	task.delay(Config.VERSCHWINDEN_NACH, function()
		teil.CanCollide = false
		teil.Transparency = 1
		task.wait(Config.WIEDER_DA_NACH)
		teil.CanCollide = true
		teil.Transparency = 0
		teil:SetAttribute("Weg", nil)
	end)
end

-- Berührungen: einmal pro Bild alle Kartenteile rund um den Spieler abfragen
local filter = OverlapParams.new()
filter.FilterType = Enum.RaycastFilterType.Include
filter.FilterDescendantsInstances = { karte }

local getroffen = false
local checkpointZeit, sprungbrettZeit = 0, 0
local inDerLuftSeit, doppelsprungFrei = nil, false

local function sterben()
	if not getroffen then
		getroffen = true
		Remotes.Treffer:FireServer()
	end
end

local function istEinschlag(teil)
	for _, b in blitze do
		if b.teil == teil then
			return b.zustand == "einschlag"
		end
	end
	return false
end

local function beruehrt(teil, root)
	if teil:HasTag("Tod") then
		sterben()
	elseif teil:HasTag("Muenze") then
		local id = teil:GetAttribute("Id")
		if os.clock() - (gemeldet[id] or 0) > 1 then
			gemeldet[id] = os.clock()
			pling:Play()
			Remotes.Muenze:FireServer(id)
		end
	elseif teil:HasTag("Checkpoint") then
		local level = player:GetAttribute("Level")
		if level and teil:GetAttribute("Nummer") == level + 1 and os.clock() - checkpointZeit > 0.5 then
			checkpointZeit = os.clock()
			Remotes.Checkpoint:FireServer(level + 1)
		end
	elseif teil:HasTag("Sprungbrett") then
		if os.clock() - sprungbrettZeit > 0.4 then
			sprungbrettZeit = os.clock()
			local v = root.AssemblyLinearVelocity
			root.AssemblyLinearVelocity = Vector3.new(v.X, teil:GetAttribute("Kraft"), v.Z)
			pling:Play()
		end
	elseif teil:HasTag("Blitz") and istEinschlag(teil) then
		sterben()
	end
	if teil:HasTag("Verschwindet") then
		verschwinden(teil)
	end
end

RunService.PostSimulation:Connect(function()
	local char = player.Character
	local root = char and char:FindFirstChild("HumanoidRootPart")
	local humanoid = char and char:FindFirstChildOfClass("Humanoid")
	local level = player:GetAttribute("Level")
	if not root or not humanoid or not level or humanoid.Health <= 0 or getroffen then
		return
	end
	local halbeHoehe = root.Size.Y / 2 + (if humanoid.RigType == Enum.HumanoidRigType.R15 then humanoid.HipHeight else 2)
	local kasten = Vector3.new(root.Size.X, halbeHoehe * 2 + 0.4, root.Size.Z)
	for _, teil in workspace:GetPartBoundsInBox(root.CFrame, kasten, filter) do
		beruehrt(teil, root)
	end
	local pad = karte:FindFirstChild("Checkpoint" .. level, true)
	if pad and root.Position.Y < pad.Position.Y - Config.FALLHOEHE then
		sterben()
	end
end)

-- Doppelsprung
UserInputService.JumpRequest:Connect(function()
	local char = player.Character
	local humanoid = char and char:FindFirstChildOfClass("Humanoid")
	if humanoid and player:GetAttribute("Hat_Doppelsprung") and doppelsprungFrei
		and inDerLuftSeit and os.clock() - inDerLuftSeit > 0.2 then
		doppelsprungFrei = false
		humanoid:ChangeState(Enum.HumanoidStateType.Jumping)
	end
end)

local function charakterDa(char)
	getroffen, inDerLuftSeit, doppelsprungFrei = false, nil, true
	local humanoid = char:WaitForChild("Humanoid")
	humanoid.StateChanged:Connect(function(_, neu)
		if neu == Enum.HumanoidStateType.Freefall then
			inDerLuftSeit = os.clock()
		elseif neu == Enum.HumanoidStateType.Landed or neu == Enum.HumanoidStateType.Running
			or neu == Enum.HumanoidStateType.Climbing then
			inDerLuftSeit, doppelsprungFrei = nil, true
		end
	end)
end
player.CharacterAdded:Connect(charakterDa)
if player.Character then
	task.spawn(charakterDa, player.Character)
end
