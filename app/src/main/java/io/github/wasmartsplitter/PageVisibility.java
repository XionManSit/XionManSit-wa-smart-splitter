package io.github.wasmartsplitter;

/**
 * BUG-122-01: keputusan tampil/tidaknya halaman utama.
 * Halaman TIDAK boleh kosong. Kontrol mengambang yang dapat diandalkan
 * (opt-in + izin overlay) adalah satu-satunya alasan halaman bisa tersembunyi
 * saat antrean aktif; dan hanya saat antrean sedang auto-send/handoff READY.
 */
final class PageVisibility {

    static boolean showSetup(boolean queueActive, boolean floatingUsable, boolean foreground,
            MessageQueue queue, long now) {
        if (!queueActive || queue == null) return true;
        if (!floatingUsable || !foreground) return true;
        MessageQueue.Stage stage = queue.stage(now);
        if (stage == MessageQueue.Stage.DRAFT || stage == MessageQueue.Stage.PAUSED) return true;
        if (!queue.hasAutomaticDraft()) return true; // mode manual: pengguna tetap butuh halaman
        return !(stage == MessageQueue.Stage.READY || stage == MessageQueue.Stage.WAITING);
    }
}