package com.omerosman.mahfazti;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import java.security.MessageDigest;
import java.util.Locale;

/** Local settings (SharedPreferences). */
public final class Prefs {
    // code, Arabic symbol, English symbol, Arabic name, English name
    public static final String[][] CURRENCIES = {
            {"SAR", "ر.س", "SAR", "ريال سعودي", "Saudi Riyal"},
            {"SDG", "ج.س", "SDG", "جنيه سوداني", "Sudanese Pound"},
            {"AED", "د.إ", "AED", "درهم إماراتي", "UAE Dirham"},
            {"KWD", "د.ك", "KWD", "دينار كويتي", "Kuwaiti Dinar"},
            {"QAR", "ر.ق", "QAR", "ريال قطري", "Qatari Riyal"},
            {"BHD", "د.ب", "BHD", "دينار بحريني", "Bahraini Dinar"},
            {"OMR", "ر.ع", "OMR", "ريال عماني", "Omani Rial"},
            {"EGP", "ج.م", "EGP", "جنيه مصري", "Egyptian Pound"},
            {"JOD", "د.أ", "JOD", "دينار أردني", "Jordanian Dinar"},
            {"USD", "$", "$", "دولار أمريكي", "US Dollar"},
            {"EUR", "€", "€", "يورو", "Euro"},
            {"GBP", "£", "£", "جنيه إسترليني", "British Pound"},
    };

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    public static int theme(Context c) { return sp(c).getInt("theme", 0); }
    public static void setTheme(Context c, int v) { sp(c).edit().putInt("theme", v).apply(); }

    public static int accent(Context c) { return sp(c).getInt("accent", 0); }
    public static void setAccent(Context c, int v) { sp(c).edit().putInt("accent", v).apply(); }

    /** 0 = system, 1 = Arabic, 2 = English */
    public static int lang(Context c) { return sp(c).getInt("lang", 0); }
    public static void setLang(Context c, int v) { sp(c).edit().putInt("lang", v).apply(); }

    public static String effectiveLang(Context c) {
        int l = lang(c);
        if (l == 1) return "ar";
        if (l == 2) return "en";
        Locale sys = Resources.getSystem().getConfiguration().locale;
        return sys != null && "ar".equals(sys.getLanguage()) ? "ar" : "en";
    }

    public static boolean isAr(Context c) { return "ar".equals(effectiveLang(c)); }

    public static String currency(Context c) { return sp(c).getString("currency", "SAR"); }
    public static void setCurrency(Context c, String v) { sp(c).edit().putString("currency", v).apply(); }

    public static String[] currencyRow(Context c) {
        String code = currency(c);
        for (String[] r : CURRENCIES) if (r[0].equals(code)) return r;
        return CURRENCIES[0];
    }

    public static String currencySymbol(Context c) {
        return currencyRow(c)[isAr(c) ? 1 : 2];
    }

    public static String currencyName(Context c, String[] r) {
        return isAr(c) ? r[3] : r[4];
    }

    public static boolean decimals(Context c) { return sp(c).getBoolean("decimals", true); }
    public static void setDecimals(Context c, boolean v) { sp(c).edit().putBoolean("decimals", v).apply(); }

    /** 0 = Latin digits 123, 1 = Arabic-Indic ١٢٣ */
    public static int digits(Context c) { return sp(c).getInt("digits", 0); }
    public static void setDigits(Context c, int v) { sp(c).edit().putInt("digits", v).apply(); }

    public static long budget(Context c) { return sp(c).getLong("budget", 0); }
    public static void setBudget(Context c, long v) { sp(c).edit().putLong("budget", v).apply(); }

    public static boolean hidden(Context c) { return sp(c).getBoolean("hide", false); }
    public static void setHidden(Context c, boolean v) { sp(c).edit().putBoolean("hide", v).apply(); }

    public static boolean secure(Context c) { return sp(c).getBoolean("secure", false); }
    public static void setSecure(Context c, boolean v) { sp(c).edit().putBoolean("secure", v).apply(); }

    /** default type for new entries: 1 = expense, 0 = income */
    public static int defType(Context c) { return sp(c).getInt("deftype", 1); }
    public static void setDefType(Context c, int v) { sp(c).edit().putInt("deftype", v).apply(); }

    public static boolean confirmDelete(Context c) { return sp(c).getBoolean("confirmdel", true); }
    public static void setConfirmDelete(Context c, boolean v) { sp(c).edit().putBoolean("confirmdel", v).apply(); }

    public static boolean lockOn(Context c) { return sp(c).getBoolean("lock", false) && pinHash(c) != null; }
    public static String pinHash(Context c) { return sp(c).getString("pin", null); }

    public static void setPin(Context c, String pin) {
        if (pin == null) sp(c).edit().remove("pin").putBoolean("lock", false).apply();
        else sp(c).edit().putString("pin", hash(pin)).putBoolean("lock", true).apply();
    }

    public static boolean checkPin(Context c, String pin) {
        String h = pinHash(c);
        return h != null && h.equals(hash(pin));
    }

    private static String hash(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(("mahfazti:" + s).getBytes("UTF-8"));
            StringBuilder b = new StringBuilder();
            for (byte x : d) b.append(String.format(Locale.US, "%02x", x));
            return b.toString();
        } catch (Exception e) {
            return s;
        }
    }
}
