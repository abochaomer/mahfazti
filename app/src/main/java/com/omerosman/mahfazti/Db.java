package com.omerosman.mahfazti;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Local SQLite storage. Nothing ever leaves the device. */
public class Db extends SQLiteOpenHelper {
    public static final int INCOME = 0, EXPENSE = 1;

    private static Db inst;

    public static synchronized Db get(Context c) {
        if (inst == null) inst = new Db(c.getApplicationContext());
        return inst;
    }

    private Db(Context c) {
        super(c, "mahfazti.db", null, 1);
    }

    // key, emoji, colour, type
    static final Object[][] DEFAULTS = {
            {"food", "🍔", 0xFFF97316, EXPENSE},
            {"groceries", "🛒", 0xFF22C55E, EXPENSE},
            {"transport", "🚗", 0xFF3B82F6, EXPENSE},
            {"bills", "💡", 0xFFEAB308, EXPENSE},
            {"rent", "🏠", 0xFF8B5CF6, EXPENSE},
            {"health", "💊", 0xFFEF4444, EXPENSE},
            {"education", "📚", 0xFF6366F1, EXPENSE},
            {"shopping", "🛍️", 0xFFEC4899, EXPENSE},
            {"fun", "🎮", 0xFF14B8A6, EXPENSE},
            {"family", "👨‍👩‍👧", 0xFFF59E0B, EXPENSE},
            {"gifts", "🎁", 0xFFD946EF, EXPENSE},
            {"other", "📦", 0xFF64748B, EXPENSE},
            {"salary", "💼", 0xFF16A34A, INCOME},
            {"business", "🏪", 0xFF0D9488, INCOME},
            {"freelance", "💻", 0xFF2563EB, INCOME},
            {"invest", "📈", 0xFF7C3AED, INCOME},
            {"gift_in", "🎁", 0xFFDB2777, INCOME},
            {"other_in", "💰", 0xFFCA8A04, INCOME},
    };

    @Override
    public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE cats(id INTEGER PRIMARY KEY AUTOINCREMENT, ckey TEXT, name TEXT, emoji TEXT, color INTEGER, type INTEGER, archived INTEGER DEFAULT 0, sort INTEGER DEFAULT 0)");
        d.execSQL("CREATE TABLE txns(id INTEGER PRIMARY KEY AUTOINCREMENT, type INTEGER, amount INTEGER, cat_id INTEGER, note TEXT, ts INTEGER, created INTEGER)");
        d.execSQL("CREATE INDEX ix_ts ON txns(ts)");
        seed(d);
    }

    private void seed(SQLiteDatabase d) {
        int i = 0;
        for (Object[] o : DEFAULTS) {
            ContentValues v = new ContentValues();
            v.put("ckey", (String) o[0]);
            v.put("emoji", (String) o[1]);
            v.put("color", (Integer) o[2]);
            v.put("type", (Integer) o[3]);
            v.put("sort", i++);
            d.insert("cats", null, v);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase d, int o, int n) { }

    // ---------------- models ----------------
    public static class Cat {
        public long id;
        public String key, name, emoji;
        public int color, type, sort;
        public boolean archived;

        public String label(Context c) {
            if (key != null) {
                int r = c.getResources().getIdentifier("cat_" + key, "string", c.getPackageName());
                if (r != 0) return c.getString(r);
            }
            return name == null ? "" : name;
        }
    }

    public static class Txn {
        public long id, amount, catId, ts, created;
        public int type;
        public String note;
    }

    // ---------------- categories ----------------
    private static Cat readCat(Cursor c) {
        Cat k = new Cat();
        k.id = c.getLong(0);
        k.key = c.isNull(1) ? null : c.getString(1);
        k.name = c.getString(2);
        k.emoji = c.getString(3);
        k.color = c.getInt(4);
        k.type = c.getInt(5);
        k.archived = c.getInt(6) != 0;
        k.sort = c.getInt(7);
        return k;
    }

    private static final String CAT_COLS = "id, ckey, name, emoji, color, type, archived, sort";

    public List<Cat> cats(int type) {
        List<Cat> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT " + CAT_COLS + " FROM cats WHERE type=? AND archived=0 ORDER BY sort, id",
                new String[]{String.valueOf(type)});
        try {
            while (c.moveToNext()) out.add(readCat(c));
        } finally {
            c.close();
        }
        return out;
    }

    public List<Cat> allCats() {
        List<Cat> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT " + CAT_COLS + " FROM cats ORDER BY id", null);
        try {
            while (c.moveToNext()) out.add(readCat(c));
        } finally {
            c.close();
        }
        return out;
    }

    public Map<Long, Cat> catMap() {
        Map<Long, Cat> m = new HashMap<>();
        for (Cat k : allCats()) m.put(k.id, k);
        return m;
    }

    public long saveCat(Cat k) {
        ContentValues v = new ContentValues();
        v.put("ckey", k.key);
        v.put("name", k.name);
        v.put("emoji", k.emoji);
        v.put("color", k.color);
        v.put("type", k.type);
        v.put("archived", k.archived ? 1 : 0);
        SQLiteDatabase d = getWritableDatabase();
        if (k.id > 0) {
            d.update("cats", v, "id=?", new String[]{String.valueOf(k.id)});
            return k.id;
        }
        Cursor c = d.rawQuery("SELECT COALESCE(MAX(sort),0)+1 FROM cats", null);
        try {
            if (c.moveToFirst()) v.put("sort", c.getInt(0));
        } finally {
            c.close();
        }
        k.id = d.insert("cats", null, v);
        return k.id;
    }

    public void archiveCat(long id) {
        ContentValues v = new ContentValues();
        v.put("archived", 1);
        getWritableDatabase().update("cats", v, "id=?", new String[]{String.valueOf(id)});
    }

    public int catUsage(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM txns WHERE cat_id=?", new String[]{String.valueOf(id)});
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    // ---------------- transactions ----------------
    private static Txn readTxn(Cursor c) {
        Txn t = new Txn();
        t.id = c.getLong(0);
        t.type = c.getInt(1);
        t.amount = c.getLong(2);
        t.catId = c.getLong(3);
        t.note = c.getString(4);
        t.ts = c.getLong(5);
        t.created = c.getLong(6);
        return t;
    }

    private static final String TXN_COLS = "id, type, amount, cat_id, note, ts, created";

    public long saveTxn(Txn t) {
        ContentValues v = new ContentValues();
        v.put("type", t.type);
        v.put("amount", t.amount);
        v.put("cat_id", t.catId);
        v.put("note", t.note);
        v.put("ts", t.ts);
        SQLiteDatabase d = getWritableDatabase();
        if (t.id > 0) {
            d.update("txns", v, "id=?", new String[]{String.valueOf(t.id)});
            return t.id;
        }
        v.put("created", System.currentTimeMillis());
        t.id = d.insert("txns", null, v);
        return t.id;
    }

    public void deleteTxn(long id) {
        getWritableDatabase().delete("txns", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Txn> txns(long from, long to, int type) {
        List<Txn> out = new ArrayList<>();
        String q = "SELECT " + TXN_COLS + " FROM txns WHERE ts>=? AND ts<?" + (type >= 0 ? " AND type=" + type : "")
                + " ORDER BY ts DESC, id DESC";
        Cursor c = getReadableDatabase().rawQuery(q, new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) out.add(readTxn(c));
        } finally {
            c.close();
        }
        return out;
    }

    public List<Txn> allTxns() {
        return txns(Long.MIN_VALUE, Long.MAX_VALUE, -1);
    }

    /** {income, expense} */
    public long[] totals(long from, long to) {
        long[] r = new long[2];
        Cursor c = getReadableDatabase().rawQuery("SELECT type, SUM(amount) FROM txns WHERE ts>=? AND ts<? GROUP BY type",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                int t = c.getInt(0);
                if (t == 0 || t == 1) r[t] = c.getLong(1);
            }
        } finally {
            c.close();
        }
        return r;
    }

    public long balance() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(CASE type WHEN 0 THEN amount ELSE -amount END),0) FROM txns", null);
        try {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } finally {
            c.close();
        }
    }

    public long count() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM txns", null);
        try {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } finally {
            c.close();
        }
    }

    /** list of {catId, sum} ordered by sum desc */
    public List<long[]> byCat(long from, long to, int type) {
        List<long[]> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT cat_id, SUM(amount) s FROM txns WHERE ts>=? AND ts<? AND type=? GROUP BY cat_id ORDER BY s DESC",
                new String[]{String.valueOf(from), String.valueOf(to), String.valueOf(type)});
        try {
            while (c.moveToNext()) out.add(new long[]{c.getLong(0), c.getLong(1)});
        } finally {
            c.close();
        }
        return out;
    }

    // ---------------- bulk ----------------
    public void wipe() {
        SQLiteDatabase d = getWritableDatabase();
        d.beginTransaction();
        try {
            d.delete("txns", null, null);
            d.delete("cats", null, null);
            d.execSQL("DELETE FROM sqlite_sequence");
            seed(d);
            d.setTransactionSuccessful();
        } finally {
            d.endTransaction();
        }
    }

    public void replaceAll(List<Cat> cats, List<Txn> txns) {
        SQLiteDatabase d = getWritableDatabase();
        d.beginTransaction();
        try {
            d.delete("txns", null, null);
            d.delete("cats", null, null);
            for (Cat k : cats) {
                ContentValues v = new ContentValues();
                v.put("id", k.id);
                v.put("ckey", k.key);
                v.put("name", k.name);
                v.put("emoji", k.emoji);
                v.put("color", k.color);
                v.put("type", k.type);
                v.put("archived", k.archived ? 1 : 0);
                v.put("sort", k.sort);
                d.insert("cats", null, v);
            }
            for (Txn t : txns) {
                ContentValues v = new ContentValues();
                v.put("id", t.id);
                v.put("type", t.type);
                v.put("amount", t.amount);
                v.put("cat_id", t.catId);
                v.put("note", t.note);
                v.put("ts", t.ts);
                v.put("created", t.created);
                d.insert("txns", null, v);
            }
            d.setTransactionSuccessful();
        } finally {
            d.endTransaction();
        }
    }
}
