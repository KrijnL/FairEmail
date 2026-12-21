package eu.faircode.email;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import java.util.Locale;

// Tinted rounded label showing which account (and folder) a message row comes from
final class TidePill extends ReplacementSpan {
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final int GMAIL = 0xffee8b7c;
    private static final int[] TINTS = {0xff78cec1, 0xff90b7ff, 0xffb7ca7b, 0xffaaa4ff};

    // Drawn from this copy: an ellipsized TextView passes a mangled buffer
    private final String label;
    private final int tint;
    private final boolean dark;
    private final float density;

    private TidePill(String label, int tint, boolean dark, float density) {
        this.label = label;
        this.tint = tint;
        this.dark = dark;
        this.density = density;
    }

    // shortcut: the label is the account name before '/', so two accounts at one provider look alike; give them account colors
    static CharSequence of(TupleMessageEx message, String folder, boolean dark, float density) {
        String name = message.accountName;
        int slash = name.indexOf('/');
        String provider = (slash > 0 ? name.substring(0, slash) : name).trim();
        int tint = (message.accountColor != null ? message.accountColor
                : provider.toLowerCase(Locale.ROOT).startsWith("gmail") ? GMAIL
                : TINTS[Math.abs(provider.hashCode() % TINTS.length)]);
        if (folder != null)
            provider += " · " + folder.substring(folder.lastIndexOf('/') + 1);
        SpannableStringBuilder ssb = new SpannableStringBuilder(provider);
        ssb.setSpan(new TidePill(provider, tint, dark, density), 0, ssb.length(), 0);
        return ssb;
    }

    private Paint label(Paint paint) {
        Paint p = new Paint(paint);
        p.setTypeface(MEDIUM);
        p.setTextSize(paint.getTextSize() * 0.86f);
        return p;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        if (fm != null)
            paint.getFontMetricsInt(fm); // a line holding only this span has no height otherwise
        return Math.round(label(paint).measureText(label) + 14 * density);
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                     float x, int top, int y, int bottom, @NonNull Paint paint) {
        Paint p = label(paint);
        float width = p.measureText(label) + 14 * density;
        p.setColor(ColorUtils.setAlphaComponent(tint, 40));
        canvas.drawRoundRect(new RectF(x, top + density, x + width, bottom - density), 6 * density, 6 * density, p);
        p.setColor(dark ? tint : ColorUtils.blendARGB(tint, 0xff000000, 0.54f));
        canvas.drawText(label, x + 7 * density, y, p);
    }
}
