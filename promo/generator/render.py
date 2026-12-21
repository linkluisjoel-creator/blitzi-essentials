# Rendert das Promo-Video: Frames (PIL) -> ffmpeg, Ton aus promo_audio.wav
import sys, os, math, subprocess, multiprocessing as mp, time
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
from gfx import W, H, GREEN, WHITE, dim, clamp, eo
from tl import B, T, DUR, SCENES, CUTS, IMPACTS, scene_at
import scenes

FPS = 60
NF = int(DUR * FPS)

yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
fy = yy / H
BG0 = np.stack([8 - 4 * fy, 13 - 6 * fy, 16 - 8 * fy], -1).astype(np.uint16)
r = np.sqrt(((xx - 540) / 760) ** 2 + ((yy - 860) / 980) ** 2)
RAD = (np.clip(1 - r, 0, 1) ** 2 * 255).astype(np.uint16)
RADG = (RAD[..., None] * np.array(GREEN, np.uint16)[None, None, :] // 255).astype(np.uint16)
VIG = (np.clip(1.22 - 0.5 * r, 0.45, 1.0) * 256).astype(np.uint16)[..., None]
del yy, xx, fy, r
TINT = np.array([170, 256, 200], np.uint16)

# Weiche, unscharfe Lichtpunkte (Bokeh), einmal vorberechnet und langsam verschoben
_bk = Image.new('RGB', (W, 2 * H))
_d = ImageDraw.Draw(_bk)
prng = np.random.default_rng(3)
for _i in range(16):
    _x, _y = prng.uniform(-100, W + 100), prng.uniform(0, 2 * H)
    _r = prng.uniform(50, 170)
    _c = [(20, 70, 44), (16, 52, 56), (34, 60, 48)][_i % 3]
    _d.ellipse((_x - _r, _y - _r, _x + _r, _y + _r), fill=_c)
BOKEH = (np.asarray(_bk.filter(ImageFilter.GaussianBlur(60)), np.uint16) * 6) // 10
BOKEH = np.concatenate([BOKEH, BOKEH], 0)
del _bk, _d

DROPS = [(12, 22), (72, 104), (124, 168)]


def bg_intensity(beat):
    k = 0.18
    for a, b in DROPS:
        if a <= beat < b:
            k = 0.26 + 0.22 * math.exp(-(beat % 1) * 5)
    if 104 <= beat < 124:
        k = 0.22
    return k


def background(t, beat, name, lt):
    k = bg_intensity(beat)
    if name == 'design':
        col = scenes.design_bg(lt)
        g = (RAD[..., None] * np.array(col, np.uint16)[None, None, :] // 255).astype(np.uint16)
    elif name == 'pets':
        g = (RAD[..., None] * np.array((255, 150, 190), np.uint16)[None, None, :] // 255).astype(np.uint16)
        k *= 0.7
    else:
        g = RADG
    off = int(t * 22) % (2 * H)
    arr = BG0 + ((g * int(k * 256)) >> 8) + BOKEH[off:off + H]
    return Image.fromarray(np.minimum(arr, 255).astype(np.uint8))


def glow(img):
    sm = img.resize((W // 4, H // 4), Image.BILINEAR)
    a = np.asarray(sm).astype(np.int16)
    a = np.clip((a - 135) * 2.0, 0, 255).astype(np.uint8)
    s = Image.fromarray(a)
    g1 = s.filter(ImageFilter.GaussianBlur(4)).resize((W, H), Image.BILINEAR)
    g2 = s.resize((W // 16, H // 16), Image.BILINEAR).filter(ImageFilter.GaussianBlur(3)).resize((W, H), Image.BILINEAR)
    g = (((np.asarray(g1, np.uint32) + np.asarray(g2, np.uint32)) * TINT) >> 9).astype(np.uint16)
    out = np.asarray(img, np.uint16) + g + ((np.asarray(g1, np.uint16) * 100) >> 8)
    out = (np.minimum(out, 255) * VIG) >> 8
    return out.astype(np.uint8)


def cam(t):
    dx = dy = 0.0
    z = 1.0
    for b, s in IMPACTS.items():
        dt = t - T(b)
        if 0 <= dt < 0.7:
            e = s * math.exp(-dt * 7)
            dx += e * 24 * math.sin(dt * 75 + b)
            dy += e * 24 * math.cos(dt * 61 + b * 1.7)
            z += 0.045 * s * math.exp(-dt * 9)
    for c, kind in CUTS.items():
        dt = t - T(c)
        if 0 <= dt < 0.4:
            z += (0.06 if kind == 'big' else 0.03) * (1 - eo(dt / 0.4))
    return dx, dy, z


WHIP_IN, WHIP_OUT = 0.13, 0.17


def whip(t):
    """Wisch-Uebergang: (dx, dy, Unschaerfe 0-1, Richtung) fuer den Schnitt in der Naehe von t."""
    for c, kind in CUTS.items():
        if kind not in ('whip', 'side'):
            continue
        dt = t - T(c)
        if -WHIP_IN <= dt < WHIP_OUT:
            if dt < 0:
                p = (dt + WHIP_IN) / WHIP_IN
                o = -(p ** 2.2)          # altes Bild beschleunigt raus
            else:
                p = dt / WHIP_OUT
                o = (1 - p) ** 2.6       # neues Bild bremst rein
            amt = abs(o)
            if kind == 'whip':
                return 0.0, o * 520, amt, 'v'
            return -o * 640, 0.0, amt, 'h'
    return 0.0, 0.0, 0.0, None


def render(fi):
    t = fi / FPS
    beat = t / B
    name, b0, b1 = scene_at(beat)
    lt = t - T(b0)
    img = background(t, beat, name, lt)
    scenes.SCENE_FN[name](img, lt)
    if name == 'pets':
        z0 = scenes.pets_zoom(lt)
    else:
        z0 = 1.0
    arr = glow(img)
    dx, dy, z = cam(t)
    wx, wy, wamt, wdir = whip(t)
    dx += wx
    dy += wy
    z *= z0
    if abs(dx) > 0.3 or abs(dy) > 0.3 or z > 1.001:
        z = max(z, 1 + (abs(dx) + 3) / (W / 2), 1 + (abs(dy) + 3) / (H / 2))
        im = Image.fromarray(arr)
        cx, cy = W / 2, H / 2
        a = 1 / z
        im = im.transform((W, H), Image.AFFINE, (a, 0, cx - (cx + dx) * a, 0, a, cy - (cy + dy) * a), Image.BILINEAR)
        arr = np.asarray(im)
    if wamt > 0.02:   # Bewegungsunschaerfe in Wischrichtung
        im = Image.fromarray(arr)
        sm = im.resize((W, max(8, H // 24)) if wdir == 'v' else (max(8, W // 24), H), Image.BILINEAR).resize((W, H), Image.BILINEAR)
        arr = np.asarray(Image.blend(im, sm, min(1.0, wamt * 1.4)))
    arr = arr.astype(np.float32)
    if wamt > 0.02:
        arr *= 1 - 0.25 * wamt
    # Lichtblitz nur noch bei den Drops (kurz und weich)
    fl = 0.0
    for c, kind in CUTS.items():
        dt = t - T(c)
        if kind in ('big', 'soft') and -0.03 <= dt < 0.35:
            amp = {'big': 0.7, 'soft': 0.35}[kind]
            fl = max(fl, amp * (math.exp(-max(0, dt) * 13) if dt >= 0 else (dt + 0.03) / 0.03))
    for b in (12, 72, 124, 196):   # Lichtblitz bei Drops zusaetzlich gruen
        dt = t - T(b)
        if 0 <= dt < 0.5:
            arr[..., 1] += 26 * math.exp(-dt * 7)
    if fl > 0:
        arr = arr + (255 - arr) * min(1.0, fl)
    # Ein-/Ausblenden
    fade = clamp(t / 0.25) * clamp((DUR - t) / 1.6)
    if fade < 1:
        arr *= fade
    return np.clip(arr, 0, 255).astype(np.uint8).tobytes()


def frame_png(t, path):
    fi = int(round(t * FPS))
    a = np.frombuffer(render(fi), np.uint8).reshape(H, W, 3)
    Image.fromarray(a).save(path)


def main(out, a0=0, a1=NF):
    cmd = ['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS),
           '-i', '-', '-i', 'promo_audio.wav', '-map', '0:v', '-map', '1:a', '-c:v', 'libx264', '-preset', 'medium',
           '-crf', '18', '-pix_fmt', 'yuv420p', '-profile:v', 'high', '-movflags', '+faststart',
           '-c:a', 'aac', '-b:a', '256k', '-t', str(DUR), out]
    if a0 != 0 or a1 != NF:
        cmd = ['ffmpeg', '-y', '-loglevel', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r',
               str(FPS), '-i', '-', '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '23', '-pix_fmt', 'yuv420p', out]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    ctx = mp.get_context('fork')
    st = time.time()
    with ctx.Pool(4) as pool:
        for i, fr in enumerate(pool.imap(render, range(a0, a1), chunksize=8)):
            p.stdin.write(fr)
            if i % 600 == 0:
                print(f'frame {a0 + i}/{a1}  {time.time() - st:.0f}s', flush=True)
    p.stdin.close()
    p.wait()
    print('fertig', out, f'{time.time() - st:.0f}s')


if __name__ == '__main__':
    if sys.argv[1] == 'frames':
        os.makedirs('shots', exist_ok=True)
        for ts in sys.argv[2:]:
            frame_png(float(ts), f'shots/f_{float(ts):06.2f}.png')
    elif sys.argv[1] == 'clip':
        main(sys.argv[2], int(float(sys.argv[3]) * FPS), int(float(sys.argv[4]) * FPS))
    else:
        main(sys.argv[1])
