# Gemeinsame Zeitleiste fuer Bild und Ton (alles in Beats, 140 BPM, 210 Beats = 90 s)
BPM = 140
B = 60.0 / BPM
DUR = 90.0


def T(b):
    return b * B


SCENES = [
    ('presents', 0, 6), ('hook', 6, 12), ('logo', 12, 22), ('menu', 22, 36),
    ('design', 36, 46), ('slot', 46, 58), ('kits', 58, 72), ('effects', 72, 104),
    ('pets', 104, 124), ('optik', 124, 168), ('extras', 168, 184), ('list', 184, 196),
    ('outro', 196, 210),
]

# Schnitte: Beat -> Art ('flash', 'glitch', 'big', 'soft')
CUTS = {6: 'flash', 12: 'big', 22: 'glitch', 36: 'flash', 46: 'glitch', 58: 'flash',
        72: 'big', 78: 'glitch', 84: 'glitch', 90: 'glitch', 96: 'glitch',
        104: 'soft', 124: 'big', 128: 'glitch', 133: 'flash', 138: 'glitch', 143: 'flash',
        148: 'glitch', 153: 'flash', 158: 'glitch', 163: 'flash', 168: 'flash',
        175: 'glitch', 184: 'glitch', 196: 'big'}

# Einschlaege (Kamera-Shake), Beat -> Staerke
IMPACTS = {1: 0.35, 6: 0.3, 7: 0.3, 8: 0.3, 9: 0.35, 10: 0.6, 12: 1.0, 16: 0.35, 20: 0.35,
           22: 0.25, 24: 0.3, 28: 0.2, 36: 0.25, 46: 0.25, 49: 0.35, 51: 0.3, 53: 0.2,
           53.5: 0.2, 54: 0.2, 58: 0.25, 68: 0.4, 72: 1.0, 73: 0.9, 79: 0.6, 84: 0.3,
           92: 0.7, 97: 0.6, 104: 0.15, 114: 0.3, 124: 1.0, 128: 0.35, 133: 0.3, 139: 0.4,
           143: 0.3, 150: 0.35, 153: 0.3, 158.5: 0.3, 159.5: 0.3, 160.5: 0.3, 161.5: 0.3,
           162.5: 0.3, 163: 0.3, 168: 0.4, 175: 0.3, 180: 0.3, 184: 0.3, 196: 1.0,
           197.5: 0.3, 199: 0.3, 200: 0.4}


def scene_at(b):
    for s in SCENES:
        if s[1] <= b < s[2]:
            return s
    return SCENES[-1]


# Soundeffekte: (Beat, Name, Lautstaerke, duck)
def sfx_events():
    ev = []
    for c, kind in CUTS.items():
        ev.append((c, 'whoosh', 0.55 if kind != 'soft' else 0.35, False))
        if kind == 'glitch':
            ev.append((c, 'glitch', 0.35, False))
    # Intro
    ev += [(0.15, 'crackle', 0.35, False), (1, 'impact_s', 0.8, True), (1, 'crackle', 0.6, False),
           (2.5, 'shine', 0.6, False)]
    # Hook
    for b in (6, 7, 8, 9):
        ev.append((b, 'slam', 0.75, True))
    ev.append((10, 'impact', 0.9, True))
    # Logo
    ev += [(12, 'impact', 1.0, True), (12, 'crackle', 0.8, False), (12.05, 'explosion', 0.5, True),
           (14, 'shine', 0.6, False), (16, 'crackle', 0.5, False), (20, 'crackle', 0.5, False)]
    # Menue
    ev += [(22, 'slam', 0.6, True), (23, 'keyclick', 0.9, True), (24, 'pop', 0.8, True)]
    for i in range(11):
        ev.append((24.6 + i * 0.16, 'pop', 0.3, False))
    ev += [(28, 'slam', 0.55, True), (29, 'click', 0.8, True), (30, 'click', 0.8, True)]
    for b in (31.5, 32, 32.5, 33):
        ev.append((b, 'tick', 0.6, False))
    ev.append((33.5, 'ding', 0.6, True))
    # Design
    ev += [(36, 'slam', 0.55, True), (37, 'slam', 0.5, True)]
    for b in (38, 40, 42, 44):
        ev.append((b, 'pop', 0.7, True))
        ev.append((b, 'whoosh_s', 0.3, False))
    ev.append((45, 'shine', 0.5, False))
    # Slot Lock
    ev += [(46, 'slam', 0.55, True), (47, 'slam', 0.6, True), (47.5, 'pop', 0.6, False),
           (49, 'lock', 1.0, True), (51, 'keyclick', 0.7, True), (51.2, 'error', 0.6, True),
           (53, 'lock', 0.8, True), (53.5, 'lock', 0.8, True), (54, 'lock', 0.8, True),
           (55, 'ding', 0.7, True)]
    # Kits
    ev += [(58, 'slam', 0.55, True), (59, 'slam', 0.6, True)]
    for i in range(36):
        b = 60 + i * (8 / 36)
        if i in (11, 26):
            ev.append((b, 'error', 0.55, True))
            ev.append((b + 0.5, 'ding', 0.4, True))
        else:
            ev.append((b, 'tick', 0.35, False))
    ev += [(68, 'ding', 0.9, True), (68, 'shine', 0.6, False)]
    # Effekte
    ev += [(72, 'slam', 0.6, True), (72.6, 'whoosh_s', 0.5, False), (73, 'explosion', 1.0, True),
           (73, 'impact', 0.8, True), (78.5, 'riser_s', 0.4, False), (79, 'explosion', 0.6, True),
           (79, 'shine', 0.8, False), (84, 'swirl', 0.7, False), (86, 'swirl', 0.5, False),
           (90, 'riser67', 0.6, False), (92, 'impact', 1.0, True), (92, 'shine', 0.6, False),
           (96, 'launch', 0.7, False), (97, 'explosion', 0.8, True), (97.1, 'crackle', 0.8, False),
           (99, 'crackle', 0.4, False), (101, 'crackle', 0.3, False)]
    # Begleiter
    for i in range(6):
        land = 105 + i * 1.3
        ev.append((land - 0.55, 'hop', 0.45, False))
        ev.append((land, 'hop', 0.7, True))
    ev += [(114, 'katana', 1.0, True), (116, 'flutter', 0.7, True), (117.5, 'shine', 0.5, False),
           (118.5, 'hop', 0.5, False)]
    # Optik
    ev += [(124, 'impact', 1.0, True), (124, 'crackle', 0.6, False), (128.3, 'shine', 0.7, False),
           (133.5, 'zoom', 0.6, True), (139, 'zoom', 0.9, True), (143.9, 'shine', 0.5, False),
           (145.6, 'shine', 0.6, False), (150, 'click', 0.9, True), (150.05, 'shine', 0.6, False)]
    for i in range(7):
        ev.append((153.5 + i * 0.4, 'pop', 0.55, False))
    for i, b in enumerate((158.5, 159.5, 160.5, 161.5, 162.5)):
        ev.append((b, 'hit', 0.85, True))
    for b, n in ((163.5, 'hit_crit'), (164.5, 'hit_bell'), (165.5, 'hit_pop'), (166.5, 'hit_crit'),
                 (167, 'hit_bell'), (167.5, 'hit_pop')):
        ev.append((b, n, 0.85, True))
    # Extras
    ev += [(168, 'slam', 0.55, True), (169, 'pop', 0.7, True), (171, 'pop', 0.7, True),
           (173, 'pop', 0.7, True), (175, 'slam', 0.55, True), (175.5, 'pop', 0.7, True)]
    for i in range(8):
        ev.append((176 + i * 0.5, 'tick', 0.4, False))
    ev += [(180, 'ding', 0.9, True), (180, 'shine', 0.5, False)]
    # Liste
    ev += [(184, 'slam', 0.55, True), (194, 'shine', 0.5, False)]
    # Outro
    ev += [(196, 'impact', 1.0, True), (196, 'crackle', 0.8, False), (197.5, 'slam', 0.6, True),
           (199, 'slam', 0.55, True), (200, 'ding', 0.8, True), (201, 'shine', 0.6, False)]
    return ev
