package io.github.wasmartsplitter;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

final class DeveloperWelcome {
    static final int GOLD = 0xfff0cd78;
    private static final long DURATION_MS = 5_000;
    private final Activity activity;
    private final Dialog dialog;
    private final ScrollView card;
    private CountDownTimer timer;
    private boolean closing;

    DeveloperWelcome(Activity activity, Runnable afterDismiss) {
        this.activity = activity;
        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(false);

        card = new ScrollView(activity);
        card.setFillViewport(true);
        card.setBackground(panel(new int[] {0xff24201a, 0xff111111}, 24, 0xffb88c45));
        FrameLayout frame = new FrameLayout(activity);
        card.addView(frame);
        LinearLayout content = new LinearLayout(activity);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(22), dp(24), dp(20));
        frame.addView(content, new FrameLayout.LayoutParams(-1, -2));

        ImageView crown = new ImageView(activity);
        crown.setImageResource(R.drawable.ic_developer_crown);
        crown.setImportantForAccessibility(ImageView.IMPORTANT_FOR_ACCESSIBILITY_NO);
        content.addView(crown, new LinearLayout.LayoutParams(dp(60), dp(60)));
        TextView developer = title(0, 30, GOLD, true);
        developer.setText(OfficialIdentity.DEVELOPER);
        add(content, developer, 10);
        add(content, title(R.string.welcome_title, 16, 0xfff4eee3, false), 6);
        add(content, title(R.string.developer_edition, 13, 0xffe5bb6e, true), 5);
        TextView seconds = title(0, 13, 0xffddd3c4, false);
        add(content, seconds, 15);
        ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax((int) DURATION_MS);
        bar.setProgress((int) DURATION_MS);
        bar.setProgressTintList(ColorStateList.valueOf(GOLD));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff5c4932));
        bar.setImportantForAccessibility(ProgressBar.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams barSize = new LinearLayout.LayoutParams(-1, dp(8));
        barSize.topMargin = dp(6);
        content.addView(bar, barSize);

        Button done = new Button(activity);
        done.setText(R.string.welcome_close);
        done.setTextColor(0xff211708);
        done.setAllCaps(false);
        done.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        done.setMinHeight(dp(48));
        done.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33000000),
                panel(new int[] {0xfff7db9a, 0xffdbab57}, 13, 0), null));
        done.setOnClickListener(v -> close());
        add(content, done, 14);

        ImageButton dismiss = new ImageButton(activity);
        dismiss.setImageResource(R.drawable.ic_close);
        dismiss.setContentDescription(activity.getString(R.string.welcome_close));
        dismiss.setBackground(new RippleDrawable(ColorStateList.valueOf(0x30f0cd78), null,
                panel(new int[] {Color.WHITE, Color.WHITE}, 24, 0)));
        FrameLayout.LayoutParams dismissSize = new FrameLayout.LayoutParams(dp(48), dp(48),
                Gravity.TOP | Gravity.END);
        dismissSize.topMargin = dp(5);
        dismissSize.setMarginEnd(dp(5));
        frame.addView(dismiss, dismissSize);
        dismiss.setOnClickListener(v -> close());

        dialog.setContentView(card);
        dialog.setOnDismissListener(d -> {
            if (timer != null) timer.cancel();
            card.animate().cancel();
            afterDismiss.run();
        });
        timer = new CountDownTimer(DURATION_MS, 50) {
            private long lastSecond;

            @Override public void onTick(long remaining) {
                bar.setProgress((int) remaining);
                long second = (remaining + 999) / 1_000;
                if (second != lastSecond) {
                    seconds.setText(activity.getString(R.string.welcome_countdown, second));
                    lastSecond = second;
                }
            }

            @Override public void onFinish() {
                bar.setProgress(0);
                close();
            }
        };
    }

    void show() {
        Window window = dialog.getWindow();
        if (window == null) return;
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(0.68f);
        window.setWindowAnimations(0);
        card.setAlpha(0f);
        card.setTranslationY(dp(10));
        dialog.show();
        int available = activity.getResources().getDisplayMetrics().widthPixels - dp(36);
        window.setLayout(Math.min(dp(380), available), -2);
        card.animate().alpha(1f).translationY(0f).setDuration(210).start();
        timer.start();
    }

    void dismissImmediately() {
        dialog.dismiss();
    }

    boolean isShowing() { return dialog.isShowing(); }

    private void close() {
        if (closing || !dialog.isShowing()) return;
        closing = true;
        timer.cancel();
        card.animate().alpha(0f).translationY(dp(8)).setDuration(160)
                .withEndAction(dialog::dismiss).start();
    }

    private TextView title(int resource, int sp, int color, boolean bold) {
        TextView text = new TextView(activity);
        if (resource != 0) text.setText(resource);
        text.setGravity(Gravity.CENTER);
        text.setTextSize(sp);
        text.setTextColor(color);
        if (bold) text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return text;
    }

    private void add(LinearLayout content, android.view.View view, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(gap);
        content.addView(view, params);
    }

    private GradientDrawable panel(int[] colors, int radius, int stroke) {
        GradientDrawable panel = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        panel.setCornerRadius(dp(radius));
        if (stroke != 0) panel.setStroke(dp(1), stroke);
        return panel;
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
