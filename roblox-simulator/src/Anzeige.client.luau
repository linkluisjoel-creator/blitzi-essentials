-- Client: Münzen, Akku, Fenster für Shop, Begleiter und Welten.
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local TweenService = game:GetService("TweenService")

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Regeln = require(ReplicatedStorage:WaitForChild("Regeln"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")
local player = Players.LocalPlayer

local DUNKEL = Color3.fromRGB(24, 26, 44)
local ZEILE = Color3.fromRGB(42, 46, 74)
local GRAU = Color3.fromRGB(130, 134, 160)
local GELB = Color3.fromRGB(255, 214, 50)
local BLAU = Color3.fromRGB(80, 190, 255)
local GRUEN = Color3.fromRGB(90, 220, 130)
local ROT = Color3.fromRGB(255, 110, 110)
local WEISS = Color3.new(1, 1, 1)
local LINKS = Enum.TextXAlignment.Left

local function rgb(farbe)
	return Color3.fromRGB(table.unpack(farbe))
end
local function neu(klasse, eltern, eigenschaften): any
	local objekt: any = Instance.new(klasse)
	if objekt:IsA("GuiObject") then
		objekt.BorderSizePixel = 0
	end
	if objekt:IsA("TextLabel") or objekt:IsA("TextButton") then
		objekt.Font, objekt.TextColor3, objekt.TextSize = Enum.Font.GothamBold, WEISS, 18
	end
	for name, wert in eigenschaften do
		if name == "Rund" then
			local ecke = Instance.new("UICorner")
			ecke.CornerRadius = UDim.new(0, wert)
			ecke.Parent = objekt
		else
			objekt[name] = wert
		end
	end
	objekt.Parent = eltern
	return objekt
end
local gui = neu("ScreenGui", player:WaitForChild("PlayerGui"), { Name = "BlitzSimulator", ResetOnSpawn = false })

-- Kopfzeile: Münzen und Akku
local kopf = neu("Frame", gui, {
	AnchorPoint = Vector2.new(0.5, 0), Position = UDim2.new(0.5, 0, 0, 8), Size = UDim2.fromOffset(280, 66),
	BackgroundColor3 = DUNKEL, BackgroundTransparency = 0.2, Rund = 14,
})
local muenzText = neu("TextLabel", kopf, {
	BackgroundTransparency = 1, Position = UDim2.fromOffset(0, 5), Size = UDim2.new(1, 0, 0, 26), TextColor3 = GELB, TextSize = 20, Text = "Lädt …",
})
local leiste = neu("Frame", kopf, {
	Position = UDim2.new(0, 12, 1, -30), Size = UDim2.new(1, -24, 0, 20), BackgroundColor3 = Color3.fromRGB(60, 64, 96), Rund = 8,
})
local fuellung = neu("Frame", leiste, { Size = UDim2.fromScale(0, 1), BackgroundColor3 = BLAU, Rund = 8 })
local akkuText = neu("TextLabel", leiste, { BackgroundTransparency = 1, Size = UDim2.fromScale(1, 1), TextSize = 13, Text = "", ZIndex = 2 })
local sturmText = neu("TextLabel", gui, {
	AnchorPoint = Vector2.new(0.5, 0), Position = UDim2.new(0.5, 0, 0, 78), Size = UDim2.fromOffset(280, 28), Rund = 10,
	BackgroundColor3 = Color3.fromRGB(110, 80, 220), Text = "GEWITTERSTURM: doppelte Energie!", TextSize = 14, Visible = false,
})
workspace:GetAttributeChangedSignal("Sturm"):Connect(function()
	sturmText.Visible = workspace:GetAttribute("Sturm") == true
end)

-- Meldungen
local meldung = neu("TextLabel", gui, {
	AnchorPoint = Vector2.new(0.5, 0), Position = UDim2.new(0.5, 0, 0, 112), Size = UDim2.new(0.9, 0, 0, 36),
	BackgroundTransparency = 1, TextTransparency = 1, TextStrokeColor3 = DUNKEL, TextSize = 24, Text = "", ZIndex = 20,
})
local meldungNr = 0
local function melden(inhalt, farbe)
	meldungNr += 1
	local nr = meldungNr
	meldung.Text, meldung.TextColor3 = inhalt, farbe
	meldung.TextTransparency, meldung.TextStrokeTransparency = 0, 0.3
	task.delay(2, function()
		if nr == meldungNr then
			TweenService:Create(meldung, TweenInfo.new(0.5), { TextTransparency = 1, TextStrokeTransparency = 1 }):Play()
		end
	end)
end

-- Fenster
local fensterListe = {}
local function fensterBauen(nummer, titel, farbe)
	local knopf = neu("TextButton", gui, {
		AnchorPoint = Vector2.new(0, 0.5), Position = UDim2.new(0, 12, 0.5, (nummer - 2) * 54), Size = UDim2.fromOffset(116, 46),
		BackgroundColor3 = farbe, TextColor3 = DUNKEL, Text = titel, Rund = 12,
	})
	local fenster = neu("Frame", gui, {
		AnchorPoint = Vector2.new(0.5, 0.5), Position = UDim2.fromScale(0.5, 0.54), Size = UDim2.fromScale(0.9, 0.75),
		BackgroundColor3 = DUNKEL, Visible = false, ZIndex = 5, Rund = 18,
	})
	neu("UISizeConstraint", fenster, { MaxSize = Vector2.new(460, 460) })
	neu("TextLabel", fenster, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(20, 10), Size = UDim2.new(1, -80, 0, 40),
		Text = titel, TextSize = 24, TextXAlignment = LINKS, ZIndex = 6,
	})
	local zu = neu("TextButton", fenster, {
		AnchorPoint = Vector2.new(1, 0), Position = UDim2.new(1, -10, 0, 10), Size = UDim2.fromOffset(40, 40),
		BackgroundColor3 = Color3.fromRGB(220, 70, 80), Text = "X", ZIndex = 6, Rund = 10,
	})
	local liste = neu("ScrollingFrame", fenster, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(14, 60), Size = UDim2.new(1, -28, 1, -74),
		AutomaticCanvasSize = Enum.AutomaticSize.Y, CanvasSize = UDim2.new(), ScrollBarThickness = 6, ZIndex = 6,
	})
	neu("UIListLayout", liste, { Padding = UDim.new(0, 8), SortOrder = Enum.SortOrder.LayoutOrder })
	knopf.Activated:Connect(function()
		local auf = not fenster.Visible
		for _, anderes in fensterListe do
			anderes.Visible = false
		end
		fenster.Visible = auf
	end)
	zu.Activated:Connect(function()
		fenster.Visible = false
	end)
	table.insert(fensterListe, fenster)
	return liste
end
local shopListe = fensterBauen(1, "Shop", GELB)
local tierListe = fensterBauen(2, "Begleiter", Color3.fromRGB(255, 160, 205))
local weltListe = fensterBauen(3, "Welten", BLAU)

-- Eine Zeile mit Farbpunkt, zwei Texten und Knopf. Gibt eine Funktion zum Aktualisieren zurück.
local function zeileBauen(eltern, nummer, aktion)
	local zeile = neu("Frame", eltern, { LayoutOrder = nummer, Size = UDim2.new(1, -10, 0, 64), BackgroundColor3 = ZEILE, ZIndex = 6, Rund = 12 })
	local punkt = neu("Frame", zeile, { Position = UDim2.fromOffset(12, 17), Size = UDim2.fromOffset(30, 30), ZIndex = 7, Rund = 15 })
	local oben = neu("TextLabel", zeile, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(54, 9), Size = UDim2.new(1, -184, 0, 24),
		TextSize = 16, TextXAlignment = LINKS, ZIndex = 7, TextTruncate = Enum.TextTruncate.AtEnd,
	})
	local unten = neu("TextLabel", zeile, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(54, 33), Size = UDim2.new(1, -184, 0, 20),
		TextSize = 12, Font = Enum.Font.Gotham, TextXAlignment = LINKS, ZIndex = 7, TextTruncate = Enum.TextTruncate.AtEnd,
	})
	local knopf = neu("TextButton", zeile, {
		AnchorPoint = Vector2.new(1, 0.5), Position = UDim2.new(1, -10, 0.5, 0), Size = UDim2.fromOffset(112, 42),
		TextSize = 14, TextColor3 = DUNKEL, ZIndex = 7, Rund = 10,
	})
	knopf.Activated:Connect(aktion)
	return function(farbe, titel, text, knopfText, knopfFarbe)
		punkt.BackgroundColor3 = farbe
		oben.Text, unten.Text = titel, text
		knopf.Text, knopf.BackgroundColor3 = knopfText, knopfFarbe
	end, zeile
end
local function senden(name, wert)
	return function()
		Remotes.Aktion:FireServer(name, wert)
	end
end

local faengerZeile = zeileBauen(shopListe, 1, senden("kaufen", "faenger"))
local akkuZeile = zeileBauen(shopListe, 2, senden("kaufen", "akku"))
local aufstiegSicher = -10
local aufstiegZeile = zeileBauen(shopListe, 3, function()
	-- zweimal drücken, damit niemand aus Versehen alles zurücksetzt
	if os.clock() - aufstiegSicher < 4 then
		aufstiegSicher = -10
		Remotes.Aktion:FireServer("aufsteigen")
	else
		aufstiegSicher = os.clock()
		melden("Setzt alles außer Begleiter zurück! Nochmal drücken", ROT)
	end
end)
local weltZeilen = {}
local stand: any = nil
for i in Config.WELTEN do
	weltZeilen[i] = zeileBauen(weltListe, i, function()
		if stand and i <= stand.welt then
			Remotes.Aktion:FireServer("reisen", i)
		elseif stand and i == stand.welt + 1 then
			Remotes.Aktion:FireServer("kaufen", "welt")
		else
			melden("Schalte zuerst die Welt davor frei", ROT)
		end
	end)
end
neu("TextButton", tierListe, {
	LayoutOrder = 0, Size = UDim2.new(1, -10, 0, 42), BackgroundColor3 = GRUEN, TextColor3 = DUNKEL,
	Text = "Beste anlegen", ZIndex = 6, Rund = 12,
}).Activated:Connect(senden("beste"))
local leerText = neu("TextLabel", tierListe, {
	LayoutOrder = 1, Size = UDim2.new(1, -10, 0, 60), BackgroundTransparency = 1, TextSize = 15, TextWrapped = true,
	Text = "Noch keine Begleiter. Öffne ein Ei auf der Insel!", ZIndex = 6,
})

local tierZeilen = {}
local function preisKnopf(preis)
	return Regeln.kurz(preis), if stand.muenzen >= preis then GELB else GRAU
end
local function prozent(bonus)
	return "+" .. math.floor(bonus * 100 + 0.5) .. " % Münzen"
end

local function begleiterZeigen()
	local ids = Regeln.sortiert(stand, Config)
	leerText.Visible = #ids == 0
	for platz, id in ids do
		local tier = Regeln.tier(Config, id)
		local eintrag = tierZeilen[id]
		if not eintrag then
			local neuerEintrag = {}
			neuerEintrag.setzen, neuerEintrag.zeile = zeileBauen(tierListe, platz, function()
				Remotes.Aktion:FireServer(if neuerEintrag.an then "ablegen" else "anlegen", id)
			end)
			tierZeilen[id] = neuerEintrag
			eintrag = neuerEintrag
		end
		local angelegt = 0
		for _, andere in stand.angelegt do
			if andere == id then
				angelegt += 1
			end
		end
		eintrag.zeile.LayoutOrder = platz + 1
		-- Solange weitere freie Exemplare und Plätze da sind, bietet der Knopf "Anlegen" an
		local mehr = angelegt < stand.begleiter[id] and #stand.angelegt < Config.MAX_BEGLEITER
		eintrag.an = angelegt > 0 and not mehr
		local seltenheit = Config.SELTENHEITEN[tier.seltenheit]
		eintrag.setzen(rgb(seltenheit.farbe), tier.name .. "  x" .. stand.begleiter[id],
			seltenheit.name .. ", " .. prozent(tier.bonus) .. (if angelegt > 0 then ", " .. angelegt .. " dabei" else ""),
			if eintrag.an then "Ablegen" else "Anlegen", if eintrag.an then GRUEN else WEISS)
	end
end

local function aktualisieren()
	local faenger, akku = Config.FAENGER[stand.faenger], Config.AKKUS[stand.akku]
	muenzText.Text = Regeln.kurz(stand.muenzen) .. " Münzen"
	local voll = stand.energie >= akku.platz
	akkuText.Text = if voll then "AKKU VOLL, jetzt verkaufen!" else Regeln.kurz(stand.energie) .. " / " .. Regeln.kurz(akku.platz) .. " Energie"
	fuellung.BackgroundColor3 = if voll then ROT else BLAU
	TweenService:Create(fuellung, TweenInfo.new(0.15), { Size = UDim2.fromScale(stand.energie / akku.platz, 1) }):Play()

	local f, a = Config.FAENGER[stand.faenger + 1], Config.AKKUS[stand.akku + 1]
	if f then
		faengerZeile(rgb(f.farbe), f.name, "Kraft " .. faenger.kraft .. " > " .. f.kraft .. ", mehr Reichweite", preisKnopf(f.preis))
	else
		faengerZeile(rgb(faenger.farbe), faenger.name, "Bester Fänger", "Maximum", GRUEN)
	end
	if a then
		akkuZeile(BLAU, a.name, "Platz " .. Regeln.kurz(akku.platz) .. " > " .. Regeln.kurz(a.platz), preisKnopf(a.preis))
	else
		akkuZeile(BLAU, akku.name, "Größter Akku", "Maximum", GRUEN)
	end
	aufstiegZeile(Color3.fromRGB(190, 110, 255), "Aufstieg " .. stand.aufstiege + 1,
		"Neustart, dafür immer " .. prozent(Config.AUFSTIEG_BONUS), preisKnopf(Regeln.aufstiegPreis(stand, Config)))

	for i, welt in Config.WELTEN do
		local text = "Blitze geben x" .. welt.faktor .. " Energie"
		if i <= stand.welt then
			weltZeilen[i](rgb(welt.dunst), welt.name, text, "Hinreisen", GRUEN)
		else
			weltZeilen[i](GRAU, welt.name, text, preisKnopf(welt.preis))
		end
	end
	begleiterZeigen()
end
Remotes.Stand.OnClientEvent:Connect(function(neuerStand)
	stand = neuerStand
	aktualisieren()
end)

-- Ei-Karte: zeigt den neuen Begleiter
local eiKarte = neu("Frame", gui, {
	AnchorPoint = Vector2.new(0.5, 0.5), Position = UDim2.fromScale(0.5, 0.5), Size = UDim2.fromOffset(280, 150),
	BackgroundColor3 = DUNKEL, Visible = false, ZIndex = 15, Rund = 20,
})
local eiRand = neu("UIStroke", eiKarte, { Thickness = 5 })
local eiTexte = {}
for i, groesse in { 16, 28, 16 } do
	eiTexte[i] = neu("TextLabel", eiKarte, {
		BackgroundTransparency = 1, Position = UDim2.new(0, 0, 0, 14 + (i - 1) * 42), Size = UDim2.new(1, 0, 0, 38), TextSize = groesse, ZIndex = 16,
	})
end
local eiNr = 0
local function eiZeigen(id)
	local tier = Regeln.tier(Config, id)
	local seltenheit = Config.SELTENHEITEN[tier.seltenheit]
	local farbe = rgb(seltenheit.farbe)
	eiRand.Color = farbe
	eiTexte[1].Text, eiTexte[2].Text, eiTexte[3].Text = seltenheit.name, tier.name, prozent(tier.bonus)
	eiTexte[1].TextColor3 = farbe
	eiKarte.Size, eiKarte.Visible = UDim2.fromOffset(60, 30), true
	TweenService:Create(eiKarte, TweenInfo.new(0.4, Enum.EasingStyle.Back), { Size = UDim2.fromOffset(280, 150) }):Play()
	eiNr += 1
	local nr = eiNr
	task.delay(2.2, function()
		if nr == eiNr then
			eiKarte.Visible = false
		end
	end)
end

Remotes.Meldung.OnClientEvent:Connect(function(art, wert)
	if art == "ei" then
		eiZeigen(wert)
	elseif art == "verkauft" then
		melden("+" .. Regeln.kurz(wert) .. " Münzen", GELB)
	else
		melden(wert, if art == "gut" then GRUEN else ROT)
	end
end)
