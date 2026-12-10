package com.codm.tracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends Activity {

    static final String[] STAGES = {"Gold", "Platinum", "Damascus"};
    static final String[] STAGE_COLORS = {"#D4AF37", "#E5E4E2", "#4A4F57"};

    static final String[][] CATS = {
        {"Assault Rifles", "M4", "AK-47", "AK117", "BK57", "Type 25", "Kilo 141", "HVK-30", "ICR-1", "Man-O-War", "LK24", "M13", "FR .556", "DR-H", "Grau 5.56"},
        {"SMG", "MSMC", "Chicom", "QXR", "Fennec", "Razorback", "PDW-57", "RUS-79U", "Cordite", "QQ9", "Pharo"},
        {"LMG", "Chopper", "Holger 26", "RPD", "M4LMG", "UL736", "Hades"},
        {"Sniper", "DL Q33", "Locus", "NA-45", "Outlaw", "XPR-50", "Koshka", "ZRG 20mm"},
        {"Marksman", "SKS", "Kilo Bolt-Action", "SP-R 208", "MK2"},
        {"Shotgun", "HS2126", "Striker", "KRM-262", "BY15", "Echo"},
        {"Pistol", "J358", "MW11", "Shorty", "Renetti"}
    };

    static final String[] META = {
        "S1 2026 (Frozen Abyss)\nBUFF  KN-44: damage 29-24-19 -> 29-24-21, lower arm 1.15x -> 1.2x\nNERF  XM4: hit flinch 0.6 -> 0.9, Serpent Wrap flinch reduction -50% -> -15%",
        "S2 2026 (Lunar Charge) - leaked, pending official\nNERF  Striker: leg multiplier 1x -> 0.9x\nCHANGE  Striker Akimbo: damage 26-20-17 -> 26-22-20-17, hipfire spread 160(130) -> 140(110)\nBUFF  FR .556 faster ADS; MW11, Holger 26, QQ9, Kilo 141 (numbers not listed)",
        "Older balance report (season unclear)\nNERF  Static-HV: third-range damage 19 -> 18, second range 14m -> 13.5m\nBUFF  Claw: initial damage range 10m -> 12m"
    };

    SharedPreferences sp;
    LinearLayout content;
    ScrollView sv;
    LinearLayout root;
    boolean dark = true;
    String tab = "camo";
    String mode = "MP";
    int BG, CARD, TX, SUB;
    final int GREEN = Color.parseColor("#7ED321");

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("codm2", MODE_PRIVATE);
        dark = sp.getBoolean("dark", true);
        buildUI();
    }

    void buildUI() {
        BG = Color.parseColor(dark ? "#0B0F0C" : "#EEF2EA");
        CARD = Color.parseColor(dark ? "#171E19" : "#FFFFFF");
        TX = Color.parseColor(dark ? "#F1F5EE" : "#111611");
        SUB = Color.parseColor(dark ? "#8FA093" : "#55635A");

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout head = new LinearLayout(this);
        head.setPadding(dp(14), dp(12), dp(8), dp(4));
        TextView title = tv("CODM TRACKER", 22, GREEN, true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        head.addView(title);
        Button th = btn(dark ? "Light" : "Dark");
        th.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                dark = !dark;
                sp.edit().putBoolean("dark", dark).commit();
                buildUI();
            }
        });
        head.addView(th);
        root.addView(head);

        LinearLayout tabs = new LinearLayout(this);
        tabs.addView(tabBtn("Camos", "camo"));
        tabs.addView(tabBtn("Builds", "builds"));
        tabs.addView(tabBtn("Meta", "meta"));
        root.addView(tabs);

        sv = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(8), dp(12), dp(30));
        sv.addView(content);
        root.addView(sv);
        setContentView(root);
        render();
    }

    Button tabBtn(String label, final String id) {
        Button t = btn(label);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        t.setBackgroundColor(id.equals(tab) ? GREEN : CARD);
        t.setTextColor(id.equals(tab) ? Color.BLACK : TX);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { tab = id; buildUI(); }
        });
        return t;
    }

    void render() {
        content.removeAllViews();
        if (tab.equals("camo")) renderCamo();
        else if (tab.equals("builds")) renderBuilds();
        else renderMeta();
    }

    // ---------- Camos ----------

    void renderCamo() {
        Button m = btn("Mode: " + (mode.equals("MP") ? "Multiplayer" : "Battle Royale") + "  (tap to switch)");
        m.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mode = mode.equals("MP") ? "BR" : "MP"; render(); }
        });
        content.addView(m);
        content.addView(tv("Tap a stage to add +1. Long-press to set its target. Stages unlock in order. Tap a finished stage to reset it.", 12, SUB, false));

        for (int c = 0; c < CATS.length; c++) {
            TextView h = tv(CATS[c][0].toUpperCase(), 15, GREEN, true);
            h.setPadding(0, dp(16), 0, 0);
            content.addView(h);
            for (int i = 1; i < CATS[c].length; i++) addWeapon(CATS[c][i]);
        }
        ArrayList<String> custom = customWeapons();
        if (custom.size() > 0) {
            TextView h = tv("CUSTOM", 15, GREEN, true);
            h.setPadding(0, dp(16), 0, 0);
            content.addView(h);
            for (int i = 0; i < custom.size(); i++) addWeapon(custom.get(i));
        }
        Button add = btn("+ Add weapon");
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final EditText e = edit("Weapon name", false);
                new AlertDialog.Builder(MainActivity.this).setTitle("Add weapon").setView(e)
                    .setPositiveButton("Add", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            String n = e.getText().toString().trim().replace("|", "");
                            if (n.length() > 0) {
                                sp.edit().putString("custom", sp.getString("custom", "") + n + "|").commit();
                                render();
                            }
                        }
                    }).setNegativeButton("Cancel", null).show();
            }
        });
        content.addView(add);
    }

    ArrayList<String> customWeapons() {
        ArrayList<String> l = new ArrayList<String>();
        String raw = sp.getString("custom", "");
        if (raw.length() > 0) {
            String[] p = raw.split("\\|");
            for (int i = 0; i < p.length; i++) if (p[i].length() > 0) l.add(p[i]);
        }
        return l;
    }

    String key(String w, int s, String suffix) { return mode + "_" + w + "_" + s + suffix; }

    boolean done(String w, int s) {
        return sp.getInt(key(w, s, "c"), 0) >= sp.getInt(key(w, s, "t"), 10);
    }

    void addWeapon(final String w) {
        LinearLayout card = card();
        int n = 0;
        for (int s = 0; s < STAGES.length; s++) if (done(w, s)) n++;
        card.addView(tv(w + "   " + n + "/" + STAGES.length, 17, TX, true));

        for (int s = 0; s < STAGES.length; s++) {
            final int st = s;
            LinearLayout row = new LinearLayout(this);
            row.setPadding(0, dp(8), 0, 0);
            View sw = new View(this);
            sw.setBackgroundColor(Color.parseColor(STAGE_COLORS[s]));
            sw.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
            row.addView(sw);
            final TextView lab = tv("", 14, TX, false);
            lab.setPadding(dp(12), 0, 0, 0);
            lab.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            refreshLabel(lab, w, s);
            row.addView(lab);
            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (st > 0 && !done(w, st - 1)) {
                        Toast.makeText(MainActivity.this, "Finish " + STAGES[st - 1] + " first", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int cur = sp.getInt(key(w, st, "c"), 0);
                    int tgt = sp.getInt(key(w, st, "t"), 10);
                    cur = cur >= tgt ? 0 : cur + 1;
                    sp.edit().putInt(key(w, st, "c"), cur).commit();
                    final int y = sv.getScrollY();
                    render();
                    sv.post(new Runnable() { public void run() { sv.scrollTo(0, y); } });
                }
            });
            row.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    final EditText e = edit("Target (e.g. 50)", true);
                    new AlertDialog.Builder(MainActivity.this).setTitle(w + " - " + STAGES[st] + " target").setView(e)
                        .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int x) {
                                try {
                                    int t = Integer.parseInt(e.getText().toString().trim());
                                    if (t > 0) sp.edit().putInt(key(w, st, "t"), t).commit();
                                } catch (Exception ex) { }
                                render();
                            }
                        }).setNegativeButton("Cancel", null).show();
                    return true;
                }
            });
            card.addView(row);
        }
        content.addView(card);
    }

    void refreshLabel(TextView lab, String w, int s) {
        boolean locked = s > 0 && !done(w, s - 1);
        int c = sp.getInt(key(w, s, "c"), 0), t = sp.getInt(key(w, s, "t"), 10);
        String txt = STAGES[s] + "   " + (locked ? "[locked]" : (done(w, s) ? "UNLOCKED" : c + "/" + t));
        lab.setText(txt);
        lab.setTextColor(done(w, s) ? GREEN : (locked ? SUB : TX));
    }

    // ---------- Builds ----------

    void renderBuilds() {
        LinearLayout bar = new LinearLayout(this);
        Button nw = btn("+ New build");
        Button im = btn("Import code");
        nw.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        im.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        nw.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { newBuild(); } });
        im.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { importBuild(); } });
        bar.addView(nw);
        bar.addView(im);
        content.addView(bar);

        final ArrayList<String> codes = savedCodes();
        if (codes.size() == 0) content.addView(tv("No saved builds yet.", 14, SUB, false));
        for (int i = 0; i < codes.size(); i++) {
            final String code = codes.get(i);
            String[] p = decode(code);
            if (p == null) continue;
            LinearLayout card = card();
            card.addView(tv(p[0] + "  (" + p[1] + ")", 17, TX, true));
            TextView a = tv(p[2], 14, SUB, false);
            a.setPadding(0, dp(6), 0, dp(6));
            card.addView(a);
            LinearLayout r = new LinearLayout(this);
            Button sh = btn("Copy code");
            Button del = btn("Delete");
            sh.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setText(code);
                    Toast.makeText(MainActivity.this, "Code copied", Toast.LENGTH_SHORT).show();
                }
            });
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    ArrayList<String> l = savedCodes();
                    l.remove(code);
                    saveCodes(l);
                    render();
                }
            });
            r.addView(sh);
            r.addView(del);
            card.addView(r);
            content.addView(card);
        }
    }

    void newBuild() {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setPadding(dp(16), dp(8), dp(16), 0);
        final EditText w = edit("Weapon", false);
        final EditText m = edit("MP or BR", false);
        final EditText at = edit("Attachments, one per line", false);
        at.setMinLines(4);
        f.addView(w);
        f.addView(m);
        f.addView(at);
        new AlertDialog.Builder(this).setTitle("New build").setView(f)
            .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int x) {
                    String c = encode(w.getText().toString().replace("|", ""), m.getText().toString().replace("|", ""), at.getText().toString().replace("|", ""));
                    if (c != null) {
                        ArrayList<String> l = savedCodes();
                        l.add(c);
                        saveCodes(l);
                        render();
                    }
                }
            }).setNegativeButton("Cancel", null).show();
    }

    void importBuild() {
        final EditText e = edit("Paste CMT1- code", false);
        new AlertDialog.Builder(this).setTitle("Import code").setView(e)
            .setPositiveButton("Import", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int x) {
                    String c = e.getText().toString().trim();
                    if (decode(c) == null) {
                        Toast.makeText(MainActivity.this, "Invalid code", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ArrayList<String> l = savedCodes();
                    l.add(c);
                    saveCodes(l);
                    render();
                }
            }).setNegativeButton("Cancel", null).show();
    }

    String encode(String w, String m, String a) {
        try {
            String raw = w + "|" + m + "|" + a;
            return "CMT1-" + Base64.encodeToString(raw.getBytes("UTF-8"), Base64.URL_SAFE | Base64.NO_WRAP);
        } catch (Exception e) { return null; }
    }

    String[] decode(String code) {
        try {
            if (!code.startsWith("CMT1-")) return null;
            String raw = new String(Base64.decode(code.substring(5), Base64.URL_SAFE), "UTF-8");
            String[] p = raw.split("\\|", 3);
            return p.length == 3 ? p : null;
        } catch (Exception e) { return null; }
    }

    ArrayList<String> savedCodes() {
        ArrayList<String> l = new ArrayList<String>();
        String raw = sp.getString("builds", "");
        if (raw.length() > 0) {
            String[] p = raw.split(",");
            for (int i = 0; i < p.length; i++) if (p[i].length() > 0) l.add(p[i]);
        }
        return l;
    }

    void saveCodes(ArrayList<String> l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size(); i++) sb.append(l.get(i)).append(",");
        sp.edit().putString("builds", sb.toString()).commit();
    }

    // ---------- Meta ----------

    void renderMeta() {
        content.addView(tv("Buffs and nerfs from community reports. Not confirmed as the current season - check in-game patch notes.", 12, SUB, false));
        for (int i = 0; i < META.length; i++) {
            LinearLayout card = card();
            card.addView(tv(META[i], 14, TX, false));
            content.addView(card);
        }
    }

    // ---------- Helpers ----------

    EditText edit(String hint, boolean number) {
        EditText e = new EditText(this);
        e.setHint(hint);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER);
        return e;
    }

    Button btn(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(TX);
        b.setBackgroundColor(CARD);
        return b;
    }

    LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundColor(CARD);
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(8), 0, 0);
        c.setLayoutParams(lp);
        return c;
    }

    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
                                                                 }
