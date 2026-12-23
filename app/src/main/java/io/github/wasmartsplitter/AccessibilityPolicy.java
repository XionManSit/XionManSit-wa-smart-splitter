package io.github.wasmartsplitter;

final class AccessibilityPolicy {
    static final long BACK_COOLDOWN_MS = 750L;
    static final String APP_PACKAGE = "io.github.wasmartsplitter";
    static final String WHATSAPP = "com.whatsapp";
    static final String WHATSAPP_BUSINESS = "com.whatsapp.w4b";

    private AccessibilityPolicy() {}

    static boolean navigationButton(boolean optedIn, boolean serviceEnabled, boolean active,
            boolean locked, boolean outsideApp) {
        return optedIn && serviceEnabled && active && !locked && outsideApp;
    }

    static boolean isWhatsAppPackage(String packageName) {
        return WHATSAPP.equals(packageName) || WHATSAPP_BUSINESS.equals(packageName);
    }

    static boolean canGoBack(boolean optedIn, boolean locked, String foregroundPackage,
            long now, long lastBackAt) {
        if (!optedIn || locked || !isWhatsAppPackage(foregroundPackage)) return false;
        return lastBackAt < 0 || now - lastBackAt >= BACK_COOLDOWN_MS;
    }
}
