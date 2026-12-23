package io.github.wasmartsplitter;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.KeyguardManager;
import android.content.Context;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;

public final class XmsAccessibilityService extends AccessibilityService {
    private static final String PREFS = "xms_accessibility";
    private static final String OPT_IN = "accessibilityOptIn";
    private static volatile XmsAccessibilityService connected;
    private String foregroundPackage = "";
    private long lastBackAt = -1;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        connected = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence packageName = event.getPackageName();
        if (packageName == null) return;
        String value = packageName.toString();
        if (AccessibilityPolicy.isWhatsAppPackage(value)) {
            foregroundPackage = value;
        } else if (!AccessibilityPolicy.APP_PACKAGE.equals(value)) {
            foregroundPackage = "";
        }
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (connected == this) connected = null;
        foregroundPackage = "";
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        if (connected == this) connected = null;
        super.onDestroy();
    }

    private boolean screenUnavailable() {
        PowerManager power = getSystemService(PowerManager.class);
        if (power == null || !power.isInteractive()) return true;
        KeyguardManager keyguard = getSystemService(KeyguardManager.class);
        return keyguard != null && keyguard.isKeyguardLocked();
    }

    static boolean isOptedIn(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(OPT_IN, false);
    }

    static void setOptIn(Context context, boolean optedIn) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(OPT_IN, optedIn).apply();
    }

    static boolean isEnabled(Context context) {
        AccessibilityManager manager = context.getSystemService(AccessibilityManager.class);
        if (manager == null || !manager.isEnabled()) return false;
        for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (info == null || info.getResolveInfo() == null
                    || info.getResolveInfo().serviceInfo == null) continue;
            String packageName = info.getResolveInfo().serviceInfo.packageName;
            String className = info.getResolveInfo().serviceInfo.name;
            if (context.getPackageName().equals(packageName)
                    && XmsAccessibilityService.class.getName().equals(className)) return true;
        }
        return false;
    }

    static boolean requestBack() {
        XmsAccessibilityService service = connected;
        if (service == null) return false;
        boolean optedIn = service.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(OPT_IN, false);
        long now = SystemClock.elapsedRealtime();
        if (!AccessibilityPolicy.canGoBack(optedIn, service.screenUnavailable(),
                service.foregroundPackage, now, service.lastBackAt)) return false;
        service.lastBackAt = now;
        return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
    }
}
