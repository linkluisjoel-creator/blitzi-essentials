# Nachbau des Hub-Fensters der Mod (selbst gezeichnet)
from PIL import Image, ImageDraw
from gfx import *

HW, HH = 900, 1060
TILES = [('Slot Lock', 'lock', (255, 170, 60)), ('Kits', 'chest', (80, 170, 255)),
         ('Effects', 'star', (255, 85, 150)), ('Hit Color', 'drop', (255, 90, 90)),
         ('Hit Sounds', 'note', (175, 125, 255)), ('Item Display', 'eye', (60, 220, 200)),
         ('Item Size', 'size', (255, 210, 80)), ('Sky', 'sky', (95, 155, 255)),
         ('Fullbright', 'sun', (255, 230, 90)), ('Zoom', 'zoom', (61, 220, 132)),
         ('HUD', 'hud', (140, 200, 255))]

THEMES = {
    'blitzi': dict(name='BLITZI', panel=(16, 22, 26), tile=(27, 35, 41), field=(10, 14, 17), accent=(61, 220, 132),
                   text=(240, 246, 242), sub=(135, 148, 158)),
    'ocean': dict(name='OCEAN', panel=(10, 22, 42), tile=(18, 38, 64), field=(7, 15, 30), accent=(61, 165, 255),
                  text=(235, 244, 255), sub=(125, 150, 185)),
    'sunset': dict(name='SUNSET', panel=(36, 18, 22), tile=(56, 30, 32), field=(24, 11, 14), accent=(255, 138, 61),
                   text=(255, 240, 230), sub=(190, 145, 135)),
    'samurai': dict(name='SAMURAI', panel=(22, 12, 14), tile=(42, 20, 22), field=(14, 8, 9), accent=(229, 56, 59),
                    text=(250, 236, 225), sub=(185, 140, 120)),
    'light': dict(name='LIGHT', panel=(236, 241, 245), tile=(255, 255, 255), field=(220, 228, 234),
                  accent=(25, 175, 100), text=(22, 30, 36), sub=(105, 115, 125)),
}
TILE_POS = []
for i in range(11):
    c, r = i % 4, i // 4
    TILE_POS.append((50 + c * 204, 240 + r * 196))
TW_, TH_ = 188, 180


def icon(img, kind, cx, cy, s, col):
    d = ImageDraw.Draw(img)
    w = max(3, int(s * 0.12))
    if kind == 'lock':
        d.arc((cx - s * 0.3, cy - s * 0.6, cx + s * 0.3, cy), 180, 360, fill=col, width=w)
        d.line([(cx - s * 0.3, cy - s * 0.3), (cx - s * 0.3, cy - s * 0.05)], fill=col, width=w)
        d.line([(cx + s * 0.3, cy - s * 0.3), (cx + s * 0.3, cy - s * 0.05)], fill=col, width=w)
        d.rounded_rectangle((cx - s * 0.45, cy - s * 0.1, cx + s * 0.45, cy + s * 0.5), int(s * 0.1), fill=col)
    elif kind == 'chest':
        d.rounded_rectangle((cx - s * 0.5, cy - s * 0.4, cx + s * 0.5, cy + s * 0.45), int(s * 0.1), outline=col, width=w)
        d.line([(cx - s * 0.5, cy - s * 0.05), (cx + s * 0.5, cy - s * 0.05)], fill=col, width=w)
        d.rectangle((cx - s * 0.1, cy - s * 0.15, cx + s * 0.1, cy + s * 0.1), fill=col)
    elif kind == 'star':
        pts = []
        for i in range(10):
            a = -math.pi / 2 + i * math.pi / 5
            r = s * (0.55 if i % 2 == 0 else 0.24)
            pts.append((cx + math.cos(a) * r, cy + math.sin(a) * r))
        d.polygon(pts, fill=col)
    elif kind == 'drop':
        d.ellipse((cx - s * 0.35, cy - s * 0.05, cx + s * 0.35, cy + s * 0.55), fill=col)
        d.polygon([(cx, cy - s * 0.55), (cx - s * 0.33, cy + s * 0.15), (cx + s * 0.33, cy + s * 0.15)], fill=col)
    elif kind == 'note':
        d.ellipse((cx - s * 0.45, cy + s * 0.15, cx - s * 0.05, cy + s * 0.5), fill=col)
        d.ellipse((cx + s * 0.1, cy + s * 0.05, cx + s * 0.5, cy + s * 0.4), fill=col)
        d.line([(cx - s * 0.08, cy + s * 0.32), (cx - s * 0.08, cy - s * 0.45)], fill=col, width=w)
        d.line([(cx + s * 0.47, cy + s * 0.22), (cx + s * 0.47, cy - s * 0.55)], fill=col, width=w)
        d.line([(cx - s * 0.08, cy - s * 0.45), (cx + s * 0.47, cy - s * 0.55)], fill=col, width=w + 2)
    elif kind == 'eye':
        d.ellipse((cx - s * 0.55, cy - s * 0.3, cx + s * 0.55, cy + s * 0.3), outline=col, width=w)
        d.ellipse((cx - s * 0.18, cy - s * 0.18, cx + s * 0.18, cy + s * 0.18), fill=col)
    elif kind == 'size':
        d.rectangle((cx - s * 0.5, cy - s * 0.05, cx - s * 0.05, cy + s * 0.45), outline=col, width=w)
        d.rectangle((cx - s * 0.2, cy - s * 0.5, cx + s * 0.5, cy + s * 0.2), fill=col)
    elif kind == 'sky':
        d.ellipse((cx - s * 0.5, cy - s * 0.05, cx, cy + s * 0.4), fill=col)
        d.ellipse((cx - s * 0.25, cy - s * 0.35, cx + s * 0.25, cy + s * 0.2), fill=col)
        d.ellipse((cx, cy - s * 0.1, cx + s * 0.5, cy + s * 0.4), fill=col)
    elif kind == 'sun':
        d.ellipse((cx - s * 0.25, cy - s * 0.25, cx + s * 0.25, cy + s * 0.25), fill=col)
        for i in range(8):
            a = i * math.pi / 4
            d.line([(cx + math.cos(a) * s * 0.36, cy + math.sin(a) * s * 0.36),
                    (cx + math.cos(a) * s * 0.55, cy + math.sin(a) * s * 0.55)], fill=col, width=w)
    elif kind == 'zoom':
        d.ellipse((cx - s * 0.45, cy - s * 0.45, cx + s * 0.2, cy + s * 0.2), outline=col, width=w)
        d.line([(cx + s * 0.12, cy + s * 0.12), (cx + s * 0.5, cy + s * 0.5)], fill=col, width=w + 3)
    elif kind == 'hud':
        d.rounded_rectangle((cx - s * 0.55, cy - s * 0.4, cx + s * 0.55, cy + s * 0.4), int(s * 0.1), outline=col, width=w)
        d.rectangle((cx - s * 0.4, cy - s * 0.25, cx - s * 0.05, cy - s * 0.1), fill=col)
        d.rectangle((cx + s * 0.1, cy + s * 0.1, cx + s * 0.4, cy + s * 0.25), fill=col)
    elif kind == 'search':
        d.ellipse((cx - s * 0.4, cy - s * 0.4, cx + s * 0.2, cy + s * 0.2), outline=col, width=w)
        d.line([(cx + s * 0.12, cy + s * 0.12), (cx + s * 0.45, cy + s * 0.45)], fill=col, width=w)


def hub_image(th, st, t=0.0):
    """st: pop[11], on[11], dim[11], search, typing, hl, langs"""
    im = Image.new('RGB', (HW, HH), th['panel'])
    d = ImageDraw.Draw(im)
    acc = th['accent']
    light = th['panel'][0] > 128
    for y in range(0, 200, 4):   # leichter Akzent-Verlauf oben
        f = (1 - y / 200) * 0.12
        d.rectangle((0, y, HW, y + 4), fill=lerpc(th['panel'], acc, f))
    d.rectangle((0, 0, HW, 7), fill=acc)
    bolt_icon(im, 78, 78, 52, acc)
    title = st.get('title', 'Blitzi Essentials')
    text(im, title, 112, 76, 46, th['text'], w='xb', anchor='lm', shadow=False)
    vx = 112 + tw(title, 46, 'xb') + 18
    text(im, 'v1.2', vx, 82, 26, th['sub'], w='sb', anchor='lm', shadow=False)
    # EN/DE und X
    lang = st.get('lang', 'EN')
    rrect(im, (688, 52, 790, 102), 25, fill=th['tile'], outline=dim(acc, 0.9) if not light else acc, width=3)
    text(im, lang, 739, 76, 26, th['text'], w='xb', shadow=False)
    circle(im, 840, 77, 27, fill=th['tile'])
    d.line([(828, 65), (852, 89)], fill=th['sub'], width=5)
    d.line([(852, 65), (828, 89)], fill=th['sub'], width=5)
    # Suche
    typing = st.get('typing', False)
    rrect(im, (50, 132, 850, 208), 22, fill=th['field'], outline=acc if typing else lerpc(th['field'], th['sub'], 0.35), width=3)
    icon(im, 'search', 96, 170, 34, th['sub'])
    s = st.get('search', '')
    if s:
        text(im, s, 130, 170, 32, th['text'], w='sb', anchor='lm', shadow=False)
        if typing and int(t * 4) % 2 == 0:
            cx = 130 + tw(s, 32, 'sb') + 12
            d.rectangle((cx, 150, cx + 3, 190), fill=acc)
    else:
        text(im, st.get('placeholder', 'Search features...'), 130, 170, 30, th['sub'], w='md', anchor='lm', shadow=False)
    # Kacheln
    for i, (name, ic, col) in enumerate(TILES):
        p = st['pop'][i]
        if p <= 0:
            continue
        sc = eback(p)
        if sc <= 0.02:
            continue
        x, y = TILE_POS[i]
        cx, cy = x + TW_ / 2, y + TH_ / 2
        dm = st['dim'][i]
        tw2, th2 = TW_ * sc, TH_ * sc
        tcol = lerpc(th['panel'], th['tile'], dm)
        ccol = lerpc(th['panel'], col, dm)
        rrect(im, (cx - tw2 / 2, cy - th2 / 2, cx + tw2 / 2, cy + th2 / 2), 26 * sc, fill=tcol)
        rrect(im, (cx - tw2 / 2, cy - th2 / 2, cx + tw2 / 2, cy - th2 / 2 + 8 * sc), 4, fill=ccol)
        circle(im, cx, cy - 22 * sc, 46 * sc, fill=lerpc(tcol, ccol, 0.22))
        icon(im, ic, cx, cy - 22 * sc, 48 * sc, ccol)
        text(im, name, cx, cy + 56 * sc, 25 * sc, lerpc(th['panel'], th['text'], dm), w='xb', shadow=False, maxw=170 * sc)
        on = st['on'][i]
        dc = (61, 220, 132) if on else (95, 100, 112)
        circle(im, cx + tw2 / 2 - 24 * sc, cy - th2 / 2 + 26 * sc, 10 * sc, fill=lerpc(th['panel'], dc, dm))
        if st.get('hl') == i:
            pl = 0.5 + 0.5 * math.sin(t * 12)
            rrect(im, (cx - tw2 / 2 - 4, cy - th2 / 2 - 4, cx + tw2 / 2 + 4, cy + th2 / 2 + 4), 30,
                  outline=lerpc(acc, WHITE, pl * 0.5), width=6)
    # Untere Knoepfe
    labels = st.get('buttons', ('Settings', 'Design', 'Companions'))
    bcol = [(139, 147, 176), acc, (255, 130, 175)]
    bp = st.get('bpop', 1.0)
    for i in range(3):
        x0 = 50 + i * 272
        a = eo(bp * 1.0)
        rrect(im, (x0, 846, x0 + 256, 926), 22, fill=lerpc(th['panel'], bcol[i], 0.2 * a))
        rrect(im, (x0, 846, x0 + 256, 926), 22, outline=lerpc(th['panel'], bcol[i], a), width=3)
        text(im, labels[i], x0 + 128, 885, 29, lerpc(th['panel'], th['text'], a), w='xb', shadow=False, maxw=230)
    circle(im, 70, 990, 8, fill=(61, 220, 132))
    text(im, 'License active', 88, 990, 24, th['sub'], w='sb', anchor='lm', shadow=False)
    text(im, 'Press M', 850, 990, 24, th['sub'], w='sb', anchor='rm', shadow=False)
    return im


_mask = {}


def win_mask(w, h, r):
    k = (w, h, r)
    if k not in _mask:
        m = Image.new('L', (w, h))
        ImageDraw.Draw(m).rounded_rectangle((0, 0, w - 1, h - 1), r, fill=255)
        _mask[k] = m
    return _mask[k]


def paste_window(img, win, cx, cy, scale, alpha=1.0, accent=GREEN, border=True):
    if scale <= 0.02 or alpha <= 0.01:
        return
    w, h = max(2, int(win.width * scale)), max(2, int(win.height * scale))
    im = win if (w, h) == win.size else win.resize((w, h), Image.BILINEAR)
    m = amask(win_mask(w, h, max(2, int(36 * scale))), alpha)
    x0, y0 = int(cx - w / 2), int(cy - h / 2)
    # Schatten
    rrect(img, (x0 + 10, y0 + 24, x0 + w + 10, y0 + h + 24), 36 * scale, fill=(0, 0, 0), alpha=0.5 * alpha)
    img.paste(im, (x0, y0), m)
    if border:
        rrect(img, (x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2), 38 * scale, outline=dim(accent, alpha), width=4)
