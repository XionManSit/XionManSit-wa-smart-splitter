package io.github.wasmartsplitter;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/** Pemeriksaan host untuk Smart Local Encryption V1.2.2 (SecureStore). */
public final class StoreChecks {
    private static int passed;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("xms-store-checks");
        File base = dir.resolve("draft-v1.secure").toFile();
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        SecretKey key = generator.generateKey();
        SecureStore.KeySource source = create -> key;
        SecureStore store = new SecureStore(base, source);

        // 1. Tulis-baca: draf pesan, nomor tujuan, jeda, checkpoint.
        byte[] plaintext = "nomor=+62858…;draf=pesan\nlengkap;jeda=3;checkpoint=idx#2".getBytes(StandardCharsets.UTF_8);
        store.write(plaintext);
        check(Arrays.equals(store.read(), plaintext));

        // 2. Format berkas: IV 12 byte + ciphertext; plaintext tidak muncul di berkas.
        byte[] raw = Files.readAllBytes(base.toPath());
        check(raw.length == 12 + plaintext.length + 16); // +16 tag GCM
        check(!new String(raw, StandardCharsets.ISO_8859_1).contains("pesan"));
        check(!new String(raw, StandardCharsets.ISO_8859_1).contains("+62858"));

        // 3. IV baru tiap penulisan (tidak reused), data tetap terbaca.
        byte[] first = Arrays.copyOf(raw, 12);
        store.write(plaintext);
        check(!Arrays.equals(first, Arrays.copyOf(Files.readAllBytes(base.toPath()), 12)));
        check(Arrays.equals(store.read(), plaintext));

        // 4. Cadangan .bak: basis rusak -> pulih dari .bak, bukan data salah.
        byte[] good = Files.readAllBytes(base.toPath());
        Files.write(base.toPath(), new byte[]{1, 2, 3});
        check(Arrays.equals(store.read(), plaintext));
        Files.write(base.toPath(), good);

        // 5. Ciphertext dipalsukan tanpa cadangan .bak -> gagal terbaca (AEAD), bukan data salah.
        new File(base.getPath() + ".bak").delete();
        byte[] tampered = Files.readAllBytes(base.toPath());
        tampered[tampered.length - 1] ^= 0x01;
        Files.write(base.toPath(), tampered);
        boolean threw = false;
        try { store.read(); } catch (Exception expected) { threw = true; }
        check(threw);

        // 6. Basis dan .bak sama-sama rusak -> tetap gagal aman (tanpa data palsu).
        Files.write(new File(base.getPath() + ".bak").toPath(), new byte[]{9});
        threw = false;
        try { store.read(); } catch (Exception expected) { threw = true; }
        check(threw);

        // 7. Berkas plaintext lama bukan envelope -> ditolak, bukan dianggap valid.
        Files.write(base.toPath(), "bukan envelope".getBytes(StandardCharsets.UTF_8));
        threw = false;
        try { store.read(); } catch (Exception expected) { threw = true; }
        check(threw);

        // 8. Terlalu besar -> ditolak sebelum dibaca.
        Path big = dir.resolve("big.secure");
        byte[] huge = new byte[400_001];
        huge[0] = 1;
        Files.write(big, huge);
        SecureStore bigStore = new SecureStore(big.toFile(), source);
        threw = false;
        try { bigStore.read(); } catch (Exception expected) { threw = true; }
        check(threw);

        // 9. delete() membersihkan basis, .bak, dan .new.
        store.write(plaintext);
        new File(base.getPath() + ".new").delete();
        store.delete();
        check(!base.exists() && !new File(base.getPath() + ".bak").exists());
        check(store.read() == null);

        // 10. Kunci berbeda (mis. HP lain / keystore lain) -> gagal terbaca.
        SecretKey other = generator.generateKey();
        SecureStore wrongKey = new SecureStore(base, create -> other);
        store.write(plaintext);
        threw = false;
        try { wrongKey.read(); } catch (Exception expected) { threw = true; }
        check(threw);

        System.out.println(passed + " pemeriksaan enkripsi lokal PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("pemeriksaan enkripsi lokal gagal");
        passed++;
    }
}