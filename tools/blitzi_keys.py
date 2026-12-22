#!/usr/bin/env python3
"""
Blitzi-Essentials Key-Werkzeug (wird von den GitHub-Workflows benutzt, geht aber auch am PC).

  python3 tools/blitzi_keys.py generate
      -> erzeugt ein neues Ed25519-Schlüsselpaar.
         Gibt den ÖFFENTLICHEN Schlüssel (Base64) und den PRIVATEN Schlüssel (Base64, eine Zeile) aus.

  BLITZI_PRIVATE_KEY=... python3 tools/blitzi_keys.py sign <IGN>          (Key für Blitzi Essentials)
  BLITZI_PRIVATE_KEY=... python3 tools/blitzi_keys.py sign-styles <IGN>   (extra Key für Blitzi Styles)
      -> erzeugt den Key für einen Minecraft-Namen (z. B. BLITZI-XXXXX-XXXXX-...)

  BLITZI_PRIVATE_KEY=... python3 tools/blitzi_keys.py sign-update <SHA256-HEX>
      -> Signatur für ein Update (Base64), wird vom Release-Workflow benutzt

  python3 tools/blitzi_keys.py verify <IGN> <KEY> <PUBLIC-KEY-BASE64> [styles]
      -> prüft einen Key (zum Testen)

Der private Schlüssel kommt NIEMALS ins Repository – nur ins GitHub-Secret BLITZI_PRIVATE_KEY.
"""
import base64
import re
import sys
import os

from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey, Ed25519PublicKey
from cryptography.hazmat.primitives import serialization

# Crockford-Base32 (ohne I, L, O, U -> gut abzutippen)
ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"


def b32encode(data: bytes) -> str:
    bits = int.from_bytes(data, "big")
    nbits = len(data) * 8
    pad = (5 - nbits % 5) % 5
    bits <<= pad
    nbits += pad
    out = []
    for i in range(nbits // 5):
        shift = nbits - 5 * (i + 1)
        out.append(ALPHABET[(bits >> shift) & 31])
    return "".join(out)


def b32decode(text: str, nbytes: int) -> bytes:
    text = text.upper().replace("O", "0").replace("I", "1").replace("L", "1")
    bits = 0
    for ch in text:
        bits = (bits << 5) | ALPHABET.index(ch)
    nbits = len(text) * 5
    extra = nbits - nbytes * 8
    if extra < 0:
        raise ValueError("Key zu kurz")
    return (bits >> extra).to_bytes(nbytes, "big")


def format_key(sig: bytes) -> str:
    s = b32encode(sig)
    groups = [s[i:i + 5] for i in range(0, len(s), 5)]
    return "BLITZI-" + "-".join(groups)


def parse_key(key: str) -> bytes:
    k = re.sub(r"[\s-]", "", key.strip().upper())
    if k.startswith("BLITZI"):
        k = k[len("BLITZI"):]
    return b32decode(k, 64)


def ign_message(ign: str, prefix: str = "") -> bytes:
    """Signiert wird prefix + Name in Kleinbuchstaben ("" = Essentials, "styles:" = Styles)."""
    return (prefix + ign.strip().lower()).encode("utf-8")


def _seed_candidates(raw: str):
    """Liefert mögliche 32-Byte-Seeds: akzeptiert die Base64-Zeile oder die ganze Sicherungsdatei
    (Kommentarzeilen, Leerzeichen, Anführungszeichen, unsichtbare Zeichen werden ignoriert)."""
    raw = raw.replace("\ufeff", "").replace("\u200b", "").replace("\u00a0", " ")
    lines = [l.strip().strip('"').strip("'") for l in raw.splitlines()]
    lines = [l for l in lines if l and not l.startswith("#")]
    # 1) jede Zeile einzeln, 2) alles zusammen (falls der Umbruch mitten in der Zeile war)
    for text in lines + ["".join(lines)]:
        t = "".join(text.split())
        if t.lower().startswith("blitzi_private_key="):
            t = t.split("=", 1)[1]
        t = t.replace("-", "+").replace("_", "/")
        t += "=" * (-len(t) % 4)
        try:
            b = base64.b64decode(t, validate=True)
        except Exception:
            continue
        if len(b) == 32:
            yield b
        elif len(b) == 64:  # manche Tools speichern Seed + öffentlichen Schlüssel
            yield b[:32]


def load_private() -> Ed25519PrivateKey:
    raw = os.environ.get("BLITZI_PRIVATE_KEY", "")
    if not raw.strip():
        sys.exit("Fehler: Secret BLITZI_PRIVATE_KEY ist leer oder nicht gesetzt.")
    for seed in _seed_candidates(raw):
        return Ed25519PrivateKey.from_private_bytes(seed)
    # Hinweis ohne den Inhalt zu verraten
    body = [l.strip() for l in raw.splitlines() if l.strip() and not l.strip().startswith("#")]
    n = len(body)
    t = "".join(body)
    if t.upper().startswith("BLITZI-"):
        sys.exit("Fehler: In BLITZI_PRIVATE_KEY steht ein Lizenz-Key (BLITZI-…), nicht der geheime Schlüssel.")
    if t.upper() == "BLITZI_PRIVATE_KEY":
        sys.exit("Fehler: In BLITZI_PRIVATE_KEY steht nur der Name. Ins Feld \"Secret\" gehört die lange Zeile.")
    art = ("GitHub-Token (ghp_/github_pat_)" if t.startswith(("ghp_", "github_pat_", "gho_")) else
           "nur Hex-Zeichen (sieht aus wie eine Prüfsumme/Commit-Nummer)" if re.fullmatch(r"[0-9a-fA-F]+", t) else
           "enthält Leerzeichen/Sonderzeichen" if re.search(r"[^A-Za-z0-9+/=_-]", t) else
           "Base64-Zeichen, aber falsche Länge")
    print(f"Hinweis: Inhalt hat {len(t)} Zeichen (erwartet 44). Art: {art}.", file=sys.stderr)
    sys.exit(f"Fehler: BLITZI_PRIVATE_KEY hat ein falsches Format ({n} Zeile(n) ohne #, keine davon ist "
             "ein gültiger Schlüssel). Erwartet: die lange Zeile aus blitzi_schluessel_SICHERUNG.txt "
             "(44 Zeichen, endet meist auf =).")


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    cmd = sys.argv[1]
    if cmd == "generate":
        priv = Ed25519PrivateKey.generate()
        seed = priv.private_bytes(serialization.Encoding.Raw, serialization.PrivateFormat.Raw, serialization.NoEncryption())
        pub = priv.public_key().public_bytes(serialization.Encoding.Raw, serialization.PublicFormat.Raw)
        print("PUBLIC=" + base64.b64encode(pub).decode())
        print("PRIVATE=" + base64.b64encode(seed).decode())
    elif cmd in ("sign", "sign-styles"):
        ign = sys.argv[2]
        if not re.fullmatch(r"[A-Za-z0-9_]{3,16}", ign):
            sys.exit(f"Fehler: '{ign}' ist kein gültiger Minecraft-Name (3–16 Zeichen: A–Z, 0–9, _).")
        prefix = "styles:" if cmd == "sign-styles" else ""
        print(format_key(load_private().sign(ign_message(ign, prefix))))
    elif cmd == "sign-update":
        sha = sys.argv[2].strip().lower()
        priv = load_private()
        # Passt der Schlüssel zum "Code für die Mod"? Sonst würde die Mod das Update ablehnen.
        pk_file = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets",
                               "blitziessentials", "license", "public_key.txt")
        if os.path.exists(pk_file):
            want = "".join(l.strip() for l in open(pk_file, encoding="utf-8") if l.strip() and not l.startswith("#"))
            have = base64.b64encode(priv.public_key().public_bytes(serialization.Encoding.Raw,
                                                                   serialization.PublicFormat.Raw)).decode()
            if want and want != have:
                sys.exit("Fehler: BLITZI_PRIVATE_KEY passt nicht zum Code für die Mod (public_key.txt). "
                         "Bitte die Zeile aus der richtigen Sicherungsdatei nehmen.")
        print(base64.b64encode(priv.sign(("blitzi-update:" + sha).encode())).decode())
    elif cmd == "public":
        pub = load_private().public_key().public_bytes(serialization.Encoding.Raw, serialization.PublicFormat.Raw)
        print(base64.b64encode(pub).decode())
    elif cmd == "verify":
        ign, key, pub = sys.argv[2], sys.argv[3], sys.argv[4]
        try:
            prefix = "styles:" if len(sys.argv) > 5 and sys.argv[5] == "styles" else ""
            Ed25519PublicKey.from_public_bytes(base64.b64decode(pub)).verify(parse_key(key), ign_message(ign, prefix))
            print("GÜLTIG")
        except Exception:
            print("UNGÜLTIG")
            sys.exit(2)
    else:
        print(__doc__)
        sys.exit(1)


if __name__ == "__main__":
    main()
