# Zeichen-Hilfen: Text, Formen, Pixel-Sprites, Blitze, Partikel
import math, random, colorsys
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

W, H = 1080, 1920
WHITE = (255, 255, 255)
GREEN = (61, 220, 132)
LGREEN = (150, 255, 190)
GOLD = (255, 205, 60)
RED = (255, 70, 85)
CYAN = (80, 220, 255)
PURPLE = (170, 110, 255)
SUB = (170, 180, 190)

FD = '/usr/share/fonts/opentype/inter/'
FONTS = {'black': FD + 'InterDisplay-Black.otf', 'xb': FD + 'Inter-ExtraBold.otf',
         'sb': FD + 'Inter-SemiBold.otf', 'bi': FD + 'InterDisplay-BlackItalic.otf',
         'md': FD + 'Inter-Medium.otf'}
_fc = {}


def F(size, w='black'):
    k = (max(6, int(size)), w)
    if k not in _fc:
        _fc[k] = ImageFont.truetype(FONTS[w], k[0])
    return _fc[k]


def clamp(x, a=0.0, b=1.0):
    return a if x < a else b if x > b else x


def prog(t, a, d):
    return clamp((t - a) / d) if d > 0 else (1.0 if t >= a else 0.0)


def eo(p):
    p = clamp(p)
    return 1 - (1 - p) ** 3


def eio(p):
    p = clamp(p)
    return p * p * (3 - 2 * p)


def eback(p, s=1.9):
    p = clamp(p)
    return 1 + (s + 1) * (p - 1) ** 3 + s * (p - 1) ** 2


def lerp(a, b, f):
    return a + (b - a) * f


def lerpc(c1, c2, f):
    return tuple(int(lerp(a, b, f)) for a, b in zip(c1, c2))


def dim(c, a):
    return tuple(int(v * a) for v in c)


def hue(h, s=0.85, v=1.0):
    r, g, b = colorsys.hsv_to_rgb(h % 1.0, s, v)
    return (int(r * 255), int(g * 255), int(b * 255))


def tw(s, size, w='black'):
    bb = F(size, w).getbbox(s)
    return bb[2] - bb[0]


def amask(m, a):
    if a >= 0.999:
        return m
    a = max(0.0, a)
    return m.point(lambda v: int(v * a))


def text(img, s, x, y, size, fill=WHITE, alpha=1.0, w='black', anchor='mm', rot=0.0, sx=1.0,
         shadow=True, maxw=None, sy=1.0):
    if alpha <= 0.01 or size < 6 or not s:
        return
    if maxw:
        wd = tw(s, size, w)
        if wd > maxw:
            size = size * maxw / wd
    f = F(size, w)
    bb = f.getbbox(s)
    pad = int(size * 0.12) + 4
    m = Image.new('L', (bb[2] - bb[0] + 2 * pad, bb[3] - bb[1] + 2 * pad), 0)
    ImageDraw.Draw(m).text((pad - bb[0], pad - bb[1]), s, font=f, fill=255)
    if sx != 1.0 or sy != 1.0:
        nw, nh = max(1, int(m.width * abs(sx))), max(1, int(m.height * sy))
        m = m.resize((nw, nh), Image.BILINEAR)
    if rot:
        m = m.rotate(rot, Image.BICUBIC, expand=True)
    m = amask(m, alpha)
    if anchor == 'mm':
        px, py = int(x - m.width / 2), int(y - m.height / 2)
    elif anchor == 'lm':
        px, py = int(x - pad), int(y - m.height / 2)
    else:  # 'rm'
        px, py = int(x - m.width + pad), int(y - m.height / 2)
    if shadow:
        o = max(2, int(size * 0.05))
        img.paste((0, 0, 0), (px + o, py + o, px + o + m.width, py + o + m.height), amask(m, 0.3))
    img.paste(fill, (px, py, px + m.width, py + m.height), m)


def slam(img, s, x, y, size, t, t0, fill=WHITE, w='black', maxw=980, soft=False, dur=0.17, hard=False):
    """Text-Einblendung. Standard: sauber von unten hochgleiten. hard=True: knallt gross rein (nur Hook/Drops)."""
    if t < t0:
        return
    if hard:
        p = clamp((t - t0) / dur)
        sc = 1 + 0.6 * (1 - eo(p))
        text(img, s, x, y, size * sc, fill, min(1, p * 2), w, maxw=maxw * sc)
    elif soft:
        a = eo((t - t0) / 0.6)
        text(img, s, x, y + 40 * (1 - a), size, fill, a, w, maxw=maxw)
    else:
        p = eo((t - t0) / 0.32)
        text(img, s, x, y + 55 * (1 - p), size * (1.06 - 0.06 * p), fill, min(1, p * 1.6), w, maxw=maxw)


def tracked(img, s, cx, cy, size, track, fill, t, t0, per=0.05, w='sb'):
    f = F(size, w)
    widths = [f.getlength(c) for c in s]
    total = sum(widths) + track * (len(s) - 1)
    x = cx - total / 2
    for i, c in enumerate(s):
        a = eo((t - t0 - i * per) / 0.25)
        if a > 0:
            text(img, c, x + widths[i] / 2, cy + 18 * (1 - a), size, fill, a, w)
        x += widths[i] + track


def rrect(img, box, r, fill=None, outline=None, width=3, alpha=1.0):
    x0, y0, x1, y1 = [int(v) for v in box]
    w, h = x1 - x0, y1 - y0
    if w <= 1 or h <= 1 or alpha <= 0.01:
        return
    r = int(min(r, w / 2, h / 2))
    if alpha >= 0.999:
        ImageDraw.Draw(img).rounded_rectangle((x0, y0, x1, y1), r, fill=fill, outline=outline,
                                              width=width if outline else 0)
        return
    a = int(255 * alpha)
    if fill:
        m = Image.new('L', (w + 1, h + 1))
        ImageDraw.Draw(m).rounded_rectangle((0, 0, w, h), r, fill=a)
        img.paste(fill, (x0, y0, x0 + w + 1, y0 + h + 1), m)
    if outline:
        m = Image.new('L', (w + 1, h + 1))
        ImageDraw.Draw(m).rounded_rectangle((0, 0, w, h), r, outline=a, width=width)
        img.paste(outline, (x0, y0, x0 + w + 1, y0 + h + 1), m)


def circle(img, cx, cy, r, fill=None, outline=None, width=3, alpha=1.0):
    if r <= 0.5 or alpha <= 0.01:
        return
    box = (cx - r, cy - r, cx + r, cy + r)
    if alpha >= 0.999:
        ImageDraw.Draw(img).ellipse(box, fill=fill, outline=outline, width=width)
        return
    x0, y0 = int(cx - r), int(cy - r)
    s = int(2 * r) + 2
    m = Image.new('L', (s, s))
    a = int(255 * alpha)
    ImageDraw.Draw(m).ellipse((0, 0, 2 * r, 2 * r), fill=a if fill else None,
                              outline=a if outline else None, width=width)
    img.paste(fill or outline, (x0, y0, x0 + s, y0 + s), m)


def ring(img, cx, cy, rx, ry, width, col, alpha):
    if alpha <= 0.01 or rx < 2:
        return
    a = alpha
    c = dim(col, a)
    ImageDraw.Draw(img).ellipse((cx - rx, cy - ry, cx + rx, cy + ry), outline=c, width=max(1, int(width)))


# ---------------- Pixel-Sprites ----------------
K = (18, 18, 26)
PAL = {
    'k': K, 'W': (215, 255, 250), 'w': (95, 225, 215), 'g': (70, 70, 85), 'b': (125, 85, 45),
    'B': (165, 155, 215), 'c': (105, 95, 160), 'y': (245, 200, 55), 'Y': (255, 245, 170),
    'l': (80, 190, 70), 't': (40, 170, 150), 'T': (160, 255, 235), 'd': (20, 110, 100),
    'e': (12, 60, 62), 'p': (230, 60, 120), 'P': (255, 175, 205), 'G': (190, 225, 245),
    'C': (155, 105, 55), 's': (175, 180, 192), 'S': (235, 240, 245), 'D': (110, 115, 128),
    'h': (125, 85, 45), 'r': (225, 60, 60), 'R': (255, 160, 160), 'v': (235, 235, 235),
    'L': (61, 220, 132), 'M': (170, 255, 205), 'E': (40, 210, 90),
}


def _pad(rows):
    wd = max(len(r) for r in rows)
    return [r.ljust(wd, '.') for r in rows]


def sym(rows):
    rows = _pad(rows)
    return [r + r[::-1] for r in rows]


SPR = {}
SPR['sword'] = (_pad([
    ".............kk.", "............kWwk", "...........kWwk.", "..........kWwk..",
    ".........kWwk...", "........kWwk....", ".......kWwk.....", "..kk..kWwk......",
    "..kgkkWwk.......", "...kgwwk........", "....kgk.........", "...kbkgk........",
    "..kbk.kk........", ".kbk............", "kkk.............", "................"]), PAL)
SPR['elytra'] = (sym([
    "...kkkkk", "..kBBBBk", ".kBBcBBk", "kBBcBBBk", "kBcBBBk.", "kBcBBBk.", "kBcBBk..",
    "kBcBBk..", "kBBcBk..", "kBBBk...", ".kBBk...", ".kBk....", "..k....."]), PAL)
SPR['apple'] = (sym([
    "......kb", "...kkkkl", "..kyyyyy", ".kyYyyyy", ".kyYyyyy", "kyYyyyyy", "kyyyyyyy",
    "kyyyyyyy", ".kyyyyyy", ".kyyyyyy", "..kyyyyk", "...kkkk."]), dict(PAL, l=(80, 190, 70)))
SPR['orb'] = (sym([
    "....kkkk", "..kkttTT", ".kttTTtt", ".ktTtttt", "kttttddd", "ktttdddd", "kttdddee",
    "kttdddee", "ktttdddd", "kttttddd", ".ktttttt", ".kkttttt", "..kkkttt", "....kkkk"]), PAL)
SPR['potion'] = (sym([
    "......kk", "......kC", "......kk", ".....kGG", "....kkGG", "..kkpppp", ".kpPpppp",
    ".kpPpppp", "kppppppp", "kppppppp", "kppppppp", ".kpppppp", "..kkpppp", "....kkkk"]), PAL)
SPR['totem'] = (sym([
    "....kkkk", "...kyyyy", "...kyEyy", "...kyyyy", "...kyyYy", ".kkkkyyy", "kyyyykyy",
    "kyyyyyyy", ".kkkkyyy", "...kyyyy", "...kyyyy", "...kyYyy", "...kkyyy", "....kyyy",
    "....kkkk"]), PAL)
SPR['mace'] = (sym([
    "..k....k", "...kkkkk", "..ksssSs", "kksssss", "..ksssDs", "..kssDDD", "...kkkkk",
    ".......k", "......kh", "......kh", "......kh", "......kh", "......kh", "......kk"]), PAL)
SPR['rocket'] = (sym([
    ".......k", "......kr", ".....krr", ".....krR", ".....krr", ".....kvv", ".....kvv",
    ".....krr", ".....krr", ".....kvv", ".....kkk", "......kh", "......kh", "......kh"]), PAL)
SPR['lock'] = (sym([
    "...kkk", "..kSSS", ".kSk..", ".kSk..", ".kSk..", "kkkkkk", "kLLLLL", "kLMLLL",
    "kLLLkk", "kLLLkk", "kLLLLL", "kLLLLL", "kkkkkk"]), PAL)
SPR['shield'] = (sym([
    "kkkkkkkk", "kbbbbbbb", "kbsssbbb", "kbsssbbb", "kbbbbbbb", "kbbbbbbb", ".kbbbbbb",
    ".kbbbbbb", "..kbbbbb", "...kbbbb", "....kkkk"]), PAL)
SPR['pick'] = (_pad([
    "...kkkkkkkk.....", "..kwWWWWWWwk....", ".kwwkkkkkkwwk...", ".kwk..kbk..kwk..",
    ".kk...kbk...kk..", "......kbk.......", "......kbk.......", "......kbk.......",
    "......kbk.......", "......kbk.......", "......kbk.......", "......kkk......."]), PAL)

HELMET = [".y......", "..y.....", "...y....", "....yyyy", "...rrrrr", "..rRrrrr",
          ".rrrrrrr", "dddddddd"]
PETPAL = dict(PAL, y=(250, 205, 60), r=(195, 40, 48), R=(245, 95, 95), d=(55, 18, 24),
              o=(240, 135, 45), w=(245, 245, 240), f=(95, 185, 75), F=(175, 235, 125),
              q=(235, 120, 170), Q=(255, 185, 215), j=(200, 70, 140), u=(75, 45, 120),
              U=(150, 100, 210), m=(240, 90, 255), x=(110, 70, 170), A=(240, 85, 40),
              O=(255, 165, 45), Z=(255, 235, 100), k=(15, 15, 20))
PETS = {
    'fox': ["oooooooo", "ookkoooo", "ookkoooo", "oooooooo", "wwwooooo", ".wwwwwkk", "..wwwwww",
            "...wwwww", "..oooooo", "..oooowo", "...kk..."],
    'panda': ["wwwwwwww", "wkkkwwww", "wkwkwwww", "wkkkwwww", "wwwwwwww", "wwwwwwkk", ".wwwwwww",
              "..wwwwww", "..kkkkkk", "..kkwwww", "...kk..."],
    'axolotl': ["jqqqqqqq", "jqkkqqqq", "jqkkqqqq", "jqqqqqqq", "qqqqqqqq", ".qqqqkkk", "..qqqqqq",
                "...qqqqq", "..qQQQQQ", "..qqqqqq", "...qq..."],
    'frog': ["ffffffff", "fwkfffff", "fkkfffff", "ffffffff", "ffffffff", "fkkkkkkk", ".fffffff",
             "..ffffff", "..FFFFFF", "..ffffff", "..ff...."],
    'dragon': ["uuuuuuuu", "ummuuuuu", "ummuuuuu", "uuuuuuuu", "UUUuuuuu", "..uuuuuu", "x.uuuuuu",
               "xxuuuuuu", "xxxUUUUU", "...uuuuu", "...uu..."],
    'dragon2': ["uuuuuuuu", "ummuuuuu", "ummuuuuu", "uuuuuuuu", "UUUuuuuu", "xxuuuuuu", "xxxuuuuu",
                "..uuuuuu", "..uUUUUU", "...uuuuu", "...uu..."],
    'phoenix': ["AAAAAAAA", "AkkAAAAA", "AkkAAAAA", "AAAAAOOO", "AAAAAAZZ", "OOAAAAAA", ".OOAAAAA",
                "OZOAAAAA", "ZOOAAAAA", "..OOOOOO", "...ZZ..."],
}
for n, face in PETS.items():
    SPR['pet_' + n] = (sym(HELMET + face), PETPAL)

PLAYER = ["..hhhh..", "..hhhh..", "..hhhh..", "..hhhh..", "aatttTaa", "aattttaa", "aattttaa",
          "aattttaa", "aattttaa", "aattttaa", "..llll..", "..llll..", "..llll..", "..llll..",
          "..llll..", "..l..l.."]
SPR['player'] = (PLAYER, dict(PAL, h=(235, 195, 155), a=(235, 195, 155), t=(40, 160, 100),
                              T=(90, 220, 150), l=(70, 70, 95)))
SPR['dummy'] = (PLAYER, dict(PAL, h=(200, 170, 120), a=(170, 140, 95), t=(150, 120, 80),
                             T=(190, 160, 110), l=(120, 95, 60)))


def _block():
    rnd = random.Random(3)
    rows = []
    for y in range(16):
        r = ''
        for x in range(16):
            if y < 4 or (y < 6 and rnd.random() < 0.5):
                r += rnd.choice('lE')
            else:
                r += rnd.choice('bbC')
        rows.append(r)
    return rows


SPR['block'] = (_block(), dict(PAL, l=(85, 180, 60), E=(65, 150, 45), b=(125, 85, 50), C=(100, 68, 40)))
ITEMS = ['sword', 'elytra', 'apple', 'orb', 'potion', 'block', 'totem', 'mace', 'rocket', 'shield', 'pick']

_base = {}
_scaled = {}


def spr_base(name):
    if name not in _base:
        rows, pal = SPR[name]
        rows = _pad(rows)
        im = Image.new('RGBA', (len(rows[0]), len(rows)), (0, 0, 0, 0))
        px = im.load()
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c != '.' and c in pal:
                    px[x, y] = pal[c] + (255,)
        # 1-Pixel-Umriss: macht die Pixel-Grafik klar und sauber
        a = im.getchannel('A')
        big = Image.new('L', (im.width + 2, im.height + 2))
        big.paste(a, (1, 1))
        ring = big.filter(ImageFilter.MaxFilter(3))
        out = Image.new('RGBA', big.size, (12, 14, 18, 0))
        out.putalpha(ring)
        out.alpha_composite(Image.new('RGBA', big.size, (0, 0, 0, 0)))
        out.paste(im, (1, 1), im)
        _base[name] = out
    return _base[name]


def spr(name, scale, ghost=False):
    k = (name, int(scale * 100), ghost)
    if k not in _scaled:
        b = spr_base(name)
        im = b.resize((max(1, int(b.width * scale)), max(1, int(b.height * scale))), Image.NEAREST)
        if ghost:
            g = im.convert('LA').convert('RGBA')
            a = im.getchannel('A').point(lambda v: int(v * 0.3))
            g.putalpha(a)
            im = g
        _scaled[k] = im
    return _scaled[k]


def paste_spr(img, name, cx, cy, scale, alpha=1.0, rot=0.0, sx=1.0, sy=1.0, ghost=False, tint=None):
    if alpha <= 0.01 or scale <= 0.05:
        return
    s = spr(name, scale, ghost)
    if sx != 1.0 or sy != 1.0:
        s = s.resize((max(1, int(s.width * abs(sx))), max(1, int(s.height * sy))), Image.NEAREST)
    if tint is not None:
        col, f = tint
        rgb = Image.new('RGB', s.size, col)
        base = s.convert('RGB')
        base = Image.blend(base, rgb, f)
        base.putalpha(s.getchannel('A'))
        s = base
    if rot:
        s = s.rotate(rot, Image.NEAREST, expand=True)
    if alpha < 0.999:
        s = s.copy()
        s.putalpha(amask(s.getchannel('A'), alpha))
    img.paste(s, (int(cx - s.width / 2), int(cy - s.height / 2)), s)


_outl = {}


def glow_outline(img, name, cx, cy, scale, col, size=13, alpha=1.0):
    k = (name, int(scale * 100), size)
    if k not in _outl:
        a = spr(name, scale).getchannel('A')
        p = size + 2
        big = Image.new('L', (a.width + 2 * p, a.height + 2 * p))
        big.paste(a, (p, p))
        _outl[k] = big.filter(ImageFilter.MaxFilter(size | 1))
    m = amask(_outl[k], alpha)
    img.paste(col, (int(cx - m.width / 2), int(cy - m.height / 2),
                    int(cx - m.width / 2) + m.width, int(cy - m.height / 2) + m.height), m)


# ---------------- Pixel-Schrift (5x7) ----------------
PF = {
    'B': ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    'L': ["10000", "10000", "10000", "10000", "10000", "10000", "11111"],
    'I': ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    'T': ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    'Z': ["11111", "00001", "00010", "00100", "01000", "10000", "11111"],
    'E': ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    'S': ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    'N': ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    'A': ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    ' ': ["00000"] * 7,
}
_pix = {}


def pix_cells(s):
    if s not in _pix:
        cells = []
        x = 0
        for ch in s:
            g = PF[ch]
            for yy, row in enumerate(g):
                for xx, c in enumerate(row):
                    if c == '1':
                        cells.append((x + xx, yy))
            x += 6
        rnd = random.Random(hash(s) & 0xffff)
        extra = [(rnd.uniform(-1, 1), rnd.uniform(-1, 1), rnd.random()) for _ in cells]
        _pix[s] = (cells, x - 1, extra)
    return _pix[s]


def pixtext(img, s, cx, cy, px, col, t=10.0, t0=0.0, dur=0.55, spread=900, hi=None, alpha=1.0):
    """Pixel-Logo; Pixel fliegen ab t0 von verstreuten Positionen ein."""
    cells, wcols, extra = pix_cells(s)
    d = ImageDraw.Draw(img)
    x0 = cx - wcols * px / 2
    y0 = cy - 7 * px / 2
    hi = hi or lerpc(col, WHITE, 0.55)
    lo = dim(col, 0.6)
    g = max(1, px // 7)
    for (gx, gy), (ex, ey, er) in zip(cells, extra):
        p = eo((t - t0 - er * dur * 0.45) / (dur * 0.55))
        if p <= 0:
            continue
        tx, ty = x0 + gx * px, y0 + gy * px
        x = lerp(tx + ex * spread, tx, p)
        y = lerp(ty + ey * spread, ty, p)
        a = alpha * min(1, p * 2)
        q = px - 1
        d.rectangle((x, y, x + q, y + q), fill=dim(col, a))
        d.rectangle((x, y, x + q, y + g), fill=dim(hi, a))
        d.rectangle((x, y + q - g, x + q, y + q), fill=dim(lo, a))


# ---------------- Blitze ----------------
def bolt_pts(x0, y0, x1, y1, seed, segs=14, jag=70):
    rnd = random.Random(seed)
    pts = [(x0, y0)]
    for i in range(1, segs):
        f = i / segs
        pts.append((x0 + (x1 - x0) * f + rnd.uniform(-jag, jag), y0 + (y1 - y0) * f + rnd.uniform(-jag, jag) * 0.3))
    pts.append((x1, y1))
    return pts


def bolt(img, x0, y0, x1, y1, seed, width=10, col=(190, 255, 220), alpha=1.0, branches=3, jag=70, upto=1.0):
    if alpha <= 0.02:
        return
    d = ImageDraw.Draw(img)
    pts = bolt_pts(x0, y0, x1, y1, seed, jag=jag)
    n = max(2, int(len(pts) * upto))
    pts = pts[:n]
    d.line(pts, fill=dim(col, alpha), width=int(width), joint='curve')
    d.line(pts, fill=dim(WHITE, alpha), width=max(2, int(width / 2.5)), joint='curve')
    rnd = random.Random(seed + 99)
    for _ in range(branches):
        i = rnd.randrange(1, max(2, n - 1))
        bx, by = pts[i]
        ex = bx + rnd.uniform(-220, 220)
        ey = by + rnd.uniform(60, 260)
        bp = bolt_pts(bx, by, ex, ey, seed + i, segs=6, jag=30)
        d.line(bp, fill=dim(col, alpha * 0.7), width=max(2, int(width / 2.5)), joint='curve')


def bolt_icon(img, cx, cy, s, col, alpha=1.0, outline=None):
    P = [(0.62, 0.0), (0.12, 0.58), (0.46, 0.58), (0.34, 1.0), (0.88, 0.38), (0.54, 0.38), (0.72, 0.0)]
    pts = [(cx + (x - 0.5) * s, cy + (y - 0.5) * s) for x, y in P]
    d = ImageDraw.Draw(img)
    d.polygon(pts, fill=dim(col, alpha), outline=outline)


# ---------------- Partikel ----------------
class Burst:
    def __init__(self, n, seed, speed=(300, 1100), size=(8, 22), life=(0.6, 1.4), colors=(GREEN, WHITE),
                 grav=900, angle=(0, 2 * math.pi), up=0.0):
        r = np.random.default_rng(seed)
        a = r.uniform(angle[0], angle[1], n)
        sp = r.uniform(speed[0], speed[1], n)
        self.vx = np.cos(a) * sp
        self.vy = np.sin(a) * sp - up
        self.sz = r.uniform(size[0], size[1], n)
        self.life = r.uniform(life[0], life[1], n)
        self.col = [colors[i % len(colors)] for i in r.integers(0, len(colors), n)]
        self.grav = grav

    def draw(self, img, x, y, dt):
        if dt < 0:
            return
        d = ImageDraw.Draw(img)
        for i in range(len(self.vx)):
            l = dt / self.life[i]
            if l >= 1:
                continue
            drag = (1 - math.exp(-dt * 2.2)) / 2.2
            px = x + self.vx[i] * drag
            py = y + self.vy[i] * drag + 0.5 * self.grav * dt * dt
            s = self.sz[i] * (1 - l * 0.6)
            c = dim(self.col[i], 1 - l ** 2)
            d.rectangle((px - s / 2, py - s / 2, px + s / 2, py + s / 2), fill=c)


def cursor(img, x, y, sc=1.4, press=0.0):
    P = [(0, 0), (0, 44), (11, 34), (19, 52), (27, 48), (19, 31), (33, 31)]
    s = sc * (1 - 0.15 * press)
    pts = [(x + px * s, y + py * s) for px, py in P]
    d = ImageDraw.Draw(img)
    d.polygon(pts, fill=WHITE, outline=(10, 10, 10))
    d.line(pts + [pts[0]], fill=(10, 10, 10), width=3)


def keycap(img, cx, cy, s, label, press=0.0, col=GREEN, alpha=1.0):
    off = int(s * 0.08 * press)
    rrect(img, (cx - s / 2, cy - s / 2 + s * 0.1, cx + s / 2, cy + s / 2 + s * 0.1), s * 0.18, fill=dim(col, 0.35 * alpha))
    rrect(img, (cx - s / 2, cy - s / 2 + off, cx + s / 2, cy + s / 2 + off), s * 0.18, fill=dim((34, 42, 48), alpha),
          outline=dim(col, alpha), width=max(3, int(s * 0.04)))
    text(img, label, cx, cy + off - s * 0.02, s * 0.5, dim(WHITE, alpha), 1.0, 'black', shadow=False)


def chip(img, s, cx, cy, size, col, alpha=1.0, fill_a=0.22, txt=WHITE):
    if alpha <= 0.01:
        return
    wd = tw(s, size, 'xb') + size * 1.4
    h = size * 1.7
    rrect(img, (cx - wd / 2, cy - h / 2, cx + wd / 2, cy + h / 2), h / 2, fill=dim(col, fill_a * alpha + 0.02))
    rrect(img, (cx - wd / 2, cy - h / 2, cx + wd / 2, cy + h / 2), h / 2, outline=dim(col, alpha * 0.8), width=3)
    text(img, s, cx, cy - size * 0.04, size, dim(txt, alpha), 1.0, 'xb', shadow=False)


def check(img, cx, cy, s, col, width=8):
    d = ImageDraw.Draw(img)
    d.line([(cx - s * 0.5, cy), (cx - s * 0.15, cy + s * 0.35), (cx + s * 0.5, cy - s * 0.35)], fill=col,
           width=width, joint='curve')
