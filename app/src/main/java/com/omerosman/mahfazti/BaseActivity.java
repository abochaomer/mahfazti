package com.omerosman.mahfazti;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;

/** Shared activity plumbing: language, theme, edge-to-edge, app lock, back handling. */
public class BaseActivity extends Activity {
    static int started = 0;
    static boolean unlocked = false;
    static boolean skipLock = false;
    static long bgSince = 0;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(wrap(base));
    }

    static Context wrap(Context base) {
        Locale l = new Locale(Prefs.effectiveLang(base));
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.setLocale(l);
        c.setLayoutDirection(l);
        return base.createConfigurationContext(c);
    }

    @Override
    protected void onCreate(Bundle b) {
        U.init(this);
        U.palette(this);
        int theme = getResources().getIdentifier("Mz_" + U.ACCENT_KEYS[Math.max(0, Math.min(6, Prefs.accent(this)))]
                + (U.dark ? "_Dark" : "_Light"), "style", getPackageName());
        if (theme != 0) setTheme(theme);
        super.onCreate(b);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(Color.TRANSPARENT);
        int f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!U.dark) {
            f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) f |= 0x10; // LIGHT_NAVIGATION_BAR
        }
        if (Build.VERSION.SDK_INT >= 26 || U.dark) w.setNavigationBarColor(Color.TRANSPARENT);
        else w.setNavigationBarColor(0xFF000000);
        w.getDecorView().setSystemUiVisibility(f);
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Window.class.getMethod("setNavigationBarContrastEnforced", boolean.class).invoke(w, false);
            } catch (Throwable ignored) { }
        }
        w.getDecorView().setBackgroundColor(U.bg);
        if (Prefs.secure(this)) w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (started == 0) {
            long away = SystemClock.elapsedRealtime() - bgSince;
            if (!skipLock && (bgSince == 0 || away > 1500)) unlocked = false;
            skipLock = false;
        }
        started++;
    }

    @Override
    protected void onStop() {
        super.onStop();
        started--;
        if (started <= 0) {
            started = 0;
            bgSince = SystemClock.elapsedRealtime();
            if (isChangingConfigurations()) skipLock = true;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!(this instanceof LockActivity) && Prefs.lockOn(this) && !unlocked) {
            Intent i = new Intent(this, LockActivity.class);
            i.putExtra("mode", "unlock");
            startActivity(i);
            overridePendingTransition(0, 0);
        }
    }

    /** Launch another app's screen (file picker) without re-locking on return. */
    protected void startExternal(Intent i, int req) {
        skipLock = true;
        try {
            startActivityForResult(i, req);
        } catch (Exception e) {
            skipLock = false;
            toast(getString(R.string.err_generic));
        }
    }

    /** Sets content and pads it for status/navigation bars (edge-to-edge). */
    protected void setRoot(final View root, final View bottomView) {
        setContentView(root);
        final int baseBottom = bottomView == null ? 0 : bottomView.getPaddingBottom();
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                int bottom = in.getSystemWindowInsetBottom();
                v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                        in.getSystemWindowInsetRight(), bottomView == null ? bottom : 0);
                if (bottomView != null)
                    bottomView.setPadding(bottomView.getPaddingLeft(), bottomView.getPaddingTop(),
                            bottomView.getPaddingRight(), baseBottom + bottom);
                return in.consumeSystemWindowInsets();
            }
        });
        root.requestApplyInsets();
    }

    protected LinearLayout topBar(String title) {
        LinearLayout bar = U.row(this);
        bar.setPadding(U.dp(12), U.dp(8), U.dp(20), U.dp(8));
        bar.addView(U.circleBtn(this, U.Icon.BACK, U.surface, U.text, 44, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        }));
        TextView t = U.tv(this, title, 20, U.text, 2);
        t.setPadding(U.dp(12), 0, 0, 0);
        t.setGravity(Gravity.START);
        bar.addView(t);
        return bar;
    }

    protected void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    // ---------- predictive back (Android 13+) via reflection; we compile against an older SDK ----------
    protected Object registerBack(final Runnable r) {
        if (Build.VERSION.SDK_INT < 33) return null;
        try {
            Class<?> cbCls = Class.forName("android.window.OnBackInvokedCallback");
            Object cb = Proxy.newProxyInstance(cbCls.getClassLoader(), new Class<?>[]{cbCls}, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method m, Object[] args) {
                    String n = m.getName();
                    if ("onBackInvoked".equals(n)) {
                        r.run();
                        return null;
                    }
                    if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                    if ("equals".equals(n)) return args != null && proxy == args[0];
                    if ("toString".equals(n)) return "MzBack";
                    return null;
                }
            });
            Object disp = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(this);
            disp.getClass().getMethod("registerOnBackInvokedCallback", int.class, cbCls).invoke(disp, 0, cb);
            return cb;
        } catch (Throwable t) {
            return null;
        }
    }

    protected void unregisterBack(Object cb) {
        if (cb == null || Build.VERSION.SDK_INT < 33) return;
        try {
            Class<?> cbCls = Class.forName("android.window.OnBackInvokedCallback");
            Object disp = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(this);
            disp.getClass().getMethod("unregisterOnBackInvokedCallback", cbCls).invoke(disp, cb);
        } catch (Throwable ignored) { }
    }
}
