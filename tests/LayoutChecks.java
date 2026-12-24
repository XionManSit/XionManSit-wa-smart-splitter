package io.github.wasmartsplitter;

import java.util.Arrays;
import java.util.List;

/** Pemeriksaan host untuk UI-122-07 (LineNumbers) dan BUG-122-01 (PageVisibility). */
public final class LayoutChecks {
    private static int passed;

    public static void main(String[] args) {
        // --- UI-122-07: nomor urut baris teks asli ---
        check(Arrays.equals(LineNumbers.lineStarts("satu\ndua\ntiga"), new int[] {0, 5, 9}));
        check(Arrays.equals(LineNumbers.lineStarts("satu\r\ndua"), new int[] {0, 6}));
        check(Arrays.equals(LineNumbers.lineStarts("satu\n\ndua"), new int[] {0, 5, 6}));
        check(Arrays.equals(LineNumbers.lineStarts(""), new int[] {0}));
        check(Arrays.equals(LineNumbers.lineStarts("satu"), new int[] {0}));
        check(Arrays.equals(LineNumbers.lineStarts("\nsatu"), new int[] {0, 1}));
        check(LineNumbers.numberFor(new int[] {0, 4, 9}, 9) == 3);
        check(LineNumbers.numberFor(new int[] {0, 4, 9}, 0) == 1);
        check(LineNumbers.numberFor(new int[] {0, 4, 9}, 12345) == 0);
        // Penghapusan baris menurunkan nomor (re-number otomatis).
        check(Arrays.equals(LineNumbers.lineStarts("1\n2\n3"), new int[] {0, 2, 4}));
        check(Arrays.equals(LineNumbers.lineStarts("1\n3"), new int[] {0, 2}));
        // Teks panjang dengan baris wrap visual tetap per baris logis.
        String longLine = "x".repeat(200) + "\nbaris kedua";
        check(Arrays.equals(LineNumbers.lineStarts(longLine), new int[] {0, 201}));
        check(LineNumbers.numberFor(LineNumbers.lineStarts(longLine), 201) == 2);

        // --- BUG-122-01: halaman tidak boleh kosong ---
        MessageQueue q = new MessageQueue(List.of("satu", "dua"), 2);
        check(PageVisibility.showSetup(false, false, false, q, 0L)); // tanpa antrean
        check(PageVisibility.showSetup(true, false, true, q, 0L)); // tanpa overlay -> tampil
        check(PageVisibility.showSetup(true, false, false, q, 0L)); // tanpa overlay, background
        check(PageVisibility.showSetup(true, true, false, q, 0L)); // background -> tampil
        check(PageVisibility.showSetup(true, true, true, q, 0L)); // manual READY -> tampil

        // Auto handoff (sentuh otomatis) -> halaman disembunyikan, floating yang menayani.
        MessageQueue auto = new MessageQueue(List.of("satu", "dua"), 2);
        auto.opened(0);
        auto.confirm(0, true);
        check(!PageVisibility.showSetup(true, true, true, auto, 5000L)); // READY + auto -> sembunyikan
        check(!PageVisibility.showSetup(true, true, true, auto, 1000L)); // WAITING + auto -> sembunyikan
        auto.pause();
        check(PageVisibility.showSetup(true, true, true, auto, 5000L)); // PAUSED -> tampil
        auto.resume();
        auto.opened(5000);
        check(PageVisibility.showSetup(true, true, true, auto, 5000L)); // DRAFT -> tampil

        // Queue terminal tidak aktif -> tampil.
        MessageQueue done = new MessageQueue(List.of("satu"), 2);
        done.stop();
        check(PageVisibility.showSetup(true, true, true, done, 0L));
        MessageQueue finished = new MessageQueue(List.of("satu"), 2);
        finished.opened(0);
        finished.confirm(0, false);
        check(PageVisibility.showSetup(true, true, true, finished, 0L));

        System.out.println(passed + " pemeriksaan tata letak PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("pemeriksaan tata letak gagal");
        passed++;
    }
}