package io.github.wasmartsplitter;

final class FloatingPolicy {
    /**
     * V1.2.1 Smart Floating Direct Control: panel tampil selama antrean aktif,
     * baik saat halaman utama difokuskan maupun saat pengguna berada di luar
     * aplikasi (mis. WhatsApp). Tanpa jendela waktu: tombol X tetap tersedia
     * untuk menghentikan antrean dan menutup panel.
     */
    static boolean visible(boolean optedIn, boolean permitted, boolean active,
            boolean locked, boolean focused, boolean outsideApp) {
        return optedIn && permitted && active && !locked && (focused || outsideApp);
    }

    static int clamp(int coordinate, int maximum) {
        return Math.max(0, Math.min(coordinate, Math.max(0, maximum)));
    }
}