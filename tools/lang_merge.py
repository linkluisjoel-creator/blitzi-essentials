#!/usr/bin/env python3
"""Hilfsskript für die Entwicklung: fügt neue Übersetzungen ein.
Aufruf: python3 tools/lang_merge.py datei.json   (Format: {"key": ["deutsch", "english"], ...})

- Schlüssel "blitziessentials.…" landen im eigenen Sprachsystem: blitzi_lang/de.json und blitzi_lang/en.json
- alle anderen (z. B. Tastenbelegungen "key.…") in Minecrafts lang/de_de.json und lang/en_us.json"""
import json, sys, collections
assets = "src/main/resources/assets/blitziessentials/"
new = json.load(open(sys.argv[1], encoding="utf-8"))

def merge(path, items):
    if not items:
        return
    try:
        data = json.load(open(path, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
    except FileNotFoundError:
        data = collections.OrderedDict()
    data.update(items)
    data = collections.OrderedDict(sorted(data.items()))
    json.dump(data, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    open(path, "a", encoding="utf-8").write("\n")

for i, (mod_code, mc_code) in enumerate([("de", "de_de"), ("en", "en_us")]):
    merge(assets + "blitzi_lang/" + mod_code + ".json", {k: v[i] for k, v in new.items() if k.startswith("blitziessentials.")})
    merge(assets + "lang/" + mc_code + ".json", {k: v[i] for k, v in new.items() if not k.startswith("blitziessentials.")})
print("ok", len(new))
