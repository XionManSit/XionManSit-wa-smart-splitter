package io.github.wasmartsplitter;

/** Pemeriksaan host V1.2.3: logika murni Smart Bubble 360° Mini. */
public final class BubbleChecks {
    private static int passed;

    public static void main(String[] args) {
        // Ring progres: fraksi terklamp 0..1, 0 bila total tidak positif.
        check(BubbleMath.fraction(0, 0) == 0f);
        check(BubbleMath.fraction(0, 5) == 0f);
        check(Math.abs(BubbleMath.fraction(2, 5) - 0.4f) < 1e-6);
        check(BubbleMath.fraction(5, 5) == 1f);
        check(BubbleMath.fraction(7, 5) == 1f); // lebih dari total -> penuh
        check(BubbleMath.fraction(-3, 5) == 0f); // negatif -> kosong
        check(BubbleMath.fraction(3, -2) == 0f);

        // Posisi bubble: clamp ke [0, max]; max negatif -> 0.
        check(BubbleMath.clamp(-50, 100) == 0);
        check(BubbleMath.clamp(0, 100) == 0);
        check(BubbleMath.clamp(42, 100) == 42);
        check(BubbleMath.clamp(100, 100) == 100);
        check(BubbleMath.clamp(150, 100) == 100);
        check(BubbleMath.clamp(5, -1) == 0);
        check(BubbleMath.clamp(-5, -1) == 0);

        System.out.println(passed + " pemeriksaan bubble PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("pemeriksaan bubble gagal");
        passed++;
    }
}