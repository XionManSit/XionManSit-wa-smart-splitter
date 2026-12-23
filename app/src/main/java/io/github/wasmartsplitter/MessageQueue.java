package io.github.wasmartsplitter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class MessageQueue {
    enum Stage { READY, DRAFT, WAITING, PAUSED, STOPPED, DONE }

    final List<String> messages;
    final int delaySeconds;
    private int confirmed;
    private boolean draftOpen;
    private boolean paused;
    private boolean stopped;
    private boolean automaticDraftPending;
    private long readyAt;

    MessageQueue(List<String> messages, int delaySeconds) {
        this(messages, delaySeconds, 0, false, false, 0);
    }

    MessageQueue(List<String> messages, int delaySeconds, int confirmed,
            boolean draftOpen, boolean paused, long readyAt) {
        if (messages.isEmpty() || delaySeconds < 0 || delaySeconds > 300
                || confirmed < 0 || confirmed > messages.size()
                || readyAt < 0 || (draftOpen && confirmed == messages.size())) {
            throw new IllegalArgumentException();
        }
        this.messages = Collections.unmodifiableList(new ArrayList<>(messages));
        this.delaySeconds = delaySeconds;
        this.confirmed = confirmed;
        this.draftOpen = draftOpen;
        this.paused = paused;
        this.readyAt = readyAt;
    }

    static List<String> split(CharSequence source) {
        List<String> messages = new ArrayList<>();
        for (String line : source.toString().split("\\R")) {
            if (!line.codePoints().allMatch(cp -> Character.isWhitespace(cp)
                    || Character.isSpaceChar(cp))) {
                messages.add(line);
            }
        }
        return messages;
    }

    int confirmed() { return confirmed; }
    boolean hasDraft() { return draftOpen; }
    boolean isPaused() { return paused; }
    boolean isStopped() { return stopped; }
    long readyAt() { return readyAt; }
    boolean hasAutomaticDraft() { return automaticDraftPending; }

    Stage stage(long now) {
        if (confirmed == messages.size()) return Stage.DONE;
        if (stopped) return Stage.STOPPED;
        if (paused) return Stage.PAUSED;
        if (draftOpen) return Stage.DRAFT;
        return now < readyAt ? Stage.WAITING : Stage.READY;
    }

    String current() { return messages.get(confirmed); }

    void opened(long now) {
        if (stage(now) != Stage.READY) throw new IllegalStateException();
        cancelAutomaticDraft();
        draftOpen = true;
    }

    void confirm(long now) {
        confirm(now, false);
    }

    void confirm(long now, boolean openNextDraft) {
        if (stage(now) != Stage.DRAFT) throw new IllegalStateException();
        draftOpen = false;
        confirmed++;
        readyAt = now + delaySeconds * 1000L;
        automaticDraftPending = openNextDraft && confirmed < messages.size();
    }

    void cancelAutomaticDraft() { automaticDraftPending = false; }

    void pause() {
        cancelAutomaticDraft();
        paused = true;
    }

    void resume() { paused = false; }

    void stop() {
        cancelAutomaticDraft();
        stopped = true;
    }
}
