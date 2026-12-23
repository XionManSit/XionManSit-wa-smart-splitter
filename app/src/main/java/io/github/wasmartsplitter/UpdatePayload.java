package io.github.wasmartsplitter;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.function.IntConsumer;

final class UpdatePayload {
    interface Checkpoint { void check() throws IOException; }

    private UpdatePayload() {}

    static void transfer(InputStream input, OutputStream output, long size, String expectedSha,
            IntConsumer progress, Checkpoint checkpoint) throws IOException {
        if (size <= 0 || size > UpdatePolicy.APK_LIMIT || !UpdatePolicy.isHash(expectedSha)) {
            throw new IOException("Metadata ukuran atau SHA-256 tidak valid.");
        }
        MessageDigest digest = digest();
        byte[] buffer = new byte[16_384];
        long bytes = 0;
        int previous = 0;
        progress.accept(0);
        while (true) {
            checkpoint.check();
            int read = input.read(buffer);
            if (read < 0) break;
            checkpoint.check();
            bytes += read;
            if (bytes > size) throw new IOException("Ukuran unduhan melebihi metadata.");
            output.write(buffer, 0, read);
            digest.update(buffer, 0, read);
            int percent = (int) (bytes * 100 / size);
            if (percent != previous) progress.accept(percent);
            previous = percent;
        }
        checkpoint.check();
        if (bytes != size || !expectedSha.equals(hex(digest.digest()))) {
            throw new IOException("Ukuran atau SHA-256 APK tidak cocok.");
        }
    }

    static String sha256(InputStream input) throws IOException {
        MessageDigest digest = digest();
        byte[] buffer = new byte[16_384];
        for (int read; (read = input.read(buffer)) >= 0;) digest.update(buffer, 0, read);
        return hex(digest.digest());
    }

    static String hex(byte[] bytes) {
        final String alphabet = "0123456789abcdef";
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            result.append(alphabet.charAt((value & 0xff) >>> 4));
            result.append(alphabet.charAt(value & 15));
        }
        return result.toString();
    }

    private static MessageDigest digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException missingPlatformAlgorithm) {
            throw new IllegalStateException(missingPlatformAlgorithm);
        }
    }
}
