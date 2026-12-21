# TikTok-Video (1080x1920, 60 fps) aus den echten Spiel-Aufnahmen: Hook, Logo-Drop, 16 Funktionen im Takt, Outro.
# Aufruf: python3 tiktok.py out.mp4 [audio.wav]   |   python3 tiktok.py frames t1 t2 ...
import sys, os, math, subprocess
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from multiprocessing import Pool

HERE = os.path.dirname(os.path.abspath(__file__))
SHOTS = os.path.join(HERE, '..', 'hd')
W, H, FPS = 1080, 1920, 60
BPM = 140
B = 60 / BPM

PINK, RED = (255, 111, 181), (255, 77, 94)
DIM = (206, 194, 232)
FD = '/usr/share/fonts/opentype/inter/'


def font(name, size):
    return ImageFont.truetype(FD + name, size)


F_HOOK = font('InterDisplay-Black.otf', 150)
F_HOOK_BIG = font('InterDisplay-Black.otf', 250)
F_TITLE = font('InterDisplay-Black.otf', 118)
F_DESC = font('Inter-SemiBold.otf', 50)
F_CHIP = font('Inter-ExtraBold.otf', 36)
F_LOGO1 = font('InterDisplay-Black.otf', 210)
F_LOGO2 = font('InterDisplay-Black.otf', 150)
F_SUB = font('Inter-Bold.otf', 48)
F_OUT = font('InterDisplay-Black.otf', 128)

# Zeitplan in Beats
HOOK_END, LOGO_END = 6, 10
PER = 4                                     # Beats pro Funktion
# (Datei, Ausschnitt x0,y0,x1,y1 im 1920x1080-Bild, Kapitel, Titel, Beschreibung)
F = [
    ('01_hub', (280, 20, 1640, 1010), 'HAUPTMENÜ', 'Ein Menü.', 'Taste M · die Suche findet jede Einstellung'),
    ('10_slot_lock_a', (360, 320, 1560, 760), 'PVP', 'Slot Lock', 'Nie wieder aus Versehen droppen'),
    ('12_effects_a', (300, 100, 1620, 600), 'PVP', 'Effekte', 'Mace-, Totem- & Kill-Effekte'),
    ('13_hit_color_a', (60, 100, 1900, 1000), 'PVP', 'Hit Color', 'Deine eigene Trefferfarbe'),
    ('14_hit_sounds_a', (280, 110, 1640, 900), 'PVP', 'Treffer-Sounds', 'Eigene Sounds für Treffer & Kills'),
    ('15_item_display_a', (360, 90, 1440, 700), 'OPTIK', 'Item Glow', 'Items am Boden leuchten in deiner Farbe'),
    ('16_item_size_a', (0, 110, 1920, 1010), 'OPTIK', 'Item-Größe', 'Jedes Item einzeln skalieren'),
    ('17_sky_a', (280, 100, 1640, 900), 'OPTIK', 'Custom Sky', 'Eigene Himmel – sogar im Nether & End'),
    ('18_fullbright_a', (280, 80, 1640, 640), 'OPTIK', 'Fullbright', 'Alles hell mit Taste G'),
    ('19_zoom_a', (280, 80, 1640, 740), 'OPTIK', 'Zoom', 'Weicher Zoom mit Taste C'),
    ('20_hud_a', (0, 0, 1920, 1080), 'HUD', 'HUD-Editor', 'FPS, CPS, Keystrokes – frei platzieren'),
    ('21_companions_a', (60, 70, 1900, 1010), 'BEGLEITER', 'Begleiter', 'Samurai-Begleiter, die dir folgen'),
    ('21_companions_c', (60, 70, 1900, 1010), 'BEGLEITER', 'Begleiter', 'Tiere, Ninjas, Drachen & mehr'),
    ('22_cosmetics_a', (0, 80, 1900, 1000), 'COSMETICS', 'Cosmetics', 'Katana, Schild, Umhang & mehr'),
    ('60_design_t0_a', (0, 90, 1920, 720), 'DESIGN', 'Dein Design', '7 Themes oder deine eigenen Farben'),
    ('50_settings_t2_a', (360, 90, 1560, 640), 'EINSTELLUNGEN', 'Profile', 'Einstellungen als Code mit Freunden teilen'),
]
FEAT_END = LOGO_END + PER * len(F)          # 74
OUT2 = FEAT_END + 4                         # zweiter Outro-Teil
TOTAL_BEATS = FEAT_END + 10
DUR = TOTAL_BEATS * B

VX, VY, VW, VH = 40, 560, 1000, 760         # Bildausschnitt im Hochformat


def ease(x):
    x = max(0.0, min(1.0, x))
    return 1 - (1 - x) ** 3


def ease_io(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


_cache = {}


def img(name):
    if name not in _cache:
        _cache[name] = Image.open(os.path.join(SHOTS, name + '.png')).convert('RGB')
    return _cache[name]


_bg = {}


def bg_for(name):
    """Hintergrund: Aufnahme unscharf, stark abgedunkelt, violett getönt (Hochformat)."""
    if name not in _bg:
        im = img(name)
        s = H / 1080
        w = int(1920 * s)
        b = im.resize((w // 8, H // 8)).filter(ImageFilter.GaussianBlur(6)).resize((w, H), Image.BILINEAR)
        b = b.crop(((w - W) // 2, 0, (w - W) // 2 + W, H))
        b = Image.blend(b, Image.new('RGB', (W, H), (16, 10, 26)), 0.72)
        _bg[name] = b
    return _bg[name]


VMASK = Image.new('L', (VW, VH), 0)
ImageDraw.Draw(VMASK).rounded_rectangle((0, 0, VW - 1, VH - 1), 30, fill=255)


def petals(d, t, alpha=255):
    for i in range(22):
        seed = (i * 0.618034) % 1
        sp = 90 + (i * 37 % 11) * 12
        y = (t * sp + seed * (H + 80)) % (H + 80) - 40
        x = ((i * 0.381966) % 1) * W + math.sin(t * 0.9 + i * 1.7) * 40
        r = 9 + (i % 3) * 4
        ang = t * (0.9 + i % 5 * 0.2) + i
        pts = [(x + math.cos(ang + q) * r * (1.0 if k % 2 == 0 else 0.5), y + math.sin(ang + q) * r * (1.0 if k % 2 == 0 else 0.5))
               for k, q in enumerate((0, math.pi / 2, math.pi, 3 * math.pi / 2))]
        d.polygon(pts, fill=(244, 167, 195, int(alpha * (0.3 + 0.25 * (i % 3) / 2))))


def text_c(d, y, txt, f, fill, cx=W / 2, stroke=0):
    tw = d.textlength(txt, font=f)
    d.text((cx - tw / 2, y), txt, font=f, fill=fill, stroke_width=stroke, stroke_fill=(10, 6, 16, fill[3] if len(fill) > 3 else 255))


def gradient_word(d, x, y, word, f, alpha):
    n = max(1, len(word) - 1)
    for j, ch in enumerate(word):
        k = j / n
        col = tuple(int(PINK[c] + (RED[c] - PINK[c]) * k) for c in range(3))
        d.text((x, y), ch, font=f, fill=col + (alpha,))
        x += d.textlength(ch, font=f)


def slam_scale(local, dur=0.22):
    """Text knallt rein: groß → normal."""
    k = ease(local / dur)
    return 1.35 - 0.35 * k, k


def draw_scaled_text(base, txt, f, fill, cy, local, gradient=False):
    """Text zentriert mit Slam-Animation (eigene Ebene, skaliert)."""
    sc, k = slam_scale(local)
    if k <= 0:
        return
    tmp = Image.new('RGBA', (W * 2, 420), (0, 0, 0, 0))
    d = ImageDraw.Draw(tmp)
    tw = d.textlength(txt, font=f)
    x = W - tw / 2
    bb = f.getbbox(txt)
    ty = 210 - (bb[1] + bb[3]) / 2 - 6       # Text senkrecht mittig in der Ebene -> cy = Textmitte
    if gradient:
        # Schatten
        d.text((x + 6, ty + 6), txt, font=f, fill=(0, 0, 0, int(140 * k)))
        gradient_word(d, x, ty, txt, f, int(255 * k))
    else:
        d.text((x + 6, ty + 6), txt, font=f, fill=(0, 0, 0, int(140 * k)))
        d.text((x, ty), txt, font=f, fill=fill[:3] + (int(255 * k),))
    nw, nh = int(tmp.width * sc), int(tmp.height * sc)
    tmp = tmp.resize((nw, nh), Image.BICUBIC)
    base.paste(tmp, (int(W / 2 - nw / 2), int(cy - nh / 2)), tmp)


def beat_pulse(t):
    """Kleiner Puls auf jedem Beat (0 … 1)."""
    ph = (t / B) % 1.0
    return math.exp(-ph * 7)


def hook(t):
    b = t / B
    im = bg_for('01_hub').copy()
    # Hub im Hintergrund, leicht sichtbar, zoomt langsam
    z = 1.15 + 0.05 * b / HOOK_END
    src = img('01_hub')
    cw, ch = 1080 * 1.8 / z, 1920 * 1.8 / z
    cw, ch = min(cw, 1920), min(ch, 1080)
    sw = 1080 / 1920 * ch
    box = ((1920 - sw) / 2, 0, (1920 + sw) / 2, 1080)
    layer = src.resize((W, H), Image.BICUBIC, box=box)
    im = Image.blend(im, layer, 0.14)
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    petals(d, t)
    im.paste(ov, (0, 0), ov)
    draw_scaled_text(im, 'DIESE MOD', F_HOOK, (255, 255, 255), 700, t)
    draw_scaled_text(im, 'HAT', F_HOOK, (255, 255, 255), 870, t - 2 * B)
    draw_scaled_text(im, 'ALLES.', F_HOOK_BIG, PINK, 1090, t - 4 * B, gradient=True)
    return im


def logo(t, local):
    im = bg_for('01_hub').copy()
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    petals(d, t)
    # Glow-Kreis
    p = beat_pulse(t)
    r = 420 + 30 * p
    glow = Image.new('L', (W, H), 0)
    ImageDraw.Draw(glow).ellipse((W / 2 - r, 820 - r, W / 2 + r, 820 + r), fill=int(70 + 30 * p))
    glow = glow.filter(ImageFilter.GaussianBlur(120))
    im.paste(Image.new('RGB', (W, H), PINK), (0, 0), glow)
    im.paste(ov, (0, 0), ov)
    draw_scaled_text(im, 'Blitzi', F_LOGO1, PINK, 700, local, gradient=True)
    draw_scaled_text(im, 'Essentials', F_LOGO2, (255, 255, 255), 900, local - 0.12)
    k = ease((local - 0.45) / 0.4)
    if k > 0:
        ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)
        text_c(d, 1060 + (1 - k) * 30, 'Minecraft 1.21.11 · Fabric', F_SUB, DIM + (int(255 * k),))
        lw = int(300 * k)
        d.rounded_rectangle((W / 2 - lw / 2, 1030, W / 2 + lw / 2, 1038), 4, fill=PINK + (int(255 * k),))
        im.paste(ov, (0, 0), ov)
    return im


def viewport(name, crop, local, dur):
    """Aufnahme füllt den Ausschnitt und fährt langsam darüber (horizontal oder vertikal)."""
    src = img(name)
    x0, y0, x1, y1 = crop
    cw, ch = x1 - x0, y1 - y0
    s = max(VW / cw, VH / ch) * 1.02
    vw, vh = VW / s, VH / s            # sichtbarer Teil in Quell-Pixeln
    p = ease_io(local / dur)
    sx = x0 + (cw - vw) * p
    sy = y0 + (ch - vh) * p * 0.6
    # leichter Zoom-Punch auf den Beats
    zp = 1 + 0.025 * beat_pulse(local)
    vw2, vh2 = vw / zp, vh / zp
    sx += (vw - vw2) / 2
    sy += (vh - vh2) / 2
    return src.resize((VW, VH), Image.BICUBIC, box=(sx, sy, sx + vw2, sy + vh2))


def feature(t, i, local):
    name, crop, chap, title, desc = F[i]
    dur = PER * B
    im = bg_for(name).copy()
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    petals(d, t, 200)
    im.paste(ov, (0, 0), ov)

    # Bild fährt von rechts rein (Wisch mit Bewegungsunschärfe)
    k_in = ease(local / 0.2)
    dx = int((1 - k_in) * 1100)
    vp = viewport(name, crop, local, dur)
    if dx > 4:
        blur = max(1, int(dx / 30))
        vp = vp.resize((max(1, VW // blur), VH)).resize((VW, VH), Image.BILINEAR)
    # Schatten + Rahmen
    sh = Image.new('L', (W, H), 0)
    ImageDraw.Draw(sh).rounded_rectangle((VX + dx - 6, VY + 16, VX + dx + VW + 6, VY + VH + 26), 36, fill=190)
    sh = sh.filter(ImageFilter.GaussianBlur(26))
    im.paste((0, 0, 0), (0, 0), sh)
    # voriges Bild wischt gleichzeitig nach links raus (kein leerer Moment beim Schnitt)
    if i > 0 and local < 0.2:
        pn, pc = F[i - 1][0], F[i - 1][1]
        pv = viewport(pn, pc, local + dur, dur)
        pdx = int(ease(local / 0.2) * 1100)
        bl = max(1, int(max(pdx, 60) / 30))
        pv = pv.resize((max(1, VW // bl), VH)).resize((VW, VH), Image.BILINEAR)
        im.paste(pv, (VX - pdx, VY), VMASK)
    im.paste(vp, (VX + dx, VY), VMASK)
    d = ImageDraw.Draw(im)
    pul = beat_pulse(local)
    edge = tuple(int(110 + (PINK[c] - 110) * (0.55 + 0.45 * pul)) for c in range(3))
    d.rounded_rectangle((VX + dx, VY, VX + dx + VW - 1, VY + VH - 1), 30, outline=edge, width=4)

    # Kapitel-Chip mit Zähler
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    k = ease(local / 0.25)
    a = int(255 * k)
    label = f'{chap}  ·  {i + 1:02d}/{len(F)}'
    cw_ = d.textlength(label, font=F_CHIP) + 48
    d.rounded_rectangle((W / 2 - cw_ / 2, 220, W / 2 + cw_ / 2, 282), 31, fill=PINK + (int(60 * k),), outline=PINK + (a,), width=3)
    text_c(d, 229, label, F_CHIP, PINK + (a,))
    # Beschreibung unter dem Bild (max. 2 Zeilen)
    kd = ease((local - 0.15) / 0.35)
    if kd > 0:
        words, lines, cur = desc.split(), [], ''
        for wd in words:
            test = (cur + ' ' + wd).strip()
            if d.textlength(test, font=F_DESC) > 960 and cur:
                lines.append(cur)
                cur = wd
            else:
                cur = test
        lines.append(cur)
        y = VY + VH + 50 + (1 - kd) * 30
        for ln in lines[:2]:
            text_c(d, y, ln, F_DESC, (255, 255, 255, int(255 * kd)), stroke=3)
            y += 66
    im.paste(ov, (0, 0), ov)
    # Titel mit Slam
    draw_scaled_text(im, title, F_TITLE, (255, 255, 255), 405, local)
    return im


def outro(t, local):
    b = t / B
    im = bg_for('01_hub').copy()
    ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    petals(d, t)
    im.paste(ov, (0, 0), ov)
    if b < OUT2:
        draw_scaled_text(im, 'Alles in', F_OUT, (255, 255, 255), 700, local)
        draw_scaled_text(im, 'EINER Mod.', F_OUT, PINK, 870, local - B, gradient=True)
    else:
        l2 = t - OUT2 * B
        draw_scaled_text(im, 'Blitzi', F_LOGO1, PINK, 600, l2, gradient=True)
        draw_scaled_text(im, 'Essentials', F_LOGO2, (255, 255, 255), 800, l2 - 0.12)
        k = ease((l2 - 0.5) / 0.4)
        if k > 0:
            ov = Image.new('RGBA', (W, H), (0, 0, 0, 0))
            d = ImageDraw.Draw(ov)
            yy = 1000 + (1 - k) * 30
            text_c(d, yy, 'Welches Feature feierst', F_SUB, (255, 255, 255, int(255 * k)))
            text_c(d, yy + 64, 'du am meisten?', F_SUB, (255, 255, 255, int(255 * k)))
            lab = 'Schreib\u2019s in die Kommentare'
            cw_ = d.textlength(lab, font=F_CHIP) + 56
            d.rounded_rectangle((W / 2 - cw_ / 2, yy + 170, W / 2 + cw_ / 2, yy + 236), 33, fill=PINK + (int(230 * k),))
            text_c(d, yy + 182, lab, F_CHIP, (20, 10, 24, int(255 * k)))
            im.paste(ov, (0, 0), ov)
    return im


FLASH_BEATS = [HOOK_END, FEAT_END, OUT2]


def render_frame(fi):
    t = fi / FPS
    b = t / B
    if b < HOOK_END:
        im = hook(t)
    elif b < LOGO_END:
        im = logo(t, t - HOOK_END * B)
    elif b < FEAT_END:
        i = int((b - LOGO_END) // PER)
        im = feature(t, i, t - (LOGO_END + i * PER) * B)
    else:
        im = outro(t, t - FEAT_END * B)
    # Kamera-Wackler + Weiß-Blitz auf den großen Beats
    for fb in FLASH_BEATS:
        dt_ = t - fb * B
        if 0 <= dt_ < 0.25:
            a = (1 - dt_ / 0.25) ** 2
            im = Image.blend(im, Image.new('RGB', (W, H), (255, 255, 255)), 0.55 * a)
            off = int(math.sin(dt_ * 90) * 18 * a)
            im = im.transform((W, H), Image.AFFINE, (1, 0, off, 0, 1, -off // 2), Image.BILINEAR)
    # Ende ausblenden
    if t > DUR - 0.5:
        im = Image.blend(Image.new('RGB', (W, H)), im, max(0.0, (DUR - t) / 0.5))
    return im


def worker(fi):
    return render_frame(fi).tobytes()


if __name__ == '__main__':
    if sys.argv[1] == 'frames':
        os.makedirs(os.path.join(HERE, 'shots'), exist_ok=True)
        for a in sys.argv[2:]:
            render_frame(int(float(a) * FPS)).save(os.path.join(HERE, 'shots', f't_{a}.png'))
        print('DUR', DUR)
        sys.exit()
    out = sys.argv[1]
    audio = sys.argv[2] if len(sys.argv) > 2 else None
    n = int(DUR * FPS)
    cmd = ['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-']
    if audio:
        cmd += ['-i', audio, '-c:a', 'aac', '-b:a', '256k', '-shortest']
    cmd += ['-c:v', 'libx264', '-preset', 'medium', '-crf', '18', '-pix_fmt', 'yuv420p', '-movflags', '+faststart', out]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    with Pool(4) as pool:
        for k, buf in enumerate(pool.imap(worker, range(n), chunksize=6)):
            p.stdin.write(buf)
            if k % 600 == 0:
                print(k, '/', n, flush=True)
    p.stdin.close()
    p.wait()
    print('ok', out, DUR)
