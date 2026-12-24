/* Daten: Speicher auf dem Gerät, Texturen nachschlagen, Extras, Import und Export. */
const Packs = (() => {
  const { LIST, BY } = Art;
  let db = null; const mem = { projects: new Map(), kv: new Map() };
  const open = () => new Promise(ok => { try { const r = indexedDB.open('packstudio', 1); r.onupgradeneeded = () => { r.result.createObjectStore('projects', { keyPath: 'id' }); r.result.createObjectStore('kv'); }; r.onsuccess = () => { db = r.result; ok(); }; r.onerror = r.onblocked = () => ok(); } catch { ok(); } });
  const tx = (store, mode, fn) => new Promise((ok, no) => { const t = db.transaction(store, mode), r = fn(t.objectStore(store)); t.oncomplete = () => ok(r.result); t.onerror = t.onabort = () => no(t.error || Error('Speicher')); });
  const all = () => db ? tx('projects', 'readonly', s => s.getAll()) : Promise.resolve([...mem.projects.values()]);
  const save = p => { p.upd = Date.now(); if (!db) { mem.projects.set(p.id, p); return Promise.resolve(); } return tx('projects', 'readwrite', s => s.put(p)); };
  const del = id => db ? tx('projects', 'readwrite', s => s.delete(id)) : Promise.resolve(mem.projects.delete(id));
  const kvGet = k => db ? tx('kv', 'readonly', s => s.get(k)) : Promise.resolve(mem.kv.get(k));
  const kvSet = (k, v) => db ? tx('kv', 'readwrite', s => s.put(v, k)) : Promise.resolve(mem.kv.set(k, v));

  let orig = null; // {version, tex:{pfad:PNG-Bytes}, meta:{pfad:text}}
  const uuid = () => { const b = crypto.getRandomValues(new Uint8Array(16)); b[6] = b[6] & 15 | 64; b[8] = b[8] & 63 | 128; const h = [...b].map(v => v.toString(16).padStart(2, '0')).join(''); return [h.slice(0, 8), h.slice(8, 12), h.slice(12, 16), h.slice(16, 20), h.slice(20)].join('-'); };
  const create = (name, ed) => ({ id: uuid(), name, desc: '', ed, tex: {}, meta: {}, ops: {}, ex: {}, icon: null, ver: 0, u1: uuid(), u2: uuid(), upd: Date.now() });

  // ---------- Nachschlagen ----------
  const cache = new WeakMap(), artCache = new Map();
  const dec = b => { let t = cache.get(b); if (!t) { try { t = Fx.decode(b); } catch { t = Art.blank(16); } if (t.w * t.h <= 65536) cache.set(b, t); } return t; };
  const artTex = path => { let t = artCache.get(path); if (!t && BY.get(path)?.art) artCache.set(path, t = BY.get(path).art()); return t; };
  const baseTex = path => orig?.tex[path] ? dec(orig.tex[path]) : artTex(path);
  const get = (p, path) => p?.tex[path] ? dec(p.tex[path]) : baseTex(path);
  const paths = p => { const s = new Set(LIST.map(e => e.path)); if (orig) for (const k in orig.tex) s.add(k); for (const k in p.tex) s.add(k); return [...s]; };

  const EX = [
    { id: 'fire', name: 'Niedriges Feuer', desc: 'Du siehst mehr, wenn du brennst.', show: 'block/fire_0', test: p => /^block\/(soul_)?fire_[01]$/.test(p), fn: Fx.lowFire, also: ['block/fire_0', 'block/fire_1', 'block/soul_fire_0', 'block/soul_fire_1'] },
    { id: 'view', name: 'Freie Sicht', desc: 'Kein Kürbis-Rand und kein Schnee-Rand im Bild.', show: null, test: p => /^misc\/(pumpkinblur|powder_snow_outline)$/.test(p), fn: t => Art.blank(t.w, t.h), also: ['misc/pumpkinblur', 'misc/powder_snow_outline'] },
    { id: 'sword', name: 'Kurze Schwerter', desc: 'Kleinere Klinge, mehr Platz im Bild.', show: 'item/netherite_sword', test: p => /^item\/\w+_sword$/.test(p), fn: t => Fx.shrink(t, .74, 0, 1) },
    { id: 'totem', name: 'Kleines Totem', desc: 'Auch die Totem-Animation wird kleiner.', show: 'item/totem_of_undying', test: p => p === 'item/totem_of_undying', fn: t => Fx.shrink(t, .6) },
    { id: 'ore', name: 'Leuchtende Erze', desc: 'Heller Rand um jedes Erz, leichter zu finden.', show: 'block/deepslate_diamond_ore', test: p => /^block\/\w+_ore$/.test(p), fn: (t, path, p) => Fx.oreGlow(t, get(p, /deepslate/.test(path) ? 'block/deepslate' : /nether/.test(path) ? 'block/netherrack' : 'block/stone')) },
    { id: 'glass', name: 'Klares Glas', desc: 'Nur noch ein dünner Rahmen.', show: 'block/glass', test: p => /^block\/(\w+_stained_)?glass$/.test(p), fn: Fx.clearGlass },
    { id: 'hd', name: 'HD-Kanten', desc: 'Verdoppelt die Auflösung und glättet die Kanten.', show: 'item/diamond_sword', test: p => /^(item|block)\//.test(p), fn: Fx.hd, last: true },
  ];
  // mit Extras, so wie es im fertigen Pack aussieht
  const final = (p, path, t = get(p, path)) => { if (!t) return t; for (const e of EX) if (p.ex[e.id] && e.test(path) && !(e.last && (t.w > 128 || (!p.tex[path] && !EX.some(x => !x.last && p.ex[x.id] && x.test(path)))))) t = e.fn(t, path, p); return t; };
  const exported = p => { const s = new Set(Object.keys(p.tex)), A = [...new Set([...paths(p), ...EX.flatMap(e => e.also || [])])]; for (const e of EX) if (p.ex[e.id] && !e.last) for (const k of A) if (e.test(k)) s.add(k); return [...s]; };

  // ---------- Export ----------
  const enc = s => new TextEncoder().encode(s), txt = b => new TextDecoder().decode(b).replace(/^\uFEFF/, '');
  const fileName = p => (p.name.normalize('NFKD').replace(/[^\w\- ]+/g, '').trim().replace(/\s+/g, '_') || 'Mein_Pack');
  async function build(p, onP) {
    const list = exported(p), files = {}, B = p.ed === 'bedrock', skipped = []; let n = 0;
    for (const path of list) {
      const t = final(p, path); if (!t) continue;
      const own = p.tex[path], raw = own && get(p, path) === t ? own : Fx.encode(t);
      if (B) { const bed = BY.get(path)?.bed; if (bed) files['textures/' + bed + '.png'] = [raw, { level: 0 }]; else { skipped.push(path); continue; } }
      else {
        files['assets/minecraft/textures/' + path + '.png'] = [raw, { level: 0 }];
        const m = p.meta[path] || orig?.meta[path] || (t.h > t.w && BY.get(path)?.anim ? '{"animation":{}}' : null);
        if (m) files['assets/minecraft/textures/' + path + '.png.mcmeta'] = enc(m);
      }
      if (++n % 40 === 0) { onP?.(n / list.length); await new Promise(r => setTimeout(r)); }
    }
    const desc = p.desc || 'Gemacht mit Pack Studio', icon = p.icon;
    if (B) {
      const v = [1, 0, p.ver];
      files['manifest.json'] = enc(JSON.stringify({ format_version: 2, header: { name: p.name, description: desc, uuid: p.u1, version: v, min_engine_version: [1, 21, 0] }, modules: [{ type: 'resources', uuid: p.u2, version: v }] }, null, 2));
      if (icon) files['pack_icon.png'] = [icon, { level: 0 }];
    } else {
      files['pack.mcmeta'] = enc(JSON.stringify({ pack: { description: desc, pack_format: 34, supported_formats: [15, 999], min_format: 15, max_format: 999 } }, null, 2));
      if (icon) files['pack.png'] = [icon, { level: 0 }];
    }
    return { zip: fflate.zipSync(files), count: n, skipped, name: fileName(p) + (B ? '.mcpack' : '.zip') };
  }

  // ---------- Import ----------
  const unzip = b => new Promise((ok, no) => { try { ok(fflate.unzipSync(b, { filter: f => f.originalSize < 3e7 && /(\.png(\.mcmeta)?|pack\.mcmeta|manifest\.json|version\.json)$/i.test(f.name) })); } catch { no(Error('Diese Datei ist kein gültiges Pack (.zip, .mcpack oder .jar).')); } });
  async function readZip(bytes) { // → {kind:'orig'|'pack', ...}
    const f = await unzip(bytes), tex = {}, meta = {}; let name = '', desc = '', ed = 'java', icon = null, ver = '';
    const REV = new Map([...BY.values()].filter(e => e.bed).map(e => [e.bed, e.path]));
    let bad = 0;
    for (const k in f) {
      let m;
      if ((m = k.match(/(?:^|\/)assets\/minecraft\/textures\/(.+)\.png(\.mcmeta)?$/))) { if (m[2]) meta[m[1]] = txt(f[k]); else tex[m[1]] = f[k]; }
      else if ((m = k.match(/(?:^|\/)textures\/(.+)\.png$/)) && !/(^|\/)assets\//.test(k)) { const q = REV.get(m[1]); if (q) tex[q] = f[k]; ed = 'bedrock'; }
      else if (/(^|\/)pack(_icon)?\.png$/.test(k)) icon = f[k];
      else if (/(^|\/)pack\.mcmeta$/.test(k)) { try { const d = JSON.parse(txt(f[k])).pack.description; if (typeof d === 'string') desc = d; } catch { } }
      else if (/(^|\/)manifest\.json$/.test(k)) { try { const h = JSON.parse(txt(f[k])).header; name = String(h.name || ''); desc = String(h.description || ''); } catch { } }
      else if (k === 'version.json') { try { ver = String(JSON.parse(txt(f[k])).id || ''); } catch { } }
    }
    for (const k in tex) { try { if (f && tex[k].length < 26) throw 0; const b = tex[k]; if (b[0] !== 137) throw 0; tex[k] = b.slice(); } catch { delete tex[k]; bad++; } }
    if (!Object.keys(tex).length) throw Error('In dieser Datei sind keine passenden Texturen.');
    return { kind: ver && tex['item/diamond_sword'] ? 'orig' : 'pack', tex, meta, name, desc, ed, icon, version: ver, bad };
  }
  const setOrig = async o => {
    orig = o && { version: o.version, tex: o.tex, meta: o.meta }; await kvSet('orig', orig);
    for (const p of await all()) { if (rebase(p)) await save(p); }
  };
  // Nur mit Zaubern gefärbte Texturen auf die echten Originale übertragen; selbst Gemaltes bleibt, wie es ist
  const rebase = p => { let n = 0; for (const path in p.ops || {}) { if (!p.tex[path] || !orig?.tex[path]) continue; let t = dec(orig.tex[path]); for (const o of p.ops[path]) t = Fx.look(t, o.L, { ...o.o, path }); p.tex[path] = Fx.encode(t); if (orig.meta[path]) p.meta[path] = orig.meta[path]; n++; } return n; };
  const clientUrl = async id => { await versions(); return (await (await fetch(man.versions.find(v => v.id === id).url)).json()).downloads.client; };
  const MAN = 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json';
  let man = null;
  const versions = async () => { man ??= await (await fetch(MAN)).json(); return man.versions.filter(v => v.type === 'release').map(v => v.id); };
  async function fetchOrig(id, onP) {
    const d = await clientUrl(id), r = await fetch(d.url);
    if (!r.ok) throw Error('Mojang antwortet nicht (' + r.status + ').');
    const buf = new Uint8Array(d.size), rd = r.body.getReader(); let n = 0;
    for (; ;) { const { done, value } = await rd.read(); if (done) break; buf.set(value, n); n += value.length; onP(n / d.size); }
    if (n !== d.size) throw Error('Der Download wurde unterbrochen.');
    await setOrig({ ...await readZip(buf), version: id });
  }
  const init = async () => { await open(); try { orig = await kvGet('orig') || null; } catch { } };
  return { init, all, save, del, create, get, baseTex, final, paths, exported, EX, build, readZip, setOrig, versions, fetchOrig, kvGet, kvSet, get orig() { return orig; }, get persistent() { return !!db; } };
})();
