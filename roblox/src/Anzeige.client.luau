-- Client: Fortschritt, Münzen, Shop und Meldungen auf dem Bildschirm.
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local TweenService = game:GetService("TweenService")

local Config = require(ReplicatedStorage:WaitForChild("Config"))
local Remotes = ReplicatedStorage:WaitForChild("Remotes")
local player = Players.LocalPlayer

local DUNKEL = Color3.fromRGB(24, 26, 44)
local GELB = Color3.fromRGB(255, 214, 50)
local WEISS = Color3.new(1, 1, 1)
local GRUEN = Color3.fromRGB(90, 220, 130)

local function neu(klasse, eltern, eigenschaften)
	local objekt = Instance.new(klasse)
	for name, wert in eigenschaften do
		objekt[name] = wert
	end
	if objekt:IsA("GuiObject") then
		objekt.BorderSizePixel = 0
	end
	objekt.Parent = eltern
	return objekt
end
local function rund(objekt, radius)
	neu("UICorner", objekt, { CornerRadius = UDim.new(0, radius) })
	return objekt
end
local function text(klasse, eltern, eigenschaften)
	local objekt = neu(klasse, eltern, { Font = Enum.Font.GothamBold, TextColor3 = WEISS, TextSize = 18 })
	for name, wert in eigenschaften do
		objekt[name] = wert
	end
	return objekt
end

local gui = neu("ScreenGui", player:WaitForChild("PlayerGui"), { Name = "BlitzObby", ResetOnSpawn = false })

-- Fortschritt oben in der Mitte
local kopf = rund(neu("Frame", gui, {
	AnchorPoint = Vector2.new(0.5, 0), Position = UDim2.new(0.5, 0, 0, 8), Size = UDim2.fromOffset(300, 54),
	BackgroundColor3 = DUNKEL, BackgroundTransparency = 0.2,
}), 14)
local kopfText = text("TextLabel", kopf, {
	BackgroundTransparency = 1, Position = UDim2.fromOffset(0, 6), Size = UDim2.new(1, 0, 0, 24), TextSize = 17,
})
local leiste = rund(neu("Frame", kopf, {
	Position = UDim2.new(0, 14, 1, -18), Size = UDim2.new(1, -28, 0, 8), BackgroundColor3 = Color3.fromRGB(60, 64, 96),
}), 4)
local fuellung = rund(neu("Frame", leiste, { Size = UDim2.fromScale(0, 1), BackgroundColor3 = GELB }), 4)

-- Münzen und Shop-Knopf links
local muenzText = rund(text("TextLabel", gui, {
	AnchorPoint = Vector2.new(0, 0.5), Position = UDim2.new(0, 12, 0.5, -52), Size = UDim2.fromOffset(120, 40),
	BackgroundColor3 = DUNKEL, BackgroundTransparency = 0.2, TextColor3 = GELB,
}), 12)
local shopKnopf = rund(text("TextButton", gui, {
	AnchorPoint = Vector2.new(0, 0.5), Position = UDim2.new(0, 12, 0.5, 0), Size = UDim2.fromOffset(120, 48),
	BackgroundColor3 = GELB, TextColor3 = DUNKEL, Text = "Shop", TextSize = 20,
}), 12)

-- Shop-Fenster (scrollt auf kleinen Bildschirmen)
local fenster = rund(neu("Frame", gui, {
	AnchorPoint = Vector2.new(0.5, 0.5), Position = UDim2.fromScale(0.5, 0.52), Size = UDim2.new(0.9, 0, 0.75, 0),
	BackgroundColor3 = DUNKEL, Visible = false, ZIndex = 5,
}), 18)
neu("UISizeConstraint", fenster, { MaxSize = Vector2.new(440, 480) })
text("TextLabel", fenster, {
	BackgroundTransparency = 1, Position = UDim2.fromOffset(20, 10), Size = UDim2.new(1, -80, 0, 40),
	Text = "Shop", TextSize = 24, TextXAlignment = Enum.TextXAlignment.Left, ZIndex = 6,
})
local zu = rund(text("TextButton", fenster, {
	AnchorPoint = Vector2.new(1, 0), Position = UDim2.new(1, -10, 0, 10), Size = UDim2.fromOffset(40, 40),
	BackgroundColor3 = Color3.fromRGB(220, 70, 80), Text = "X", ZIndex = 6,
}), 10)
local liste = neu("ScrollingFrame", fenster, {
	BackgroundTransparency = 1, Position = UDim2.fromOffset(14, 60), Size = UDim2.new(1, -28, 1, -74),
	AutomaticCanvasSize = Enum.AutomaticSize.Y, CanvasSize = UDim2.new(), ScrollBarThickness = 6, ZIndex = 6,
})
neu("UIListLayout", liste, { Padding = UDim.new(0, 8), SortOrder = Enum.SortOrder.LayoutOrder })

-- Meldung in der Mitte
local meldung = text("TextLabel", gui, {
	AnchorPoint = Vector2.new(0.5, 0), Position = UDim2.new(0.5, 0, 0, 76), Size = UDim2.new(0.9, 0, 0, 44),
	BackgroundTransparency = 1, TextTransparency = 1, TextStrokeColor3 = DUNKEL, TextSize = 26, ZIndex = 10,
})
local meldungNr = 0
local function melden(inhalt, farbe)
	meldungNr += 1
	local nr = meldungNr
	meldung.Text, meldung.TextColor3 = inhalt, farbe or WEISS
	meldung.TextTransparency, meldung.TextStrokeTransparency = 0, 0.3
	task.delay(2, function()
		if nr == meldungNr then
			TweenService:Create(meldung, TweenInfo.new(0.5), { TextTransparency = 1, TextStrokeTransparency = 1 }):Play()
		end
	end)
end

local knoepfe = {}
for i, ware in Config.SHOP do
	local zeile = rund(neu("Frame", liste, {
		LayoutOrder = i, Size = UDim2.new(1, -10, 0, 60), BackgroundColor3 = Color3.fromRGB(42, 46, 74), ZIndex = 6,
	}), 12)
	rund(neu("Frame", zeile, {
		Position = UDim2.fromOffset(12, 14), Size = UDim2.fromOffset(32, 32), ZIndex = 7,
		BackgroundColor3 = if ware.farben then Color3.fromRGB(table.unpack(ware.farben[1])) else GRUEN,
	}), 16)
	text("TextLabel", zeile, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(56, 8), Size = UDim2.new(1, -186, 0, 24),
		Text = ware.name, TextSize = 16, TextXAlignment = Enum.TextXAlignment.Left, ZIndex = 7,
		TextTruncate = Enum.TextTruncate.AtEnd,
	})
	text("TextLabel", zeile, {
		BackgroundTransparency = 1, Position = UDim2.fromOffset(56, 30), Size = UDim2.new(1, -186, 0, 20),
		Text = ware.text or "Leuchtspur hinter dir", TextSize = 12, Font = Enum.Font.Gotham,
		TextXAlignment = Enum.TextXAlignment.Left, ZIndex = 7, TextTruncate = Enum.TextTruncate.AtEnd,
	})
	local knopf = rund(text("TextButton", zeile, {
		AnchorPoint = Vector2.new(1, 0.5), Position = UDim2.new(1, -10, 0.5, 0), Size = UDim2.fromOffset(112, 40),
		TextSize = 15, TextColor3 = DUNKEL, ZIndex = 7,
	}), 10)
	knopf.Activated:Connect(function()
		local ok, antwort = Remotes.Shop:InvokeServer(ware.id)
		melden(antwort, if ok then GRUEN else Color3.fromRGB(255, 120, 120))
	end)
	knoepfe[ware] = knopf
end

shopKnopf.Activated:Connect(function()
	fenster.Visible = not fenster.Visible
end)
zu.Activated:Connect(function()
	fenster.Visible = false
end)

-- Knopf am Ziel
local nochmal = rund(text("TextButton", gui, {
	AnchorPoint = Vector2.new(0.5, 1), Position = UDim2.new(0.5, 0, 1, -90), Size = UDim2.fromOffset(250, 52),
	BackgroundColor3 = GRUEN, TextColor3 = DUNKEL, Text = "Nochmal von vorne", TextSize = 20, Visible = false,
}), 14)
nochmal.Activated:Connect(function()
	Remotes.Neustart:FireServer()
end)

local function aktualisieren()
	local level = player:GetAttribute("Level") or 1
	local muenzen = player:GetAttribute("Muenzen") or 0
	local fertig = level > Config.LETZTES_LEVEL
	local welt = Config.WELTEN[Config.weltVon(level)].name
	kopfText.Text = if fertig then "Geschafft!" else string.format("Level %d / %d  ·  %s", level, Config.LETZTES_LEVEL, welt)
	TweenService:Create(fuellung, TweenInfo.new(0.4), {
		Size = UDim2.fromScale((level - 1) / Config.LETZTES_LEVEL, 1),
	}):Play()
	muenzText.Text = muenzen .. " Münzen"
	nochmal.Visible = fertig
	for ware, knopf in knoepfe do
		local hat = player:GetAttribute("Hat_" .. ware.id)
		if not hat then
			knopf.Text = ware.preis .. " Münzen"
			knopf.BackgroundColor3 = if muenzen >= ware.preis then GELB else Color3.fromRGB(130, 134, 160)
		elseif ware.typ == "Kraft" then
			knopf.Text, knopf.BackgroundColor3 = "Aktiv", GRUEN
		elseif player:GetAttribute("Spur") == ware.id then
			knopf.Text, knopf.BackgroundColor3 = "Ablegen", GRUEN
		else
			knopf.Text, knopf.BackgroundColor3 = "Anlegen", WEISS
		end
	end
end
player.AttributeChanged:Connect(aktualisieren)
aktualisieren()

Remotes.Meldung.OnClientEvent:Connect(function(art, nummer)
	if art == "ziel" then
		melden("Du hast das Gewitter besiegt!  +" .. Config.MUENZEN_FUER_SIEG .. " Münzen", GELB)
	elseif (nummer - 1) % Config.LEVEL_PRO_WELT == 0 then
		melden("Neue Welt: " .. Config.WELTEN[Config.weltVon(nummer)].name, GELB)
	else
		melden("Checkpoint!  +" .. Config.MUENZEN_PRO_LEVEL .. " Münzen", GRUEN)
	end
end)
