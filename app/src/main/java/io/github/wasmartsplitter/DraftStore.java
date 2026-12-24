package io.github.wasmartsplitter;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.json.JSONObject;

/**
 * Smart Local Encryption V1.2.2 — kunci hanya di Android Keystore (AES-256-GCM,
 * alias tetap). Envelope dan file atomik ditangani {@link SecureStore};
 * kelas ini hanya memasok kunci dan mengubah JSON &lt;-&gt; bytes.
 * Format berkas dan alias tidak berubah dari V1.2.1 sehingga data lama
 * terbaca tanpa konversi (migrasi aman).
 */
final class DraftStore {
    private static final String ALIAS = "xms-wa-smart-draft-v1";
    private final SecureStore store;

    DraftStore(Context context) {
        store = new SecureStore(new File(context.getNoBackupFilesDir(), "draft-v1.secure"), new KeystoreKey());
    }

    JSONObject read() throws Exception {
        byte[] plain = store.read();
        return plain == null ? null : new JSONObject(new String(plain, StandardCharsets.UTF_8));
    }

    void write(JSONObject data) throws Exception {
        store.write(data.toString().getBytes(StandardCharsets.UTF_8));
    }

    void delete() {
        store.delete();
    }

    private static final class KeystoreKey implements SecureStore.KeySource {
        @Override public SecretKey key(boolean create) throws Exception {
            KeyStore store = KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            if (store.getKey(ALIAS, null) instanceof SecretKey) return (SecretKey) store.getKey(ALIAS, null);
            if (!create) throw new IOException("Draft key unavailable");
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256).build());
            return generator.generateKey();
        }
    }
}