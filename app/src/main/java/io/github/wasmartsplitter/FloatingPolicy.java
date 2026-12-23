package io.github.wasmartsplitter;

final class FloatingPolicy {
    static final long HANDOFF_LIMIT_MS = 45_000;

    private FloatingPolicy() {}

    static boolean visible(boolean optedIn, boolean permitted, boolean active, boolean locked,
            boolean focused, boolean outsideApp, long now, long handoffExpiresAt) {
        return optedIn && permitted && active && !locked
                && (focused || (outsideApp && now < handoffExpiresAt));
    }

    static int clamp(int coordinate, int maximum) {
        return Math.max(0, Math.min(coordinate, Math.max(0, maximum)));
    }
}
