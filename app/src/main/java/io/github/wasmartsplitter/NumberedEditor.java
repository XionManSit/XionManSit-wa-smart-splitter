package io.github.wasmartsplitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;
import android.util.TypedValue;
import android.widget.EditText;
import java.util.Arrays;

final class NumberedEditor extends EditText {
    private final Paint number = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] offsets = {0};

    NumberedEditor(Context context) {
        super(context);
        number.setColor(0xff9ea8a2);
        number.setTextAlign(Paint.Align.RIGHT);
        number.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                getResources().getDisplayMetrics()));
    }

    @Override
    protected void onTextChanged(CharSequence text, int start, int before, int after) {
        super.onTextChanged(text, start, before, after);
        offsets = LineNumbers.lineStarts(text == null ? "" : text.toString());
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Layout text = getLayout();
        if (text == null || offsets == null) return;
        int y = getScrollY();
        int top = getTotalPaddingTop();
        int first = text.getLineForVertical(y);
        int last = text.getLineForVertical(Math.max(0, y + getHeight() - top - getPaddingBottom()));
        int gutter = getPaddingLeft();
        int saved = canvas.save();
        canvas.clipRect(getScrollX(), y + top, getScrollX() + gutter, y + getHeight() - getPaddingBottom());
        for (int line = first; line <= last; line++) {
            int logical = Arrays.binarySearch(offsets, text.getLineStart(line));
            if (logical >= 0) {
                canvas.drawText(Integer.toString(logical + 1), getScrollX() + gutter - 8,
                        top + text.getLineBaseline(line), number);
            }
        }
        canvas.restoreToCount(saved);
    }
}
