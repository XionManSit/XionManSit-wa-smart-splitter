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
        equal(null, PhoneNumber.internationalDigits("08123456789"));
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
