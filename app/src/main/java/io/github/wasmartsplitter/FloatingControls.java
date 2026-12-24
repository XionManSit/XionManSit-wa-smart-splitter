package io.github.wasmartsplitter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;

/**
 * V1.2.3 Smart Bubble 360° Mini: bubble 48 dp — ring progres emas 360°,
 * ikon Play/Pause di tengah, hitungan progres, dan X kecil di kanan atas.
 * Tanpa tombol Move: seluruh bubble digeser bebas di area layar yang
 * terpakai; posisi terakhir disimpan; ketukan singkat (tanpa geser) =
 * Play/Pause; X menghentikan antrean dengan aman. Hilang otomatis saat
 * antrean selesai ({@code renderFloating} memanggil {@link #hide()}).
 */
final class FloatingControls {
    private final Context context;
    private final WindowManager windows;
    private final SharedPreferences preferences;
    private final Runnable toggle, stop;
    private FrameLayout panel;
    private WindowManager.LayoutParams layout;
    private BubbleView bubble;
    private float downX, downY;
    private int startX, startY;
    private boolean dragging;

    FloatingControls(Context base, SharedPreferences preferences, Runnable toggle, Runnable stop) {
        WindowManager manager = base.getSystemService(WindowManager.class);
        context = Build.VERSION.SDK_INT >= 30
                ? base.createDisplayContext(manager.getDefaultDisplay())
                        .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
                : base;
        windows = context.getSystemService(WindowManager.class);
        this.preferences = preferences;
        this.toggle = toggle;
        this.stop = stop;
    }

    boolean update(boolean paused, int processed, int total) {
        if (panel == null && !attach()) return false;
        bubble.setState(paused, processed, total);
        bubble.setContentDescription(context.getString(R.string.processed_description, processed, total));
        return true;
    }

    void hide() {
        if (panel == null) return;
        try {
            windows.removeViewImmediate(panel);
        } catch (IllegalArgumentException ignored) {
            // Android may already have detached the view when permission was revoked.
        }
        panel = null;
        layout = null;
        bubble = null;
    }

    @SuppressLint({"RtlHardcoded", "ClickableViewAccessibility"})
    private boolean attach() {
        FrameLayout view = new FrameLayout(context) {
            @Override public boolean onFilterTouchEventForSecurity(MotionEvent event) {
                return super.onFilterTouchEventForSecurity(event)
                        && (Build.VERSION.SDK_INT < 29 || (event.getFlags()
                        & MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED) == 0);
            }
        };
        view.setFilterTouchesWhenObscured(true);
        int size = dp(48);
        bubble = new BubbleView(context);
        view.addView(bubble, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));

        // X kecil di kanan atas; target sentuh 28 dp dengan riple.
        ImageButton close = new ImageButton(context);
        close.setImageResource(R.drawable.ic_close);
        close.setImageTintList(ColorStateList.valueOf(DeveloperWelcome.GOLD));
        close.setContentDescription(context.getString(R.string.stop));
        close.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33f0cd78), null,
                shape(0x66171613, 24)));
        close.setOnClickListener(v -> stop.run());
        view.addView(close, new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.TOP | Gravity.END));

        // Seluruh bubble dapat digeser (tanpa tombol Move). Geser >= 6 dp
        // dianggap drag dan memindahkan jendela; ketukan tanpa geser
        // menjalankan Play/Pause. Posisi disimpan saat sentuhan dilepas.
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (layout == null) return false;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = layout.x;
                        startY = layout.y;
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = Math.round(event.getRawX() - downX);
                        int dy = Math.round(event.getRawY() - downY);
                        dragging |= Math.abs(dx) + Math.abs(dy) >= dp(6);
                        if (dragging) moveTo(startX + dx, startY + dy);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragging) persistPosition();
                        else toggle.run();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        if (dragging) persistPosition();
                        return true;
                    default:
                        return false;
                }
            }
        });

        layout = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        layout.gravity = Gravity.TOP | Gravity.LEFT;
        layout.setTitle(context.getString(R.string.floating_panel));
        layout.x = BubbleMath.clamp(preferences.getInt("floatingX", dp(8)), maxX());
        layout.y = BubbleMath.clamp(preferences.getInt("floatingY", dp(8)), maxY());
        try {
            windows.addView(view, layout);
            panel = view;
            return true;
        } catch (WindowManager.BadTokenException | SecurityException | WindowManager.InvalidDisplayException error) {
            layout = null;
            return false;
        }
    }

    private void moveTo(int x, int y) {
        if (panel == null || layout == null) return;
        layout.x = BubbleMath.clamp(x, maxX());
        layout.y = BubbleMath.clamp(y, maxY());
        try {
            windows.updateViewLayout(panel, layout);
        } catch (IllegalArgumentException | SecurityException error) {
            hide();
        }
    }

    private void persistPosition() {
        if (layout != null) preferences.edit().putInt("floatingX", layout.x).putInt("floatingY", layout.y).apply();
    }

    private int usableWidth() {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowMetrics metrics = windows.getCurrentWindowMetrics();
            android.graphics.Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return metrics.getBounds().width() - insets.left - insets.right;
        }
        Point size = new Point();
        windows.getDefaultDisplay().getSize(size);
        return size.x;
    }

    private int usableHeight() {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowMetrics metrics = windows.getCurrentWindowMetrics();
            android.graphics.Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return metrics.getBounds().height() - insets.top - insets.bottom;
        }
        Point size = new Point();
        windows.getDefaultDisplay().getSize(size);
        return size.y;
    }

    private int maxX() { return Math.max(0, usableWidth() - dp(48)); }

    private int maxY() { return Math.max(0, usableHeight() - dp(48)); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}