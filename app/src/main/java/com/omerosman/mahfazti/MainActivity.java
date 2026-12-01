package com.omerosman.mahfazti;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class MainActivity extends BaseActivity {
    static final int REQ_EXPORT = 11, REQ_IMPORT = 12, REQ_CSV = 13, REQ_PIN = 20, REQ_PIN_CHANGE = 21;

    private FrameLayout content;
    private LinearLayout nav;
    private View current;
    private int tab = 0, year, month, filter = -1, statsType = Db.EXPENSE;
    private Object backCb;
    private final ImageView[] navIcons = new ImageView[3];
    private final TextView[] navLabels = new TextView[3];

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Calendar now = Calendar.getInstance();
        year = now.get(Calendar.YEAR);
        month = now.get(Calendar.MONTH);
        if (b != null) {
            tab = b.getInt("tab", 0);
            year = b.getInt("y", year);
            month = b.getInt("m", month);
            filter = b.getInt("f", -1);
            statsType = b.getInt("st", Db.EXPENSE);
        }
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(U.bg);
        LinearLayout main = U.col(this);
        root.addView(main, new FrameLayout.LayoutParams(U.MATCH, U.MATCH));
        content = new FrameLayout(this);
        main.addView(content, new LinearLayout.LayoutParams(U.MATCH, 0, 1f));
        nav = buildNav();
        main.addView(nav, U.lp(U.MATCH, U.WRAP));
        setRoot(root, nav);
    }

    @Override
    protected void onSaveInstanceState(Bundle o) {
        super.onSaveInstanceState(o);
        o.putInt("tab", tab);
        o.putInt("y", year);
        o.putInt("m", month);
        o.putInt("f", filter);
        o.putInt("st", statsType);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Prefs.lockOn(this) && !unlocked) {
            content.removeAllViews();
            current = null;
            return;
        }
        show(tab);
    }

    @Override
    public void onBackPressed() {
        if (tab != 0) show(0);
        else super.onBackPressed();
    }

    // ================= navigation =================
    private LinearLayout buildNav() {
        LinearLayout n = U.row(this);
        n.setBackgroundColor(U.surface);
        n.setElevation(U.dp(10));
        n.setPadding(U.dp(8), U.dp(8), U.dp(8), U.dp(8));
        int[] icons = {U.Icon.HOME, U.Icon.STATS, U.Icon.SETTINGS};
        int[] labels = {R.string.tab_home, R.string.tab_stats, R.string.tab_settings};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            LinearLayout item = U.col(this);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, U.dp(2), 0, U.dp(2));
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(new U.Icon(icons[i], U.sub));
            ic.setPadding(U.dp(16), U.dp(4), U.dp(16), U.dp(4));
            item.addView(ic, U.lp(U.dp(60), U.dp(32)));
            TextView t = U.tv(this, getString(labels[i]), 12, U.sub, 1);
            t.setGravity(Gravity.CENTER);
            item.addView(t, U.lp(U.WRAP, U.WRAP, 3, 0));
            item.setBackground(U.press(U.round(0, 16), 16));
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    show(idx);
                }
            });
            navIcons[i] = ic;
            navLabels[i] = t;
            n.addView(item, U.weight(1));
        }
        return n;
    }

    private void updateNav() {
        for (int i = 0; i < 3; i++) {
            boolean sel = i == tab;
            ((U.Icon) navIcons[i].getDrawable()).setColor(sel ? U.accent : U.sub);
            navIcons[i].setBackground(sel ? U.round(U.alpha(U.accent, U.dark ? 0.20f : 0.12f), 16) : null);
            navLabels[i].setTextColor(sel ? U.accent : U.sub);
            navLabels[i].setTypeface(sel ? U.BOLD : U.MED);
        }
        if (tab != 0 && backCb == null) {
            backCb = registerBack(new Runnable() {
                @Override
                public void run() {
                    show(0);
                }
            });
        } else if (tab == 0 && backCb != null) {
            unregisterBack(backCb);
            backCb = null;
        }
    }

    private void show(int t) {
        int keep = (t == tab && current instanceof ScrollView) ? current.getScrollY() : 0;
        tab = t;
        content.removeAllViews();
        View v = t == 0 ? buildHome() : t == 1 ? buildStats() : buildSettings();
        current = v;
        content.addView(v, new FrameLayout.LayoutParams(U.MATCH, U.MATCH));
        if (t == 0) {
            ImageView fab = new ImageView(this);
            fab.setImageDrawable(new U.Icon(U.Icon.PLUS, Color.WHITE));
            fab.setPadding(U.dp(16), U.dp(16), U.dp(16), U.dp(16));
            fab.setBackground(U.pressOval(U.oval(U.accent)));
            fab.setElevation(U.dp(8));
            fab.setContentDescription(getString(R.string.add_txn));
            fab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSheet(null);
                }
            });
            FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(U.dp(60), U.dp(60), Gravity.BOTTOM | Gravity.END);
            fp.setMargins(U.dp(22), U.dp(22), U.dp(22), U.dp(20));
            content.addView(fab, fp);
        }
        updateNav();
        if (keep > 0) {
            final int y = keep;
            final View sv = v;
            sv.post(new Runnable() {
                @Override
                public void run() {
                    sv.scrollTo(0, y);
                }
            });
        }
    }

    private void refresh() {
        show(tab);
    }

    private void openSheet(Db.Txn t) {
        new TxnSheet(this, t, new Runnable() {
            @Override
            public void run() {
                refresh();
            }
        }).show();
    }

    private ScrollView scroller(LinearLayout body) {
        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        sv.addView(body, new FrameLayout.LayoutParams(U.MATCH, U.WRAP));
        return sv;
    }

    private long[] monthRange() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, 1);
        long from = c.getTimeInMillis();
        c.add(Calendar.MONTH, 1);
        return new long[]{from, c.getTimeInMillis()};
    }

    private String monthLabel() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, 1);
        return new SimpleDateFormat("LLLL yyyy", U.fmtLocale(this)).format(c.getTime());
    }

    private boolean isCurrentMonth() {
        Calendar n = Calendar.getInstance();
        return n.get(Calendar.YEAR) == year && n.get(Calendar.MONTH) == month;
    }

    private void shiftMonth(int d) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, 1);
        c.add(Calendar.MONTH, d);
        year = c.get(Calendar.YEAR);
        month = c.get(Calendar.MONTH);
        show(tab);
    }

    private LinearLayout monthBar() {
        LinearLayout r = U.row(this);
        r.addView(U.circleBtn(this, U.Icon.CHEV_START, U.surface, U.text, 42, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shiftMonth(-1);
            }
        }));
        LinearLayout mid = U.col(this);
        mid.setGravity(Gravity.CENTER);
        TextView m = U.tv(this, monthLabel(), 17, U.text, 2);
        m.setGravity(Gravity.CENTER);
        mid.addView(m);
        if (!isCurrentMonth()) {
            TextView back = U.tv(this, getString(R.string.back_to_current), 12, U.accent, 1);
            back.setGravity(Gravity.CENTER);
            mid.addView(back);
        }
        mid.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar n = Calendar.getInstance();
                year = n.get(Calendar.YEAR);
                month = n.get(Calendar.MONTH);
                show(tab);
            }
        });
        r.addView(mid, U.weight(1));
        r.addView(U.circleBtn(this, U.Icon.CHEV_END, U.surface, U.text, 42, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shiftMonth(1);
            }
        }));
        return r;
    }

    interface IntCb {
        void on(int i);
    }

    private LinearLayout segmented(String[] labels, int sel, int[] selColors, final IntCb cb) {
        LinearLayout seg = U.row(this);
        seg.setBackground(U.round(U.dark ? U.surface : 0xFFE8ECF2, 16));
        seg.setPadding(U.dp(4), U.dp(4), U.dp(4), U.dp(4));
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean s = i == sel;
            TextView b = U.tv(this, labels[i], 14, s ? selColors[i] : U.sub, s ? 2 : 1);
            b.setGravity(Gravity.CENTER);
            b.setPadding(0, U.dp(9), 0, U.dp(9));
            if (s) {
                b.setBackground(U.round(U.dark ? U.field : U.surface, 13));
                b.setElevation(U.dp(1));
            }
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cb.on(idx);
                }
            });
            seg.addView(b, U.weight(1));
        }
        return seg;
    }

    // ================= HOME =================
    private View buildHome() {
        Db db = Db.get(this);
        LinearLayout body = U.col(this);
        body.setPadding(U.dp(20), U.dp(14), U.dp(20), U.dp(110));
        final boolean hidden = Prefs.hidden(this);

        // header
        LinearLayout head = U.row(this);
        LinearLayout ht = U.col(this);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        ht.addView(U.tv(this, getString(hour < 12 ? R.string.good_morning : R.string.good_evening), 14, U.sub, 0));
        ht.addView(U.tv(this, getString(R.string.app_name), 26, U.text, 2));
        head.addView(ht, U.weight(1));
        head.addView(U.circleBtn(this, hidden ? U.Icon.EYE_OFF : U.Icon.EYE, U.surface, U.text, 44, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Prefs.setHidden(MainActivity.this, !hidden);
                refresh();
            }
        }));
        body.addView(head);

        // balance card
        long[] range = monthRange();
        long[] tot = db.totals(range[0], range[1]);
        long balance = db.balance();
        LinearLayout card = U.col(this);
        card.setBackground(new U.CardBg(U.accent, U.accentDeep, 26));
        card.setElevation(U.dp(6));
        card.setPadding(U.dp(22), U.dp(22), U.dp(22), U.dp(20));
        card.addView(U.tv(this, getString(R.string.total_balance), 14, U.alpha(Color.WHITE, 0.82f), 1));
        TextView bal = U.tv(this, hidden ? "••••••" : U.moneySigned(this, balance), 32, Color.WHITE, 2);
        bal.setSingleLine(true);
        bal.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(bal, U.lp(U.MATCH, U.WRAP, 6, 16));
        LinearLayout minis = U.row(this);
        minis.addView(mini(U.Icon.DOWN, getString(R.string.income_month), hidden ? "••••" : U.money(this, tot[0])), U.weight(1));
        minis.addView(U.gap(this, 10, 1));
        minis.addView(mini(U.Icon.UP, getString(R.string.expense_month), hidden ? "••••" : U.money(this, tot[1])), U.weight(1));
        card.addView(minis);
        body.addView(card, U.lp(U.MATCH, U.WRAP, 18, 0));

        // budget
        long budget = Prefs.budget(this);
        if (budget > 0 && isCurrentMonth()) body.addView(budgetCard(budget, tot[1]), U.lp(U.MATCH, U.WRAP, 14, 0));

        // month + filter
        body.addView(monthBar(), U.lp(U.MATCH, U.WRAP, 22, 0));
        body.addView(segmented(new String[]{getString(R.string.all), getString(R.string.income), getString(R.string.expenses)},
                filter + 1, new int[]{U.accent, U.income, U.expense}, new IntCb() {
                    @Override
                    public void on(int i) {
                        filter = i - 1;
                        refresh();
                    }
                }), U.lp(U.MATCH, U.WRAP, 12, 4));

        // list
        List<Db.Txn> list = db.txns(range[0], range[1], filter);
        Map<Long, Db.Cat> cats = db.catMap();
        if (list.isEmpty()) {
            body.addView(emptyState(), U.lp(U.MATCH, U.WRAP, 30, 0));
        } else {
            Calendar today = Calendar.getInstance();
            Calendar yest = Calendar.getInstance();
            yest.add(Calendar.DAY_OF_YEAR, -1);
            Calendar cal = Calendar.getInstance();
            SimpleDateFormat dayFmt = new SimpleDateFormat(Prefs.isAr(this) ? "EEEE، d MMMM" : "EEEE, d MMMM", U.fmtLocale(this));
            SimpleDateFormat timeFmt = new SimpleDateFormat("h:mm a", U.fmtLocale(this));
            int i = 0;
            while (i < list.size()) {
                cal.setTimeInMillis(list.get(i).ts);
                int j = i;
                long net = 0;
                Calendar c2 = Calendar.getInstance();
                while (j < list.size()) {
                    c2.setTimeInMillis(list.get(j).ts);
                    if (!TxnSheet.same(c2, cal)) break;
                    Db.Txn t = list.get(j);
                    net += t.type == Db.INCOME ? t.amount : -t.amount;
                    j++;
                }
                String label = TxnSheet.same(cal, today) ? getString(R.string.today)
                        : TxnSheet.same(cal, yest) ? getString(R.string.yesterday) : dayFmt.format(new Date(cal.getTimeInMillis()));
                LinearLayout dh = U.row(this);
                dh.setPadding(U.dp(6), 0, U.dp(6), 0);
                dh.addView(U.tv(this, label, 14, U.sub, 1), U.weight(1));
                dh.addView(U.tv(this, hidden ? "••" : U.moneySigned(this, net), 13, U.sub, 1));
                body.addView(dh, U.lp(U.MATCH, U.WRAP, 18, 8));
                LinearLayout group = U.card(this);
                group.setPadding(0, U.dp(4), 0, U.dp(4));
                for (int k = i; k < j; k++) {
                    if (k > i) group.addView(U.divider(this, 74));
                    group.addView(txnRow(list.get(k), cats.get(list.get(k).catId), timeFmt, hidden));
                }
                body.addView(group, U.lp(U.MATCH, U.WRAP));
                i = j;
            }
        }
        return scroller(body);
    }

    private View mini(int icon, String label, String value) {
        LinearLayout m = U.row(this);
        m.setBackground(U.round(U.alpha(Color.WHITE, 0.16f), 16));
        m.setPadding(U.dp(10), U.dp(10), U.dp(10), U.dp(10));
        ImageView ic = new ImageView(this);
        ic.setImageDrawable(new U.Icon(icon, Color.WHITE));
        ic.setPadding(U.dp(6), U.dp(6), U.dp(6), U.dp(6));
        ic.setBackground(U.oval(U.alpha(Color.WHITE, 0.22f)));
        m.addView(ic, U.lp(U.dp(32), U.dp(32)));
        LinearLayout t = U.col(this);
        t.setPadding(U.dp(8), 0, 0, 0);
        TextView l = U.tv(this, label, 11, U.alpha(Color.WHITE, 0.85f), 0);
        l.setSingleLine(true);
        t.addView(l);
        TextView v = U.tv(this, value, 14, Color.WHITE, 2);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        t.addView(v);
        m.addView(t, U.weight(1));
        return m;
    }

    private View budgetCard(long budget, long spent) {
        LinearLayout c = U.card(this);
        c.setPadding(U.dp(18), U.dp(16), U.dp(18), U.dp(16));
        float pct = spent / (float) budget;
        int col = pct >= 1f ? U.expense : pct >= 0.8f ? U.warn : U.accent;
        LinearLayout r = U.row(this);
        r.addView(U.tv(this, "🎯  " + getString(R.string.month_budget), 15, U.text, 2), U.weight(1));
        r.addView(U.tv(this, U.pct(this, pct), 15, col, 2));
        c.addView(r);
        LinearLayout track = U.row(this);
        track.setBackground(U.round(U.field, 6));
        track.setWeightSum(1000);
        View fill = new View(this);
        fill.setBackground(U.round(col, 6));
        track.addView(fill, new LinearLayout.LayoutParams(0, U.dp(10), Math.max(15, Math.min(1000, pct * 1000))));
        c.addView(track, U.lp(U.MATCH, U.dp(10), 12, 10));
        String s = pct >= 1f
                ? getString(R.string.budget_over, U.money(this, spent - budget))
                : getString(R.string.budget_left, U.money(this, budget - spent), U.money(this, budget));
        c.addView(U.tv(this, s, 13, pct >= 1f ? U.expense : U.sub, 0));
        return c;
    }

    private View emptyState() {
        LinearLayout e = U.col(this);
        e.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView em = U.emojiCircle(this, "👛", U.accent, 96);
        e.addView(em);
        TextView t = U.tv(this, getString(R.string.empty_title), 17, U.text, 2);
        t.setGravity(Gravity.CENTER);
        e.addView(t, U.lp(U.WRAP, U.WRAP, 16, 4));
        TextView s = U.tv(this, getString(R.string.empty_sub), 14, U.sub, 0);
        s.setGravity(Gravity.CENTER);
        e.addView(s);
        return e;
    }

    private View txnRow(final Db.Txn t, Db.Cat k, SimpleDateFormat timeFmt, boolean hidden) {
        LinearLayout r = U.row(this);
        r.setPadding(U.dp(14), U.dp(12), U.dp(16), U.dp(12));
        r.setBackground(U.press(U.round(0, 22), 22));
        String emoji = k != null ? k.emoji : "❔";
        int color = k != null ? k.color : U.sub;
        r.addView(U.emojiCircle(this, emoji, color, 46));
        LinearLayout mid = U.col(this);
        mid.setPadding(U.dp(12), 0, U.dp(8), 0);
        TextView title = U.tv(this, k != null ? k.label(this) : "—", 15, U.text, 1);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        mid.addView(title);
        String subt = t.note != null && !t.note.isEmpty() ? t.note : timeFmt.format(new Date(t.ts));
        TextView st = U.tv(this, subt, 12, U.sub, 0);
        st.setSingleLine(true);
        st.setEllipsize(TextUtils.TruncateAt.END);
        mid.addView(st, U.lp(U.WRAP, U.WRAP, 2, 0));
        r.addView(mid, U.weight(1));
        TextView amt = U.tv(this, hidden ? "••••" : U.moneyTxn(this, t.amount, t.type), 15,
                t.type == Db.INCOME ? U.income : U.text, 2);
        r.addView(amt);
        r.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSheet(t);
            }
        });
        r.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                askDelete(t);
                return true;
            }
        });
        return r;
    }

    private void askDelete(final Db.Txn t) {
        if (!Prefs.confirmDelete(this)) {
            Db.get(this).deleteTxn(t.id);
            toast(getString(R.string.deleted));
            refresh();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_txn_q)
                .setMessage(R.string.cannot_undo)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Db.get(MainActivity.this).deleteTxn(t.id);
                        toast(getString(R.string.deleted));
                        refresh();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // ================= STATS =================
    private View buildStats() {
        Db db = Db.get(this);
        LinearLayout body = U.col(this);
        body.setPadding(U.dp(20), U.dp(14), U.dp(20), U.dp(30));
        body.addView(U.tv(this, getString(R.string.tab_stats), 26, U.text, 2));
        body.addView(monthBar(), U.lp(U.MATCH, U.WRAP, 14, 0));

        long[] range = monthRange();
        long[] tot = db.totals(range[0], range[1]);
        LinearLayout sum = U.row(this);
        sum.addView(statBox(getString(R.string.income), U.money(this, tot[0]), U.income), U.weight(1));
        sum.addView(U.gap(this, 8, 1));
        sum.addView(statBox(getString(R.string.expenses), U.money(this, tot[1]), U.expense), U.weight(1));
        sum.addView(U.gap(this, 8, 1));
        sum.addView(statBox(getString(R.string.net), U.moneySigned(this, tot[0] - tot[1]), tot[0] >= tot[1] ? U.accent : U.expense), U.weight(1));
        body.addView(sum, U.lp(U.MATCH, U.WRAP, 16, 0));

        // daily average
        Calendar now = Calendar.getInstance();
        int days;
        if (isCurrentMonth()) days = now.get(Calendar.DAY_OF_MONTH);
        else {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(year, month, 1);
            days = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        LinearLayout avg = U.card(this);
        avg.setPadding(U.dp(18), U.dp(14), U.dp(18), U.dp(14));
        LinearLayout ar = U.row(this);
        ar.addView(U.tv(this, "📅  " + getString(R.string.daily_avg), 14, U.sub, 1), U.weight(1));
        ar.addView(U.tv(this, U.money(this, days > 0 ? tot[1] / days : 0), 15, U.text, 2));
        avg.addView(ar);
        if (tot[0] > 0) {
            float saved = (tot[0] - tot[1]) / (float) tot[0];
            LinearLayout sr = U.row(this);
            sr.addView(U.tv(this, "💚  " + getString(R.string.saving_rate), 14, U.sub, 1), U.weight(1));
            sr.addView(U.tv(this, U.pct(this, Math.max(saved, -9.99f)), 15, saved >= 0 ? U.income : U.expense, 2));
            avg.addView(sr, U.lp(U.MATCH, U.WRAP, 10, 0));
        }
        body.addView(avg, U.lp(U.MATCH, U.WRAP, 10, 0));

        // donut
        body.addView(segmented(new String[]{getString(R.string.expenses), getString(R.string.income)},
                statsType == Db.EXPENSE ? 0 : 1, new int[]{U.expense, U.income}, new IntCb() {
                    @Override
                    public void on(int i) {
                        statsType = i == 0 ? Db.EXPENSE : Db.INCOME;
                        refresh();
                    }
                }), U.lp(U.MATCH, U.WRAP, 22, 10));

        LinearLayout dc = U.card(this);
        dc.setPadding(U.dp(18), U.dp(18), U.dp(18), U.dp(10));
        List<long[]> by = db.byCat(range[0], range[1], statsType);
        Map<Long, Db.Cat> cats = db.catMap();
        long total = statsType == Db.EXPENSE ? tot[1] : tot[0];
        if (by.isEmpty()) {
            TextView none = U.tv(this, getString(R.string.no_data_month), 14, U.sub, 0);
            none.setGravity(Gravity.CENTER);
            none.setPadding(0, U.dp(30), 0, U.dp(30));
            dc.addView(none, U.lp(U.MATCH, U.WRAP));
        } else {
            long[] vals = new long[by.size()];
            int[] cols = new int[by.size()];
            for (int i = 0; i < by.size(); i++) {
                vals[i] = by.get(i)[1];
                Db.Cat k = cats.get(by.get(i)[0]);
                cols[i] = k != null ? k.color : U.sub;
            }
            Charts.Donut d = new Charts.Donut(this);
            d.set(vals, cols, U.money(this, total), getString(statsType == Db.EXPENSE ? R.string.total_expenses : R.string.total_income));
            dc.addView(d, U.lp(U.MATCH, U.dp(220)));
            for (int i = 0; i < by.size(); i++) {
                Db.Cat k = cats.get(by.get(i)[0]);
                float p = total > 0 ? by.get(i)[1] / (float) total : 0;
                dc.addView(legendRow(k, by.get(i)[1], p), U.lp(U.MATCH, U.WRAP, i == 0 ? 16 : 4, 4));
            }
        }
        body.addView(dc, U.lp(U.MATCH, U.WRAP));

        // 6 months bars
        LinearLayout bc = U.card(this);
        bc.setPadding(U.dp(18), U.dp(16), U.dp(18), U.dp(14));
        LinearLayout bh = U.row(this);
        bh.addView(U.tv(this, getString(R.string.last_6_months), 16, U.text, 2), U.weight(1));
        bh.addView(dot(U.income));
        bh.addView(U.tv(this, " " + getString(R.string.income) + "   ", 12, U.sub, 0));
        bh.addView(dot(U.expense));
        bh.addView(U.tv(this, " " + getString(R.string.expenses), 12, U.sub, 0));
        bc.addView(bh);
        String[] labels = new String[6];
        long[] inc = new long[6], exp = new long[6];
        SimpleDateFormat mf = new SimpleDateFormat("LLL", U.fmtLocale(this));
        for (int i = 0; i < 6; i++) {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(year, month, 1);
            c.add(Calendar.MONTH, i - 5);
            long f = c.getTimeInMillis();
            labels[i] = mf.format(c.getTime());
            c.add(Calendar.MONTH, 1);
            long[] tt = db.totals(f, c.getTimeInMillis());
            inc[i] = tt[0];
            exp[i] = tt[1];
        }
        Charts.Bars bars = new Charts.Bars(this);
        bars.set(labels, inc, exp);
        bc.addView(bars, U.lp(U.MATCH, U.dp(190), 14, 0));
        body.addView(bc, U.lp(U.MATCH, U.WRAP, 14, 0));
        return scroller(body);
    }

    private View dot(int color) {
        View v = new View(this);
        v.setBackground(U.oval(color));
        v.setLayoutParams(U.lp(U.dp(9), U.dp(9)));
        return v;
    }

    private View statBox(String label, String value, int color) {
        LinearLayout b = U.card(this);
        b.setPadding(U.dp(12), U.dp(12), U.dp(12), U.dp(12));
        b.addView(U.tv(this, label, 12, U.sub, 1));
        TextView v = U.tv(this, value, 14, color, 2);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        b.addView(v, U.lp(U.MATCH, U.WRAP, 4, 0));
        return b;
    }

    private View legendRow(Db.Cat k, long amount, float p) {
        LinearLayout r = U.row(this);
        r.setPadding(0, U.dp(6), 0, U.dp(6));
        int color = k != null ? k.color : U.sub;
        r.addView(U.emojiCircle(this, k != null ? k.emoji : "❔", color, 38));
        LinearLayout mid = U.col(this);
        mid.setPadding(U.dp(12), 0, U.dp(10), 0);
        LinearLayout top = U.row(this);
        top.addView(U.tv(this, k != null ? k.label(this) : "—", 14, U.text, 1), U.weight(1));
        top.addView(U.tv(this, U.pct(this, p), 13, U.sub, 1));
        mid.addView(top);
        LinearLayout track = U.row(this);
        track.setBackground(U.round(U.field, 4));
        track.setWeightSum(1000);
        View fill = new View(this);
        fill.setBackground(U.round(color, 4));
        track.addView(fill, new LinearLayout.LayoutParams(0, U.dp(6), Math.max(10, p * 1000)));
        mid.addView(track, U.lp(U.MATCH, U.dp(6), 6, 0));
        r.addView(mid, U.weight(1));
        r.addView(U.tv(this, U.money(this, amount), 14, U.text, 2));
        return r;
    }

    // ================= SETTINGS =================
    private View buildSettings() {
        LinearLayout body = U.col(this);
        body.setPadding(U.dp(20), U.dp(14), U.dp(20), U.dp(30));
        body.addView(U.tv(this, getString(R.string.tab_settings), 26, U.text, 2));

        // appearance
        section(body, R.string.sec_appearance);
        LinearLayout g = group(body);
        final String[] themes = {getString(R.string.theme_auto), getString(R.string.theme_light), getString(R.string.theme_dark)};
        item(g, "🌓", getString(R.string.theme), themes[Prefs.theme(this)], null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                choose(getString(R.string.theme), themes, Prefs.theme(MainActivity.this), new IntCb() {
                    @Override
                    public void on(int i) {
                        Prefs.setTheme(MainActivity.this, i);
                        recreate();
                    }
                });
            }
        });
        g.addView(U.divider(this, 64));
        g.addView(accentPicker());
        g.addView(U.divider(this, 64));
        final String[] langs = {getString(R.string.lang_auto), "العربية", "English"};
        item(g, "🌐", getString(R.string.language), langs[Prefs.lang(this)], null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                choose(getString(R.string.language), langs, Prefs.lang(MainActivity.this), new IntCb() {
                    @Override
                    public void on(int i) {
                        Prefs.setLang(MainActivity.this, i);
                        recreate();
                    }
                });
            }
        });

        // currency & numbers
        section(body, R.string.sec_currency);
        g = group(body);
        String[] cr = Prefs.currencyRow(this);
        item(g, "💱", getString(R.string.currency), Prefs.currencyName(this, cr) + " (" + cr[Prefs.isAr(this) ? 1 : 0] + ")", null,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final String[] names = new String[Prefs.CURRENCIES.length];
                        int sel = 0;
                        for (int i = 0; i < names.length; i++) {
                            String[] r = Prefs.CURRENCIES[i];
                            names[i] = Prefs.currencyName(MainActivity.this, r) + "  ·  " + r[Prefs.isAr(MainActivity.this) ? 1 : 0];
                            if (r[0].equals(Prefs.currency(MainActivity.this))) sel = i;
                        }
                        choose(getString(R.string.currency), names, sel, new IntCb() {
                            @Override
                            public void on(int i) {
                                Prefs.setCurrency(MainActivity.this, Prefs.CURRENCIES[i][0]);
                                refresh();
                            }
                        });
                    }
                });
        g.addView(U.divider(this, 64));
        switchItem(g, "🔢", getString(R.string.decimals), getString(R.string.decimals_sub), Prefs.decimals(this), new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                Prefs.setDecimals(MainActivity.this, on);
            }
        });
        g.addView(U.divider(this, 64));
        final String[] digs = {getString(R.string.digits_latin), getString(R.string.digits_arabic)};
        item(g, "١٢", getString(R.string.digits), digs[Prefs.digits(this)], null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                choose(getString(R.string.digits), digs, Prefs.digits(MainActivity.this), new IntCb() {
                    @Override
                    public void on(int i) {
                        Prefs.setDigits(MainActivity.this, i);
                        refresh();
                    }
                });
            }
        });

        // budget & entry
        section(body, R.string.sec_budget);
        g = group(body);
        long bud = Prefs.budget(this);
        item(g, "🎯", getString(R.string.month_budget), bud > 0 ? U.money(this, bud) : getString(R.string.not_set), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askBudget();
            }
        });
        g.addView(U.divider(this, 64));
        final String[] types = {getString(R.string.income), getString(R.string.expense)};
        item(g, "➕", getString(R.string.default_type), types[Prefs.defType(this)], null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                choose(getString(R.string.default_type), types, Prefs.defType(MainActivity.this), new IntCb() {
                    @Override
                    public void on(int i) {
                        Prefs.setDefType(MainActivity.this, i);
                        refresh();
                    }
                });
            }
        });
        g.addView(U.divider(this, 64));
        switchItem(g, "⚠️", getString(R.string.confirm_delete), getString(R.string.confirm_delete_sub), Prefs.confirmDelete(this), new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                Prefs.setConfirmDelete(MainActivity.this, on);
            }
        });
        g.addView(U.divider(this, 64));
        item(g, "🗂️", getString(R.string.manage_cats), getString(R.string.manage_cats_sub), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, CategoriesActivity.class));
            }
        });

        // privacy
        section(body, R.string.sec_privacy);
        g = group(body);
        switchItem(g, "🔒", getString(R.string.app_lock), getString(R.string.app_lock_sub), Prefs.lockOn(this), new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (on) {
                    Intent i = new Intent(MainActivity.this, LockActivity.class);
                    i.putExtra("mode", "set");
                    startActivityForResult(i, REQ_PIN);
                } else {
                    Prefs.setPin(MainActivity.this, null);
                    refresh();
                }
            }
        });
        if (Prefs.lockOn(this)) {
            g.addView(U.divider(this, 64));
            item(g, "🔑", getString(R.string.change_pin), null, null, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, LockActivity.class);
                    i.putExtra("mode", "set");
                    startActivityForResult(i, REQ_PIN_CHANGE);
                }
            });
        }
        g.addView(U.divider(this, 64));
        switchItem(g, "🙈", getString(R.string.hide_balance), getString(R.string.hide_balance_sub), Prefs.hidden(this), new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                Prefs.setHidden(MainActivity.this, on);
            }
        });
        g.addView(U.divider(this, 64));
        switchItem(g, "📵", getString(R.string.block_screens), getString(R.string.block_screens_sub), Prefs.secure(this), new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean on) {
                Prefs.setSecure(MainActivity.this, on);
                recreate();
            }
        });

        // data
        section(body, R.string.sec_data);
        g = group(body);
        item(g, "📤", getString(R.string.backup_export), getString(R.string.backup_export_sub), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("application/json");
                i.putExtra(Intent.EXTRA_TITLE, "mahfazti-backup-" + new SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new Date()) + ".json");
                startExternal(i, REQ_EXPORT);
            }
        });
        g.addView(U.divider(this, 64));
        item(g, "📥", getString(R.string.backup_import), getString(R.string.backup_import_sub), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
                startExternal(i, REQ_IMPORT);
            }
        });
        g.addView(U.divider(this, 64));
        item(g, "📊", getString(R.string.export_csv), getString(R.string.export_csv_sub), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/csv");
                i.putExtra(Intent.EXTRA_TITLE, "mahfazti-" + new SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new Date()) + ".csv");
                startExternal(i, REQ_CSV);
            }
        });
        g.addView(U.divider(this, 64));
        View wipe = item(g, "🗑️", getString(R.string.wipe), getString(R.string.wipe_sub), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                askWipe();
            }
        });
        ((TextView) wipe.getTag()).setTextColor(U.expense);

        // about
        section(body, R.string.sec_about);
        g = group(body);
        item(g, "ℹ️", getString(R.string.about), getString(R.string.designed_by_short), null, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });

        TextView foot = U.tv(this, getString(R.string.app_name) + " · " + getString(R.string.version_label, BuildInfo.version(this))
                + "\n" + getString(R.string.designed_by), 12, U.sub, 0);
        foot.setGravity(Gravity.CENTER);
        body.addView(foot, U.lp(U.MATCH, U.WRAP, 22, 0));
        return scroller(body);
    }

    private void section(LinearLayout body, int title) {
        TextView t = U.tv(this, getString(title), 13, U.sub, 1);
        t.setPadding(U.dp(6), 0, U.dp(6), 0);
        body.addView(t, U.lp(U.MATCH, U.WRAP, 22, 8));
    }

    private LinearLayout group(LinearLayout body) {
        LinearLayout g = U.card(this);
        g.setPadding(0, U.dp(4), 0, U.dp(4));
        body.addView(g, U.lp(U.MATCH, U.WRAP));
        return g;
    }

    private TextView iconBox(String emoji) {
        TextView t = new TextView(this);
        t.setText(emoji);
        t.setTextSize(emoji.matches("[\\u0660-\\u0669]+") ? 14 : 17);
        t.setTypeface(U.BOLD);
        t.setTextColor(U.accent);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setBackground(U.round(U.alpha(U.accent, U.dark ? 0.18f : 0.10f), 12));
        t.setLayoutParams(U.lp(U.dp(38), U.dp(38)));
        return t;
    }

    /** returns the row; row.getTag() is the title TextView */
    private View item(LinearLayout g, String emoji, String title, String value, View trailing, View.OnClickListener l) {
        LinearLayout r = U.row(this);
        r.setPadding(U.dp(14), U.dp(12), U.dp(14), U.dp(12));
        r.addView(iconBox(emoji));
        LinearLayout mid = U.col(this);
        mid.setPadding(U.dp(12), 0, U.dp(8), 0);
        TextView t = U.tv(this, title, 15, U.text, 1);
        mid.addView(t);
        if (value != null) mid.addView(U.tv(this, value, 12.5f, U.sub, 0), U.lp(U.WRAP, U.WRAP, 2, 0));
        r.addView(mid, U.weight(1));
        if (trailing != null) r.addView(trailing);
        else if (l != null) r.addView(U.icon(this, U.Icon.CHEV_END, U.alpha(U.sub, 0.7f), 18));
        if (l != null) {
            r.setBackground(U.press(U.round(0, 18), 18));
            r.setOnClickListener(l);
        }
        r.setTag(t);
        g.addView(r);
        return r;
    }

    private void switchItem(LinearLayout g, String emoji, String title, String sub, boolean on, CompoundButton.OnCheckedChangeListener l) {
        final Switch sw = new Switch(this);
        sw.setChecked(on);
        sw.setOnCheckedChangeListener(l);
        View row = item(g, emoji, title, sub, sw, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.toggle();
            }
        });
        row.setContentDescription(title);
    }

    private View accentPicker() {
        LinearLayout c = U.col(this);
        c.setPadding(U.dp(14), U.dp(12), U.dp(14), U.dp(14));
        LinearLayout top = U.row(this);
        top.addView(iconBox("🎨"));
        TextView t = U.tv(this, getString(R.string.accent), 15, U.text, 1);
        t.setPadding(U.dp(12), 0, 0, 0);
        top.addView(t);
        c.addView(top);
        LinearLayout dots = U.row(this);
        dots.setPadding(U.dp(50), 0, 0, 0);
        int sel = Prefs.accent(this);
        for (int i = 0; i < U.ACCENTS.length; i++) {
            final int idx = i;
            FrameLayout f = new FrameLayout(this);
            View d = new View(this);
            d.setBackground(U.oval(U.ACCENTS[i]));
            int s = U.dp(30);
            f.addView(d, new FrameLayout.LayoutParams(s, s, Gravity.CENTER));
            if (i == sel) {
                View ring = new View(this);
                ring.setBackground(U.strokeOval(U.ACCENTS[i]));
                f.addView(ring, new FrameLayout.LayoutParams(U.dp(38), U.dp(38), Gravity.CENTER));
                ImageView ck = new ImageView(this);
                ck.setImageDrawable(new U.Icon(U.Icon.CHECK, Color.WHITE));
                f.addView(ck, new FrameLayout.LayoutParams(U.dp(18), U.dp(18), Gravity.CENTER));
            }
            f.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Prefs.setAccent(MainActivity.this, idx);
                    recreate();
                }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, U.dp(40), 1f);
            dots.addView(f, p);
        }
        c.addView(dots, U.lp(U.MATCH, U.WRAP, 10, 0));
        return c;
    }

    private void choose(String title, String[] items, int sel, final IntCb cb) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(items, sel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        d.dismiss();
                        cb.on(which);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void askBudget() {
        final EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setHint(R.string.budget_hint);
        e.setTypeface(U.MED);
        e.setText(U.editable(Prefs.budget(this)));
        FrameLayout wrap = new FrameLayout(this);
        wrap.setPadding(U.dp(22), U.dp(8), U.dp(22), 0);
        wrap.addView(e);
        new AlertDialog.Builder(this)
                .setTitle(R.string.month_budget)
                .setMessage(R.string.budget_msg)
                .setView(wrap)
                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        long v = U.parseAmount(e.getText().toString());
                        if (v < 0) {
                            toast(getString(R.string.err_amount_invalid));
                            return;
                        }
                        Prefs.setBudget(MainActivity.this, v);
                        refresh();
                    }
                })
                .setNeutralButton(R.string.remove, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Prefs.setBudget(MainActivity.this, 0);
                        refresh();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void askWipe() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.wipe_q)
                .setMessage(R.string.wipe_msg)
                .setPositiveButton(R.string.wipe_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Db.get(MainActivity.this).wipe();
                        Prefs.setBudget(MainActivity.this, 0);
                        toast(getString(R.string.wiped));
                        refresh();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_PIN || req == REQ_PIN_CHANGE) {
            if (res == RESULT_OK) toast(getString(R.string.pin_saved));
            refresh();
            return;
        }
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        try {
            if (req == REQ_EXPORT) {
                int n = Backup.exportJson(this, uri);
                toast(getString(R.string.export_done, U.plain(this, n)));
            } else if (req == REQ_CSV) {
                int n = Backup.exportCsv(this, uri);
                toast(getString(R.string.export_done, U.plain(this, n)));
            } else if (req == REQ_IMPORT) {
                final Backup.Parsed p = Backup.parse(this, uri);
                new AlertDialog.Builder(this)
                        .setTitle(R.string.import_q)
                        .setMessage(getString(R.string.import_msg, U.plain(this, p.txns.size())))
                        .setPositiveButton(R.string.import_confirm, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                Db.get(MainActivity.this).replaceAll(p.cats, p.txns);
                                toast(getString(R.string.import_done));
                                refresh();
                            }
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        } catch (Exception e) {
            toast(getString(req == REQ_IMPORT ? R.string.err_import : R.string.err_generic));
        }
    }
}
