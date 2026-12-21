# Großes Vorstell-Video "Blitzi Essentials" – alle Funktionen inkl. Styles, Cosmetics & Kill-Animationen.
# Aus echten Spiel-Aufnahmen (promo/hd, promo/hd2, promo/hd3), mit Kapitel-Karten und weichen Übergängen.
# Aufruf: python3 tour2.py out.mp4 [audio.wav]   |   python3 tour2.py frames t1 t2 ...  (Einzelbilder zum Prüfen)
import sys, os, math, subprocess
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from multiprocessing import Pool

HERE = os.path.dirname(os.path.abspath(__file__))
SHOT_DIRS = [os.path.join(HERE, '..', d) for d in ('hd', 'hd2', 'hd3')]
W, H, FPS = 1920, 1080, 30
XF = 0.45            # Überblendzeit zwischen zwei Aufnahmen (s)
INTRO, OUTRO = 5.0, 5.5
CARD = 1.7           # Dauer einer Kapitel-Karte

PINK, RED, VIOLET = (255, 111, 181), (255, 77, 94), (42, 31, 61)
DIM = (196, 184, 222)
FD = '/usr/share/fonts/opentype/inter/'
F_TITLE = ImageFont.truetype(FD + 'InterDisplay-Bold.otf', 52)
F_DESC = ImageFont.truetype(FD + 'Inter-Medium.otf', 32)
F_CHIP = ImageFont.truetype(FD + 'Inter-Bold.otf', 22)
F_BIG = ImageFont.truetype(FD + 'InterDisplay-Black.otf', 120)
F_CHAP = ImageFont.truetype(FD + 'InterDisplay-Black.otf', 110)
F_NUM = ImageFont.truetype(FD + 'Inter-Bold.otf', 34)
F_SUB = ImageFont.truetype(FD + 'Inter-SemiBold.otf', 40)
F_SMALL = ImageFont.truetype(FD + 'Inter-Medium.otf', 30)

# Kapitel: (Name, Untertitel, Liste von (Datei, Dauer, Titel, Beschreibung, Art))
# Art: 'ui' = Menü, 'game' = im Spiel, 'kill' = Kill-Animation (Blitz + Einschlag-Sound), 'wing' = Flügel
CH = [
    ('HAUPTMENÜ', 'Alles auf einen Blick – Taste M', [
        ('01_hub', 4.2, 'Hauptmenü', 'Alle Funktionen als Kacheln · der Punkt oben rechts schaltet direkt an/aus', 'ui'),
        ('02_hub_hover', 3.2, 'Tooltips', 'Beim Draufzeigen siehst du sofort, was eine Funktion macht', 'ui'),
        ('03_hub_search', 3.4, 'Suche', 'Findet Funktionen und einzelne Einstellungen – ein Klick springt hin', 'ui'),
    ]),
    ('BLITZI STYLES', '40 Texture Packs · jedes Item einzeln', [
        ('10_styles_key', 3.4, 'Eigener Key', 'Blitzi Styles wird mit einem extra Key freigeschaltet', 'ui'),
        ('11_styles_pvp', 3.8, 'PvP-Items', 'Totem, Perle, Kristall, Äpfel … für jedes Item ein anderes Pack wählen', 'ui'),
        ('12_styles_weapons', 3.2, 'Waffen & Rüstung', 'Schwerter, Äxte, Bögen, Rüstungsteile – alles einzeln', 'ui'),
        ('13_styles_hud', 3.2, 'HUD', 'Herzen, Fadenkreuz, Hotbar, Hunger, Buttons, Inventar & Schrift', 'ui'),
        ('14_styles_world', 3.2, 'Welt', 'Feuer, Obsidian, Wolken, Sonne & Mond – und eigene Himmel', 'ui'),
        ('15_styles_packs', 3.4, 'Ganze Packs', 'Oder ein komplettes Pack mit einem Klick übernehmen', 'ui'),
        ('s4_game', 3.6, 'Direkt im Spiel', 'Anwenden drücken – die Texturen sind sofort da', 'game'),
        ('s5_sky', 3.2, 'Eigener Himmel', 'Himmel aus den Packs werden automatisch übernommen', 'game'),
        ('s6_third', 3.2, 'Rüstung & Waffen', 'Auch Rüstung am Körper und Items in der Hand', 'game'),
    ]),
    ('COSMETICS', 'Rücken · Flügel · Fuß-Spuren', [
        ('30_cos_t0', 3.6, 'Rücken-Items', 'Katana, Bogen, Schild, Umhang & mehr – in deiner Farbe', 'ui'),
        ('30_cos_t1', 3.4, 'Flügel', 'Fünf handgepixelte Flügel mit 3D-Vorschau', 'ui'),
        ('w_angel', 2.6, 'Engelsflügel', 'Leuchtende Federn – schlagen sanft beim Laufen', 'wing'),
        ('w_demon', 2.4, 'Dämonenflügel', 'Knochen & Membran mit glühenden Kanten', 'wing'),
        ('w_butterfly', 2.4, 'Schmetterling', 'Bunte, halbtransparente Flügel', 'wing'),
        ('w_crystal', 2.4, 'Kristallflügel', 'Glasklar mit Glanz', 'wing'),
        ('w_sakura', 2.6, 'Sakura-Flügel', 'Verlieren ab und zu Kirschblüten', 'wing'),
        ('w_fly2', 3.0, 'Beim Fliegen', 'Beim Fliegen schlagen die Flügel kräftig', 'wing'),
        ('30_cos_t2', 3.4, 'Fuß-Spuren', 'Zehn Spuren, die beim Laufen hinter dir erscheinen', 'ui'),
        ('t_rainbow', 2.8, 'Regenbogen', 'Eine Spur in allen Farben', 'game'),
        ('t_sakura', 3.0, 'Kirschblüten', 'Und noch viele mehr: Flammen, Seelenfeuer, Funken, Noten, Schnee …', 'game'),
    ]),
    ('KILL-ANIMATIONEN', '15 Effekte · frei kombinierbar', [
        ('2x_effects_kill', 3.6, 'Kill-Effekte', 'Jeden Teil einzeln an- und ausschalten – mit Vorschau', 'ui'),
        ('k_slash', 2.4, 'Schwertschnitt', 'Ein glühendes X durch den Gegner', 'kill'),
        ('k_blackhole', 2.4, 'Schwarzes Loch', 'Alles wird in die Mitte gezogen', 'kill'),
        ('k_tornado', 2.4, 'Tornado', 'Ein Wirbel aus Partikeln', 'kill'),
        ('k_pillar', 2.4, 'Lichtsäule', 'Ein Strahl schießt in den Himmel', 'kill'),
        ('k_sakura', 2.4, 'Kirschblüten-Explosion', 'Ein Regen aus Blüten', 'kill'),
        ('k_ice', 2.4, 'Eis', 'Splitter frieren alles ein', 'kill'),
        ('k_confetti', 2.4, 'Konfetti', 'Bunt und laut', 'kill'),
        ('k_ko', 2.6, 'K.O.', 'Ein großes 3D-„K.O.“ mit Amboss-Sound', 'kill'),
        ('k_firework', 2.4, 'Die Klassiker', 'Dazu Feuerwerk, Seelen, Blitz, Schockwelle & Kopf', 'kill'),
        ('k_souls', 2.2, None, None, 'kill'),
    ]),
    ('PVP', 'Mehr Kontrolle im Kampf', [
        ('2x_slot_lock', 3.6, 'Slot Lock', 'Slots in Inventar & Hotbar sperren – nie wieder aus Versehen droppen', 'ui'),
        ('2x_kits', 3.2, 'Inventar-Kits', 'Inventar-Layouts speichern, als Vorlage anzeigen & teilen', 'ui'),
        ('2x_effects', 3.6, 'Effekte', 'Mace- & Totem-Effekte: Schockwelle, Bodenriss, Kamerawackeln', 'ui'),
        ('2x_hit_color', 3.4, 'Hit Color', 'Eigene Trefferfarbe für Spieler, dich und Mobs', 'ui'),
        ('2x_hit_sounds', 3.2, 'Treffer-Sounds', 'Eigene Sounds für Treffer, Krits & Kills – mit Vorhören', 'ui'),
    ]),
    ('OPTIK', 'Sieh mehr, sieh schöner', [
        ('2x_item_display', 3.2, 'Item Glow', 'Leuchtender Umriss für Items am Boden', 'ui'),
        ('2x_item_size', 3.2, 'Item-Größe', 'Die Größe jedes einzelnen Items einstellen', 'ui'),
        ('2x_sky', 3.2, 'Custom Sky', 'Eigene Himmel, Sonne, Mond & Wolkenfarbe', 'ui'),
        ('2x_fullbright', 3.0, 'Fullbright – Taste G', 'Alles hell, weich eingeblendet', 'ui'),
        ('2x_zoom', 3.0, 'Zoom – Taste C', 'Mausrad ändert die Stärke · weiche Animation', 'ui'),
    ]),
    ('HUD & BEGLEITER', 'Dein Bildschirm, deine Freunde', [
        ('2x_hud', 3.6, 'HUD-Editor', 'FPS, Ping, CPS, Keystrokes & mehr frei platzieren', 'ui'),
        ('2x_companions', 3.4, 'Begleiter', 'Samurai, Ninja, Shōgun und Tiere mit Kabuto-Helm', 'ui'),
        ('40_compset_a', 3.0, 'Begleiter-Einstellungen', 'Größe, Position, Partikel und Rüstungsfarbe', 'ui'),
    ]),
    ('EINSTELLUNGEN & DESIGN', 'Alles so, wie du es willst', [
        ('50_settings_t0', 3.0, 'Einstellungen', 'Sprache, Leistungsmodus, Animationen & mehr', 'ui'),
        ('50_settings_t2', 2.8, 'Profile', 'Als Profil speichern und als Code teilen', 'ui'),
        ('50_settings_t3', 2.6, 'Backups', 'Automatische Sicherung bei jedem Start', 'ui'),
        ('55_lang', 2.6, 'Sprache', 'Deutsch & Englisch – sofort umschaltbar', 'ui'),
        ('60_design_t0', 3.2, 'Themes', 'Sakura, Blitzi, Dunkel, Hell, Ozean, Sunset, Samurai …', 'ui'),
        ('60_design_t1', 3.0, 'Eigene Farben', 'Farbrad, HEX, Farbverlauf oder Regenbogen', 'ui'),
        ('60_design_t3', 2.8, 'Effekte', 'Unschärfe, Deckkraft, Animationen und Hover', 'ui'),
    ]),
]

# ---- Zeitplan: Kapitel-Karte, dann die Aufnahmen; jede Aufnahme überlappt die vorige um XF ----
SEG = []   # (start, dauer, typ, daten)
t = INTRO - XF
for ci, (name, sub, shots) in enumerate(CH):
    SEG.append((t, CARD, 'card', (ci, name, sub, shots[0][0])))
    t += CARD
    for s in shots:
        SEG.append((t, s[1], 'shot', s))
        t += s[1]
OUTRO_START = t
DUR = OUTRO_START + OUTRO
CHAPTERS = [(s[0], s[3][1]) for s in SEG if s[2] == 'card']
SHOT_EVENTS = [(s[0], s[3][4], s[3][0]) for s in SEG if s[2] == 'shot']   # für den Ton

FX, FY, FW, FH = 208, 22, 1504, 846
RAD = 22


def ease(x):
    x = max(0.0, min(1.0, x))
    return 1 - (1 - x) ** 3


def ease_io(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


_cache = {}


def shot(name):
    if name not in _cache:
        path = next(os.path.join(d, name + '.png') for d in SHOT_DIRS if os.path.exists(os.path.join(d, name + '.png')))
        im = Image.open(path).convert('RGB')
        bg = im.resize((480, 270)).filter(ImageFilter.GaussianBlur(14)).resize((W, H), Image.BILINEAR)
        bg = Image.blend(bg, Image.new('RGB', (W, H), (14, 9, 22)), 0.62)
        _cache[name] = (im, bg)
    return _cache[name]


MASK = Image.new('L', (FW, FH), 0)
ImageDraw.Draw(MASK).rounded_rectangle((0, 0, FW - 1, FH - 1), RAD, fill=255)
SHADOW = Image.new('L', (W, H), 0)
ImageDraw.Draw(SHADOW).rounded_rectangle((FX - 4, FY + 10, FX + FW + 4, FY + FH + 18), RAD + 6, fill=170)
SHADOW = SHADOW.filter(ImageFilter.GaussianBlur(22))


def shot_frame(s, local):
    """Aufnahme mit Ken-Burns-Zoom im abgerundeten Rahmen; Kill-Aufnahmen mit kurzem 'Punch'."""
    name, dur, kind = s[0], s[1], s[4]
    im, bg = shot(name)
    p = max(0.0, min(1.0, local / (dur + XF)))
    if kind == 'ui':
        z = 1.0 + 0.03 * p
    elif kind == 'kill':
        z = 1.04 + 0.05 * p + 0.06 * math.exp(-max(0.0, local - XF * 0.5) * 7)
    else:
        z = 1.02 + 0.07 * p
    cw, ch = 1920 / z, 1080 / z
    x0, y0 = (1920 - cw) / 2, (1080 - ch) * (0.45 if kind == 'ui' else 0.5)
    crop = im.resize((FW, FH), Image.BICUBIC, box=(x0, y0, x0 + cw, y0 + ch))
    out = bg.copy()
    out.paste((0, 0, 0), (0, 0), SHADOW)
    out.paste(crop, (FX, FY), MASK)
    d = ImageDraw.Draw(out)
    d.rounded_rectangle((FX, FY, FX + FW - 1, FY + FH - 1), RAD, outline=(110, 86, 150), width=2)
    if kind == 'kill':   # weißer Blitz beim Einschlag
        f = math.exp(-max(0.0, local - XF * 0.6) * 10) if local > XF * 0.6 else 0.0
        if f > 0.02:
            out = Image.blend(out, Image.new('RGB', (W, H), (255, 236, 246)), 0.5 * f)
    return out


def caption_of(idx):
    """Untertitel eines Shot-Segments (None = vorige Karte weiterzeigen)."""
    while SEG[idx][2] == 'shot' and SEG[idx][3][2] is None:
        idx -= 1
    return idx


def draw_caption(img, idx, k, alpha_out):
    chap = CH[chapter_of(idx)][0]
    _, _, title, desc, _ = SEG[idx][3]
    a = int(255 * k * alpha_out)
    if a <= 0:
        return
    dy = int((1 - k) * 24)
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    cx, cy = FX + 4, FY + FH + 30 + dy
    chip_w = d.textlength(chap, font=F_CHIP) + 30
    d.rounded_rectangle((cx, cy + 14, cx + chip_w, cy + 48), 17, fill=PINK + (int(55 * k * alpha_out),),
                        outline=PINK + (int(170 * k * alpha_out),), width=2)
    d.text((cx + 15, cy + 19), chap, font=F_CHIP, fill=PINK + (a,))
    d.text((cx + chip_w + 20, cy + 2), title, font=F_TITLE, fill=(255, 255, 255, a))
    d.text((cx + 2, cy + 72), desc, font=F_DESC, fill=DIM + (a,))
    img.paste(ov, (0, 0), ov)


def chapter_of(idx):
    while SEG[idx][2] != 'card':
        idx -= 1
    return SEG[idx][3][0]


def draw_progress(img, t):
    d = ImageDraw.Draw(img)
    y = H - 22
    x0, x1 = FX, FX + FW
    d.rounded_rectangle((x0, y, x1, y + 6), 3, fill=(60, 46, 84))
    p = max(0.0, min(1.0, (t - INTRO) / (OUTRO_START - INTRO)))
    if p > 0:
        d.rounded_rectangle((x0, y, x0 + max(6, int((x1 - x0) * p)), y + 6), 3, fill=PINK)
    for st, _ in CHAPTERS[1:]:
        px = x0 + int((x1 - x0) * (st + XF - INTRO) / (OUTRO_START - INTRO))
        d.rectangle((px - 1, y - 3, px + 1, y + 9), fill=(255, 255, 255))


def grad_text(d, x, y, text, font, alpha):
    for j, ch in enumerate(text):
        f = j / max(1, len(text) - 1)
        col = tuple(int(PINK[k] + (RED[k] - PINK[k]) * f) for k in range(3))
        d.text((x, y), ch, font=font, fill=col + (alpha,))
        x += d.textlength(ch, font=font)
    return x


def title_text(d, cx, y, font, alpha):
    a, b = 'Blitzi ', 'Essentials'
    wa, wb = d.textlength(a, font=font), d.textlength(b, font=font)
    x = grad_text(d, cx - (wa + wb) / 2, y, 'Blitzi', font, alpha)
    x += d.textlength(' ', font=font)
    d.text((x, y), b, font=font, fill=(255, 255, 255, alpha))


def petals(d, t, alpha, n=26):
    for i in range(n):
        seed = (i * 0.618034) % 1
        sp = 60 + (i * 37 % 11) * 9
        y = (t * sp + seed * (H + 80)) % (H + 80) - 40
        x = ((i * 0.381966) % 1) * W + math.sin(t * 0.8 + i * 1.7) * 40
        r = 7 + (i % 3) * 3
        ang = t * (0.8 + i % 5 * 0.2) + i
        pts = [(x + math.cos(ang + q) * r * (1.0 if q in (0, math.pi) else 0.55),
                y + math.sin(ang + q) * r * (1.0 if q in (0, math.pi) else 0.55)) for q in (0, math.pi / 2, math.pi, 3 * math.pi / 2)]
        d.polygon(pts, fill=(244, 167, 195, int(alpha * (0.35 + 0.25 * (i % 3) / 2))))


def card_screen(t, kind):
    """Intro- bzw. Outro-Bild über der unscharfen Welt."""
    _, bg = shot('00_world')
    img = bg.copy()
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    local = t if kind == 'intro' else t - OUTRO_START
    total = INTRO if kind == 'intro' else OUTRO
    fade_out = 1.0 if kind == 'outro' else max(0.0, min(1.0, (total - local) / 0.5))
    petals(d, t, 255 * min(1.0, local / 0.8) * fade_out)
    k = ease(local / 0.7)
    a = int(255 * k * fade_out)
    y = 300 + int((1 - k) * 40)
    title_text(d, W / 2, y, F_BIG, a)
    k2 = ease((local - 0.35) / 0.7)
    a2 = int(255 * k2 * fade_out)
    if kind == 'intro':
        lines = [('Jetzt mit Styles, Cosmetics & neuen Kill-Animationen', F_SUB, (255, 255, 255)),
                 ('Alle Funktionen in 3 Minuten', F_SMALL, DIM)]
    else:
        lines = [('Taste M öffnet das Menü', F_SUB, (255, 255, 255)), ('Minecraft 1.21.11 · Fabric', F_SMALL, DIM)]
    yy = y + 190 + int((1 - k2) * 30)
    for txt, f, col in lines:
        tw = d.textlength(txt, font=f)
        d.text((W / 2 - tw / 2, yy), txt, font=f, fill=col + (a2,))
        yy += 64
    if kind == 'intro':   # Kapitel-Chips nacheinander einblenden
        names = ['Hauptmenü', 'Styles', 'Cosmetics', 'Kill-Animationen', 'PvP', 'Optik', 'HUD & Begleiter', 'Einstellungen & Design']
        x_total = sum(d.textlength(n, font=F_CHIP) + 52 for n in names) - 16
        x = W / 2 - x_total / 2
        for j, n in enumerate(names):
            kj = ease((local - 0.9 - j * 0.12) / 0.5)
            aj = int(255 * kj * fade_out)
            wj = d.textlength(n, font=F_CHIP) + 36
            yj = 760 + int((1 - kj) * 18)
            d.rounded_rectangle((x, yj, x + wj, yj + 40), 20, fill=PINK + (int(40 * kj * fade_out),), outline=PINK + (int(150 * kj * fade_out),), width=2)
            d.text((x + 18, yj + 8), n, font=F_CHIP, fill=(255, 255, 255, aj))
            x += wj + 16
    lw = int(260 * k)
    d.rounded_rectangle((W / 2 - lw / 2, y + 160, W / 2 + lw / 2, y + 166), 3, fill=PINK + (a,))
    img.paste(ov, (0, 0), ov)
    return img


def chapter_card(seg, local):
    """Kapitel-Karte: pinker Balken wischt durchs Bild, große Kapitel-Schrift fährt rein."""
    ci, name, sub, first = seg[3]
    _, bg = shot(first)
    img = bg.copy()
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    petals(d, local + ci * 7, 150, 14)
    kin = ease(local / 0.55)
    kout = ease_io((local - (CARD - 0.25)) / 0.6)     # ab hier rauswischen (geht in die Überblendung)
    a = int(255 * kin * (1 - kout))
    off = int((1 - kin) * 140) - int(kout * 140)
    num = f'{ci + 1:02d} / {len(CH):02d}'
    d.text((W / 2 - d.textlength(num, font=F_NUM) / 2, 330), num, font=F_NUM, fill=PINK + (a,))
    tw = d.textlength(name, font=F_CHAP)
    grad_text(d, W / 2 - tw / 2 + off, 390, name, F_CHAP, a)
    sw = d.textlength(sub, font=F_SUB)
    d.text((W / 2 - sw / 2 - off * 0.6, 545), sub, font=F_SUB, fill=DIM + (a,))
    lw = int(320 * kin * (1 - kout))
    d.rounded_rectangle((W / 2 - lw / 2, 525, W / 2 + lw / 2, 531), 3, fill=PINK + (a,))
    img.paste(ov, (0, 0), ov)
    # Diagonaler Wisch beim Reinkommen
    if local < 0.5:
        p = ease_io(local / 0.5)
        x = -400 + p * (W + 800)
        w = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        ImageDraw.Draw(w).polygon([(x - 260, 0), (x + 40, 0), (x - 160, H), (x - 460, H)], fill=PINK + (int(200 * math.sin(p * math.pi)),))
        img.paste(w, (0, 0), w)
    return img


def seg_frame(i, local):
    s = SEG[i]
    return chapter_card(s, local) if s[2] == 'card' else shot_frame(s[3], local)


def render_frame(fi):
    t = fi / FPS
    if t < INTRO - XF:
        return card_screen(t, 'intro')
    if t >= OUTRO_START:
        img = card_screen(t, 'outro')
        k = max(0.0, min(1.0, (DUR - t) / 0.8))
        if k < 1:
            img = Image.blend(Image.new('RGB', (W, H), (0, 0, 0)), img, k)
        return img
    i = max(j for j in range(len(SEG)) if SEG[j][0] <= t)
    local = t - SEG[i][0]
    img = seg_frame(i, local)
    if i == 0 and local < XF:
        img = Image.blend(card_screen(t, 'intro'), img, ease(local / XF))
    elif i > 0 and local < XF:
        prev = seg_frame(i - 1, local + SEG[i - 1][1])
        img = Image.blend(prev, img, ease(local / XF))
    end = SEG[i][0] + SEG[i][1]
    last = i == len(SEG) - 1
    out_a = max(0.0, (end - t) / XF) if last and t > end - XF else 1.0
    if SEG[i][2] == 'shot':
        prev_is_shot = SEG[i - 1][2] == 'shot'
        fresh = SEG[i][3][2] is not None
        ci = caption_of(i)
        if fresh and prev_is_shot and local < 0.22:
            draw_caption(img, caption_of(i - 1), 1.0, 1 - local / 0.22)
        k = ease((local - 0.18) / 0.45) if fresh else 1.0
        draw_caption(img, ci, k, out_a)
        draw_progress(img, t)
    if last and t > end - XF:
        img = Image.blend(img, card_screen(end, 'outro'), ease(1 - out_a))
    return img


def worker(fi):
    return render_frame(fi).tobytes()


if __name__ == '__main__':
    if sys.argv[1] == 'frames':
        os.makedirs(os.path.join(HERE, 'shots'), exist_ok=True)
        for a in sys.argv[2:]:
            render_frame(int(float(a) * FPS)).save(os.path.join(HERE, 'shots', f'f_{a}.png'))
        print('DUR', DUR)
        sys.exit()
    out = sys.argv[1]
    audio = sys.argv[2] if len(sys.argv) > 2 else None
    n = int(DUR * FPS)
    cmd = ['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-']
    if audio:
        cmd += ['-i', audio, '-c:a', 'aac', '-b:a', '192k', '-shortest']
    cmd += ['-c:v', 'libx264', '-preset', 'medium', '-crf', '19', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', out]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    with Pool(4) as pool:
        for k, buf in enumerate(pool.imap(worker, range(n), chunksize=8)):
            p.stdin.write(buf)
            if k % 600 == 0:
                print(k, '/', n, flush=True)
    p.stdin.close()
    p.wait()
    print('ok', out, DUR)
