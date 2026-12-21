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


def master_eq(x):
    """Handy-tauglicher Master-EQ: Tiefen absenken, Praesenz anheben (linearphasig)."""
    lo = fir_lp(120, 2047)
    pr = fir_lp(5000, 255)
    out = np.empty_like(x)
    for c in range(x.shape[1]):
        ch = x[:, c]
        low = fftconv(ch, lo)[1023:]
        low = np.concatenate([low, np.zeros(len(ch) - len(low))])
        bandhi = np.convolve(ch, pr, 'same') - np.convolve(ch, fir_lp(1000, 255), 'same')
        out[:, c] = ch - 0.5 * low + 0.6 * bandhi
    return out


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


# ---------------- Instrumente (neu: sauberer, melodischer) ----------------
# Bandbegrenzte Wellenformen als Tabelle (kein Aliasing-Kratzen wie bei naiven Saegezaehnen)
_TN = 4096
_ph = np.arange(_TN) / _TN
WT_SAW = sum(np.sin(2 * np.pi * k * _ph) / k for k in range(1, 48)) * 0.55
WT_SQR = sum(np.sin(2 * np.pi * k * _ph) / k for k in range(1, 48, 2)) * 0.8


def osc(table, freq, n, phase0=0.0):
    f = np.broadcast_to(np.asarray(freq, dtype=float), (n,))
    ph = (phase0 + np.cumsum(f) / SR) % 1.0
    return table[(ph * _TN).astype(np.int64) % _TN]


def kick():
    t = tt(0.55)
    f = 54 + 110 * np.exp(-t * 30)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 5.5)
    y += 0.4 * bp(noise(0.55), 1500, 6000, 63) * np.exp(-t * 220)      # kurzer "Klick" fuer Durchsetzung
    return fade(np.tanh(y * 1.4) * 0.95)


def snare():
    t = tt(0.4)
    body = np.sin(2 * np.pi * np.cumsum(230 - 60 * t) / SR) * np.exp(-t * 22) * 0.55
    nz = bp(noise(0.4), 1200, 9000, 127) * np.exp(-t * 14) * 0.7
    cl = np.zeros_like(t)
    for off in (0.0, 0.009, 0.018):       # Clap-Schichten
        tt2 = np.clip(t - off, 0, None)
        cl += (t >= off) * np.exp(-tt2 * 90)
    clap_ = bp(noise(0.4), 900, 4500, 127) * cl * 0.35
    return fade((body + nz + clap_) * 0.8)


def hat(open_=False):
    d = 0.3 if open_ else 0.05
    t = tt(d)
    y = hp(noise(d), 8000, 63) * np.exp(-t * (10 if open_ else 85))
    return fade(y * 0.42)


def sub(freq, d):
    t = tt(d)
    y = np.sin(2 * np.pi * freq * t) + 0.35 * np.sin(4 * np.pi * freq * t) + 0.12 * np.sin(6 * np.pi * freq * t)  # Obertoene: Bass auch auf Handy hoerbar
    env = np.minimum(1, t / 0.006) * np.exp(-t * 0.9)
    return fade(np.tanh(2.0 * y) * env * 0.6, 0.002, 0.03)


def lead(freq, d=0.42):
    n = int(d * SR)
    t = np.arange(n) / SR
    vib = 1 + 0.003 * np.sin(2 * np.pi * 5.5 * t) * np.clip(t / 0.15, 0, 1)
    y = 0.6 * osc(WT_SAW, freq * vib * 1.003, n) + 0.6 * osc(WT_SAW, freq * vib * 0.997, n, 0.3) \
        + 0.35 * osc(WT_SQR, freq * 0.5, n)
    y = lp(y, 3600, 127)
    env = np.minimum(1, t / 0.006) * np.exp(-t * 6.5)
    return fade(y * env * 0.22)


def pluck(freq, d=0.6):
    n = int(d * SR)
    t = np.arange(n) / SR
    y = osc(WT_SAW, freq, n)
    bright = lp(y, 5000, 63) * np.exp(-t * 18) + lp(y, 1200, 127) * (1 - np.exp(-t * 18))
    return fade(bright * np.exp(-t * 6) * 0.25)


def pad_section(b0, b1, chords, cut=1600, gain=1.0):
    """Weiche Flaeche: pro Takt ein Akkord, 4 verstimmte Stimmen, gefiltert, sanfte Ueberblendungen."""
    total = int(T(b1 - b0) * SR)
    out = np.zeros(total)
    bar0 = int(b0 // 4)
    for bar in range(bar0, int(np.ceil(b1 / 4)) + 1):
        s0 = max(0, int((T(bar * 4) - T(b0)) * SR))
        s1 = min(total, int((T(bar * 4 + 4) - T(b0)) * SR) + int(0.25 * SR))
        if s1 <= s0:
            continue
        n = s1 - s0
        t = np.arange(n) / SR
        seg = np.zeros(n)
        for m in chords[bar % 4]:
            for det in (-0.0035, 0.0, 0.0035):
                seg += osc(WT_SAW, mf(m) * (1 + det), n, (m * 0.137 + det * 50) % 1)
        env = np.minimum(1, t / 0.25) * np.clip((n / SR - t) / 0.25, 0, 1)
        out[s0:s1] += seg * env
    out = fftconv(out, fir_lp(cut, 511))
    t = np.arange(total) / SR
    env = np.minimum(1, t / 1.0) * np.clip((total / SR - t) / 0.8, 0, 1)
    return out * env * 0.035 * gain


def riser(d):
    t = tt(d)
    f = t / d
    n = noise(d)
    y = (1 - f) * lp(n, 1200) + f * hp(lp(n, 9000), 2500)
    tone = osc(WT_SAW, 110 * (8 ** f), len(t)) * 0.25
    y = y * 0.45 + lp(tone, 4000, 63)
    return fade(y * f ** 2.4 * 0.5, 0.01, 0.005)


def snare_roll(d):
    out = np.zeros(int(d * SR))
    S = snare()
    t = 0.0
    while t < d:
        f = t / d
        step = B / 2 if f < 0.5 else (B / 4 if f < 0.8 else B / 8)
        i = int(t * SR)
        n = min(len(S), len(out) - i)
        out[i:i + n] += S[:n] * (0.2 + 0.6 * f)
        t += step
    return out


def crash():
    t = tt(2.2)
    return fade(lp(hp(noise(2.2), 4000, 63), 12000, 63) * np.exp(-t * 2.0) * 0.28)


def boom():
    t = tt(1.8)
    f = 70 * np.exp(-t * 2.5) + 32
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 2.2)
    return fade(np.tanh(y * 1.2) * 0.8)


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





# ---------------- Soundeffekte (neu: weicher, in A-Moll gestimmt) ----------------
def whoosh(d=0.5, strong=1.0):
    t = tt(d)
    n = noise(d)
    f = np.clip(t / d, 0, 1)
    lo, hi = lp(n, 900), lp(n, 5000)
    x = np.sin(np.pi * f) ** 3
    y = lo * (1 - f) + hi * f
    return fade(y * x * 0.55 * strong)


def impact(sub_=1.0):
    t = tt(1.5)
    f = 34 + 50 * np.exp(-t * 7)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 2.6) * sub_
    y += lp(noise(1.5), 220) * np.exp(-t * 10) * 0.9
    return fade(np.tanh(y * 1.3) * 0.85)


def impact_s():
    return impact(0.6)[:int(0.8 * SR)] * 0.6


def slam():
    t = tt(0.4)
    f = 55 + 70 * np.exp(-t * 25)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 9)
    y += lp(noise(0.4), 1500) * np.exp(-t * 35) * 0.3
    return fade(y * 0.7)


def _bell(freqs, d, decay, g):
    t = tt(d)
    y = np.zeros_like(t)
    for i, (f, a) in enumerate(freqs):
        y += np.sin(2 * np.pi * f * t + 0.6 * np.sin(2 * np.pi * f * 2.0 * t) * np.exp(-t * 8)) * a
    return fade(y * np.exp(-t * decay) * g)


def click():
    return _bell([(1760, 1.0)], 0.06, 70, 0.35)


def keyclick():
    t = tt(0.12)
    y = np.zeros_like(t)
    a = _bell([(1318.5, 1.0)], 0.05, 90, 0.35)
    y[:len(a)] += a
    i = int(0.04 * SR)
    y[i:i + len(a)] += a[:len(y) - i] * 0.6
    y += np.sin(2 * np.pi * 110 * t) * np.exp(-t * 40) * 0.25
    return y


def tick():
    return _bell([(2637, 1.0)], 0.04, 120, 0.25)


def pop():
    t = tt(0.1)
    f = 660 + 220 * (t / 0.1)
    return fade(np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 40) * 0.45)


def explosion(d=1.6):
    t = tt(d)
    y = lp(noise(d), 380) * np.exp(-t * 3.5) * 1.4
    y += np.sin(2 * np.pi * np.cumsum(32 + 30 * np.exp(-t * 5)) / SR) * np.exp(-t * 2.8) * 0.9
    c = crackle(d) * 0.25
    y[:len(c)] += c * np.exp(-t[:len(c)] * 2)
    return fade(np.tanh(y * 1.1) * 0.8)


def ding():
    # A5 + E6, weiche Glocke
    a = _bell([(880, 1.0), (1760, 0.25)], 1.2, 4.0, 0.3)
    b = _bell([(1318.5, 0.9), (2637, 0.2)], 1.1, 4.0, 0.25)
    i = int(0.07 * SR)
    n = min(len(b), len(a) - i)
    a[i:i + n] += b[:n]
    return a


def error():
    a = _bell([(659.3, 1.0)], 0.18, 14, 0.3)
    b = _bell([(523.3, 1.0)], 0.25, 12, 0.3)
    y = np.zeros(int(0.42 * SR))
    y[:len(a)] += a
    i = int(0.14 * SR)
    y[i:i + len(b)] += b[:len(y) - i]
    return y


def shine():
    y = np.zeros(int(1.5 * SR))
    for i, f in enumerate((1760, 2093, 2637, 3520)):     # A-Moll-Arpeggio
        s = _bell([(f, 1.0)], 1.2, 4.5, 0.09)
        o = int(i * 0.055 * SR)
        y[o:o + len(s)] += s[:len(y) - o]
    return y


def hit():
    t = tt(0.22)
    y = lp(noise(0.22), 1800) * np.exp(-t * 35) * 0.8 + np.sin(2 * np.pi * np.cumsum(150 - 60 * t) / SR) * np.exp(-t * 22)
    return fade(np.tanh(y * 1.5) * 0.55)


def hit_bell():
    return _bell([(880, 1.0), (2200, 0.3)], 0.9, 5, 0.35)


def hit_pop():
    t = tt(0.14)
    f = 880 - 400 * t / 0.14
    return fade(np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 22) * 0.55)


SFX = {'whoosh': lambda: whoosh(0.5), 'whoosh_s': whoosh_s, 'impact': impact, 'impact_s': impact_s,
       'slam': slam, 'crackle': crackle, 'click': click, 'keyclick': keyclick, 'tick': tick,
       'pop': pop, 'lock': lock, 'explosion': explosion, 'ding': ding, 'error': error, 'hop': hop,
       'katana': katana, 'flutter': flutter, 'zoom': zoom, 'shine': shine, 'glitch': glitch,
       'swirl': swirl, 'launch': launch, 'hit': hit, 'hit_crit': hit_crit, 'hit_bell': hit_bell,
       'hit_pop': hit_pop, 'riser_s': riser_s, 'riser67': riser67}




# ---------------- Arrangement ----------------
# Akkordfolge Am – F – C – G (ein Akkord pro Takt)
PADCH = [[57, 60, 64, 69], [53, 57, 60, 64], [55, 60, 64, 67], [55, 59, 62, 67]]
ROOT = [33, 29, 36, 31]                       # A1, F1, C2, G1
LEADT = [[69, 72, 76, 81], [69, 72, 77, 81], [67, 72, 76, 79], [67, 71, 74, 79]]
# Melodie: 16tel-Schritt -> Index in LEADT (zwei Varianten im Wechsel)
PAT_A = {0: 3, 3: 2, 6: 1, 8: 2, 10: 1, 12: 0, 14: 1}
PAT_B = {0: 2, 2: 3, 4: 2, 7: 1, 10: 0, 12: 1, 14: 2}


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
    K, S, HO = kick(), snare(), hat(True)
    HC = [hat() for _ in range(4)]
    side = np.ones(N)
    kicks = []
    for s in range(210 * 4):
        b = s / 4
        st = s % 16
        t = T(b)
        sc = sec(b)
        bar = int(b // 4)
        full = sc in ('drop', 'groove', 'build3')
        # Kick (Halftime-Trap: 1 und "und" von 3) + Snare auf 3
        kick_steps = (0, 10) if sc == 'groove' else (0, 7, 10)
        if (full and st in kick_steps) or (sc == 'outro' and b < 200 and st in (0, 10)):
            put(drums, K, t, 0.9)
            kicks.append(t)
        if sc == 'build' and b < 70 and st % 4 == 0:
            put(drums, K, t, 0.7)
            kicks.append(t)
        if full and st == 8:
            put(drums, S, t, 0.75, 0.03)
        # Hi-Hats
        hg = 0
        if sc == 'intro' and b >= 8 and st % 4 == 2: hg = 0.18
        if sc == 'groove' and st % 2 == 0: hg = 0.2 if st % 4 == 2 else 0.12
        if sc in ('drop', 'build3') and st % 2 == 0: hg = 0.24 if st % 4 == 2 else 0.15
        if sc == 'break' and b >= 112 and st % 4 == 2: hg = 0.12
        if hg:
            put(drums, HC[s % 4], t, hg, 0.3 if st % 4 == 2 else -0.2)
        if sc == 'drop' and bar % 2 == 1 and st in (13, 14, 15):        # kleine Hi-Hat-Rolle
            for k in range(2):
                put(drums, HC[k], t + k * B / 8, 0.12, 0.25)
        if full and st == 14 and bar % 2 == 0:
            put(drums, HO, t, 0.12, -0.3)
        # Sub-Bass folgt dem Grundton
        if (full or (sc == 'outro' and b < 200)) and st in kick_steps:
            nxt = [k for k in kick_steps if k > st]
            d = T(((nxt[0] if nxt else 16) - st) / 4) + 0.03
            put(bass, sub(mf(ROOT[bar % 4] + 12), d), t, 0.85)
        # Lead-Melodie in den Drops
        if sc == 'drop':
            pat = PAT_A if bar % 2 == 0 else PAT_B
            if st in pat:
                f = mf(LEADT[bar % 4][pat[st]])
                put(mel, lead(f), t, 0.85, -0.12)
                put(mel, lead(f) * 0.35, t + T(0.75), 0.6, 0.45)     # Echo (punktierte Achtel)
        # Arpeggio im Intro, Break und leise im Groove
        if (sc == 'intro' and b >= 4) or sc in ('break', 'build2') or (sc == 'groove' and st % 4 == 0):
            if st % 2 == 0:
                notes = PADCH[bar % 4]
                m = notes[(s // 2) % 4] + 12
                g = 0.35 if sc == 'groove' else 0.55
                put(mel, pluck(mf(m)), t, g, 0.35 if (s // 2) % 2 else -0.35)
    # Flaechen
    for b0, b1, cut, g in ((0, 12.5, 1100, 1.0), (12, 22, 2200, 0.9), (22, 68, 1300, 0.55), (72, 104, 2200, 0.9),
                           (104, 124, 1500, 1.1), (124, 168, 2400, 0.9), (168, 196, 1300, 0.55), (196, 210, 1400, 1.0)):
        p = pad_section(b0, b1, PADCH, cut, g)
        put(mel, p, T(b0), 1.0, -0.2)
        put(mel, np.roll(p, int(0.015 * SR)), T(b0), 0.8, 0.6)
    # Riser, Rollen, Crashes, Booms
    for b0, b1 in ((8, 12), (68, 72), (120, 124), (192, 196)):
        put(fx, riser(T(b1 - b0)), T(b0), 0.45)
    for b0, b1 in ((10, 12), (70, 72), (122, 124)):
        put(fx, snare_roll(T(b1 - b0)), T(b0), 0.4)
    for b in (12, 72, 124, 196):
        put(fx, crash(), T(b), 0.55)
        put(fx, boom(), T(b), 0.6)
    # Sidechain: Flaechen/Melodie pumpen leicht mit der Kick
    for kt in kicks:
        i = int(kt * SR)
        n = min(int(0.32 * SR), N - i)
        e = 1 - 0.5 * np.exp(-np.arange(n) / SR * 11)
        side[i:i + n] = np.minimum(side[i:i + n], e)
    mel *= side[:, None]
    # einfacher Hall fuer die Melodie-Spur
    ir = np.random.default_rng(2).standard_normal(int(1.6 * SR)) * np.exp(-np.arange(int(1.6 * SR)) / SR * 3.2)
    ir = lp(ir, 5000, 63) * 0.02
    for ch in range(2):
        mel[:, ch] += fftconv(mel[:, ch], np.roll(ir, ch * 331)) * 0.9
    # Soundeffekte
    cache = {}
    for b, name, g, dk in sfx_events():
        if name == 'glitch':
            continue
        t = T(b)
        if name in ('whoosh', 'whoosh_s'):
            t -= 0.3
        sig = SFX[name]() if name in ('crackle', 'explosion', 'whoosh') else cache.setdefault(name, SFX[name]())
        pan = float(rng.uniform(-0.25, 0.25))
        put(sfx, sig, t, g * 0.8, pan)
        if dk:
            i = max(0, int(t * SR))
            n = min(len(sig), N - i)
            if n > 0:
                duck[i:i + n] = np.maximum(duck[i:i + n], np.abs(sig[:n]) * g)
    nb = N // 441
    blocks = duck[:nb * 441].reshape(nb, 441).max(axis=1)
    rel = math.exp(-1 / 20)
    env = np.zeros(nb)
    for i in range(nb):
        env[i] = max(blocks[i], env[i - 1] * rel if i else 0)
    env = np.concatenate([np.repeat(env, 441), np.zeros(N - nb * 441)])
    gain = 1 - 0.3 * np.clip(env * 2.0, 0, 1)
    music = drums * 0.8 + bass * 0.55 + mel * 1.15 + fx * 0.85
    music *= gain[:, None]
    music = master_eq(music)
    t = np.arange(N) / SR
    music *= (np.clip((DUR - t) / 4.0, 0, 1) ** 1.5)[:, None]
    mix = music * 0.9 + sfx * 0.8
    mix *= np.clip((DUR - t) / 0.3, 0, 1)[:, None]
    mix = np.tanh(mix / np.abs(mix).max() * 1.6)  # sanfter Limiter, lauter fuers Handy
    mix /= np.abs(mix).max() / 0.93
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
