# Baut eine unsignierte APK ohne Android-SDK: binäres AndroidManifest.xml, resources.arsc (ein Icon),
# classes.dex und assets/index.html. Danach: signieren mit apksig (Sign.java).
# Aufruf: python3 mkapk.py classes.dex index.html icon.png out.apk
import struct, sys, zipfile, zlib

A = 'http://schemas.android.com/apk/res/android'
ATTR = {'theme': 0x01010000, 'label': 0x01010001, 'icon': 0x01010002, 'name': 0x01010003, 'exported': 0x01010010,
        'configChanges': 0x0101001f, 'minSdkVersion': 0x0101020c, 'versionCode': 0x0101021b, 'versionName': 0x0101021c,
        'targetSdkVersion': 0x01010270, 'allowBackup': 0x01010280, 'hardwareAccelerated': 0x010102d3}
T_REF, T_STR, T_DEC, T_HEX, T_BOOL = 0x01, 0x03, 0x10, 0x11, 0x12


def pool(strings):
    """String-Pool (UTF-16)."""
    offs, data = [], b''
    for s in strings:
        offs.append(len(data))
        u = s.encode('utf-16-le')
        data += struct.pack('<H', len(s)) + u + b'\0\0'
    while len(data) % 4:
        data += b'\0'
    hdr = 28
    start = hdr + 4 * len(strings)
    body = b''.join(struct.pack('<I', o) for o in offs) + data
    return struct.pack('<HHIIIIII', 0x0001, hdr, hdr + len(body), len(strings), 0, 0, start, 0) + body


def axml(tree):
    """tree = (tag, [(name, type, value)], [kinder]); Attribute ohne ':' = ohne Namespace."""
    attr_names = []
    others = []

    def collect(n):
        tag, attrs, kids = n
        for (k, t, v) in attrs:
            if k in ATTR:
                if k not in attr_names: attr_names.append(k)
            elif k not in others: others.append(k)
            if t == T_STR and v not in others: others.append(v)
        if tag not in others: others.append(tag)
        for c in kids: collect(c)
    collect(tree)
    attr_names.sort(key=lambda k: ATTR[k])
    strings = attr_names + [s for s in others if s not in attr_names] + ['android', A]
    idx = {s: i for i, s in enumerate(strings)}
    resmap = struct.pack('<HHI', 0x0180, 8, 8 + 4 * len(attr_names)) + b''.join(struct.pack('<I', ATTR[k]) for k in attr_names)
    NS, PRE = idx[A], idx['android']
    out = [struct.pack('<HHIIIII', 0x0100, 16, 24, 1, 0xFFFFFFFF, PRE, NS)]

    def emit(n):
        tag, attrs, kids = n
        attrs = sorted(attrs, key=lambda a: ATTR.get(a[0], 0xFFFFFFFF) if a[0] in ATTR else -1)
        ab = b''
        for (k, t, v) in attrs:
            ns = NS if k in ATTR else 0xFFFFFFFF
            raw = idx[v] if t == T_STR else 0xFFFFFFFF
            data = idx[v] if t == T_STR else (v & 0xFFFFFFFF)
            ab += struct.pack('<IIIHBBI', ns, idx[k], raw, 8, 0, t, data)
        body = struct.pack('<IIHHHHHH', 0xFFFFFFFF, idx[tag], 20, 20, len(attrs), 0, 0, 0) + ab
        out.append(struct.pack('<HHIII', 0x0102, 16, 16 + len(body), 1, 0xFFFFFFFF) + body)
        for c in kids: emit(c)
        out.append(struct.pack('<HHIIIII', 0x0103, 16, 24, 1, 0xFFFFFFFF, 0xFFFFFFFF, idx[tag]))
    emit(tree)
    out.append(struct.pack('<HHIIIII', 0x0101, 16, 24, 1, 0xFFFFFFFF, PRE, NS))
    body = pool(strings) + resmap + b''.join(out)
    return struct.pack('<HHI', 0x0003, 8, 8 + len(body)) + body


def arsc(pkg, path):
    """resources.arsc mit genau einer Ressource: drawable/icon -> path (ID 0x7f010000)."""
    gpool = pool([path])
    tpool, kpool = pool(['drawable']), pool(['icon'])
    spec = struct.pack('<HHIBBHI', 0x0202, 16, 20, 1, 0, 0, 1) + struct.pack('<I', 0)
    cfg = struct.pack('<I', 64) + b'\0' * 60
    entries = struct.pack('<HHI', 8, 0, 0) + struct.pack('<HBBI', 8, 0, T_STR, 0)
    thdr = 20 + 64
    ttype = struct.pack('<HHIBBHII', 0x0201, thdr, thdr + 4 + len(entries), 1, 0, 0, 1, thdr + 4) + cfg + struct.pack('<I', 0) + entries
    name = pkg.encode('utf-16-le')[:254].ljust(256, b'\0')
    phdr = 288
    body = tpool + kpool + spec + ttype
    pk = struct.pack('<HHII', 0x0200, phdr, phdr + len(body), 0x7f) + name + struct.pack('<IIIII', phdr, 0, phdr + len(tpool), 0, 0) + body
    return struct.pack('<HHII', 0x0002, 12, 12 + len(gpool) + len(pk), 1) + gpool + pk


def manifest(pkg):
    act = ('activity', [('name', T_STR, pkg + '.MainActivity'), ('exported', T_BOOL, -1), ('configChanges', T_HEX, 0x4a0)], [
        ('intent-filter', [], [('action', [('name', T_STR, 'android.intent.action.MAIN')], []),
                               ('category', [('name', T_STR, 'android.intent.category.LAUNCHER')], [])])])
    app = ('application', [('label', T_STR, 'Blitzi Keygen'), ('icon', T_REF, 0x7f010000), ('theme', T_REF, 16974382),
                           ('allowBackup', T_BOOL, 0), ('hardwareAccelerated', T_BOOL, -1)], [act])
    sdk = ('uses-sdk', [('minSdkVersion', T_DEC, 24), ('targetSdkVersion', T_DEC, 30)], [])
    return axml(('manifest', [('package', T_STR, pkg), ('versionCode', T_DEC, 1), ('versionName', T_STR, '1.0')], [sdk, app]))


def write_aligned(out, files):
    """ZIP schreiben; unkomprimierte Einträge auf 4 Byte ausrichten (wie zipalign)."""
    with open(out, 'wb') as f:
        cd = b''
        for name, data, store in files:
            nb = name.encode()
            crc = zlib.crc32(data) & 0xFFFFFFFF
            if store:
                comp, method = data, 0
            else:
                c = zlib.compressobj(9, zlib.DEFLATED, -15)
                comp, method = c.compress(data) + c.flush(), 8
            off = f.tell()
            extra = b''
            if store:
                pad = (4 - (off + 30 + len(nb)) % 4) % 4
                extra = b'\0' * pad
            f.write(struct.pack('<IHHHHHIIIHH', 0x04034b50, 20, 0, method, 0, 0x21, crc, len(comp), len(data), len(nb), len(extra)) + nb + extra + comp)
            cd += struct.pack('<IHHHHHHIIIHHHHHII', 0x02014b50, 20, 20, 0, method, 0, 0x21, crc, len(comp), len(data), len(nb), 0, 0, 0, 0, 0, off) + nb
        cdo = f.tell()
        f.write(cd)
        f.write(struct.pack('<IHHHHIIH', 0x06054b50, 0, 0, len(files), len(files), len(cd), cdo, 0))


if __name__ == '__main__':
    dex, html, icon, out = sys.argv[1:5]
    pkg = 'de.blitzi.keygen'
    write_aligned(out, [
        ('AndroidManifest.xml', manifest(pkg), False),
        ('resources.arsc', arsc(pkg, 'res/drawable/icon.png'), True),
        ('classes.dex', open(dex, 'rb').read(), False),
        ('res/drawable/icon.png', open(icon, 'rb').read(), True),
        ('assets/index.html', open(html, 'rb').read(), False),
    ])
    print('ok', out)
