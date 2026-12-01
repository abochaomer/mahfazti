package com.omerosman.mahfazti;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/** UI + formatting helpers. */
public final class U {
    public static Typeface REG, MED, BOLD;
    public static boolean dark;
    public static int accent, accentDeep, bg, surface, field, text, sub, line, income, expense, warn;

    public static final int[] ACCENTS = {
            0xFF0F9D74, 0xFF2563EB, 0xFF7C3AED, 0xFFE11D48, 0xFFEA7A12, 0xFF0891B2, 0xFF475569
    };
    public static final String[] ACCENT_KEYS = {"Emerald", "Ocean", "Violet", "Rose", "Amber", "Teal", "Graphite"};

    private static float density = 3f;

    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    public static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static void init(Context c) {
        density = c.getResources().getDisplayMetrics().density;
        if (REG == null) {
            try {
                REG = Typeface.createFromAsset(c.getAssets(), "fonts/Tajawal-Regular.ttf");
                MED = Typeface.createFromAsset(c.getAssets(), "fonts/Tajawal-Medium.ttf");
                BOLD = Typeface.createFromAsset(c.getAssets(), "fonts/Tajawal-Bold.ttf");
            } catch (Exception e) {
                REG = Typeface.DEFAULT;
                MED = Typeface.DEFAULT;
                BOLD = Typeface.DEFAULT_BOLD;
            }
        }
    }

    public static void palette(Context c) {
        int t = Prefs.theme(c);
        if (t == 0) {
            int night = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            dark = night == Configuration.UI_MODE_NIGHT_YES;
        } else {
            dark = t == 2;
        }
        int ai = Prefs.accent(c);
        if (ai < 0 || ai >= ACCENTS.length) ai = 0;
        accent = ACCENTS[ai];
        if (dark) {
            accent = mix(accent, 0xFFFFFFFF, ai == 6 ? 0.35f : 0.12f);
            bg = 0xFF0B1220; surface = 0xFF141C2B; field = 0xFF1C2638; text = 0xFFF1F5F9;
            sub = 0xFF94A3B8; line = 0xFF233044; income = 0xFF34D399; expense = 0xFFFB7185; warn = 0xFFFBBF24;
        } else {
            bg = 0xFFF3F5F9; surface = 0xFFFFFFFF; field = 0xFFF1F4F8; text = 0xFF0F172A;
            sub = 0xFF64748B; line = 0xFFE6EAF0; income = 0xFF059669; expense = 0xFFE11D48; warn = 0xFFD97706;
        }
        accentDeep = mix(accent, 0xFF000000, 0.35f);
    }

    // ---------- colours ----------
    public static int mix(int a, int b, float t) {
        int r = (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t);
        int g = (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t);
        int bl = (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t);
        return Color.argb(Color.alpha(a), r, g, bl);
    }

    public static int alpha(int color, float a) {
        return (color & 0x00FFFFFF) | (((int) (255 * a)) << 24);
    }

    public static int dp(float v) {
        return Math.round(v * density);
    }

    // ---------- drawables ----------
    public static GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(r));
        return g;
    }

    public static GradientDrawable stroke(int fill, int strokeColor, float sw, float r) {
        GradientDrawable g = round(fill, r);
        g.setStroke(dp(sw), strokeColor);
        return g;
    }

    public static GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    public static GradientDrawable strokeOval(int color) {
        GradientDrawable g = oval(0x00000000);
        g.setStroke(dp(2), color);
        return g;
    }

    public static Drawable press(Drawable content, float r) {
        return new RippleDrawable(ColorStateList.valueOf(alpha(text, 0.10f)), content, round(0xFFFFFFFF, r));
    }

    public static Drawable pressOval(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(alpha(text, 0.12f)), content, oval(0xFFFFFFFF));
    }

    // ---------- views ----------
    public static TextView tv(Context c, CharSequence s, float sp, int color, int weight) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(weight >= 2 ? BOLD : weight == 1 ? MED : REG);
        return t;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lp(int w, int h, int topDp, int bottomDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = dp(topDp);
        p.bottomMargin = dp(bottomDp);
        return p;
    }

    public static LinearLayout.LayoutParams weight(float w) {
        return new LinearLayout.LayoutParams(0, WRAP, w);
    }

    public static View gap(Context c, int dpW, int dpH) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(dpW), dp(dpH)));
        return v;
    }

    public static View flex(Context c) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        return v;
    }

    public static ImageView icon(Context c, int type, int color, int sizeDp) {
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(new Icon(type, color));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return iv;
    }

    /** Circular icon button. */
    public static ImageView circleBtn(Context c, int type, int fill, int color, int sizeDp, View.OnClickListener l) {
        ImageView iv = new ImageView(c);
        iv.setImageDrawable(new Icon(type, color));
        int p = dp(sizeDp * 0.27f);
        iv.setPadding(p, p, p, p);
        iv.setBackground(pressOval(oval(fill)));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        iv.setOnClickListener(l);
        return iv;
    }

    public static TextView emojiCircle(Context c, String emoji, int color, int sizeDp) {
        TextView t = new TextView(c);
        t.setText(emoji);
        t.setTextSize(sizeDp * 0.42f);
        t.setGravity(Gravity.CENTER);
        t.setBackground(oval(alpha(color, dark ? 0.22f : 0.14f)));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        t.setIncludeFontPadding(false);
        return t;
    }

    public static View divider(Context c, int startInsetDp) {
        View v = new View(c);
        v.setBackgroundColor(line);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, Math.max(1, dp(0.8f)));
        p.setMarginStart(dp(startInsetDp));
        v.setLayoutParams(p);
        return v;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = col(c);
        l.setBackground(round(surface, 22));
        if (!dark) l.setElevation(dp(0.6f));
        return l;
    }

    // ---------- formatting ----------
    public static Locale fmtLocale(Context c) {
        String lang = Prefs.effectiveLang(c);
        String nu = Prefs.digits(c) == 1 ? "arab" : "latn";
        return Locale.forLanguageTag(lang + "-u-nu-" + nu);
    }

    public static String num(Context c, long minor) {
        NumberFormat nf = NumberFormat.getNumberInstance(fmtLocale(c));
        boolean dec = Prefs.decimals(c);
        nf.setMinimumFractionDigits(dec ? 2 : 0);
        nf.setMaximumFractionDigits(dec ? 2 : 0);
        nf.setGroupingUsed(true);
        nf.setRoundingMode(RoundingMode.HALF_UP);
        return nf.format(BigDecimal.valueOf(minor, 2));
    }

    public static String plain(Context c, long n) {
        NumberFormat nf = NumberFormat.getIntegerInstance(fmtLocale(c));
        nf.setGroupingUsed(false);
        return nf.format(n);
    }

    public static String pct(Context c, float p) {
        NumberFormat nf = NumberFormat.getPercentInstance(fmtLocale(c));
        nf.setMaximumFractionDigits(p < 0.1f && p > 0 ? 1 : 0);
        return nf.format(p);
    }

    public static String money(Context c, long minor) {
        return "‎" + num(c, Math.abs(minor)) + " " + Prefs.currencySymbol(c);
    }

    public static String moneySigned(Context c, long minor) {
        String s = minor < 0 ? "−" : "";
        return "‎" + s + num(c, Math.abs(minor)) + " " + Prefs.currencySymbol(c);
    }

    public static String moneyTxn(Context c, long minor, int type) {
        return "‎" + (type == 0 ? "+" : "−") + num(c, Math.abs(minor)) + " " + Prefs.currencySymbol(c);
    }

    public static String normalizeDigits(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '٠' && ch <= '٩') ch = (char) ('0' + (ch - '٠'));
            else if (ch >= '۰' && ch <= '۹') ch = (char) ('0' + (ch - '۰'));
            else if (ch == '٫' || ch == ',') ch = '.';
            else if (ch == '٬' || ch == ' ') continue;
            b.append(ch);
        }
        return b.toString();
    }

    /** returns minor units, 0 if empty, -1 if invalid */
    public static long parseAmount(String s) {
        s = normalizeDigits(s == null ? "" : s.trim());
        if (s.isEmpty()) return 0;
        try {
            BigDecimal bd = new BigDecimal(s).setScale(2, RoundingMode.HALF_UP);
            long v = bd.movePointRight(2).longValueExact();
            if (v < 0 || v > 99999999999900L) return -1;
            return v;
        } catch (Exception e) {
            return -1;
        }
    }

    public static String editable(long minor) {
        if (minor <= 0) return "";
        return BigDecimal.valueOf(minor, 2).stripTrailingZeros().toPlainString();
    }

    // ---------- vector-ish icons ----------
    public static class Icon extends Drawable {
        public static final int HOME = 1, STATS = 2, SETTINGS = 3, PLUS = 4, EYE = 5, EYE_OFF = 6,
                CHEV_START = 7, CHEV_END = 8, BACK = 9, UP = 10, DOWN = 11, CHECK = 12, CAL = 13,
                TRASH = 14, EDIT = 15, LOCK = 16, BACKSPACE = 17, WALLET = 18, TAG = 19;
        private final int type;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final boolean mirror;

        public Icon(int type, int color) {
            this.type = type;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(color);
            mirror = type == CHEV_START || type == CHEV_END || type == BACK || type == BACKSPACE;
        }

        public void setColor(int c) {
            p.setColor(c);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float s = Math.min(b.width(), b.height()) / 24f;
            c.save();
            c.translate(b.left + (b.width() - 24 * s) / 2f, b.top + (b.height() - 24 * s) / 2f);
            c.scale(s, s);
            if (mirror && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) c.scale(-1, 1, 12, 12);
            p.setStrokeWidth(1.9f);
            Path q = path;
            q.reset();
            switch (type) {
                case HOME:
                    q.moveTo(3, 10.5f); q.lineTo(12, 3.2f); q.lineTo(21, 10.5f);
                    q.moveTo(5.5f, 9); q.lineTo(5.5f, 20); q.lineTo(18.5f, 20); q.lineTo(18.5f, 9);
                    q.moveTo(10, 20); q.lineTo(10, 14.5f); q.lineTo(14, 14.5f); q.lineTo(14, 20);
                    break;
                case STATS:
                    q.moveTo(4, 20); q.lineTo(20, 20);
                    q.moveTo(7, 16.5f); q.lineTo(7, 11);
                    q.moveTo(12, 16.5f); q.lineTo(12, 5.5f);
                    q.moveTo(17, 16.5f); q.lineTo(17, 13);
                    break;
                case SETTINGS:
                    q.addCircle(12, 12, 3, Path.Direction.CW);
                    q.addCircle(12, 12, 6.6f, Path.Direction.CW);
                    for (int i = 0; i < 8; i++) {
                        double a = Math.PI / 4 * i;
                        q.moveTo((float) (12 + Math.cos(a) * 6.6), (float) (12 + Math.sin(a) * 6.6));
                        q.lineTo((float) (12 + Math.cos(a) * 9.4), (float) (12 + Math.sin(a) * 9.4));
                    }
                    break;
                case PLUS:
                    q.moveTo(12, 5); q.lineTo(12, 19); q.moveTo(5, 12); q.lineTo(19, 12);
                    break;
                case EYE:
                case EYE_OFF:
                    q.moveTo(2.5f, 12); q.quadTo(12, 2.5f, 21.5f, 12); q.quadTo(12, 21.5f, 2.5f, 12);
                    q.addCircle(12, 12, 3, Path.Direction.CW);
                    if (type == EYE_OFF) { q.moveTo(4, 4); q.lineTo(20, 20); }
                    break;
                case CHEV_START:
                    q.moveTo(14.5f, 5.5f); q.lineTo(8, 12); q.lineTo(14.5f, 18.5f);
                    break;
                case CHEV_END:
                    q.moveTo(9.5f, 5.5f); q.lineTo(16, 12); q.lineTo(9.5f, 18.5f);
                    break;
                case BACK:
                    q.moveTo(19, 12); q.lineTo(5, 12); q.moveTo(11, 6); q.lineTo(5, 12); q.lineTo(11, 18);
                    break;
                case UP:
                    q.moveTo(12, 19); q.lineTo(12, 5); q.moveTo(6, 11); q.lineTo(12, 5); q.lineTo(18, 11);
                    break;
                case DOWN:
                    q.moveTo(12, 5); q.lineTo(12, 19); q.moveTo(6, 13); q.lineTo(12, 19); q.lineTo(18, 13);
                    break;
                case CHECK:
                    q.moveTo(5, 12.5f); q.lineTo(10, 17.5f); q.lineTo(19, 7);
                    break;
                case CAL:
                    q.addRoundRect(new RectF(4, 5.5f, 20, 20), 2.5f, 2.5f, Path.Direction.CW);
                    q.moveTo(4, 10); q.lineTo(20, 10);
                    q.moveTo(8, 3.5f); q.lineTo(8, 7); q.moveTo(16, 3.5f); q.lineTo(16, 7);
                    break;
                case TRASH:
                    q.moveTo(4, 7); q.lineTo(20, 7);
                    q.moveTo(9, 7); q.lineTo(9, 4.5f); q.lineTo(15, 4.5f); q.lineTo(15, 7);
                    q.moveTo(6.5f, 7); q.lineTo(7.5f, 20); q.lineTo(16.5f, 20); q.lineTo(17.5f, 7);
                    break;
                case EDIT:
                    q.moveTo(4, 20); q.lineTo(8.5f, 19); q.lineTo(19, 8.5f); q.lineTo(15.5f, 5); q.lineTo(5, 15.5f); q.close();
                    break;
                case LOCK:
                    q.addRoundRect(new RectF(5, 11, 19, 20.5f), 2.5f, 2.5f, Path.Direction.CW);
                    q.moveTo(8, 11); q.lineTo(8, 8); q.arcTo(new RectF(8, 4, 16, 12), 180, 180); q.lineTo(16, 11);
                    break;
                case BACKSPACE:
                    q.moveTo(9, 5.5f); q.lineTo(20.5f, 5.5f); q.lineTo(20.5f, 18.5f); q.lineTo(9, 18.5f); q.lineTo(3, 12); q.close();
                    q.moveTo(11.5f, 9.5f); q.lineTo(16.5f, 14.5f); q.moveTo(16.5f, 9.5f); q.lineTo(11.5f, 14.5f);
                    break;
                case WALLET:
                    q.addRoundRect(new RectF(3, 6, 21, 20), 3, 3, Path.Direction.CW);
                    q.moveTo(16, 13); q.lineTo(17, 13);
                    q.moveTo(5, 6); q.lineTo(15, 3.5f); q.lineTo(16.5f, 6);
                    break;
                case TAG:
                    q.moveTo(3.5f, 12.5f); q.lineTo(3.5f, 4); q.lineTo(12, 4); q.lineTo(20.5f, 12.5f); q.lineTo(12.5f, 20.5f); q.close();
                    q.addCircle(8, 8.5f, 1.2f, Path.Direction.CW);
                    break;
            }
            c.drawPath(q, p);
            c.restore();
        }

        @Override public void setAlpha(int a) { p.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public boolean isAutoMirrored() { return mirror; }
    }

    /** Gradient balance-card background with soft decorative circles. */
    public static class CardBg extends Drawable {
        private final int c1, c2;
        private final float r;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();

        public CardBg(int c1, int c2, float radiusDp) {
            this.c1 = c1;
            this.c2 = c2;
            this.r = dp(radiusDp);
            cp.setColor(Color.WHITE);
        }

        @Override
        public void draw(Canvas c) {
            RectF rf = new RectF(getBounds());
            p.setShader(new LinearGradient(rf.left, rf.top, rf.right, rf.bottom, c1, c2, Shader.TileMode.CLAMP));
            clip.reset();
            clip.addRoundRect(rf, r, r, Path.Direction.CW);
            c.save();
            c.clipPath(clip);
            c.drawRect(rf, p);
            float w = rf.width(), h = rf.height();
            cp.setAlpha(22);
            c.drawCircle(rf.left + w * 0.08f, rf.top - h * 0.05f, h * 0.62f, cp);
            cp.setAlpha(14);
            c.drawCircle(rf.right - w * 0.05f, rf.bottom + h * 0.15f, h * 0.55f, cp);
            c.restore();
        }

        @Override
        public void getOutline(Outline o) {
            o.setRoundRect(getBounds(), r);
        }

        @Override public void setAlpha(int a) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
