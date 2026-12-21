# Musik + Soundeffekte für das TikTok-Video (140 BPM, im Takt der Schnitte) -> tiktok_audio.wav
import sys, os, math, wave
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', 'video'))
sys.path.insert(0, HERE)  # im Projekt liegt audio.py im selben Ordner
import audio as A
import tiktok as V

SR = A.SR
B = V.B
DUR = V.DUR
N = int(DUR * SR)
T = lambda b: b * B
put, mf = A.put, A.mf


def section(b):
    if b < V.HOOK_END:
        return 'hook'
    if b < V.FEAT_END:
        return 'drop'
    if b < V.OUT2:
        return 'break'
    return 'end'


def build():
    drums, bass, mel, fx, sfx = (np.zeros((N, 2)) for _ in range(5))
    K, S, HO = A.kick(), A.snare(), A.hat(True)
    HC = [A.hat() for _ in range(4)]
    kicks = []
    for s in range(int(V.TOTAL_BEATS * 4)):
        b = s / 4
        st = s % 16
        t = T(b)
        sc = section(b)
        bar = int(b // 4)
        full = sc == 'drop' or (sc == 'end' and b < V.TOTAL_BEATS - 2)
        kick_steps = (0, 7, 10) if sc == 'drop' else (0, 10)
        if full and st in kick_steps:
            put(drums, K, t, 0.9)
            kicks.append(t)
        if full and st == 8:
            put(drums, S, t, 0.75, 0.03)
        if full and st % 2 == 0:
            put(drums, HC[s % 4], t, 0.24 if st % 4 == 2 else 0.15, 0.3 if st % 4 == 2 else -0.2)
        if sc == 'drop' and bar % 2 == 1 and st in (13, 14, 15):
            for k in range(2):
                put(drums, HC[k], t + k * B / 8, 0.12, 0.25)
        if full and st == 14 and bar % 2 == 0:
            put(drums, HO, t, 0.12, -0.3)
        if full and st in kick_steps:
            nxt = [k for k in kick_steps if k > st]
            d = T(((nxt[0] if nxt else 16) - st) / 4) + 0.03
            put(bass, A.sub(mf(A.ROOT[bar % 4] + 12), d), t, 0.85)
        # Lead-Melodie im Drop
        if sc == 'drop' and b >= V.LOGO_END - 4:
            pat = A.PAT_A if bar % 2 == 0 else A.PAT_B
            if st in pat:
                f = mf(A.LEADT[bar % 4][pat[st]])
                put(mel, A.lead(f), t, 0.8, -0.12)
                put(mel, A.lead(f) * 0.35, t + T(0.75), 0.6, 0.45)
        # Arpeggio im Hook und im Break
        if sc in ('hook', 'break') and st % 2 == 0:
            m = A.PADCH[bar % 4][(s // 2) % 4] + 12
            put(mel, A.pluck(mf(m)), t, 0.55, 0.35 if (s // 2) % 2 else -0.35)
    # Flächen
    for b0, b1, cut, g in ((0, V.HOOK_END + 0.5, 1000, 1.0), (V.HOOK_END, V.FEAT_END, 2200, 0.85),
                           (V.FEAT_END, V.OUT2 + 0.5, 1400, 1.1), (V.OUT2, V.TOTAL_BEATS, 1800, 0.9)):
        p = A.pad_section(b0, b1, A.PADCH, cut, g)
        put(mel, p, T(b0), 1.0, -0.2)
        put(mel, np.roll(p, int(0.015 * SR)), T(b0), 0.8, 0.6)
    # Hook: harte Akzente auf "DIESE MOD" / "HAT" / "ALLES."
    put(sfx, A.impact_s(), T(0), 0.9)
    put(sfx, A.impact_s(), T(2), 0.9)
    put(sfx, A.impact(1.0), T(4), 1.0)
    put(fx, A.riser(T(2)), T(4), 0.5)
    put(fx, A.snare_roll(T(1)), T(5), 0.45)
    # Drops: Crash + Boom
    for b in (V.HOOK_END, V.OUT2):
        put(fx, A.crash(), T(b), 0.6)
        put(fx, A.boom(), T(b), 0.7)
    put(fx, A.crash(), T(38), 0.45)
    put(fx, A.snare_roll(T(2)), T(36), 0.35)
    # Break "Alles in EINER Mod."
    put(sfx, A.impact_s(), T(V.FEAT_END), 0.9)
    put(sfx, A.impact(0.8), T(V.FEAT_END + 1), 0.9)
    put(fx, A.riser(T(2)), T(V.OUT2 - 2), 0.45)
    # Whoosh bei jedem Funktionswechsel
    for i in range(len(V.F)):
        put(sfx, A.whoosh(0.45, 0.6), T(V.LOGO_END + i * V.PER) - 0.22, 0.3, 0.2 if i % 2 else -0.2)
    put(sfx, A.shine(), T(V.HOOK_END) + 0.05, 0.4)
    put(sfx, A.shine(), T(V.OUT2) + 0.3, 0.4)
    # Sidechain
    side = np.ones(N)
    for kt in kicks:
        i = int(kt * SR)
        n = min(int(0.32 * SR), N - i)
        if n > 0:
            side[i:i + n] = np.minimum(side[i:i + n], 1 - 0.5 * np.exp(-np.arange(n) / SR * 11))
    mel *= side[:, None]
    ir = np.random.default_rng(2).standard_normal(int(1.4 * SR)) * np.exp(-np.arange(int(1.4 * SR)) / SR * 3.4)
    ir = A.lp(ir, 5000, 63) * 0.02
    for ch in range(2):
        mel[:, ch] += A.fftconv(mel[:, ch], np.roll(ir, ch * 331)) * 0.8
    music = drums * 0.8 + bass * 0.5 + mel * 1.15 + fx * 0.85
    music = A.master_eq(music)
    mix = music * 0.9 + sfx * 0.75
    t = np.arange(N) / SR
    mix *= np.clip((DUR - t) / 0.6, 0, 1)[:, None]
    mix = np.tanh(mix / np.abs(mix).max() * 1.7)
    mix /= np.abs(mix).max() / 0.93
    return mix


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'tiktok_audio.wav'
    mix = build()
    with wave.open(out, 'wb') as w:
        w.setnchannels(2)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((mix * 32767).astype(np.int16).tobytes())
    print('ok', out, len(mix) / SR)
