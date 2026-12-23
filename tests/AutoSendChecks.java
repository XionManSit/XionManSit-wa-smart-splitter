package io.github.wasmartsplitter;

import java.util.Arrays;

public final class AutoSendChecks {
    private static int passed;

    public static void main(String[] args) {
        check(AutoSendPolicy.READY_TIMEOUT_MS > 0);
        check(AutoSendPolicy.SENT_TIMEOUT_MS > 0);
        check(AutoSendPolicy.PROBE_INTERVAL_MS > 0
                && AutoSendPolicy.PROBE_INTERVAL_MS < AutoSendPolicy.READY_TIMEOUT_MS);
        check(AutoSendPolicy.RETURN_DELAY_MS > 0);
        check(AutoSendPolicy.MISMATCH_GRACE_MS > 0
                && AutoSendPolicy.MISMATCH_GRACE_MS < AutoSendPolicy.READY_TIMEOUT_MS);

        check(AutoSendPolicy.matchesDraft("Halo", "Halo"));
        check(!AutoSendPolicy.matchesDraft("Halo", "Halo!"));
        check(!AutoSendPolicy.matchesDraft("Halo", null));
        check(!AutoSendPolicy.matchesDraft(null, "Halo"));
        check(!AutoSendPolicy.matchesDraft("", ""));
        check(!AutoSendPolicy.matchesDraft("Halo", ""));

        check(AutoSendPolicy.sentConfirmed("Halo", ""));
        check(AutoSendPolicy.sentConfirmed("Halo", "Halo!"));
        check(!AutoSendPolicy.sentConfirmed("Halo", "Halo"));
        check(!AutoSendPolicy.sentConfirmed("Halo", null));
        check(!AutoSendPolicy.sentConfirmed(null, "Halo"));
        check(!AutoSendPolicy.sentConfirmed("", "Halo"));

        check("com.whatsapp:id/send".equals(AutoSendPolicy.viewId("com.whatsapp", "send")));
        check("com.whatsapp.w4b:id/entry".equals(AutoSendPolicy.viewId("com.whatsapp.w4b", "entry")));
        check(AutoSendPolicy.viewId("io.github.wasmartsplitter", "send") == null);
        check(AutoSendPolicy.viewId("com.whatsapp.evil", "send") == null);
        check(AutoSendPolicy.viewId("com.whatsapp", null) == null);
        check(AutoSendPolicy.viewId("com.whatsapp", "") == null);
        check(AutoSendPolicy.viewId("com.whatsapp", "a/b") == null);

        check(AutoSendPolicy.composerViewIds("com.whatsapp").length == 3);
        check(AutoSendPolicy.composerViewIds("com.whatsapp.w4b").length == 3);
        check(AutoSendPolicy.composerViewIds("com.whatsapp.evil").length == 0);
        check(Arrays.asList(AutoSendPolicy.composerViewIds("com.whatsapp"))
                .contains("com.whatsapp:id/entry"));
        check(Arrays.asList(AutoSendPolicy.composerViewIds("com.whatsapp"))
                .contains("com.whatsapp:id/input_edit_text"));
        check(Arrays.asList(AutoSendPolicy.composerViewIds("com.whatsapp.w4b"))
                .contains("com.whatsapp.w4b:id/message_entry"));

        check(AutoSendPolicy.isComposerViewId("com.whatsapp", "com.whatsapp:id/entry"));
        check(AutoSendPolicy.isComposerViewId("com.whatsapp", "com.whatsapp:id/input_edit_text"));
        check(AutoSendPolicy.isComposerViewId("com.whatsapp.w4b", "com.whatsapp.w4b:id/message_entry"));
        check(!AutoSendPolicy.isComposerViewId("com.whatsapp", "com.whatsapp:id/send"));
        check(!AutoSendPolicy.isComposerViewId("com.whatsapp", "com.whatsapp.w4b:id/entry"));
        check(!AutoSendPolicy.isComposerViewId("com.whatsapp.evil", "com.whatsapp.evil:id/entry"));
        check(!AutoSendPolicy.isComposerViewId("com.whatsapp", null));

        check(AutoSendPolicy.isSendViewId("com.whatsapp", "com.whatsapp:id/send"));
        check(AutoSendPolicy.isSendViewId("com.whatsapp.w4b", "com.whatsapp.w4b:id/send"));
        check(!AutoSendPolicy.isSendViewId("com.whatsapp", "com.whatsapp:id/entry"));
        check(!AutoSendPolicy.isSendViewId("com.whatsapp.evil", "com.whatsapp.evil:id/send"));
        check(!AutoSendPolicy.isSendViewId("com.whatsapp", null));

        check(AutoSendPolicy.canArm(true, true, false, "com.whatsapp", "q/0", "Halo"));
        check(AutoSendPolicy.canArm(true, true, false, "com.whatsapp.w4b", "q/1", "Halo"));
        check(!AutoSendPolicy.canArm(false, true, false, "com.whatsapp", "q/0", "Halo"));
        check(!AutoSendPolicy.canArm(true, false, false, "com.whatsapp", "q/0", "Halo"));
        check(!AutoSendPolicy.canArm(true, true, true, "com.whatsapp", "q/0", "Halo"));
        check(!AutoSendPolicy.canArm(true, true, false, "io.github.wasmartsplitter", "q/0", "Halo"));
        check(!AutoSendPolicy.canArm(true, true, false, "com.whatsapp.evil", "q/0", "Halo"));
        check(!AutoSendPolicy.canArm(true, true, false, "com.whatsapp", "", "Halo"));
        check(!AutoSendPolicy.canArm(true, true, false, "com.whatsapp", null, "Halo"));
        check(!AutoSendPolicy.canArm(true, true, false, "com.whatsapp", "q/0", ""));
        check(!AutoSendPolicy.canArm(true, true, false, "com.whatsapp", "q/0", null));
        check(!AutoSendPolicy.canArm(true, true, false, null, "q/0", "Halo"));

        check(AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo"));
        check(AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp.w4b", "com.whatsapp.w4b", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(false, true, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, false, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, false, false,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, true,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "io.github.wasmartsplitter", "io.github.wasmartsplitter", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp.evil", "com.whatsapp.evil", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp.w4b", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                null, "com.whatsapp", "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", null, "Halo", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", null, "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", "", "Halo"));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", null));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", ""));
        check(!AutoSendPolicy.canClick(true, true, true, false,
                "com.whatsapp", "com.whatsapp", "Halo", "Halo!"));

        check(AutoSendPolicy.REASON_UNCERTAIN.equals(
                AutoSendPolicy.failureReason(true, true, true)));
        check(AutoSendPolicy.REASON_SEND_UNAVAILABLE.equals(
                AutoSendPolicy.failureReason(false, true, true)));
        check(AutoSendPolicy.REASON_DRAFT_MISMATCH.equals(
                AutoSendPolicy.failureReason(false, false, true)));
        check(AutoSendPolicy.REASON_NOT_READY.equals(
                AutoSendPolicy.failureReason(false, false, false)));
        System.out.println(passed + " pemeriksaan Full Auto Send PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed at " + passed);
        passed++;
    }
}
