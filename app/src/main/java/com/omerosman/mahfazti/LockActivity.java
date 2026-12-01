package com.omerosman.mahfazti;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** PIN entry: "unlock" the app, or "set" a new 4-digit PIN. */
public class LockActivity extends BaseActivity {
    private boolean setMode;
    private String first = null;
    private final StringBuilder pin = new StringBuilder();
    private TextView title, subtitle;
    private final View[] dots = new View[4];
    private LinearLayout dotRow;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setMode = "set".equals(getIntent().getStringExtra("mode"));
        LinearLayout root = U.col(this);
        root.setBackgroundColor(U.bg);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout top = U.col(this);
        top.setGravity(Gravity.CENTER);
        ImageView lock = new ImageView(this);
        lock.setImageDrawable(new U.Icon(U.Icon.LOCK, U.accent));
        lock.setPadding(U.dp(18), U.dp(18), U.dp(18), U.dp(18));
        lock.setBackground(U.oval(U.alpha(U.accent, U.dark ? 0.2f : 0.12f)));
        top.addView(lock, U.lp(U.dp(76), U.dp(76)));
        title = U.tv(this, "", 21, U.text, 2);
        title.setGravity(Gravity.CENTER);
        top.addView(title, U.lp(U.WRAP, U.WRAP, 20, 4));
        subtitle = U.tv(this, "", 14, U.sub, 0);
        subtitle.setGravity(Gravity.CENTER);
        top.addView(subtitle);
        dotRow = U.row(this);
        dotRow.setGravity(Gravity.CENTER);
        for (int i = 0; i < 4; i++) {
            View d = new View(this);
            LinearLayout.LayoutParams p = U.lp(U.dp(16), U.dp(16));
            p.setMargins(U.dp(10), 0, U.dp(10), 0);
            dotRow.addView(d, p);
            dots[i] = d;
        }
        top.addView(dotRow, U.lp(U.WRAP, U.WRAP, 28, 0));
        root.addView(top, new LinearLayout.LayoutParams(U.MATCH, 0, 1f));

        LinearLayout pad = U.col(this);
        pad.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        pad.setPadding(U.dp(30), 0, U.dp(30), U.dp(30));
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "<"};
        LinearLayout row = null;
        for (int i = 0; i < keys.length; i++) {
            if (i % 3 == 0) {
                row = U.row(this);
                pad.addView(row, U.lp(U.MATCH, U.WRAP, 6, 6));
            }
            final String k = keys[i];
            FrameLayout cell = new FrameLayout(this);
            if (!k.isEmpty()) {
                View key;
                if (k.equals("<")) {
                    ImageView iv = new ImageView(this);
                    iv.setImageDrawable(new U.Icon(U.Icon.BACKSPACE, U.text));
                    iv.setPadding(U.dp(22), U.dp(22), U.dp(22), U.dp(22));
                    iv.setBackground(U.pressOval(U.oval(0)));
                    iv.setContentDescription(getString(R.string.delete));
                    key = iv;
                } else {
                    TextView t = U.tv(this, U.plain(this, Integer.parseInt(k)), 26, U.text, 1);
                    t.setGravity(Gravity.CENTER);
                    t.setBackground(U.pressOval(U.oval(U.surface)));
                    key = t;
                }
                key.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        press(k);
                    }
                });
                cell.addView(key, new FrameLayout.LayoutParams(U.dp(74), U.dp(74), Gravity.CENTER));
            }
            row.addView(cell, new LinearLayout.LayoutParams(0, U.dp(80), 1f));
        }
        root.addView(pad, U.lp(U.MATCH, U.WRAP));
        if (setMode) {
            TextView cancel = U.tv(this, getString(R.string.cancel), 15, U.sub, 1);
            cancel.setGravity(Gravity.CENTER);
            cancel.setPadding(0, U.dp(4), 0, U.dp(20));
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setResult(RESULT_CANCELED);
                    finish();
                }
            });
            root.addView(cancel, U.lp(U.MATCH, U.WRAP));
        }
        setRoot(root, null);
        if (!setMode) {
            registerBack(new Runnable() {
                @Override
                public void run() {
                    moveTaskToBack(true);
                }
            });
        }
        updateTexts();
        updateDots();
    }

    @Override
    public void onBackPressed() {
        if (setMode) super.onBackPressed();
        else moveTaskToBack(true);
    }

    private void updateTexts() {
        if (!setMode) {
            title.setText(R.string.enter_pin);
            subtitle.setText(R.string.enter_pin_sub);
        } else if (first == null) {
            title.setText(R.string.new_pin);
            subtitle.setText(R.string.new_pin_sub);
        } else {
            title.setText(R.string.confirm_pin);
            subtitle.setText(R.string.confirm_pin_sub);
        }
    }

    private void updateDots() {
        for (int i = 0; i < 4; i++) {
            dots[i].setBackground(i < pin.length() ? U.oval(U.accent) : U.stroke(0, U.alpha(U.sub, 0.6f), 1.6f, 8));
        }
    }

    private void press(String k) {
        if (k.equals("<")) {
            if (pin.length() > 0) pin.deleteCharAt(pin.length() - 1);
            updateDots();
            return;
        }
        if (pin.length() >= 4) return;
        pin.append(k);
        updateDots();
        if (pin.length() == 4) {
            dotRow.postDelayed(new Runnable() {
                @Override
                public void run() {
                    complete();
                }
            }, 120);
        }
    }

    private void complete() {
        String p = pin.toString();
        if (!setMode) {
            if (Prefs.checkPin(this, p)) {
                unlocked = true;
                finish();
                overridePendingTransition(0, android.R.anim.fade_out);
            } else {
                fail(R.string.wrong_pin);
            }
            return;
        }
        if (first == null) {
            first = p;
            pin.setLength(0);
            updateTexts();
            updateDots();
        } else if (first.equals(p)) {
            Prefs.setPin(this, p);
            unlocked = true;
            setResult(RESULT_OK);
            finish();
        } else {
            first = null;
            fail(R.string.pin_mismatch);
            updateTexts();
        }
    }

    private void fail(int msg) {
        pin.setLength(0);
        updateDots();
        subtitle.setText(msg);
        subtitle.setTextColor(U.expense);
        ObjectAnimator.ofFloat(dotRow, "translationX", 0, 22, -22, 16, -16, 8, -8, 0).setDuration(380).start();
        dotRow.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        dotRow.postDelayed(new Runnable() {
            @Override
            public void run() {
                subtitle.setTextColor(U.sub);
                updateTexts();
            }
        }, 1400);
    }
}
