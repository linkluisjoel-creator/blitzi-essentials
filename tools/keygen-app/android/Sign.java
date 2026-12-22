import com.android.apksig.ApkSigner;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;

/** Signiert die APK mit dem App-Schlüssel (keystore). */
public class Sign {
    public static void main(String[] a) throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        char[] pw = a[2].toCharArray();
        try (InputStream in = new FileInputStream(a[3])) { ks.load(in, pw); }
        PrivateKey key = (PrivateKey) ks.getKey("blitzi", pw);
        X509Certificate cert = (X509Certificate) ks.getCertificate("blitzi");
        ApkSigner.SignerConfig sc = new ApkSigner.SignerConfig.Builder("BLITZI", key, Collections.singletonList(cert)).build();
        new ApkSigner.Builder(Collections.singletonList(sc)).setInputApk(new File(a[0])).setOutputApk(new File(a[1]))
                .setMinSdkVersion(24).setV1SigningEnabled(false).setV2SigningEnabled(true).build().sign();
        System.out.println("signiert " + a[1]);
    }
}
