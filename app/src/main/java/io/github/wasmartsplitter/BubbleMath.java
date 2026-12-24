package io.github.wasmartsplitter;

/**
 * V1.2.3 Smart Bubble 360° Mini — logika murni ring progres dan pembatasan
 * posisi (diuji host). Fraction ring 0..1 dan clamp posisi >= 0.
 */
final class BubbleMath {

    private BubbleMath() {}

    /** Fraksi ring 0..1 dari progres terkonfirmasi; 0 bila total tidak positif. */
    static float fraction(int processed, int total) {
        if (total <= 0) return 0f;
        return Math.max(0f, Math.min(1f, (float) processed / total));
    }

    /** Batasi posisi ke [0, max]; max negatif dianggap 0. */
    static int clamp(int value, int max) {
        if (max < 0) return 0;
        return Math.max(0, Math.min(value, max));
    }
}