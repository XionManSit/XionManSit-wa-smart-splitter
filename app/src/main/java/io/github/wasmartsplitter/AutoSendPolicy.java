package io.github.wasmartsplitter;

final class AutoSendPolicy {
    static final long READY_TIMEOUT_MS = 12_000L;
    static final long SENT_TIMEOUT_MS = 5_000L;
    static final long PROBE_INTERVAL_MS = 250L;
    static final long RETURN_DELAY_MS = 350L;
    static final long MISMATCH_GRACE_MS = 1_500L;

    static final String ACTION_RESULT = "io.github.wasmartsplitter.action.AUTO_SEND_RESULT";
    static final String EXTRA_ITEM_ID = "itemId";
    static final String EXTRA_SENT = "sent";
    static final String EXTRA_REASON = "reason";

    static final String REASON_DISABLED = "disabled";
    static final String REASON_LOCKED = "locked";
    static final String REASON_DRAFT_MISMATCH = "draft_mismatch";
    static final String REASON_NOT_READY = "not_ready";
    static final String REASON_SEND_UNAVAILABLE = "send_unavailable";
    static final String REASON_TIMEOUT = "timeout";
    static final String REASON_UNCERTAIN = "uncertain";

    private static final String[] COMPOSER_LEAVES = { "entry", "input_edit_text", "message_entry" };

    private AutoSendPolicy() {}

    static boolean matchesDraft(String expected, String actual) {
        return expected != null && !expected.isEmpty() && expected.equals(actual);
    }

    static boolean sentConfirmed(String expected, String actual) {
        return expected != null && !expected.isEmpty() && actual != null && !expected.equals(actual);
    }

    static String viewId(String packageName, String leaf) {
        if (!AccessibilityPolicy.isWhatsAppPackage(packageName)
                || leaf == null || leaf.isEmpty() || leaf.indexOf('/') >= 0) return null;
        return packageName + ":id/" + leaf;
    }

    static String[] composerViewIds(String packageName) {
        if (!AccessibilityPolicy.isWhatsAppPackage(packageName)) return new String[0];
        String[] ids = new String[COMPOSER_LEAVES.length];
        for (int i = 0; i < COMPOSER_LEAVES.length; i++) {
            ids[i] = viewId(packageName, COMPOSER_LEAVES[i]);
        }
        return ids;
    }

    static boolean isSendViewId(String packageName, String viewId) {
        return viewId != null && viewId.equals(viewId(packageName, "send"));
    }

    static boolean isComposerViewId(String packageName, String viewId) {
        if (viewId == null) return false;
        for (String candidate : composerViewIds(packageName)) {
            if (viewId.equals(candidate)) return true;
        }
        return false;
    }

    static boolean canArm(boolean connected, boolean optedIn, boolean locked,
            String targetPackage, String itemId, String expected) {
        return connected && optedIn && !locked
                && AccessibilityPolicy.isWhatsAppPackage(targetPackage)
                && itemId != null && !itemId.isEmpty()
                && expected != null && !expected.isEmpty();
    }

    static boolean canClick(boolean armed, boolean optedIn, boolean serviceEnabled, boolean locked,
            String targetPackage, String foregroundPackage, String expected, String composer) {
        return armed && optedIn && serviceEnabled && !locked
                && AccessibilityPolicy.isWhatsAppPackage(targetPackage)
                && targetPackage.equals(foregroundPackage)
                && matchesDraft(expected, composer);
    }

    static String failureReason(boolean clicked, boolean matched, boolean mismatched) {
        if (clicked) return REASON_UNCERTAIN;
        if (matched) return REASON_SEND_UNAVAILABLE;
        if (mismatched) return REASON_DRAFT_MISMATCH;
        return REASON_NOT_READY;
    }
}
