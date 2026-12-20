#!/usr/bin/env python3
"""Hilfsskript für die Entwicklung: fügt neue Übersetzungen in de_de.json und en_us.json ein.
Aufruf: python3 tools/lang_merge.py datei.json   (Format: {"key": ["deutsch", "english"], ...})"""
import json, sys, collections
base = "src/main/resources/assets/blitziessentials/lang/"
new = json.load(open(sys.argv[1], encoding="utf-8"))
for i, lang in enumerate(["de_de", "en_us"]):
    path = base + lang + ".json"
    try:
        data = json.load(open(path, encoding="utf-8"), object_pairs_hook=collections.OrderedDict)
    except FileNotFoundError:
        data = collections.OrderedDict()
    for k, v in new.items():
        data[k] = v[i]
    data = collections.OrderedDict(sorted(data.items()))
    json.dump(data, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    open(path, "a", encoding="utf-8").write("\n")
print("ok", len(new))
