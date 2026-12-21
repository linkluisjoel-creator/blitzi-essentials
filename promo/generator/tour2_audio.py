# Musik + Sound-Effekte für das große Vorstell-Video (tour2.py) -> tour2_audio.wav
# Gleiche Musik wie tour_audio.py, dazu Whoosh bei Kapitel-Karten, Klicks bei Menüs,
# Flattern bei Flügeln und Einschläge bei Kill-Animationen.
import sys, os, math, wave
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'video'))
sys.path.insert(0, HERE)  # im Projekt liegt audio.py im selben Ordner
import audio as A          # Instrumente/Helfer aus dem Promo-Video
import tour2 as V          # Zeitplan des Videos

SR = A.SR
DUR = V.DUR
N = int(DUR * SR)
BAR = V.INTRO - V.XF       # erster Takt endet genau, wenn die erste Aufnahme kommt
BAR /= 2                   # -> 2 Takte Intro
BEAT = BAR / 4
mf = A.mf

CHORDS = [[53, 57, 60, 64], [55, 59, 62, 67], [52, 55, 59, 64], [57, 60, 64, 69]]   # Fmaj7, G, Em7, Am
ROOTS = [29, 31, 28, 33]
ARP = [0, 2, 1, 3, 2, 1, 3, 2]


def chord(bar):
    return (bar // 2) % 4


def pad(t0, d, notes, cut=1400, g=1.0):
    n = int(d * SR)
    t = np.arange(n) / SR
    y = np.zeros(n)
    for m in notes:
        for det in (-0.004, 0.0, 0.004):
            y += A.osc(A.WT_SAW, mf(m) * (1 + det), n, (m * 0.21 + det * 40) % 1)
    y = A.fftconv(y, A.fir_lp(cut, 511))
    env = np.minimum(1, t / 0.4) * np.clip((d - t) / 0.5, 0, 1)
    return y * env * 0.03 * g


def soft_kick():
    t = A.tt(0.4)
    f = 52 + 70 * np.exp(-t * 28)
    y = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 7)
    return A.fade(np.tanh(y * 1.2) * 0.75)


def snap():
    t = A.tt(0.25)
    y = A.bp(A.noise(0.25), 1200, 7000, 127) * np.exp(-t * 26) * 0.5
    y += np.sin(2 * np.pi * 190 * t) * np.exp(-t * 30) * 0.25
    return A.fade(y * 0.55)


def build():
    music = np.zeros((N, 2))
    drums = np.zeros((N, 2))
    duck = np.zeros(N)
    bars = int(math.ceil(DUR / BAR)) + 1
    end_beat = V.OUTRO_START + 0.6          # Drums hören zum Outro auf
    K, SN, HC, HO = soft_kick(), snap(), A.hat(False), A.hat(True)
    for bar in range(bars):
        tb = bar * BAR
        if tb > DUR:
            break
        c = chord(bar)
        # Pad: pro 2 Takte ein Akkord (Filter öffnet sich nach dem Intro)
        if bar % 2 == 0:
            cut = 900 if tb < BAR * 2 else 1700
            A.put(music, pad(tb, BAR * 2 + 0.4, CHORDS[c], cut), tb, 1.0, 0.0)
        # Pluck-Arpeggio (8tel), leicht im Stereobild verteilt
        for k in range(8):
            ts = tb + k * BEAT / 2
            if ts > DUR - 1.0:
                break
            note = CHORDS[c][ARP[k] % 4] + 12
            g = 0.55 if tb >= BAR * 2 else 0.4
            A.put(music, A.pluck(mf(note), 0.5), ts, g, -0.35 if k % 2 else 0.35)
            A.put(music, A.pluck(mf(note), 0.5), ts + BEAT * 0.75, g * 0.22, 0.6 if k % 2 else -0.6)  # Echo
        if tb < BAR * 2 or tb >= end_beat:
            continue
        # Groove: Kick 1 & 3 (+ Auftakt), Snap 2 & 4, Hi-Hats in 8teln mit leichtem Swing
        for b in range(4):
            tbeat = tb + b * BEAT
            if b in (0, 2):
                A.put(drums, K, tbeat, 0.65)
                duck[int(tbeat * SR):int(tbeat * SR) + 10] = 1
                A.put(music, A.sub(mf(ROOTS[c]), BEAT * 1.8), tbeat, 0.3)
            if b in (1, 3):
                A.put(drums, SN, tbeat, 0.7)
            A.put(drums, HC, tbeat, 0.35, 0.2)
            A.put(drums, HO if b == 3 and bar % 4 == 3 else HC, tbeat + BEAT * 0.54, 0.22, -0.2)
        if bar % 8 == 7:   # kleiner Auftakt-Kick
            A.put(drums, K, tb + 3.5 * BEAT, 0.55)
    # leichtes Pumpen der Musik mit der Kick
    env = np.zeros(N)
    rel = math.exp(-1 / (0.18 * SR / 64))
    blocks = duck[: N // 64 * 64].reshape(-1, 64).max(axis=1)
    e = 0.0
    out = np.zeros(len(blocks))
    for i, v in enumerate(blocks):
        e = max(v, e * rel)
        out[i] = e
    env[: len(out) * 64] = np.repeat(out, 64)
    music *= (1 - 0.35 * env)[:, None]

    fx = np.zeros((N, 2))
    # Kapitel-Karten: Whoosh mit dem Wisch + kleiner Einschlag, wenn die Schrift steht
    for st, _ in V.CHAPTERS:
        A.put(fx, A.whoosh(0.5, 0.8), st + V.XF - 0.3, 0.32)
        A.put(fx, A.impact_s(), st + V.XF + 0.35, 0.22)
    # pro Aufnahme ein passender, leiser Effekt
    for st, kind, name in V.SHOT_EVENTS:
        hit = st + V.XF * 0.6
        if kind == 'ui':
            A.put(fx, A.click(), st + 0.2, 0.18, 0.15)
        elif kind == 'wing':
            A.put(fx, A.flutter(), st + 0.1, 0.30, -0.1)
        elif kind == 'game':
            A.put(fx, A.whoosh(0.35, 0.5), st, 0.12)
        elif kind == 'kill':
            A.put(fx, A.impact(0.8), hit, 0.34)
            if name in ('k_slash',):
                A.put(fx, A.katana(), hit - 0.05, 0.35)
            elif name in ('k_firework', 'k_confetti'):
                A.put(fx, A.crackle(), hit + 0.1, 0.25)
            elif name in ('k_ko', 'k_pillar', 'k_lightning'):
                A.put(fx, A.explosion(1.2), hit, 0.22)
            else:
                A.put(fx, A.shine(), hit + 0.05, 0.16)
        if name == '10_styles_key':
            A.put(fx, A.lock(), st + 0.7, 0.3)
        if name == 's4_game':
            A.put(fx, A.shine(), st + 0.2, 0.25)
    A.put(fx, A.shine(), 0.6, 0.35)
    A.put(fx, A.shine(), V.OUTRO_START + 0.2, 0.35)

    mix = music + drums * 0.8 + fx
    mix = A.master_eq(mix)
    t = np.arange(N) / SR
    mix *= np.clip(t / 0.8, 0, 1)[:, None] * np.clip((DUR - t) / 2.5, 0, 1)[:, None]
    mix = np.tanh(mix / np.abs(mix).max() * 1.5)
    mix /= np.abs(mix).max() / 0.9
    return mix


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'tour2_audio.wav'
    mix = build()
    with wave.open(out, 'wb') as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((mix * 32767).astype(np.int16).tobytes())
    print('ok', out, len(mix) / SR)
