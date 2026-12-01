package com.mano.pack;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06121A"), CARD = Color.parseColor("#102536"), ACC = Color.parseColor("#38BDF8"),
            TXT = Color.parseColor("#EAF6FD"), SUB = Color.parseColor("#8DAABF"), GRN = Color.parseColor("#4ADE80"), DEEP = Color.parseColor("#0C3A57");
    static final String[] NAMES = {"✈️ سفر عادي", "🕋 عمرة", "🏖️ مصيف", "💼 مأمورية عمل"};
    static final String[][] TPL = {
        {"جواز السفر / البطاقة", "التذاكر والحجوزات", "شاحن الموبايل وباور بانك", "ملابس لكل يوم", "ملابس داخلية وشرابات", "فرشة وفرشاة أسنان", "أدوية شخصية", "فلوس نقدية وكارت", "نظارة / عدسات", "زجاجة مياه"},
        {"جواز السفر والتأشيرة", "ملابس الإحرام", "شبشب مريح", "سجادة صلاة صغيرة", "مصحف / تطبيق", "شنطة صغيرة للطواف", "كريم مرطب وواقي شمس", "أدوية وأملاح", "شاحن وباور بانك", "مياه ومناديل"},
        {"مايوه / ملابس سباحة", "فوط شاطئ", "واقي شمس", "نظارة شمس وكاب", "شبشب", "شنطة للشاطئ", "ملابس خفيفة", "شاحن الموبايل", "مياه وسناكس", "كيس للمبلل"},
        {"لاب توب وشاحنه", "الأوراق والعروض", "بدلة / ملابس رسمية", "كارت شخصي (كروت)", "دفتر وقلم", "شاحن وسماعات", "تذاكر الطيران", "أدوية", "فلوس نقدية", "حذاء رسمي"}};
    SharedPreferences sp; JSONObject all; LinearLayout body; String cur;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("all", all.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { all = new JSONObject(sp.getString("all", "{}")); } catch (Exception e) { all = new JSONObject(); }
        cur = sp.getString("cur", null);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🧳 شنطة السفر", 30, ACC, true));
        c.addView(tv("قوائم تجهيز جاهزة تعدلها وتعلّم عليها", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override public void onBackPressed() { if (cur != null) { cur = null; sp.edit().remove("cur").apply(); render(); } else super.onBackPressed(); }

    void render() {
        body.removeAllViews();
        if (cur == null) { home(); return; }
        JSONArray l = all.optJSONArray(cur); if (l == null) { cur = null; render(); return; }
        TextView back = tv("→ رجوع للقوائم", 14, ACC, true); back.setPadding(0, 0, 0, dp(8)); back.setOnClickListener(v -> { cur = null; sp.edit().remove("cur").apply(); render(); }); body.addView(back);
        int done = 0; for (int i = 0; i < l.length(); i++) if (l.optJSONObject(i).optBoolean("d")) done++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(14), dp(16), dp(14)); s.setBackground(bg(DEEP, 20));
        s.addView(tv(cur, 20, TXT, true));
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(Math.max(1, l.length())); pb.setProgress(done); s.addView(pb, lp(6));
        s.addView(tv(done + " من " + l.length() + (l.length() > 0 && done == l.length() ? "  ✅ الشنطة جاهزة!" : ""), 14, done == l.length() && l.length() > 0 ? GRN : TXT, true), lp(4));
        body.addView(s);
        TextView add = tv("＋ إضافة غرض", 15, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(13), dp(14), dp(13)); add.setBackground(bg(ACC, 14)); add.setOnClickListener(v -> addItem()); body.addView(add, lp(12));
        for (int i = 0; i < l.length(); i++) { final int k = i; final JSONObject o = l.optJSONObject(i); boolean d = o.optBoolean("d");
            TextView t = tv((d ? "☑  " : "☐  ") + o.optString("t"), 16, d ? SUB : TXT, !d); t.setPadding(dp(14), dp(13), dp(14), dp(13)); t.setBackground(bg(CARD, 12)); if (d) t.setPaintFlags(t.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            t.setOnClickListener(v -> { try { o.put("d", !o.optBoolean("d")); } catch (Exception e) {} save(); });
            t.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف الغرض؟").setPositiveButton("حذف", (x, w) -> { l.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(t, lp(7)); }
        TextView reset = tv("↺ شيل كل العلامات (رحلة جديدة)", 13, SUB, true); reset.setGravity(Gravity.CENTER); reset.setPadding(dp(10), dp(14), dp(10), dp(10));
        reset.setOnClickListener(v -> { for (int i = 0; i < l.length(); i++) try { l.optJSONObject(i).put("d", false); } catch (Exception e) {} save(); }); body.addView(reset, lp(10));
        body.addView(tv("دوس على الغرض للتعليم. ضغطة طويلة تحذفه.", 12, SUB, false), lp(6));
    }

    void home() {
        body.addView(tv("اختار قائمة (بتتحفظ تقدّمك):", 15, TXT, true));
        for (int i = 0; i < NAMES.length; i++) { final int k = i; final String nm = NAMES[i]; JSONArray l = all.optJSONArray(nm); String sub = l == null ? "قالب جاهز: " + TPL[i].length + " غرض" : l.length() + " غرض";
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(14), dp(14), dp(14)); c.setBackground(bg(CARD, 14));
            c.addView(tv(nm, 18, TXT, true)); c.addView(tv(sub, 12, SUB, false), lp(2));
            c.setOnClickListener(v -> { if (all.optJSONArray(nm) == null) { try { JSONArray a = new JSONArray(); for (String s : TPL[k]) { JSONObject o = new JSONObject(); o.put("t", s); o.put("d", false); a.put(o); } all.put(nm, a); } catch (Exception e) {} } cur = nm; sp.edit().putString("cur", nm).apply(); save(); });
            body.addView(c, lp(9)); }
        body.addView(tv("القوائم قوالب يمكن تعديلها: أضف أو احذف أي غرض. تعديلك لا يؤثر على القالب الأصلي لو حذفت القائمة.", 12, SUB, false), lp(14));
    }

    void addItem() {
        final EditText e = new EditText(this); e.setHint("الغرض (مثال: كاميرا)"); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("غرض جديد").setView(f).setPositiveButton("حفظ", (x, w) -> { String s = e.getText().toString().trim(); if (s.isEmpty()) return; try { JSONObject o = new JSONObject(); o.put("t", s); o.put("d", false); all.optJSONArray(cur).put(o); save(); } catch (Exception ex) {} }).setNegativeButton("إلغاء", null).show();
    }
}
