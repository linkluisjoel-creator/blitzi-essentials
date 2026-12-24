/* 3D-Ansicht (WebGL2): kleine Welt mit Sonne, Schatten, Himmel und Item in der Hand. Nutzt die Texturen des Packs. */
const View3D = (() => {
  const VS = `#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec3 n;layout(location=2)in vec3 t;layout(location=3)in float ao;layout(location=4)in vec3 c;
uniform mat4 VP,M,SM;out vec3 N,T,C,W,V;out vec4 Q;out float A;
void main(){vec4 w=M*vec4(p,1.);W=w.xyz;V=p;N=mat3(M)*n;T=t;A=ao;C=c;Q=SM*vec4(W+n*.03,1.);gl_Position=VP*w;}`;
  const FS = `#version 300 es
precision highp float;precision highp sampler2DArray;precision highp sampler2DShadow;
in vec3 N,T,C,W,V;in vec4 Q;in float A;uniform sampler2DArray tex;uniform sampler2DShadow sh;uniform vec3 L,eye;uniform float hand,dep;out vec4 o;
void main(){vec4 k=texture(tex,T);if(k.a<.45)discard;if(dep>.5){o=vec4(1);return;}
vec3 a=pow(k.rgb,vec3(2.2))*C,n=normalize(N);float s=1.;
if(hand<.5){vec3 q=Q.xyz*.5+.5;s=0.;for(int i=-1;i<2;i++)for(int j=-1;j<2;j++)s+=texture(sh,vec3(q.xy+vec2(i,j)/1500.,q.z-.0012));s/=9.;if(q.x<0.||q.y<0.||q.x>1.||q.y>1.)s=1.;}
float d=max(dot(n,L),0.);vec3 v=normalize(eye-W),h=normalize(L+v);float g=dot(a,vec3(.33));
vec3 sky=mix(vec3(.34,.27,.24),vec3(.5,.66,.95),n.y*.5+.5);
vec3 c=a*(vec3(1.62,1.34,1.02)*d*s+sky*.62*A*A)+vec3(1.,.9,.75)*pow(max(dot(n,h),0.),36.)*s*(hand>.5?.5:.1)*(.3+g);
if(hand<.5){float f=1.-exp(-pow(length(eye-W)/34.,3.));c=mix(c,vec3(.72,.80,.93),f);}
c=(c*(2.51*c+.03))/(c*(2.43*c+.59)+.14);o=vec4(pow(clamp(c,0.,1.),vec3(1./2.2)),1.);}`;
  const SV = `#version 300 es
void main(){vec2 p=vec2(gl_VertexID==1?3.:-1.,gl_VertexID==2?3.:-1.);gl_Position=vec4(p,.9999,1.);}`;
  const SF = `#version 300 es
precision highp float;uniform vec2 res;uniform mat3 R;uniform vec3 L,eye;uniform float f,tm;out vec4 o;
float h(vec2 p){return fract(sin(dot(p,vec2(12.98,78.23)))*43758.5);}
void main(){vec2 q=(gl_FragCoord.xy*2.-res)/res.y;vec3 d=normalize(R*vec3(q/f,-1.));float y=max(d.y,0.);
vec3 c=mix(vec3(.74,.84,.95),vec3(.18,.42,.82),pow(y,.55));float s=max(dot(d,L),0.);c+=vec3(1.,.75,.45)*(pow(s,10.)*.22);vec3 u=normalize(cross(L,vec3(0,1,0))),w=cross(u,L);vec2 b=vec2(dot(d,u),dot(d,w));if(s>0.&&max(abs(b.x),abs(b.y))<.055)c=vec3(1.,.98,.88);
if(d.y>.03){vec2 P=(eye.xz+d.xz/d.y*26.)/7.+tm*.03;vec2 g=floor(P);float n=h(floor(g/3.))*.55+h(g)*.45;if(n>.6)c=mix(c,vec3(1.),.82*smoothstep(.03,.2,d.y));}
o=vec4(c,1.);}`;
  const norm = a => { const l = Math.hypot(...a) || 1; return a.map(v => v / l); }, cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
  const mul = (a, b) => { const o = new Float32Array(16); for (let c = 0; c < 4; c++) for (let r = 0; r < 4; r++) for (let k = 0; k < 4; k++) o[c * 4 + r] += a[k * 4 + r] * b[c * 4 + k]; return o; };
  const persp = (f, asp, n, r) => new Float32Array([f / asp, 0, 0, 0, 0, f, 0, 0, 0, 0, (r + n) / (n - r), -1, 0, 0, 2 * r * n / (n - r), 0]);
  const ortho = (s, n, f) => new Float32Array([1 / s, 0, 0, 0, 0, 1 / s, 0, 0, 0, 0, -2 / (f - n), 0, 0, 0, -(f + n) / (f - n), 1]);
  const lookAt = (e, d) => { const z = norm(d.map(v => -v)), x = norm(cross([0, 1, 0], z)), y = cross(z, x); return { m: new Float32Array([x[0], y[0], z[0], 0, x[1], y[1], z[1], 0, x[2], y[2], z[2], 0, -dot(x, e), -dot(y, e), -dot(z, e), 1]), r: new Float32Array([...x, ...y, ...z]) }; };
  const ID = new Float32Array([1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]);
  const rot = (ax, a) => { const c = Math.cos(a), s = Math.sin(a), m = new Float32Array(ID); if (ax === 'x') { m[5] = c; m[6] = s; m[9] = -s; m[10] = c; } else if (ax === 'y') { m[0] = c; m[2] = -s; m[8] = s; m[10] = c; } else { m[0] = c; m[1] = s; m[4] = -s; m[5] = c; } return m; };
  const move = (x, y, z) => { const m = new Float32Array(ID); m[12] = x; m[13] = y; m[14] = z; return m; }, scale = s => { const m = new Float32Array(ID); m[0] = m[5] = m[10] = s; return m; };
  const LIGHT = norm([.52, .74, .42]);

  // ---------- Welt ----------
  const B = 'block/', G = [B + 'grass_block_top', B + 'grass_block_side', B + 'dirt'], one = n => [B + n, B + n, B + n];
  function world(has) {
    const m = new Map(), set = (x, y, z, t, o) => m.set(x + ',' + y + ',' + z, { t, ...o }), rn = (x, z) => { const s = Math.sin(x * 127.1 + z * 311.7) * 43758.5; return s - Math.floor(s); }, R = 13;
    const H = (x, z) => { const d = Math.hypot(x, z); if (d < 4.6) return 0; const hill = Math.max(0, 6.2 - Math.hypot(x + 7, z + 7) * .95), h2 = Math.max(0, 4 - Math.hypot(x - 9, z + 7) * .8); return Math.round(Math.max(hill, h2) + (d > 8 ? Math.sin(x * .7) * .5 + Math.cos(z * .6) * .5 : 0)); };
    const ores = ['deepslate_diamond_ore', 'diamond_ore', 'emerald_ore', 'gold_ore', 'redstone_ore', 'iron_ore', 'lapis_ore'];
    for (let x = -R; x <= R; x++) for (let z = -R; z <= R; z++) { if (Math.hypot(x, z) > R + .5) continue; const h = H(x, z), rock = h > 2; for (let y = -2; y <= h; y++) { const o = rn(x * 3 + y * 7, z * 5 + y); set(x, y, z, rock ? one(o > .82 ? ores[Math.floor(rn(z + y, x) * ores.length)] : o > .6 ? 'cobblestone' : 'stone') : y === h ? G : one('dirt'), { g: !rock && y === h }); } }
    const tree = (x, z, h, log, leaf) => { const y0 = H(x, z) + 1; for (let y = 0; y < h; y++) set(x, y0 + y, z, [B + log + '_top', B + log, B + log + '_top']); for (let a = -2; a <= 2; a++) for (let b = -2; b <= 2; b++) for (let c = -1; c <= 2; c++) { const d = Math.hypot(a, b, c * 1.25); if (d < 2.5 && !(a === 0 && b === 0 && c < 1) && (d < 2.1 || rn(a + x, b * 3 + c) > .4)) set(x + a, y0 + h - 1 + c, z + b, one(leaf), { leaf: 1 }); } };
    tree(-6, 0, 5, 'cherry_log', 'cherry_leaves'); tree(7, 0, 4, 'cherry_log', 'cherry_leaves'); tree(1, -8, 5, 'cherry_log', 'cherry_leaves');
    // kleine Mauer, Truhen-Ecke und PvP-Blöcke
    [[3, 1, -4, 'oak_planks'], [4, 1, -4, 'oak_planks'], [4, 2, -4, 'glass'], [3, 2, -4, 'bricks'], [5, 1, -4, 'bricks'], [5, 2, -4, 'bricks'], [5, 1, -3, 'oak_planks'], [-3, 1, -4, 'diamond_block'], [-2, 1, -4, 'gold_block'], [-3, 2, -4, 'glowstone'], [2, 0, 2, 'obsidian'], [3, 0, 2, 'crying_obsidian'], [2, 0, 3, 'obsidian'], [3, 0, 3, 'obsidian'], [-1, 1, -5, 'netherite_block'], [0, 1, -5, 'pink_wool'], [6, 1, -2, 'cherry_planks']].forEach(([x, y, z, n]) => set(x, y, z, one(n), n === 'glass' ? { leaf: 1 } : {}));
    set(4, 1, 0, [B + 'tnt_top', B + 'tnt_side', B + 'tnt_bottom']); set(5, 1, 0, [B + 'tnt_top', B + 'tnt_side', B + 'tnt_bottom']); set(5, 1, 1, [B + 'tnt_top', B + 'tnt_side', B + 'tnt_bottom']);
    const items = [['item/end_crystal', 2.5, 1, 2.5, .3], ['item/totem_of_undying', -2.5, 2, -3.5, .2], ['item/golden_apple', .5, 2, -4.5, 0]], plants = [];
    for (let x = -R; x <= R; x++) for (let z = -R; z <= R; z++) { const r = rn(x * 9.1, z * 4.7), h = H(x, z); if (h > 2 || m.has(`${x},${h + 1},${z}`) || !m.get(`${x},${h},${z}`)?.g) continue; if (r > .72 && has('block/short_grass')) plants.push(['block/short_grass', x, h + 1, z]); else if (r < .05 && has('block/poppy')) plants.push(['block/poppy', x, h + 1, z]); else if (r > .05 && r < .09 && has('block/dandelion')) plants.push(['block/dandelion', x, h + 1, z]); }
    return { m, items, plants };
  }
  const GRASS = [.35, .72, .18].map(v => v * 1.25);
  // Seiten: Normale, Ursprung, u-Achse, v-Achse (v zeigt nach unten), Textur 0 oben 1 Seite 2 unten
  const FACES = [[[0, 1, 0], [0, 1, 0], [1, 0, 0], [0, 0, 1], 0], [[0, -1, 0], [0, 0, 1], [1, 0, 0], [0, 0, -1], 2], [[0, 0, 1], [0, 1, 1], [1, 0, 0], [0, -1, 0], 1], [[0, 0, -1], [1, 1, 0], [-1, 0, 0], [0, -1, 0], 1], [[1, 0, 0], [1, 1, 1], [0, 0, -1], [0, -1, 0], 1], [[-1, 0, 0], [0, 1, 0], [0, 0, 1], [0, -1, 0], 1]];
  class Mesh {
    constructor() { this.d = []; }
    quad(P, n, uv, l, ao, c) { const o = [0, 1, 2, 2, 1, 3], flip = ao[1] + ao[2] < ao[0] + ao[3], k = flip ? [0, 1, 3, 0, 3, 2] : o; for (const i of k) this.d.push(...P[i], ...n, ...uv[i], l, ao[i], ...c); }
    box(x, y, z, lay, solid, tint) {
      for (const [n, o, u, v, ti] of FACES) {
        if (solid?.(x + n[0], y + n[1], z + n[2])) continue; const P = [], ao = [];
        for (let i = 0; i < 4; i++) { const a = i & 1, b = i >> 1, p = [0, 1, 2].map(k => o[k] + u[k] * a + v[k] * b); P.push([x + p[0], y + p[1], z + p[2]]); if (solid) { const su = a ? 1 : -1, sv = b ? 1 : -1, at = (i, j) => +!!solid(x + n[0] + u[0] * i * su + v[0] * j * sv, y + n[1] + u[1] * i * su + v[1] * j * sv, z + n[2] + u[2] * i * su + v[2] * j * sv), s1 = at(1, 0), s2 = at(0, 1); ao.push([1, .78, .6, .46][s1 && s2 ? 3 : s1 + s2 + at(1, 1)]); } else ao.push(1); }
        this.quad(P, n, [[0, 0], [1, 0], [0, 1], [1, 1]], lay[ti], ao, ti === 0 && tint ? tint : [1, 1, 1]);
      }
    }
    item(t, l, tr) { // Item mit Dicke aus den Pixeln
      const w = t.w, h = Fx.frameH(t), d = 1 / 32, on = (x, y) => x >= 0 && y >= 0 && x < w && y < h && t.px[(y * w + x) * 4 + 3] > 114, q = (P, n, uv) => this.quad(P.map(p => tr(p, 1)), tr(n, 0), uv, l, [1, 1, 1, 1], [1, 1, 1]), a = h / w;
      q([[-.5, a - .5, d], [.5, a - .5, d], [-.5, -.5, d], [.5, -.5, d]], [0, 0, 1], [[0, 0], [1, 0], [0, 1], [1, 1]]); q([[.5, a - .5, -d], [-.5, a - .5, -d], [.5, -.5, -d], [-.5, -.5, -d]], [0, 0, -1], [[1, 0], [0, 0], [1, 1], [0, 1]]);
      for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { if (!on(x, y)) continue; const X = x / w - .5, Y = a - .5 - y / w, e = 1 / w, uv = Array(4).fill([(x + .5) / w, (y + .5) / h]);
        if (!on(x, y - 1)) q([[X, Y, -d], [X + e, Y, -d], [X, Y, d], [X + e, Y, d]], [0, 1, 0], uv); if (!on(x, y + 1)) q([[X, Y - e, d], [X + e, Y - e, d], [X, Y - e, -d], [X + e, Y - e, -d]], [0, -1, 0], uv);
        if (!on(x - 1, y)) q([[X, Y, -d], [X, Y, d], [X, Y - e, -d], [X, Y - e, d]], [-1, 0, 0], uv); if (!on(x + 1, y)) q([[X + e, Y, d], [X + e, Y, -d], [X + e, Y - e, d], [X + e, Y - e, -d]], [1, 0, 0], uv); }
    }
  }
  const at = (x, y, z, r, s) => { const c = Math.cos(r), n = Math.sin(r); return (p, w) => { const a = p[0] * (w ? s : 1), b = p[1] * (w ? s : 1), e = p[2] * (w ? s : 1); return [a * c + e * n + (w ? x : 0), b + (w ? y + s / 2 : 0), -a * n + e * c + (w ? z : 0)]; }; };

  function create(cv, get, o = {}) { // get(pfad) → Bild; o: mode 'orbit' | 'first'
    const gl = cv.getContext('webgl2', { antialias: true, alpha: false, powerPreference: 'default' }); if (!gl) return null;
    const prog = (v, f) => { const p = gl.createProgram();[[gl.VERTEX_SHADER, v], [gl.FRAGMENT_SHADER, f]].forEach(([t, s]) => { const h = gl.createShader(t); gl.shaderSource(h, s); gl.compileShader(h); if (!gl.getShaderParameter(h, gl.COMPILE_STATUS) && !gl.isContextLost()) throw Error(gl.getShaderInfoLog(h)); gl.attachShader(p, h); }); gl.linkProgram(p); return new Proxy({ p }, { get: (t, k) => t[k] !== undefined ? t[k] : t[k] = gl.getUniformLocation(p, k) }); };
    let main, sky; try { main = prog(VS, FS); sky = prog(SV, SF); } catch (e) { console.warn(e); return null; }
    const names = [], lay = n => { let i = names.indexOf(n); if (i < 0) i = names.push(n) - 1; return i; };
    const has = n => !!get(n, true), W = world(has), solid = (x, y, z) => { const b = W.m.get(x + ',' + y + ',' + z); return b && !b.leaf; }, ws = new Mesh();
    for (const [k, b] of W.m) { const [x, y, z] = k.split(',').map(Number); if (y === -2 && Math.hypot(x, z) < 11) continue; ws.box(x, y, z, b.t.map(lay), solid, b.g ? GRASS : null); }
    W.plants.forEach(([n, x, y, z]) => { const l = lay(n), c = n.includes('grass') ? GRASS : [1, 1, 1]; [[.15, .15, .85, .85], [.15, .85, .85, .15]].forEach(([a, b, c1, d]) => ws.quad([[x + a, y + 1, z + b], [x + c1, y + 1, z + d], [x + a, y, z + b], [x + c1, y, z + d]], [0, 1, 0], [[0, 0], [1, 0], [0, 1], [1, 1]], l, [1, 1, .6, .6], c)); });
    W.items.forEach(([n, x, y, z, r]) => ws.item(get(n), lay(n), at(x, y, z, r, 1.15)));
    if (o.mode !== 'first') ws.item(get('item/diamond_sword'), lay('item/diamond_sword'), at(.3, .95, .8, .5, 2.6));
    const vao = m => { const a = gl.createVertexArray(), b = gl.createBuffer(); gl.bindVertexArray(a); gl.bindBuffer(gl.ARRAY_BUFFER, b); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array(m.d), gl.STATIC_DRAW); let f = 0;[3, 3, 3, 1, 3].forEach((n, i) => { gl.enableVertexAttribArray(i); gl.vertexAttribPointer(i, n, gl.FLOAT, false, 52, f); f += n * 4; }); return { a, b, n: m.d.length / 13 }; };
    const wv = vao(ws); ws.d = null; let hv = null, hm = null;
    // Texturen als Stapel, 128×128 je Bild
    const Z = 128, TX = gl.createTexture(), MAXL = names.length + 1, layer = (n, i) => {
      const t = get(n), px = new Uint8Array(Z * Z * 4); if (t) { const h = Fx.frameH(t); let r = 0, g = 0, b = 0, c = 0; for (let j = 0; j < t.w * h * 4; j += 4) if (t.px[j + 3] > 100) { r += t.px[j]; g += t.px[j + 1]; b += t.px[j + 2]; c++; } c ||= 1; for (let y = 0; y < Z; y++) for (let x = 0; x < Z; x++) { const s = (Math.floor(y * h / Z) * t.w + Math.floor(x * t.w / Z)) * 4, d = (y * Z + x) * 4, a = t.px[s + 3]; px[d] = a ? t.px[s] : r / c; px[d + 1] = a ? t.px[s + 1] : g / c; px[d + 2] = a ? t.px[s + 2] : b / c; px[d + 3] = a; } }
      gl.texSubImage3D(gl.TEXTURE_2D_ARRAY, 0, 0, 0, i, Z, Z, 1, gl.RGBA, gl.UNSIGNED_BYTE, px);
    };
    gl.activeTexture(gl.TEXTURE0); gl.bindTexture(gl.TEXTURE_2D_ARRAY, TX); gl.texStorage3D(gl.TEXTURE_2D_ARRAY, 6, gl.RGBA8, Z, Z, MAXL); names.forEach(layer); gl.generateMipmap(gl.TEXTURE_2D_ARRAY);
    gl.texParameteri(gl.TEXTURE_2D_ARRAY, gl.TEXTURE_MAG_FILTER, gl.NEAREST); gl.texParameteri(gl.TEXTURE_2D_ARRAY, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR); gl.texParameteri(gl.TEXTURE_2D_ARRAY, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE); gl.texParameteri(gl.TEXTURE_2D_ARRAY, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE); const af = gl.getExtension('EXT_texture_filter_anisotropic'); if (af) gl.texParameterf(gl.TEXTURE_2D_ARRAY, af.TEXTURE_MAX_ANISOTROPY_EXT, 4);
    // Schatten einmal berechnen
    const SZ = 2048, ST = gl.createTexture(), FB = gl.createFramebuffer(); gl.activeTexture(gl.TEXTURE1); gl.bindTexture(gl.TEXTURE_2D, ST); gl.texStorage2D(gl.TEXTURE_2D, 1, gl.DEPTH_COMPONENT24, SZ, SZ); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_COMPARE_MODE, gl.COMPARE_REF_TO_TEXTURE); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    const SM = mul(ortho(15, 1, 60), lookAt(LIGHT.map(v => v * 30), LIGHT.map(v => -v)).m);
    gl.enable(gl.DEPTH_TEST);
    const DT = gl.createTexture(); gl.activeTexture(gl.TEXTURE2); gl.bindTexture(gl.TEXTURE_2D, DT); gl.texStorage2D(gl.TEXTURE_2D, 1, gl.DEPTH_COMPONENT24, 1, 1); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_COMPARE_MODE, gl.COMPARE_REF_TO_TEXTURE); gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.NEAREST);
    gl.bindFramebuffer(gl.FRAMEBUFFER, FB); gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.DEPTH_ATTACHMENT, gl.TEXTURE_2D, ST, 0); gl.drawBuffers([gl.NONE]); gl.viewport(0, 0, SZ, SZ); gl.clear(gl.DEPTH_BUFFER_BIT); gl.useProgram(main.p); gl.uniform1i(main.tex, 0); gl.uniform1i(main.sh, 2); gl.uniformMatrix4fv(main.VP, false, SM); gl.uniformMatrix4fv(main.M, false, ID); gl.uniformMatrix4fv(main.SM, false, SM); gl.uniform1f(main.dep, 1); gl.bindVertexArray(wv.a); gl.drawArrays(gl.TRIANGLES, 0, wv.n); gl.bindFramebuffer(gl.FRAMEBUFFER, null); gl.uniform1f(main.dep, 0); gl.uniform1i(main.sh, 1);

    const cam = o.mode === 'first' ? { yaw: .12, pitch: -.12, eye: [0, 2.7, 6.2] } : { yaw: .1, pitch: .3, dist: 11.5 };
    let tm = 0, bob = 0;
    const hold = n => { if (hv) { gl.deleteVertexArray(hv.a); gl.deleteBuffer(hv.b); hv = null; } const t = n && get(n); if (!t) return; const M = new Mesh(), i = MAXL - 1; gl.activeTexture(gl.TEXTURE0); gl.bindTexture(gl.TEXTURE_2D_ARRAY, TX); layer(n, i); gl.generateMipmap(gl.TEXTURE_2D_ARRAY); const bl = /^block\/(?!cobweb)/.test(n) && Fx.frameH(t) === t.w; if (bl) M.box(-.5, -.5, -.5, [i, i, i], null, Fx.TINT(n) ? GRASS : null); else M.item(t, i, (p, w) => p); hv = vao(M); // Haltung wie in Minecrafts Modelldateien (firstperson_righthand)
      hm = bl ? mul(rot('y', Math.PI / 4), scale(.4)) : mul(move(1.13 / 16, 3.2 / 16, 1.13 / 16), mul(rot('y', -Math.PI / 2), mul(rot('z', 25 * Math.PI / 180), scale(.68)))); };
    const draw = () => {
      const d = Math.min(o.dpr || 2, devicePixelRatio || 1), w = Math.round(cv.clientWidth * d), h = Math.round(cv.clientHeight * d); if (!w || !h || gl.isContextLost()) return; if (cv.width !== w || cv.height !== h) { cv.width = w; cv.height = h; }
      const asp = w / h, f = (o.mode === 'first' ? 1.35 : 1.75) * Math.min(1, Math.max(.62, asp * .8)); let eye, dir;
      if (o.mode === 'first') { eye = cam.eye; const c = Math.cos(cam.pitch); dir = [Math.sin(cam.yaw) * c, Math.sin(cam.pitch), -Math.cos(cam.yaw) * c]; } else { const c = Math.cos(cam.pitch), T = [0, .9, 0]; eye = [T[0] + Math.sin(cam.yaw) * c * cam.dist, T[1] + Math.sin(cam.pitch) * cam.dist, T[2] + Math.cos(cam.yaw) * c * cam.dist]; dir = T.map((v, i) => v - eye[i]); }
      const V = lookAt(eye, dir), PJ = persp(f, asp, .05, 90); gl.viewport(0, 0, w, h); gl.clear(gl.DEPTH_BUFFER_BIT); gl.disable(gl.DEPTH_TEST); gl.useProgram(sky.p); gl.uniform2f(sky.res, w, h); gl.uniformMatrix3fv(sky.R, false, V.r); gl.uniform3fv(sky.L, LIGHT); gl.uniform3fv(sky.eye, eye); gl.uniform1f(sky.f, f); gl.uniform1f(sky.tm, tm); gl.drawArrays(gl.TRIANGLES, 0, 3); gl.enable(gl.DEPTH_TEST);
      gl.useProgram(main.p); gl.uniformMatrix4fv(main.VP, false, mul(PJ, V.m)); gl.uniformMatrix4fv(main.M, false, ID); gl.uniform3fv(main.L, LIGHT); gl.uniform3fv(main.eye, eye); gl.uniform1f(main.hand, 0); gl.bindVertexArray(wv.a); gl.drawArrays(gl.TRIANGLES, 0, wv.n);
      if (hv && o.mode === 'first') { gl.clear(gl.DEPTH_BUFFER_BIT); gl.uniformMatrix4fv(main.VP, false, persp(1.428, asp, .05, 10)); const half = Math.atan(asp / 1.428), ph = Math.max(0, .7 - half * .6), M0 = mul(move(.56, -.52 + Math.sin(bob * 1.6) * .006, -.72), hm); gl.uniformMatrix4fv(main.M, false, mul(move(0, -ph * .08, -ph * .55), mul(rot('y', ph), M0))); gl.uniform3fv(main.L, norm([-.25, .62, .74])); gl.uniform3f(main.eye, 0, 0, 0); gl.uniform1f(main.hand, 1); gl.bindVertexArray(hv.a); gl.drawArrays(gl.TRIANGLES, 0, hv.n); }
    };
    // Bewegung und Ziehen
    const still = matchMedia('(prefers-reduced-motion:reduce)').matches; let raf = 0, last = 0, drag = null, dead = false, seen = true;
    const io = new IntersectionObserver(e => { seen = e[e.length - 1].isIntersecting; }), ro = new ResizeObserver(() => draw()); io.observe(cv); ro.observe(cv);
    const tick = t => { if (dead) return; if (!cv.isConnected) return stop(); raf = requestAnimationFrame(tick); if (t - last < 30 || !seen) return; const dt = Math.min(.1, (t - last) / 1000); last = t; tm += dt; bob += dt; if (o.mode !== 'first' && !drag) cam.yaw += Math.cos(tm * .16) * dt * .07; draw(); };
    const stop = () => { if (dead) return; dead = true; cancelAnimationFrame(raf); io.disconnect(); ro.disconnect(); gl.getExtension('WEBGL_lose_context')?.loseContext(); };
    cv.onpointerdown = e => { cv.setPointerCapture(e.pointerId); drag = [e.clientX, e.clientY]; }; cv.onpointerup = cv.onpointercancel = () => drag = null;
    cv.onpointermove = e => { if (!drag) return; const dx = e.clientX - drag[0], dy = e.clientY - drag[1]; drag = [e.clientX, e.clientY]; if (o.mode === 'first') { cam.yaw -= dx * .006; cam.pitch = Math.max(-1.2, Math.min(1.1, cam.pitch + dy * .006)); } else { cam.yaw -= dx * .008; if (o.tilt !== false) cam.pitch = Math.max(.08, Math.min(1.1, cam.pitch + dy * .006)); } if (still) draw(); };
    if (still) draw(); else raf = requestAnimationFrame(tick);
    return { hold: n => { hold(n); draw(); }, stop, draw, cam, gl };
  }
  return { create };
})();
