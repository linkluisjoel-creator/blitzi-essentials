-- Server: Blitze, Spielstände, Käufe. Hier wird alles entschieden, der Client zeigt nur an.
local DataStoreService = game:GetService("DataStoreService")
local PhysicsService = game:GetService("PhysicsService")
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local RunService = game:GetService("RunService")

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Regeln = require(ReplicatedStorage:WaitForChild("Regeln"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")
local karte = workspace:WaitForChild("Karte")
local blitzOrdner = workspace:WaitForChild("Blitze")
local zufall = Random.new()

PhysicsService:RegisterCollisionGroup("Spieler")
PhysicsService:CollisionGroupSetCollidable("Spieler", "Spieler", false)

-- Speicher. In einem unveröffentlichten Spiel gibt es keinen, dann wird nur nicht gespeichert.
local speicherOk, speicher = pcall(function()
	return DataStoreService:GetDataStore("BlitzSimulator_v1")
end)
if not speicherOk then
	warn("[Blitz-Simulator] Speichern ist aus, bis das Spiel veröffentlicht ist.")
end

local daten = {} -- [Player] = Spielstand
local darfSpeichern = {} -- nur wenn das Laden geklappt hat, sonst würden alte Daten überschrieben
local geaendert = {} -- Spieler, deren Anzeige aktualisiert werden muss
local letzteWarnung = {}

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
	warn("[Blitz-Simulator] Speicher-Fehler: " .. tostring(ergebnis))
	return false, nil
end

local function speichern(player)
	local d = daten[player]
	if d and darfSpeichern[player] then
		mitWiederholung(function()
			speicher:SetAsync("Spieler_" .. player.UserId, d)
		end)
	end
end

local function weltMitte(nummer)
	return Vector3.new(0, 0, -(nummer - 1) * Config.WELT_ABSTAND)
end
local function weltBei(position)
	return math.clamp(math.floor(-position.Z / Config.WELT_ABSTAND + 0.5) + 1, 1, #Config.WELTEN)
end
local function wurzel(player)
	local char = player.Character
	local humanoid = char and char:FindFirstChildOfClass("Humanoid")
	if humanoid and humanoid.Health > 0 then
		return char:FindFirstChild("HumanoidRootPart")
	end
	return nil
end
local function teleport(player, welt)
	local root = wurzel(player)
	if root then
		root.AssemblyLinearVelocity = Vector3.zero
		player.Character:PivotTo(CFrame.new(weltMitte(welt) + Vector3.new(0, 5, 45)))
	end
end

-- Der Fänger auf dem Rücken
local function faengerZeigen(player)
	local d, char = daten[player], player.Character
	local root = char and char:FindFirstChild("HumanoidRootPart")
	if not d or not root then
		return
	end
	local alt = char:FindFirstChild("Faenger")
	if alt then
		alt:Destroy()
	end
	local farbe = Color3.fromRGB(table.unpack(Config.FAENGER[d.faenger].farbe))
	local modell = Instance.new("Model")
	modell.Name = "Faenger"
	local lage = root.CFrame * CFrame.new(0, 0.4, 0.9) * CFrame.Angles(0, 0, math.rad(35))
	for _, bau in {
		{ Vector3.new(0.3, 4.6, 0.3), CFrame.new(), Enum.Material.Metal, Enum.PartType.Block },
		{ Vector3.new(0.9, 0.9, 0.9), CFrame.new(0, 2.6, 0), Enum.Material.Neon, Enum.PartType.Ball },
	} do
		local teil = Instance.new("Part")
		teil.Shape = bau[4]
		teil.Size, teil.CFrame, teil.Material, teil.Color = bau[1], lage * bau[2], bau[3], farbe
		teil.CanCollide, teil.CanTouch, teil.CanQuery, teil.Massless = false, false, false, true
		local schweiss = Instance.new("WeldConstraint")
		schweiss.Part0, schweiss.Part1 = root, teil
		schweiss.Parent = teil
		teil.Parent = modell
	end
	modell.Parent = char
end

local function zeigen(player)
	local d = daten[player]
	player:SetAttribute("Begleiter", table.concat(d.angelegt, ","))
	local stats = player:FindFirstChild("leaderstats")
	if stats then
		stats["Münzen"].Value = Regeln.kurz(d.muenzen)
		stats.Aufstiege.Value = d.aufstiege
	end
	Remotes.Stand:FireClient(player, d)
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
	if humanoid and char:WaitForChild("HumanoidRootPart", 10) then
		humanoid.WalkSpeed = Config.LAUFTEMPO
		faengerZeigen(player)
	end
end

local function spielerDa(player)
	if player:GetAttribute("Begonnen") then
		return
	end
	player:SetAttribute("Begonnen", true)
	player.CharacterAdded:Connect(function(char)
		charakterDa(player, char)
	end)
	if player.Character then
		task.spawn(charakterDa, player, player.Character)
	end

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
	daten[player] = Regeln.laden(roh, Config)

	local stats = Instance.new("Folder")
	stats.Name = "leaderstats"
	local muenzen = Instance.new("StringValue")
	muenzen.Name = "Münzen"
	muenzen.Parent = stats
	local aufstiege = Instance.new("IntValue")
	aufstiege.Name = "Aufstiege"
	aufstiege.Parent = stats
	stats.Parent = player

	faengerZeigen(player)
	geaendert[player] = true
end
Players.PlayerAdded:Connect(spielerDa)
for _, player in Players:GetPlayers() do
	task.spawn(spielerDa, player)
end

Players.PlayerRemoving:Connect(function(player)
	speichern(player)
	daten[player], darfSpeichern[player], geaendert[player], letzteWarnung[player] = nil, nil, nil, nil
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

-- Knöpfe und Eier -----------------------------------------------------------
local function antworten(player, ok, text)
	Remotes.Meldung:FireClient(player, if ok then "gut" else "schlecht", text)
	if ok then
		geaendert[player] = true
	end
end

local function eiKaufen(player, nummer)
	local d = daten[player]
	if not d then
		return
	end
	local id, fehler = Regeln.eiOeffnen(d, nummer, zufall:NextNumber(), Config)
	if id then
		geaendert[player] = true
		Remotes.Meldung:FireClient(player, "ei", id)
	else
		antworten(player, false, fehler)
	end
end

local aktionen = {
	kaufen = function(player, d, was)
		if type(was) == "string" then
			antworten(player, Regeln.kaufen(d, was, Config))
			if was == "faenger" then
				faengerZeigen(player)
			end
		end
	end,
	aufsteigen = function(player, d)
		local ok, text = Regeln.aufsteigen(d, Config)
		antworten(player, ok, text)
		if ok then
			faengerZeigen(player)
			teleport(player, 1)
		end
	end,
	anlegen = function(player, d, id)
		if Regeln.anlegen(d, id, Config) then
			geaendert[player] = true
		else
			antworten(player, false, "Kein Platz frei, lege zuerst einen Begleiter ab")
		end
	end,
	ablegen = function(player, d, id)
		if Regeln.ablegen(d, id) then
			geaendert[player] = true
		end
	end,
	beste = function(player, d)
		Regeln.besteAnlegen(d, Config)
		geaendert[player] = true
	end,
	reisen = function(player, d, welt)
		if type(welt) == "number" and welt % 1 == 0 and welt >= 1 and welt <= d.welt then
			teleport(player, welt)
		end
	end,
}
Remotes.Aktion.OnServerEvent:Connect(function(player, name, wert)
	local d = daten[player]
	local aktion = type(name) == "string" and aktionen[name]
	if d and aktion then
		aktion(player, d, wert)
	end
end)

for _, prompt in karte:GetDescendants() do
	if prompt:IsA("ProximityPrompt") then
		local ei, welt = prompt:GetAttribute("Ei"), prompt:GetAttribute("Welt")
		prompt.Triggered:Connect(function(player)
			local d = daten[player]
			if ei then
				eiKaufen(player, ei)
			elseif d and welt == d.welt + 1 then
				antworten(player, Regeln.kaufen(d, "welt", Config))
			elseif d and welt > d.welt then
				antworten(player, false, "Schalte zuerst die Welt davor frei")
			end
		end)
	end
end

-- Blitze --------------------------------------------------------------------
local blitze = {} -- [Welt] = { [Part] = Art }
local mengen = {}
for i in Config.WELTEN do
	blitze[i], mengen[i] = {}, 0
end

local function blitzEinschlag(welt)
	local art = Regeln.ziehen(Config.BLITZE, zufall:NextNumber())
	local info = Config.BLITZE[art]
	local winkel = zufall:NextNumber() * 2 * math.pi
	local abstand = math.sqrt(zufall:NextNumber()) * (Config.INSEL_RADIUS - 12)
	local kugel = Instance.new("Part")
	kugel.Name = "Blitz"
	kugel.Shape = Enum.PartType.Ball
	kugel.Size = Vector3.one * info.groesse
	kugel.Material = Enum.Material.Neon
	kugel.Color = Color3.fromRGB(table.unpack(info.farbe))
	kugel.Anchored, kugel.CanCollide, kugel.CanTouch, kugel.CanQuery = true, false, false, false
	kugel.CastShadow = false
	kugel.Position = weltMitte(welt) + Vector3.new(math.cos(winkel) * abstand, 3, math.sin(winkel) * abstand)
	kugel.Parent = blitzOrdner
	blitze[welt][kugel] = art
	mengen[welt] += 1
end
for welt in Config.WELTEN do
	for _ = 1, Config.BLITZE_PRO_WELT / 2 do
		blitzEinschlag(welt)
	end
end

task.spawn(function()
	while true do
		local sturm = workspace:GetAttribute("Sturm")
		task.wait(Config.BLITZ_ABSTAND / (if sturm then 3 else 1))
		for welt in Config.WELTEN do
			if mengen[welt] < Config.BLITZE_PRO_WELT * (if sturm then 1.5 else 1) then
				blitzEinschlag(welt)
			end
		end
	end
end)
task.spawn(function()
	while true do
		task.wait(Config.STURM_PAUSE)
		workspace:SetAttribute("Sturm", true)
		task.wait(Config.STURM_DAUER)
		workspace:SetAttribute("Sturm", false)
	end
end)

-- Hauptschleife: 10-mal pro Sekunde fangen und verkaufen --------------------
local verkaufsStellen = {}
for i in Config.WELTEN do
	verkaufsStellen[i] = karte:WaitForChild("Verkauf" .. i).Position
end
local function flach(a, b)
	return Vector2.new(a.X - b.X, a.Z - b.Z).Magnitude
end

local function spielerPruefen(player, d, root)
	local position = root.Position
	local welt = weltBei(position)
	if position.Y < -30 then
		teleport(player, math.min(welt, d.welt))
		return
	end
	if welt > d.welt then
		teleport(player, d.welt)
		return
	end
	if d.energie > 0 and flach(position, verkaufsStellen[welt]) < 8 then
		local gewinn = Regeln.verkaufen(d, Config)
		geaendert[player] = true
		Remotes.Meldung:FireClient(player, "verkauft", gewinn)
	end
	local reichweite = Config.FAENGER[d.faenger].reichweite
	for kugel, art in blitze[welt] do
		if flach(position, kugel.Position) < reichweite and math.abs(position.Y - kugel.Position.Y) < 14 then
			local menge = Regeln.fangen(d, art, welt, workspace:GetAttribute("Sturm") == true, Config)
			if menge > 0 then
				geaendert[player] = true
				Remotes.Gefangen:FireClient(player, kugel.Position, art, menge)
				blitze[welt][kugel] = nil
				mengen[welt] -= 1
				kugel:Destroy()
			else
				if os.clock() - (letzteWarnung[player] or -10) > 4 then
					letzteWarnung[player] = os.clock()
					antworten(player, false, "Akku voll! Folge dem Strahl zum Verkaufen")
				end
				break
			end
		end
	end
end

while true do
	task.wait(0.1)
	for player, d in daten do
		local root = wurzel(player)
		if root then
			spielerPruefen(player, d, root)
		end
		if geaendert[player] then
			geaendert[player] = nil
			zeigen(player)
		end
	end
end
