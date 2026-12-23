#!/usr/bin/env python3
"""
Blitzi Styles – zerlegt Texture Packs in einzelne Kategorien (pro Item).

Aufruf:
    python3 tools/styles_build.py <ordner-mit-zips> <vanilla-ordner> <de_de.json>

<vanilla-ordner> enthält assets/minecraft/{items,models/item,textures/item,lang/en_us.json}
aus der Minecraft-Client-Jar (zum Abgleich, welche Dateien zu welchem Item gehören).

Ausgabe: src/main/resources/assets/blitziessentials/styles/
  index.json        – Packs, Kategorien, Dateien
  b/<hash>.<endung> – jede Datei nur einmal (gleiche Dateien in mehreren Packs werden geteilt)
  icons/<pack>.png  – Pack-Bild 64×64
Die Mod baut daraus beim Anwenden ein eigenes Ressourcenpack (nur die gewählten Kategorien).
"""
import hashlib
import io
import json
import os
import re
import shutil
import sys
import zipfile
from collections import defaultdict

from PIL import Image

SRC, VAN, DE_LANG = sys.argv[1], sys.argv[2], sys.argv[3]
OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/blitziessentials/styles")
SKY_FACE = 512          # Kantenlänge einer Himmelsseite
MAX_TEX = 512           # größere Texturen (z. B. 4K-Packs) werden verkleinert
TARGET_FORMAT = 75      # Pack-Format von 1.21.11

de = json.load(open(DE_LANG, encoding="utf-8"))
en = json.load(open(os.path.join(VAN, "assets/minecraft/lang/en_us.json"), encoding="utf-8"))

# ---------------------------------------------------------------- Vanilla: Item → Modelle/Texturen
VITEMS = os.path.join(VAN, "assets/minecraft/items")
VMODELS = os.path.join(VAN, "assets/minecraft/models")


def norm(ref, kind):
    """'minecraft:item/x' / 'item/x' → ('minecraft', 'item/x')."""
    ns, _, p = ref.rpartition(":")
    return (ns or "minecraft", p)


def model_refs(obj, out):
    if isinstance(obj, dict):
        for k, v in obj.items():
            if k == "model" and isinstance(v, str):
                out.add(norm(v, "model"))
            else:
                model_refs(v, out)
    elif isinstance(obj, list):
        for v in obj:
            model_refs(v, out)


def vanilla_item(item):
    """Modelle (models/…) und Texturen (textures/…) eines Vanilla-Items."""
    models, textures = set(), set()
    try:
        d = json.load(open(os.path.join(VITEMS, item + ".json")))
    except Exception:
        return models, textures
    refs = set()
    model_refs(d, refs)
    todo = [r for r in refs if r[1].startswith("item/")]
    while todo:
        ns, p = todo.pop()
        if p in models:
            continue
        models.add(p)
        f = os.path.join(VMODELS, p + ".json")
        if not os.path.exists(f):
            continue
        m = json.load(open(f))
        for t in (m.get("textures") or {}).values():
            if isinstance(t, str) and not t.startswith("#"):
                tp = norm(t, "tex")[1]
                if tp.startswith("item/"):
                    textures.add(tp)
        par = m.get("parent")
        if par and norm(par, "model")[1].startswith("item/") and norm(par, "model")[1] not in ("item/generated", "item/handheld", "item/handheld_rod", "item/handheld_mace", "item/template_spawn_egg"):
            todo.append(norm(par, "model"))
    return models, textures


ITEM_FILES = {}
for f in sorted(os.listdir(VITEMS)):
    item = f[:-5]
    ms, ts = vanilla_item(item)
    if ts:
        ITEM_FILES[item] = (ms, ts)

TEX_OWNER = {}  # textures/item/x → item
for item, (ms, ts) in ITEM_FILES.items():
    for t in ts:
        TEX_OWNER.setdefault(t, item)
MODEL_OWNER = {}
for item, (ms, ts) in ITEM_FILES.items():
    for m in ms:
        MODEL_OWNER.setdefault(m, item)

# ---------------------------------------------------------------- Kategorien
SECTIONS = ["pvp", "weapons", "armor", "armor_body", "tools", "hud", "world", "items"]
PVP = ["ender_pearl", "totem_of_undying", "end_crystal", "wind_charge", "golden_apple", "enchanted_golden_apple",
       "experience_bottle", "firework_rocket", "splash_potion", "potion", "lingering_potion", "shield", "cobweb",
       "respawn_anchor", "obsidian", "glowstone", "elytra", "fishing_rod", "snowball", "egg", "arrow",
       "spectral_arrow", "tipped_arrow", "ender_eye", "lava_bucket", "water_bucket", "bucket", "milk_bucket",
       "cooked_beef", "golden_carrot", "carrot_on_a_stick", "flint_and_steel", "tnt", "chorus_fruit"]
WEAPON_RE = re.compile(r"_(sword|axe)$|^(mace|bow|crossbow|trident)$")
ARMOR_RE = re.compile(r"_(helmet|chestplate|leggings|boots)$|^turtle_helmet$")
TOOL_RE = re.compile(r"_(pickaxe|shovel|hoe)$|^(shears)$")

# Zusatz-Dateien außerhalb von textures/item (Entity-Texturen usw.)
EXTRA = {
    "end_crystal": [r"textures/entity/end_crystal/.*"],
    "shield": [r"textures/entity/shield/.*", r"textures/entity/shield_base(_nopattern)?\.png"],
    "elytra": [r"textures/entity/equipment/wings/elytra\.png"],
    "trident": [r"textures/entity/trident\.png"],
}
OLD_MOVE = {  # alter Pfad → neuer Pfad (ältere Packs)
    r"textures/entity/elytra\.png": "textures/entity/equipment/wings/elytra.png",
    r"textures/entity/shield_base\.png": "textures/entity/shield_base.png",
}
ARMOR_MATS = {"diamond": "diamond", "netherite": "netherite", "iron": "iron", "golden": "gold", "chainmail": "chainmail", "leather": "leather"}

# Oberfläche: Sprite-Gruppen (neue Pfade) + Ausschnitte aus alten icons.png / widgets.png (256er Raster)
HUD = {
    "hearts": (["textures/gui/sprites/hud/heart/.*"], {"icons": [((16, 0, 9, 9), "hud/heart/container"), ((52, 0, 9, 9), "hud/heart/full"), ((61, 0, 9, 9), "hud/heart/half")]}),
    "crosshair": (["textures/gui/sprites/hud/crosshair\\.png"], {"icons": [((0, 0, 15, 15), "hud/crosshair")]}),
    "hotbar": (["textures/gui/sprites/hud/hotbar(_selection|_offhand_left|_offhand_right)?\\.png"], {"widgets": [((0, 0, 182, 22), "hud/hotbar"), ((0, 22, 24, 23), "hud/hotbar_selection")]}),
    "food": (["textures/gui/sprites/hud/food_.*"], {"icons": [((16, 27, 9, 9), "hud/food_empty"), ((52, 27, 9, 9), "hud/food_full"), ((61, 27, 9, 9), "hud/food_half")]}),
    "armor_bar": (["textures/gui/sprites/hud/armor_.*"], {"icons": [((16, 9, 9, 9), "hud/armor_empty"), ((25, 9, 9, 9), "hud/armor_half"), ((34, 9, 9, 9), "hud/armor_full")]}),
    "xp_bar": (["textures/gui/sprites/hud/experience_bar_.*"], {"icons": [((0, 64, 182, 5), "hud/experience_bar_background"), ((0, 69, 182, 5), "hud/experience_bar_progress")]}),
    "buttons": (["textures/gui/sprites/widget/button(_highlighted|_disabled)?\\.png"], {"widgets": [((0, 66, 200, 20), "widget/button"), ((0, 86, 200, 20), "widget/button_highlighted"), ((0, 46, 200, 20), "widget/button_disabled")]}),
    "inventory": (["textures/gui/container/inventory\\.png"], {}),
    "font": (["textures/font/ascii\\.png"], {}),
}
WORLD = {
    "fire": ["textures/block/fire_[01]\\.png(\\.mcmeta)?"],
    "soul_fire": ["textures/block/soul_fire_[01]\\.png(\\.mcmeta)?"],
    "crit": ["textures/particle/(critical_hit|enchanted_hit)\\.png"],
    "obsidian_block": ["textures/block/(crying_)?obsidian\\.png(\\.mcmeta)?"],
    "anchor_block": ["textures/block/respawn_anchor_.*"],
    "glowstone_block": ["textures/block/glowstone\\.png"],
    "panorama": ["textures/gui/title/background/panorama_[0-5]\\.png"],
    "clouds": ["textures/environment/clouds\\.png"],
    "sun_moon": ["textures/environment/(sun|moon_phases)\\.png", "textures/environment/celestial/(sun|moon/.*)\\.png"],
}
NAMES = {
    "hearts": ("Herzen", "Hearts"), "crosshair": ("Fadenkreuz", "Crosshair"), "hotbar": ("Hotbar", "Hotbar"),
    "food": ("Hunger-Leiste", "Hunger bar"), "armor_bar": ("Rüstungs-Leiste", "Armor bar"), "xp_bar": ("XP-Leiste", "XP bar"),
    "buttons": ("Knöpfe", "Buttons"), "inventory": ("Inventar", "Inventory"), "font": ("Schrift", "Font"),
    "fire": ("Feuer", "Fire"), "soul_fire": ("Seelenfeuer", "Soul fire"), "crit": ("Krit-Partikel", "Crit particles"),
    "obsidian_block": ("Obsidian (Block)", "Obsidian (block)"), "anchor_block": ("Seelenanker (Block)", "Respawn anchor (block)"),
    "glowstone_block": ("Leuchtstein (Block)", "Glowstone (block)"), "panorama": ("Hauptmenü-Hintergrund", "Title background"),
    "clouds": ("Wolken", "Clouds"), "sun_moon": ("Sonne & Mond", "Sun & moon"), "sky": ("Himmel", "Sky"),
}
HUD_ICON = {"hearts": "golden_apple", "crosshair": "bow", "hotbar": "chest", "food": "cooked_beef", "armor_bar": "iron_chestplate",
            "xp_bar": "experience_bottle", "buttons": "stone_button", "inventory": "chest", "font": "writable_book",
            "fire": "flint_and_steel", "soul_fire": "soul_lantern", "crit": "diamond_sword", "obsidian_block": "obsidian",
            "anchor_block": "respawn_anchor", "glowstone_block": "glowstone", "panorama": "painting", "clouds": "white_wool",
            "sun_moon": "clock", "sky": "light_blue_stained_glass"}

# ---------------------------------------------------------------- Hilfen
os.makedirs(OUT, exist_ok=True)
for d in ("b", "icons"):
    shutil.rmtree(os.path.join(OUT, d), ignore_errors=True)
    os.makedirs(os.path.join(OUT, d))
STORED = {}


def png_shrink(data):
    """Riesige Texturen auf MAX_TEX begrenzen (Animationen: nur in der Breite)."""
    try:
        im = Image.open(io.BytesIO(data))
    except Exception:
        return data
    w, h = im.size
    if w <= MAX_TEX:
        return data
    s = MAX_TEX / w
    im = im.convert("RGBA").resize((MAX_TEX, max(1, round(h * s))), Image.LANCZOS)
    b = io.BytesIO()
    im.save(b, "PNG", optimize=True)
    return b.getvalue()


def store(data, ext):
    if ext == "png":
        data = png_shrink(data)
    h = hashlib.sha1(data).hexdigest()[:16]
    name = f"{h}.{ext}"
    if name not in STORED:
        with open(os.path.join(OUT, "b", name), "wb") as f:
            f.write(data)
        STORED[name] = len(data)
    return name


def clean_name(fn):
    n = fn[:-4] if fn.lower().endswith(".zip") else fn
    n = re.sub(r"[§&][0-9a-fk-or]", "", n, flags=re.I)
    n = re.sub(r"\s*\(\d+\)", "", n)
    n = re.sub(r"\s*-\s*Kopie$", "", n, flags=re.I)
    n = n.replace("_", " ").replace("´", "'").strip()
    n = re.sub(r"\s+", " ", n)
    return n


def slug(n):
    s = re.sub(r"[^a-z0-9]+", "_", n.lower()).strip("_")
    return s[:40]


class Pack:
    def __init__(self, path, fn):
        self.z = zipfile.ZipFile(path)
        self.files = {}
        names = [n for n in self.z.namelist() if "__MACOSX" not in n and not n.endswith("/") and not n.split("/")[-1].startswith(".")]
        mc = [n for n in names if n.endswith("pack.mcmeta")]
        root = min(mc, key=len)[: -len("pack.mcmeta")] if mc else ""
        self.root = root
        for n in names:
            if not n.startswith(root):
                continue
            rel = n[len(root):]
            if rel.startswith("assets/"):
                self.files[rel[len("assets/"):]] = n   # "minecraft/textures/…"
        self.name = clean_name(fn)
        self.id = slug(self.name)
        self.format = 0
        try:
            raw = self.z.read(min(mc, key=len)).decode("utf-8", "ignore")
            m = re.search(r'"pack_format"\s*:\s*(\d+)', raw)
            self.format = int(m.group(1)) if m else 0
        except Exception:
            pass
        icon = root + "pack.png"
        self.icon = self.z.read(icon) if icon in self.z.namelist() else None

    def has(self, p):
        return p in self.files

    def read(self, p):
        return self.z.read(self.files[p])

    def find(self, regex):
        r = re.compile("minecraft/" + regex + "$")
        return [p for p in self.files if r.match(p)]


def rewrite_model(pack, pid, data, own_models, own_textures, out, seen):
    """Modell-JSON: Verweise auf Pack-eigene Dateien auf eindeutige Pfade umbiegen und mitnehmen."""
    try:
        m = json.loads(data.decode("utf-8-sig"))
    except Exception:
        return None

    def tex(ref):
        if not isinstance(ref, str) or ref.startswith("#"):
            return ref
        ns, p = norm(ref, "tex")
        src = f"{ns}/textures/{p}.png"
        if not pack.has(src):
            return ref  # Vanilla-Textur
        if ns == "minecraft" and p in own_textures:
            add(src, f"minecraft/textures/{p}.png")
            return ref
        new = f"item/bs/{pid}/{ns}/{p}"
        add(src, f"minecraft/textures/{new}.png")
        return "minecraft:" + new

    def add(src, dest):
        if dest in seen:
            return
        seen.add(dest)
        out.append([store(pack.read(src), "png"), dest])
        if pack.has(src + ".mcmeta"):
            out.append([store(pack.read(src + ".mcmeta"), "mcmeta"), dest + ".mcmeta"])

    if isinstance(m.get("textures"), dict):
        m["textures"] = {k: tex(v) for k, v in m["textures"].items()}
    par = m.get("parent")
    if isinstance(par, str):
        ns, p = norm(par, "model")
        src = f"{ns}/models/{p}.json"
        if pack.has(src):
            if ns == "minecraft" and p in own_models:
                dest = f"minecraft/models/{p}.json"
                newref = par
            else:
                newref = f"minecraft:item/bs/{pid}/{ns}/{p}"
                dest = f"minecraft/models/item/bs/{pid}/{ns}/{p}.json"
            if dest not in seen:
                seen.add(dest)
                sub = rewrite_model(pack, pid, pack.read(src), own_models, own_textures, out, seen)
                if sub is not None:
                    out.append([store(sub, "json"), dest])
            m["parent"] = newref
    return json.dumps(m, separators=(",", ":")).encode()


def rewrite_items_def(pack, pid, data, own_models, own_textures, out, seen):
    try:
        d = json.loads(data.decode("utf-8-sig"))
    except Exception:
        return None

    def walk(o):
        if isinstance(o, dict):
            for k, v in list(o.items()):
                if k == "model" and isinstance(v, str):
                    ns, p = norm(v, "model")
                    src = f"{ns}/models/{p}.json"
                    if pack.has(src):
                        if ns == "minecraft" and p in own_models:
                            dest, ref = f"minecraft/models/{p}.json", v
                        else:
                            dest, ref = f"minecraft/models/item/bs/{pid}/{ns}/{p}.json", f"minecraft:item/bs/{pid}/{ns}/{p}"
                        if dest not in seen:
                            seen.add(dest)
                            sub = rewrite_model(pack, pid, pack.read(src), own_models, own_textures, out, seen)
                            if sub is not None:
                                out.append([store(sub, "json"), dest])
                        o[k] = ref
                else:
                    walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(d)
    return json.dumps(d, separators=(",", ":")).encode()


def crop_old(pack, sheet, regions):
    src = f"minecraft/textures/gui/{sheet}.png"
    if not pack.has(src):
        return []
    try:
        im = Image.open(io.BytesIO(pack.read(src))).convert("RGBA")
    except Exception:
        return []
    s = im.width / 256
    out = []
    for (x, y, w, h), dest in regions:
        c = im.crop((round(x * s), round(y * s), round((x + w) * s), round((y + h) * s)))
        if c.getextrema()[3][1] == 0:
            continue  # leer
        b = io.BytesIO()
        c.save(b, "PNG", optimize=True)
        out.append([store(b.getvalue(), "png"), f"minecraft/textures/gui/sprites/{dest}.png"])
    return out


# ---------------------------------------------------------------- Himmel (OptiFine/MCPatcher → 6 Seiten)
def parse_props(t):
    d = {}
    for line in t.splitlines():
        if "=" in line and not line.strip().startswith("#"):
            k, _, v = line.partition("=")
            d[k.strip()] = v.strip()
    return d


def sky_faces(pack):
    """Wählt die Haupt-Ebene (blend=replace, sonst größtes Bild) und schneidet 6 Seiten aus dem 3×2-Raster."""
    best = None
    for p in pack.files:
        m = re.match(r"minecraft/(optifine|mcpatcher)/sky/world0/(.+)\.properties$", p)
        if not m:
            continue
        props = parse_props(pack.read(p).decode("utf-8", "ignore"))
        src = props.get("source")
        base = p.rsplit("/", 1)[0]
        if src:
            src = src.replace("./", base + "/", 1) if src.startswith("./") else ("minecraft/" + src.split(":")[-1] if src.startswith(("optifine", "mcpatcher", "minecraft:")) else base + "/" + src)
        else:
            src = p[:-len(".properties")] + ".png"
        if not pack.has(src):
            continue
        blend = props.get("blend", "add")
        # Tag-Ebene bevorzugen: ersetzt den Himmel und ist mittags sichtbar
        day = props.get("startFadeIn") is None or _covers_noon(props)
        score = (blend in ("replace", "alpha"), day, pack.z.getinfo(pack.files[src]).file_size)
        if best is None or score > best[0]:
            best = (score, src)
    if best is None:
        return None
    try:
        im = Image.open(io.BytesIO(pack.read(best[1]))).convert("RGB")
    except Exception:
        return None
    if abs(im.width / im.height - 1.5) > 0.05:
        return None
    fw = im.width // 3
    # OptiFine-Raster: oben [unten, oben, Süden?] … Reihenfolge wie MCPatcher:
    # Zeile 0: down, up, south | Zeile 1: west, north, east
    cells = {"down": (0, 0), "up": (1, 0), "south": (2, 0), "west": (0, 1), "north": (1, 1), "east": (2, 1)}
    out = {}
    for k, (cx, cy) in cells.items():
        c = im.crop((cx * fw, cy * fw, (cx + 1) * fw, (cy + 1) * fw)).resize((SKY_FACE, SKY_FACE), Image.LANCZOS)
        out[k] = c
    return out


def _t(s):
    try:
        h, m = s.split(":")
        return int(h) * 60 + int(m)
    except Exception:
        return None


def _covers_noon(p):
    a, b = _t(p.get("endFadeIn", "")), _t(p.get("startFadeOut", p.get("endFadeOut", "")))
    if a is None or b is None:
        return False
    noon = 12 * 60
    return (a <= noon <= b) if a <= b else (noon >= a or noon <= b)


# ---------------------------------------------------------------- Hauptlauf
zips = sorted(f for f in os.listdir(SRC) if f.endswith(".zip"))
names = json.load(open(os.path.join(SRC, "names.json"))) if os.path.exists(os.path.join(SRC, "names.json")) else {}
packs = []
used_ids = set()
for f in zips:
    entry = names.get(f, f)
    # names.json: "Name.zip" oder {"name": "Anzeigename", "id": "feste_id"} (gleiche Namen, eigene IDs)
    if isinstance(entry, dict):
        p = Pack(os.path.join(SRC, f), entry["name"] + ".zip")
        p.id = entry["id"]
    else:
        p = Pack(os.path.join(SRC, f), entry)
    if p.id in used_ids:
        n = 2
        while f"{p.id}_{n}" in used_ids:
            n += 1
        p.id, p.name = f"{p.id}_{n}", f"{p.name} {n}"
    used_ids.add(p.id)
    packs.append(p)

cats = {}  # id → {section, de, en, icon, packs: {pid: [[blob, dest], …]}, preview: {pid: blob}}


def cat(cid, section, de_name, en_name, icon):
    if cid not in cats:
        cats[cid] = {"id": cid, "section": section, "de": de_name, "en": en_name, "icon": icon, "packs": {}, "preview": {}}
    return cats[cid]


def section_of(item):
    if item in PVP:
        return "pvp"
    if WEAPON_RE.search(item):
        return "weapons"
    if ARMOR_RE.search(item):
        return "armor"
    if TOOL_RE.search(item):
        return "tools"
    return "items"


skies_seen = {}
for pack in packs:
    pid = pack.id
    # --- Items
    for item, (ms, ts) in ITEM_FILES.items():
        hit_t = [t for t in ts if pack.has(f"minecraft/textures/{t}.png")]
        hit_m = [m for m in ms if pack.has(f"minecraft/models/{m}.json")]
        hit_i = pack.has(f"minecraft/items/{item}.json")
        extra = [x for r in EXTRA.get(item, []) for x in pack.find(r)]
        if not (hit_t or hit_m or extra):
            continue
        out, seen = [], set()
        for t in sorted(hit_t):
            src = f"minecraft/textures/{t}.png"
            seen.add(src)
            out.append([store(pack.read(src), "png"), src])
            if pack.has(src + ".mcmeta"):
                out.append([store(pack.read(src + ".mcmeta"), "mcmeta"), src + ".mcmeta"])
        for m in sorted(hit_m):
            dest = f"minecraft/models/{m}.json"
            if dest in seen:
                continue
            seen.add(dest)
            data = rewrite_model(pack, pid, pack.read(dest), ms, ts, out, seen)
            if data is not None:
                out.append([store(data, "json"), dest])
        if hit_i and pack.format >= 46:
            dest = f"minecraft/items/{item}.json"
            data = rewrite_items_def(pack, pid, pack.read(dest), ms, ts, out, seen)
            if data is not None:
                out.append([store(data, "json"), dest])
        for x in extra:
            if x not in seen:
                seen.add(x)
                out.append([store(pack.read(x), x.rsplit(".", 1)[-1]), x])
        if not out:
            continue
        c = cat(item, section_of(item), de.get(f"item.minecraft.{item}", de.get(f"block.minecraft.{item}", item)),
                en.get(f"item.minecraft.{item}", en.get(f"block.minecraft.{item}", item)), item)
        c["packs"][pid] = out
        main = f"minecraft/textures/item/{item}.png"
        prev = next((b for b, d in out if d == main), None) or next((b for b, d in out if d.endswith(".png") and "/item/" in d), None) or next((b for b, d in out if d.endswith(".png")), None)
        if prev:
            c["preview"][pid] = prev

    # --- alte Rüstungs-Texturen (textures/models/armor) + neue (equipment)
    for mat, eq in ARMOR_MATS.items():
        out = []
        for p in pack.find(f"textures/entity/equipment/humanoid(_leggings)?/{eq}\\.png"):
            out.append([store(pack.read(p), "png"), p])
        if not out:
            for layer, folder in (("1", "humanoid"), ("2", "humanoid_leggings")):
                p = f"minecraft/textures/models/armor/{eq}_layer_{layer}.png"
                if pack.has(p):
                    out.append([store(pack.read(p), "png"), f"minecraft/textures/entity/equipment/{folder}/{eq}.png"])
        if out:
            de_n = de.get(f"item.minecraft.{mat}_chestplate", mat)
            c = cat(f"body_{mat}", "armor_body", f"{de_n} (am Körper)".replace("brustplatte", "rüstung").replace("Brustplatte", "Rüstung"),
                    en.get(f"item.minecraft.{mat}_chestplate", mat).replace("Chestplate", "Armor") + " (worn)", f"{mat}_chestplate")
            c["packs"][pid] = out
            c["preview"][pid] = out[0][0]

    # --- Elytra (alter Pfad)
    if pack.has("minecraft/textures/entity/elytra.png") and "elytra" in cats and pid in cats["elytra"]["packs"]:
        cats["elytra"]["packs"][pid].append([store(pack.read("minecraft/textures/entity/elytra.png"), "png"), "minecraft/textures/entity/equipment/wings/elytra.png"])

    # --- Oberfläche
    for cid, (regs, old) in HUD.items():
        out = []
        for r in regs:
            for p in pack.find(r):
                out.append([store(pack.read(p), p.rsplit(".", 1)[-1]), p])
        if not out:
            for sheet, regions in old.items():
                out += crop_old(pack, sheet, regions)
        if any(d.endswith(".png") for b, d in out):
            c = cat(cid, "hud", *NAMES[cid], HUD_ICON[cid])
            c["packs"][pid] = out
            c["preview"][pid] = next(b for b, d in out if d.endswith(".png"))

    # --- Welt
    for cid, regs in WORLD.items():
        out = []
        for r in regs:
            for p in pack.find(r):
                out.append([store(pack.read(p), p.rsplit(".", 1)[-1]), p])
        if any(d.endswith(".png") for b, d in out):
            c = cat(cid, "world", *NAMES[cid], HUD_ICON[cid])
            c["packs"][pid] = out
            c["preview"][pid] = next(b for b, d in out if d.endswith(".png"))

    # --- Himmel
    faces = sky_faces(pack)
    if faces:
        key = hashlib.sha1(faces["north"].tobytes() + faces["up"].tobytes()).hexdigest()
        if key not in skies_seen:
            skies_seen[key] = pid
            out = []
            for k, im in faces.items():
                b = io.BytesIO()
                im.save(b, "PNG", optimize=True)
                out.append([store(b.getvalue(), "png"), f"sky/{k}.png"])
            # Vorschau: Norden-Seite verkleinert
            b = io.BytesIO()
            faces["north"].resize((64, 64), Image.LANCZOS).save(b, "PNG")
            c = cat("sky", "world", *NAMES["sky"], HUD_ICON["sky"])
            c["packs"][pid] = out
            c["preview"][pid] = store(b.getvalue(), "png")

    # --- Pack-Bild
    if pack.icon:
        try:
            im = Image.open(io.BytesIO(pack.icon)).convert("RGBA").resize((64, 64), Image.LANCZOS)
            im.save(os.path.join(OUT, "icons", pid + ".png"), optimize=True)
        except Exception:
            pass

# Reihenfolge: Abschnitt, dann wie viele Packs, dann Name
order = sorted(cats.values(), key=lambda c: (SECTIONS.index(c["section"]), -len(c["packs"]), c["de"]))
index = {
    "version": 1,
    "packs": [{"id": p.id, "name": p.name, "format": p.format, "old": p.format < 34 and p.format != 0,
               "icon": os.path.exists(os.path.join(OUT, "icons", p.id + ".png"))} for p in packs],
    "sections": SECTIONS,
    "categories": order,
}
with open(os.path.join(OUT, "index.json"), "w", encoding="utf-8") as f:
    json.dump(index, f, ensure_ascii=False, separators=(",", ":"))

total = sum(STORED.values())
print(f"{len(packs)} Packs, {len(cats)} Kategorien, {len(STORED)} Dateien, {total / 1e6:.1f} MB")
by = defaultdict(int)
for c in order:
    by[c["section"]] += 1
print(dict(by))
