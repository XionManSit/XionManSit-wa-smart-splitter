package io.github.wasmartsplitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * V1.2.3 Smart Bubble 360° Mini: lingkaran visual 48 dp dengan ring progres
 * emas 360°, ikon Play/Pause di tengah, dan hitungan progres di bawahnya.
 * Ikon hanya digambar — bukan bagian dari teks yang tersalin/dikirim.
 */
final class BubbleView extends View {
    private static final int BG = 0xff172720;
    private static final int TRACK = 0x40e0b06b;
    private static final int GOLD = 0xffe0b06b;
    private static final int INK = 0xffecf5ee;
    private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint count = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private float fraction;
    private boolean paused = true;
    private String countText = "0/0";

    BubbleView(Context context) {
        super(context);
        circle.setColor(BG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(dp(3));
        ring.setStrokeCap(Paint.Cap.ROUND);
        icon.setColor(INK);
        count.setColor(INK);
        count.setTextAlign(Paint.Align.CENTER);
        count.setTextSize(dp(8));
    }

    void setState(boolean paused, int processed, int total) {
        this.paused = paused;
        this.fraction = BubbleMath.fraction(processed, total);
        this.countText = processed + "/" + total;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy);
        canvas.drawCircle(cx, cy, radius, circle);
        float stroke = ring.getStrokeWidth() / 2f;
        float inner = radius - stroke;
        box.set(cx - inner, cy - inner, cx + inner, cy + inner);
        ring.setColor(TRACK);
        canvas.drawArc(box, 0f, 360f, false, ring);
        ring.setColor(GOLD);
        canvas.drawArc(box, -90f, 360f * fraction, false, ring);
        float glyphY = cy - dp(4);
        if (paused) {
            float x = cx - dp(4);
            float half = dp(6);
            float tip = dp(7);
            android.graphics.Path play = new android.graphics.Path();
            play.moveTo(x - half, glyphY - half);
            play.lineTo(x - half, glyphY + half);
            play.lineTo(x + tip, glyphY);
            play.close();
            canvas.drawPath(play, icon);
        } else {
            canvas.drawRect(cx - dp(6), glyphY - dp(6), cx - dp(2), glyphY + dp(6), icon);
            canvas.drawRect(cx + dp(2), glyphY - dp(6), cx + dp(6), glyphY + dp(6), icon);
        }
        canvas.drawText(countText, cx, cy + dp(13), count);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}