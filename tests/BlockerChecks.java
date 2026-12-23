package io.github.wasmartsplitter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class BlockerChecks {
    private static int passed;

    public static void main(String[] args) throws Exception {
        // V1.2.1 Smart Floating Direct Control: panel aktif selama antrean berjalan,
        // di dalam maupun di luar aplikasi, tanpa jendela waktu 45 detik.
        check(FloatingPolicy.visible(true, true, true, false, true, false));
        check(FloatingPolicy.visible(true, true, true, false, false, true));
        check(FloatingPolicy.visible(true, true, true, false, false, true));
        check(!FloatingPolicy.visible(true, true, true, true, false, true));
        check(!FloatingPolicy.visible(false, true, true, false, false, true));
        check(!FloatingPolicy.visible(true, false, true, false, false, true));
        check(!FloatingPolicy.visible(true, true, false, false, false, true));
        check(!FloatingPolicy.visible(true, true, true, false, false, false));
        check(FloatingPolicy.clamp(-12, 80) == 0);
        check(FloatingPolicy.clamp(99, 80) == 80);
        check(FloatingPolicy.clamp(44, -1) == 0);
        check(UpdatePolicy.isNewer("1.2", "1.2", "v1.2.0", 4, 5));
        check(!UpdatePolicy.isNewer("1.2", "1.2", "v1.2.0", 5, 5));

        byte[] data = new byte[40_000];
        Arrays.fill(data, (byte) 92);
        String digest = UpdatePayload.sha256(new ByteArrayInputStream(data));
        ByteArrayOutputStream copy = new ByteArrayOutputStream();
        List<Integer> updates = new ArrayList<>();
        UpdatePayload.transfer(new ByteArrayInputStream(data), copy, data.length,
                digest, updates::add, () -> {});
        check(updates.equals(List.of(0, 40, 81, 100)));
        check(Arrays.equals(data, copy.toByteArray()));
        rejects(() -> transfer(data, data.length - 1, digest));
        rejects(() -> transfer(data, data.length + 1, digest));
        byte[] altered = data.clone();
        altered[0] ^= 1;
        rejects(() -> transfer(altered, data.length, digest));
        rejects(() -> transfer(data, data.length, "not-a-hash"));
        rejects(() -> UpdatePayload.transfer(new ByteArrayInputStream(data), new ByteArrayOutputStream(),
                data.length, digest, unused -> {}, () -> { throw new InterruptedIOException(); }));
        if (args.length == 2) verifyArtifact(Path.of(args[0]), args[1]);
        System.out.println(passed + " pemeriksaan blocker PASS");
    }

    private static void verifyArtifact(Path apk, String sha) throws IOException {
        List<Integer> progress = new ArrayList<>();
        try (InputStream input = Files.newInputStream(apk)) {
            UpdatePayload.transfer(input, OutputStream.nullOutputStream(), Files.size(apk),
                    sha, progress::add, () -> {});
        }
        check(progress.get(0) == 0 && progress.get(progress.size() - 1) == 100);
        for (int i = 1; i < progress.size(); i++) check(progress.get(i) > progress.get(i - 1));
        System.out.println("Streaming dan SHA-256 APK nyata PASS");
    }

    private static void transfer(byte[] data, long size, String digest) throws IOException {
        UpdatePayload.transfer(new ByteArrayInputStream(data), new ByteArrayOutputStream(), size,
                digest, unused -> {}, () -> {});
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed at " + passed);
        passed++;
    }

    private interface Operation { void run() throws IOException; }
    private static void rejects(Operation operation) throws IOException {
        try {
            operation.run();
        } catch (IOException expected) {
            passed++;
            return;
        }
        throw new AssertionError("Payload should have been rejected");
    }
}
