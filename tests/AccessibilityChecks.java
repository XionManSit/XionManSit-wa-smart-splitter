package io.github.wasmartsplitter;

public final class AccessibilityChecks {
    private static int passed;

    public static void main(String[] args) {
        check(AccessibilityPolicy.navigationButton(true, true, true, false, true));
        check(!AccessibilityPolicy.navigationButton(false, true, true, false, true));
        check(!AccessibilityPolicy.navigationButton(true, false, true, false, true));
        check(!AccessibilityPolicy.navigationButton(true, true, false, false, true));
        check(!AccessibilityPolicy.navigationButton(true, true, true, true, true));
        check(!AccessibilityPolicy.navigationButton(true, true, true, false, false));

        check(AccessibilityPolicy.isWhatsAppPackage("com.whatsapp"));
        check(AccessibilityPolicy.isWhatsAppPackage("com.whatsapp.w4b"));
        check(!AccessibilityPolicy.isWhatsAppPackage("io.github.wasmartsplitter"));
        check(!AccessibilityPolicy.isWhatsAppPackage("com.whatsapp.evil"));
        check(!AccessibilityPolicy.isWhatsAppPackage(""));
        check(!AccessibilityPolicy.isWhatsAppPackage(null));

        check(AccessibilityPolicy.canGoBack(true, false, "com.whatsapp", 1000, -1));
        check(AccessibilityPolicy.canGoBack(true, false, "com.whatsapp.w4b", 1000, -1));
        check(!AccessibilityPolicy.canGoBack(false, false, "com.whatsapp", 1000, -1));
        check(!AccessibilityPolicy.canGoBack(true, true, "com.whatsapp", 1000, -1));
        check(!AccessibilityPolicy.canGoBack(true, false, "io.github.wasmartsplitter", 1000, -1));
        check(!AccessibilityPolicy.canGoBack(true, false, "com.whatsapp.evil", 1000, -1));
        check(!AccessibilityPolicy.canGoBack(true, false, null, 1000, -1));
        check(!AccessibilityPolicy.canGoBack(true, false, "com.whatsapp", 1000, 500));
        check(AccessibilityPolicy.canGoBack(true, false, "com.whatsapp", 1750, 1000));
        check(!AccessibilityPolicy.canGoBack(true, false, "com.whatsapp", 100, 1000));
        System.out.println(passed + " pemeriksaan aksesibilitas PASS");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed at " + passed);
        passed++;
    }
}
