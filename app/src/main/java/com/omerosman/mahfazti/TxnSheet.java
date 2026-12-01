package com.omerosman.mahfazti;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/** Bottom sheet for adding / editing a transaction. */
public class TxnSheet extends Dialog {
    private final BaseActivity a;
    private final Db.Txn txn;
    private final boolean editing;
    private final Runnable onDone;
    private int type;
    private long catId;
    private final Calendar date = Calendar.getInstance();

    private LinearLayout catGrid;
    private TextView[] segBtns;
    private EditText amount, note;
    private TextView dateBtn, amountHint;
    private TextView saveBtn;

    public TxnSheet(BaseActivity a, Db.Txn existing, Runnable onDone) {
        super(a);
        this.a = a;
        this.onDone = onDone;
        this.editing = existing != null;
        if (existing == null) {
            txn = new Db.Txn();
            txn.type = Prefs.defType(a);
            txn.ts = System.currentTimeMillis();
        } else {
            txn = existing;
        }
        type = txn.type;
        catId = txn.catId;
        date.setTimeInMillis(txn.ts);
        build();
    }

    private void build() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        final LinearLayout sheet = U.col(a);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(U.surface);
        float r = U.dp(28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(bg);
        sheet.setPadding(U.dp(20), U.dp(10), U.dp(20), U.dp(16));

        View handle = new View(a);
        handle.setBackground(U.round(U.line, 3));
        LinearLayout.LayoutParams hp = U.lp(U.dp(42), U.dp(5));
        hp.gravity = Gravity.CENTER_HORIZONTAL;
        hp.bottomMargin = U.dp(14);
        sheet.addView(handle, hp);

        TextView title = U.tv(a, a.getString(editing ? R.string.edit_txn : R.string.add_txn), 19, U.text, 2);
        sheet.addView(title);

        // type segmented
        LinearLayout seg = U.row(a);
        seg.setBackground(U.round(U.field, 16));
        seg.setPadding(U.dp(4), U.dp(4), U.dp(4), U.dp(4));
        segBtns = new TextView[2];
        int[] order = {Db.EXPENSE, Db.INCOME};
        for (int k = 0; k < 2; k++) {
            final int t = order[k];
            TextView b = U.tv(a, a.getString(t == Db.EXPENSE ? R.string.expense : R.string.income), 15, U.sub, 1);
            b.setGravity(Gravity.CENTER);
            b.setPadding(0, U.dp(10), 0, U.dp(10));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (type != t) {
                        type = t;
                        catId = 0;
                        refreshType();
                    }
                }
            });
            segBtns[t] = b;
            seg.addView(b, U.weight(1));
        }
        sheet.addView(seg, U.lp(U.MATCH, U.WRAP, 14, 0));

        // amount
        amount = new EditText(a);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amount.setTextSize(34);
        amount.setTypeface(U.BOLD);
        amount.setGravity(Gravity.CENTER);
        amount.setHint(U.plain(a, 0));
        amount.setHintTextColor(U.alpha(U.sub, 0.5f));
        amount.setBackground(null);
        amount.setFilters(new InputFilter[]{new InputFilter.LengthFilter(14)});
        amount.setText(U.editable(txn.amount));
        amount.setTextDirection(View.TEXT_DIRECTION_LTR);
        sheet.addView(amount, U.lp(U.MATCH, U.WRAP, 10, 0));
        amountHint = U.tv(a, Prefs.currencyName(a, Prefs.currencyRow(a)), 13, U.sub, 0);
        amountHint.setGravity(Gravity.CENTER);
        sheet.addView(amountHint, U.lp(U.MATCH, U.WRAP));

        // categories
        TextView ct = U.tv(a, a.getString(R.string.category), 14, U.sub, 1);
        sheet.addView(ct, U.lp(U.MATCH, U.WRAP, 16, 8));
        catGrid = U.col(a);
        sheet.addView(catGrid, U.lp(U.MATCH, U.WRAP));

        // date + note
        dateBtn = U.tv(a, "", 15, U.text, 1);
        dateBtn.setGravity(Gravity.CENTER_VERTICAL);
        dateBtn.setCompoundDrawablePadding(U.dp(10));
        U.Icon cal = new U.Icon(U.Icon.CAL, U.accent);
        cal.setBounds(0, 0, U.dp(20), U.dp(20));
        dateBtn.setCompoundDrawablesRelative(cal, null, null, null);
        dateBtn.setPadding(U.dp(16), 0, U.dp(16), 0);
        dateBtn.setBackground(U.press(U.round(U.field, 16), 16));
        dateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate();
            }
        });
        sheet.addView(dateBtn, U.lp(U.MATCH, U.dp(52), 16, 0));

        note = new EditText(a);
        note.setHint(R.string.note_hint);
        note.setTypeface(U.REG);
        note.setTextSize(15);
        note.setTextColor(U.text);
        note.setHintTextColor(U.sub);
        note.setSingleLine(true);
        note.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});
        note.setBackground(U.round(U.field, 16));
        note.setPadding(U.dp(16), 0, U.dp(16), 0);
        note.setText(txn.note == null ? "" : txn.note);
        sheet.addView(note, U.lp(U.MATCH, U.dp(52), 10, 0));

        // buttons
        LinearLayout btns = U.row(a);
        if (editing) {
            TextView del = U.tv(a, a.getString(R.string.delete), 16, U.expense, 2);
            del.setGravity(Gravity.CENTER);
            del.setBackground(U.press(U.stroke(U.surface, U.alpha(U.expense, 0.45f), 1.4f, 18), 18));
            del.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmDelete();
                }
            });
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(0, U.dp(56), 1f);
            dp.setMarginEnd(U.dp(10));
            btns.addView(del, dp);
        }
        saveBtn = U.tv(a, a.getString(R.string.save), 17, Color.WHITE, 2);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
        btns.addView(saveBtn, new LinearLayout.LayoutParams(0, U.dp(56), 2f));
        sheet.addView(btns, U.lp(U.MATCH, U.WRAP, 20, 0));

        final ScrollView sv = new ScrollView(a);
        sv.setFillViewport(false);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(sheet);
        final int padB = sheet.getPaddingBottom();
        sv.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(), sheet.getPaddingRight(),
                        padB + in.getSystemWindowInsetBottom());
                return in.consumeSystemWindowInsets();
            }
        });
        setContentView(sv);

        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setWindowAnimations(android.R.style.Animation_InputMethod);
            w.setDimAmount(0.45f);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | (editing ? WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    : WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE));
        }
        if (!editing) amount.requestFocus();
        refreshType();
        refreshDate();
    }

    private void refreshType() {
        for (int t = 0; t < 2; t++) {
            boolean sel = t == type;
            int col = t == Db.INCOME ? U.income : U.expense;
            segBtns[t].setBackground(sel ? U.round(U.surface, 13) : null);
            segBtns[t].setTextColor(sel ? col : U.sub);
            segBtns[t].setElevation(sel ? U.dp(1) : 0);
        }
        int c = type == Db.INCOME ? U.income : U.expense;
        amount.setTextColor(c);
        saveBtn.setBackground(U.press(U.round(U.accent, 18), 18));
        buildCats();
    }

    private void buildCats() {
        catGrid.removeAllViews();
        List<Db.Cat> list = Db.get(a).cats(type);
        // keep an archived category visible when editing an old entry
        if (catId > 0) {
            boolean found = false;
            for (Db.Cat k : list) if (k.id == catId) found = true;
            if (!found) {
                Db.Cat k = Db.get(a).catMap().get(catId);
                if (k != null && k.type == type) list.add(0, k);
                else catId = 0;
            }
        }
        if (catId == 0 && !list.isEmpty()) catId = list.get(0).id;
        final int perRow = 4;
        LinearLayout row = null;
        for (int i = 0; i < list.size(); i++) {
            if (i % perRow == 0) {
                row = U.row(a);
                row.setGravity(Gravity.TOP);
                catGrid.addView(row, U.lp(U.MATCH, U.WRAP, 0, 6));
            }
            final Db.Cat k = list.get(i);
            boolean sel = k.id == catId;
            LinearLayout cell = U.col(a);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(U.dp(2), U.dp(8), U.dp(2), U.dp(6));
            cell.setBackground(U.press(sel ? U.stroke(U.alpha(k.color, 0.10f), k.color, 1.5f, 16)
                    : U.round(0x00000000, 16), 16));
            TextView e = U.emojiCircle(a, k.emoji, k.color, 44);
            cell.addView(e);
            TextView n = U.tv(a, k.label(a), 12, sel ? U.text : U.sub, sel ? 2 : 0);
            n.setGravity(Gravity.CENTER);
            n.setMaxLines(1);
            n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            cell.addView(n, U.lp(U.MATCH, U.WRAP, 4, 0));
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    catId = k.id;
                    buildCats();
                }
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, U.WRAP, 1f);
            cp.setMargins(U.dp(3), 0, U.dp(3), 0);
            row.addView(cell, cp);
        }
        if (row != null) {
            int rem = (perRow - list.size() % perRow) % perRow;
            for (int i = 0; i < rem; i++) {
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, 1, 1f);
                cp.setMargins(U.dp(3), 0, U.dp(3), 0);
                row.addView(new View(a), cp);
            }
        }
    }

    private void refreshDate() {
        Calendar today = Calendar.getInstance();
        String d = new SimpleDateFormat("EEEE، d MMMM yyyy".replace("،", Prefs.isAr(a) ? "،" : ","), U.fmtLocale(a))
                .format(new Date(date.getTimeInMillis()));
        if (same(date, today)) d = a.getString(R.string.today) + " — " + d;
        dateBtn.setText(d);
    }

    static boolean same(Calendar x, Calendar y) {
        return x.get(Calendar.YEAR) == y.get(Calendar.YEAR) && x.get(Calendar.DAY_OF_YEAR) == y.get(Calendar.DAY_OF_YEAR);
    }

    private void pickDate() {
        DatePickerDialog d = new DatePickerDialog(a, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int y, int m, int day) {
                date.set(y, m, day);
                refreshDate();
            }
        }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMaxDate(System.currentTimeMillis() + 366L * 24 * 3600 * 1000);
        d.show();
    }

    private void save() {
        long v = U.parseAmount(amount.getText().toString());
        if (v <= 0) {
            amount.setError(a.getString(v < 0 ? R.string.err_amount_invalid : R.string.err_amount));
            amount.requestFocus();
            return;
        }
        if (catId <= 0) {
            a.toast(a.getString(R.string.err_category));
            return;
        }
        txn.amount = v;
        txn.type = type;
        txn.catId = catId;
        txn.ts = date.getTimeInMillis();
        String n = note.getText().toString().trim();
        txn.note = n.isEmpty() ? null : n;
        Db.get(a).saveTxn(txn);
        dismiss();
        if (onDone != null) onDone.run();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(a)
                .setTitle(R.string.delete_txn_q)
                .setMessage(R.string.cannot_undo)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        Db.get(a).deleteTxn(txn.id);
                        dismiss();
                        if (onDone != null) onDone.run();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
