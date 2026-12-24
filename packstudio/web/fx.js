/* Bildfunktionen: umfärben, Effekte, PNG lesen/schreiben (verlustfrei). */
const Fx = (() => {
  const { blank } = Art;
  const clone = t => ({ w: t.w, h: t.h, px: new Uint8ClampedArray(t.px) });
  const clamp = (v, a, b) => v < a ? a : v > b ? b : v;
  const toHex = c => '#' + [c[0], c[1], c[2]].map(v => Math.round(v).toString(16).padStart(2, '0')).join('');
  const fromHex = s => Art.hex(s.replace('#', ''));
  const mix = (a, b, k) => a.map((v, i) => v + (b[i] - v) * k);
  function rgb2hsv(r, g, b) {
    const M = Math.max(r, g, b), d = M - Math.min(r, g, b); let h = 0;
    if (d) h = M === r ? ((g - b) / d + 6) % 6 : M === g ? (b - r) / d + 2 : (r - g) / d + 4;
    return [h * 60, M ? d / M : 0, M / 255];
  }
  function hsv2rgb(h, s, v) {
    const f = n => { const k = (n + h / 60) % 6; return 255 * (v - v * s * Math.max(0, Math.min(k, 4 - k, 1))); };
    return [f(5), f(3), f(1)];
  }
  // Looks: Farbverläufe von dunkel nach hell
  const LOOKS = [
    ['Kirschblüte', ['3b1028', 'a63368', 'f07fae', 'ffbfd6', 'fff4f8']],
    ['Eis', ['0c2546', '2f7ec2', '7cc8f2', 'c4ecff', 'ffffff']],
    ['Lava', ['2b0504', '9c1a06', 'f25a0c', 'ffb52b', 'fff6bf']],
    ['Smaragd', ['04261a', '0b7a4b', '22c97a', '86f5b4', 'eafff2']],
    ['Galaxie', ['0d0726', '41209a', '8a45ea', 'e07cf5', 'e8f7ff']],
    ['Blut', ['1c0205', '6e0713', 'bd1024', 'ee4a4a', 'ffc6bd']],
    ['Königsgold', ['3b1d04', 'a5640c', 'eba91c', 'ffdf62', 'fffbdc']],
    ['Ozean', ['031d2e', '08608a', '12a5b8', '6be3d6', 'effff5']],
    ['Gift', ['122604', '3f7a08', '8fce12', 'd6f748', 'fcffd4']],
    ['Schatten', ['050507', '17171d', '30303a', '55556a', 'a4a4bf']],
    ['Schnee', ['5b6b80', '9fb0c4', 'd3dfea', 'f0f6fb', 'ffffff']],
    ['Regenbogen', null],
  ].map(([name, r]) => ({ name, ramp: r && r.map(Art.hex) }));
  LOOKS.unshift({ name: 'Realistisch', real: true });
  const rampOf = c => [mix(c, [0, 0, 0], .8), mix(c, [0, 0, 0], .42), c, mix(c, [255, 255, 255], .45), mix(c, [255, 255, 255], .86)];

  // Holzgriffe erkennen (Vorlagen und Originale), damit nur Klinge/Kopf gefärbt wird
  const STICK = new Set(['2a1b0c', '5e421f', '8a6531', '493615', '281e0b', '684e1e', '896727'].map(h => parseInt(h, 16)));
  const HAS_STICK = /item\/(?!golden_(apple|carrot)).*_(sword|axe|pickaxe|shovel|hoe|spear)$|item\/(mace|arrow|bow|bow_.*|crossbow.*)$/;
  const isStick = (path, r, g, b) => {
    if (!HAS_STICK.test(path) || /wooden_/.test(path)) return false;
    if (STICK.has(r << 16 | g << 8 | b)) return true;
    if (/golden_|copper_/.test(path)) return false;
    const [h, s, v] = rgb2hsv(r, g, b); return h > 22 && h < 50 && s > .38 && v < .66;
  };

  function look(t, L, o = {}) { // o: strength 0..1, keepWood, path
    if (L.real) return real(t, o.path, o.strength ?? 1);
    const out = clone(t), p = out.px, k = o.strength ?? 1; let lo = 255, hi = 0; const skip = new Uint8Array(t.w * t.h);
    for (let i = 0, n = 0; i < p.length; i += 4, n++) {
      if (!p[i + 3] || (o.keepWood && isStick(o.path || '', p[i], p[i + 1], p[i + 2]))) { skip[n] = 1; continue; }
      const l = p[i] * .3 + p[i + 1] * .55 + p[i + 2] * .15; if (l < lo) lo = l; if (l > hi) hi = l;
    }
    // flache Bilder (z. B. Beton) nicht künstlich aufreißen
    const span = Math.max(hi - lo, 110), mid = (lo + hi) / 2, a = hi - lo > 110 ? lo : mid - span * (.22 + .56 * mid / 255);
    const fh = t.h > t.w ? t.w : t.h;
    for (let i = 0, n = 0; i < p.length; i += 4, n++) {
      if (skip[n]) continue;
      const l = clamp((p[i] * .3 + p[i + 1] * .55 + p[i + 2] * .15 - a) / span, 0, 1); let c;
      if (L.ramp) { const q = l * 4, j = Math.min(3, q | 0); c = mix(L.ramp[j], L.ramp[j + 1], q - j); }
      else { const x = n % t.w, y = ((n / t.w) | 0) % fh; c = hsv2rgb(((x / t.w + y / fh) * 200 + 340) % 360, l > .75 ? 1 - (l - .75) * 2.6 : .78, .22 + Math.min(.78, l * 1.1)); }
      for (let j = 0; j < 3; j++) p[i + j] += (c[j] - p[i + j]) * k;
    }
    return out;
  }
  function adjust(t, dh, ds, dv, dc = 0) { // Grad, -1..1, -1..1, Kontrast -1..1
    const out = clone(t), p = out.px;
    for (let i = 0; i < p.length; i += 4) {
      if (!p[i + 3]) continue;
      let [h, s, v] = rgb2hsv(p[i], p[i + 1], p[i + 2]);
      s = ds > 0 ? s + (1 - s) * ds * (s > .04 ? 1 : 0) : s * (1 + ds);
      v = dv > 0 ? v + (1 - v) * dv * .8 : v * (1 + dv * .8);
      v = clamp(.5 + (v - .5) * (1 + dc), 0, 1);
      const c = hsv2rgb((h + dh + 360) % 360, s, v); p[i] = c[0]; p[i + 1] = c[1]; p[i + 2] = c[2];
    }
    return out;
  }
  const frameH = t => t.h > t.w && t.h % t.w === 0 ? t.w : t.h; // Animation = Bilder untereinander
  const perFrame = (t, fn, ow = t.w, oh) => { // fn(quelle(x,y), x, y) je Bild
    const fh = frameH(t), n = t.h / fh, H = oh || fh, out = blank(ow, H * n), none = [0, 0, 0, 0];
    for (let f = 0; f < n; f++) {
      const src = (x, y) => { x |= 0; if (x < 0 || y < 0 || x >= t.w || y >= fh) return none; const i = ((f * fh + (y | 0)) * t.w + x) * 4; return [t.px[i], t.px[i + 1], t.px[i + 2], t.px[i + 3]]; };
      for (let y = 0; y < H; y++) for (let x = 0; x < ow; x++) { const c = fn(src, x, y); if (c) out.px.set(c, ((f * H + y) * ow + x) * 4); }
    }
    return out;
  };
  const flipX = t => perFrame(t, (s, x, y) => s(t.w - 1 - x, y));
  const flipY = t => { const h = frameH(t); return perFrame(t, (s, x, y) => s(x, h - 1 - y)); };
  const rotate = t => frameH(t) === t.w ? perFrame(t, (s, x, y) => s(y, t.w - 1 - x)) : t;
  const shift = (t, dx, dy) => { const h = frameH(t); return perFrame(t, (s, x, y) => s((x - dx + t.w) % t.w, (y - dy + h) % h)); };
  const outline = (t, c) => perFrame(t, (s, x, y) => { const p = s(x, y); if (p[3] > 40) return p; const u = Math.max(1, Math.round(t.w / 16)); return s(x - u, y)[3] > 40 || s(x + u, y)[3] > 40 || s(x, y - u)[3] > 40 || s(x, y + u)[3] > 40 ? [...c, 255] : p; });
  const shrink = (t, k, ax = .5, ay = .5) => { const h = frameH(t); return perFrame(t, (s, x, y) => s(Math.floor((x + .5 - t.w * ax) / k + t.w * ax), Math.floor((y + .5 - h * ay) / k + h * ay))); };
  const shade = t => { const h = frameH(t); return perFrame(t, (s, x, y) => { const p = s(x, y); if (!p[3]) return p; const u = Math.max(1, t.w >> 4), a = !s(x - u, y)[3] || !s(x, y - u)[3], b = !s(x + u, y)[3] || !s(x, y + u)[3], k = (a ? .28 : 0) - (b ? .34 : 0) + (.5 - (x / t.w + y / h) / 2) * .4; return [...p.slice(0, 3).map(v => k > 0 ? v + (255 - v) * k : v * (1 + k)), p[3]]; }); };
  const sparkle = t => { const o = clone(t), fh = frameH(t), n = t.h / fh, u = Math.max(1, t.w >> 4), pts = []; let s = 5; for (let i = 0; i < 400 && pts.length < 7; i++) { s = (s * 1103515245 + 12345) % 2147483648; const x = Math.floor(s / 7) % t.w, y = Math.floor(s / 7919) % fh; if (t.px[(y * t.w + x) * 4 + 3] > 200 && pts.every(p => Math.hypot(p[0] - x, p[1] - y) > 3 * u)) pts.push([x, y]); } for (let f = 0; f < n; f++) pts.forEach(([x, y], i) => { const set = (a, b, k) => { if (a < 0 || b < 0 || a >= t.w || b >= fh) return; const j = ((f * fh + b) * t.w + a) * 4; if (o.px[j + 3]) for (let q = 0; q < 3; q++) o.px[j + q] += (255 - o.px[j + q]) * k; }; set(x, y, 1); if (i % 2) [[u, 0], [-u, 0], [0, u], [0, -u]].forEach(d => set(x + d[0], y + d[1], .5)); }); return o; };
  const grain = t => { const o = clone(t); let s = 9; for (let i = 0; i < o.px.length; i += 4) { s = (s * 1103515245 + 12345) % 2147483648; const k = (s / 2147483648 - .5) * 34; for (let j = 0; j < 3; j++) o.px[i + j] += k; } return o; };
  // Doppelte Auflösung mit weichen Kanten (Scale2x)
  const hd = t => { const eq = (a, b) => a[3] === b[3] && (a[3] === 0 || Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]) < 12); const H0 = frameH(t); return perFrame(t, (s0, X, Y) => { const s = (a, b) => s0(clamp(a, 0, t.w - 1), clamp(b, 0, H0 - 1)), x = X >> 1, y = Y >> 1, P = s(x, y), A = s(x, y - 1), B = s(x + 1, y), C = s(x - 1, y), D = s(x, y + 1); if (X & 1) return Y & 1 ? (eq(B, D) && !eq(B, A) && !eq(D, C) ? D : P) : (eq(A, B) && !eq(A, C) && !eq(B, D) ? B : P); return Y & 1 ? (eq(D, C) && !eq(D, B) && !eq(C, A) ? C : P) : (eq(C, A) && !eq(C, D) && !eq(A, B) ? A : P); }, t.w * 2, frameH(t) * 2); };
  const down = t => { const h = frameH(t); return t.w < 2 || h < 2 ? t : perFrame(t, (s, x, y) => s(x * 2, y * 2), t.w >> 1, h >> 1); };

  // Extras
  const lowFire = t => { const h = frameH(t), d = Math.round(h * .55); return perFrame(t, (s, x, y) => s(x, y - d)); };
  const oreGlow = (t, stoneT) => { // heller Rand um bunte/abweichende Pixel
    const k = t.w / stoneT.w, diff = new Uint8Array(t.w * t.h);
    let m = [0, 0, 0], n = 0; for (let i = 0; i < stoneT.px.length; i += 4) { for (let j = 0; j < 3; j++) m[j] += stoneT.px[i + j]; n++; } m = m.map(v => v / n);
    let sum = [0, 0, 0], c = 0;
    for (let i = 0, q = 0; i < t.px.length; i += 4, q++) { const p = t.px, sat = Math.max(p[i], p[i + 1], p[i + 2]) - Math.min(p[i], p[i + 1], p[i + 2]), d = Math.abs(p[i] - m[0]) + Math.abs(p[i + 1] - m[1]) + Math.abs(p[i + 2] - m[2]); if (sat > 38 || d > 150) { diff[q] = 1; if (p[i] + p[i + 1] + p[i + 2] > 150) { for (let j = 0; j < 3; j++) sum[j] += p[i + j]; c++; } } }
    if (!c) return t; const [h, s] = rgb2hsv(...sum.map(v => v / c)), col = hsv2rgb(h, Math.min(1, s * 1.15), 1), o = clone(t), u = Math.max(1, Math.round(k));
    for (let y = 0; y < t.h; y++) for (let x = 0; x < t.w; x++) { if (diff[y * t.w + x]) continue; if ([[u, 0], [-u, 0], [0, u], [0, -u]].some(([a, b]) => { const X = x + a, Y = y + b; return X >= 0 && Y >= 0 && X < t.w && Y < t.h && diff[Y * t.w + X]; })) o.px.set([...col, 255], (y * t.w + x) * 4); }
    return o;
  };
  const clearGlass = t => perFrame(t, (s, x, y) => { const h = frameH(t), u = Math.max(1, t.w >> 4), p = s(x, y), e = x < u || y < u || x >= t.w - u || y >= h - u; return e ? p : [0, 0, 0, 0]; });

  // ---------- Realistisch: 64er-Auflösung mit Tiefe, Licht und feiner Struktur ----------
  const hash = (x, y, s) => { let h = Math.imul(x, 374761393) ^ Math.imul(y, 668265263) ^ Math.imul(s, 1274126177); h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967296; };
  const vnoise = (x, y, px, py, s) => { const i = Math.floor(x), j = Math.floor(y), f = x - i, g = y - j, u = f * f * (3 - 2 * f), v = g * g * (3 - 2 * g), m = (a, n) => ((a % n) + n) % n, H = (a, b) => hash(m(a, px), m(b, py), s); return (H(i, j) * (1 - u) + H(i + 1, j) * u) * (1 - v) + (H(i, j + 1) * (1 - u) + H(i + 1, j + 1) * u) * v; };
  function real(t, path = '', k = 1) {
    const fh0 = frameH(t); if (t.w > 32 && !/^entity/.test(path) || t.w > 64 || /^gui|glass/.test(path)) return t;
    const block = /^block\//.test(path) && !/cobweb|sapling|flower|_pane|fire/.test(path);
    let up = t; const want = /^entity/.test(path) ? t.w * 2 : 64; if (block) while (up.w < want) up = hd(up); else { const q = Math.round(want / up.w); if (q > 1) up = perFrame(t, (s, x, y) => s(x / q, y / q), t.w * q, fh0 * q); } // Items behalten ihre Pixelform
    const w = up.w, h = frameH(up), n = up.h / h, sc = w / (t.w || 16), out = clone(up);
    const kind = /planks|chest|barrel|stripped/.test(path) ? 'h' : /_log|_wood|_stem/.test(path) && !/_top/.test(path) ? 'v' : /wool|carpet/.test(path) ? 'wool' : /(diamond|gold|iron|emerald|netherite|copper)_block|concrete$/.test(path) ? 'metal' : 'stone';
    const metal = !block && /sword|axe|pickaxe|shovel|hoe|ingot|mace|trident|helmet|chestplate|leggings|boots|equipment|spear|totem|crossbow/.test(path);
    for (let f = 0; f < n; f++) {
      const o = f * h * w * 4, P = up.px, N = w * h, L = new Float32Array(N), A = new Uint8Array(N), C = new Float32Array(N * 3);
      const id = (x, y) => block ? ((y + h) % h) * w + (x + w) % w : clamp(y, 0, h - 1) * w + clamp(x, 0, w - 1);
      for (let i = 0; i < N; i++) A[i] = P[o + i * 4 + 3] > 40 ? 1 : 0;
      // Farben sanft verlaufen lassen, Kanten zwischen sehr verschiedenen Farben bleiben
      const R = Math.max(1, Math.round(sc * (block ? .6 : .3)));
      for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        const i = y * w + x; if (!A[i]) continue; const p = o + i * 4; let r = 0, g = 0, b = 0, q = 0;
        for (let v = -R; v <= R; v++) for (let u = -R; u <= R; u++) { if (!block && (x + u < 0 || y + v < 0 || x + u >= w || y + v >= h)) continue; const j = id(x + u, y + v); if (!A[j]) continue; const e = o + j * 4, d = Math.abs(P[e] - P[p]) + Math.abs(P[e + 1] - P[p + 1]) + Math.abs(P[e + 2] - P[p + 2]), z = Math.exp(-(u * u + v * v) / (R * R) - d / 170); r += P[e] * z; g += P[e + 1] * z; b += P[e + 2] * z; q += z; }
        C[i * 3] = r / q; C[i * 3 + 1] = g / q; C[i * 3 + 2] = b / q;
      }
      // Höhenkarte
      const D = new Float32Array(N); if (!block) { D.fill(99); for (let i = 0; i < N; i++) if (!A[i]) D[i] = 0; const rel = (x, y, a) => { const i = y * w + x; for (const [u, v, c] of a) { const X = x + u, Y = y + v, e = X < 0 || Y < 0 || X >= w || Y >= h ? 0 : D[Y * w + X]; if (e + c < D[i]) D[i] = e + c; } }; for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) rel(x, y, [[-1, 0, 1], [0, -1, 1], [-1, -1, 1.4], [1, -1, 1.4]]); for (let y = h - 1; y >= 0; y--) for (let x = w - 1; x >= 0; x--) rel(x, y, [[1, 0, 1], [0, 1, 1], [1, 1, 1.4], [-1, 1, 1.4]]); }
      const G = new Float32Array(N);
      for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        const i = y * w + x; if (!A[i]) continue; const l = C[i * 3] * .3 + C[i * 3 + 1] * .55 + C[i * 3 + 2] * .15, fx = x / w, fy = y / h, vn = (a, b, s) => vnoise(fx * a, fy * b, a, b, s) - .5; let g;
        if (kind === 'h') g = vn(4, 32, 3) * .8 + vn(8, 64, 5) * .5; else if (kind === 'v') g = vn(20, 3, 3) * 1.1 + vn(48, 8, 5) * .6; else if (kind === 'wool') g = Math.sin((x + y) * 1.57) * .22 + Math.sin((x - y) * 1.57) * .22 + vn(32, 32, 7) * .6; else if (kind === 'metal') g = vn(4, 4, 3) * .25 + vn(6, 64, 9) * .12; else g = vn(8, 8, 3) * .9 + vn(16, 16, 5) * .6 + vn(32, 32, 7) * .4;
        if (!block) { const wood = isStick(path, P[o + i * 4], P[o + i * 4 + 1], P[o + i * 4 + 2]); g = wood ? (vnoise((x + y) / 14, (x - y) / 1.7, 99, 99, 4) - .5) * 1.5 : metal ? (vnoise((x - y) / 1.4, (x + y) / 22, 99, 99, 6) - .5) * .45 : (vnoise(x / 5, y / 5, 99, 99, 2) - .5) * .8; }
        G[i] = g; L[i] = l / 255 * (block ? 5.2 : 3) + g * (block ? 1.05 : .5) + (block ? 0 : Math.sqrt(Math.min(D[i], sc) / sc) * 1.5);
      }
      for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        const i = y * w + x, p = o + i * 4; if (!A[i]) continue; const at = (a, b) => { const j = id(a, b); return A[j] ? L[j] : L[i] - (block ? 0 : 1); };
        const nx = (at(x - 1, y) - at(x + 1, y)) * .9, ny = (at(x, y - 1) - at(x, y + 1)) * .9, q = 1 / Math.hypot(nx, ny, 1), df = (-nx * .5 - ny * .62 + .62) * q, hz = Math.max(0, (-nx * .3 - ny * .38 + .87) * q), sp = Math.pow(hz, metal || kind === 'metal' ? 26 : 9) * (metal || kind === 'metal' ? .34 : .05);
        const lt = clamp(.56 + df * .72, .4, 1.45), gr = 1 + G[i] * (block ? .2 : .12);
        for (let j = 0; j < 3; j++) { const c = clamp(C[i * 3 + j] * lt * gr + 255 * sp, 0, 255); out.px[p + j] = P[p + j] + (c - P[p + j]) * k; }
      }
    }
    return out;
  }

  // ---------- PNG ----------
  const TAB = (() => { const t = new Uint32Array(256); for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
  const crc = b => { let c = ~0; for (let i = 0; i < b.length; i++) c = TAB[(c ^ b[i]) & 255] ^ (c >>> 8); return ~c >>> 0; };
  function encode(t) {
    const raw = new Uint8Array((t.w * 4 + 1) * t.h);
    for (let y = 0; y < t.h; y++) raw.set(t.px.subarray(y * t.w * 4, (y + 1) * t.w * 4), y * (t.w * 4 + 1) + 1);
    const chunk = (type, d) => { const b = new Uint8Array(d.length + 12), v = new DataView(b.buffer); v.setUint32(0, d.length); for (let i = 0; i < 4; i++) b[4 + i] = type.charCodeAt(i); b.set(d, 8); v.setUint32(8 + d.length, crc(b.subarray(4, 8 + d.length))); return b; };
    const ih = new Uint8Array(13), v = new DataView(ih.buffer); v.setUint32(0, t.w); v.setUint32(4, t.h); ih[8] = 8; ih[9] = 6;
    const parts = [new Uint8Array([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ih), chunk('IDAT', fflate.zlibSync(raw, { level: 6 })), chunk('IEND', new Uint8Array(0))];
    const out = new Uint8Array(parts.reduce((a, p) => a + p.length, 0)); let o = 0; parts.forEach(p => { out.set(p, o); o += p.length; }); return out;
  }
  function decode(b) {
    const v = new DataView(b.buffer, b.byteOffset, b.byteLength); if (b[0] !== 137 || b[1] !== 80) throw Error('kein PNG');
    let o = 8, w, h, bd, ct, pal, trns; const idat = [];
    while (o + 8 <= b.length) {
      const n = v.getUint32(o), ty = String.fromCharCode(...b.subarray(o + 4, o + 8)), d = b.subarray(o + 8, o + 8 + n);
      if (ty === 'IHDR') { w = v.getUint32(o + 8); h = v.getUint32(o + 12); bd = d[8]; ct = d[9]; if (d[12]) throw Error('interlaced'); if (w * h > 1 << 24) throw Error('zu groß'); }
      else if (ty === 'PLTE') pal = d; else if (ty === 'tRNS') trns = d; else if (ty === 'IDAT') idat.push(d); else if (ty === 'IEND') break;
      o += n + 12;
    }
    const z = new Uint8Array(idat.reduce((a, p) => a + p.length, 0)); let q = 0; idat.forEach(p => { z.set(p, q); q += p.length; });
    const raw = fflate.unzlibSync(z), ch = { 0: 1, 2: 3, 3: 1, 4: 2, 6: 4 }[ct], bpp = Math.max(1, ch * bd >> 3), rb = Math.ceil(w * ch * bd / 8), t = blank(w, h);
    let prev = new Uint8Array(rb);
    for (let y = 0; y < h; y++) {
      const f = raw[y * (rb + 1)], r = raw.subarray(y * (rb + 1) + 1, (y + 1) * (rb + 1));
      for (let i = 0; i < rb; i++) {
        const a = i >= bpp ? r[i - bpp] : 0, u = prev[i], c = i >= bpp ? prev[i - bpp] : 0;
        if (f === 1) r[i] += a; else if (f === 2) r[i] += u; else if (f === 3) r[i] += (a + u) >> 1;
        else if (f === 4) { const p = a + u - c, pa = Math.abs(p - a), pb = Math.abs(p - u), pc = Math.abs(p - c); r[i] += pa <= pb && pa <= pc ? a : pb <= pc ? u : c; }
      }
      prev = r;
      const s = i => bd === 8 ? r[i] : bd === 16 ? r[i * 2] : (r[i * bd >> 3] >> (8 - bd - i * bd % 8)) & ((1 << bd) - 1), mx = bd < 8 ? 255 / ((1 << bd) - 1) : 1;
      for (let x = 0; x < w; x++) {
        const i = (y * w + x) * 4, p = t.px; p[i + 3] = 255;
        if (ct === 3) { const k = s(x); p[i] = pal[k * 3]; p[i + 1] = pal[k * 3 + 1]; p[i + 2] = pal[k * 3 + 2]; if (trns && k < trns.length) p[i + 3] = trns[k]; }
        else if (ct === 0 || ct === 4) { const g = s(x * ch); p[i] = p[i + 1] = p[i + 2] = g * mx; if (ct === 4) p[i + 3] = s(x * ch + 1); else if (trns && g === (bd === 16 ? trns[0] : trns[1])) p[i + 3] = 0; }
        else { p[i] = s(x * ch); p[i + 1] = s(x * ch + 1); p[i + 2] = s(x * ch + 2); if (ct === 6) p[i + 3] = s(x * 4 + 3); else if (trns && [0, 1, 2].every(j => p[i + j] === trns[j * 2 + (bd === 16 ? 0 : 1)])) p[i + 3] = 0; }
      }
    }
    return t;
  }

  // ---------- Vorschau ----------
  const canvas = (t, frame = 0) => { const h = frameH(t), c = document.createElement('canvas'); c.width = t.w; c.height = h; c.getContext('2d').putImageData(new ImageData(new Uint8ClampedArray(t.px.subarray(frame * h * t.w * 4, (frame + 1) * h * t.w * 4)), t.w, h), 0, 0); return c; };
  const lit = (t, k, tint) => { const o = clone(t); for (let i = 0; i < o.px.length; i += 4) for (let j = 0; j < 3; j++) o.px[i + j] *= k * (tint ? tint[j] / 255 : 1); return canvas(o); };
  const TINT = p => /grass_block_top$|(oak|jungle|acacia|dark_oak|mangrove)_leaves$|(short|tall)_grass|fern$|vine$/.test(p) ? [140, 207, 90] : null;
  function cube(g, ox, oy, s, top, side, k = {}) { // ox,oy = oberste Ecke (hinten)
    const ht = s * 1.16, face = (c, a, b, cc, d, e, f) => { g.setTransform(a / c.width, b / c.width, cc / c.height, d / c.height, e, f); g.drawImage(c, 0, 0); };
    g.save(); g.imageSmoothingEnabled = false;
    const m = g.getTransform(), F = m.a, X = v => m.a * v + m.e, Y = v => m.d * v + m.f;
    face(lit(top, 1, k.tint), s * F, s / 2 * F, -s * F, s / 2 * F, X(ox), Y(oy));
    face(lit(side, .8, k.sideTint), s * F, s / 2 * F, 0, ht * F, X(ox - s), Y(oy + s / 2));
    face(lit(side, .6, k.sideTint), s * F, -s / 2 * F, 0, ht * F, X(ox), Y(oy + s));
    g.restore();
  }
  function thick(g, t, x, y, size, depth = 5) { // Item mit Dicke, wie in der Hand
    g.save(); g.imageSmoothingEnabled = false; const d = lit(t, .5), f = canvas(t), u = size / 16 / depth * 1.3, r = f.height / f.width;
    for (let i = depth; i > 0; i--) g.drawImage(d, x + i * u, y + i * u * .45, size, size * r); g.drawImage(f, x, y, size, size * r); g.restore();
  }
  return { clone, clamp, toHex, fromHex, rgb2hsv, hsv2rgb, LOOKS, rampOf, look, adjust, frameH, flipX, flipY, rotate, shift, outline, shrink, shade, sparkle, grain, hd, real, down, lowFire, oreGlow, clearGlass, encode, decode, canvas, cube, thick, TINT, HAS_STICK };
})();
