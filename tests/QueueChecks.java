package io.github.wasmartsplitter;

import java.util.ArrayList;
import java.util.List;

public final class QueueChecks {
    private static int passed;

    public static void main(String[] args) {
        equal(List.of("Satu", "dua", "tiga", "Empat"), MessageQueue.split("Satu\r\n\rdua\n\t\ntiga\u2028Empat"));
        equal(List.of("  salam ", "🙂", "  1 + 1?  "), MessageQueue.split("\u00a0\n  salam \n🙂\n  1 + 1?  "));
        equal(List.of(), MessageQueue.split(" \n\t\r\n\u2007"));
        equal(List.of("halo", "halo"), MessageQueue.split("halo\nhalo"));
        equal("628123456789", PhoneNumber.internationalDigits(" +62 (812) 3456-789 "));
        equal("628123456789", PhoneNumber.internationalDigits("08123456789"));
        equal("628123456789", PhoneNumber.internationalDigits("62812 3456-789"));
        equal("628123456789", PhoneNumber.internationalDigits("08 12-3456 789"));
        equal(null, PhoneNumber.internationalDigits("0812"));
        equal(null, PhoneNumber.internationalDigits("+628123456789;ext=3"));
        equal(null, PhoneNumber.internationalDigits("+008123456789"));
        equal(null, PhoneNumber.internationalDigits("+6212345678901234"));

        List<String> original = new ArrayList<>(List.of("satu", "dua"));
        MessageQueue queue = new MessageQueue(original, 3);
        original.clear();
        equal("satu", queue.current());
        equal(MessageQueue.Stage.READY, queue.stage(100));
        rejects(() -> queue.confirm(100));
        queue.opened(100);
        equal(0, queue.confirmed());
        rejects(() -> queue.opened(100));
        queue.pause();
        equal(MessageQueue.Stage.PAUSED, queue.stage(100));
        rejects(() -> queue.confirm(101));
        queue.resume();
        equal(MessageQueue.Stage.DRAFT, queue.stage(100));
        queue.confirm(100);
        equal(1, queue.confirmed());
        equal(MessageQueue.Stage.WAITING, queue.stage(3099));
        rejects(() -> queue.opened(3099));
        equal(MessageQueue.Stage.READY, queue.stage(3100));
        equal("dua", queue.current());
        queue.opened(3100);
        MessageQueue restored = new MessageQueue(queue.messages, 3, queue.confirmed(),
                queue.hasDraft(), true, queue.readyAt());
        equal(MessageQueue.Stage.PAUSED, restored.stage(9000));
        restored.resume();
        equal(MessageQueue.Stage.DRAFT, restored.stage(9000));
        restored.confirm(9000);
        equal(MessageQueue.Stage.DONE, restored.stage(9000));
        equal(2, restored.confirmed());
        rejects(() -> restored.confirm(9000));
        MessageQueue zeroDelay = new MessageQueue(List.of("satu", "dua"), 0);
        zeroDelay.opened(10);
        zeroDelay.confirm(10);
        equal(MessageQueue.Stage.READY, zeroDelay.stage(10));

        MessageQueue guided = new MessageQueue(List.of("satu", "dua", "tiga"), 3);
        equal(false, guided.hasAutomaticDraft());
        guided.opened(100);
        equal(false, guided.hasAutomaticDraft());
        guided.confirm(100, true);
        equal(true, guided.hasAutomaticDraft());
        equal(MessageQueue.Stage.WAITING, guided.stage(3099));
        rejects(() -> guided.opened(3099));
        equal("dua", guided.current());
        guided.opened(3100);
        equal(false, guided.hasAutomaticDraft());
        equal(1, guided.confirmed());
        rejects(() -> guided.opened(3100));
        guided.confirm(3200, true);
        equal(true, guided.hasAutomaticDraft());
        guided.pause();
        equal(false, guided.hasAutomaticDraft());
        equal(MessageQueue.Stage.PAUSED, guided.stage(10000));
        guided.resume();
        equal(false, guided.hasAutomaticDraft());
        equal("tiga", guided.current());
        guided.opened(10000);
        guided.confirm(10000, true);
        equal(false, guided.hasAutomaticDraft());
        equal(MessageQueue.Stage.DONE, guided.stage(10000));

        MessageQueue backgrounded = new MessageQueue(List.of("satu", "dua"), 0);
        backgrounded.opened(1);
        backgrounded.confirm(1, true);
        backgrounded.cancelAutomaticDraft();
        equal(false, backgrounded.hasAutomaticDraft());
        equal(MessageQueue.Stage.READY, backgrounded.stage(1));
        MessageQueue pausedOnFailure = new MessageQueue(List.of("satu", "dua"), 0);
        pausedOnFailure.opened(1);
        pausedOnFailure.confirm(1, true);
        pausedOnFailure.pause();
        equal(1, pausedOnFailure.confirmed());
        equal("dua", pausedOnFailure.current());
        equal(false, pausedOnFailure.hasDraft());
        equal(false, pausedOnFailure.hasAutomaticDraft());
        rejects(() -> pausedOnFailure.opened(2));
        pausedOnFailure.resume();
        equal(MessageQueue.Stage.READY, pausedOnFailure.stage(2));
        equal(false, pausedOnFailure.hasAutomaticDraft());
        MessageQueue restoredDraft = new MessageQueue(List.of("satu", "dua"), 0, 1, true, true, 0);
        equal(false, restoredDraft.hasAutomaticDraft());
        rejects(() -> restoredDraft.confirm(2, true));

        MessageQueue stopped = new MessageQueue(List.of("satu", "dua"), 3);
        stopped.opened(10);
        stopped.confirm(10, true);
        stopped.stop();
        equal(MessageQueue.Stage.STOPPED, stopped.stage(9999));
        equal(1, stopped.confirmed());
        equal(false, stopped.hasAutomaticDraft());
        stopped.resume();
        equal(MessageQueue.Stage.STOPPED, stopped.stage(9999));
        rejects(() -> stopped.opened(9999));
        rejects(() -> stopped.confirm(9999));
        MessageQueue stoppedWithDraft = new MessageQueue(List.of("satu"), 0);
        stoppedWithDraft.opened(5);
        stoppedWithDraft.stop();
        equal(true, stoppedWithDraft.hasDraft());
        equal(0, stoppedWithDraft.confirmed());
        equal(MessageQueue.Stage.STOPPED, stoppedWithDraft.stage(5));
        String digest = "a".repeat(64);
        String apk = "XMS-WA-Smart-V1.3.apk";
        String asset = OfficialIdentity.RELEASES + "/download/v1.3.0/" + apk;
        equal(true, UpdatePolicy.isNewer("1.2", "1.3", "v1.3.0", 4, 5));
        equal(false, UpdatePolicy.isNewer("1.2", "1.1", "v1.1.0", 4, 5));
        equal(false, UpdatePolicy.isNewer("1.2", "1.3", "v1.3.0", 4, 4));
        equal(false, UpdatePolicy.isNewer("1.2", "1.3-beta", "v1.3-beta", 4, 5));
        equal(false, UpdatePolicy.isNewer("1.2", "1.3", "v1.4.0", 4, 5));
        equal(false, UpdatePolicy.isNewer("1.2", "1.3", "v1.3.0", 4, Long.MAX_VALUE));
        equal(true, UpdatePolicy.officialAsset(asset, "v1.3.0", apk));
        equal(false, UpdatePolicy.officialAsset(asset.replace("github.com", "github.com.example.org"), "v1.3.0", apk));
        equal(false, UpdatePolicy.officialAsset(asset + "?next=elsewhere", "v1.3.0", apk));
        equal(false, UpdatePolicy.officialAsset(asset, "v1.3.0-beta", apk));
        equal(false, UpdatePolicy.officialAsset(asset, "v1.3.0", "XMS-WA-Smart-V1.3-debug.apk"));
        equal(true, UpdatePolicy.allowedRedirect(java.net.URI.create("https://release-assets.githubusercontent.com/p")));
        equal(false, UpdatePolicy.allowedRedirect(java.net.URI.create("http://release-assets.githubusercontent.com/p")));
        equal(false, UpdatePolicy.allowedRedirect(java.net.URI.create("https://release-assets.githubusercontent.com.evil.org/p")));
        equal(false, UpdatePolicy.allowedRedirect(java.net.URI.create("https://release-assets.githubusercontent.com:8080/p")));
        equal(digest, UpdatePolicy.findChecksum(digest + "  " + apk, apk));
        equal(digest, UpdatePolicy.findChecksum(digest + " *" + apk, apk));
        equal(null, UpdatePolicy.findChecksum(digest + "  unexpected.apk", apk));
        equal(null, UpdatePolicy.findChecksum(digest + "  " + apk + "\n" + digest + "  " + apk, apk));
        equal(null, UpdatePolicy.findChecksum("x".repeat(64) + "  " + apk, apk));
        System.out.println(passed + " pemeriksaan PASS");
    }

    private static void equal(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
        passed++;
    }

    private static void rejects(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalStateException expected) {
            passed++;
            return;
        }
        throw new AssertionError("Expected rejected transition");
    }
}
