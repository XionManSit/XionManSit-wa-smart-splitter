package io.github.wasmartsplitter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Catatan status pengiriman per pesan (Smart Failed Message V1.2.1).
 *
 * Status internal: WAITING (menunggu), PROCESSING (sedang diproses), SENT
 * (berhasil berdasarkan verifikasi UI), FAILED (gagal terkonfirmasi),
 * UNCERTAIN (status tidak pasti), STOPPED (dihentikan).
 *
 * Verifikasi UI bukan bukti resmi pesan diterima penerima.
 */
final class DeliveryLog {
    enum Status {
        WAITING("W"), PROCESSING("P"), SENT("S"), FAILED("F"), UNCERTAIN("U"), STOPPED("X");

        final String code;

        Status(String code) {
            this.code = code;
        }

        static Status of(String code) {
            for (Status status : values()) {
                if (status.code.equals(code)) return status;
            }
            throw new IllegalArgumentException("Kode status tidak dikenal: " + code);
        }
    }

    private final Status[] statuses;
    private final String[] reasons;

    DeliveryLog(int size) {
        if (size <= 0) throw new IllegalArgumentException();
        statuses = new Status[size];
        reasons = new String[size];
        Arrays.fill(statuses, Status.WAITING);
    }

    private DeliveryLog(Status[] statuses, String[] reasons) {
        this.statuses = statuses;
        this.reasons = reasons;
    }

    int size() {
        return statuses.length;
    }

    Status status(int index) {
        return statuses[bounds(index)];
    }

    String reason(int index) {
        return reasons[bounds(index)];
    }

    /** Menunggu → Sedang diproses; hanya untuk pesan yang belum diproses. */
    boolean markOpened(int index) {
        int i = bounds(index);
        if (statuses[i] != Status.WAITING) return false;
        statuses[i] = Status.PROCESSING;
        return true;
    }

    /** Berhasil berdasarkan verifikasi UI. Terminal dari diproses/tidak pasti. */
    boolean markSent(int index) {
        int i = bounds(index);
        if (statuses[i] != Status.PROCESSING && statuses[i] != Status.UNCERTAIN) return false;
        statuses[i] = Status.SENT;
        reasons[i] = null;
        return true;
    }

    /** Gagal terkonfirmasi. Hanya untuk diproses/tidak pasti; alasan wajib. */
    boolean markFailed(int index, String reason) {
        int i = bounds(index);
        if (statuses[i] != Status.PROCESSING && statuses[i] != Status.UNCERTAIN) return false;
        if (reason == null || reason.isEmpty()) return false;
        statuses[i] = Status.FAILED;
        reasons[i] = reason;
        return true;
    }

    /** Status tidak pasti. Tidak pernah diulang otomatis. */
    boolean markUncertain(int index, String reason) {
        int i = bounds(index);
        if (statuses[i] != Status.PROCESSING) return false;
        statuses[i] = Status.UNCERTAIN;
        reasons[i] = reason == null || reason.isEmpty() ? "uncertain" : reason;
        return true;
    }

    /** Kirim ulang hanya untuk pesan gagal terkonfirmasi. */
    boolean resend(int index) {
        int i = bounds(index);
        if (statuses[i] != Status.FAILED) return false;
        statuses[i] = Status.WAITING;
        reasons[i] = null;
        return true;
    }

    /** Menandai semua pesan yang belum selesai sebagai dihentikan. */
    boolean markStopped() {
        boolean changed = false;
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i] == Status.WAITING || statuses[i] == Status.PROCESSING) {
                statuses[i] = Status.STOPPED;
                changed = true;
            }
        }
        return changed;
    }

    int count(Status status) {
        int total = 0;
        for (Status value : statuses) {
            if (value == status) total++;
        }
        return total;
    }

    /** Jumlah item yang sudah diproses: berhasil verifikasi UI + gagal terkonfirmasi. */
    int processed() {
        return count(Status.SENT) + count(Status.FAILED);
    }

    List<Integer> withStatus(Status status) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i] == status) result.add(i);
        }
        return result;
    }

    String encode() {
        StringBuilder codes = new StringBuilder();
        for (Status status : statuses) codes.append(status.code);
        return codes.toString();
    }

    String encodeReasons() {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < reasons.length; i++) {
            if (i > 0) joined.append(',');
            if (reasons[i] != null) joined.append(reasons[i]);
        }
        return joined.toString();
    }

    static DeliveryLog decode(String codes, String reasonList, int size) {
        if (codes == null || size <= 0 || codes.length() != size) {
            throw new IllegalArgumentException("Panjang catatan pengiriman tidak cocok.");
        }
        Status[] parsed = new Status[size];
        for (int i = 0; i < size; i++) {
            parsed[i] = Status.of(codes.substring(i, i + 1));
        }
        String[] reasons = new String[size];
        if (reasonList != null && !reasonList.isEmpty()) {
            String[] parts = reasonList.split(",", -1);
            if (parts.length != size) throw new IllegalArgumentException("Alasan pengiriman tidak cocok.");
            for (int i = 0; i < size; i++) {
                if (!parts[i].isEmpty()) {
                    if (parsed[i] != Status.FAILED && parsed[i] != Status.UNCERTAIN) {
                        throw new IllegalArgumentException("Alasan melekat pada status tanpa alasan.");
                    }
                    reasons[i] = parts[i];
                } else if (parsed[i] == Status.FAILED || parsed[i] == Status.UNCERTAIN) {
                    reasons[i] = "uncertain";
                    if (parsed[i] == Status.FAILED) reasons[i] = "unspecified";
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (parsed[i] == Status.FAILED) reasons[i] = "unspecified";
                else if (parsed[i] == Status.UNCERTAIN) reasons[i] = "uncertain";
            }
        }
        for (int i = 0; i < size; i++) {
            if (parsed[i] == Status.FAILED && (reasons[i] == null || reasons[i].isEmpty())) {
                reasons[i] = "unspecified";
            }
        }
        return new DeliveryLog(parsed, reasons);
    }

    private int bounds(int index) {
        if (index < 0 || index >= statuses.length) throw new IndexOutOfBoundsException();
        return index;
    }
}