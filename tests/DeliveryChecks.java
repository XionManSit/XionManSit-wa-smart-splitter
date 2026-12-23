package io.github.wasmartsplitter;

import java.util.List;

/** Pemeriksaan host untuk Smart Failed Message (DeliveryLog) V1.2.1. */
public final class DeliveryChecks {
    private static int passed;

    public static void main(String[] args) {
        DeliveryLog log = new DeliveryLog(3);
        check(log.size() == 3);
        check(log.status(0) == DeliveryLog.Status.WAITING);
        check(log.count(DeliveryLog.Status.WAITING) == 3);
        check(log.processed() == 0);
        check(!log.markSent(0));
        check(!log.markFailed(0, "x"));
        check(log.markOpened(0));
        check(log.status(0) == DeliveryLog.Status.PROCESSING);
        check(!log.markOpened(0));
        check(log.markSent(0));
        check(log.status(0) == DeliveryLog.Status.SENT);
        check(log.reason(0) == null);
        check(!log.markFailed(0, "x"));
        check(!log.markUncertain(0, "u"));
        check(!log.resend(0));
        check(log.processed() == 1);

        // Gagal terkonfirmasi → kirim ulang → tidak pasti → keputusan pemilik.
        check(log.markOpened(1));
        check(log.markFailed(1, "draft_mismatch"));
        check(log.status(1) == DeliveryLog.Status.FAILED);
        check("draft_mismatch".equals(log.reason(1)));
        check(!log.markUncertain(1, "u"));
        check(log.resend(1));
        check(log.status(1) == DeliveryLog.Status.WAITING);
        check(log.reason(1) == null);
        check(log.markOpened(1));
        check(log.markUncertain(1, "timeout"));
        check(log.status(1) == DeliveryLog.Status.UNCERTAIN);
        check("timeout".equals(log.reason(1)));
        check(!log.resend(1));
        check(log.markFailed(1, "send_unavailable"));
        check(log.status(1) == DeliveryLog.Status.FAILED);
        check(log.resend(1));
        check(log.markOpened(1));
        check(log.markUncertain(1, null));
        check("uncertain".equals(log.reason(1)));
        check(log.markSent(1));
        check(log.status(1) == DeliveryLog.Status.SENT);
        check(log.processed() == 2);

        // Alasan kegagalan wajib untuk gagal terkonfirmasi.
        DeliveryLog strict = new DeliveryLog(1);
        strict.markOpened(0);
        check(!strict.markFailed(0, null));
        check(!strict.markFailed(0, ""));

        // Dihentikan menandai semua yang belum selesai.
        check(log.markStopped());
        check(log.status(2) == DeliveryLog.Status.STOPPED);
        check(!log.resend(2));
        check(!log.markOpened(2));
        check(!log.markSent(2));
        check(log.count(DeliveryLog.Status.SENT) == 2);
        DeliveryLog partial = new DeliveryLog(4);
        partial.markOpened(0);
        partial.markSent(0);
        partial.markOpened(1);
        partial.markStopped();
        check(partial.status(0) == DeliveryLog.Status.SENT);
        check(partial.status(1) == DeliveryLog.Status.STOPPED);
        check(partial.status(2) == DeliveryLog.Status.STOPPED);
        check(partial.status(3) == DeliveryLog.Status.STOPPED);
        check(partial.processed() == 1);
        check(partial.markStopped() == false);

        check(log.withStatus(DeliveryLog.Status.STOPPED).equals(List.of(2)));
        check(log.withStatus(DeliveryLog.Status.SENT).equals(List.of(0, 1)));
        check(partial.withStatus(DeliveryLog.Status.WAITING).isEmpty());

        // Persistensi: encode/decode round-trip.
        DeliveryLog enc = new DeliveryLog(4);
        enc.markOpened(0);
        enc.markSent(0);
        enc.markOpened(1);
        enc.markFailed(1, "locked");
        enc.markOpened(2);
        enc.markUncertain(2, "timeout");
        check("SFUW".equals(enc.encode()));
        DeliveryLog decoded = DeliveryLog.decode(enc.encode(), enc.encodeReasons(), 4);
        check(decoded.status(0) == DeliveryLog.Status.SENT);
        check(decoded.status(1) == DeliveryLog.Status.FAILED);
        check("locked".equals(decoded.reason(1)));
        check(decoded.status(2) == DeliveryLog.Status.UNCERTAIN);
        check("timeout".equals(decoded.reason(2)));
        check(decoded.status(3) == DeliveryLog.Status.WAITING);
        check(decoded.processed() == 2);
        check(decoded.resend(1));

        // Kompatibilitas draf V1.2 tanpa alasan: default alasan diberikan.
        DeliveryLog legacy = DeliveryLog.decode("SWFU", "", 4);
        check(legacy.status(2) == DeliveryLog.Status.FAILED);
        check("unspecified".equals(legacy.reason(2)));
        check("uncertain".equals(legacy.reason(3)));
        DeliveryLog fresh = DeliveryLog.decode("WWWW", null, 4);
        check(fresh.count(DeliveryLog.Status.WAITING) == 4);

        // Validasi decode.
        rejects(() -> DeliveryLog.decode(null, "", 2));
        rejects(() -> DeliveryLog.decode("SW", "", 3));
        rejects(() -> DeliveryLog.decode("QW", "", 2));
        rejects(() -> DeliveryLog.decode("SFFXW", "a,b,c", 5));
        rejects(() -> DeliveryLog.decode("WW", "locked", 2));
        rejects(() -> new DeliveryLog(0));
        rejects(() -> new DeliveryLog(-1).status(0));
        DeliveryLog bounds = new DeliveryLog(1);
        rejects(() -> bounds.status(1));
        rejects(() -> bounds.markOpened(-1));

        System.out.println(passed + " pemeriksaan delivery PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Delivery check failed at #" + passed);
        passed++;
    }

    private interface Operation { void run(); }

    private static void rejects(Operation operation) {
        try {
            operation.run();
        } catch (RuntimeException expected) {
            passed++;
            return;
        }
        throw new AssertionError("Operation should have been rejected at #" + passed);
    }
}