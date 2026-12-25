-- Führt Server- und Client-Skripte der gebauten Datei in einem nachgebauten Mini-Roblox aus.
-- Start (nach dem Bauen): lune run test/spiel
-- Echte Lune-Instanzen prüfen dabei Klassen, Eigenschaftsnamen und Typen. Physik gibt es nicht.
local fs = require("@lune/fs")
local luau = require("@lune/luau")
local roblox = require("@lune/roblox")
local taskEcht = require("@lune/task")

-- Eigene Uhr: Wartezeiten laufen im Schnelldurchlauf
local uhr, schlange = 0, {}
local function planen(zeit, faden, ...)
	table.insert(schlange, { zeit = uhr + zeit, faden = faden, args = table.pack(...) })
end
local function weiter(faden, ...)
	local ok, fehler = coroutine.resume(faden, ...)
	if not ok then error(tostring(fehler) .. "\n" .. debug.traceback(faden), 0) end
end
local function alsFaden(f) return if type(f) == "thread" then f else coroutine.create(f) end
local task = {
	wait = function(t) planen(math.max(t or 0, 1 / 60), coroutine.running()) return coroutine.yield() end,
	spawn = function(f, ...) local c = alsFaden(f) weiter(c, ...) return c end,
	delay = function(t, f, ...) planen(t, alsFaden(f), ...) end,
	defer = function(f, ...) planen(0, alsFaden(f), ...) end,
}

local function signal()
	local s = { liste = {} }
	function s:Connect(f) table.insert(self.liste, f) return { Disconnect = function() end } end
	s.Once = s.Connect
	function s:feuern(...) for _, f in table.clone(self.liste) do weiter(coroutine.create(f), ...) end end
	return s
end

local EREIGNISSE = {}
for _, n in { "ChildAdded", "DescendantAdded", "CharacterAdded", "PlayerAdded", "PlayerRemoving", "OnServerEvent", "OnClientEvent",
	"Triggered", "Activated", "RenderStepped", "Died" } do EREIGNISSE[n] = true end

local huellen, kern = {}, setmetatable({}, { __mode = "k" })
local zusatz = {} -- Methoden, die Lune nicht kennt
local geladen, spieler, umgebung = {}, {}, nil
local function innen(w) return if kern[w] then kern[w].echt else w end
local function huelle(echt)
	if typeof(echt) ~= "Instance" then return echt end
	for _, h in huellen do if kern[h].echt == echt then return h end end
	local h = newproxy(true)
	local k = { echt = echt, extra = {}, signale = {} }
	kern[h] = k
	local mt = getmetatable(h)
	mt.__index = function(_, name)
		if EREIGNISSE[name] then
			k.signale[name] = k.signale[name] or signal()
			return k.signale[name]
		end
		if zusatz[name] then return zusatz[name] end
		if k.extra[name] ~= nil then return k.extra[name] end
		if name == "Position" and echt:IsA("BasePart") then return echt.CFrame.Position end
		local wert = echt[name]
		if type(wert) == "function" then
			return function(_, ...)
				local args = table.pack(...)
				for i = 1, args.n do args[i] = innen(args[i]) end
				local ergebnis = wert(echt, table.unpack(args, 1, args.n))
				if type(ergebnis) == "table" then
					local neu = {}
					for i, x in ergebnis do neu[i] = huelle(x) end
					return neu
				end
				return huelle(ergebnis)
			end
		end
		return huelle(wert)
	end
	mt.__newindex = function(_, name, wert)
		if name == "Position" and echt:IsA("BasePart") then
			echt.CFrame = roblox.CFrame.new(wert)
		elseif name == "Attachment0" or name == "Attachment1" or name == "Part0" or name == "Part1" or name == "Character" then
			k.extra[name] = wert
		elseif name == "Font" then
			echt.FontFace = roblox.Font.fromEnum(wert)
		elseif name == "Velocity" or name == "AssemblyLinearVelocity" then
			k.extra[name] = wert
		else
			echt[name] = innen(wert)
			if name == "Parent" and wert ~= nil then huelle(echt.Parent).ChildAdded:feuern(h) end
		end
	end
	mt.__eq = function(a, b) return kern[a].echt == kern[b].echt end
	mt.__tostring = function() return echt.Name end
	-- Teile sind sehr viele: nur dauerhaft merken, was Zustand hat oder mehrfach gebraucht wird
	table.insert(huellen, h)
	return h
end

local spielEcht = roblox.deserializePlace(fs.readFile("BlitzSimulator.rbxl"))
local ablage, dienste = {}, {}
local function dienst(name)
	if dienste[name] then return dienste[name] end
	local d = huelle(spielEcht:GetService(name))
	dienste[name] = d
	return d
end
dienste.DataStoreService = { GetDataStore = function() return {
	GetAsync = function(_, k) return ablage[k] end,
	SetAsync = function(_, k, w) ablage[k] = w end } end }
dienste.PhysicsService = { RegisterCollisionGroup = function() end, CollisionGroupSetCollidable = function() end }
dienste.TweenService = { Create = function(_, ding, info, ziele)
	assert(info, "TweenInfo fehlt")
	return { Play = function() for name, wert in ziele do ding[name] = wert end end } end }
local runService = { RenderStepped = signal(), IsStudio = function() return false end }
dienste.RunService = runService
local spielerDienst = { PlayerAdded = signal(), PlayerRemoving = signal(), GetPlayers = function() return table.clone(spieler) end }
dienste.Players = spielerDienst
local beimSchliessen
local spiel = { GetService = function(_, n) return dienst(n) end, BindToClose = function(_, f) beimSchliessen = f end }

function zusatz.WaitForChild(h, name)
	return h:FindFirstChild(name) or error("WaitForChild: " .. name .. " fehlt in " .. h.Name)
end
function zusatz.GetAttributeChangedSignal(h, name)
	local k = kern[h]
	k.signale["@" .. name] = k.signale["@" .. name] or signal()
	return k.signale["@" .. name]
end
function zusatz.SetAttribute(h, name, wert)
	kern[h].echt:SetAttribute(name, wert)
	zusatz.GetAttributeChangedSignal(h, name):feuern()
end
function zusatz.Destroy(h)
	local k = kern[h]
	for i = #huellen, 1, -1 do if huellen[i] == h then table.remove(huellen, i) break end end
	k.echt.Parent = nil
end
function zusatz.PivotTo(h, cf)
	local teil = kern[h].echt:FindFirstChild("HumanoidRootPart")
	if teil then teil.CFrame = cf end
end
function zusatz.Play() end
local aktiverClient
function zusatz.FireServer(h, ...) h.OnServerEvent:feuern(aktiverClient, ...) end
local meldungen = {}
function zusatz.FireClient(h, an, ...)
	if h.Name == "Meldung" then table.insert(meldungen, table.pack(...)) end
	if an == aktiverClient then h.OnClientEvent:feuern(...) end
end

local function laden(quelle, name)
	return luau.load(quelle, { debugName = name, environment = umgebung, injectGlobals = true })
end
umgebung = {
	game = spiel, workspace = dienst("Workspace"), task = task,
	warn = function(...) error("warn: " .. table.concat({ ... }, " "), 0) end,
	os = { clock = function() return uhr end },
	Instance = { new = function(klasse) return huelle(roblox.Instance.new(klasse)) end },
	Random = { new = function() return { NextNumber = function() return math.random() end } end },
	TweenInfo = { new = function(...) return { ... } end },
	Vector3 = roblox.Vector3, Vector2 = roblox.Vector2, CFrame = roblox.CFrame, Color3 = roblox.Color3, Enum = roblox.Enum,
	UDim = roblox.UDim, UDim2 = roblox.UDim2, ColorSequence = roblox.ColorSequence, NumberSequence = roblox.NumberSequence,
	require = function(modul)
		if not geladen[modul.Name] then geladen[modul.Name] = laden(modul.Source, modul.Name)() end
		return geladen[modul.Name]
	end,
}

local function laufen(sekunden)
	local ende = uhr + sekunden
	while uhr < ende do
		uhr += 0.05
		local faellig = {}
		for i = #schlange, 1, -1 do
			if schlange[i].zeit <= uhr then table.insert(faellig, 1, table.remove(schlange, i)) end
		end
		for _, f in faellig do weiter(f.faden, table.unpack(f.args, 1, f.args.n)) end
		runService.RenderStepped:feuern(0.05)
	end
	taskEcht.wait() -- Lune kurz Luft holen lassen
end

local function figur(p)
	local neu = umgebung.Instance.new
	local char = neu("Model")
	local root, mensch, anhang = neu("Part"), neu("Humanoid"), neu("Attachment")
	root.Name, mensch.Name = "HumanoidRootPart", "Humanoid"
	mensch.Health = 100
	root.CFrame = roblox.CFrame.new(0, 3, 45)
	anhang.Parent, root.Parent, mensch.Parent = root, char, char
	char.Parent = umgebung.workspace
	p.Character = char
	p.CharacterAdded:feuern(char)
	return root
end
local function beitreten(id)
	local p = umgebung.Instance.new("Player")
	p.Name = "Tester" .. id
	kern[p].extra.UserId = id
	local pg = umgebung.Instance.new("PlayerGui")
	pg.Name = "PlayerGui"
	pg.Parent = p
	p.Parent = umgebung.workspace -- nur damit Parent gesetzt ist
	table.insert(spieler, p)
	return p
end

-- Los geht's ---------------------------------------------------------------
local p = beitreten(1)
aktiverClient, spielerDienst.LocalPlayer = p, p
local starter = dienst("StarterPlayer"):FindFirstChildOfClass("StarterPlayerScripts")
for _, name in { "Welt", "Anzeige" } do
	weiter(coroutine.create(laden(starter:FindFirstChild(name).Source, name)))
end
weiter(coroutine.create(laden(dienst("ServerScriptService"):FindFirstChild("Server").Source, "Server")))
local root = figur(p)
laufen(1)

local remotes = dienst("ReplicatedStorage"):FindFirstChild("Remotes")
local karte = umgebung.workspace:FindFirstChild("Karte")
local stand
remotes.Stand.OnClientEvent:Connect(function(s) stand = s end)
local gui = p:FindFirstChild("PlayerGui"):FindFirstChild("BlitzSimulator")
local function hin(x, y, z) root.CFrame = roblox.CFrame.new(x, y, z) end
local function knopf(text)
	for _, k in gui:GetDescendants() do
		if k:IsA("TextButton") and k.Text == text then k.Activated:feuern() return end
	end
	error("Knopf fehlt: " .. text)
end
local function fuellen(welt)
	local menge = stand and stand.energie or 0
	for i = 1, 400 do
		hin(math.cos(i) * (i % 9) * 6, 3, -(welt - 1) * 190 + math.sin(i) * (i % 9) * 6)
		laufen(0.15)
		if stand and stand.energie > menge and stand.energie >= geladen.Config.AKKUS[stand.akku].platz then return end
	end
	error("Akku wird nicht voll")
end

fuellen(1)
for _, kugel in umgebung.workspace:FindFirstChild("Blitze"):GetChildren() do
	if kugel.Position.Z > -80 then hin(kugel.Position.X, 3, kugel.Position.Z) break end
end
laufen(0.3)
assert(meldungen[#meldungen][1] == "schlecht", "Warnung bei vollem Akku fehlt")
hin(-28, 3, 15) laufen(0.3)
assert(stand.muenzen >= 40 and stand.energie < 40, "Verkaufen klappt nicht")
print("ok  Fangen, Akku voll, Verkaufen: " .. stand.muenzen .. " Münzen")

knopf("40") laufen(0.3)
assert(stand.akku == 2, "Akku kaufen klappt nicht")
print("ok  Shop-Knopf kauft Akku")

hin(0, 3, -190) laufen(0.3)
assert(root.Position.Z > -95, "Gesperrte Welt ist betretbar")
hin(0, -50, 0) laufen(0.3)
assert(root.Position.Y > 0, "Absturz wird nicht abgefangen")
print("ok  Gesperrte Welt und Absturz bringen zurück")

-- Mit viel Geld neu beitreten: prüft Speichern und Laden
spielerDienst.PlayerRemoving:feuern(p)
assert(ablage.Spieler_1.akku == 2, "Nicht gespeichert")
ablage.Spieler_1.muenzen = 1e9
p:SetAttribute("Begonnen", nil)
spielerDienst.PlayerAdded:feuern(p)
laufen(0.3)
assert(stand.muenzen == 1e9 and stand.akku == 2)
print("ok  Speichern und Laden")

local tor = karte:FindFirstChild("Tor2")
local function promptVon(teil) return teil:FindFirstChildOfClass("ProximityPrompt") end
promptVon(karte:FindFirstChild("Tor3")).Triggered:feuern(p) laufen(0.2)
assert(stand.welt == 1 and tor.CanCollide)
promptVon(tor).Triggered:feuern(p) laufen(0.2)
assert(stand.welt == 2 and not tor.CanCollide and not promptVon(tor).Enabled, "Tor geht nicht auf")
fuellen(2)
print("ok  Tor öffnen, in Welt 2 fangen")

for i = 1, 40 do promptVon(karte:FindFirstChild("Ei" .. (i % 2 + 1))).Triggered:feuern(p) laufen(0.1) end
assert(#stand.angelegt == 3 and #string.split(p:GetAttribute("Begleiter"), ",") == 3)
knopf("Beste anlegen") laufen(0.2)
knopf("Ablegen") laufen(0.2)
assert(#stand.angelegt == 2, "Ablegen klappt nicht")
knopf("Anlegen") laufen(0.2)
assert(#stand.angelegt == 3, "Anlegen klappt nicht")
print("ok  Eier, Begleiter an- und ablegen")

for i = 1, 3 do remotes.Aktion:FireServer("kaufen", "welt") laufen(0.2) end
for i = 1, 12 do remotes.Aktion:FireServer("kaufen", "faenger") remotes.Aktion:FireServer("kaufen", "akku") laufen(0.1) end
assert(stand.welt == 5 and stand.faenger == 10 and stand.akku == 10)
for i = 1, 5 do
	promptVon(karte:FindFirstChild("Ei" .. i)).Triggered:feuern(p)
	remotes.Aktion:FireServer("reisen", i) laufen(0.3)
	assert(math.abs(root.Position.Z - (45 - (i - 1) * 190)) < 1, "Reisen klappt nicht")
end
print("ok  Alles auf Maximum, Reisen in alle Welten")

for _, quatsch in { { "kaufen" }, { "kaufen", {} }, { "reisen", 1.5 }, { "reisen", -1 }, { "anlegen", 5 }, { "ablegen" }, { 5 }, { "gibtsnicht" } } do
	remotes.Aktion:FireServer(table.unpack(quatsch))
end
laufen(0.2)
assert(stand.welt == 5)
print("ok  Unsinnige Nachrichten schaden nicht")

knopf("5 Mio") laufen(0.2)
assert(stand.aufstiege == 0, "Aufstieg braucht zweimal Drücken")
knopf("5 Mio") laufen(0.3)
assert(stand.aufstiege == 1 and stand.welt == 1 and stand.muenzen == 0 and next(stand.begleiter) and tor.CanCollide)
print("ok  Aufstieg")

-- Kugeln dürfen sich nicht anhäufen, auch nicht im Sturm
hin(0, 60, 0)
local sturm = false
for i = 1, 60 do laufen(5) sturm = sturm or umgebung.workspace:GetAttribute("Sturm") == true end
assert(sturm, "Kein Sturm")
local kugeln = #umgebung.workspace:FindFirstChild("Blitze"):GetChildren()
assert(kugeln <= 5 * 60, "Zu viele Blitze: " .. kugeln)
beimSchliessen()
assert(ablage.Spieler_1.aufstiege == 1)
print("ok  Sturm, 5 Minuten Dauerlauf (" .. kugeln .. " Blitze), Speichern beim Schließen")
print("Alle Spiel-Tests bestanden")
require("@lune/process").exit(0)
