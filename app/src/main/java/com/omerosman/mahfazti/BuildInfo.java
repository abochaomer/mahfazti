package com.omerosman.mahfazti;

import android.content.Context;

public final class BuildInfo {
    public static String version(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "1.0";
        }
    }
}
