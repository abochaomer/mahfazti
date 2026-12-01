package com.omerosman.mahfazti;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Add / rename / remove categories. */
public class CategoriesActivity extends BaseActivity {
    static final String[] EMOJIS = {
            "🍔", "☕", "🍕", "🛒", "🚗", "⛽", "🚌", "✈️", "🏠", "💡", "💧", "📶",
            "📱", "💊", "🏥", "📚", "🎓", "🛍️", "👕", "💄", "🎮", "🎬", "⚽", "🏋️",
            "👨‍👩‍👧", "👶", "🐾", "🎁", "🕌", "🤲", "🧾", "🔧", "💼", "💻", "🏪", "📈",
            "💰", "💵", "🏦", "🪙", "🎉", "📦"
    };
    static final int[] COLORS = {
            0xFFF97316, 0xFFEAB308, 0xFF22C55E, 0xFF14B8A6, 0xFF0EA5E9, 0xFF3B82F6,
            0xFF6366F1, 0xFF8B5CF6, 0xFFD946EF, 0xFFEC4899, 0xFFEF4444, 0xFF64748B
    };

    private int type = Db.EXPENSE;
    private LinearLayout list;
    private LinearLayout seg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) type = b.getInt("type", Db.EXPENSE);
        FrameLayout root = new FrameLayout(this);
        LinearLayout col = U.col(this);
        col.addView(topBar(getString(R.string.manage_cats)));
        LinearLayout body = U.col(this);
        body.setPadding(U.dp(20), U.dp(4), U.dp(20), U.dp(110));
        seg = U.row(this);
        body.addView(seg, U.lp(U.MATCH, U.WRAP, 0, 14));
        list = U.card(this);
        list.setPadding(0, U.dp(4), 0, U.dp(4));
        body.addView(list, U.lp(U.MATCH, U.WRAP));
        TextView hint = U.tv(this, getString(R.string.cats_hint), 12.5f, U.sub, 0);
        hint.setPadding(U.dp(6), U.dp(12), U.dp(6), 0);
        body.addView(hint);
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(body);
        col.addView(sv, new LinearLayout.LayoutParams(U.MATCH, 0, 1f));
        root.addView(col);

        TextView add = U.tv(this, "+  " + getString(R.string.add_cat), 16, Color.WHITE, 2);
        add.setGravity(Gravity.CENTER);
        add.setPadding(U.dp(26), 0, U.dp(26), 0);
        add.setBackground(U.press(U.round(U.accent, 28), 28));
        add.setElevation(U.dp(8));
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                edit(null);
            }
        });
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(U.WRAP, U.dp(56), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        ap.bottomMargin = U.dp(22);
        root.addView(add, ap);
        setRoot(root, null);
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle o) {
        super.onSaveInstanceState(o);
        o.putInt("type", type);
    }

    private void render() {
        seg.removeAllViews();
        seg.setBackground(U.round(U.dark ? U.surface : 0xFFE8ECF2, 16));
        seg.setPadding(U.dp(4), U.dp(4), U.dp(4), U.dp(4));
        int[] order = {Db.EXPENSE, Db.INCOME};
        for (final int t : order) {
            boolean s = t == type;
            TextView bt = U.tv(this, getString(t == Db.EXPENSE ? R.string.expenses : R.string.income), 14,
                    s ? (t == Db.EXPENSE ? U.expense : U.income) : U.sub, s ? 2 : 1);
            bt.setGravity(Gravity.CENTER);
            bt.setPadding(0, U.dp(9), 0, U.dp(9));
            if (s) {
                bt.setBackground(U.round(U.dark ? U.field : U.surface, 13));
                bt.setElevation(U.dp(1));
            }
            bt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    type = t;
                    render();
                }
            });
            seg.addView(bt, U.weight(1));
        }

        list.removeAllViews();
        List<Db.Cat> cats = Db.get(this).cats(type);
        for (int i = 0; i < cats.size(); i++) {
            final Db.Cat k = cats.get(i);
            if (i > 0) list.addView(U.divider(this, 72));
            LinearLayout r = U.row(this);
            r.setPadding(U.dp(14), U.dp(10), U.dp(8), U.dp(10));
            r.addView(U.emojiCircle(this, k.emoji, k.color, 44));
            TextView n = U.tv(this, k.label(this), 15, U.text, 1);
            n.setPadding(U.dp(12), 0, U.dp(8), 0);
            r.addView(n, U.weight(1));
            r.addView(U.circleBtn(this, U.Icon.EDIT, 0, U.sub, 40, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    edit(k);
                }
            }));
            r.addView(U.circleBtn(this, U.Icon.TRASH, 0, U.expense, 40, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    remove(k);
                }
            }));
            r.setBackground(U.press(U.round(0, 18), 18));
            r.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    edit(k);
                }
            });
            list.addView(r);
        }
    }

    private void remove(final Db.Cat k) {
        if (Db.get(this).cats(k.type).size() <= 1) {
            toast(getString(R.string.err_last_cat));
            return;
        }
        int used = Db.get(this).catUsage(k.id);
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_cat_q, k.label(this)))
                .setMessage(used > 0 ? getString(R.string.delete_cat_used, U.plain(this, used)) : getString(R.string.cannot_undo))
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Db.get(CategoriesActivity.this).archiveCat(k.id);
                        render();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void edit(final Db.Cat existing) {
        final Db.Cat k = existing != null ? existing : new Db.Cat();
        if (existing == null) {
            k.type = type;
            k.emoji = type == Db.EXPENSE ? "🧾" : "💵";
            k.color = COLORS[(int) (System.currentTimeMillis() % COLORS.length)];
        }
        final String[] emoji = {k.emoji};
        final int[] color = {k.color};

        LinearLayout box = U.col(this);
        box.setPadding(U.dp(22), U.dp(8), U.dp(22), 0);
        final TextView preview = U.emojiCircle(this, emoji[0], color[0], 64);
        LinearLayout.LayoutParams pp = U.lp(U.dp(64), U.dp(64));
        pp.gravity = Gravity.CENTER_HORIZONTAL;
        box.addView(preview, pp);
        final EditText name = new EditText(this);
        name.setHint(R.string.cat_name);
        name.setTypeface(U.MED);
        name.setSingleLine(true);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        name.setText(existing != null ? k.label(this) : "");
        box.addView(name, U.lp(U.MATCH, U.WRAP, 8, 8));

        box.addView(U.tv(this, getString(R.string.icon), 13, U.sub, 1));
        final LinearLayout eg = U.col(this);
        final LinearLayout cg = U.col(this);
        final Runnable[] redraw = new Runnable[1];
        redraw[0] = new Runnable() {
            @Override
            public void run() {
                preview.setText(emoji[0]);
                preview.setBackground(U.oval(U.alpha(color[0], U.dark ? 0.22f : 0.14f)));
                eg.removeAllViews();
                LinearLayout row = null;
                for (int i = 0; i < EMOJIS.length; i++) {
                    if (i % 6 == 0) {
                        row = U.row(CategoriesActivity.this);
                        eg.addView(row, U.lp(U.MATCH, U.WRAP));
                    }
                    final String e = EMOJIS[i];
                    TextView t = new TextView(CategoriesActivity.this);
                    t.setText(e);
                    t.setTextSize(20);
                    t.setGravity(Gravity.CENTER);
                    t.setBackground(U.press(e.equals(emoji[0]) ? U.stroke(U.alpha(color[0], 0.12f), color[0], 1.5f, 12) : U.round(0, 12), 12));
                    t.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            emoji[0] = e;
                            redraw[0].run();
                        }
                    });
                    row.addView(t, new LinearLayout.LayoutParams(0, U.dp(42), 1f));
                }
                cg.removeAllViews();
                LinearLayout crow = null;
                for (int i = 0; i < COLORS.length; i++) {
                    if (i % 6 == 0) {
                        crow = U.row(CategoriesActivity.this);
                        cg.addView(crow, U.lp(U.MATCH, U.WRAP));
                    }
                    final int c = COLORS[i];
                    FrameLayout f = new FrameLayout(CategoriesActivity.this);
                    View d = new View(CategoriesActivity.this);
                    d.setBackground(U.oval(c));
                    f.addView(d, new FrameLayout.LayoutParams(U.dp(26), U.dp(26), Gravity.CENTER));
                    if (c == color[0]) {
                        View ring = new View(CategoriesActivity.this);
                        ring.setBackground(U.strokeOval(c));
                        f.addView(ring, new FrameLayout.LayoutParams(U.dp(36), U.dp(36), Gravity.CENTER));
                    }
                    f.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            color[0] = c;
                            redraw[0].run();
                        }
                    });
                    crow.addView(f, new LinearLayout.LayoutParams(0, U.dp(40), 1f));
                }
            }
        };
        box.addView(eg, U.lp(U.MATCH, U.WRAP, 6, 10));
        box.addView(U.tv(this, getString(R.string.color), 13, U.sub, 1));
        box.addView(cg, U.lp(U.MATCH, U.WRAP, 6, 4));
        redraw[0].run();
        ScrollView sv = new ScrollView(this);
        sv.addView(box);

        final AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.add_cat : R.string.edit_cat)
                .setView(sv)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            name.setError(getString(R.string.err_name));
                            return;
                        }
                        if (existing == null || !n.equals(existing.label(CategoriesActivity.this))) {
                            k.name = n;
                            k.key = null;
                        }
                        k.emoji = emoji[0];
                        k.color = color[0];
                        Db.get(CategoriesActivity.this).saveCat(k);
                        dlg.dismiss();
                        render();
                    }
                });
            }
        });
        dlg.show();
    }
}
