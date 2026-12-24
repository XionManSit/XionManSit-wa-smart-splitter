package io.github.wasmartsplitter;

import java.util.List;

/** Pemeriksaan host untuk Smart Failed Message Recovery V1.2.2. */
public final class FailureChecks {
    private static int passed;

    public static void main(String[] args) {
        String original = "pesan satu\npesan dua\npesan tiga\npesan empat\npesan lima";

        // Contoh mandat: 5 pesan, gagal #2 dan #4 -> draf berisi keduanya, urutan asli.
        MessageQueue q = new MessageQueue(List.of("pesan satu", "pesan dua", "pesan tiga",
                "pesan empat", "pesan lima"), 1);
        DeliveryLog log = new DeliveryLog(5);
        log.markOpened(0); log.markSent(0);
        log.markOpened(1); log.markFailed(1, "draft_mismatch");
        log.markOpened(2); log.markSent(2);
        log.markOpened(3); log.markFailed(3, "locked");
        log.markOpened(4); log.markSent(4);
        FailureRecovery.Result r = FailureRecovery.plan(q, log, original, original);
        check(r.recover);
        check(!r.blocked);
        check(!r.clearDraft);
        check("pesan dua\npesan empat".equals(r.text));
        check(r.included == 2 && r.sent == 3 && r.uncertain == 0 && r.processing == 0);

        // Isi identik tetap identitas berbeda (indeks sesi, bukan teks).
        MessageQueue same = new MessageQueue(List.of("isi sama", "isi sama"), 1);
        DeliveryLog sameLog = new DeliveryLog(2);
        sameLog.markOpened(0); sameLog.markFailed(0, "locked");
        sameLog.markOpened(1); sameLog.markSent(1);
        FailureRecovery.Result sameResult = FailureRecovery.plan(same, sameLog, "isi sama\nisi sama",
                "isi sama\nisi sama");
        check(sameResult.recover);
        check("isi sama".equals(sameResult.text));
        check(sameResult.included == 1 && sameResult.sent == 1);

        // Semua berhasil -> kosongkan draf.
        MessageQueue allSent = new MessageQueue(List.of("a", "b"), 1);
        DeliveryLog allSentLog = new DeliveryLog(2);
        allSentLog.markOpened(0); allSentLog.markSent(0);
        allSentLog.markOpened(1); allSentLog.markSent(1);
        FailureRecovery.Result clearResult = FailureRecovery.plan(allSent, allSentLog, "a\nb", "a\nb");
        check(!clearResult.recover);
        check(clearResult.clearDraft);
        check(!clearResult.blocked);
        check(clearResult.text == null);

        // UNCERTAIN saja tidak otomatis masuk draf; draf dikosongkan + pemberitahuan.
        MessageQueue uncertain = new MessageQueue(List.of("a", "b"), 1);
        DeliveryLog uncertainLog = new DeliveryLog(2);
        uncertainLog.markOpened(0); uncertainLog.markUncertain(0, "timeout");
        uncertainLog.markOpened(1); uncertainLog.markUncertain(1, "timeout");
        FailureRecovery.Result uncertainResult = FailureRecovery.plan(uncertain, uncertainLog, "a\nb", "a\nb");
        check(!uncertainResult.recover);
        check(uncertainResult.clearDraft);
        check(!uncertainResult.blocked);
        check(uncertainResult.uncertain == 2);

        // Draf baru selama sesi -> jangan timpa; antrean lama dihentikan pemanggil.
        MessageQueue edited = new MessageQueue(List.of("a", "b"), 1);
        DeliveryLog editedLog = new DeliveryLog(2);
        editedLog.markOpened(0); editedLog.markFailed(0, "locked");
        FailureRecovery.Result blockedResult = FailureRecovery.plan(edited, editedLog, "a\nb", "a\nb\nbaru");
        check(blockedResult.blocked);
        check(!blockedResult.recover);
        check(!blockedResult.clearDraft);

        // Draf baru + tidak ada yang perlu pulih -> tetap jangan kosongkan draf baru.
        MessageQueue editedClean = new MessageQueue(List.of("a", "b"), 1);
        DeliveryLog editedCleanLog = new DeliveryLog(2);
        editedCleanLog.markOpened(0); editedCleanLog.markSent(0);
        editedCleanLog.markOpened(1); editedCleanLog.markSent(1);
        FailureRecovery.Result blockedClean = FailureRecovery.plan(editedClean, editedCleanLog, "a\nb", "a\nb baru");
        check(blockedClean.blocked);
        check(!blockedClean.clearDraft);
        check(!blockedClean.recover);

        // Stop: STOPPED + FAILED masuk, SENT/UNCERTAIN dikeluarkan.
        MessageQueue stopped = new MessageQueue(List.of("a", "b", "c", "d"), 1);
        DeliveryLog stoppedLog = new DeliveryLog(4);
        stoppedLog.markOpened(0); stoppedLog.markSent(0);
        stoppedLog.markOpened(1); stoppedLog.markFailed(1, "locked");
        stoppedLog.markOpened(2); stoppedLog.markUncertain(2, "timeout");
        stoppedLog.markOpened(3);
        stoppedLog.markStopped();
        FailureRecovery.Result stoppedResult = FailureRecovery.plan(stopped, stoppedLog, "a\nb\nc\nd", "a\nb\nc\nd");
        check(stoppedResult.recover);
        check("b\nd".equals(stoppedResult.text));
        check(stoppedResult.included == 2 && stoppedResult.sent == 1 && stoppedResult.uncertain == 1);

        // PROCESSING dikecualikan.
        MessageQueue processing = new MessageQueue(List.of("a", "b", "c"), 1);
        DeliveryLog processingLog = new DeliveryLog(3);
        processingLog.markOpened(0); processingLog.markSent(0);
        processingLog.markOpened(1);
        processingLog.markOpened(2); processingLog.markFailed(2, "locked");
        FailureRecovery.Result processingResult = FailureRecovery.plan(processing, processingLog, "a\nb\nc", "a\nb\nc");
        check(processingResult.recover);
        check("c".equals(processingResult.text));
        check(processingResult.included == 1 && processingResult.processing == 1);

        // Semua WAITING -> semuanya belum terkirim, dipulihkan.
        MessageQueue waiting = new MessageQueue(List.of("a", "b"), 1);
        DeliveryLog waitingLog = new DeliveryLog(2);
        FailureRecovery.Result waitingResult = FailureRecovery.plan(waiting, waitingLog, "a\nb", "a\nb");
        check(waitingResult.recover);
        check("a\nb".equals(waitingResult.text));
        check(waitingResult.included == 2);

        // Null queue/log -> tidak ada perubahan.
        FailureRecovery.Result empty = FailureRecovery.plan(null, stoppedLog, "x", "x");
        check(!empty.recover && !empty.clearDraft && !empty.blocked);

        System.out.println(passed + " pemeriksaan recovery PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Recovery check failed at #" + passed);
        passed++;
    }
}
