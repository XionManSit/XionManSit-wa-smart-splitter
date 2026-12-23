package io.github.wasmartsplitter;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import org.json.JSONObject;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;

/** A single private record, with authenticated encryption and atomic replacement. */
final class DraftStore {
    private static final String ALIAS = "xms-wa-smart-draft-v1";
    private static final int IV_BYTES = 12;
    private final AtomicFile disk;

    DraftStore(Context context) {
        disk = new AtomicFile(new File(context.getNoBackupFilesDir(), "draft-v1.secure"));
    }

    JSONObject read() throws Exception {
        if (!disk.getBaseFile().exists() && !new File(disk.getBaseFile() + ".bak").exists()) return null;
        if (disk.getBaseFile().length() > 400_000) throw new IOException("Invalid state length");
        byte[] bytes = disk.readFully();
        if (bytes.length <= IV_BYTES || bytes.length > 400_000) throw new IOException("Invalid state length");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(false), new GCMParameterSpec(128, Arrays.copyOf(bytes, IV_BYTES)));
        return new JSONObject(new String(cipher.doFinal(bytes, IV_BYTES, bytes.length - IV_BYTES),
                StandardCharsets.UTF_8));
    }

    void write(JSONObject data) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key(true));
        byte[] iv = cipher.getIV();
        if (iv.length != IV_BYTES) throw new IOException("Unexpected IV length");
        byte[] bytes = cipher.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));
        FileOutputStream stream = disk.startWrite();
        try {
            stream.write(iv);
            stream.write(bytes);
            disk.finishWrite(stream);
        } catch (Exception error) {
            disk.failWrite(stream);
            throw error;
        }
    }

    void delete() {
        disk.delete();
    }

    private SecretKey key(boolean create) throws Exception {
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
