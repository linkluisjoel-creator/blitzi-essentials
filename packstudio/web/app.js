/* Oberfläche von Pack Studio */
{
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const app = $('#app'), sheet = $('#sheet'), toastEl = $('#toast');
const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);

// Pixel-Symbole (12×12)
const IC = {
  eye: 'M3 2h6v1H3zM1 3h2v2H1zM9 3h2v2H9zM0 5h1v2H0zM11 5h1v2h-1zM1 7h2v2H1zM9 7h2v2H9zM3 9h6v1H3zM4 4h4v4H4z',
  back: 'M7 1h2v2H7zM5 3h2v2H5zM3 5h2v2H3zM5 7h2v2H5zM7 9h2v2H7z', close: 'M1 1h2v2H1zM9 1h2v2H9zM3 3h2v2H3zM7 3h2v2H7zM5 5h2v2H5zM3 7h2v2H3zM7 7h2v2H7zM1 9h2v2H1zM9 9h2v2H9z',
  wand: 'M1 9h2v2H1zM3 7h2v2H3zM5 5h2v2H5zM8 0h1v3H8zM7 1h3v1H7zM10 6h1v3h-1zM9 7h3v1H9zM2 1h1v3H2zM1 2h3v1H1z', grid: 'M1 1h4v4H1zM7 1h4v4H7zM1 7h4v4H1zM7 7h4v4H7z',
  plus: 'M5 1h2v10H5zM1 5h10v2H1z', star: 'M5 0h2v3H5zM4 3h4v1H4zM0 4h12v2H0zM2 6h8v2H2zM1 8h4v2H1zM7 8h4v2H7zM1 10h2v1H1zM9 10h2v1H9z', check: 'M9 2h2v2H9zM7 4h2v2H7zM5 6h2v2H5zM3 8h2v2H3zM1 6h2v2H1z',
  undo: 'M4 0h1v7H4zM3 1h1v5H3zM2 2h1v3H2zM1 3h1v1H1zM5 3h4v2H5zM9 4h2v5H9zM4 9h6v2H4z', redo: 'M7 0h1v7H7zM8 1h1v5H8zM9 2h1v3H9zM10 3h1v1h-1zM3 3h4v2H3zM1 4h2v5H1zM2 9h6v2H2z',
  pen: 'M8 0h2v1H8zM7 1h4v1H7zM6 2h6v1H6zM5 3h6v1H5zM4 4h6v1H4zM3 5h6v1H3zM2 6h6v1H2zM1 7h6v1H1zM0 8h5v1H0zM0 9h4v3H0z', erase: 'M6 1h4v1H6zM5 2h6v1H5zM4 3h8v2H4zM3 5h1v1H3zM5 5h6v1H5zM2 6h1v1H2zM6 6h4v1H6zM1 7h1v2H1zM7 7h2v1H7zM2 9h1v1H2zM6 8h2v1H6zM5 9h2v1H5zM3 10h9v1H3z',
  fill: 'M5 0h1v4H5zM4 2h1v1H4zM6 2h1v1H6zM3 3h1v1H3zM7 3h1v1H7zM2 4h7v1H2zM1 5h9v1H1zM2 6h7v1H2zM3 7h5v1H3zM4 8h3v1H4zM10 6h1v2h-1zM9 8h3v3H9z', pick: 'M9 0h2v1H9zM8 1h4v3H8zM6 3h2v2H6zM7 5h3v1H7zM5 5h2v1H5zM4 6h2v1H4zM3 7h2v1H3zM2 8h2v1H2zM1 9h2v2H1z',
  sun: 'M5 0h2v2H5zM5 10h2v2H5zM0 5h2v2H0zM10 5h2v2h-2zM4 3h4v1H4zM3 4h6v4H3zM4 8h4v1H4zM1 1h2v2H1zM9 1h2v2H9zM1 9h2v2H1zM9 9h2v2H9z', moon: 'M4 1h3v1H4zM3 2h3v1H3zM2 3h3v5H2zM3 8h4v1H3zM4 9h6v1H4zM5 10h4v1H5zM7 8h4v1H7z',
  mirror: 'M5 0h2v2H5zM5 3h2v2H5zM5 6h2v2H5zM5 9h2v2H5zM0 3h1v6H0zM1 4h1v4H1zM2 5h2v2H2zM11 3h1v6h-1zM10 4h1v4h-1zM8 5h2v2H8z', img: 'M0 1h12v1H0zM0 2h1v8H0zM11 2h1v8h-1zM0 10h12v1H0zM3 3h2v2H3zM7 5h2v1H7zM6 6h4v1H6zM2 7h9v1H2zM1 8h10v2H1z', trash: 'M4 0h4v1H4zM1 1h10v2H1zM2 4h8v7H2z', more: 'M1 5h2v2H1zM5 5h2v2H5zM9 5h2v2H9z',
};
const ic = n => `<svg class="i" viewBox="0 0 12 12" aria-hidden="true"><path d="${IC[n]}"/></svg>`;
let tt; const toast = m => { toastEl.textContent = m; toastEl.classList.add('on'); clearTimeout(tt); tt = setTimeout(() => toastEl.classList.remove('on'), 2600); };

// ---------- Zustand ----------
let P = null, tab = 'looks', cat = 'waffen', query = '', limit = 90, ed = null, hist = [];
const LK = { area: 'pvp', look: 0, strength: 100, wood: true, color: [255, 120, 170] };
const nat = window.Native; // Brücke der Android-App
const inClaude = !!window.claude || /claude/.test(location.hostname);

const TOK = { netherite: 'Netherit', diamond: 'Diamant', golden: 'Gold', gold: 'Gold', iron: 'Eisen', copper: 'Kupfer', stone: 'Stein', wooden: 'Holz', chainmail: 'Ketten', leather: 'Leder', sword: 'Schwert', axe: 'Axt', pickaxe: 'Spitzhacke', shovel: 'Schaufel', hoe: 'Hacke', spear: 'Speer', helmet: 'Helm', chestplate: 'Brustpanzer', leggings: 'Hose', boots: 'Stiefel', shield: 'Schild', bed: 'Bett', door: 'Tür', trapdoor: 'Falltür', planks: 'Bretter', log: 'Stamm', leaves: 'Blätter', oak: 'Eiche', spruce: 'Fichte', birch: 'Birke', cherry: 'Kirsche', jungle: 'Tropen', acacia: 'Akazie', dark: 'Dunkel', red: 'Rot', blue: 'Blau', green: 'Grün', white: 'Weiß', black: 'Schwarz', yellow: 'Gelb', pink: 'Rosa', purple: 'Lila', orange: 'Orange', brown: 'Braun', gray: 'Grau', light: 'Hell', glass: 'Glas', wool: 'Wolle', concrete: 'Beton', ore: 'Erz', block: 'Block', top: 'oben', side: 'Seite', bottom: 'unten', front: 'vorne', water: 'Wasser', lava: 'Lava', fire: 'Feuer', sand: 'Sand', bucket: 'Eimer', potion: 'Trank', egg: 'Ei', spawn: 'Spawn', apple: 'Apfel', fish: 'Fisch', humanoid: 'Körper', heart: 'Herz', food: 'Hunger', full: 'voll', half: 'halb', smithing: 'Schmiede', template: 'Vorlage', horse: 'Pferd', wolf: 'Wolf', cat: 'Katze', cow: 'Kuh', pig: 'Schwein', chest: 'Truhe', book: 'Buch', candle: 'Kerze', flower: 'Blume' };
const nameOf = path => Art.BY.get(path)?.name || (/humanoid(_leggings)?\/(\w+)$/.test(path) ? 'Rüstung am Körper ' + path.replace(/.*humanoid(_leggings)?\/(\w+)$/, (m, l, a) => (TOK[a] || a) + (l ? ' (Hose)' : '')) : path.split('/').pop().split('_').map(w => TOK[w] || w[0].toUpperCase() + w.slice(1)).join(' '));

const AREAS = [
  ['pvp', 'PvP-Items', p => /^item\/((netherite|diamond)_(sword|axe|spear)|mace|trident|bow(_.*)?|crossbow_.*|arrow|totem_of_undying|ender_pearl|golden_apple|end_crystal|experience_bottle|wind_charge|firework_rocket|elytra)$|^block\/(obsidian|crying_obsidian|respawn_anchor_.*|tnt_.*|cobweb)$|^entity\/end_crystal\/end_crystal$/.test(p)],
  ['diamond', 'Diamant-Set', p => /^item\/diamond(_(sword|axe|pickaxe|shovel|hoe|spear.*|helmet|chestplate|leggings|boots))?$|equipment\/humanoid(_leggings)?\/diamond$/.test(p)],
  ['netherite', 'Netherit-Set', p => /^item\/netherite_(sword|axe|pickaxe|shovel|hoe|spear.*|helmet|chestplate|leggings|boots|ingot)$|equipment\/humanoid(_leggings)?\/netherite$/.test(p)],
  ['gold', 'Gold-Set', p => /^item\/gold(en|_ingot)(_(sword|axe|pickaxe|shovel|hoe|spear.*|helmet|chestplate|leggings|boots))?$|equipment\/humanoid(_leggings)?\/gold$/.test(p)],
  ['iron', 'Eisen-Set', p => /^item\/iron_(sword|axe|pickaxe|shovel|hoe|spear.*|helmet|chestplate|leggings|boots|ingot)$|equipment\/humanoid(_leggings)?\/iron$/.test(p)],
  ['gear', 'Waffen & Rüstung', p => AREAS.some(a => (a[0] === 'tools' || a[0] === 'armor') && a[2](p))],
  ['tools', 'Alle Waffen & Werkzeuge', p => /^item\/(\w+_(sword|axe|pickaxe|shovel|hoe|spear.*)|mace|trident|bow(_.*)?|crossbow_.*|arrow)$/.test(p)],
  ['armor', 'Ganze Rüstung', p => /^item\/(?!turtle|wolf)\w+_(helmet|chestplate|leggings|boots)$|equipment\/humanoid(_leggings)?\/(?!turtle|leather)\w+$/.test(p)],
  ['ore', 'Erze', p => /^block\/\w+_ore$|^block\/ancient_debris/.test(p)],
  ['block', 'Alle Blöcke', p => /^block\//.test(p) && !/fire_[01]$|destroy_stage|debug/.test(p)],
  ['hud', 'Herzen & Hunger', p => /^gui\/sprites\/hud\/(heart|food|armor|air)/.test(p) && !/container|empty/.test(p)],
  ['all', 'Alles', p => /^(item|block)\/|equipment\/humanoid|hud\/(heart|food)/.test(p) && !/fire_[01]$|destroy_stage|debug|container|empty/.test(p)],
];
const areaPaths = id => { const f = AREAS.find(a => a[0] === id)[2]; return Packs.paths(P).filter(f); };
const curLook = () => LK.look === 'own' ? { name: 'Eigene Farbe', ramp: Fx.rampOf(LK.color) } : Fx.LOOKS[LK.look];
const applyLook = (t, path, L = curLook()) => Fx.look(t, L, { strength: LK.strength / 100, keepWood: LK.wood, path });

const SHELF = 'item/diamond_sword item/netherite_sword item/diamond_pickaxe item/netherite_axe item/bow item/mace item/trident item/crossbow_standby item/totem_of_undying item/golden_apple item/ender_pearl item/end_crystal item/diamond_chestplate item/netherite_helmet item/elytra item/diamond block/grass_block_side block/tnt_side block/diamond_ore block/obsidian block/cherry_leaves item/experience_bottle item/emerald item/cooked_beef'.split(' ');
// ---------- kleine Vorschauen ----------
// Wie im Inventar: Items flach, Blöcke als Würfel
function itemIcon(c, t, n) {
  if (!t) return; if (!/^block\/(?!cobweb|.*fire_)/.test(n) || Fx.frameH(t) !== t.w) return drawT(c, t);
  c.width = c.height = 96; const g = c.getContext('2d'), sib = (a, b) => { const p = n.replace(a, b); return p !== n && Packs.baseTex(p) ? Packs.get(P, p) : t; };
  Fx.cube(g, 48, 3, 41.5, /_side$/.test(n) ? sib(/_side$/, '_top') : /_log$/.test(n) ? sib(/$/, '_top') : t, /_top$/.test(n) ? sib(/_top$/, '_side') : t, { tint: Fx.TINT(n.replace('_side', '_top')), sideTint: /leaves/.test(n) ? Fx.TINT(n) : null });
}
const drawT = (c, t) => { if (!t) return; const s = Fx.canvas(t); c.width = s.width; c.height = s.height; c.getContext('2d').drawImage(s, 0, 0); };
const fillCanvases = root => $$('canvas[data-p]', root).forEach(c => itemIcon(c, Packs.final(P, c.dataset.p), c.dataset.p));
function diorama(c, p, icon) {
  const W = icon ? 128 : 1040, H = icon ? 128 : 590; c.width = W; c.height = H; const g = c.getContext('2d'), T = n => Packs.final(p, n);
  if (icon) { g.fillStyle = '#ff9dc0'; g.fillRect(0, 0, W, H); }
  const s = icon ? 21 : 74, ox = W / 2, oy = icon ? 42 : 200, at = (x, y, z) => [ox + (x - y) * s, oy + (x + y) * s / 2 - z * s * 1.16];
  const cube = (x, y, z, top, side = top) => { const [a, b] = at(x, y, z); Fx.cube(g, a, b - s * .0, s, T(top), T(side), { tint: Fx.TINT(top), sideTint: Fx.TINT(side) }); };
  const item = (n, x, y, z, k) => { const [a, b] = at(x, y, z), q = s * k; Fx.thick(g, T(n), a - q / 2, b + s / 2 - q, q, 5); };
  const G = 'block/grass_block_', big = !icon;
  for (let y = 0; y < 3; y++) for (let x = 0; x < 3; x++) cube(x, y, 0, G + 'top', G + 'side');
  if (big) { cube(3, 0, 0, 'block/deepslate_diamond_ore'); cube(3, 1, 0, 'block/deepslate_emerald_ore'); cube(0, 3, 0, 'block/diamond_block'); cube(1, 3, 0, 'block/tnt_top', 'block/tnt_side'); cube(-1, 2, 0, 'block/cherry_planks'); cube(4, -1, 0, 'block/crying_obsidian'); }
  if (big) { cube(0, 0, 1, 'block/cherry_log_top', 'block/cherry_log'); cube(0, 0, 2, 'block/cherry_leaves'); cube(0, 1, 2, 'block/cherry_leaves'); cube(1, 0, 2, 'block/cherry_leaves'); cube(3, 0, 1, 'block/obsidian'); item('item/end_crystal', 3, 0, 2, 1.5); item('item/totem_of_undying', 0, 3, 1, 1.5); item('item/ender_pearl', 2.2, 0.2, 1, 1.1); }
  item('item/diamond_sword', icon ? 1.5 : 2, icon ? 1.5 : 2, 1, icon ? 4 : 2.6);
}
const iconOf = p => { if (p.icon) return p.icon; const c = document.createElement('canvas'); diorama(c, p, true); const d = c.getContext('2d').getImageData(0, 0, 128, 128); return Fx.encode({ w: 128, h: 128, px: d.data }); };
const url = b => URL.createObjectURL(new Blob([b], { type: 'image/png' }));

// ---------- Speichern ----------
let st; const saveSoon = () => { clearTimeout(st); st = setTimeout(saveNow, 350); };
const saveNow = async () => { clearTimeout(st); if (!P || P.temp) return; try { await Packs.save(P); } catch { toast('Speichern ging nicht. Ist der Handyspeicher voll?'); } };
const snapshot = () => { hist.push({ tex: { ...P.tex }, meta: { ...P.meta }, ops: { ...P.ops }, ex: { ...P.ex } }); if (hist.length > 25) hist.shift(); };
const undoAll = () => { const h = hist.pop(); if (!h) return; Object.assign(P, h); saveSoon(); draw(); toast('Rückgängig gemacht'); };
addEventListener('pagehide', saveNow); document.addEventListener('visibilitychange', () => document.hidden && saveNow());

// ---------- Blätter ----------
let sheetClose = null;
function openSheet(title, html, onClose) {
  sheet.innerHTML = `<section class="sheet" role="dialog" aria-modal="true" aria-label="${esc(title)}"><div class="head"><h2>${esc(title)}</h2><button class="ib" data-x aria-label="Schließen">${ic('close')}</button></div>${html}</section>`;
  sheet.hidden = false; sheetClose = onClose || null; $('[data-x]', sheet).onclick = closeSheet; $('[data-x]', sheet).focus({ preventScroll: true }); return $('.sheet', sheet);
}
function closeSheet() { if (sheet.hidden) return; sheet.hidden = true; sheet.innerHTML = ''; const f = sheetClose; sheetClose = null; f?.(); }
sheet.onclick = e => { if (e.target === sheet) closeSheet(); };
const ask = (title, text, yes, fn) => { const s = openSheet(title, `<p>${esc(text)}</p><div class="row"><button class="btn grow" data-n>Abbrechen</button><button class="btn main grow" data-y>${esc(yes)}</button></div>`); $('[data-n]', s).onclick = closeSheet; $('[data-y]', s).onclick = () => { closeSheet(); fn(); }; };
const pickFile = (accept, fn) => { const i = document.createElement('input'); i.type = 'file'; i.accept = accept; i.style.display = 'none'; document.body.append(i); i.onchange = () => { const f = i.files[0]; i.remove(); if (f) fn(f); }; i.click(); };

function colorSheet(start, fn) {
  let [h, s, v] = Fx.rgb2hsv(...start);
  const rec = (() => { try { return JSON.parse(localStorage.ps_colors || '[]'); } catch { return []; } })(), sug = ['#ff9dc0', '#f0202c', '#ff7a1a', '#ffd23c', '#57d84a', '#27cbd0', '#3a78ff', '#8a45ea', '#ffffff', '#9a9aa2', '#2a2a30', '#6b4326'];
  const S = openSheet('Farbe wählen', `<div class="sv" id="sv"><i></i></div><input type="range" id="hue" min="0" max="359" aria-label="Farbton" style="--tr:linear-gradient(90deg,red,#ff0,lime,cyan,blue,#f0f,red)"><div class="pal" id="cs">${[...rec, ...sug].slice(0, 16).map(c => `<button style="background:${esc(c)}" data-c="${esc(c)}" aria-label="Farbe ${esc(c)}"></button>`).join('')}</div><div class="row"><span id="now" style="width:48px;height:48px;border-radius:10px"></span><input class="field grow" id="hex" maxlength="7" aria-label="Farbcode" style="width:0" autocapitalize="off" spellcheck="false"><button class="btn main" id="ok">Nehmen</button></div>`);
  const sv = $('#sv', S), dot = $('i', sv), hue = $('#hue', S), hx = $('#hex', S), cur = () => Fx.hsv2rgb(h, s, v);
  const show = skip => { sv.style.background = `linear-gradient(0deg,#000,#0000),linear-gradient(90deg,#fff,hsl(${h} 100% 50%))`; dot.style.left = s * 100 + '%'; dot.style.top = (1 - v) * 100 + '%'; hue.value = h; $('#now', S).style.background = Fx.toHex(cur()); if (!skip) hx.value = Fx.toHex(cur()); };
  const mv = e => { const r = sv.getBoundingClientRect(); s = Fx.clamp((e.clientX - r.left) / r.width, 0, 1); v = 1 - Fx.clamp((e.clientY - r.top) / r.height, 0, 1); show(); };
  sv.onpointerdown = e => { sv.setPointerCapture(e.pointerId); mv(e); sv.onpointermove = mv; }; sv.onpointerup = sv.onpointercancel = () => sv.onpointermove = null;
  hue.oninput = () => { h = +hue.value; if (s < .05) { s = .8; v = Math.max(v, .8); } show(); };
  hx.oninput = () => { const m = hx.value.trim().match(/^#?([0-9a-f]{6})$/i); if (m) { [h, s, v] = Fx.rgb2hsv(...Fx.fromHex(m[1])); show(true); } };
  $$('[data-c]', S).forEach(b => b.onclick = () => { [h, s, v] = Fx.rgb2hsv(...Fx.fromHex(b.dataset.c)); show(); });
  $('#ok', S).onclick = () => { const c = cur().map(Math.round), x = Fx.toHex(c); try { localStorage.ps_colors = JSON.stringify([x, ...rec.filter(q => q !== x)].slice(0, 4)); } catch { } closeSheet(); fn(c); };
  show();
}

// ---------- Originale laden ----------
// Offizielle Minecraft-Datei (1.21.11) direkt vom Server von Mojang
const JAR = 'https://piston-data.mojang.com/v1/objects/ba2df812c2d12e0219c489c4cd9a5e1f0760f5bd/client.jar';
async function origSheet() {
  const o = Packs.orig, S = openSheet('Echte Minecraft-Items', `<p class="dim">${o ? `Geladen: Minecraft ${esc(o.version)} mit ${Object.keys(o.tex).length} Texturen.` : 'Danach siehst und bearbeitest du überall die echten Texturen aus Minecraft, auch Rüstung am Körper, Tiere und Inventar. Das machst du nur einmal.'}</p><div id="net" class="stackv"></div><button class="btn wide" id="of">Datei vom Handy nehmen (.jar)</button><p class="dim" id="os" hidden></p><progress id="op" max="1" value="0" hidden></progress>`);
  const st = $('#os', S), pr = $('#op', S), msg = m => { st.hidden = false; st.textContent = m; };
  const finish = () => { closeSheet(); draw(); toast('Die echten Minecraft-Items sind da'); };
  $('#of', S).onclick = () => pickFile('.jar,.zip,application/java-archive,application/zip,application/octet-stream', async f => { try { msg('Datei wird gelesen …'); const r = await Packs.readZip(new Uint8Array(await f.arrayBuffer())); if (r.kind !== 'orig') throw Error('Das ist kein Minecraft-Client. Ein normales Pack öffnest du auf der Startseite.'); await Packs.setOrig(r); finish(); } catch (e) { msg(e.message); } });
  if (inClaude) {
    $('#net', S).innerHTML = `<ol><li>Tippe auf „Von Mojang laden“. Dein Handy lädt eine Datei namens client.jar (etwa 30 MB). Falls es nachfragt, wähle „Trotzdem behalten“.</li><li>Komm hierher zurück, tippe auf „client.jar auswählen“ und nimm die Datei aus deinen Downloads.</li></ol><a class="btn main wide" href="${JAR}" target="_blank" rel="noopener">1. Von Mojang laden</a>`;
    $('#of', S).textContent = '2. client.jar auswählen'; $('#of', S).className = 'btn main wide'; return;
  }
  const net = $('#net', S); net.innerHTML = '<p class="dim">Versionen werden geladen …</p>';
  try {
    const V = (await Packs.versions()).slice(0, 25), def = o?.version && V.includes(o.version) ? o.version : V.includes('1.21.11') ? '1.21.11' : V[0];
    if (!net.isConnected) return;
    net.innerHTML = `<label class="sec"><span>Minecraft-Version</span><select class="field" id="mv">${V.map(v => `<option${v === def ? ' selected' : ''}>${esc(v)}</option>`).join('')}</select></label><button class="btn main wide" id="og">Von Mojang laden (etwa 30–45 MB)</button>`;
    $('#og', S).onclick = async () => { const b = $('#og', S); b.disabled = true; pr.hidden = false; try { await Packs.fetchOrig($('#mv', S).value, k => { pr.value = k; msg(k < 1 ? `${Math.round(k * 100)} % geladen` : 'Texturen werden ausgepackt …'); }); finish(); } catch (e) { b.disabled = false; pr.hidden = true; msg('Das hat nicht geklappt. ' + e.message); } };
  } catch { if (net.isConnected) net.innerHTML = '<p class="dim">Keine Verbindung zu Mojang. Prüfe dein Internet oder nimm eine Datei vom Handy.</p>'; }
}

// ---------- Start ----------
async function home() {
  const old = P; await saveNow(); if (P !== old) return; P = null; ed = null; hist = []; const L = (await Packs.all()).sort((a, b) => b.upd - a.upd);
  app.innerHTML = `<div class="view" style="max-width:none"><div style="overflow-y:auto;height:100%"><header class="hero"><canvas aria-label="3D-Welt mit deinen Texturen, zum Drehen wischen" role="img"></canvas><div><h1>Pack Studio</h1><p>Eigene Texture Packs für Minecraft, direkt am Handy.</p></div></header>
  <div class="body stackv homeb">
  <button class="btn main wide" id="new">${ic('plus')}Pack erstellen</button>
  ${Packs.orig ? '' : `<div class="note"><b class="px">Echte Minecraft-Items holen</b><span>Einmal laden, dann arbeitest du mit den Originalen von Mojang. Bis dahin siehst du nachgezeichnete Vorlagen.</span><button class="btn" id="orig">Jetzt holen</button></div>`}
  <div class="sec"><span>Oder nur ein Item ändern: antippen</span><div class="inv">${SHELF.map(n => `<button data-q="${n}" aria-label="${esc(nameOf(n))}"><canvas></canvas></button>`).join('')}</div></div>
  ${L.length ? '<h2>Deine Packs</h2>' : ''}
  ${L.map(p => `<div class="pack"><button class="open" data-id="${p.id}"><img alt="" src="${url(iconOf(p))}"><span><b>${esc(p.name)}</b><span class="dim">${p.ed === 'java' ? 'Java' : 'Bedrock'}, ${Object.keys(p.tex).length} Texturen geändert</span></span></button><button class="ib" data-m="${p.id}" aria-label="Mehr zu ${esc(p.name)}">${ic('more')}</button></div>`).join('')}
  <button class="btn wide" id="imp">Vorhandenes Pack öffnen</button>
  ${Packs.orig ? `<button class="btn wide" id="orig">Echte Items geladen: Minecraft ${esc(Packs.orig.version)}</button>` : ''}
  ${Packs.persistent ? '' : '<p class="dim">Dieser Browser speichert nichts dauerhaft. Sichere dein Pack unter „Fertig“, bevor du schließt.</p>'}
  <p class="dim">Kein offizielles Minecraft-Produkt. Nicht von Mojang oder Microsoft genehmigt oder mit ihnen verbunden.</p></div></div></div>`;
  { const c = $('.hero canvas'), p = Packs.create('x', 'java'); if (!View3D.create(c, n => Packs.final(p, n), { tilt: false })) { const d = c.cloneNode(); c.replaceWith(d); d.className = 'flat'; diorama(d, p); } }
  $$('[data-q]').forEach(b => { const n = b.dataset.q; itemIcon($('canvas', b), Packs.baseTex(n), n); b.onclick = async () => { const p = L.find(q => q.name === 'Mein Pack') || Packs.create('Mein Pack', 'java'); await Packs.save(p); openPack(p, 'tex'); openEd(n); }; });
  $('#new').onclick = quick; $('#orig').onclick = origSheet;
  $('#imp').onclick = () => pickFile('.zip,.mcpack,.jar,application/zip,application/octet-stream', importPack);
  $$('[data-id]').forEach(b => b.onclick = () => openPack(L.find(p => p.id === b.dataset.id)));
  $$('[data-m]').forEach(b => b.onclick = () => { const p = L.find(q => q.id === b.dataset.m), S = openSheet(p.name, '<button class="btn wide" id="dup">Kopie machen</button><button class="btn wide" id="del">Löschen</button>'); $('#dup', S).onclick = async () => { const n = Packs.create(p.name + ' Kopie', p.ed); await Packs.save({ ...p, id: n.id, u1: n.u1, u2: n.u2, name: n.name, sample: false }); closeSheet(); home(); }; $('#del', S).onclick = () => ask('Pack löschen?', `„${p.name}“ wird von diesem Handy gelöscht. Das geht nicht rückgängig.`, 'Löschen', async () => { await Packs.del(p.id); home(); }); });
}
async function importPack(f) {
  toast('Pack wird gelesen …');
  try {
    const r = await Packs.readZip(new Uint8Array(await f.arrayBuffer()));
    if (r.kind === 'orig') { await Packs.setOrig(r); toast('Das waren die Original-Texturen. Sie sind jetzt geladen.'); return home(); }
    const p = Packs.create((r.name || f.name.replace(/\.\w+$/, '')).replace(/§./g, '').slice(0, 40) || 'Pack', r.ed); p.desc = r.desc.replace(/§./g, ''); p.tex = r.tex; p.meta = r.meta; p.icon = r.icon;
    await Packs.save(p); openPack(p, 'tex'); toast(Object.keys(r.tex).length + ' Texturen geöffnet');
  } catch (e) { toast(e.message); }
}
// Alles auf einem Bildschirm: Farbe, Bereich, speichern
function quick() {
  let edition = 'java'; try { edition = localStorage.ps_ed || 'java'; } catch { }
  P = Packs.create('Mein Pack', edition); P.temp = true; ed = null; hist = []; app.dataset.v = 'quick';
  let look = Fx.LOOKS.findIndex(l => !l.real), area = 'pvp', real = false, busy = false;
  const REAL = Fx.LOOKS.find(l => l.real), cols = [...Fx.LOOKS.map((l, i) => [i, l]).filter(l => !l[1].real), ['own', { name: 'Eigene Farbe' }], [-1, { name: 'Original' }]];
  const cur = () => look === 'own' ? { name: 'Eigene Farbe', ramp: Fx.rampOf(LK.color) } : look < 0 ? null : Fx.LOOKS[look];
  const strength = () => area === 'all' ? .6 : 1;
  const make = (t, n, l, re) => { if (l) t = Fx.look(t, l, { strength: strength(), keepWood: true, path: n }); return re ? Fx.real(t, n) : t; };
  const DEMO = {
    pvp: 'item/diamond_sword item/netherite_axe item/mace item/bow item/totem_of_undying item/golden_apple item/ender_pearl item/end_crystal item/elytra item/trident block/obsidian item/arrow',
    gear: 'item/netherite_sword item/diamond_sword item/diamond_axe item/diamond_pickaxe item/bow item/mace item/netherite_helmet item/diamond_chestplate item/diamond_leggings item/diamond_boots item/iron_sword item/golden_axe',
    all: 'item/diamond_sword item/diamond_chestplate item/totem_of_undying item/golden_apple item/emerald item/diamond_pickaxe block/grass_block_side block/stone block/oak_planks block/diamond_ore block/bricks block/cherry_log',
  };
  app.innerHTML = `<div class="view"><header class="top"><button class="ib" id="hb" aria-label="Zur Startseite">${ic('back')}</button><div class="t"><b class="px">Pack erstellen</b></div></header>
  <div class="body stackv"><div class="show" role="img" aria-label="Vorschau"></div>
  <div class="sec"><h2>1. Farbe</h2><div class="strip qs">${cols.map(([i, l]) => `<button class="look" data-l="${i}"><canvas></canvas>${l.name}</button>`).join('')}</div></div>
  <div class="sec"><h2>2. Was ändern?</h2><div class="seg"><button data-a="pvp">PvP-Items</button><button data-a="gear">Waffen &amp; Rüstung</button><button data-a="all">Alles</button></div><button class="sw flat" id="qr" role="switch" aria-checked="false"><span class="grow"><b>Realistisch</b><span class="dim">Mehr Licht und Tiefe</span></span><i></i></button></div>
  <div class="sec"><h2>3. Dein Minecraft</h2><div class="seg"><button data-e="java">Java (PC)</button><button data-e="bedrock">Bedrock (Handy)</button></div></div></div>
  <div class="foot"><button class="btn main wide" id="qs"></button><div class="row"><button class="btn small grow" id="qg">Im Spiel ansehen</button><button class="btn small grow" id="qm">Mehr einstellen</button></div></div></div>`;
  const mark = (sel, key, val) => $$(sel, app).forEach(b => { const on = b.dataset[key] === String(val); b.classList.toggle('on', on); b.setAttribute('aria-pressed', on); });
  const upd = () => {
    $('.show').replaceChildren(...DEMO[area].split(' ').map(n => { const c = document.createElement('canvas'); itemIcon(c, make(Packs.baseTex(n), n, cur(), real), n); return c; }));
    mark('[data-l]', 'l', look); mark('[data-a]', 'a', area); mark('[data-e]', 'e', P.ed); $('#qr').setAttribute('aria-checked', real);
    const none = !cur() && !real; $('#qs').disabled = $('#qg').disabled = none; $('#qs').textContent = none ? 'Wähle zuerst eine Farbe' : 'Pack speichern';
  };
  const icons = () => { const n = 'item/diamond_sword', t = Packs.baseTex(n); cols.forEach(([i, l]) => drawT($(`.qs [data-l="${i}"] canvas`), make(t, n, i === 'own' ? { ramp: Fx.rampOf(LK.color) } : i < 0 ? null : l, false))); };
  // Erst jetzt wirklich auf alle Texturen anwenden
  const apply = async () => {
    if (busy) return false;
    busy = true; const me = P, main = $('#qs'), l = cur(), steps = (l ? 1 : 0) + (real ? 1 : 0); let done = 0;
    $$('button', app).forEach(b => b.disabled = b.id !== 'hb'); P.tex = {}; P.meta = {}; P.ops = {};
    const say = q => main.textContent = `Einen Moment … ${Math.round((done + q) / (steps || 1) * 100)} %`; say(0);
    if (l) { await runLook(area, l, { strength: strength(), keepWood: true }, say); done++; }
    if (real && P === me) await runLook(area, REAL, { strength: 1 }, say);
    busy = false; if (P !== me) return false;
    $$('button', app).forEach(b => b.disabled = false); return true;
  };
  const keep = async () => { const used = new Set((await Packs.all()).map(p => p.name)), base = (cur()?.name || 'Realistisch') + '-Pack'; let n = base, i = 2; while (used.has(n)) n = `${base} ${i++}`; P.name = n; P.temp = false; await saveNow(); };
  $('#hb').onclick = () => home();
  $$('.qs [data-l]').forEach(b => b.onclick = () => { if (b.dataset.l === 'own') return colorSheet(LK.color, c => { LK.color = c; look = 'own'; icons(); upd(); }); look = +b.dataset.l; upd(); });
  $$('[data-a]', app).forEach(b => b.onclick = () => { area = b.dataset.a; upd(); });
  $$('[data-e]', app).forEach(b => b.onclick = () => { P.ed = b.dataset.e; try { localStorage.ps_ed = P.ed; } catch { } upd(); });
  $('#qr').onclick = () => { real = !real; upd(); };
  $('#qg').onclick = async () => { if (await apply()) { upd(); gameView(); } };
  $('#qm').onclick = async () => { if (await apply()) { await keep(); openPack(P); } };
  $('#qs').onclick = async () => { if (await apply()) { await keep(); openPack(P, 'done'); doExport(); } };
  icons(); upd();
}
function openPack(p, t = 'looks') { P = p; tab = t; ed = null; hist = []; query = ''; limit = 90; draw(); }

async function runLook(area, L, o, onP) {
  const A = areaPaths(area); let n = 0, last = performance.now();
  for (const path of A) {
    const t = Packs.get(P, path); if (t) { const fresh = !P.tex[path]; P.ops ??= {}; if (fresh) P.ops[path] = []; P.tex[path] = Fx.encode(Fx.look(t, L, { ...o, path })); if (P.ops[path]) P.ops[path] = [...P.ops[path], { L: { ramp: L.ramp || null, real: !!L.real }, o: { ...o } }]; keepMeta(path); }
    n++; if (performance.now() - last > 60) { onP?.(n / A.length); await new Promise(r => setTimeout(r)); last = performance.now(); }
  }
  return A.length;
}
const keepMeta = path => { const m = P.meta[path] || Packs.orig?.meta[path]; if (m) P.meta[path] = m; };

// ---------- Pack-Ansicht ----------
const TABS = [['looks', 'Zauber', 'wand'], ['tex', 'Texturen', 'grid'], ['extra', 'Extras', 'star'], ['done', 'Fertig', 'check']];
function draw() {
  if (!P) return home(); if (ed) return drawEditor();
  const keep = $('.body')?.scrollTop, same = app.dataset.v === P.id + tab; app.dataset.v = P.id + tab;
  app.innerHTML = `<div class="view"><header class="top"><button class="ib" id="hb" aria-label="Zur Startseite">${ic('back')}</button><button class="t" id="rn"><b class="px">${esc(P.name)}</b></button><button class="ib" id="gv" aria-label="Im Spiel ansehen">${ic('eye')}</button><button class="ib" id="ua" aria-label="Rückgängig"${hist.length ? '' : ' disabled'}>${ic('undo')}</button></header><div class="body stackv" id="b"></div><div class="foot" id="f" hidden></div><nav class="tabs">${TABS.map(t => `<button data-t="${t[0]}" class="${t[0] === tab ? 'on' : ''}"${t[0] === tab ? ' aria-current="page"' : ''}>${ic(t[2])}${t[1]}</button>`).join('')}</nav></div>`;
  $('#hb').onclick = home; $('#rn').onclick = () => { tab = 'done'; draw(); }; $('#ua').onclick = undoAll; $('#gv').onclick = () => gameView();
  $$('[data-t]').forEach(b => b.onclick = () => { tab = b.dataset.t; draw(); });
  ({ looks: vLooks, tex: vTex, extra: vExtra, done: vDone })[tab](); if (same && keep) $('.body').scrollTop = keep;
}

function vLooks() {
  const b = $('#b'), f = $('#f'); f.hidden = false;
  b.innerHTML = `<div class="sec"><span>Was soll sich ändern?</span><div class="chips" id="ar">${AREAS.map(a => `<button class="chip${a[0] === LK.area ? ' on' : ''}" data-a="${a[0]}">${a[1].replace('&', '&amp;')}</button>`).join('')}</div></div><div class="show" aria-label="Vorschau" role="img"></div><div class="looks"></div><button class="sw flat" id="kw" role="switch" aria-checked="${LK.wood}"><span class="grow"><b>Holzgriffe so lassen</b><span class="dim">Nur Klinge und Kopf werden gefärbt.</span></span><i></i></button><p class="dim">Du kannst Zauber kombinieren: erst eine Farbe anwenden, danach „Realistisch“.</p><button class="btn wide" id="rs">Diesen Bereich zurücksetzen</button>`;
  f.innerHTML = `<label class="sl">Stärke<input type="range" id="ls" min="10" max="100" value="${LK.strength}"><output>${LK.strength}%</output></label><button class="btn main wide" id="ap"></button>`;
  const A = areaPaths(LK.area), known = A.filter(p => Art.BY.has(p)), step = Math.max(1, Math.floor(known.length / 12)), demo = known.filter((p, i) => i % step === 0).slice(0, 12), show = $('.show');
  const upd = () => { show.replaceChildren(...demo.map(p => { const c = document.createElement('canvas'); itemIcon(c, applyLook(Packs.get(P, p), p), p); return c; })); $('#ap').textContent = `„${curLook().name}“ auf ${A.length} Texturen anwenden`; $$('.look').forEach(x => x.classList.toggle('on', x.dataset.l === String(LK.look))); };
  const three = demo.length > 2 ? [demo[0], demo[Math.floor(demo.length / 2)], demo[demo.length - 1]] : demo;
  const card = (l, i) => { const e = document.createElement('button'); e.className = 'look'; e.dataset.l = i; const c = document.createElement('canvas'); c.width = 288; c.height = 112; const g = c.getContext('2d'); g.imageSmoothingQuality = 'high'; three.forEach((p, j) => { const s = Fx.canvas(Fx.look(Packs.get(P, p), l, { keepWood: LK.wood, path: p })), k = 80 / Math.max(s.width, s.height); g.imageSmoothingEnabled = k < 1; g.drawImage(s, 8 + j * 96, 16, s.width * k, s.height * k); }); e.append(c, l.name); e.onclick = () => { if (i === 'own') colorSheet(LK.color, q => { LK.color = q; LK.look = 'own'; vLooks(); }); else { const was = curLook().real; LK.look = i; if (l.real || was) { LK.strength = !l.real && ['block', 'all'].includes(LK.area) ? 45 : 100; $('#ls').value = LK.strength; $('#ls').nextElementSibling.value = LK.strength + '%'; } upd(); } }; return e; };
  $('.looks').replaceChildren(card({ name: 'Eigene Farbe', ramp: Fx.rampOf(LK.color) }, 'own'), ...Fx.LOOKS.map(card)); upd();
  $$('[data-a]').forEach(x => x.onclick = () => { const l = $('.chips').scrollLeft; LK.area = x.dataset.a; LK.strength = ['block', 'all'].includes(LK.area) && !curLook().real ? 45 : 100; vLooks(); $('.chips').scrollLeft = l; });
  $('#kw').onclick = () => { LK.wood = !LK.wood; vLooks(); };
  $('#ls').oninput = e => { LK.strength = +e.target.value; e.target.nextElementSibling.value = LK.strength + '%'; upd(); };
  $('#rs').onclick = () => { snapshot(); let n = 0; A.forEach(p => { if (P.tex[p]) { delete P.tex[p]; delete P.meta[p]; delete P.ops?.[p]; n++; } }); if (!n) hist.pop(); saveSoon(); draw(); toast(n ? n + ' Texturen zurückgesetzt' : 'Hier ist noch nichts geändert'); };
  $('#ap').onclick = async () => { const pid = P; snapshot(); const L = curLook(), btn = $('#ap'); $$('button,input', app).forEach(x => x.disabled = true); const n = await runLook(LK.area, L, { strength: LK.strength / 100, keepWood: LK.wood }, k => btn.textContent = `Wird gefärbt … ${Math.round(k * 100)} %`); if (P !== pid) return; await saveNow(); draw(); toast(`Fertig: ${n} Texturen im Look „${L.name}“`); };
}

function vTex() {
  const b = $('#b'), C = [['mine', 'Geändert'], ...Art.CATS, ['full', 'Alle Texturen']];
  b.innerHTML = `<input class="field" id="q" type="search" placeholder="Suchen, z. B. Schwert" aria-label="Textur suchen" value="${esc(query)}"><div class="chips">${C.map(c => `<button class="chip${c[0] === cat ? ' on' : ''}" data-c="${c[0]}">${esc(c[1])}</button>`).join('')}</div><div id="gr" class="stackv"></div>`;
  $('.chip.on')?.scrollIntoView({ inline: 'center', block: 'nearest' });
  const list = () => { const q = query.trim().toLowerCase(); if (q) return Packs.paths(P).filter(p => q.split(/\s+/).every(w => (nameOf(p) + ' ' + p).toLowerCase().includes(w))); return cat === 'mine' ? Object.keys(P.tex) : cat === 'full' ? Packs.paths(P).sort() : Art.LIST.filter(e => e.cat === cat).map(e => e.path); };
  const upd = () => {
    const L = list(), gr = $('#gr');
    gr.innerHTML = (L.length ? `<div class="grid">${L.slice(0, limit).map(p => `<button class="tile${P.tex[p] ? ' ch' : ''}" data-e="${esc(p)}"><canvas data-p="${esc(p)}"></canvas>${esc(nameOf(p))}</button>`).join('')}</div>` : `<p class="dim">${cat === 'mine' && !query ? 'Noch nichts geändert. Tippe auf eine Textur oder nimm einen Zauber.' : 'Nichts gefunden.'}</p>`) + (L.length > limit ? `<button class="btn wide" id="mo">Mehr zeigen (${L.length - limit})</button>` : '') + (!Packs.orig && (cat === 'full' || query) ? '<div class="note"><span>Mit den echten Minecraft-Dateien findest du hier über 3000 Texturen.</span><button class="btn small" id="oo">Echte Items holen</button></div>' : '');
    fillCanvases(gr); $$('[data-e]', gr).forEach(x => x.onclick = () => openEd(x.dataset.e)); const mo = $('#mo'); if (mo) mo.onclick = () => { limit += 150; upd(); }; const oo = $('#oo'); if (oo) oo.onclick = origSheet;
  };
  $('#q').oninput = e => { query = e.target.value; limit = 90; upd(); };
  $$('[data-c]').forEach(x => x.onclick = () => { cat = x.dataset.c; query = ''; limit = 90; const l = $('.chips').scrollLeft; vTex(); $('.chips').scrollLeft = l; }); upd();
}

function vExtra() {
  const b = $('#b');
  b.innerHTML = `${Packs.EX.map(e => `<button class="sw" role="switch" data-x="${e.id}" aria-checked="${!!P.ex[e.id]}"><canvas></canvas><span class="grow"><b>${e.name}</b><span class="dim">${e.desc}</span></span><i></i></button>`).join('')}<div class="sec"><span>Fadenkreuz</span><div class="strip" style="margin:0 -16px;padding:2px 16px" id="cr">${Object.keys(Art.CROSS).map(k => `<button data-k="${k}"><canvas></canvas>${k}</button>`).join('')}</div></div>${Packs.orig ? '' : '<p class="dim">Extras nehmen die eingebauten Vorlagen, solange du die echten Items nicht geholt hast.</p>'}`;
  const icon = () => Packs.EX.forEach(e => { const c = $(`[data-x="${e.id}"] canvas`); if (e.show) { const t = Packs.get(P, e.show); drawT(c, P.ex[e.id] ? e.fn(t, e.show, P) : t); } else { c.width = c.height = 12; const g = c.getContext('2d'); g.fillStyle = '#7fc4ff'; g.fillRect(0, 0, 12, 12); g.fillStyle = '#6cc644'; g.fillRect(0, 8, 12, 4); if (!P.ex[e.id]) { g.strokeStyle = '#120a08'; g.lineWidth = 5; g.strokeRect(0, 0, 12, 12); } } }); icon();
  $$('[data-x]').forEach(x => x.onclick = () => { snapshot(); const on = P.ex[x.dataset.x] = !P.ex[x.dataset.x]; x.setAttribute('aria-checked', on); $('#ua').disabled = false; icon(); saveSoon(); });
  $$('[data-k]').forEach(x => { drawT($('canvas', x), Art.cross(x.dataset.k)); x.onclick = () => { snapshot(); delete P.ops?.['gui/sprites/hud/crosshair']; P.tex['gui/sprites/hud/crosshair'] = Fx.encode(Art.cross(x.dataset.k)); $('#ua').disabled = false; saveSoon(); toast(`Fadenkreuz „${x.dataset.k}“ ist drin`); }; });
}

function vDone() {
  const b = $('#b'), n = Packs.exported(P).length, J = P.ed === 'java';
  b.innerHTML = `<div class="done"><img alt="Pack-Bild" src="${url(iconOf(P))}"><div class="stackv" style="gap:8px"><b class="px" style="font-size:21px">${n} Texturen im Pack</b><button class="btn small" id="ci" style="background:var(--deep);color:#fff">Eigenes Bild</button></div></div>
  <label class="sec"><span>Name</span><input class="field" id="pn" maxlength="40" value="${esc(P.name)}"></label><label class="sec"><span>Beschreibung</span><input class="field" id="pd" maxlength="90" placeholder="Gemacht mit Pack Studio" value="${esc(P.desc)}"></label>
  <div class="sec"><span>Für welches Minecraft?</span><div class="seg"><button data-e="java" class="${J ? 'on' : ''}">Java (PC)</button><button data-e="bedrock" class="${J ? '' : 'on'}">Bedrock (Handy)</button></div></div>
  <button class="btn main wide" id="ex"${n ? '' : ' disabled'}>${n ? 'Pack speichern' : 'Ändere zuerst eine Textur'}</button><div id="res" class="stackv"></div>
  <div class="sec"><span>So kommt es ins Spiel</span>${J ? '<ol><li>Schick die .zip an deinen PC.</li><li>Öffne in Minecraft Optionen, dann Ressourcenpakete, dann den Paket-Ordner.</li><li>Leg die .zip dort hinein und schieb das Pack nach rechts.</li></ol>' : `<ol>${inClaude ? '<li>Ändere die Endung der Datei von .zip zu .mcpack.</li>' : ''}<li>Tippe auf die .mcpack-Datei, Minecraft öffnet sich und lädt sie.</li><li>Geh in Einstellungen zu Globale Ressourcen und schalte das Pack an.</li></ol>`}</div>`;
  $('#pn').oninput = e => { P.name = e.target.value.trim() || 'Mein Pack'; $('#rn b').textContent = P.name; P.sample = false; saveSoon(); };
  $('#pd').oninput = e => { P.desc = e.target.value; saveSoon(); };
  $$('[data-e]').forEach(x => x.onclick = () => { P.ed = x.dataset.e; saveSoon(); draw(); });
  $('#ci').onclick = () => pickFile('image/*', async f => { try { const im = await loadImg(f), c = document.createElement('canvas'), s = Math.min(im.width, im.height); c.width = c.height = 128; c.getContext('2d').drawImage(im, (im.width - s) / 2, (im.height - s) / 2, s, s, 0, 0, 128, 128); P.icon = Fx.encode({ w: 128, h: 128, px: c.getContext('2d').getImageData(0, 0, 128, 128).data }); await saveNow(); draw(); } catch { toast('Dieses Bild lässt sich nicht öffnen.'); } });
  $('#ex').onclick = doExport;
}
async function doExport() {
  const b = $('#ex'), res = $('#res'); b.disabled = true; P.ver++;
  try {
    const own = P.icon; if (!own) P.icon = iconOf(P); let r; try { r = await Packs.build(P, k => b.textContent = `Wird gepackt … ${Math.round(k * 100)} %`); } finally { P.icon = own; }
    if (!r.count) throw Error('Diese Texturen gibt es in Bedrock nicht unter diesem Namen.');
    const how = await saveFile(r.name, r.zip); await saveNow();
    res.innerHTML = `<div class="note"><b>${esc(how.name)} ist gespeichert</b><span>${how.where}</span>${r.skipped.length ? `<span>Nur in Java verfügbar und deshalb nicht dabei: ${r.skipped.length === 1 ? 'eine Textur' : r.skipped.length + ' Texturen'}.</span>` : ''}${nat ? `<div class="row">${P.ed === 'bedrock' ? '<button class="btn small" id="om">In Minecraft öffnen</button>' : ''}<button class="btn small" id="sh">Teilen</button></div>` : ''}</div>`;
    if (nat) { const om = $('#om'); if (om) om.onclick = () => { if (!nat.open()) toast('Keine App gefunden, die .mcpack öffnet. Ist Minecraft installiert?'); }; $('#sh').onclick = () => nat.share(); }
    res.scrollIntoView({ block: 'nearest' });
  } catch (e) { toast(e.code === 'declined' ? 'Nicht gespeichert' : e.code ? 'Speichern geht hier nicht. Öffne die Seite im Browser oder nimm die Android-App.' : e.message); }
  const x = $('#ex'); if (x) { x.disabled = false; x.textContent = 'Pack speichern'; }
}
async function saveFile(name, bytes) {
  if (nat) {
    if (!nat.begin(name, name.endsWith('.zip') ? 'application/zip' : 'application/octet-stream')) throw Error('Die Datei konnte nicht angelegt werden.');
    for (let i = 0; i < bytes.length; i += 393216) { let s = ''; const c = bytes.subarray(i, i + 393216); for (let j = 0; j < c.length; j += 8192) s += String.fromCharCode(...c.subarray(j, j + 8192)); if (!nat.chunk(btoa(s))) throw Error('Speichern ging nicht. Ist der Handyspeicher voll?'); }
    const real = nat.end(); if (!real) throw Error('Speichern ging nicht.'); return { name: real, where: 'Du findest es im Ordner „Downloads“.' };
  }
  if (window.claude?.use) { const d = await window.claude.use('downloads'); if (!d) throw { code: 'unavailable' }; name = name.replace('.mcpack', '.zip'); await d.save({ filename: name, data: new Blob([bytes]) }); return { name, where: 'Du findest es bei deinen Downloads.' }; }
  const a = document.createElement('a'); a.href = URL.createObjectURL(new Blob([bytes], { type: 'application/octet-stream' })); a.download = name; document.body.append(a); a.click(); a.remove(); return { name, where: 'Du findest es bei deinen Downloads.' };
}
const loadImg = f => new Promise((ok, no) => { const i = new Image(), u = URL.createObjectURL(f); i.onload = () => ok(i); i.onerror = no; i.src = u; });

// ---------- Editor ----------
function openEd(path) { const t = Packs.get(P, path); if (!t) return; ed = { path, cur: Fx.clone(t), first: t, undo: [], redo: [], tab: 'color', tool: 'pen', size: 1, mir: false, col: null, frame: 0, sl: [0, 0, 0, 0], base: null, z: 1, ox: 0, oy: 0, scroll: $('.body')?.scrollTop }; ed.pal = palette(ed.cur); ed.col = ed.pal[0] || [255, 157, 192]; draw(); }
function closeEd() { const s = ed.scroll; ed = null; saveNow(); app.dataset.v = P.id + tab; draw(); if ($('.body')) $('.body').scrollTop = s; }
function palette(t) { const m = new Map(); for (let i = 0; i < t.px.length; i += 4) if (t.px[i + 3]) { const k = t.px[i] << 16 | t.px[i + 1] << 8 | t.px[i + 2]; m.set(k, (m.get(k) || 0) + 1); } const out = []; for (const [k] of [...m].sort((a, b) => b[1] - a[1])) { const c = [k >> 16, k >> 8 & 255, k & 255]; if (out.every(o => Math.abs(o[0] - c[0]) + Math.abs(o[1] - c[1]) + Math.abs(o[2] - c[2]) > 24)) out.push(c); if (out.length === 15) break; } return out.sort((a, b) => a[0] + a[1] + a[2] - b[0] - b[1] - b[2]); }
function commit(t, quiet) { // neuer Stand
  ed.undo.push(ed.cur); if (ed.undo.length > 60) ed.undo.shift(); ed.redo = []; ed.cur = t; ed.sl = [0, 0, 0, 0]; ed.base = null; store(); if (!quiet) drawPanel(); paint();
}
function store() { P.tex[ed.path] = Fx.encode(ed.cur); delete P.ops?.[ed.path]; keepMeta(ed.path); saveSoon(); }
function step(a, b) { if (!ed[a].length) return; ed[b].push(ed.cur); ed.cur = ed[a].pop(); ed.sl = [0, 0, 0, 0]; ed.base = null; if (ed.cur.w !== ed.first.w) ed.z = 1; ed.frame = 0; store(); drawPanel(); paint(); }

function drawEditor() {
  const T = [['color', 'Farbe', 'sun'], ['paint', 'Malen', 'pen'], ['photo', 'Bild', 'img'], ['fx', 'Effekte', 'wand']], nf = ed.cur.h / Fx.frameH(ed.cur);
  app.innerHTML = `<div class="view"><header class="top"><button class="ib" id="eb" aria-label="Zurück">${ic('back')}</button><div class="t"><b class="px">${esc(nameOf(ed.path))}</b></div><button class="ib" id="eu" aria-label="Rückgängig">${ic('undo')}</button><button class="ib" id="er" aria-label="Wiederholen">${ic('redo')}</button><button class="ib" id="ex0" aria-label="Zurück zum Anfang">${ic('trash')}</button></header>
  <div class="stage"><canvas id="cv" aria-label="Zeichenfläche"></canvas><button class="mini" id="mb" aria-label="Im Spiel ansehen"><canvas id="mi" width="240" height="240"></canvas><span>${ic('eye')}</span></button>${nf > 1 ? `<div class="frames"><button class="ib" data-f="-1" aria-label="Voriges Bild">${ic('back')}</button><span id="fn"></span><button class="ib" data-f="1" aria-label="Nächstes Bild" style="transform:scaleX(-1)">${ic('back')}</button></div>` : ''}</div><div class="panel" id="pn2"></div><nav class="tabs etabs">${T.map(t => `<button data-t="${t[0]}">${ic(t[2])}${t[1]}</button>`).join('')}</nav></div>`;
  $('#mb').onclick = () => gameView(ed.path); $('#eb').onclick = closeEd; $('#eu').onclick = () => step('undo', 'redo'); $('#er').onclick = () => step('redo', 'undo');
  $('#ex0').onclick = () => ask('Zurück zum Anfang?', 'Diese Textur sieht dann wieder aus wie in Minecraft oder in der Vorlage.', 'Zurücksetzen', () => { const t = Packs.baseTex(ed.path); if (t) { commit(Fx.clone(t)); ed.pal = palette(t); } delete P.tex[ed.path]; delete P.meta[ed.path]; ed.frame = 0; saveSoon(); drawPanel(); paint(); });
  $$('.etabs button').forEach(b => b.onclick = () => { ed.tab = b.dataset.t; drawPanel(); });
  $$('[data-f]').forEach(b => b.onclick = () => { const n = ed.cur.h / Fx.frameH(ed.cur); ed.frame = (ed.frame + +b.dataset.f + n) % n; paint(); });
  bindStage(); drawPanel(); paint();
}
let ro; const cvInfo = () => { const c = $('#cv'), W = c.clientWidth, H = c.clientHeight, fh = Fx.frameH(ed.cur), s = Math.min((W - 24) / ed.cur.w, (H - 24) / fh) * ed.z; return { c, W, H, fh, s, x: (W - ed.cur.w * s) / 2 + ed.ox, y: (H - fh * s) / 2 + ed.oy }; };
function paint() {
  if (!ed || !$('#cv')) return; const { c, W, H, fh, s, x, y } = cvInfo(), d = Math.min(3, devicePixelRatio || 1), t = ed.cur; if (!W) return;
  if (c.width !== Math.round(W * d) || c.height !== Math.round(H * d)) { c.width = Math.round(W * d); c.height = Math.round(H * d); }
  const g = c.getContext('2d'); g.setTransform(d, 0, 0, d, 0, 0); g.clearRect(0, 0, W, H); g.imageSmoothingEnabled = false;
  g.save(); g.beginPath(); g.rect(x, y, t.w * s, fh * s); g.clip(); const q = Math.max(6, s / 2); for (let j = 0, Y = y; Y < Math.min(H, y + fh * s); Y += q, j++) for (let i = 0, X = x; X < Math.min(W, x + t.w * s); X += q, i++) { g.fillStyle = (i + j) % 2 ? '#40303a' : '#4d3b46'; g.fillRect(X, Y, q + .5, q + .5); } g.restore();
  g.drawImage(Fx.canvas(t, ed.frame), x, y, t.w * s, fh * s);
  if (ed.tab === 'paint' && s > 7) { g.strokeStyle = '#ffffff24'; g.lineWidth = 1; g.beginPath(); for (let i = 0; i <= t.w; i++) { g.moveTo(x + i * s, y); g.lineTo(x + i * s, y + fh * s); } for (let i = 0; i <= fh; i++) { g.moveTo(x, y + i * s); g.lineTo(x + t.w * s, y + i * s); } g.stroke(); }
  if (ed.tab === 'paint' && ed.mir) { g.strokeStyle = '#ff9dc0'; g.lineWidth = 2; g.beginPath(); g.moveTo(x + t.w * s / 2, y); g.lineTo(x + t.w * s / 2, y + fh * s); g.stroke(); }
  $('#eu').disabled = !ed.undo.length; $('#er').disabled = !ed.redo.length; const fn = $('#fn'); if (fn) fn.textContent = `${ed.frame + 1} von ${t.h / fh}`;
  cancelAnimationFrame(paint.r); paint.r = requestAnimationFrame(mini);
}
function mini() {
  const m = $('#mi'); if (!m || !ed) return; const g = m.getContext('2d'), f = Packs.final(P, ed.path, ed.cur); g.setTransform(1, 0, 0, 1, 0, 0); g.clearRect(0, 0, 240, 240);
  if (/^block\/(?!cobweb|fire|soul_fire)/.test(ed.path) && Fx.frameH(f) === f.w) {
    const o = ed.path, sib = (a, b) => { const p = o.replace(a, b); return p !== o && Packs.get(P, p) ? Packs.final(P, p) : null; };
    const top = /_side$/.test(o) ? sib(/_side$/, '_top') || f : /_log$/.test(o) ? sib(/$/, '_top') || f : f, side = /_top$/.test(o) ? sib(/_top$/, '_side') || sib(/_top$/, '') || f : f;
    Fx.cube(g, 120, 8, 104, top, side, { tint: Fx.TINT(o.replace('_side', '_top')), sideTint: /leaves/.test(o) ? Fx.TINT(o) : null });
  } else if (/^item\//.test(ed.path)) Fx.thick(g, f, 14, 14, 196, 5); else { g.imageSmoothingEnabled = false; const s = Fx.canvas(f, Math.min(ed.frame, f.h / Fx.frameH(f) - 1)), k = 230 / Math.max(s.width, s.height); g.drawImage(s, 120 - s.width * k / 2, 120 - s.height * k / 2, s.width * k, s.height * k); }
}
function bindStage() {
  const c = $('#cv'), pts = new Map(); let stroke = null, last = null, pin = null; ro?.disconnect(); ro = new ResizeObserver(() => paint()); ro.observe(c);
  const cell = e => { const r = c.getBoundingClientRect(), i = cvInfo(); return [Math.floor((e.clientX - r.left - i.x) / i.s), Math.floor((e.clientY - r.top - i.y) / i.s)]; };
  const dot = (X, Y) => {
    const t = ed.cur, fh = Fx.frameH(t), off = ed.frame * fh, n = ed.size, a = n >> 1;
    const one = (x, y) => { if (x < 0 || y < 0 || x >= t.w || y >= fh) return; const k = (y + off) * t.w + x, i = k * 4; if (ed.tool === 'pen') t.px.set([...ed.col, 255], i); else if (ed.tool === 'erase') t.px.set([0, 0, 0, 0], i); else if (!stroke.seen.has(k) && t.px[i + 3]) { stroke.seen.add(k); for (let j = 0; j < 3; j++) t.px[i + j] = ed.tool === 'light' ? t.px[i + j] + (255 - t.px[i + j]) * .18 : t.px[i + j] * .82; } };
    for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { one(X + x - a, Y + y - a); if (ed.mir) one(t.w - 1 - (X + x - a), Y + y - a); }
  };
  const flood = (x, y) => { const t = Fx.clone(ed.cur), fh = Fx.frameH(t), off = ed.frame * fh; if (x < 0 || y < 0 || x >= t.w || y >= fh) return; const at = (a, b) => ((b + off) * t.w + a) * 4, i0 = at(x, y), s = t.px.slice(i0, i0 + 4), n = [...ed.col, 255], same = i => t.px[i + 3] === s[3] && (s[3] === 0 || (t.px[i] === s[0] && t.px[i + 1] === s[1] && t.px[i + 2] === s[2])); if (n.every((v, j) => v === s[j])) return; const q = [[x, y]]; while (q.length) { const [a, b] = q.pop(); if (a < 0 || b < 0 || a >= t.w || b >= fh || !same(at(a, b))) continue; t.px.set(n, at(a, b)); q.push([a + 1, b], [a - 1, b], [a, b + 1], [a, b - 1]); } commit(t, true); };
  c.onpointerdown = e => {
    c.setPointerCapture(e.pointerId); pts.set(e.pointerId, [e.clientX, e.clientY]);
    if (pts.size === 2) { if (stroke) { ed.cur = stroke.from; stroke = null; } const [a, b] = [...pts.values()]; pin = { d: Math.hypot(a[0] - b[0], a[1] - b[1]) || 1, m: [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2], z: ed.z, ox: ed.ox, oy: ed.oy }; paint(); return; }
    if (pts.size > 2 || ed.tab !== 'paint') { last = [e.clientX, e.clientY]; return; }
    const [x, y] = cell(e);
    if (ed.tool === 'fill') return flood(x, y);
    if (ed.tool === 'pick') { const t = ed.cur, i = ((y + ed.frame * Fx.frameH(t)) * t.w + x) * 4; if (x >= 0 && y >= 0 && x < t.w && y < Fx.frameH(t) && t.px[i + 3]) { ed.col = [...t.px.slice(i, i + 3)]; ed.tool = 'pen'; drawPanel(); } return; }
    stroke = { from: ed.cur, seen: new Set() }; ed.cur = Fx.clone(ed.cur); last = [x, y]; dot(x, y); paint();
  };
  c.onpointermove = e => {
    if (!pts.has(e.pointerId)) return; pts.set(e.pointerId, [e.clientX, e.clientY]);
    if (pin && pts.size === 2) { const [a, b] = [...pts.values()], d = Math.hypot(a[0] - b[0], a[1] - b[1]), m = [(a[0] + b[0]) / 2, (a[1] + b[1]) / 2], z = Fx.clamp(pin.z * d / pin.d, .6, 24), r = c.getBoundingClientRect(), k = z / pin.z, cx = pin.m[0] - r.left - r.width / 2, cy = pin.m[1] - r.top - r.height / 2; ed.z = z; ed.ox = (pin.ox - cx) * k + cx + m[0] - pin.m[0]; ed.oy = (pin.oy - cy) * k + cy + m[1] - pin.m[1]; paint(); return; }
    if (pin) return;
    if (!stroke) { if (ed.tab !== 'paint' && last) { ed.ox += e.clientX - last[0]; ed.oy += e.clientY - last[1]; last = [e.clientX, e.clientY]; paint(); } return; }
    for (const v of e.getCoalescedEvents?.().length ? e.getCoalescedEvents() : [e]) { const [x, y] = cell(v), n = Math.max(Math.abs(x - last[0]), Math.abs(y - last[1])); for (let i = 1; i <= n; i++) dot(Math.round(last[0] + (x - last[0]) * i / n), Math.round(last[1] + (y - last[1]) * i / n)); if (n) last = [x, y]; } paint();
  };
  c.onpointerup = c.onpointercancel = e => { pts.delete(e.pointerId); if (stroke) { const t = ed.cur; ed.cur = stroke.from; stroke = null; commit(t, true); } if (!pts.size) pin = null; last = null; };
  c.onwheel = e => { e.preventDefault(); ed.z = Fx.clamp(ed.z * (e.deltaY < 0 ? 1.15 : .87), .6, 24); paint(); };
}
function drawPanel() {
  const p = $('#pn2'); $$('.etabs button').forEach(b => b.classList.toggle('on', b.dataset.t === ed.tab)); p.scrollTop = 0;
  if (ed.tab === 'color') {
    const N = [['Farbton', -180, 180, 'linear-gradient(90deg,cyan,blue,#f0f,red,#ff0,lime,cyan)'], ['Kräftigkeit', -100, 100], ['Helligkeit', -100, 100], ['Kontrast', -80, 80]];
    p.innerHTML = `<div class="strip"><button data-l="own"><canvas></canvas>Eigene</button>${Fx.LOOKS.map((l, i) => `<button data-l="${i}"><canvas></canvas>${l.name}</button>`).join('')}</div>${N.map((n, i) => `<label class="sl">${n[0]}<input type="range" id="s${i}" min="${n[1]}" max="${n[2]}" value="${ed.sl[i]}"${n[3] ? ` style="--tr:${n[3]}"` : ''}><output>${ed.sl[i]}</output></label>`).join('')}`;
    const fr = { w: ed.cur.w, h: Fx.frameH(ed.cur), px: ed.cur.px.subarray(0, ed.cur.w * Fx.frameH(ed.cur) * 4) }, o = { keepWood: LK.wood, path: ed.path };
    $$('[data-l]', p).forEach(b => { const L = b.dataset.l === 'own' ? { ramp: Fx.rampOf(LK.color) } : Fx.LOOKS[b.dataset.l]; drawT($('canvas', b), Fx.look(fr, L, o)); b.onclick = () => b.dataset.l === 'own' ? colorSheet(LK.color, c => { LK.color = c; commit(Fx.look(ed.cur, { ramp: Fx.rampOf(c) }, o), true); }) : commit(Fx.look(ed.cur, L, o), true); });
    N.forEach((n, i) => { const s = $('#s' + i); s.oninput = () => { const keep = ed.sl.slice(); if (!ed.base) { ed.base = ed.cur; ed.undo.push(ed.cur); ed.redo = []; } keep[i] = +s.value; ed.sl = keep; s.nextElementSibling.value = s.value; ed.cur = Fx.adjust(ed.base, keep[0], keep[1] / 100, keep[2] / 100, keep[3] / 100); paint(); }; s.onchange = store; });
  } else if (ed.tab === 'paint') {
    const T = [['pen', 'Stift'], ['erase', 'Radierer'], ['fill', 'Füllen'], ['pick', 'Farbe aufnehmen'], ['light', 'Aufhellen', 'sun'], ['dark', 'Abdunkeln', 'moon']];
    p.innerHTML = `<div class="tools">${T.map(t => `<button class="ib${ed.tool === t[0] ? ' on' : ''}" data-o="${t[0]}" aria-label="${t[1]}" aria-pressed="${ed.tool === t[0]}">${ic(t[2] || t[0])}</button>`).join('')}<button class="ib${ed.mir ? ' on' : ''}" id="mr" aria-label="Spiegeln beim Malen" aria-pressed="${ed.mir}">${ic('mirror')}</button></div><div class="pal">${ed.pal.map((c, i) => `<button data-i="${i}" class="${c + '' === ed.col + '' ? 'on' : ''}" style="background:rgb(${c})" aria-label="Farbe ${Fx.toHex(c)}"></button>`).join('')}<button id="cp" aria-label="Neue Farbe" style="background:conic-gradient(red,#ff0,lime,cyan,blue,#f0f,red)"></button></div><div class="row"><span style="width:44px;height:44px;border-radius:9px;border:3px solid #fff;background:rgb(${ed.col})" role="img" aria-label="Gewählte Farbe"></span><div class="seg grow">${[1, 2, 3].map(n => `<button data-s="${n}" class="${ed.size === n ? 'on' : ''}">${n} Pixel</button>`).join('')}</div></div>`;
    $$('[data-o]', p).forEach(b => b.onclick = () => { ed.tool = b.dataset.o; drawPanel(); toast(b.getAttribute('aria-label')); }); $('#mr').onclick = () => { ed.mir = !ed.mir; drawPanel(); };
    $$('[data-i]', p).forEach(b => b.onclick = () => { ed.col = ed.pal[b.dataset.i]; if (!['pen', 'fill'].includes(ed.tool)) ed.tool = 'pen'; drawPanel(); }); $$('[data-s]', p).forEach(b => b.onclick = () => { ed.size = +b.dataset.s; drawPanel(); });
    $('#cp').onclick = () => colorSheet(ed.col, c => { ed.col = c; if (!ed.pal.some(q => q + '' === c + '')) ed.pal = [c, ...ed.pal].slice(0, 15); if (!['pen', 'fill'].includes(ed.tool)) ed.tool = 'pen'; drawPanel(); });
  } else if (ed.tab === 'photo') {
    p.innerHTML = '<p>Nimm ein Foto oder Bild und mach daraus eine Pixel-Textur. Der Hintergrund kann automatisch weg.</p><button class="btn main wide" id="ph">Bild auswählen</button>';
    $('#ph').onclick = () => pickFile('image/*', async f => { try { photoSheet(await loadImg(f)); } catch { toast('Dieses Bild lässt sich nicht öffnen.'); } });
  } else {
    const t = ed.cur, F = [['Schatten & Licht', Fx.shade], ['Schwarzer Rand', q => Fx.outline(q, [18, 14, 18])], ['Farbiger Rand', 'col'], ['Glitzer', Fx.sparkle], ['Körnung', Fx.grain], ['Kleiner', q => Fx.shrink(q, .8)], ['Spiegeln', Fx.flipX], ['Kopfüber', Fx.flipY], ['Drehen', Fx.rotate], ['Nach links', q => Fx.shift(q, -1, 0)], ['Nach oben', q => Fx.shift(q, 0, -1)], ['Nach rechts', q => Fx.shift(q, 1, 0)], [`Feiner (${t.w * 2}×)`, 'up'], [`Gröber (${t.w >> 1}×)`, 'down'], ['Nach unten', q => Fx.shift(q, 0, 1)]];
    p.innerHTML = `<div class="fxs">${F.map((f, i) => `<button data-n="${i}">${f[0].replace('&', '&amp;')}</button>`).join('')}</div>`;
    $$('[data-n]', p).forEach(b => b.onclick = () => { const f = F[b.dataset.n][1]; if (f === 'col') return colorSheet(ed.col, c => commit(Fx.outline(ed.cur, c))); if (f === 'up' && ed.cur.w >= 128) return toast('Feiner geht nicht.'); if (f === 'down' && ed.cur.w <= 8) return toast('Gröber geht nicht.'); const y = p.scrollTop; commit(f === 'up' ? Fx.hd(ed.cur) : f === 'down' ? Fx.down(ed.cur) : f(ed.cur)); p.scrollTop = y; });
  }
  paint();
}

// Foto → Textur
function photoSheet(img) {
  const t0 = ed.cur, item = !/^block\//.test(ed.path), fh = Fx.frameH(t0), asp = t0.w / fh, o = { z: 1, x: .5, y: .5, bg: item, tol: 26, form: false, pix: true, res: t0.w };
  const S = openSheet('Bild wird Textur', `<div class="crop"><canvas id="cSrc" width="256" height="${Math.round(256 / asp)}" style="aspect-ratio:${asp}" aria-label="Ausschnitt, zum Verschieben ziehen"></canvas><canvas id="cOut" style="aspect-ratio:${asp}" aria-label="Ergebnis"></canvas></div><label class="sl">Zoom<input type="range" id="pz" min="50" max="500" value="100"><output>1×</output></label><div class="seg" id="pr">${[t0.w, t0.w * 2, t0.w * 4].filter(v => v <= 128).map((v, i) => `<button data-r="${v}" class="${i ? '' : 'on'}">${v} Pixel</button>`).join('')}</div>
  <button class="sw flat" role="switch" id="pb" aria-checked="${o.bg}"><span class="grow"><b>Hintergrund entfernen</b></span><i></i></button><label class="sl" id="ptl">Wie viel<input type="range" id="pt" min="4" max="90" value="${o.tol}"><output></output></label><button class="sw flat" role="switch" id="pf" aria-checked="false"><span class="grow"><b>Form behalten</b><span class="dim">Das Bild wird zum Muster auf dem Item.</span></span><i></i></button><button class="sw flat" role="switch" id="pp" aria-checked="true"><span class="grow"><b>Wenige Farben</b><span class="dim">Sieht mehr nach Minecraft aus.</span></span><i></i></button><button class="btn main wide" id="pk">Übernehmen</button>`);
  const src = $('#cSrc', S), g = src.getContext('2d', { willReadFrequently: true }), W = src.width, H = src.height; let out;
  const run = () => {
    g.clearRect(0, 0, W, H); const s = Math.max(W / img.width, H / img.height) * o.z, w = img.width * s, h = img.height * s; g.imageSmoothingQuality = 'high'; g.drawImage(img, W * .5 - w * o.x, H * .5 - h * o.y, w, h);
    const d = g.getImageData(0, 0, W, H), p = d.data;
    if (o.bg && !o.form) { // vom Rand her alles wegnehmen, was der Randfarbe ähnelt
      const seen = new Uint8Array(W * H), q = [], T = o.tol * 3; const add = (x, y, c) => { if (x < 0 || y < 0 || x >= W || y >= H) return; const k = y * W + x; if (seen[k]) return; const i = k * 4; if (p[i + 3] > 20 && c && Math.abs(p[i] - c[0]) + Math.abs(p[i + 1] - c[1]) + Math.abs(p[i + 2] - c[2]) > T) return; seen[k] = 1; q.push(x, y, p[i + 3] > 20 ? (c || [p[i], p[i + 1], p[i + 2]]) : null); };
      [[0, 0], [W - 1, 0], [0, H - 1], [W - 1, H - 1], [W >> 1, 0], [0, H >> 1], [W - 1, H >> 1]].forEach(([x, y]) => add(x, y, null));
      while (q.length) { const c = q.pop(), y = q.pop(), x = q.pop(); p[(y * W + x) * 4 + 3] = 0; add(x + 1, y, c); add(x - 1, y, c); add(x, y + 1, c); add(x, y - 1, c); } g.putImageData(d, 0, 0);
    }
    const R = o.res, RH = Math.round(R / asp); out = Art.blank(R, RH);
    for (let y = 0; y < RH; y++) for (let x = 0; x < R; x++) { let r = 0, gg = 0, b = 0, a = 0, n = 0; for (let v = Math.floor(y * H / RH); v < (y + 1) * H / RH; v++) for (let u = Math.floor(x * W / R); u < (x + 1) * W / R; u++) { const i = (v * W + u) * 4, k = p[i + 3]; r += p[i] * k; gg += p[i + 1] * k; b += p[i + 2] * k; a += k; n++; } if (a / n > 110) out.px.set([r / a, gg / a, b / a, 255], (y * R + x) * 4); }
    if (o.pix) reduce(out, 14);
    if (o.form) { const k = R / t0.w; let lo = 255, hi = 0; const lum = i => t0.px[i] * .3 + t0.px[i + 1] * .55 + t0.px[i + 2] * .15; for (let i = 0; i < t0.w * fh * 4; i += 4) if (t0.px[i + 3]) { lo = Math.min(lo, lum(i)); hi = Math.max(hi, lum(i)); } for (let y = 0; y < RH; y++) for (let x = 0; x < R; x++) { const i = (Math.floor(y / k) * t0.w + Math.floor(x / k)) * 4, j = (y * R + x) * 4; if (!t0.px[i + 3]) { out.px[j + 3] = 0; continue; } const l = (lum(i) - lo) / Math.max(40, hi - lo), m = .45 + l * .85; for (let c = 0; c < 3; c++) out.px[j + c] *= m; out.px[j + 3] = t0.px[i + 3]; } }
    drawT($('#cOut', S), out); $('#ptl', S).hidden = !o.bg || o.form;
  };
  let raf; const re = () => { cancelAnimationFrame(raf); raf = requestAnimationFrame(run); };
  const pts = new Map(); let pd = 0;
  src.onpointerdown = e => { src.setPointerCapture(e.pointerId); pts.set(e.pointerId, [e.clientX, e.clientY]); pd = 0; }; src.onpointerup = src.onpointercancel = e => { pts.delete(e.pointerId); pd = 0; };
  src.onpointermove = e => { const l = pts.get(e.pointerId); if (!l) return; const s = Math.max(W / img.width, H / img.height) * o.z, k = W / src.clientWidth; pts.set(e.pointerId, [e.clientX, e.clientY]); if (pts.size === 2) { const [a, b] = [...pts.values()], d = Math.hypot(a[0] - b[0], a[1] - b[1]); if (pd) { o.z = Fx.clamp(o.z * d / pd, .5, 5); $('#pz', S).value = o.z * 100; $('#pz', S).nextElementSibling.value = o.z.toFixed(1) + '×'; } pd = d; } else { o.x -= (e.clientX - l[0]) * k / (img.width * s); o.y -= (e.clientY - l[1]) * k / (img.height * s); } re(); };
  $('#pz', S).oninput = e => { o.z = e.target.value / 100; e.target.nextElementSibling.value = o.z.toFixed(1) + '×'; re(); }; $('#pt', S).oninput = e => { o.tol = +e.target.value; re(); };
  [['pb', 'bg'], ['pf', 'form'], ['pp', 'pix']].forEach(([i, k]) => $('#' + i, S).onclick = e => { o[k] = !o[k]; e.currentTarget.setAttribute('aria-checked', o[k]); re(); });
  $$('[data-r]', S).forEach(b => b.onclick = () => { o.res = +b.dataset.r; $$('[data-r]', S).forEach(x => x.classList.toggle('on', x === b)); re(); });
  $('#pk', S).onclick = () => { cancelAnimationFrame(raf); run(); const n = t0.h / fh, t = Art.blank(out.w, out.h * n); for (let i = 0; i < n; i++) t.px.set(out.px, i * out.px.length); closeSheet(); ed.pal = palette(out); commit(t); toast('Bild ist drin'); }; run();
}
function reduce(t, k) { // k-means auf wenige Farben
  const P2 = []; for (let i = 0; i < t.px.length; i += 4) if (t.px[i + 3]) P2.push(i); if (P2.length < k) return; const L = i => t.px[i] + t.px[i + 1] + t.px[i + 2]; P2.sort((a, b) => L(a) - L(b)); let C = Array.from({ length: k }, (_, j) => { const i = P2[Math.floor((j + .5) * P2.length / k)]; return [t.px[i], t.px[i + 1], t.px[i + 2]]; }); const near = i => { let b = 0, m = 1e9; for (let j = 0; j < k; j++) { const d = (t.px[i] - C[j][0]) ** 2 + (t.px[i + 1] - C[j][1]) ** 2 + (t.px[i + 2] - C[j][2]) ** 2; if (d < m) { m = d; b = j; } } return b; };
  for (let r = 0; r < 7; r++) { const s = C.map(() => [0, 0, 0, 0]); P2.forEach(i => { const q = s[near(i)]; for (let j = 0; j < 3; j++) q[j] += t.px[i + j]; q[3]++; }); C = C.map((c, j) => s[j][3] ? s[j].slice(0, 3).map(v => v / s[j][3]) : c); } P2.map(i => [i, near(i)]).forEach(([i, j]) => { for (let q = 0; q < 3; q++) t.px[i + q] = C[j][q]; });
}

// ---------- Zurück-Taste und Tastatur ----------
window.appBack = () => { if (game) game(); else if (!sheet.hidden) closeSheet(); else if (ed) closeEd(); else if (P) home(); else return false; return true; };
addEventListener('keydown', e => { if (e.key === 'Escape') window.appBack(); if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'z' && !/INPUT/.test(document.activeElement.tagName) && sheet.hidden) { e.preventDefault(); if (ed) step(...(e.shiftKey ? ['redo', 'undo'] : ['undo', 'redo'])); else if (P) undoAll(); } });

// ---------- Im Spiel ansehen ----------
let game = null;
function gameView(path) {
  const B = ['item/diamond_sword', 'item/netherite_axe', 'item/mace', 'item/bow', 'item/ender_pearl', 'item/golden_apple', 'item/end_crystal', 'item/totem_of_undying', 'block/obsidian']; let sel = 0, own = true;
  if (path && /^(item|block)\//.test(path)) { const i = B.indexOf(path); if (i < 0) B[0] = path; else sel = i; }
  const d = document.createElement('div'); d.className = 'game'; d.setAttribute('role', 'dialog'); d.setAttribute('aria-label', 'Im Spiel ansehen');
  d.innerHTML = `<div class="gc"></div><canvas class="aim" width="15" height="15"></canvas><div class="gt"><button class="ib" id="gx" aria-label="Schließen">${ic('close')}</button><div class="seg"><button data-w="0">Vorher</button><button data-w="1" class="on">Dein Pack</button></div></div><canvas class="hud" width="728" height="136" aria-label="Hotbar, tippe auf ein Item"></canvas>`;
  document.body.append(d); let view = null; const T = n => own ? Packs.final(P, n) : Packs.baseTex(n), hud = $('.hud', d);
  const drawHud = () => {
    const g = hud.getContext('2d'); g.clearRect(0, 0, 728, 136); const im = (n, x, y, w, h) => { const t = T('gui/sprites/hud/' + n); if (t) g.drawImage(Fx.canvas(t), x * 4, y * 4, w * 4, h * 4); }; g.imageSmoothingEnabled = false;
    for (let i = 0; i < 10; i++) { im('heart/container', i * 8, 0, 9, 9); im('heart/' + (i === 9 ? 'half' : 'full'), i * 8, 0, 9, 9); im('food_empty', 173 - i * 8, 0, 9, 9); if (i < 9) im('food_full', 173 - i * 8, 0, 9, 9); }
    im('hotbar', 0, 11.5, 182, 22); B.forEach((n, i) => { const t = T(n), x = (3 + i * 20) * 4, y = 14.5 * 4; if (!t) return; if (/^block\/(?!cobweb)/.test(n)) Fx.cube(g, x + 32, y + 1, 29, t, t, { tint: Fx.TINT(n) }); else { const c = Fx.canvas(t), k = 64 / Math.max(c.width, c.height); g.imageSmoothingEnabled = false; g.drawImage(c, x, y, c.width * k, c.height * k); } }); g.imageSmoothingEnabled = false; im('hotbar_selection', sel * 20 - 1, 10.5, 24, 23);
    drawT($('.aim', d), T('gui/sprites/hud/crosshair'));
  };
  const build = () => { const cam = view?.cam; view?.stop(); const c = document.createElement('canvas'); $('.gc', d).replaceChildren(c); view = View3D.create(c, T, { mode: 'first' }); if (!view) { $('.gc', d).innerHTML = '<p style="padding:90px 20px">Dieses Gerät kann die 3D-Ansicht nicht anzeigen.</p>'; } else { if (cam) Object.assign(view.cam, cam); view.hold(B[sel]); } drawHud(); };
  hud.onclick = e => { const r = hud.getBoundingClientRect(); sel = Fx.clamp(Math.floor((e.clientX - r.left) / r.width * 9), 0, 8); view?.hold(B[sel]); drawHud(); };
  $$('[data-w]', d).forEach(b => b.onclick = () => { own = b.dataset.w === '1'; $$('[data-w]', d).forEach(x => x.classList.toggle('on', x === b)); build(); });
  game = () => { view?.stop(); d.remove(); game = null; }; $('#gx', d).onclick = () => game(); build(); $('#gx', d).focus({ preventScroll: true });
}

// ---------- Los ----------
async function start(h = {}) {
  await Packs.init();
  let L = []; try { L = await Packs.all(); } catch { }
  const p = h.id && L.find(q => q.id === h.id); if (p) { openPack(p, h.tab); if (h.path) openEd(h.path); } else await home();
}
const hot = window.claude?.hot; hot?.snapshot?.(() => { saveNow(); return P ? { id: P.id, tab, path: ed?.path } : {}; });
if (hot?.ready) hot.ready(start); else start(hot?.data ?? {});
}
