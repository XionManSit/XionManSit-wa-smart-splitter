package io.github.wasmartsplitter;

import java.util.List;

/**
 * V1.2.2 Smart Failed Message Recovery (logika murni, host-testable).
 *
 * Hanya pesan yang dipastikan BELUM terkirim yang masuk draf: FAILED,
 * STOPPED (dihentikan sebelum konfirmasi) dan WAITING. SENT, UNCERTAIN dan
 * PROCESSING dikecualikan: SENT sudah diproses, UNCERTAIN tidak pasti,
 * PROCESSING sedang berjalan. Identitas item adalah indeks dalam sesi
 * (queueId/index), bukan isi teks, jadi dua pesan dengan teks identik
 * tetap memiliki identitas berbeda.
 */
public final class FailureRecovery {
    public static final class Result {
        public final boolean recover;
        public final boolean clearDraft;
        public final boolean blocked;
        public final String text;
        public final int included;
        public final int sent;
        public final int uncertain;
        public final int processing;

        Result(boolean recover, boolean clearDraft, boolean blocked, String text,
               int included, int sent, int uncertain, int processing) {
            this.recover = recover;
            this.clearDraft = clearDraft;
            this.blocked = blocked;
            this.text = text;
            this.included = included;
            this.sent = sent;
            this.uncertain = uncertain;
            this.processing = processing;
        }
    }

    private FailureRecovery() {}

    public static Result plan(MessageQueue queue, DeliveryLog log,
                             String originalSource, String currentSource) {
        if (queue == null || log == null) {
            return new Result(false, false, false, null, 0, 0, 0, 0);
        }
        List<String> messages = queue.messages;
        StringBuilder text = new StringBuilder();
        int included = 0, sent = 0, uncertain = 0, processing = 0;
        for (int i = 0; i < messages.size(); i++) {
            DeliveryLog.Status status = log.status(i);
            switch (status) {
                case SENT: sent++; break;
                case UNCERTAIN: uncertain++; break;
                case PROCESSING: processing++; break;
                case FAILED:
                case STOPPED:
                case WAITING:
                    included++;
                    if (text.length() > 0) text.append('\n');
                    text.append(messages.get(i));
                    break;
                default: break;
            }
        }
        boolean blocked = originalSource != null && currentSource != null
                && !originalSource.equals(currentSource);
        boolean recover = included > 0 && !blocked;
        boolean clearDraft = !recover && !blocked;
        return new Result(recover, clearDraft, blocked, recover ? text.toString() : null,
                included, sent, uncertain, processing);
    }
}
