# Synthetische Musik (Phonk, 140 BPM) + alle Soundeffekte -> promo_audio.wav
import math, wave, sys
import numpy as np
from tl import B, T, DUR, sfx_events

SR = 44100
N = int(DUR * SR)
rng = np.random.default_rng(7)


def tt(d):
    return np.arange(int(d * SR)) / SR


def fir_lp(cut, n=255):
    m = np.arange(n) - (n - 1) / 2
    h = np.sinc(2 * cut / SR * m) * np.hamming(n)
    return h / h.sum()


def lp(x, cut, n=255):
    return np.convolve(x, fir_lp(cut, n), 'same')


def hp(x, cut, n=255):
    return x - lp(x, cut, n)


def bp(x, lo, hi, n=255):
    return hp(lp(x, hi, n), lo, n)


def fftconv(x, h):
    n = len(x) + len(h) - 1
    nf = 1 << (n - 1).bit_length()
    return np.fft.irfft(np.fft.rfft(x, nf) * np.fft.rfft(h, nf), nf)[:len(x)]


def noise(d):
    return rng.standard_normal(int(d * SR))


def mf(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def fade(y, a=0.003, r=0.01):
    n = len(y)
    ia, ir = min(n, int(a * SR)), min(n, int(r * SR))
    if ia:
        y[:ia] *= np.linspace(0, 1, ia)
    if ir:
        y[-ir:] *= np.linspace(1, 0, ir)
    return y


def put(buf, sig, t, g=1.0, pan=0.0):
    i = int(round(t * SR))
    if i < 0:
        sig = sig[-i:]
        i = 0
    if i >= len(buf) or len(sig) == 0:
        return
    n = min(len(sig), len(buf) - i)
    l = g * math.cos((pan + 1) * math.pi / 4) * 1.414
    r = g * math.sin((pan + 1) * math.pi / 4) * 1.414
    buf[i:i + n, 0] += sig[:n] * l
    buf[i:i + n, 1] += sig[:n] * r


# ---------------- Instrumente ----------------
def kick():
    t = tt(0.5)
    f = 46 + 120 * np.exp(-t * 30)
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.sin(ph) * np.exp(-t * 6.5)
    y += 0.35 * hp(noise(0.5), 2000, 63) * np.exp(-t * 350)
    return fade(np.tanh(y * 2.0) * 0.9)


def clap():
    t = tt(0.35)
    n = noise(0.35)
    e = np.exp(-t * 18)
    for off in (0.0, 0.011, 0.022):
        e = np.maximum(e, np.where(t >= off, np.exp(-(t - off) * 140), 0) * (t < 0.03))
    y = bp(n, 900, 6000, 127) * e + 0.35 * np.sin(2 * np.pi * 185 * t) * np.exp(-t * 35)
    return fade(y * 0.8)


def hat(open_=False):
    d = 0.28 if open_ else 0.06
    t = tt(d)
    y = hp(noise(d), 7500, 63) * np.exp(-t * (11 if open_ else 75))
    return fade(y * 0.55)


def b808(freq, d, glide=None):
    t = tt(d)
    f = np.full_like(t, freq)
    if glide:
        f = freq + (glide - freq) * np.exp(-t * 9)
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.sin(ph) + 0.15 * np.sin(2 * ph)
    env = np.minimum(1, t / 0.004) * np.exp(-t * 1.6)
    return fade(np.tanh(2.6 * y * env) * 0.75, 0.002, 0.04)


def cowbell(freq, d=0.32):
    t = tt(d)
    sq = lambda f: np.sign(np.sin(2 * np.pi * f * t))
    y = 0.6 * sq(freq) + 0.45 * sq(freq * 1.48)
    y = bp(y, 450, 5000, 127) * np.exp(-t * 10)
    return fade(y * 0.35)


def pluck(freq, d=0.5):
    t = tt(d)
    y = (np.sin(2 * np.pi * freq * t) + 0.3 * np.sin(4 * np.pi * freq * t)) * np.exp(-t * 7)
    return fade(y * 0.3)


def pad(notes_per_bar, b0, b1):
    """Weicher Saw-Pad von Beat b0 bis b1, Akkorde je Takt."""
    d = T(b1 - b0)
    t = tt(d)
    # Frequenzkurve je Stimme stueckweise konstant
    out = np.zeros_like(t)
    beats = b0 + t / B
    for v in range(3):
        for det in (-0.004, 0.004):
            f = np.array([mf(notes_per_bar(int(bb // 4))[v]) for bb in np.floor(beats[::441])])
            f = np.repeat(f, 441)[:len(t)]
            f *= (1 + det)
            ph = np.cumsum(f) / SR
            out += (2 * (ph % 1.0) - 1)
    out = fftconv(out, fir_lp(1100, 511))
    env = np.minimum(1, t / 1.2) * np.minimum(1, (d - t) / 0.6)
    return out * env * 0.05


def riser(d):
    t = tt(d)
    f = t / d
    n = noise(d)
    y = (1 - f) * lp(n, 1500) + f * hp(n, 3000)
    fr = 180 * (12 ** f)
    y = y * 0.5 + 0.35 * np.sin(2 * np.pi * np.cumsum(fr) / SR)
    return fade(y * f ** 2.2 * 0.6, 0.01, 0.005)


def snare_roll(d):
    out = np.zeros(int(d * SR))
    t = 0.0
    while t < d:
        f = t / d
        step = B / 2 if f < 0.4 else (B / 4 if f < 0.75 else B / 8)
        c = clap() * (0.3 + 0.7 * f)
        i = int(t * SR)
        n = min(len(c), len(out) - i)
        out[i:i + n] += c[:n]
        t += step
    return out


def crash():
    t = tt(2.0)
    return fade(hp(noise(2.0), 5000, 63) * np.exp(-t * 2.2) * 0.35)


# ---------------- Soundeffekte ----------------
def whoosh(d=0.5, strong=1.0):
    t = tt(d)
    n = noise(d)
    lo, hi = lp(n, 600), hp(lp(n, 6000), 1500)
    f = np.clip(t / d, 0, 1)
    x = np.sin(np.pi * f) ** 2
    y = lo * (1 - f) + hi * f
    return fade(y * x * 0.9 * strong)


def impact(sub=1.0):
    t = tt(1.4)
    f = 30 + 60 * np.exp(-t * 6)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 2.8) * sub
    y += lp(noise(1.4), 300) * np.exp(-t * 9) * 1.2
    y += hp(noise(1.4), 3000, 63) * np.exp(-t * 60) * 0.5
    return fade(np.tanh(y * 1.5) * 0.9)


def impact_s():
    return impact(0.6)[:int(0.8 * SR)] * 0.7


def slam():
    t = tt(0.5)
    f = 60 + 90 * np.exp(-t * 20)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 8)
    y += bp(noise(0.5), 300, 3000) * np.exp(-t * 25) * 0.7
    return fade(np.tanh(y * 1.6) * 0.8)


def crackle(d=0.9):
    out = np.zeros(int(d * SR))
    k = int(d * 220)
    for _ in range(k):
        i = rng.integers(0, len(out) - 500)
        a = rng.uniform(0.2, 1.0) * (1 - i / len(out)) ** 0.7
        l = rng.integers(40, 400)
        out[i:i + l] += rng.standard_normal(l) * np.exp(-np.arange(l) / (l / 4)) * a
    return fade(hp(out, 2500) * 0.9)


def click():
    t = tt(0.05)
    y = np.sin(2 * np.pi * 2200 * t) * np.exp(-t * 160) + hp(noise(0.05), 3000, 63) * np.exp(-t * 400)
    return fade(y * 0.6)


def keyclick():
    a = click()
    t = tt(0.12)
    y = np.zeros_like(t)
    y[:len(a)] += a
    i = int(0.045 * SR)
    y[i:i + len(a)] += a[:len(y) - i] * 0.7
    y += np.sin(2 * np.pi * 140 * t) * np.exp(-t * 40) * 0.4
    return y


def tick():
    t = tt(0.03)
    return fade(np.sin(2 * np.pi * 3200 * t) * np.exp(-t * 250) * 0.5)


def pop():
    t = tt(0.09)
    f = 380 + 700 * (t / 0.09)
    return fade(np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 35) * 0.6)


def lock():
    t = tt(0.35)
    y = np.zeros_like(t)
    for off, g in ((0.0, 1.0), (0.055, 0.8)):
        tt2 = np.clip(t - off, 0, None)
        m = (t >= off)
        y += m * (np.sin(2 * np.pi * 2600 * tt2) + 0.6 * np.sin(2 * np.pi * 3900 * tt2)
                  + 0.4 * np.sin(2 * np.pi * 5200 * tt2)) * np.exp(-tt2 * 70) * g
        y += m * hp(noise(0.35), 2000, 63) * np.exp(-tt2 * 300) * g
    y += np.sin(2 * np.pi * 110 * t) * np.exp(-t * 25) * 0.5
    return fade(y * 0.45)


def explosion(d=1.6):
    t = tt(d)
    y = lp(noise(d), 700) * np.exp(-t * 3.2) * 1.6
    y += np.sin(2 * np.pi * np.cumsum(35 + 40 * np.exp(-t * 5)) / SR) * np.exp(-t * 3) * 0.9
    c = crackle(d) * 0.5
    y[:len(c)] += c * np.exp(-t[:len(c)] * 1.5)
    return fade(np.tanh(y * 1.3) * 0.85)


def ding():
    t = tt(1.1)
    y = (np.sin(2 * np.pi * 1318.5 * t) + 0.35 * np.sin(2 * np.pi * 2637 * t)
         + 0.12 * np.sin(2 * np.pi * 3955 * t)) * np.exp(-t * 4.5)
    t2 = np.clip(t - 0.08, 0, None)
    y += (t >= 0.08) * np.sin(2 * np.pi * 1975.5 * t2) * np.exp(-t2 * 4.5) * 0.7
    return fade(y * 0.35)


def error():
    t = tt(0.32)
    sq = lambda f, tt_: np.sign(np.sin(2 * np.pi * f * tt_))
    y = np.where(t < 0.13, sq(233, t), 0) + np.where((t > 0.15) & (t < 0.3), sq(175, t), 0)
    return fade(lp(y, 2500, 127) * 0.28)


def hop():
    t = tt(0.16)
    f = 300 + 520 * (t / 0.16) ** 0.7
    return fade(np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 14) * 0.55)


def katana():
    d = 1.4
    t = tt(d)
    n = noise(d)
    sw = np.clip(t / 0.3, 0, 1)
    y = (lp(n, 2500) * (1 - sw) + hp(n, 4000) * sw) * np.where(t < 0.32, np.sin(np.pi * t / 0.32), 0) * 0.8
    t2 = np.clip(t - 0.3, 0, None)
    m = t >= 0.3
    vib = 1 + 0.004 * np.sin(2 * np.pi * 6 * t2)
    ring = (np.sin(2 * np.pi * 3150 * vib * t2) + 0.7 * np.sin(2 * np.pi * 4230 * t2)
            + 0.5 * np.sin(2 * np.pi * 5480 * t2) + 0.3 * np.sin(2 * np.pi * 7100 * t2))
    y += m * ring * np.exp(-t2 * 3.2) * 0.35
    return fade(y * 0.8)


def flutter():
    d = 0.8
    t = tt(d)
    am = 0.5 + 0.5 * np.sin(2 * np.pi * 17 * t)
    return fade(bp(noise(d), 300, 2000) * am * np.sin(np.pi * t / d) * 0.9)


def zoom():
    d = 0.55
    t = tt(d)
    f = 250 * (7 ** (t / d))
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.4 + bp(noise(d), 800, 5000) * 0.5 * (t / d)
    return fade(y * np.sin(np.pi * np.clip(t / d, 0, 1)) ** 0.5 * 0.7)


def shine():
    d = 1.4
    t = tt(d)
    y = np.zeros_like(t)
    for i, f in enumerate((2093, 2637, 3136, 4186, 5274)):
        o = i * 0.045
        t2 = np.clip(t - o, 0, None)
        y += (t >= o) * np.sin(2 * np.pi * f * t2) * np.exp(-t2 * 4) * (1 + 0.3 * np.sin(2 * np.pi * 9 * t2))
    return fade(y * 0.12)


def glitch():
    d = 0.18
    t = tt(d)
    y = np.sign(np.sin(2 * np.pi * 90 * t)) * (rng.random(len(t)) > 0.5) * 0.3
    y += bp(noise(d), 1000, 8000) * (np.floor(t * 60) % 2) * 0.5
    return fade(y * 0.6)


def swirl():
    d = 1.5
    t = tt(d)
    am = 0.6 + 0.4 * np.sin(2 * np.pi * 5 * t)
    return fade(bp(noise(d), 400, 3500) * am * np.sin(np.pi * t / d) * 0.6)


def launch():
    d = 0.42
    t = tt(d)
    f = 600 + 2600 * (t / d)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.3 + hp(noise(d), 2000) * 0.3
    return fade(y * (t / d) ** 0.5)


def hit():
    t = tt(0.25)
    y = lp(noise(0.25), 2500) * np.exp(-t * 30) + np.sin(2 * np.pi * np.cumsum(180 - 80 * t) / SR) * np.exp(-t * 20)
    return fade(np.tanh(y * 2) * 0.6)


def hit_crit():
    t = tt(0.3)
    y = hp(noise(0.3), 3000) * np.exp(-t * 25) + np.sin(2 * np.pi * 1500 * t) * np.exp(-t * 30) * 0.5
    y = fade(y * 0.6)
    h = hit()
    y[:len(h)] += h * 0.5
    return y


def hit_bell():
    t = tt(0.9)
    y = (np.sin(2 * np.pi * 880 * t) + 0.5 * np.sin(2 * np.pi * 2210 * t) + 0.3 * np.sin(2 * np.pi * 3520 * t)) * np.exp(-t * 5)
    return fade(y * 0.4)


def hit_pop():
    t = tt(0.15)
    f = 900 - 600 * t / 0.15
    return fade(np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 20) * 0.7)


def riser_s():
    return riser(T(0.5))


def riser67():
    return riser(T(2.0)) * 0.9


def whoosh_s():
    return whoosh(0.3, 0.6)


SFX = {'whoosh': lambda: whoosh(0.5), 'whoosh_s': whoosh_s, 'impact': impact, 'impact_s': impact_s,
       'slam': slam, 'crackle': crackle, 'click': click, 'keyclick': keyclick, 'tick': tick,
       'pop': pop, 'lock': lock, 'explosion': explosion, 'ding': ding, 'error': error, 'hop': hop,
       'katana': katana, 'flutter': flutter, 'zoom': zoom, 'shine': shine, 'glitch': glitch,
       'swirl': swirl, 'launch': launch, 'hit': hit, 'hit_crit': hit_crit, 'hit_bell': hit_bell,
       'hit_pop': hit_pop, 'riser_s': riser_s, 'riser67': riser67}


# ---------------- Arrangement ----------------
CH = [[57, 60, 64], [53, 57, 60], [55, 59, 62], [52, 56, 59]]   # Am F G E
ROOT = [33, 29, 31, 28]
MEL = {0: 76, 3: 76, 6: 74, 8: 72, 10: 72, 12: 71, 14: 69, 16: 76, 19: 76, 22: 77, 24: 76, 26: 74,
       28: 72, 30: 71}


def sec(b):
    if b < 12: return 'intro'
    if b < 22: return 'drop'
    if b < 68: return 'groove'
    if b < 72: return 'build'
    if b < 104: return 'drop'
    if b < 120: return 'break'
    if b < 124: return 'build2'
    if b < 168: return 'drop'
    if b < 192: return 'groove'
    if b < 196: return 'build3'
    return 'outro'


def build():
    drums = np.zeros((N, 2))
    bass = np.zeros((N, 2))
    mel = np.zeros((N, 2))
    fx = np.zeros((N, 2))
    sfx = np.zeros((N, 2))
    duck = np.zeros(N)
    K = kick()
    C = clap()
    HC = [hat() for _ in range(4)]
    HO = hat(True)
    side = np.ones(N)
    kicks = []
    for s in range(210 * 4):
        b = s / 4
        st = s % 16
        t = T(b)
        sc = sec(b)
        bar = int(b // 4)
        full = sc in ('drop', 'groove', 'build3')
        if full or (sc == 'build' and b < 70 and st % 4 == 0) or (sc == 'outro' and b < 198 and st in (0, 7, 10)):
            if full and st in (0, 7, 10) or sc in ('build', 'outro'):
                put(drums, K, t, 0.95 if st == 0 else 0.8)
                kicks.append(t)
        if full and st in (4, 12):
            put(drums, C, t, 0.6, 0.05)
        # Hi-Hats
        hg = 0
        if sc == 'intro' and b >= 4 and st % 4 == 2: hg = 0.25
        if sc == 'groove' and st % 2 == 0: hg = 0.32 if st % 4 == 2 else 0.2
        if sc in ('drop', 'build3') and st % 2 == 0: hg = 0.36 if st % 4 == 2 else 0.22
        if sc == 'drop' and bar % 2 == 1 and st >= 8: hg = max(hg, 0.18)
        if sc == 'break' and b >= 110 and st % 4 == 2: hg = 0.18
        if sc == 'build2' and st % 2 == 0: hg = 0.22
        if hg:
            put(drums, HC[s % 4], t, hg, 0.35 if st % 4 == 2 else -0.25)
        if sc == 'drop' and st == 15 and bar % 2 == 1:
            for k in (1, 2):
                put(drums, HC[k], t + k * B / 8, 0.2, 0.3)
        if full and st == 14 and bar % 2 == 0:
            put(drums, HO, t, 0.18, -0.3)
        # 808
        if full and st in (0, 7, 10):
            nxt = {0: 7, 7: 10, 10: 16}[st]
            d = T((nxt - st) / 4) + 0.05
            r = mf(ROOT[bar % 4] + 12)
            g = mf(ROOT[bar % 4] + 19) if (sc == 'drop' and st == 10) else None
            put(bass, b808(r, d, g), t, 0.9)
        # Cowbell-Melodie
        if (sc == 'drop' and not (22 <= b < 68)) or (sc == 'outro' and b < 200):
            m = MEL.get(s % 32)
            if m is not None:
                put(mel, cowbell(mf(m)), t, 0.75 if sc == 'drop' else 0.4, 0.15)
                put(mel, cowbell(mf(m)) * 0.3, t + T(0.75), 0.4, -0.4)   # Echo
        # Arp im Break
        if sc in ('break', 'build2') and st % 2 == 0:
            notes = CH[bar % 4]
            put(mel, pluck(mf(notes[(s // 2) % 3] + 12)), t, 0.5, 0.3 if (s // 2) % 2 else -0.3)
    # Pads
    for b0, b1, g in ((0, 12.5, 1.0), (104, 124, 1.0), (196, 210, 0.9), (22, 68, 0.25)):
        p = pad(lambda bar: CH[bar % 4], b0, b1) * g
        put(mel, p, T(b0), 1.0, -0.15)
        put(mel, np.roll(p, int(0.012 * SR)), T(b0), 0.7, 0.6)
    # Riser, Wirbel, Crashes
    for b0, b1 in ((8, 12), (68, 72), (120, 124), (192, 196)):
        put(fx, riser(T(b1 - b0)), T(b0), 0.55)
    for b0, b1 in ((10, 12), (70, 72), (122, 124)):
        put(fx, snare_roll(T(b1 - b0)), T(b0), 0.45)
    for b in (12, 72, 124, 196):
        put(fx, crash(), T(b), 0.6)
        put(fx, impact(), T(b), 0.5)
    # Sidechain-Pumpen
    for kt in kicks:
        i = int(kt * SR)
        n = min(int(0.3 * SR), N - i)
        e = 1 - 0.55 * np.exp(-np.arange(n) / SR * 12)
        side[i:i + n] = np.minimum(side[i:i + n], e)
    mel *= side[:, None]
    # Soundeffekte
    cache = {}
    for b, name, g, dk in sfx_events():
        t = T(b)
        if name == 'whoosh':
            t -= 0.36
        sig = SFX[name]() if name in ('crackle', 'explosion', 'whoosh', 'glitch') else cache.setdefault(name, SFX[name]())
        pan = float(rng.uniform(-0.35, 0.35))
        put(sfx, sig, t, g, pan)
        if dk:
            i = max(0, int(t * SR))
            n = min(len(sig), N - i)
            if n > 0:
                duck[i:i + n] = np.maximum(duck[i:i + n], np.abs(sig[:n]) * g)
    # Ducking-Huellkurve: Blockmaximum (10 ms), schneller Angriff, ~250 ms Release
    nb = N // 441
    blocks = duck[:nb * 441].reshape(nb, 441).max(axis=1)
    rel = math.exp(-1 / 25)
    env = np.zeros(nb)
    for i in range(nb):
        env[i] = max(blocks[i], env[i - 1] * rel if i else 0)
    env = np.concatenate([np.repeat(env, 441), np.zeros(N - nb * 441)])
    gain = 1 - 0.5 * np.clip(env * 2.5, 0, 1)
    music = drums * 0.95 + bass * 0.85 + mel * 0.9 + fx * 0.9
    music *= gain[:, None]
    # Outro ausblenden
    t = np.arange(N) / SR
    fo = np.clip((DUR - t) / 3.5, 0, 1) ** 1.5
    music *= fo[:, None]
    mix = music * 0.85 + sfx * 0.95
    mix *= np.clip((DUR - t) / 0.3, 0, 1)[:, None]
    mix = np.tanh(mix * 1.15)
    mix /= np.abs(mix).max() / 0.95
    return mix


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'promo_audio.wav'
    mix = build()
    pcm = (mix * 32767).astype(np.int16)
    with wave.open(out, 'wb') as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    print('ok', out, len(pcm) / SR)
