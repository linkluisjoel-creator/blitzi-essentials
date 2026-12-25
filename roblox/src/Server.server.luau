-- Server: Spielstände, Respawn, Belohnungen und Shop.
local CollectionService = game:GetService("CollectionService")
local DataStoreService = game:GetService("DataStoreService")
local PhysicsService = game:GetService("PhysicsService")
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local RunService = game:GetService("RunService")
local ServerScriptService = game:GetService("ServerScriptService")

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Spielstand = require(ServerScriptService:WaitForChild("Spielstand"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")

Players.CharacterAutoLoads = false

-- Spieler sollen sich nicht gegenseitig herunterschubsen
PhysicsService:RegisterCollisionGroup("Spieler")
PhysicsService:CollisionGroupSetCollidable("Spieler", "Spieler", false)

-- Karte einlesen
local pads, spawns, muenzen = {}, {}, {}
for _, teil in CollectionService:GetTagged("Checkpoint") do
	pads[teil:GetAttribute("Nummer")] = teil
end
for _, teil in CollectionService:GetTagged("Startpunkt") do
	spawns[teil:GetAttribute("Nummer")] = teil
end
for _, teil in CollectionService:GetTagged("Muenze") do
	muenzen[teil:GetAttribute("Id")] = teil.Position
end

-- Speicher. In einem unveröffentlichten Spiel gibt es keinen, dann wird nur nicht gespeichert.
local speicherOk, speicher = pcall(function()
	return DataStoreService:GetDataStore("BlitzObby_v1")
end)
if not speicherOk then
	warn("[Blitz-Obby] Speichern ist aus, bis das Spiel veröffentlicht ist.")
end

local daten = {} -- [Player] = Spielstand
local darfSpeichern = {} -- nur wenn das Laden geklappt hat, sonst würden alte Daten überschrieben
local letzterCheckpoint = {}

local function mitWiederholung(aktion)
	local ok, ergebnis
	for versuch = 1, 3 do
		ok, ergebnis = pcall(aktion)
		if ok then
			return true, ergebnis
		end
		if RunService:IsStudio() then
			break
		end
		task.wait(versuch)
	end
	warn("[Blitz-Obby] Speicher-Fehler: " .. tostring(ergebnis))
	return false, nil
end

local function speichern(player)
	local d = daten[player]
	if not d or not darfSpeichern[player] then
		return
	end
	mitWiederholung(function()
		speicher:SetAsync("Spieler_" .. player.UserId, d)
	end)
end

-- Spielstand als Attribute an alle Clients geben
local function zeigen(player)
	local d = daten[player]
	player:SetAttribute("Level", d.level)
	player:SetAttribute("Muenzen", d.muenzen)
	player:SetAttribute("Siege", d.siege)
	player:SetAttribute("Spur", d.spur)
	for _, ware in Config.SHOP do
		player:SetAttribute("Hat_" .. ware.id, d.besitzt[ware.id] == true)
	end
	local ids = {}
	for id in d.gesammelt do
		table.insert(ids, id)
	end
	player:SetAttribute("Gesammelt", ";" .. table.concat(ids, ";") .. ";")
	local stats = player:FindFirstChild("leaderstats")
	if stats then
		stats.Level.Value = math.min(d.level, Config.LETZTES_LEVEL)
		stats.Siege.Value = d.siege
	end
	player.RespawnLocation = spawns[d.level]
end

local function ausruesten(player)
	local d, char = daten[player], player.Character
	local root = char and char:FindFirstChild("HumanoidRootPart")
	local humanoid = char and char:FindFirstChildOfClass("Humanoid")
	if not d or not root or not humanoid then
		return
	end
	humanoid.WalkSpeed = Config.LAUFTEMPO + (if d.besitzt.Turbo then Config.TEMPO_BONUS else 0)

	for _, name in { "BlitzSpur", "SpurOben", "SpurUnten" } do
		local alt = root:FindFirstChild(name)
		if alt then
			alt:Destroy()
		end
	end
	for _, ware in Config.SHOP do
		if ware.id == d.spur and ware.farben then
			local oben, unten = Instance.new("Attachment"), Instance.new("Attachment")
			oben.Name, unten.Name = "SpurOben", "SpurUnten"
			oben.Position, unten.Position = Vector3.new(0, 1, 0), Vector3.new(0, -1.6, 0)
			oben.Parent, unten.Parent = root, root
			local trail = Instance.new("Trail")
			trail.Name = "BlitzSpur"
			trail.Attachment0, trail.Attachment1 = oben, unten
			trail.Color = ColorSequence.new(
				Color3.fromRGB(table.unpack(ware.farben[1])),
				Color3.fromRGB(table.unpack(ware.farben[2]))
			)
			trail.Transparency = NumberSequence.new(0.1, 1)
			trail.LightEmission = 0.7
			trail.Lifetime = 0.7
			trail.Parent = root
		end
	end
end

local function spawnen(player)
	if player.Parent and daten[player] then
		player.RespawnLocation = spawns[daten[player].level]
		player:LoadCharacterAsync()
	end
end

local function charakterDa(player, char)
	local function gruppe(teil)
		if teil:IsA("BasePart") then
			teil.CollisionGroup = "Spieler"
		end
	end
	char.DescendantAdded:Connect(gruppe)
	for _, teil in char:GetDescendants() do
		gruppe(teil)
	end
	local humanoid = char:WaitForChild("Humanoid", 10)
	if not humanoid or not char:WaitForChild("HumanoidRootPart", 10) then
		return
	end
	ausruesten(player)
	humanoid.Died:Once(function()
		task.wait(Config.RESPAWN_ZEIT)
		if player.Character == char then
			spawnen(player)
		end
	end)
end

local function spielerDa(player)
	if player:GetAttribute("Begonnen") then
		return
	end
	player:SetAttribute("Begonnen", true)

	local roh
	if speicherOk then
		local ok, ergebnis = mitWiederholung(function()
			return (speicher:GetAsync("Spieler_" .. player.UserId))
		end)
		roh = ergebnis
		darfSpeichern[player] = ok
	end
	if not player.Parent then
		darfSpeichern[player] = nil
		return
	end
	daten[player] = Spielstand.laden(roh, Config)

	local stats = Instance.new("Folder")
	stats.Name = "leaderstats"
	for _, name in { "Level", "Siege" } do
		local wert = Instance.new("IntValue")
		wert.Name = name
		wert.Parent = stats
	end
	stats.Parent = player

	zeigen(player)
	player.CharacterAdded:Connect(function(char)
		charakterDa(player, char)
	end)
	spawnen(player)
end

Players.PlayerAdded:Connect(spielerDa)
for _, player in Players:GetPlayers() do
	task.spawn(spielerDa, player)
end

Players.PlayerRemoving:Connect(function(player)
	speichern(player)
	daten[player], darfSpeichern[player], letzterCheckpoint[player] = nil, nil, nil
end)

task.spawn(function()
	while true do
		task.wait(90)
		for _, player in Players:GetPlayers() do
			task.spawn(speichern, player)
		end
	end
end)

game:BindToClose(function()
	local offen = 0
	for player in daten do
		offen += 1
		task.spawn(function()
			speichern(player)
			offen -= 1
		end)
	end
	while offen > 0 do
		task.wait(0.1)
	end
end)

-- Nachrichten der Clients. Der Client meldet nur, der Server prüft und entscheidet.
local function lebendigeWurzel(player)
	local char = player.Character
	local humanoid = char and char:FindFirstChildOfClass("Humanoid")
	if daten[player] and humanoid and humanoid.Health > 0 then
		return char:FindFirstChild("HumanoidRootPart"), humanoid
	end
	return nil, nil
end

Remotes.Treffer.OnServerEvent:Connect(function(player)
	local _, humanoid = lebendigeWurzel(player)
	if humanoid then
		humanoid.Health = 0
	end
end)

Remotes.Checkpoint.OnServerEvent:Connect(function(player, nummer)
	local root = lebendigeWurzel(player)
	if not root or type(nummer) ~= "number" or not pads[nummer] then
		return
	end
	if (root.Position - pads[nummer].Position).Magnitude > 20 then
		return
	end
	if os.clock() - (letzterCheckpoint[player] or 0) < 1.5 then
		return
	end
	local ergebnis = Spielstand.checkpoint(daten[player], nummer, Config)
	if ergebnis then
		letzterCheckpoint[player] = os.clock()
		zeigen(player)
		Remotes.Meldung:FireClient(player, ergebnis, nummer)
	end
end)

Remotes.Muenze.OnServerEvent:Connect(function(player, id)
	local root = lebendigeWurzel(player)
	if not root or type(id) ~= "string" or not muenzen[id] then
		return
	end
	if (root.Position - muenzen[id]).Magnitude < 18 and Spielstand.muenze(daten[player], id, Config) then
		zeigen(player)
	end
end)

Remotes.Neustart.OnServerEvent:Connect(function(player)
	if daten[player] and Spielstand.neustart(daten[player], Config) then
		zeigen(player)
		spawnen(player)
	end
end)

Remotes.Shop.OnServerInvoke = function(player, id)
	if not daten[player] or type(id) ~= "string" then
		return false, "Einen Moment noch …"
	end
	local ok, text = Spielstand.shop(daten[player], id, Config)
	if ok then
		zeigen(player)
		ausruesten(player)
	end
	return ok, text
end
