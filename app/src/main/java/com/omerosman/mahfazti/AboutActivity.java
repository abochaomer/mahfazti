package com.omerosman.mahfazti;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** About screen with designer credit and privacy statement. */
public class AboutActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout col = U.col(this);
        col.addView(topBar(getString(R.string.about)));
        LinearLayout body = U.col(this);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(U.dp(20), U.dp(8), U.dp(20), U.dp(30));

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        icon.setElevation(U.dp(6));
        body.addView(icon, U.lp(U.dp(96), U.dp(96)));
        TextView name = U.tv(this, getString(R.string.app_name), 26, U.text, 2);
        name.setGravity(Gravity.CENTER);
        body.addView(name, U.lp(U.WRAP, U.WRAP, 14, 0));
        TextView ver = U.tv(this, getString(R.string.version_label, BuildInfo.version(this)), 13, U.sub, 0);
        body.addView(ver);
        TextView tag = U.tv(this, getString(R.string.about_tagline), 15, U.sub, 0);
        tag.setGravity(Gravity.CENTER);
        tag.setLineSpacing(0, 1.2f);
        body.addView(tag, U.lp(U.MATCH, U.WRAP, 12, 0));

        // designer card
        LinearLayout dc = U.col(this);
        dc.setBackground(new U.CardBg(U.accent, U.accentDeep, 24));
        dc.setElevation(U.dp(4));
        dc.setGravity(Gravity.CENTER_HORIZONTAL);
        dc.setPadding(U.dp(20), U.dp(22), U.dp(20), U.dp(22));
        dc.addView(U.tv(this, getString(R.string.design_dev), 14, U.alpha(Color.WHITE, 0.85f), 1));
        TextView dn = U.tv(this, getString(R.string.designer_name), 28, Color.WHITE, 2);
        dn.setGravity(Gravity.CENTER);
        dc.addView(dn, U.lp(U.WRAP, U.WRAP, 6, 0));
        TextView dn2 = U.tv(this, "Omer Osman", 14, U.alpha(Color.WHITE, 0.8f), 1);
        dc.addView(dn2, U.lp(U.WRAP, U.WRAP, 2, 0));
        body.addView(dc, U.lp(U.MATCH, U.WRAP, 22, 0));

        // features
        LinearLayout fc = U.card(this);
        fc.setPadding(U.dp(18), U.dp(16), U.dp(18), U.dp(12));
        fc.addView(U.tv(this, getString(R.string.features), 16, U.text, 2));
        int[] feats = {R.string.f1, R.string.f2, R.string.f3, R.string.f4, R.string.f5, R.string.f6};
        for (int f : feats) {
            LinearLayout r = U.row(this);
            r.setGravity(Gravity.TOP);
            ImageView ck = U.icon(this, U.Icon.CHECK, U.accent, 18);
            r.addView(ck);
            TextView t = U.tv(this, getString(f), 14, U.text, 0);
            t.setPadding(U.dp(10), 0, 0, 0);
            r.addView(t, U.weight(1));
            fc.addView(r, U.lp(U.MATCH, U.WRAP, 10, 0));
        }
        body.addView(fc, U.lp(U.MATCH, U.WRAP, 14, 0));

        // privacy
        LinearLayout pc = U.card(this);
        pc.setPadding(U.dp(18), U.dp(16), U.dp(18), U.dp(16));
        pc.addView(U.tv(this, "🛡️  " + getString(R.string.privacy_title), 16, U.text, 2));
        TextView pt = U.tv(this, getString(R.string.privacy_body), 14, U.sub, 0);
        pt.setLineSpacing(0, 1.25f);
        pc.addView(pt, U.lp(U.MATCH, U.WRAP, 8, 0));
        body.addView(pc, U.lp(U.MATCH, U.WRAP, 14, 0));

        TextView fonts = U.tv(this, getString(R.string.credits), 12, U.sub, 0);
        fonts.setGravity(Gravity.CENTER);
        body.addView(fonts, U.lp(U.MATCH, U.WRAP, 20, 0));
        TextView cp = U.tv(this, getString(R.string.copyright), 12, U.sub, 1);
        cp.setGravity(Gravity.CENTER);
        body.addView(cp, U.lp(U.MATCH, U.WRAP, 6, 0));

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(body);
        col.addView(sv, new LinearLayout.LayoutParams(U.MATCH, 0, 1f));
        setRoot(col, null);
    }
}
