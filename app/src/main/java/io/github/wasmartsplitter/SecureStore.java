package io.github.wasmartsplitter;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

/**
 * Smart Local Encryption V1.2.2 — envelope AES-256-GCM + penyimpanan file atomik.
 * Format file: IV(12 byte) || ciphertext+tag(GCM). Tidak ada kunci hardcode:
 * kunci hanya disediakan {@link KeySource} (di aplikasi: Android Keystore).
 * File lama (draft-v1.secure tulisan android.util.AtomicFile) berformat sama,
 * jadi migrasi aman tanpa konversi; baca basis lebih dulu, lalu .bak.
 */
final class SecureStore {

    /** Pemasok kunci; implementasi aplikasi memakai Android Keystore. */
    interface KeySource {
        SecretKey key(boolean create) throws Exception;
    }

    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int MAX_BYTES = 400_000;
    private static final String CIPHER = "AES/GCM/NoPadding";

    private final File base;
    private final File backup;
    private final File temp;
    private final KeySource keys;

    SecureStore(File base, KeySource keys) {
        this.base = base;
        this.backup = new File(base.getPath() + ".bak");
        this.temp = new File(base.getPath() + ".new");
        this.keys = keys;
    }

    /** @return plaintext atau null bila belum ada berkas sama sekali. */
    byte[] read() throws Exception {
        byte[] bytes = readRaw(base);
        if (bytes == null) return null;
        return open(bytes);
    }

    void write(byte[] plaintext) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.ENCRYPT_MODE, keys.key(true));
        byte[] iv = cipher.getIV();
        if (iv == null || iv.length != IV_BYTES) throw new IOException("Unexpected IV length");
        byte[] sealed = cipher.doFinal(plaintext);
        writeFully(temp, iv, sealed);
        if (base.exists() && !base.renameTo(backup)) {
            temp.delete();
            throw new IOException("Backup failed");
        }
        if (!temp.renameTo(base)) {
            temp.delete();
            throw new IOException("Commit failed");
        }
    }

    void delete() {
        base.delete();
        backup.delete();
        temp.delete();
    }

    /** Dekripsi envelope; bila basis rusak/tampered, coba pulihkan dari .bak. */
    private byte[] open(byte[] bytes) throws Exception {
        try {
            return decrypt(bytes);
        } catch (Exception primary) {
            byte[] saved = readRaw(backup);
            if (saved == null) throw primary;
            try {
                return decrypt(saved);
            } catch (Exception secondary) {
                throw primary;
            }
        }
    }

    private byte[] decrypt(byte[] bytes) throws Exception {
        if (bytes.length <= IV_BYTES || bytes.length > MAX_BYTES) throw new IOException("Invalid state length");
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, keys.key(false), new GCMParameterSpec(TAG_BITS, Arrays.copyOf(bytes, IV_BYTES)));
        return cipher.doFinal(bytes, IV_BYTES, bytes.length - IV_BYTES);
    }

    private static byte[] readRaw(File file) throws IOException {
        if (!file.exists() || file.length() <= 0) return null;
        if (file.length() > MAX_BYTES) throw new IOException("Invalid state length");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        }
        if (out.size() > MAX_BYTES) throw new IOException("Invalid state length");
        return out.toByteArray();
    }

    private static void writeFully(File file, byte[] iv, byte[] sealed) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            out.write(iv);
            out.write(sealed);
            out.flush();
        }
    }
}