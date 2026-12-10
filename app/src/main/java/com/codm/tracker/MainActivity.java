package com.codm.tracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String[] CATEGORIES = {"Assault Rifles","SMGs","LMGs","Shotguns","Sniper Rifles","Marksman Rifles","Pistols","Launchers","Melee"};
    private static final String[][] WEAPONS = {
        {"M4","AK-47","AK117","BK57","Type 25","Kilo 141","HVK-30","ICR-1","Man-O-War","LK24","M13","FR .556","DR-H","Grau 5.56","AS VAL","Peacekeeper MK2","CR-56 AMAX","Oden","Swordfish","EM2","Krig 6","FFAR 1","Kilo 141","Type 19","BP50","USS 9","XM4"},
        {"MSMC","Chicom","QXR","Fennec","Razorback","PDW-57","RUS-79U","Cordite","QQ9","Pharo","GKS","AGR 556","PP19 Bizon","MAC-10","CBR4","Switchblade X9","LAPA","OTs 9","CX-9","Striker 45","ISO","TEC-9","USS 9"},
        {"Chopper","Holger 26","RPD","M4LMG","UL736","Hades","S36","PKM","Dingo","Bruen MK9"},
        {"HS2126","Striker","KRM-262","BY15","Echo","R9-0","JAK-12","HS0405","Argus","Lockwood 680"},
        {"DL Q33","Locus","NA-45","Outlaw","XPR-50","Koshka","ZRG 20mm","SVD","HDR","LW3-Tundra","Rytec AMR"},
        {"SKS","Kilo Bolt-Action","SP-R 208","MK2","Type 63","M1 Garand"},
        {"J358","MW11","Shorty","Renetti",".50 GS","Dobvra","Crossbow"},
        {"FHJ-18","SMRS","Thumper","D13 Sector"},
        {"Knife","Baseball Bat","Axe","Shovel","Katana","Sickle","Prizefighters","Nunchucks","Machete","Sai","Kali Sticks","Wrench","Spear"}
    };
    private static final String[] CAMOS = {"Sand","Dragon","Splinter","Tiger","Jungle","Reptile"};
    private static final String[] TASKS = {
        "Get kills with this weapon.",
        "Get hip-fire kills.",
        "Get long-shot kills.",
        "Get kills with 5 attachments equipped.",
        "Get headshot kills.",
        "Get kills with no attachments equipped."
    };
    private static final String[] TASK_HINTS = {
        "General eliminations. Progress the individual camo tiers shown in Gunsmith.",
        "Hip-fire eliminations (fire without aiming down sights).",
        "Long-distance eliminations. Use a suitable map and lane.",
        "Eliminations while all five Gunsmith attachment slots are filled.",
        "Headshot eliminations.",
        "Eliminations with the weapon completely stripped of attachments."
    };
    private SharedPreferences prefs;
    private LinearLayout root, body, header;
    private ScrollView scroll;
    private String page = "Home", selectedCategory = "Assault Rifles", query = "";
    private String mode = "MP";
    private String theme = "CODM";
    private int bg, panel, panel2, fg, muted, accent, line;
    private boolean expanded = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("codm_tracker_v3", MODE_PRIVATE);
        theme = prefs.getString("theme", "CODM");
        buildShell();
    }

    private void colors() {
        boolean material = theme.equals("Material You");
        boolean light = theme.equals("Light");
        bg = Color.parseColor(light ? "#F1F2F4" : material ? "#111318" : "#101113");
        panel = Color.parseColor(light ? "#FFFFFF" : material ? "#20232B" : "#1B1D20");
        panel2 = Color.parseColor(light ? "#E7E9ED" : material ? "#292D37" : "#25282C");
        fg = Color.parseColor(light ? "#17191D" : "#F5F5F5");
        muted = Color.parseColor(light ? "#626873" : "#A5A9B1");
        line = Color.parseColor(light ? "#D7DAE0" : "#34373D");
        accent = Color.parseColor(material ? "#B7C7FF" : "#FFD400");
        if (material && Build.VERSION.SDK_INT >= 31) {
            try { accent = getColor(android.R.color.system_accent1_200); }
            catch (Exception ignored) { }
        }
    }

    private void buildShell() {
        colors();
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(18), dp(14), dp(18), dp(10));
        header.setBackgroundColor(panel);
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("CALL OF DUTY  /  MOBILE", 11, accent, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        Button themeBtn = smallButton("THEME");
        themeBtn.setOnClickListener(v -> chooseTheme());
        top.addView(themeBtn);
        header.addView(top);
        TextView title = text(page.toUpperCase(Locale.US), 24, fg, true);
        title.setPadding(0, dp(8), 0, dp(2));
        header.addView(title);
        TextView subtitle = text("TACTICAL COMPANION  •  OFFLINE TRACKER", 10, muted, true);
        header.addView(subtitle);
        root.addView(header);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(14), dp(14), dp(20));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(panel);
        nav.setPadding(dp(5), dp(7), dp(5), dp(7));
        String[] names = {"Home","Camos","Builds","Meta","Settings"};
        for (String name : names) {
            Button b = smallButton(name);
            b.setTextColor(page.equals(name) ? accent : muted);
            b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1));
            b.setOnClickListener(v -> { page = name; buildShell(); });
            nav.addView(b);
        }
        root.addView(nav);
        setContentView(root);
        render();
    }

    private void render() {
        body.removeAllViews();
        if (page.equals("Home")) renderHome();
        else if (page.equals("Camos")) renderCamos();
        else if (page.equals("Builds")) renderBuilds();
        else if (page.equals("Meta")) renderMeta();
        else renderSettings();
    }

    private void renderHome() {
        cardTitle("MISSION CONTROL", "Your grind, your pace. Progress is stored on this phone.");
        int total = 0, gold = 0, diamond = 0;
        for (String[] group : WEAPONS) for (String w : group) {
            total++;
            if (prefs.getBoolean("gold_" + w, false)) gold++;
            if (prefs.getInt("diamond_" + w, 0) >= diamondTarget(w)) diamond++;
        }
        LinearLayout stats = new LinearLayout(this);
        stats.addView(stat("WEAPONS", String.valueOf(total)));
        stats.addView(stat("GOLD", gold + "/" + total));
        stats.addView(stat("DIAMOND", String.valueOf(diamond)));
        body.addView(stats);
        section("QUICK ACCESS");
        actionCard("Camo tracker", "All weapon classes • six base camo challenges • Gold / Platinum / Damascus / Diamond", () -> { page="Camos"; buildShell(); });
        actionCard("Gunsmith builds", "Save, edit, duplicate and copy your MP and BR builds", () -> { page="Builds"; buildShell(); });
        actionCard("Weapon balance", "Keep verified buffs and nerfs in one place", () -> { page="Meta"; buildShell(); });
        cardTitle("GRIND CHECKLIST", "The six standard camo challenge families");
        for (int i=0;i<CAMOS.length;i++) infoRow(CAMOS[i], TASKS[i]);
        note("Important: CODM can use different kill targets by weapon and can change requirements in updates. The tracker lets you set each target to the exact number displayed in your in-game Gunsmith camo screen.");
    }

    private void renderCamos() {
        rowTitle("GAME MODE", "Tap to switch");
        Button modeBtn = button(mode.equals("MP") ? "MULTIPLAYER  ▾" : "BATTLE ROYALE  ▾");
        modeBtn.setOnClickListener(v -> { mode = mode.equals("MP") ? "BR" : "MP"; render(); });
        body.addView(modeBtn);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(fg);
        search.setHintTextColor(muted);
        search.setHint("Search weapons");
        search.setText(query);
        search.setBackgroundColor(panel);
        search.setPadding(dp(14),0,dp(14),0);
        body.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        Button searchBtn = smallButton("APPLY SEARCH");
        searchBtn.setOnClickListener(v -> { query=search.getText().toString().trim(); render(); });
        body.addView(searchBtn);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (String cat : CATEGORIES) {
            Button c = smallButton(cat.equals(selectedCategory) ? "• " + shortCat(cat) : shortCat(cat));
            c.setTextColor(cat.equals(selectedCategory) ? accent : muted);
            c.setOnClickListener(v -> { selectedCategory=cat; render(); });
            chips.addView(c);
        }
        ScrollView chipScroll = new ScrollView(this);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.addView(chips);
        body.addView(chipScroll, new LinearLayout.LayoutParams(-1, dp(48)));
        section(selectedCategory.toUpperCase(Locale.US));
        String[] weapons = WEAPONS[indexOf(CATEGORIES, selectedCategory)];
        int shown=0;
        for (String weapon : weapons) if (query.isEmpty() || weapon.toLowerCase(Locale.US).contains(query.toLowerCase(Locale.US))) {
            weaponCard(weapon);
            shown++;
        }
        if (shown==0) note("No weapons match this search.");
        Button add = button("+ ADD CUSTOM WEAPON");
        add.setOnClickListener(v -> prompt("Add weapon", "Weapon name", "", value -> {
            if (!value.isEmpty()) {
                String old=prefs.getString("custom_"+selectedCategory,"");
                prefs.edit().putString("custom_"+selectedCategory, old + value.replace("|","") + "|").apply();
                render();
            }
        }));
        body.addView(add);
        String custom=prefs.getString("custom_"+selectedCategory,"");
        if (!custom.isEmpty()) for (String w:custom.split("\\|")) if (!w.isEmpty()) weaponCard(w);
    }

    private void weaponCard(String weapon) {
        LinearLayout card = card();
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name=text(weapon,17,fg,true);
        top.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextView status=text(prefs.getBoolean("gold_"+weapon,false)?"GOLD ✓":"IN PROGRESS",10,prefs.getBoolean("gold_"+weapon,false)?accent:muted,true);
        top.addView(status);
        card.addView(top);
        TextView sub=text("BASE CAMOS  •  " + completedBase(weapon) + "/6 complete",11,muted,true);
        sub.setPadding(0,dp(7),0,dp(6));
        card.addView(sub);
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(6); progress.setProgress(completedBase(weapon));
        card.addView(progress,new LinearLayout.LayoutParams(-1,dp(5)));
        Button open=smallButton("VIEW CHALLENGES  ▾");
        open.setOnClickListener(v -> showWeaponTasks(weapon));
        card.addView(open);
        body.addView(card);
    }

    private void showWeaponTasks(String weapon) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8),dp(4),dp(8),0);
        for (int i=0;i<CAMOS.length;i++) {
            final int idx=i;
            LinearLayout lineBox=new LinearLayout(this);
            lineBox.setOrientation(LinearLayout.VERTICAL);
            lineBox.setPadding(0,dp(7),0,dp(7));
            TextView heading=text(CAMOS[i] + "  •  " + TASKS[i],14,fg,true);
            lineBox.addView(heading);
            TextView hint=text(TASK_HINTS[i],11,muted,false);
            lineBox.addView(hint);
            int target=prefs.getInt(taskKey(weapon,i,"t"),0);
            int count=prefs.getInt(taskKey(weapon,i,"c"),0);
            TextView amount=text(target>0?count+" / "+target:"Target not set  •  "+count+" completed",12,accent,true);
            amount.setPadding(0,dp(4),0,dp(3));
            lineBox.addView(amount);
            LinearLayout actions=new LinearLayout(this);
            Button plus=smallButton("+1");
            plus.setOnClickListener(v -> {
                int t=prefs.getInt(taskKey(weapon,idx,"t"),0);
                int c=prefs.getInt(taskKey(weapon,idx,"c"),0)+1;
                prefs.edit().putInt(taskKey(weapon,idx,"c"),t>0?Math.min(c,t):c).apply();
                showWeaponTasks(weapon);
            });
            Button targetBtn=smallButton("SET TARGET");
            targetBtn.setOnClickListener(v -> promptNumber("Target for "+CAMOS[idx], "Enter the target shown in CODM", String.valueOf(Math.max(0,prefs.getInt(taskKey(weapon,idx,"t"),0))), value -> {
                int t=parse(value,0); prefs.edit().putInt(taskKey(weapon,idx,"t"),t).apply();
                showWeaponTasks(weapon);
            }));
            Button reset=smallButton("RESET");
            reset.setOnClickListener(v -> { prefs.edit().putInt(taskKey(weapon,idx,"c"),0).apply(); showWeaponTasks(weapon); });
            actions.addView(plus); actions.addView(targetBtn); actions.addView(reset);
            lineBox.addView(actions);
            box.addView(lineBox);
            divider(box);
        }
        int diamond=prefs.getInt("diamond_"+weapon,0);
        TextView d=text("DIAMOND  •  Get 10 kills in a completed match, repeatedly. Use the target shown for this weapon in-game.",14,accent,true);
        d.setPadding(0,dp(8),0,dp(4)); box.addView(d);
        TextView dp=text(diamond+" / "+diamondTarget(weapon)+" matches",12,fg,true); box.addView(dp);
        Button dplus=smallButton("+1 MATCH");
        dplus.setOnClickListener(v -> { prefs.edit().putInt("diamond_"+weapon,Math.min(diamondTarget(weapon),diamond+1)).apply(); showWeaponTasks(weapon); });
        box.addView(dplus);
        Button dtarget=smallButton("EDIT DIAMOND TARGET");
        dtarget.setOnClickListener(v -> promptNumber("Diamond match target","Enter required completed matches",""+diamondTarget(weapon),value->{prefs.edit().putInt("diamondTarget_"+weapon,parse(value,diamondTarget(weapon))).apply();showWeaponTasks(weapon);}));
        box.addView(dtarget);
        Button gold=button(prefs.getBoolean("gold_"+weapon,false)?"GOLD MARKED COMPLETE ✓":"MARK GOLD COMPLETE");
        gold.setOnClickListener(v -> {
            boolean all=true;
            for(int i=0;i<6;i++){int t=prefs.getInt(taskKey(weapon,i,"t"),0);int c=prefs.getInt(taskKey(weapon,i,"c"),0);if(t<=0||c<t)all=false;}
            if(!all){toast("Complete all six challenges and set their targets first.");return;}
            prefs.edit().putBoolean("gold_"+weapon,true).apply();showWeaponTasks(weapon);
        });
        box.addView(gold);
        new AlertDialog.Builder(this).setTitle(weapon+"  /  CAMO GRIND").setView(box).setPositiveButton("DONE",null).show();
    }

    private void renderBuilds() {
        cardTitle("GUNSMITH VAULT","Separate MP and BR builds. Stored offline on this device.");
        LinearLayout modes=new LinearLayout(this);
        Button mp=smallButton("MULTIPLAYER"); Button br=smallButton("BATTLE ROYALE");
        mp.setTextColor(mode.equals("MP")?accent:muted); br.setTextColor(mode.equals("BR")?accent:muted);
        mp.setOnClickListener(v->{mode="MP";render();}); br.setOnClickListener(v->{mode="BR";render();});
        modes.addView(mp,new LinearLayout.LayoutParams(0,dp(46),1)); modes.addView(br,new LinearLayout.LayoutParams(0,dp(46),1)); body.addView(modes);
        Button add=button("+ CREATE BUILD"); add.setOnClickListener(v->editBuild(null)); body.addView(add);
        ArrayList<String> builds=buildList(mode);
        if(builds.isEmpty()) note("No "+(mode.equals("MP")?"Multiplayer":"Battle Royale")+" builds saved yet.");
        for(String id:builds){
            String raw=prefs.getString("build_"+id,""); String[] p=raw.split("\\|",-1); if(p.length<7)continue;
            LinearLayout c=card(); c.addView(text(p[0],17,fg,true)); c.addView(text(p[1],11,muted,true));
            for(int i=0;i<5;i++) infoRow("SLOT "+(i+1),p[i+2].isEmpty()?"Empty":p[i+2]);
            LinearLayout actions=new LinearLayout(this);
            Button edit=smallButton("EDIT"); edit.setOnClickListener(v->editBuild(id));
            Button copy=smallButton("COPY"); copy.setOnClickListener(v->copy(p[0]+" | "+p[1]+" | "+p[2]+" | "+p[3]+" | "+p[4]+" | "+p[5]+" | "+p[6]));
            Button dup=smallButton("DUPLICATE"); dup.setOnClickListener(v->{String nid=String.valueOf(System.currentTimeMillis());prefs.edit().putString("build_"+nid,raw.replaceFirst("^", "Copy of ")).apply();render();});
            Button del=smallButton("DELETE"); del.setOnClickListener(v->{prefs.edit().remove("build_"+id).apply();render();});
            actions.addView(edit);actions.addView(copy);actions.addView(dup);actions.addView(del);c.addView(actions);body.addView(c);
        }
        note("CODM's own share-code format is not publicly documented here. This app exports its own editable build text; it does not pretend to decode or generate official CODM codes.");
    }

    private void editBuild(String id) {
        String raw=id==null?"":prefs.getString("build_"+id,"");
        String[] old=raw.split("\\|",-1);
        EditText[] fields=new EditText[7];
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(14),0,dp(14),0);
        String[] labels={"Build name","Weapon","Attachment slot 1","Attachment slot 2","Attachment slot 3","Attachment slot 4","Attachment slot 5"};
        for(int i=0;i<7;i++){fields[i]=new EditText(this);fields[i].setSingleLine(true);fields[i].setHint(labels[i]);fields[i].setTextColor(fg);fields[i].setHintTextColor(muted);if(i<old.length)fields[i].setText(old[i]);form.addView(fields[i]);}
        new AlertDialog.Builder(this).setTitle(id==null?"New "+mode+" build":"Edit build").setView(form).setPositiveButton("SAVE",(d,w)->{
            StringBuilder b=new StringBuilder();for(int i=0;i<7;i++){if(i>0)b.append("|");b.append(fields[i].getText().toString().replace("|","/"));}
            String key=id==null?String.valueOf(System.currentTimeMillis()):id;prefs.edit().putString("build_"+key,b.toString()).apply();render();
        }).setNegativeButton("CANCEL",null).show();
    }

    private ArrayList<String> buildList(String m) {
        ArrayList<String> out=new ArrayList<>();
        for(String k:prefs.getAll().keySet())if(k.startsWith("build_")){String[] p=prefs.getString(k,"").split("\\|",-1);if(p.length>1&&p[1].equals(m))out.add(k.substring(6));}
        return out;
    }

    private void renderMeta() {
        cardTitle("WEAPON BALANCE","Only add changes when they are backed by a dated patch note or a reliable test.");
        note("No current-season CODM weapon balance entries have been verified for this build. This page intentionally avoids made-up damage, range or recoil numbers.");
        Button add=button("+ ADD VERIFIED CHANGE"); add.setOnClickListener(v->{
            EditText weapon=new EditText(this);weapon.setHint("Weapon");EditText type=new EditText(this);type.setHint("BUFF / NERF / FIX");EditText detail=new EditText(this);detail.setHint("Exact stat change and source");EditText date=new EditText(this);date.setHint("Patch date / season");
            LinearLayout f=new LinearLayout(this);f.setOrientation(1);f.addView(weapon);f.addView(type);f.addView(detail);f.addView(date);
            new AlertDialog.Builder(this).setTitle("Verified balance entry").setView(f).setPositiveButton("SAVE",(d,w)->{String val=weapon.getText()+"|"+type.getText()+"|"+detail.getText()+"|"+date.getText();String key="meta_"+System.currentTimeMillis();prefs.edit().putString(key,val).apply();render();}).setNegativeButton("CANCEL",null).show();
        });body.addView(add);
        for(String k:prefs.getAll().keySet())if(k.startsWith("meta_")){String[] p=prefs.getString(k,"").split("\\|",4);if(p.length==4){LinearLayout c=card();c.addView(text(p[0]+"  •  "+p[1],15,accent,true));c.addView(text(p[2],13,fg,false));c.addView(text(p[3],11,muted,true));Button del=smallButton("REMOVE");del.setOnClickListener(v->{prefs.edit().remove(k).apply();render();});c.addView(del);body.addView(c);}}
    }

    private void renderSettings() {
        cardTitle("PERSONALIZATION","Choose the look that feels right on your phone.");
        actionCard("CODM Yellow","Black / graphite surfaces with the signature yellow accent",()->setTheme("CODM"));
        actionCard("Material You","Use your Android system accent color on Android 12 and newer",()->setTheme("Material You"));
        actionCard("Light","Bright neutral surfaces with yellow accents",()->setTheme("Light"));
        actionCard("Dark","Dark neutral surfaces with yellow accents",()->setTheme("Dark"));
        section("DATA");
        Button reset=button("RESET ALL TRACKER DATA");
        reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Reset all data?").setMessage("This deletes local camo progress, builds and settings. This cannot be undone.").setNegativeButton("CANCEL",null).setPositiveButton("RESET",(d,w)->{prefs.edit().clear().apply();theme="CODM";page="Home";buildShell();}).show());
        body.addView(reset);
        note("Offline-first: your progress and builds stay in this app's local storage. No account or internet connection is required.");
    }

    private void chooseTheme() {
        String[] options={"CODM Yellow","Material You","Light","Dark"};
        new AlertDialog.Builder(this).setTitle("Choose theme").setItems(options,(d,w)->setTheme(options[w])).show();
    }
    private void setTheme(String value){theme=value;prefs.edit().putString("theme",theme).apply();buildShell();}
    private int completedBase(String w){int n=0;for(int i=0;i<6;i++){int t=prefs.getInt(taskKey(w,i,"t"),0);int c=prefs.getInt(taskKey(w,i,"c"),0);if(t>0&&c>=t)n++;}return n;}
    private int diamondTarget(String w){return prefs.getInt("diamondTarget_"+w,150);}
    private String taskKey(String w,int i,String suffix){return mode+"_"+w+"_camo_"+i+"_"+suffix;}
    private int indexOf(String[] a,String v){for(int i=0;i<a.length;i++)if(a[i].equals(v))return i;return 0;}
    private String shortCat(String s){return s.replace("Assault Rifles","AR").replace("Sniper Rifles","SNIPER").replace("Marksman Rifles","MARKSMAN").replace("Shotguns","SHOTGUN").replace("Launchers","LAUNCHER").replace("Pistols","PISTOL").replace("Melee","MELEE").replace("SMGs","SMG").replace("LMGs","LMG");}
    private int parse(String s,int fallback){try{return Math.max(0,Integer.parseInt(s.trim()));}catch(Exception e){return fallback;}}
    private void prompt(String title,String hint,String initial,ValueCallback cb){EditText e=new EditText(this);e.setHint(hint);e.setText(initial);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("SAVE",(d,w)->cb.accept(e.getText().toString().trim())).setNegativeButton("CANCEL",null).show();}
    private void promptNumber(String title,String hint,String initial,ValueCallback cb){EditText e=new EditText(this);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setHint(hint);e.setText(initial);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("SAVE",(d,w)->cb.accept(e.getText().toString())).setNegativeButton("CANCEL",null).show();}
    private interface ValueCallback{void accept(String value);}
    private void cardTitle(String title,String desc){TextView t=text(title,16,accent,true);body.addView(t);TextView d=text(desc,12,muted,false);d.setPadding(0,dp(4),0,dp(12));body.addView(d);}
    private void section(String title){TextView t=text(title,12,accent,true);t.setPadding(0,dp(14),0,dp(7));body.addView(t);}
    private void rowTitle(String a,String b){TextView t=text(a,12,accent,true);body.addView(t);body.addView(text(b,10,muted,false));}
    private void infoRow(String a,String b){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.VERTICAL);r.setPadding(0,dp(7),0,dp(7));r.addView(text(a,13,fg,true));r.addView(text(b,11,muted,false));body.addView(r);}
    private void actionCard(String title,String desc,Runnable action){LinearLayout c=card();c.addView(text(title,16,fg,true));TextView d=text(desc,11,muted,false);d.setPadding(0,dp(4),0,dp(8));c.addView(d);Button b=smallButton("OPEN");b.setOnClickListener(v->action.run());c.addView(b);body.addView(c);}
    private LinearLayout stat(String label,String value){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setBackgroundColor(panel2);c.setPadding(dp(10),dp(12),dp(10),dp(12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);c.setLayoutParams(p);c.addView(text(value,19,accent,true));c.addView(text(label,9,muted,true));return c;}
    private void note(String value){LinearLayout c=card();c.addView(text(value,12,muted,false));body.addView(c);}
    private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setBackgroundColor(panel);c.setPadding(dp(13),dp(12),dp(13),dp(12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));c.setLayoutParams(p);return c;}
    private void divider(LinearLayout parent){View v=new View(this);v.setBackgroundColor(line);parent.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private Button button(String label){Button b=new Button(this);b.setText(label);b.setTextColor(Color.BLACK);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));return b;}
    private Button smallButton(String label){Button b=new Button(this);b.setText(label);b.setTextColor(fg);b.setTextSize(10);b.setMinHeight(dp(38));b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel2));return b;}
    private void copy(String value){((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setText(value);toast("Copied to clipboard");}
    private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_SHORT).show();}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}
