package com.omerosman.mahfazti;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Lightweight hand-drawn charts. */
public final class Charts {

    static abstract class Anim extends View {
        float prog = 1f;

        Anim(Context c) {
            super(c);
        }

        void animateIn() {
            ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
            a.setDuration(750);
            a.setInterpolator(new DecelerateInterpolator(1.6f));
            a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator va) {
                    prog = (Float) va.getAnimatedValue();
                    invalidate();
                }
            });
            a.start();
        }
    }

    /** Donut chart with centre label. */
    public static class Donut extends Anim {
        long[] vals = new long[0];
        int[] cols = new int[0];
        String c1 = "", c2 = "";
        final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint t1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint t2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF rf = new RectF();

        public Donut(Context c) {
            super(c);
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeCap(Paint.Cap.BUTT);
            t1.setTypeface(U.BOLD);
            t1.setColor(U.text);
            t1.setTextAlign(Paint.Align.CENTER);
            t2.setTypeface(U.REG);
            t2.setColor(U.sub);
            t2.setTextAlign(Paint.Align.CENTER);
        }

        public void set(long[] v, int[] c, String center1, String center2) {
            vals = v;
            cols = c;
            c1 = center1;
            c2 = center2;
            animateIn();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            float size = Math.min(w, h);
            float sw = size * 0.12f;
            float cx = w / 2f, cy = h / 2f, r = size / 2f - sw / 2f - U.dp(4);
            rf.set(cx - r, cy - r, cx + r, cy + r);
            arc.setStrokeWidth(sw);
            arc.setColor(U.line);
            c.drawCircle(cx, cy, r, arc);
            long total = 0;
            for (long v : vals) total += v;
            if (total > 0) {
                float start = -90f;
                float gap = vals.length > 1 ? 1.6f : 0f;
                for (int i = 0; i < vals.length; i++) {
                    float sweep = 360f * vals[i] / total;
                    arc.setColor(cols[i]);
                    float s = Math.max(0.6f, sweep - gap) * prog;
                    c.drawArc(rf, start + gap / 2f, s, false, arc);
                    start += sweep * prog;
                }
            }
            float inner = (r - sw / 2f) * 2f * 0.84f;
            t1.setTextSize(U.dp(22));
            float tw = t1.measureText(c1);
            if (tw > inner) t1.setTextSize(U.dp(22) * inner / tw);
            t2.setTextSize(U.dp(13));
            c.drawText(c1, cx, cy + U.dp(4), t1);
            c.drawText(c2, cx, cy + U.dp(26), t2);
        }
    }

    /** Grouped income/expense bars for several months. */
    public static class Bars extends Anim {
        String[] labels = new String[0];
        long[] inc = new long[0], exp = new long[0];
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF rf = new RectF();

        public Bars(Context c) {
            super(c);
            tp.setTypeface(U.REG);
            tp.setColor(U.sub);
            tp.setTextSize(U.dp(11));
            tp.setTextAlign(Paint.Align.CENTER);
        }

        public void set(String[] l, long[] i, long[] e) {
            labels = l;
            inc = i;
            exp = e;
            animateIn();
        }

        @Override
        protected void onDraw(Canvas c) {
            int n = labels.length;
            if (n == 0) return;
            float w = getWidth(), h = getHeight();
            float labelH = U.dp(26);
            float chartH = h - labelH - U.dp(6);
            long max = 1;
            for (int i = 0; i < n; i++) max = Math.max(max, Math.max(inc[i], exp[i]));
            p.setColor(U.line);
            p.setStrokeWidth(Math.max(1, U.dp(0.8f)));
            for (int g = 0; g <= 3; g++) {
                float y = U.dp(6) + chartH * g / 3f;
                c.drawLine(0, y, w, y, p);
            }
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float gw = w / n;
            float bw = Math.min(U.dp(14), gw * 0.24f);
            float gap = U.dp(4);
            for (int k = 0; k < n; k++) {
                int i = rtl ? n - 1 - k : k;
                float gx = gw * k + gw / 2f;
                float hi = chartH * inc[i] / (float) max * prog;
                float he = chartH * exp[i] / (float) max * prog;
                float base = U.dp(6) + chartH;
                p.setColor(U.income);
                rf.set(gx - gap / 2f - bw, base - Math.max(hi, inc[i] > 0 ? U.dp(3) : 0), gx - gap / 2f, base);
                if (rf.height() > 0) c.drawRoundRect(rf, bw / 2f, bw / 2f, p);
                p.setColor(U.expense);
                rf.set(gx + gap / 2f, base - Math.max(he, exp[i] > 0 ? U.dp(3) : 0), gx + gap / 2f + bw, base);
                if (rf.height() > 0) c.drawRoundRect(rf, bw / 2f, bw / 2f, p);
                c.drawText(labels[i], gx, h - U.dp(6), tp);
            }
        }
    }
}
