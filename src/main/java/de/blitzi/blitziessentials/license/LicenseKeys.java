package de.blitzi.blitziessentials.license;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Locale;

/**
 * Prüft Blitzi-Keys offline.
 *
 * Ein Key ist die Ed25519-Signatur des kleingeschriebenen Minecraft-Namens, als Crockford-Base32 in 5er-Gruppen:
 * BLITZI-XXXXX-XXXXX-... Nur wer den privaten Schlüssel hat (GitHub-Secret), kann gültige Keys erzeugen.
 * Die Mod enthält nur den öffentlichen Schlüssel und kann damit prüfen, aber keine Keys erstellen.
 */
public final class LicenseKeys {
    private LicenseKeys() {}

    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";
    /** Fester ASN.1-Vorspann, um einen rohen 32-Byte-Ed25519-Schlüssel als X.509 einzulesen. */
    private static final byte[] X509_PREFIX = {0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00};

    /** Liest einen öffentlichen Schlüssel (Base64, 32 Byte). */
    public static PublicKey publicKey(String base64) throws Exception {
        byte[] raw = Base64.getDecoder().decode(base64.trim());
        if (raw.length != 32) throw new IllegalArgumentException("Öffentlicher Schlüssel muss 32 Byte haben");
        byte[] der = new byte[X509_PREFIX.length + 32];
        System.arraycopy(X509_PREFIX, 0, der, 0, X509_PREFIX.length);
        System.arraycopy(raw, 0, der, X509_PREFIX.length, 32);
        return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(der));
    }

    /** Prüft eine Signatur. */
    public static boolean verify(PublicKey key, byte[] message, byte[] signature) {
        try {
            Signature sig = Signature.getInstance("Ed25519");
            sig.initVerify(key);
            sig.update(message);
            return sig.verify(signature);
        } catch (Exception e) {
            return false;
        }
    }

    /** Prüft, ob ein Key zu diesem Minecraft-Namen passt. */
    public static boolean verifyKey(PublicKey key, String ign, String licenseKey) {
        return verifyKey(key, "", ign, licenseKey);
    }

    /**
     * Prüft einen Key für ein bestimmtes Produkt. Signiert wird prefix + Name in Kleinbuchstaben,
     * z. B. "steve" (Blitzi Essentials) oder "styles:steve" (Blitzi Styles).
     * So schaltet ein Essentials-Key niemals die Styles frei und umgekehrt.
     */
    public static boolean verifyKey(PublicKey key, String prefix, String ign, String licenseKey) {
        byte[] sig = parseKey(licenseKey);
        if (sig == null) return false;
        return verify(key, (prefix + ign.trim().toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8), sig);
    }

    /** "BLITZI-XXXXX-..." → 64 Byte Signatur (oder null, wenn das Format nicht stimmt). */
    public static byte[] parseKey(String key) {
        if (key == null) return null;
        String k = key.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (k.startsWith("BLITZI")) k = k.substring(6);
        k = k.replace('O', '0').replace('I', '1').replace('L', '1');
        int nbytes = 64;
        int nbits = k.length() * 5;
        if (nbits < nbytes * 8 || nbits - nbytes * 8 >= 5) return null;
        java.math.BigInteger bits = java.math.BigInteger.ZERO;
        for (char c : k.toCharArray()) {
            int v = ALPHABET.indexOf(c);
            if (v < 0) return null;
            bits = bits.shiftLeft(5).or(java.math.BigInteger.valueOf(v));
        }
        bits = bits.shiftRight(nbits - nbytes * 8);
        byte[] raw = bits.toByteArray();
        byte[] out = new byte[nbytes];
        // toByteArray kann ein führendes 0-Byte haben oder kürzer sein
        int copy = Math.min(raw.length, nbytes);
        System.arraycopy(raw, raw.length - copy, out, nbytes - copy, copy);
        return out;
    }
}
