package io.github.wasmartsplitter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * UI-122-07: posisi awal baris teks asli (logis, bukan visual).
 * Dipakai NumberedEditor untuk menulis nomor urut di gutter kiri.
 * Baris visual yang terwrap tidak menambah nomor; nomor mengikuti awal
 * baris teks asli dan diperbarui otomatis saat teks berubah/dihapus.
 */
final class LineNumbers {

    private static final Pattern BREAK = Pattern.compile("\\R");

    /** @return indeks karakter awal setiap baris (selalu diawali 0). */
    static int[] lineStarts(String text) {
        List<Integer> starts = new ArrayList<>();
        starts.add(0);
        if (text == null || text.isEmpty()) return new int[] {0};
        Matcher matcher = BREAK.matcher(text);
        while (matcher.find()) {
            int end = matcher.end();
            if (end < text.length()) starts.add(end);
        }
        int[] result = new int[starts.size()];
        for (int i = 0; i < result.length; i++) result[i] = starts.get(i);
        return result;
    }

    /** Nomor urut (1-based) untuk baris visual yang diawali lineStart; 0 bila tak dikenal. */
    static int numberFor(int[] starts, int lineStart) {
        for (int i = 0; i < starts.length; i++) {
            if (starts[i] == lineStart) return i + 1;
        }
        return 0;
    }
}