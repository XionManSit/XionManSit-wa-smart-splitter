package io.github.wasmartsplitter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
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
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

final class FloatingControls {
    private final Context context;
    private final WindowManager windows;
    private final SharedPreferences preferences;
    private final Runnable toggle, stop, back;
    private LinearLayout panel;
    private WindowManager.LayoutParams layout;
    private ImageButton backButton, playPause;
    private TextView progress;

    FloatingControls(Context base, SharedPreferences preferences, Runnable toggle, Runnable stop,
            Runnable back) {
        WindowManager manager = base.getSystemService(WindowManager.class);
        context = Build.VERSION.SDK_INT >= 30
                ? base.createDisplayContext(manager.getDefaultDisplay())
                        .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
                : base;
        windows = context.getSystemService(WindowManager.class);
        this.preferences = preferences;
        this.toggle = toggle;
        this.stop = stop;
        this.back = back;
    }

    boolean update(boolean paused, int confirmed, int total, boolean showBack) {
        if (panel == null && !attach()) return false;
        backButton.setVisibility(showBack ? View.VISIBLE : View.GONE);
        playPause.setImageResource(paused ? R.drawable.ic_play : R.drawable.ic_pause);
        playPause.setContentDescription(context.getString(paused ? R.string.resume : R.string.pause_queue));
        progress.setText(context.getString(R.string.floating_progress, confirmed, total));
        progress.setContentDescription(context.getString(R.string.confirmed_description, confirmed, total));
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
    }

    @SuppressLint("RtlHardcoded")
    private boolean attach() {
        LinearLayout view = new LinearLayout(context) {
            @Override public boolean onFilterTouchEventForSecurity(MotionEvent event) {
                return super.onFilterTouchEventForSecurity(event)
                        && (Build.VERSION.SDK_INT < 29 || (event.getFlags()
                        & MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED) == 0);
            }
        };
        view.setFilterTouchesWhenObscured(true);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(dp(3), dp(2), dp(3), dp(2));
        GradientDrawable background = shape(0xff171511, 14);
        background.setStroke(dp(1), 0xffc19349);
        view.setBackground(background);
        backButton = addButton(view, R.drawable.ic_back, R.string.floating_back);
        backButton.setOnClickListener(v -> back.run());
        playPause = addButton(view, R.drawable.ic_play, R.string.resume);
        playPause.setOnClickListener(v -> toggle.run());

        ImageButton move = addButton(view, R.drawable.ic_move, R.string.floating_move);
        move.setOnClickListener(v -> {
            if (layout == null) return;
            moveTo(layout.x == 0 ? maxX() : 0, layout.y);
            persistPosition();
        });
        attachDrag(move);
        progress = new TextView(context);
        progress.setGravity(Gravity.CENTER);
        progress.setTextColor(DeveloperWelcome.GOLD);
        progress.setTextSize(12);
        progress.setSingleLine(true);
        progress.setPadding(dp(4), 0, dp(4), 0);
        progress.setMinWidth(dp(44));
        view.addView(progress, new LinearLayout.LayoutParams(-2, -2));
        ImageButton close = addButton(view, R.drawable.ic_close, R.string.stop);
        close.setOnClickListener(v -> stop.run());

        layout = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        layout.gravity = Gravity.TOP | Gravity.LEFT;
        layout.setTitle(context.getString(R.string.floating_panel));
        layout.x = FloatingPolicy.clamp(preferences.getInt("floatingX", dp(8)), maxX());
        layout.y = FloatingPolicy.clamp(preferences.getInt("floatingY", dp(8)), maxY());
        try {
            windows.addView(view, layout);
            panel = view;
            return true;
        } catch (WindowManager.BadTokenException | SecurityException | WindowManager.InvalidDisplayException error) {
            layout = null;
            return false;
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void attachDrag(ImageButton move) {
        move.setOnTouchListener(new View.OnTouchListener() {
            float startX, startY;
            int x, y;
            boolean dragging;
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (layout == null) return false;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = event.getRawX();
                        startY = event.getRawY();
                        x = layout.x;
                        y = layout.y;
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        int dx = Math.round(event.getRawX() - startX);
                        int dy = Math.round(event.getRawY() - startY);
                        dragging |= Math.abs(dx) + Math.abs(dy) >= dp(6);
                        if (dragging) moveTo(x + dx, y + dy);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragging) persistPosition();
                        else v.performClick();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        if (dragging) persistPosition();
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private void moveTo(int x, int y) {
        if (panel == null || layout == null) return;
        layout.x = FloatingPolicy.clamp(x, maxX());
        layout.y = FloatingPolicy.clamp(y, maxY());
        try {
            windows.updateViewLayout(panel, layout);
        } catch (IllegalArgumentException | SecurityException error) {
            hide();
        }
    }

    private void persistPosition() {
        if (layout != null) preferences.edit().putInt("floatingX", layout.x).putInt("floatingY", layout.y).apply();
    }

    private int maxX() {
        int width;
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowMetrics metrics = windows.getCurrentWindowMetrics();
            android.graphics.Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            width = metrics.getBounds().width() - insets.left - insets.right;
        } else {
            Point size = new Point();
            windows.getDefaultDisplay().getSize(size);
            width = size.x;
        }
        return width - Math.max(panel == null ? 0 : panel.getWidth(), dp(266));
    }

    // Keep the panel in the top rail so it stays away from the conversation composer.
    private int maxY() { return dp(72); }

    private ImageButton addButton(LinearLayout root, int icon, int description) {
        ImageButton button = new ImageButton(context);
        button.setImageResource(icon);
        button.setImageTintList(ColorStateList.valueOf(DeveloperWelcome.GOLD));
        button.setContentDescription(context.getString(description));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33f0cd78), null, shape(Color.WHITE, 12)));
        root.addView(button, new LinearLayout.LayoutParams(dp(48), dp(48)));
        return button;
    }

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
