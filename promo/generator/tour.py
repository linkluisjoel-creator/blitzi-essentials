# Inhalts-Video "Blitzi Essentials – alles, was drin ist" aus echten Spiel-Aufnahmen.
# Aufruf: python3 tour.py out.mp4 [audio.wav]   |   python3 tour.py frames t1 t2 ...  (Einzelbilder zum Prüfen)
import sys, os, math, subprocess
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from multiprocessing import Pool

HERE = os.path.dirname(os.path.abspath(__file__))
SHOTS = os.path.join(HERE, '..', 'hd')
W, H, FPS = 1920, 1080, 30
XF = 0.45                      # Überblendzeit zwischen zwei Aufnahmen (s)
INTRO, OUTRO = 4.5, 5.0

PINK, RED, VIOLET = (255, 111, 181), (255, 77, 94), (42, 31, 61)
DIM = (196, 184, 222)
FD = '/usr/share/fonts/opentype/inter/'
F_TITLE = ImageFont.truetype(FD + 'InterDisplay-Bold.otf', 52)
F_DESC = ImageFont.truetype(FD + 'Inter-Medium.otf', 32)
F_CHIP = ImageFont.truetype(FD + 'Inter-Bold.otf', 22)
F_BIG = ImageFont.truetype(FD + 'InterDisplay-Black.otf', 120)
F_SUB = ImageFont.truetype(FD + 'Inter-SemiBold.otf', 40)
F_SMALL = ImageFont.truetype(FD + 'Inter-Medium.otf', 30)

# (Datei, Dauer, Kapitel, Titel, Beschreibung) – Titel None = gleiche Karte wie davor (gescrollt)
S = [
    ('01_hub', 4.6, 'HAUPTMENÜ', 'Hauptmenü – Taste M', 'Alle Funktionen auf einen Blick · der Punkt oben rechts schaltet direkt an/aus'),
    ('02_hub_hover', 3.4, 'HAUPTMENÜ', 'Tooltips überall', 'Beim Draufzeigen siehst du sofort, was eine Funktion macht'),
    ('03_hub_search', 3.8, 'HAUPTMENÜ', 'Suche', 'Findet Funktionen und einzelne Einstellungen – ein Klick springt direkt hin'),
    ('10_slot_lock_a', 4.6, 'PVP', 'Slot Lock', 'Slots in Inventar & Hotbar sperren – nie wieder aus Versehen droppen'),
    ('11_kits_a', 4.2, 'PVP', 'Inventar-Kits', 'Inventar-Layouts speichern, im Inventar als Vorlage anzeigen & teilen'),
    ('12_effects_a', 4.8, 'PVP', 'Effekte', 'Mace-, Totem- & Kill-Effekte: Schockwelle, Bodenriss, Blitzschlag (optisch), Kamerawackeln'),
    ('13_hit_color_a', 4.6, 'PVP', 'Hit Color', 'Eigene Trefferfarbe für andere Spieler, dich und Mobs – mit Farbrad & Vorschau'),
    ('14_hit_sounds_a', 3.4, 'PVP', 'Treffer-Sounds', 'Eigene Sounds für Treffer, kritische Treffer & Kills'),
    ('14_hit_sounds_b', 2.6, 'PVP', None, None),
    ('14_hit_sounds_c', 2.8, 'PVP', 'Treffer-Sounds', 'Jeder Sound mit eigener Lautstärke & Tonhöhe – inklusive Vorhören'),
    ('15_item_display_a', 4.4, 'OPTIK', 'Item Glow', 'Leuchtender Umriss für Items am Boden – mit eigenen Regeln & Farben'),
    ('16_item_size_a', 3.6, 'OPTIK', 'Item-Größe', 'Die Größe jedes einzelnen Items am Boden einstellen'),
    ('16_item_size_c', 3.0, 'OPTIK', 'Item-Größe', 'Suche, Kategorien, Presets und Import/Export'),
    ('17_sky_a', 3.8, 'OPTIK', 'Custom Sky', 'Eigene Himmel mit Vorschau – Sonne, Mond & Wolkenfarbe'),
    ('17_sky_b', 3.0, 'OPTIK', 'Custom Sky', 'Auch für Nether und End'),
    ('18_fullbright_a', 4.2, 'OPTIK', 'Fullbright – Taste G', 'Alles hell, weich eingeblendet · bessere Sicht unter Wasser'),
    ('19_zoom_a', 4.4, 'OPTIK', 'Zoom – Taste C', 'Mausrad ändert die Stärke · weiche Animation · langsamere Maus beim Zoomen'),
    ('20_hud_a', 4.8, 'HUD', 'HUD-Editor', 'FPS, Ping, CPS, Keystrokes & mehr frei platzieren und skalieren – mit HUD-Profilen'),
    ('21_companions_a', 3.8, 'BEGLEITER', 'Begleiter', 'Kleine Samurai-Begleiter, die dir folgen – mit 3D-Vorschau zum Drehen'),
    ('21_companions_b', 3.0, 'BEGLEITER', 'Begleiter', 'Samurai, Rōnin, Ninja, Shōgun und viele Tiere mit Kabuto-Helm'),
    ('21_companions_c', 3.0, 'BEGLEITER', 'Begleiter', 'Jeder Begleiter hat eine Seltenheit'),
    ('40_compset_a', 3.8, 'BEGLEITER', 'Begleiter-Einstellungen', 'Größe, Position, Partikel und Rüstungsfarbe einstellen'),
    ('22_cosmetics_a', 4.4, 'COSMETICS', 'Cosmetics', 'Rücken-Items wie Katana, gekreuzte Schwerter, Bogen, Schild, Umhang – in deiner Farbe'),
    ('50_settings_t0_a', 4.2, 'EINSTELLUNGEN', 'Einstellungen', 'Sprache, Leistungsmodus, Animationen, Menü-Partikel & mehr'),
    ('50_settings_t1_a', 3.4, 'EINSTELLUNGEN', 'Tasten', 'Alle Tasten der Mod frei belegen'),
    ('50_settings_t2_a', 3.4, 'EINSTELLUNGEN', 'Profile', 'Einstellungen als Profil speichern und als Code mit Freunden teilen'),
    ('50_settings_t3_a', 3.2, 'EINSTELLUNGEN', 'Backups', 'Automatische Sicherung bei jedem Start – mit einem Klick wiederherstellen'),
    ('50_settings_t4_a', 3.2, 'EINSTELLUNGEN', 'Über', 'Version, automatische Updates und Lizenz-Status'),
    ('55_lang', 3.2, 'EINSTELLUNGEN', 'Sprache', 'Deutsch & Englisch – sofort umschaltbar'),
    ('60_design_t0_a', 4.0, 'DESIGN', 'Design – Themes', 'Sakura, Blitzi, Dunkel, Hell, Ozean, Sunset, Samurai oder ganz eigene Farben'),
    ('60_design_t1_a', 3.4, 'DESIGN', 'Eigene Farben', 'Farbrad, HEX, Farbverlauf oder Regenbogen'),
    ('60_design_t2_a', 3.2, 'DESIGN', 'Layout', 'Menü-Größe, Ecken-Radius, kompakte Ansicht'),
    ('60_design_t3_a', 3.2, 'DESIGN', 'Effekte', 'Unschärfe, Deckkraft, Animationen und Hover'),
    ('60_design_t4_a', 3.2, 'DESIGN', 'Teilen', 'Eigene Themes als Code exportieren und importieren'),
]

# Zeitplan: Start jeder Aufnahme (mit Überlappung für die Überblendung)
STARTS = []
t = INTRO - XF
for s in S:
    STARTS.append(t)
    t += s[1]
OUTRO_START = t
DUR = OUTRO_START + OUTRO
CHAPTERS = []
for i, s in enumerate(S):
    if not CHAPTERS or CHAPTERS[-1][1] != s[2]:
        CHAPTERS.append((STARTS[i], s[2]))

FX, FY, FW, FH = 208, 22, 1504, 846        # Rahmen der Spielaufnahme
RAD = 22


def ease(x):
    x = max(0.0, min(1.0, x))
    return 1 - (1 - x) ** 3


_cache = {}


def shot(name):
    if name not in _cache:
        im = Image.open(os.path.join(SHOTS, name + '.png')).convert('RGB')
        bg = im.resize((480, 270)).filter(ImageFilter.GaussianBlur(14)).resize((W, H), Image.BILINEAR)
        bg = Image.blend(bg, Image.new('RGB', (W, H), (14, 9, 22)), 0.62)
        _cache[name] = (im, bg)
    return _cache[name]


MASK = Image.new('L', (FW, FH), 0)
ImageDraw.Draw(MASK).rounded_rectangle((0, 0, FW - 1, FH - 1), RAD, fill=255)
SHADOW = Image.new('L', (W, H), 0)
ImageDraw.Draw(SHADOW).rounded_rectangle((FX - 4, FY + 10, FX + FW + 4, FY + FH + 18), RAD + 6, fill=170)
SHADOW = SHADOW.filter(ImageFilter.GaussianBlur(22))


def shot_frame(i, local):
    """Eine Aufnahme mit leichtem Ken-Burns-Zoom im abgerundeten Rahmen auf unscharfem Hintergrund."""
    name, dur = S[i][0], S[i][1]
    im, bg = shot(name)
    z = 1.0 + 0.03 * max(0.0, min(1.0, local / (dur + XF)))
    cw, ch = 1920 / z, 1080 / z
    x0, y0 = (1920 - cw) / 2, (1080 - ch) * 0.45
    crop = im.resize((FW, FH), Image.BICUBIC, box=(x0, y0, x0 + cw, y0 + ch))
    out = bg.copy()
    out.paste((0, 0, 0), (0, 0), SHADOW)
    out.paste(crop, (FX, FY), MASK)
    d = ImageDraw.Draw(out)
    d.rounded_rectangle((FX, FY, FX + FW - 1, FY + FH - 1), RAD, outline=(110, 86, 150), width=2)
    return out


def card_for(i):
    """Untertitel der Aufnahme i (bei gescrollten Aufnahmen die vorige Karte)."""
    while S[i][3] is None:
        i -= 1
    return i


def draw_caption(img, ci, k, alpha_out):
    """Untertitel-Karte ci; k = Einblend-Fortschritt (0 … 1), alpha_out = zusätzliches Ausblenden."""
    chap, title, desc = S[ci][2], S[ci][3], S[ci][4]
    a = int(255 * k * alpha_out)
    if a <= 0:
        return
    dy = int((1 - k) * 24)
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    # Untertitel unter der Aufnahme: Kapitel-Chip + Titel in einer Zeile, Beschreibung darunter
    cx, cy = FX + 4, FY + FH + 30 + dy
    chip_w = d.textlength(chap, font=F_CHIP) + 30
    d.rounded_rectangle((cx, cy + 14, cx + chip_w, cy + 48), 17, fill=PINK + (int(55 * k * alpha_out),),
                        outline=PINK + (int(170 * k * alpha_out),), width=2)
    d.text((cx + 15, cy + 19), chap, font=F_CHIP, fill=PINK + (a,))
    d.text((cx + chip_w + 20, cy + 2), title, font=F_TITLE, fill=(255, 255, 255, a))
    d.text((cx + 2, cy + 72), desc, font=F_DESC, fill=DIM + (a,))
    img.paste(ov, (0, 0), ov)


def draw_progress(img, t):
    d = ImageDraw.Draw(img)
    y = H - 22
    x0, x1 = FX, FX + FW
    d.rounded_rectangle((x0, y, x1, y + 6), 3, fill=(60, 46, 84))
    p = max(0.0, min(1.0, (t - INTRO) / (OUTRO_START - INTRO)))
    if p > 0:
        d.rounded_rectangle((x0, y, x0 + max(6, int((x1 - x0) * p)), y + 6), 3, fill=PINK)
    # Kapitel-Marken
    for st, _ in CHAPTERS[1:]:
        px = x0 + int((x1 - x0) * (st + XF - INTRO) / (OUTRO_START - INTRO))
        d.rectangle((px - 1, y - 3, px + 1, y + 9), fill=(255, 255, 255))


def title_text(d, cx, y, size_font, alpha, sub=None):
    """'Blitzi' im Verlauf pink→rot, 'Essentials' weiß, zentriert."""
    a, b = 'Blitzi ', 'Essentials'
    wa, wb = d.textlength(a, font=size_font), d.textlength(b, font=size_font)
    x = cx - (wa + wb) / 2
    for j, ch in enumerate('Blitzi'):
        f = j / 5
        col = tuple(int(PINK[k] + (RED[k] - PINK[k]) * f) for k in range(3))
        d.text((x, y), ch, font=size_font, fill=col + (alpha,))
        x += d.textlength(ch, font=size_font)
    x += d.textlength(' ', font=size_font)
    d.text((x, y), b, font=size_font, fill=(255, 255, 255, alpha))


def petals(d, t, alpha):
    for i in range(26):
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
    y = 330 + int((1 - k) * 40)
    title_text(d, W / 2, y, F_BIG, a)
    k2 = ease((local - 0.35) / 0.7)
    a2 = int(255 * k2 * fade_out)
    if kind == 'intro':
        lines = [('Alles, was drin ist', F_SUB, (255, 255, 255)), ('Funktionen · Einstellungen · Design', F_SMALL, DIM)]
    else:
        lines = [('Taste M öffnet das Menü', F_SUB, (255, 255, 255)), ('Minecraft 1.21.11 · Fabric', F_SMALL, DIM)]
    yy = y + 190 + int((1 - k2) * 30)
    for txt, f, col in lines:
        tw = d.textlength(txt, font=f)
        d.text((W / 2 - tw / 2, yy), txt, font=f, fill=col + (a2,))
        yy += 64
    # Akzentlinie
    lw = int(260 * k)
    d.rounded_rectangle((W / 2 - lw / 2, y + 160, W / 2 + lw / 2, y + 166), 3, fill=PINK + (a,))
    img.paste(ov, (0, 0), ov)
    return img


def render_frame(fi):
    t = fi / FPS
    if t < INTRO - XF:
        return card_screen(t, 'intro')
    if t >= OUTRO_START:
        img = card_screen(t, 'outro')
        # Ende sanft ausblenden
        k = max(0.0, min(1.0, (DUR - t) / 0.8))
        if k < 1:
            img = Image.blend(Image.new('RGB', (W, H), (0, 0, 0)), img, k)
        return img
    # aktuelle Aufnahme(n)
    i = max(j for j in range(len(S)) if STARTS[j] <= t)
    local = t - STARTS[i]
    img = shot_frame(i, local)
    if i == 0 and local < XF:           # Übergang vom Intro
        img = Image.blend(card_screen(t, 'intro'), img, ease(local / XF))
    elif i > 0 and local < XF:          # Überblendung von der vorigen Aufnahme
        prev = shot_frame(i - 1, local + S[i - 1][1])
        img = Image.blend(prev, img, ease(local / XF))
    # Übergang ins Outro
    end = STARTS[i] + S[i][1]
    out_a = 1.0
    if i == len(S) - 1 and t > end - XF:
        out_a = max(0.0, (end - t) / XF)
    ci = card_for(i)
    fresh = S[i][3] is not None and i > 0
    if fresh and local < 0.22:          # alte Karte kurz ausblenden
        draw_caption(img, card_for(i - 1), 1.0, 1 - local / 0.22)
    k = ease((local - 0.18) / 0.45) if fresh else (ease(local / 0.5) if i == 0 else 1.0)
    draw_caption(img, ci, k, out_a if i == len(S) - 1 else 1.0)
    draw_progress(img, t)
    if i == len(S) - 1 and t > end - XF:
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
            if k % 300 == 0:
                print(k, '/', n, flush=True)
    p.stdin.close()
    p.wait()
    print('ok', out, DUR)
