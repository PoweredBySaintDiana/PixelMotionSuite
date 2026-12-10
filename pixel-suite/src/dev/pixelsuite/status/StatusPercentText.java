package dev.pixelsuite.status;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.text.Layout;
import android.util.TypedValue;
import android.widget.TextView;

/** Uses the installed system family, sizing the visible digits rather than the em box. */
final class StatusPercentText {
    private static final String SAMPLE = "0123456789%";
    private static final Typeface FONT = Typeface.create("google-sans", Typeface.NORMAL);

    static TextView create(Context context) { return new PercentView(context); }

    static void apply(TextView text) {
        if (text.getTypeface() != FONT) text.setTypeface(FONT);
        // Keep digits slightly below the Q signal silhouette's height: a whole
        // percentage reads heavier than a single icon at identical cap height.
        int target = Math.max(1, Math.round(StatusIconSizing.pixels(text) * (20f / 24f) * 0.81f));
        Rect bounds = new Rect();
        text.getPaint().getTextBounds(SAMPLE, 0, SAMPLE.length(), bounds);
        if (bounds.height() > 0 && bounds.height() != target)
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, text.getTextSize() * target / bounds.height());
    }

    private static final class PercentView extends TextView {
        private final Rect glyph = new Rect();
        PercentView(Context context) { super(context); }

        @Override protected void onDraw(Canvas canvas) {
            Layout layout = getLayout();
            if (layout == null || layout.getLineCount() == 0) return;
            String value = getText().toString();
            getPaint().getTextBounds(value, 0, value.length(), glyph);
            getPaint().setColor(getCurrentTextColor());
            // UnifiedBattery constrains its row to the icon height, which is
            // smaller than a full font line at this cap height. Center the real
            // glyphs rather than TextView's taller ascent/descent line box.
            // Draw the platform Layout to retain its shaping and bidi behavior.
            int save = canvas.save();
            canvas.translate(getCompoundPaddingLeft(),
                    (getHeight() - glyph.height()) * 0.5f - glyph.top - layout.getLineBaseline(0));
            layout.draw(canvas);
            canvas.restoreToCount(save);
        }
    }
}
