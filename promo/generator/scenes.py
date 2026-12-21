# Alle Szenen des Promo-Videos. Jede Szene: f(img, lt) mit lt = lokale Zeit in Sekunden.
from gfx import *
from hub import *
from tl import B, T

TOPY = 230      # erste Ueberschriftzeile
TOPY2 = 360     # zweite Zeile


def bt(lt):
    return lt / B


# ======================= 1. Blitzi presents =======================
def s_presents(img, lt):
    b = bt(lt)
    # entfernte Blitze am Anfang
    for i, (bb, x) in enumerate(((0.2, 220), (0.55, 860))):
        dt = lt - T(bb)
        if 0 <= dt < 0.18 and int(dt * 60) % 3 != 2:
            bolt(img, x, -20, x + 60, 520, 100 + i, width=5, alpha=0.45, branches=1, jag=40)
    # Haupteinschlag
    dt = lt - T(1)
    if 0 <= dt < 0.32:
        a = 1 - dt / 0.32
        bolt(img, 540, -60, 540, 820, 7 + int(dt * 30) // 2, width=18, alpha=a, branches=4)
    if lt >= T(1):
        Burst(50, 11, speed=(200, 900), size=(8, 18), grav=600).draw(img, 540, 820, lt - T(1))
    pixtext(img, 'BLITZI', 540, 840, 26, GREEN, lt, T(1), dur=0.6, spread=700)
    # Linien
    p = eo((lt - T(2)) / 0.5)
    if p > 0:
        d = ImageDraw.Draw(img)
        d.rectangle((540 - 430 * p, 1000, 540 + 430 * p, 1005), fill=GREEN)
    tracked(img, 'P R E S E N T S', 540, 1090, 64, 10, WHITE, lt, T(2.5), per=0.04, w='xb')
    # Funken rund ums Logo
    rnd = random.Random(int(lt * 30))
    if lt > T(1.5):
        d = ImageDraw.Draw(img)
        for _ in range(6):
            x = rnd.uniform(100, 980)
            y = rnd.uniform(700, 960)
            s = rnd.uniform(4, 9)
            d.rectangle((x, y, x + s, y + s), fill=rnd.choice((GREEN, WHITE)))


# ======================= 2. Hook =======================
def s_hook(img, lt):
    b = bt(lt)
    jit = clamp((b - 4) / 2) * 3
    rnd = random.Random(int(lt * 60))
    jx = lambda: rnd.uniform(-jit, jit)
    # gekreuzte Schwerter hinter PVP
    if b >= 4:
        p = eo((b - 4) / 0.6)
        paste_spr(img, 'sword', 540 - 260 * p + jx(), 1230, 20, 0.55 * p)
        paste_spr(img, 'sword', 540 + 260 * p + jx(), 1230, 20, 0.55 * p, sx=-1)
    slam(img, 'THIS', 540 + jx(), 430 + jx(), 175, lt, T(0), hard=True)
    slam(img, 'MOD', 540 + jx(), 610 + jx(), 175, lt, T(1), hard=True)
    slam(img, 'CHANGES', 540 + jx(), 795 + jx(), 165, lt, T(2), fill=WHITE, hard=True)
    slam(img, 'MINECRAFT', 540 + jx(), 985 + jx(), 150, lt, T(3), hard=True)
    slam(img, 'PVP', 540 + jx(), 1235 + jx(), 330, lt, T(4), fill=GREEN, w='bi', hard=True)
    if b >= 4:
        Burst(40, 21, speed=(400, 1200), grav=1400).draw(img, 540, 1235, lt - T(4))


# ======================= 3. Logo =======================
def logo_group(img, lt, cy, t_in, sc=1.0, rays=True):
    """Emblem mit Blitz + Pixel-Schrift. t_in = Einschlagzeit (lokal)."""
    dt = lt - t_in
    if dt < 0:
        return
    pulse = 1 + 0.035 * math.exp(-((lt / B) % 1) * 6) if dt > 0.4 else 1
    if rays:
        d = ImageDraw.Draw(img)
        ang = lt * 0.5
        for i in range(12):
            a0 = ang + i * math.pi / 6
            pts = [(540, cy), (540 + math.cos(a0) * 1200, cy + math.sin(a0) * 1200),
                   (540 + math.cos(a0 + 0.12) * 1200, cy + math.sin(a0 + 0.12) * 1200)]
            d.polygon(pts, fill=(14, 40, 26))
    e = eback(dt / 0.45) * sc * pulse
    if e > 0.02:
        circle(img, 540, cy, 150 * e, fill=(12, 30, 20))
        circle(img, 540, cy, 150 * e, outline=GREEN, width=max(3, int(10 * e)))
        bolt_icon(img, 540, cy, 210 * e, WHITE)
    pixtext(img, 'BLITZI', 540, cy + 330 * sc, int(22 * sc), GREEN, lt, t_in + 0.05, dur=0.45, spread=600)
    pixtext(img, 'ESSENTIALS', 540, cy + 470 * sc, int(12 * sc), WHITE, lt, t_in + 0.15, dur=0.45, spread=600)


def s_logo(img, lt):
    dt = lt
    for k, rr in ((0.0, 1.0), (0.12, 0.8)):
        q = lt - k
        if 0 <= q < 1.0:
            ring(img, 540, 640, 60 + 1400 * eo(q / 1.0), 60 + 1400 * eo(q / 1.0), 26 * (1 - q), GREEN, (1 - q) * rr)
    logo_group(img, lt, 640, 0.0)
    if lt < 0.3:
        bolt(img, 540, -80, 540, 640, 31 + int(lt * 30) // 2, width=22, alpha=1 - lt / 0.3, branches=5)
    Burst(80, 33, speed=(400, 1500), size=(10, 26), grav=1200).draw(img, 540, 640, lt)
    for bb, x, sd in ((4, 120, 41), (8, 960, 42)):
        q = lt - T(bb)
        if 0 <= q < 0.25:
            bolt(img, x, -40, 540 + (x - 540) * 0.25, 600, sd + int(q * 30) // 2, width=10, alpha=1 - q / 0.25, branches=2)
    slam(img, 'The all-in-one PvP mod', 540, 1300, 60, lt, T(2), fill=(220, 230, 225), w='xb', soft=True)
    slam(img, 'CLIENT-SIDE  \u2022  FABRIC 1.21.11', 540, 1390, 38, lt, T(3), fill=GREEN, w='xb', soft=True)


# ======================= 4. Menue =======================
def hub_state(n=11):
    return dict(pop=[1.0] * 11, on=[True, True, False, True, False, True, False, True, True, False, True],
                dim=[1.0] * 11, search='', typing=False, hl=None)


def s_menu(img, lt):
    b = bt(lt)
    slam(img, 'One clean menu.', 540, 205, 104, lt, T(0))
    if b >= 6:
        slam(img, 'Press', 470, 330, 96, lt, T(6), fill=GREEN)
        p = eback((b - 6) / 0.5)
        keycap(img, 680, 335, 110 * p, 'M', press=1.0 if 6.4 < b < 6.7 else 0.0)
    # Taste M in der Mitte
    if b < 2.4:
        a = 1 - clamp((b - 2) / 0.4)
        p = eback(b / 0.6)
        keycap(img, 540, 900, 260 * p * (1 + 0.4 * (1 - a)), 'M', press=1.0 if 1 <= b < 1.4 else 0.0, alpha=a)
    if b < 2:
        return
    st = hub_state()
    for i in range(11):
        st['pop'][i] = clamp((lt - T(2.6) - i * T(0.16)) / 0.22)
    st['bpop'] = clamp((b - 4.2) / 0.6)
    if b < 7: st['on'][0] = False
    if b < 8: st['on'][4] = False
    if b >= 9.3:
        st['typing'] = b < 12.5
        n = sum(1 for x in (9.5, 10, 10.5, 11) if b >= x)
        st['search'] = 'zoom'[:n]
        f = clamp((b - 9.5) / 1.5)
        for i in range(11):
            st['dim'][i] = 1.0 if i == 9 else lerp(1.0, 0.18, f)
        if b >= 11.5:
            st['hl'] = 9
    win = hub_image(THEMES['blitzi'], st, lt)
    sc = 0.2 + 0.8 * eback((b - 2) / 0.6)
    zoom = 1 + 0.06 * eio((b - 12) / 2)
    paste_window(img, win, 540, 955, sc * zoom)
    # Cursor
    path = [(2, (980, 1500)), (6.6, (900, 1500)), (7, None), (8, None), (9.2, (520, 560)), (14, (520, 560))]
    tgt = {7: TILE_POS[0], 8: TILE_POS[4]}
    if b >= 6.2:
        def tile_dot(i):
            x, y = TILE_POS[i]
            return (540 - 450 + x + TW_ - 24, 955 - 530 + y + 26)
        keys = [(6.2, (1000, 1450)), (7.0, tile_dot(0)), (7.6, tile_dot(0)), (8.0, tile_dot(4)), (8.6, tile_dot(4)),
                (9.2, (540 - 450 + 400, 955 - 530 + 170)), (14, (540 - 450 + 420, 955 - 530 + 175))]
        for (b0, p0), (b1, p1) in zip(keys, keys[1:]):
            if b0 <= b < b1:
                f = eio((b - b0) / min(0.5, b1 - b0))
                x, y = lerp(p0[0], p1[0], f), lerp(p0[1], p1[1], f)
                break
        else:
            x, y = keys[-1][1]
        for cb in (7, 8, 9.3):
            q = lt - T(cb)
            if 0 <= q < 0.35:
                ring(img, x, y, 20 + 70 * eo(q / 0.35), 20 + 70 * eo(q / 0.35), 6, WHITE, 1 - q / 0.35)
        press = 1.0 if any(0 <= b - cb < 0.2 for cb in (7, 8, 9.3)) else 0.0
        cursor(img, x, y, 1.5, press)


# ======================= 5. Design =======================
SEQ = ['blitzi', 'ocean', 'sunset', 'samurai', 'light']


def design_theme(b):
    i = 0
    for k, sb in enumerate((2, 4, 6, 8)):
        if b >= sb:
            i = k + 1
    return i


def s_design(img, lt):
    b = bt(lt)
    i = design_theme(b)
    th = THEMES[SEQ[i]]
    acc = th['accent']
    slam(img, 'Your style.', 540, 205, 110, lt, T(0))
    slam(img, 'Your colors.', 540, 335, 110, lt, T(1), fill=acc)
    st = hub_state()
    st['search'] = ''
    win = hub_image(th, st, lt)
    sb = (2, 4, 6, 8)[i - 1] if i > 0 else -10
    q = b - sb
    if 0 <= q < 0.6 and i > 0:
        old = hub_image(THEMES[SEQ[i - 1]], st, lt)
        r = eo(q / 0.6) * 1500
        m = Image.new('L', old.size)
        ImageDraw.Draw(m).ellipse((450 - r, 530 - r, 450 + r, 530 + r), fill=255)
        old.paste(win, (0, 0), m)
        win = old
    sc = 0.8 * (1 + 0.03 * math.exp(-max(0, q) * 6))
    paste_window(img, win, 540, 950, sc, accent=acc)
    # Theme-Chip + Farbpunkte
    chip(img, th['name'], 540, 1440, 42, acc)
    for k, n in enumerate(SEQ):
        c = THEMES[n]['accent']
        x = 540 + (k - 2) * 80
        r = 22 if k == i else 14
        circle(img, x, 1530 - 40, r, fill=c)
        if k == i:
            circle(img, x, 1490, r + 8, outline=WHITE, width=3)


def design_bg(lt):
    return THEMES[SEQ[design_theme(bt(lt))]]['accent']


# ======================= 6. Slot Lock =======================
HB_ITEMS = ['sword', 'apple', 'orb', 'potion', 'elytra', 'block', 'totem', 'mace', 'rocket']
HB_LOCK = {4: 3, 0: 7, 6: 7.5, 7: 8}     # Slot -> Beat, wann gesperrt


def hotbar(img, cx, y, slot, lt, locks, wiggle=None):
    b = bt(lt)
    x0 = cx - (9 * slot + 8 * 8) / 2
    for i, it in enumerate(HB_ITEMS):
        x = x0 + i * (slot + 8)
        lb = locks.get(i)
        locked = lb is not None and b >= lb
        rrect(img, (x, y, x + slot, y + slot), 14, fill=(30, 36, 44))
        col = (70, 80, 92)
        wd = 4
        if locked:
            f = clamp((b - lb) / 0.3)
            col = lerpc(WHITE, GREEN, f)
            wd = 6
        rrect(img, (x, y, x + slot, y + slot), 14, outline=col, width=wd)
        dy = 0
        if wiggle and i == wiggle[0]:
            q = b - wiggle[1]
            if 0 <= q < 1.0:
                dy = -40 * math.sin(min(1, q / 0.35) * math.pi) + 6 * math.sin(q * 60) * (1 - q)
        paste_spr(img, it, x + slot / 2, y + slot / 2 + dy, slot / 16 * 0.78)
        if locked:
            p = eback((b - lb) / 0.35)
            ly = y + slot - 18 - 120 * (1 - clamp((b - lb) / 0.2))
            paste_spr(img, 'lock', x + slot - 18, ly, 3.2 * p)


def s_slot(img, lt):
    b = bt(lt)
    slam(img, 'Never drop your', 540, 205, 96, lt, T(0))
    slam(img, 'Elytra again', 540, 340, 130, lt, T(1), fill=GREEN)
    if b >= 1.5:
        p = eback((b - 1.5) / 0.5)
        bob = math.sin(lt * 3) * 14
        dx = 0
        q = b - 5
        if 0 <= q < 1:
            dx = 18 * math.sin(q * 40) * (1 - q)
        if b >= 3:
            glow_outline(img, 'elytra', 540 + dx, 760 + bob, 22 * p, (20, 90, 50), 25)
        paste_spr(img, 'elytra', 540 + dx, 760 + bob, 22 * p)
        if b >= 3:
            e = eback((b - 3) / 0.4)
            paste_spr(img, 'lock', 720, 920 + bob, 9 * e)
    if b >= 1.5:
        p = eo((b - 1.5) / 0.6)
        hotbar(img, 540, 1180 + 300 * (1 - p), 104, lt, HB_LOCK, wiggle=(4, 5))
    # Q-Taste + Blockiert
    if 4.6 <= b < 7:
        a = clamp((b - 4.6) / 0.2) * clamp((7 - b) / 0.3)
        keycap(img, 900, 1030, 110, 'Q', press=1.0 if 5 <= b < 5.3 else 0, col=RED, alpha=a)
    if 5.1 <= b < 7:
        a = clamp((7 - b) / 0.3)
        p = eback((b - 5.1) / 0.3)
        chip(img, 'DROP BLOCKED', 540, 1030, 46 * p, RED, alpha=a)
    if b >= 9:
        p = eback((b - 9) / 0.4)
        chip(img, 'SLOT LOCK  ON', 540, 1420, 50 * p, GREEN)


# ======================= 7. Kits =======================
_rk = random.Random(5)
KIT_ORDER = list(range(36))
_rk.shuffle(KIT_ORDER)
KIT_ITEMS = [ITEMS[(i * 7 + 3) % len(ITEMS)] for i in range(36)]
WRONG = {11: 'potion', 26: 'block'}


def s_kits(img, lt):
    b = bt(lt)
    slam(img, 'Save your', 540, 205, 104, lt, T(0))
    slam(img, 'perfect kit', 540, 340, 140, lt, T(1), fill=GREEN)
    p = eo(b / 0.6)
    slot, gap = 98, 7
    gw = 9 * slot + 8 * gap
    x0 = 540 - gw / 2
    y0 = 660 + 80 * (1 - p)
    rrect(img, (x0 - 26, y0 - 26, x0 + gw + 26, y0 + 4 * slot + 3 * gap + 18 + 26), 30, fill=(20, 26, 32), alpha=p)
    filled = 0
    for k in range(36):
        tk = 2 + k * (8 / 36)
        i = KIT_ORDER[k]
        r, c = i // 9, i % 9
        x = x0 + c * (slot + gap)
        y = y0 + r * (slot + gap) + (18 if r == 3 else 0)
        q = b - tk
        wrong = k in WRONG and 0 <= q < 0.5
        col = (62, 72, 84)
        wd = 3
        if q >= 0:
            filled += 1
            f = clamp(q / 0.5)
            col = RED if wrong else lerpc(GREEN, (62, 110, 84), f)
            wd = 6 if (wrong or f < 1) else 4
        sh = 0
        if b >= 10:
            w = math.sin((b - 10) * 4 - (r + c) * 0.5)
            if w > 0.8:
                col = lerpc(col, WHITE, (w - 0.8) * 5)
        rrect(img, (x, y, x + slot, y + slot), 12, fill=(32, 38, 46), alpha=p)
        rrect(img, (x, y, x + slot, y + slot), 12, outline=dim(col, p), width=wd)
        if q < 0:
            paste_spr(img, KIT_ITEMS[i], x + slot / 2, y + slot / 2, 4.6, ghost=True, alpha=p)
        else:
            it = WRONG[k] if wrong else KIT_ITEMS[i]
            if wrong:
                sh = 8 * math.sin(q * 70) * (1 - q / 0.5)
            s = 4.6 * (1 + 0.35 * (1 - eo(q / 0.15)))
            paste_spr(img, it, x + slot / 2 + sh, y + slot / 2, s)
    n = min(36, filled)
    done = b >= 10
    sc = 1 + 0.25 * math.exp(-max(0, b - 10) * 5) if done else 1
    if b >= 1.5:
        text(img, f'{n}/36', 540, 1270, 120 * sc, GREEN if done else WHITE, eo((b - 1.5) / 0.4))
    if b >= 10:
        p2 = eback((b - 10.3) / 0.4)
        chip(img, 'KIT SAVED', 540, 1420, 50 * p2, GREEN)


# ======================= 8. Effekte =======================
GROUND_Y = 1250


def ground(img, y=GROUND_Y, alpha=1.0, shake=0.0):
    d = ImageDraw.Draw(img)
    s = 54
    rnd = random.Random(9)
    for i in range(-1, 22):
        x = i * s
        c1 = dim(lerpc((80, 170, 60), (60, 140, 45), rnd.random()), alpha)
        d.rectangle((x, y, x + s - 2, y + 18), fill=c1)
        for j in range(3):
            c2 = dim(lerpc((110, 75, 45), (85, 58, 35), rnd.random()), alpha * (1 - j * 0.28))
            d.rectangle((x, y + 18 + j * s, x + s - 2, y + 18 + (j + 1) * s - 2), fill=c2)


CRACKS = []
_rc = random.Random(17)
for k in range(7):
    a = -math.pi * _rc.uniform(0.05, 0.95)
    pts = [(540, GROUND_Y)]
    x, y = 540.0, float(GROUND_Y)
    for j in range(7):
        x += math.cos(a) * 60 + _rc.uniform(-20, 20)
        y += abs(math.sin(a)) * 8 + _rc.uniform(-6, 10)
        pts.append((x, y))
    CRACKS.append(pts)


def fx_label(img, s, lt, t0, col=WHITE):
    if lt >= t0:
        p = eback((lt - t0) / 0.35)
        chip(img, s, 540, 500, 44 * p, GREEN, txt=col)


def s_effects(img, lt):
    b = bt(lt)
    slam(img, 'Kill & Totem', 540, 205, 112, lt, T(0))
    slam(img, 'Effects', 540, 345, 150, lt, T(0.5), fill=GREEN)
    if b < 6:
        fx_label(img, 'Mace Shockwave', lt, T(0.3))
        ground(img)
        paste_spr(img, 'dummy', 540, GROUND_Y - 210, 26, alpha=1.0 if b < 1 else max(0, 1 - (b - 1) * 2))
        if b < 1:
            f = eio(b / 1.0)
            paste_spr(img, 'mace', 540 + 40 * (1 - f), lerp(560, GROUND_Y - 260, f ** 2), 20, rot=lerp(60, 0, f))
        else:
            q = lt - T(1)
            paste_spr(img, 'mace', 540, GROUND_Y - 160, 20)
            d = ImageDraw.Draw(img)
            for pts in CRACKS:
                n = int(clamp(q / 0.3) * len(pts))
                if n >= 2:
                    d.line(pts[:n], fill=(20, 20, 20), width=10)
                    d.line(pts[:n], fill=GREEN, width=4)
                    d.line([(2 * 540 - x, y) for x, y in pts[:n]], fill=(20, 20, 20), width=10)
                    d.line([(2 * 540 - x, y) for x, y in pts[:n]], fill=GREEN, width=4)
            for k in range(3):
                qq = q - k * 0.12
                if 0 <= qq < 0.9:
                    r = 80 + 900 * eo(qq / 0.9)
                    ring(img, 540, GROUND_Y, r, r * 0.22, 22 * (1 - qq / 0.9), WHITE if k == 0 else GREEN, 1 - qq / 0.9)
            Burst(50, 51, speed=(500, 1300), size=(14, 34), angle=(-math.pi * 0.95, -math.pi * 0.05),
                  colors=((110, 75, 45), (80, 170, 60), (85, 58, 35)), grav=2600).draw(img, 540, GROUND_Y - 10, q)
            Burst(30, 52, speed=(200, 700), size=(6, 14), angle=(-math.pi, 0), colors=(WHITE, GREEN), grav=300).draw(img, 540, GROUND_Y - 40, q)
    elif b < 12:
        lb = b - 6
        q = lt - T(7)
        fx_label(img, 'Totem Pop', lt, T(6.1))
        if q < 0:
            f = eo(lb / 1.0)
            paste_spr(img, 'totem', 540, lerp(1250, 900, f), 22, sx=math.cos(lb * 7))
        else:
            for k, col in ((0, GOLD), (0.1, GREEN)):
                qq = q - k
                if 0 <= qq < 0.8:
                    r = 100 + 800 * eo(qq / 0.8)
                    ring(img, 540, 900, r, r, 30 * (1 - qq / 0.8), col, 1 - qq / 0.8)
            Burst(140, 61, speed=(500, 1600), size=(10, 26), colors=(GOLD, (255, 235, 120), GREEN, (120, 255, 160)),
                  grav=1100, up=500, life=(0.8, 1.8)).draw(img, 540, 900, q)
            if q < 0.6:
                paste_spr(img, 'totem', 540, 900 - q * 300, 22 * (1 + q), alpha=1 - q / 0.6)
    elif b < 18:
        lb = b - 12
        fx_label(img, 'Soul Swirl', lt, T(12.1))
        d = ImageDraw.Draw(img)
        for k in range(90):
            ph = k * 0.618 * 2 * math.pi
            life = (lt * 0.55 + k / 90.0) % 1.0
            y = 1350 - life * 800
            ang = ph + lt * 5 + life * 6
            rad = 230 * (1 - life * 0.7)
            x = 540 + math.cos(ang) * rad
            depth = (math.sin(ang) + 1) / 2
            s = 10 + 14 * depth
            col = lerpc((40, 90, 160), CYAN, depth)
            a = math.sin(life * math.pi) * clamp(lb / 0.6)
            d.rectangle((x - s / 2, y - s / 2, x + s / 2, y + s / 2), fill=dim(col, a))
        a = clamp(lb / 0.6)
        paste_spr(img, 'player', 540, 1050, 22, alpha=a, tint=(CYAN, 0.6))
    elif b < 24:
        lb = b - 18
        fx_label(img, '67', lt, T(18.1), col=GOLD)
        f = eo(lb / 2.0)
        y = lerp(1500, 900, f)
        ang = (1 - f) ** 2 * 4 * math.pi
        sx = math.cos(ang)
        if abs(sx) < 0.08:
            sx = 0.08
        col = GOLD if sx > 0 else (200, 150, 40)
        pulse = 1 + 0.06 * math.exp(-((b) % 1) * 6) if lb > 2 else 1
        text(img, '67', 540, y, 520 * pulse, col, sx=abs(sx), w='black')
        if lb >= 2:
            q = lt - T(20)
            Burst(120, 71, speed=(500, 1500), size=(12, 26), colors=(GOLD, GREEN, WHITE, (255, 90, 160), CYAN),
                  grav=1500, up=400, life=(1.0, 2.0)).draw(img, 540, 900, q)
            if q < 0.7:
                ring(img, 540, 900, 200 + 900 * eo(q / 0.7), 200 + 900 * eo(q / 0.7), 24 * (1 - q / 0.7), GOLD, 1 - q / 0.7)
    else:
        lb = b - 24
        if lb < 3:
            fx_label(img, 'Firework', lt, T(24.1))
            if lb < 1:
                f = eio(lb)
                y = lerp(1450, 760, f)
                paste_spr(img, 'rocket', 540, y, 8)
                Burst(20, 80 + int(lt * 20), speed=(30, 120), size=(5, 10), colors=(GOLD, WHITE), grav=200,
                      angle=(math.pi * 0.4, math.pi * 0.6), life=(0.2, 0.4)).draw(img, 540, y + 60, 0.1)
            else:
                q = lt - T(25)
                Burst(160, 91, speed=(300, 1200), size=(8, 18), colors=(GREEN, WHITE, GOLD, (120, 255, 170)),
                      grav=500, life=(1.0, 2.0)).draw(img, 540, 760, q)
                if q < 0.5:
                    circle(img, 540, 760, 60 + 200 * q, fill=dim(WHITE, 1 - q / 0.5))
        else:
            fx_label(img, 'Pixel Decay', lt, T(27.1))
            q = lt - T(27.5)
            rows = SPR['player'][0]
            pal = SPR['player'][1]
            px = 26
            x0 = 540 - 4 * px
            y0 = 1080 - 8 * px
            d = ImageDraw.Draw(img)
            rnd = random.Random(3)
            for yy, row in enumerate(rows):
                for xx, ch in enumerate(row):
                    if ch == '.':
                        continue
                    td = yy * 0.09 + rnd.random() * 0.4
                    vx, vy = rnd.uniform(-1, 1) * 250 + 120, -rnd.uniform(150, 450)
                    k = q - td
                    col = pal[ch]
                    x, y = x0 + xx * px, y0 + yy * px
                    s = px - 2
                    if k > 0:
                        x += vx * k
                        y += vy * k
                        s *= max(0, 1 - k / 1.2)
                        col = lerpc(col, GREEN, clamp(k * 3))
                    if s > 1:
                        d.rectangle((x, y, x + s, y + s), fill=col)


# ======================= 9. Begleiter =======================
PET_ORDER = [('frog', 210, 900), ('axolotl', 540, 900), ('dragon', 870, 900),
             ('panda', 210, 1210), ('fox', 470, 1210), ('phoenix', 870, 1210)]
PET_SC = 13


def s_pets(img, lt):
    b = bt(lt)
    slam(img, 'Mini Samurai', 540, 215, 112, lt, T(0), soft=True)
    slam(img, 'Companions', 540, 345, 140, lt, T(0.6), fill=GREEN, soft=True)
    slam(img, 'They follow you everywhere.', 540, 480, 50, lt, T(3), fill=(215, 225, 220), w='xb', soft=True)
    # Kirschblueten
    d = ImageDraw.Draw(img)
    for k in range(36):
        sp = 120 + (k * 37) % 90
        y = (k * 211 + lt * sp) % 1700 - 100
        x = (k * 139) % 1080 + math.sin(lt * 1.5 + k) * 40
        s = 9 + k % 4 * 3
        d.rectangle((x, y, x + s, y + s * 0.8), fill=lerpc((255, 170, 200), (255, 220, 235), (k % 5) / 5))
    zoom_y = 0
    for i, (name, x, y) in enumerate(PET_ORDER):
        land = 1 + i * 1.3
        start = land - 1.2
        if b < start:
            continue
        side = -1 if x < 540 or (x == 540 and i % 2 == 0) else 1
        sx0 = x + side * 700
        if b < land:
            f = (b - start) / 1.2
            px = lerp(sx0, x, f)
            hop = abs(math.sin(f * math.pi * 2)) * 140
            py = y - hop
            sy, sxx = 1.05, 0.96
        else:
            q = b - land
            px = x
            ph = (q % 2) / 2
            hop = abs(math.sin(ph * math.pi)) * 26
            py = y - hop
            sq = math.exp(-q * 8)
            sy, sxx = 1 - 0.18 * sq, 1 + 0.18 * sq
        nm = name
        if name == 'dragon' and b >= 12 and int(lt * 14) % 2 == 0:
            nm = 'dragon2'
            py -= 10
        rrect(img, (px - 80, y + 100, px + 80, y + 116), 8, fill=(8, 10, 12), alpha=0.6)
        paste_spr(img, 'pet_' + nm, px, py, PET_SC, sx=sxx * (-1 if side > 0 else 1), sy=sy)
        if name == 'phoenix' and b >= 13:
            Burst(12, 300 + int(lt * 12), speed=(60, 200), size=(6, 12), colors=((255, 165, 45), (255, 235, 100), (240, 85, 40)),
                  grav=-300, angle=(-math.pi * 0.8, -math.pi * 0.2), life=(0.3, 0.6)).draw(img, px, py - 60, 0.2)
        if name == 'fox' and b >= 10:
            q = b - 10
            f = eo(q / 0.6)
            ang = math.radians(-20 - 35 * eo((q - 0.6) / 0.5))
            hx, hy = px + 95, py + 50
            L = 330 * f
            d = ImageDraw.Draw(img)
            ex, ey = hx + math.cos(ang) * L, hy + math.sin(ang) * L
            d.line([(hx - 40 * math.cos(ang), hy - 40 * math.sin(ang)), (hx, hy)], fill=(60, 30, 30), width=18)
            d.rectangle((hx - 6, hy - 22, hx + 6, hy + 22), fill=GOLD)
            if L > 2:
                d.line([(hx, hy), (ex, ey)], fill=(200, 215, 225), width=18)
                d.line([(hx, hy - 5), (ex, ey - 5)], fill=WHITE, width=6)
            gp = clamp((q - 0.5) / 0.5)
            if 0 < gp < 1:
                gx, gy = lerp(hx, ex, gp), lerp(hy, ey, gp)
                circle(img, gx, gy, 18, fill=WHITE)
            if 0.45 < q < 1.2:
                a = 1 - (q - 0.45) / 0.75
                s = 70 * a + 20
                d.polygon([(ex, ey - s), (ex + 10, ey - 10), (ex + s, ey), (ex + 10, ey + 10), (ex, ey + s),
                           (ex - 10, ey + 10), (ex - s, ey), (ex - 10, ey - 10)], fill=dim(WHITE, a))
    ground(img, 1345)


def pets_zoom(lt):
    b = bt(lt)
    return 1 + 0.07 * eio((b - 16) / 4)


# ======================= 10. Optik =======================
def make_land():
    gw, gh = 32, 30
    a = np.zeros((gh, gw, 3), np.uint8)
    for y in range(gh):
        a[y, :] = lerpc((90, 160, 240), (170, 215, 255), min(1, y / 16))
    hts = [int(17 + 2.5 * math.sin(x * 0.35) + 1.5 * math.sin(x * 0.9 + 1)) for x in range(gw)]
    rnd = random.Random(4)
    for x in range(gw):
        for y in range(hts[x], gh):
            if y == hts[x]:
                c = (85, 180, 60)
            elif y < hts[x] + 4:
                c = (125, 85, 50) if rnd.random() > 0.15 else (100, 68, 40)
            else:
                c = (120, 120, 125) if rnd.random() > 0.2 else (95, 95, 100)
            a[y, x] = c
    for x, y in ((7, 3), (8, 3), (9, 3), (8, 2), (22, 5), (23, 5), (24, 5), (25, 5), (23, 4), (24, 4)):
        a[y, x] = (245, 248, 252)
    tx = 5
    for y in range(hts[tx] - 4, hts[tx]):
        a[y, tx] = (110, 75, 40)
    for y in range(hts[tx] - 7, hts[tx] - 3):
        for x in range(tx - 2, tx + 3):
            a[y, x] = (50, 140, 45) if rnd.random() > 0.2 else (40, 115, 35)
    ex = 21
    a[hts[ex] - 2, ex] = (230, 60, 60)
    a[hts[ex] - 1, ex] = (60, 60, 140)
    return Image.fromarray(a).resize((960, 900), Image.NEAREST), hts, (ex * 30 + 15, (hts[ex] - 1.5) * 30)


LAND, HTS, ENEMY = make_land()


def make_cave():
    gw, gh = 32, 30
    rnd = random.Random(8)
    a = np.zeros((gh, gw, 3), np.uint8)
    for y in range(gh):
        for x in range(gw):
            dx, dy = (x - 16) / 13, (y - 15) / 8 + 0.25 * math.sin(x * 0.5)
            if dx * dx + dy * dy < 1:
                a[y, x] = (70, 62, 66) if (x + y) % 3 else (58, 52, 56)
            else:
                v = rnd.choice((110, 118, 126, 100))
                a[y, x] = (v, v, v + 4)
                r = rnd.random()
                if r < 0.025: a[y, x] = (40, 230, 230)
                elif r < 0.045: a[y, x] = (240, 200, 60)
                elif r < 0.07: a[y, x] = (210, 170, 140)
    for x in range(10, 22):
        a[25, x] = (255, 120, 20) if x % 2 else (255, 170, 40)
    return Image.fromarray(a).resize((960, 900), Image.NEAREST)


CAVE = make_cave()
RX0, RY0, RW, RH = 60, 470, 960, 900


def region(img, im, alpha=1.0):
    m = win_mask(RW, RH, 34)
    img.paste(im, (RX0, RY0), amask(m, alpha))
    rrect(img, (RX0 - 3, RY0 - 3, RX0 + RW + 3, RY0 + RH + 3), 36, outline=GREEN, width=5, alpha=alpha)


def sky_image(lt, mode_f):
    """mode_f: 0=Tag, 1=Aurora, 2=Weltraum"""
    yy = np.linspace(0, 1, RH)[:, None]
    day = np.stack([lerp(90, 170, yy), lerp(160, 215, yy), lerp(240, 255, yy)], -1) * np.ones((1, RW, 1))
    xs = np.linspace(0, 1, RW)[None, :]
    aur = np.stack([lerp(8, 20, yy), lerp(14, 30, yy), lerp(40, 70, yy)], -1) * np.ones((1, RW, 1))
    for k, (c, off) in enumerate((((60, 255, 150), 0.0), ((80, 200, 255), 1.7), ((170, 110, 255), 3.1))):
        wave = 0.28 + 0.08 * k + 0.06 * np.sin(xs * 9 + lt * 2 + off) + 0.03 * np.sin(xs * 23 - lt * 3)
        band = np.exp(-((yy - wave) / 0.05) ** 2) * (0.6 + 0.4 * np.sin(xs * 30 + lt * 4 + off))
        aur += band[..., None] * np.array(c)[None, None, :] * 0.8
    space = np.stack([lerp(2, 10, yy), lerp(2, 6, yy), lerp(8, 24, yy)], -1) * np.ones((1, RW, 1))
    if mode_f <= 1:
        arr = day * (1 - mode_f) + aur * mode_f
    else:
        f = mode_f - 1
        arr = aur * (1 - f) + space * f
    arr = np.clip(arr, 0, 255).astype(np.uint8)
    im = Image.fromarray(arr)
    d = ImageDraw.Draw(im)
    if mode_f > 1:
        f = mode_f - 1
        rnd = random.Random(5)
        for _ in range(120):
            x, y = rnd.uniform(0, RW), rnd.uniform(0, RH * 0.7)
            tw_ = 0.5 + 0.5 * math.sin(lt * 6 + x)
            s = rnd.choice((3, 4, 6))
            d.rectangle((x, y, x + s, y + s), fill=dim(WHITE, f * tw_))
        circle(im, 720, 230, 110 * f, fill=(150, 90, 210))
        circle(im, 690, 200, 40 * f, fill=(185, 130, 235))
        ring(im, 720, 230, 190 * f, 45 * f, 10, (230, 200, 255), f)
    else:
        circle(im, 760, 180, 70, fill=(255, 240, 150), alpha=1 - min(1, mode_f))
    land = LAND.crop((0, 0, RW, RH))
    la = np.asarray(land)
    sky_mask = Image.fromarray(((la[..., 2] < 200) | (la[..., 0] > 200)).astype(np.uint8) * 255)
    k = 1 - 0.65 * min(1, mode_f)
    dark = land.point(lambda v: int(v * k))
    im.paste(dark, (0, 0), sky_mask)
    return im


def s_optik(img, lt):
    b = bt(lt)
    if b < 4:
        p = clamp(b / 0.2)
        sc = 1 + 0.7 * (1 - eo(p))
        text(img, 'VISUALS', 540, 850, 230 * sc, GREEN, min(1, p * 2), 'bi', maxw=1000 * sc)
        slam(img, '8 features. Zero lag.', 540, 1050, 64, lt, T(1), fill=WHITE, w='xb')
        Burst(70, 101, speed=(500, 1500), grav=900).draw(img, 540, 850, lt)
        q = lt
        if q < 0.8:
            ring(img, 540, 850, 200 + 1100 * eo(q / 0.8), 200 + 1100 * eo(q / 0.8), 30 * (1 - q / 0.8), GREEN, 1 - q / 0.8)
        return
    k = int((b - 4) // 5)
    k = min(7, k)
    sb = 4 + k * 5
    q = lt - T(sb)
    qb = b - sb
    names = ['Item Glow', 'Item Size', 'Zoom', 'Custom Sky', 'Fullbright', 'HUD Editor', 'Hit Color', 'Hit Sounds']
    slam(img, names[k], 540, 260, 140, lt, T(sb), fill=WHITE)
    text(img, f'{k + 1}/8', 540, 385, 40, GREEN, clamp(qb / 0.3), 'xb')
    if k == 0:
        h = lt * 0.9
        for j, (it, x, s) in enumerate((('totem', 230, 13), ('sword', 540, 26), ('apple', 850, 13))):
            yb = 930 + math.sin(lt * 3 + j) * 20
            glow_outline(img, it, x, yb, s, hue(h + j * 0.33), 21 if s > 20 else 13)
            paste_spr(img, it, x, yb, s * (1 + 0.04 * math.exp(-(b % 1) * 6)))
        chip(img, 'RAINBOW', 540, 1400, 44, hue(h))
    elif k == 1:
        f = eio(qb / 2.2) if qb < 2.6 else 1 - 0.5 * eio((qb - 2.6) / 1.2)
        s = lerp(8, 34, f)
        paste_spr(img, 'sword', 540, 860, s)
        x0, x1 = 200, 880
        y = 1330
        rrect(img, (x0, y - 8, x1, y + 8), 8, fill=(50, 58, 66))
        kx = lerp(x0, x1, f)
        rrect(img, (x0, y - 8, kx, y + 8), 8, fill=GREEN)
        circle(img, kx, y, 28, fill=WHITE)
        text(img, f'{int(lerp(50, 300, f))}%', 540, 1230, 80, GREEN, 1.0)
    elif k == 2:
        f = eio((qb - 1) / 0.5)
        z = lerp(1, 3.0, f)
        ex, ey = ENEMY
        cx = lerp(RW / 2, ex, f)
        cy = lerp(RH / 2, ey, f)
        w, h = RW / z, RH / z
        cx = clamp(cx, w / 2, RW - w / 2)
        cy = clamp(cy, h / 2, RH - h / 2)
        crop = LAND.crop((int(cx - w / 2), int(cy - h / 2), int(cx + w / 2), int(cy + h / 2))).resize((RW, RH), Image.NEAREST)
        if f > 0:
            m = Image.new('L', (RW, RH), int(200 * f))
            ImageDraw.Draw(m).ellipse((RW / 2 - 470, RH / 2 - 470, RW / 2 + 470, RH / 2 + 470), fill=0)
            crop.paste((0, 0, 0), (0, 0, RW, RH), m.filter(ImageFilter.GaussianBlur(30)))
        region(img, crop)
        d = ImageDraw.Draw(img)
        cxs, cys = RX0 + RW / 2, RY0 + RH / 2
        d.line([(cxs - 30, cys), (cxs + 30, cys)], fill=WHITE, width=4)
        d.line([(cxs, cys - 30), (cxs, cys + 30)], fill=WHITE, width=4)
        chip(img, f'{z:.1f}x', 900, 540, 40, GREEN)
    elif k == 3:
        mode = 0 if qb < 0.8 else (eio((qb - 0.8) / 0.8) if qb < 2.5 else 1 + eio((qb - 2.5) / 0.8))
        region(img, sky_image(lt, mode))
        labels = ['DAY', 'AURORA', 'SPACE']
        idx = 0 if mode < 0.5 else (1 if mode < 1.5 else 2)
        chip(img, labels[idx], 540, 1440, 44, [hue(0.58), GREEN, PURPLE][idx])
    elif k == 4:
        on = qb >= 2
        f = eo((qb - 2) / 0.25) if on else 0
        lvl = lerp(0.12, 1.0, f)
        cave = CAVE.point(lambda v: int(v * lvl))
        if not on:
            m = Image.new('L', (RW, RH), 0)
            ImageDraw.Draw(m).ellipse((330, 430, 630, 730), fill=255)
            m = m.filter(ImageFilter.GaussianBlur(60))
            bright = CAVE.point(lambda v: int(v * 0.55))
            cave.paste(bright, (0, 0), m)
        region(img, cave)
        # Schalter
        x, y = 880, 560
        rrect(img, (x - 70, y - 36, x + 70, y + 36), 36, fill=lerpc((60, 66, 74), GREEN, f))
        circle(img, lerp(x - 34, x + 34, f), y, 28, fill=WHITE)
        text(img, 'ON' if on else 'OFF', 720, 560, 44, GREEN if on else (200, 205, 210), w='xb', anchor='rm')
    elif k == 5:
        bgim = LAND.point(lambda v: int(v * 0.55))
        region(img, bgim)
        els = [('240 FPS', (RX0 + 40, RY0 + 50), 'lm', (-400, 0)), ('12 | 9 CPS', (RX0 + 40, RY0 + 115), 'lm', (-400, 0)),
               ('X 128  Y 64  Z -32', (RX0 + 40, RY0 + 180), 'lm', (-500, 0)),
               ('Speed II  1:24', (RX0 + RW - 40, RY0 + 50), 'rm', (500, 0)),
               ('Strength  0:45', (RX0 + RW - 40, RY0 + 115), 'rm', (500, 0))]
        for j, (s, (x, y), anc, (ox, oy)) in enumerate(els):
            p = eback((qb - 0.5 - j * 0.4) / 0.5)
            if p <= 0:
                continue
            xx = x + ox * (1 - p)
            dragging = j == 0 and qb >= 3.3
            if dragging:
                g = eio((qb - 3.3) / 1.0)
                xx += 300 * g
                y = y + 560 * g
            wd = tw(s, 44, 'xb')
            bx0 = xx - 14 if anc == 'lm' else xx - wd - 14
            rrect(img, (bx0, y - 34, bx0 + wd + 28, y + 34), 14, fill=(10, 14, 18), alpha=0.75)
            if dragging:
                rrect(img, (bx0 - 6, y - 40, bx0 + wd + 34, y + 40), 16, outline=GREEN, width=4)
            text(img, s, xx, y, 44, GREEN if j == 0 else WHITE, w='xb', anchor=anc, shadow=False)
            if dragging:
                cursor(img, bx0 + wd / 2, y + 10, 1.4)
        # Ruestungs-Haltbarkeit
        p = eback((qb - 2.5) / 0.5)
        if p > 0:
            for j, it in enumerate(('shield', 'sword', 'elytra')):
                x = RX0 + RW - 80 + 300 * (1 - p)
                y = RY0 + 260 + j * 100
                paste_spr(img, it, x, y, 4.6)
                rrect(img, (x - 230, y - 10, x - 60, y + 10), 8, fill=(40, 46, 52))
                rrect(img, (x - 230, y - 10, x - 230 + 170 * (0.9 - j * 0.25), y + 10), 8, fill=GREEN)
        d = ImageDraw.Draw(img)
        cxs, cys = RX0 + RW / 2, RY0 + RH / 2
        d.line([(cxs - 24, cys), (cxs + 24, cys)], fill=WHITE, width=4)
        d.line([(cxs, cys - 24), (cxs, cys + 24)], fill=WHITE, width=4)
    elif k == 6:
        cols = [RED, GREEN, PURPLE, GOLD, CYAN]
        hits = [0.5, 1.5, 2.5, 3.5, 4.5]
        cur = -1
        for j, hb in enumerate(hits):
            if qb >= hb:
                cur = j
        tint = None
        kx = 0
        if cur >= 0:
            qq = (qb - hits[cur]) * B
            f = math.exp(-qq * 5)
            tint = (cols[cur], 0.75 * f + 0.15)
            kx = 60 * math.sin(min(1, qq / 0.25) * math.pi) * (1 if cur % 2 == 0 else -1)
            if qq < 0.5:
                Burst(14, 700 + cur, speed=(300, 700), size=(10, 18), colors=(WHITE, cols[cur]), grav=900,
                      angle=(-math.pi, 0)).draw(img, 540, 760, qq)
        paste_spr(img, 'dummy', 540 + kx, 930, 30, tint=tint)
        for j, c in enumerate(cols):
            x = 540 + (j - 2) * 120
            r = 34 if j == cur else 24
            circle(img, x, 1430, r, fill=c)
            if j == cur:
                circle(img, x, 1430, r + 9, outline=WHITE, width=4)
    else:
        hits = [(0.5, 'CRIT', RED), (1.5, 'BELL', GOLD), (2.5, 'POP', CYAN), (3.5, 'CRIT', RED),
                (4.0, 'BELL', GOLD), (4.5, 'POP', CYAN)]
        cur = None
        for hb, nm, c in hits:
            if qb >= hb:
                cur = (hb, nm, c)
        cx, cy = 540, 860
        d = ImageDraw.Draw(img)
        d.rectangle((cx - 110, cy - 55, cx - 40, cy + 55), fill=WHITE)
        d.polygon([(cx - 40, cy - 55), (cx + 50, cy - 130), (cx + 50, cy + 130), (cx - 40, cy + 55)], fill=WHITE)
        for hb, nm, c in hits:
            qq = (qb - hb) * B
            if 0 <= qq < 0.7:
                for r0 in (0, 0.12, 0.24):
                    q2 = qq - r0
                    if q2 < 0:
                        continue
                    r = 120 + 520 * eo(q2 / 0.7)
                    a = max(0, 1 - q2 / 0.7)
                    d.arc((cx - r, cy - r, cx + r, cy + r), -50, 50, fill=dim(c, a), width=14)
                    d.arc((cx - r, cy - r, cx + r, cy + r), 130, 230, fill=dim(c, a), width=14)
        for j in range(16):
            x = 140 + j * 52
            e = 0.15
            if cur:
                qq = (qb - cur[0]) * B
                e = 0.15 + math.exp(-qq * 6) * abs(math.sin(j * 1.7 + cur[0])) * 0.85
            hgt = 40 + 220 * e
            rrect(img, (x, 1300 - hgt, x + 36, 1300), 8, fill=cur[2] if cur else GREEN)
        for j, (nm, c) in enumerate((('CRIT', RED), ('BELL', GOLD), ('POP', CYAN))):
            x = 540 + (j - 1) * 260
            act = cur is not None and cur[1] == nm
            chip(img, nm, x, 1430, 46 if act else 36, c, fill_a=0.5 if act else 0.15)


# ======================= 11. Extras =======================
LANG_ROWS = [('Settings', 'Einstellungen'), ('Companions', 'Begleiter'), ('Search features...', 'Funktionen suchen...'),
             ('Language', 'Sprache')]


def s_extras(img, lt):
    b = bt(lt)
    if b < 7:
        slam(img, 'English & German.', 540, 230, 100, lt, T(0))
        de = sum(1 for x in (1, 3, 5) if b >= x) % 2 == 1
        last = max([x for x in (1, 3, 5) if b >= x] or [-9])
        f = eio((b - last) / 0.35) if last > 0 else 0
        pos = f if de else 1 - f
        if last < 0:
            pos = 0
        # Umschalter
        x0, x1, y = 290, 790, 520
        rrect(img, (x0, y - 70, x1, y + 70), 70, fill=(26, 32, 38), outline=(70, 80, 90), width=4)
        hx = lerp(x0 + 125, x1 - 125, pos)
        rrect(img, (hx - 120, y - 60, hx + 120, y + 60), 60, fill=GREEN)
        text(img, 'EN', x0 + 125, y, 70, WHITE if pos < 0.5 else (150, 160, 170), w='black', shadow=False)
        text(img, 'DE', x1 - 125, y, 70, WHITE if pos >= 0.5 else (150, 160, 170), w='black', shadow=False)
        # Karte mit Texten, die die Sprache wechseln
        rrect(img, (110, 700, 970, 1330), 34, fill=(18, 24, 29), outline=GREEN, width=4)
        for j, (en, dee) in enumerate(LANG_ROWS):
            y = 800 + j * 140
            flip = clamp((b - last - j * 0.12) / 0.3) if last > 0 else 1
            showde = de if flip >= 0.5 else (not de)
            sy = abs(math.cos(flip * math.pi)) if 0 < flip < 1 else 1
            rrect(img, (160, y - 50, 920, y + 50), 20, fill=(28, 35, 42))
            text(img, dee if showde else en, 540, y, 50, WHITE, sy=max(0.05, sy), w='xb', shadow=False, maxw=720)
        return
    q = lt - T(7)
    qb = b - 7
    slam(img, 'Auto updates.', 540, 230, 112, lt, T(7))
    p = eback(qb / 0.5)
    if p <= 0.02:
        return
    cx, cy = 540, 870
    w, h = 900 * p, 820 * p
    rrect(img, (cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2), 36 * p, fill=(18, 24, 29), outline=GREEN, width=5)
    if p < 0.9:
        return
    y0 = cy - h / 2
    bolt_icon(img, 180, y0 + 90, 70, GREEN)
    text(img, "What's new", 230, y0 + 90, 64, WHITE, w='black', anchor='lm', shadow=False)
    chip(img, 'v1.2', 860, y0 + 90, 36, GREEN)
    lines = ['New design menu', 'Samurai companions', 'Language: EN / DE', 'Faster HUD editor']
    for j, s in enumerate(lines):
        a = eo((qb - 0.4 - j * 0.25) / 0.3)
        if a > 0:
            y = y0 + 230 + j * 95
            check(img, 190, y, 40, GREEN, 9)
            text(img, s, 240, y, 48, dim(WHITE, a), w='xb', anchor='lm', shadow=False)
    f = clamp((qb - 1) / 4)
    y = y0 + 680
    rrect(img, (150, y - 24, 930, y + 24), 24, fill=(40, 48, 56))
    if f > 0:
        rrect(img, (150, y - 24, 150 + 780 * f, y + 24), 24, fill=GREEN)
    if qb < 5:
        text(img, f'Downloading... {int(f * 100)}%', 540, y + 80, 40, SUB, w='sb', shadow=False)
    else:
        pp = eback((qb - 5) / 0.35)
        text(img, 'Updated!', 540, y + 85, 56 * pp, GREEN, w='black', shadow=False)


# ======================= 12. Liste =======================
FEATURES = [('Slot Lock', 'lock'), ('Kit Saver', 'chest'), ('Kill Effects', 'star'), ('Totem Effects', 'star'),
            ('Hit Color', 'drop'), ('Hit Sounds', 'note'), ('Item Glow', 'eye'), ('Item Size', 'size'),
            ('Zoom', 'zoom'), ('Custom Sky', 'sky'), ('Fullbright', 'sun'), ('HUD Editor', 'hud'),
            ('Samurai Companions', 'star'), ('Themes & Design', 'eye'), ('Profiles & Backups', 'chest'),
            ('English & German', 'note'), ('Auto Updates', 'sky')]


def s_list(img, lt):
    b = bt(lt)
    slam(img, 'EVERYTHING INCLUDED', 540, 200, 84, lt, T(0), fill=GREEN)
    top, bot = 330, 1500
    total = len(FEATURES) * 118
    speed = (total + (bot - top)) / (T(12) - 0.2)
    off = bot - speed * lt
    for j, (nm, ic) in enumerate(FEATURES):
        y = off + j * 118
        if y < top - 60 or y > bot + 60:
            continue
        a = clamp((y - top + 60) / 140) * clamp((bot + 60 - y) / 140)
        if a <= 0.02:
            continue
        rrect(img, (110, y - 48, 970, y + 48), 24, fill=(22, 30, 36), alpha=a)
        circle(img, 175, y, 30, fill=dim(GREEN, a))
        check(img, 175, y, 30, dim((10, 30, 18), 1), 7)
        text(img, nm, 230, y, 52, WHITE, a, 'xb', anchor='lm', shadow=False)
        hc = [c for n, i2, c in TILES if i2 == ic]
        icon(img, ic, 910, y, 44, dim(hc[0] if hc else GREEN, a))


# ======================= 13. Outro =======================
def s_outro(img, lt):
    b = bt(lt)
    if lt < 0.3:
        bolt(img, 540, -80, 540, 520, 501 + int(lt * 30) // 2, width=22, alpha=1 - lt / 0.3, branches=5)
    q = lt
    if q < 1.0:
        ring(img, 540, 520, 60 + 1400 * eo(q), 60 + 1400 * eo(q), 26 * (1 - q), GREEN, 1 - q)
    Burst(70, 503, speed=(400, 1400), grav=1100).draw(img, 540, 520, lt)
    d = ImageDraw.Draw(img)
    ang = lt * 0.5
    for i in range(12):
        a0 = ang + i * math.pi / 6
        pts = [(540, 520), (540 + math.cos(a0) * 1200, 520 + math.sin(a0) * 1200),
               (540 + math.cos(a0 + 0.12) * 1200, 520 + math.sin(a0 + 0.12) * 1200)]
        d.polygon(pts, fill=(14, 40, 26))
    e = eback(lt / 0.45) * (1 + 0.035 * math.exp(-(b % 1) * 6))
    circle(img, 540, 520, 150 * e, fill=(12, 30, 20))
    circle(img, 540, 520, 150 * e, outline=GREEN, width=max(3, int(10 * e)))
    bolt_icon(img, 540, 520, 210 * e, WHITE)
    slam(img, 'Blitzi', 540, 820, 150, lt, T(1.5))
    slam(img, 'Essentials', 540, 965, 150, lt, T(1.5) + 0.08, fill=GREEN)
    if b >= 3:
        slam(img, 'Get your key', 540, 1170, 92, lt, T(3), fill=WHITE, w='xb')
        slam(img, 'on Discord', 540, 1290, 112, lt, T(4), fill=GREEN)
    if b >= 5:
        a = eo((b - 5) / 0.6)
        chip(img, 'Client-side  \u2022  Fabric 1.21.11', 540, 1440, 36, GREEN, alpha=a)


SCENE_FN = {'presents': s_presents, 'hook': s_hook, 'logo': s_logo, 'menu': s_menu, 'design': s_design,
            'slot': s_slot, 'kits': s_kits, 'effects': s_effects, 'pets': s_pets, 'optik': s_optik,
            'extras': s_extras, 'list': s_list, 'outro': s_outro}
