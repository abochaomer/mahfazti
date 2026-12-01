package com.omerosman.mahfazti;

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Backup / restore via the system file picker (no storage permission needed). */
public final class Backup {

    public static class Parsed {
        public List<Db.Cat> cats = new ArrayList<>();
        public List<Db.Txn> txns = new ArrayList<>();
    }

    public static int exportJson(Context c, Uri uri) throws Exception {
        Db db = Db.get(c);
        JSONObject root = new JSONObject();
        root.put("app", "mahfazti");
        root.put("format", 1);
        root.put("exported", System.currentTimeMillis());
        JSONArray cats = new JSONArray();
        for (Db.Cat k : db.allCats()) {
            JSONObject o = new JSONObject();
            o.put("id", k.id);
            if (k.key != null) o.put("key", k.key);
            if (k.name != null) o.put("name", k.name);
            o.put("emoji", k.emoji);
            o.put("color", k.color);
            o.put("type", k.type);
            o.put("archived", k.archived);
            o.put("sort", k.sort);
            cats.put(o);
        }
        root.put("categories", cats);
        JSONArray txns = new JSONArray();
        List<Db.Txn> all = db.allTxns();
        for (Db.Txn t : all) {
            JSONObject o = new JSONObject();
            o.put("id", t.id);
            o.put("type", t.type);
            o.put("amount", t.amount);
            o.put("cat", t.catId);
            if (t.note != null) o.put("note", t.note);
            o.put("ts", t.ts);
            o.put("created", t.created);
            txns.put(o);
        }
        root.put("transactions", txns);
        write(c, uri, root.toString(1).getBytes("UTF-8"), false);
        return all.size();
    }

    public static int exportCsv(Context c, Uri uri) throws Exception {
        Db db = Db.get(c);
        Map<Long, Db.Cat> cats = db.catMap();
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        StringBuilder b = new StringBuilder();
        b.append(c.getString(R.string.csv_header)).append("\r\n");
        List<Db.Txn> all = db.allTxns();
        for (Db.Txn t : all) {
            Db.Cat k = cats.get(t.catId);
            b.append(f.format(new Date(t.ts))).append(',')
                    .append(esc(c.getString(t.type == Db.INCOME ? R.string.income : R.string.expense))).append(',')
                    .append(esc(k != null ? k.label(c) : "")).append(',')
                    .append(java.math.BigDecimal.valueOf(t.type == Db.INCOME ? t.amount : -t.amount, 2).toPlainString()).append(',')
                    .append(esc(Prefs.currency(c))).append(',')
                    .append(esc(t.note == null ? "" : t.note)).append("\r\n");
        }
        write(c, uri, b.toString().getBytes("UTF-8"), true);
        return all.size();
    }

    private static String esc(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static void write(Context c, Uri uri, byte[] data, boolean bom) throws Exception {
        OutputStream os;
        try {
            os = c.getContentResolver().openOutputStream(uri, "wt");
        } catch (Exception e) {
            os = c.getContentResolver().openOutputStream(uri, "w");
        }
        if (os == null) throw new Exception("no stream");
        try {
            if (bom) os.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            os.write(data);
        } finally {
            os.close();
        }
    }

    public static Parsed parse(Context c, Uri uri) throws Exception {
        InputStream is = c.getContentResolver().openInputStream(uri);
        if (is == null) throw new Exception("no stream");
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            char[] buf = new char[8192];
            int n;
            while ((n = r.read(buf)) > 0) {
                sb.append(buf, 0, n);
                if (sb.length() > 30_000_000) throw new Exception("too big");
            }
        } finally {
            is.close();
        }
        JSONObject root = new JSONObject(sb.toString());
        if (!"mahfazti".equals(root.optString("app"))) throw new Exception("not ours");
        Parsed p = new Parsed();
        JSONArray cats = root.getJSONArray("categories");
        for (int i = 0; i < cats.length(); i++) {
            JSONObject o = cats.getJSONObject(i);
            Db.Cat k = new Db.Cat();
            k.id = o.getLong("id");
            k.key = o.has("key") ? o.getString("key") : null;
            k.name = o.has("name") ? o.getString("name") : null;
            k.emoji = o.optString("emoji", "📦");
            k.color = o.optInt("color", 0xFF64748B);
            k.type = o.getInt("type") == 0 ? 0 : 1;
            k.archived = o.optBoolean("archived", false);
            k.sort = o.optInt("sort", i);
            p.cats.add(k);
        }
        JSONArray txns = root.getJSONArray("transactions");
        for (int i = 0; i < txns.length(); i++) {
            JSONObject o = txns.getJSONObject(i);
            Db.Txn t = new Db.Txn();
            t.id = o.getLong("id");
            t.type = o.getInt("type") == 0 ? 0 : 1;
            t.amount = Math.abs(o.getLong("amount"));
            t.catId = o.getLong("cat");
            t.note = o.has("note") ? o.getString("note") : null;
            t.ts = o.getLong("ts");
            t.created = o.optLong("created", t.ts);
            p.txns.add(t);
        }
        if (p.cats.isEmpty()) throw new Exception("empty");
        return p;
    }
}
