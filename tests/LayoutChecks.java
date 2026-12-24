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
        MessageQueue q = new MessageQueue(List.of("satu", "dua"), 2); // manual, READY
        MessageQueue auto = new MessageQueue(List.of("satu", "dua"), 2);
        auto.opened(0);
        auto.confirm(0, true); // READY + auto draft pending (auto handoff)
        MessageQueue paused = new MessageQueue(List.of("satu", "dua"), 2);
        paused.opened(0);
        paused.confirm(0, true);
        paused.pause();
        MessageQueue stopped = new MessageQueue(List.of("satu"), 2);
        stopped.stop();
        MessageQueue finished = new MessageQueue(List.of("satu"), 2);
        finished.opened(0);
        finished.confirm(0, false);

        // Foreground: halaman selalu tampil, termasuk antrean aktif, auto
        // handoff, dijeda, dan checkpoint yang sudah selesai.
        check(PageVisibility.showSetup(false, false, true, q, 0L));
        check(PageVisibility.showSetup(true, false, true, q, 0L));
        check(PageVisibility.showSetup(true, false, true, auto, 5000L));
        check(PageVisibility.showSetup(true, true, true, auto, 5000L));
        check(PageVisibility.showSetup(true, true, true, auto, 1000L));
        check(PageVisibility.showSetup(true, true, true, paused, 5000L));
        check(PageVisibility.showSetup(true, true, true, stopped, 0L));
        check(PageVisibility.showSetup(true, true, true, finished, 0L));
        // Background: halaman tidak tampil (aplikasi tidak terlihat); saat
        // kembali ke foreground, onResume memaksa halaman tampil lagi.
        check(!PageVisibility.showSetup(true, true, false, auto, 5000L));
        check(!PageVisibility.showSetup(false, false, false, q, 0L));

        System.out.println(passed + " pemeriksaan tata letak PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("pemeriksaan tata letak gagal");
        passed++;
    }
}