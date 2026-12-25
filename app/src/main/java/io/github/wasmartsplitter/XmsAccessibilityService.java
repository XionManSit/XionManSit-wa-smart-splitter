package io.github.wasmartsplitter;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.accessibilityservice.GestureDescription;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public final class XmsAccessibilityService extends AccessibilityService {
    private static final String PREFS = "xms_accessibility";
    private static final String OPT_IN = "accessibilityOptIn";
    private static final String AUTO_SEND_OPT_IN = "autoSendOptIn";
    private static volatile XmsAccessibilityService connected;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable poll = this::pollAutoSend;
    private AutoSendRequest request;
    private boolean pollScheduled;
    private String foregroundPackage = "";
    private long lastBackAt = -1;

    private static final class AutoSendRequest {
        final String itemId;
        final String expected;
        final String targetPackage;
        long deadline;
        long mismatchSince;
        boolean matchedOnce;
        boolean clicked;

        AutoSendRequest(String itemId, String expected, String targetPackage) {
            this.itemId = itemId;
            this.expected = expected;
            this.targetPackage = targetPackage;
            deadline = SystemClock.elapsedRealtime() + AutoSendPolicy.READY_TIMEOUT_MS;
        }
    }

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
        foregroundPackage = AccessibilityPolicy.isWhatsAppPackage(value) ? value : "";
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(Intent intent) {
        finishAutoSend(false, AutoSendPolicy.REASON_DISABLED);
        clearPending();
        if (connected == this) connected = null;
        foregroundPackage = "";
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        finishAutoSend(false, AutoSendPolicy.REASON_DISABLED);
        clearPending();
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

    static boolean isAutoSendOptedIn(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(AUTO_SEND_OPT_IN, false);
    }

    static void setAutoSendOptIn(Context context, boolean optedIn) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(AUTO_SEND_OPT_IN, optedIn).apply();
        if (!optedIn) cancelAutoSend();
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

    static boolean armAutoSend(String itemId, String expected, String targetPackage) {
        XmsAccessibilityService service = connected;
        if (service == null) return false;
        boolean optedIn = isAutoSendOptedIn(service);
        if (!AutoSendPolicy.canArm(true, optedIn, service.screenUnavailable(),
                targetPackage, itemId, expected)) return false;
        service.clearPending();
        service.request = new AutoSendRequest(itemId, expected, targetPackage);
        service.schedulePoll(50L);
        return true;
    }

    static void cancelAutoSend() {
        XmsAccessibilityService service = connected;
        if (service != null) service.clearPending();
    }

    private void clearPending() {
        handler.removeCallbacks(poll);
        pollScheduled = false;
        request = null;
    }

    private void schedulePoll(long delay) {
        if (request == null || pollScheduled) return;
        pollScheduled = true;
        handler.postDelayed(poll, Math.max(0L, delay));
    }

    private void finishAutoSend(boolean sent, String reason) {
        AutoSendRequest done = request;
        if (done == null) return;
        clearPending();
        Intent result = new Intent(AutoSendPolicy.ACTION_RESULT)
                .setPackage(getPackageName())
                .putExtra(AutoSendPolicy.EXTRA_ITEM_ID, done.itemId)
                .putExtra(AutoSendPolicy.EXTRA_SENT, sent)
                .putExtra(AutoSendPolicy.EXTRA_REASON, reason == null ? "" : reason);
        sendBroadcast(result);
        // V1.2.1: tidak lagi menarik aplikasi ke depan; antrean melanjutkan
        // di latar belakang dan halaman utama tidak dipaksa terbuka.
    }

    private void pollAutoSend() {
        pollScheduled = false;
        AutoSendRequest current = request;
        if (current == null) return;
        long now = SystemClock.elapsedRealtime();
        if (!isAutoSendOptedIn(this)) {
            finishAutoSend(false, AutoSendPolicy.REASON_DISABLED);
            return;
        }
        if (screenUnavailable()) {
            finishAutoSend(false, AutoSendPolicy.REASON_LOCKED);
            return;
        }
        if (now >= current.deadline) {
            finishAutoSend(false, AutoSendPolicy.failureReason(current.clicked,
                    current.matchedOnce, current.mismatchSince > 0));
            return;
        }
        if (current.clicked) {
            String actual = composerText(current.targetPackage);
            if (AutoSendPolicy.sentConfirmed(current.expected, actual)) {
                finishAutoSend(true, "");
                return;
            }
            schedulePoll(AutoSendPolicy.PROBE_INTERVAL_MS);
            return;
        }
        if (!current.targetPackage.equals(foregroundPackage)) {
            schedulePoll(AutoSendPolicy.PROBE_INTERVAL_MS);
            return;
        }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || !current.targetPackage.equals(packageOf(root))) {
            schedulePoll(AutoSendPolicy.PROBE_INTERVAL_MS);
            return;
        }
        String actual = composerText(root, current.targetPackage);
        boolean optedIn = isAutoSendOptedIn(this);
        if (AutoSendPolicy.canClick(true, optedIn, true, false, current.targetPackage,
                foregroundPackage, current.expected, actual)) {
            current.mismatchSince = 0;
            current.matchedOnce = true;
            AccessibilityNodeInfo send = sendNode(root, current.targetPackage);
            if (send != null && send.isEnabled() && send.isVisibleToUser()
                    && (send.isClickable() || hasScreenBounds(send))
                    && tapNode(send)) {
                current.clicked = true;
                current.deadline = now + AutoSendPolicy.SENT_TIMEOUT_MS;
            }
        } else if (actual != null && !actual.isEmpty()) {
            if (current.mismatchSince == 0) {
                current.mismatchSince = now;
            } else if (now - current.mismatchSince >= AutoSendPolicy.MISMATCH_GRACE_MS) {
                finishAutoSend(false, AutoSendPolicy.REASON_DRAFT_MISMATCH);
                return;
            }
        } else {
            current.mismatchSince = 0;
        }
        schedulePoll(AutoSendPolicy.PROBE_INTERVAL_MS);
    }

    private String composerText(String packageName) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || !packageName.equals(packageOf(root))) return null;
        return composerText(root, packageName);
    }

    private static String composerText(AccessibilityNodeInfo root, String packageName) {
        if (root == null || packageName == null) return null;
        AccessibilityNodeInfo fallback = null;
        for (String id : AutoSendPolicy.composerViewIds(packageName)) {
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId(id);
            if (nodes == null) continue;
            for (AccessibilityNodeInfo node : nodes) {
                if (node == null || !packageName.equals(packageOf(node))) continue;
                if (node.isVisibleToUser()) return textOf(node);
                if (fallback == null) fallback = node;
            }
        }
        return fallback == null ? null : textOf(fallback);
    }

    private static String textOf(AccessibilityNodeInfo node) {
        CharSequence text = node.getText();
        return text == null ? "" : text.toString();
    }

    private static AccessibilityNodeInfo sendNode(AccessibilityNodeInfo root, String packageName) {
        String id = AutoSendPolicy.viewId(packageName, "send");
        if (id == null) return null;
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId(id);
        if (nodes == null) return null;
        for (AccessibilityNodeInfo node : nodes) {
            if (node == null || !packageName.equals(packageOf(node))) continue;
            if (node.isVisibleToUser()) return node;
        }
        return null;
    }

    /** Tap a send node: ACTION_CLICK first, then a coordinate tap as fallback for devices that reject ACTION_CLICK or mark the node non-clickable. */
    private boolean tapNode(AccessibilityNodeInfo node) {
        if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
        if (!hasScreenBounds(node)) return false;
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        Path path = new Path();
        path.moveTo(bounds.centerX(), bounds.centerY());
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0L, 50L))
                .build();
        return dispatchGesture(gesture, null, null);
    }

    private static boolean hasScreenBounds(AccessibilityNodeInfo node) {
        Rect bounds = new Rect();
        node.getBoundsInScreen(bounds);
        return bounds.width() > 0 && bounds.height() > 0;
    }

    private static String packageOf(AccessibilityNodeInfo node) {
        if (node == null) return null;
        CharSequence packageName = node.getPackageName();
        return packageName == null ? null : packageName.toString();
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
        service.clearPending();
        return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK);
    }
}
