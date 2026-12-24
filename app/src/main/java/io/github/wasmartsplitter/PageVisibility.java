package io.github.wasmartsplitter;

/**
 * BUG-122-01: keputusan tampil/tidaknya halaman utama.
 * Halaman TIDAK PERNAH kosong. Halaman hanya disembunyikan bila aplikasi
 * berada di background (saat itu ia memang tidak tampil); saat foreground
 * halaman selalu tampil, termasuk saat antrean aktif, auto-handoff,
 * pemulihan checkpoint, rotasi atau kembali dari pengaturan Android.
 * Kontrol mengambang tetap berfungsi di atas halaman.
 */
final class PageVisibility {

    static boolean showSetup(boolean queueActive, boolean floatingUsable, boolean foreground,
            MessageQueue queue, long now) {
        if (!foreground) return false;
        return true;
    }
}
