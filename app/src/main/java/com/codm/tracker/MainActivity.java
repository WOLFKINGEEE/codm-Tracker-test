package com.codm.tracker;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import java.util.*;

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
    private LinearLayout root, content, bottom;
    private String page="Home", category=CATEGORIES[0], selectedWeapon="", searchText="", mode="MP", theme="CODM";
    private int bg, surface, raised, text, secondary, accent, stroke;

    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("codm_tracker_v3",MODE_PRIVATE);theme=prefs.getString("theme","CODM");shell();}

    private int c(String s){return Color.parseColor(s);}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private void palette(){
        boolean light=theme.equals("Light"), material=theme.equals("Material You");
        bg=c(light?"#F2F3F5":material?"#10141C":"#0B0D0F");
        surface=c(light?"#FFFFFF":material?"#1B2230":"#15191D");
        raised=c(light?"#E9EBEF":material?"#252E3D":"#20262B");
        text=c(light?"#171A1F":"#F4F5F6");
        secondary=c(light?"#69717C":"#9BA3AC");
        stroke=c(light?"#D9DDE3":material?"#364256":"#30363B");
        accent=c(material?"#B8C8FF":"#FFD400");
        if(material && android.os.Build.VERSION.SDK_INT>=31){try{accent=getColor(android.R.color.system_accent1_200);}catch(Exception ignored){}}
    }
    private GradientDrawable shape(int color,int radius,int border){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(border!=0)d.setStroke(dp(1),border);return d;
    }
    private void shell(){
        palette();root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(18),dp(12),dp(18),dp(12));top.setBackgroundColor(surface);
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(1);
        TextView over=label("CALL OF DUTY  /  MOBILE",10,accent,true);brand.addView(over);
        TextView name=label("FIELD OPS",20,text,true);brand.addView(name);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView offline=label("●  OFFLINE",10,secondary,true);top.addView(offline);
        TextView themeBtn=label("◐",22,text,true);themeBtn.setGravity(Gravity.CENTER);themeBtn.setBackground(shape(raised,8,stroke));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(dp(42),dp(42));tp.leftMargin=dp(10);top.addView(themeBtn,tp);
        themeBtn.setOnClickListener(v->chooseTheme());
        root.addView(top);
        View accentLine=new View(this);accentLine.setBackgroundColor(accent);root.addView(accentLine,new LinearLayout.LayoutParams(-1,dp(2)));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(16),dp(16),dp(16),dp(22));sc.addView(content);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        bottom=new LinearLayout(this);bottom.setPadding(dp(5),dp(6),dp(5),dp(7));bottom.setBackgroundColor(surface);
        String[] tabs={"Home","Camos","Builds","Meta","Settings"};
        String[] icons={"⌂","▦","▣","↗","⚙"};
        for(int i=0;i<tabs.length;i++){
            final String tab=tabs[i];LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);
            TextView icon=label(icons[i],19,page.equals(tab)?accent:secondary,true);icon.setGravity(Gravity.CENTER);item.addView(icon);
            TextView caption=label(tab.toUpperCase(Locale.US),9,page.equals(tab)?accent:secondary,true);item.addView(caption);
            item.setBackground(shape(page.equals(tab)?raised:surface,8,0));
            item.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));
            item.setOnClickListener(v->{page=tab;selectedWeapon="";shell();});bottom.addView(item);
        }
        root.addView(bottom);setContentView(root);render();
    }
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));return t;}
    private void render(){content.removeAllViews();if(page.equals("Home"))home();else if(page.equals("Camos"))camos();else if(page.equals("Builds"))builds();else if(page.equals("Meta"))meta();else settings();}
    private void heading(String eyebrow,String title,String desc){
        add(label(eyebrow.toUpperCase(Locale.US),10,accent,true));
        TextView h=label(title,25,text,true);h.setPadding(0,dp(3),0,dp(3));add(h);
        TextView d=label(desc,12,secondary,false);d.setLineSpacing(dp(2),1f);d.setPadding(0,0,0,dp(13));add(d);
    }
    private void add(View v){content.addView(v);}
    private LinearLayout panel(){
        LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(14),dp(13),dp(14),dp(13));p.setBackground(shape(surface,10,stroke));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);p.setLayoutParams(lp);return p;
    }
    private void titleRow(String a,String b){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);TextView l=label(a,14,text,true);r.addView(l,new LinearLayout.LayoutParams(0,-2,1));r.addView(label(b,10,secondary,true));add(r);}
    private void section(String s){TextView t=label(s.toUpperCase(Locale.US),11,accent,true);t.setPadding(0,dp(14),0,dp(8));add(t);}
    private TextView button(String s,boolean primary){
        TextView b=label(s,11,primary?Color.BLACK:text,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(12),0,dp(12),0);
        b.setMinHeight(dp(44));b.setBackground(shape(primary?accent:raised,7,primary?0:stroke));b.setClickable(true);b.setFocusable(true);return b;
    }
    private void home(){
        heading("PLAYER DASHBOARD","Your grind. At a glance.","A focused companion for your Call of Duty: Mobile progress.");
        int total=0,gold=0,diamond=0;
        for(String[] group:WEAPONS)for(String w:new LinkedHashSet<String>(Arrays.asList(group))){total++;if(prefs.getBoolean("gold_"+w,false))gold++;if(prefs.getInt("diamond_"+w,0)>=diamondTarget(w))diamond++;}
        LinearLayout stats=new LinearLayout(this);
        stat(stats,"WEAPONS",String.valueOf(total));stat(stats,"GOLD",gold+"/"+total);stat(stats,"DIAMOND",String.valueOf(diamond));add(stats);
        section("CONTINUE YOUR GRIND");
        LinearLayout c=panel();c.addView(label("CAMO TRACKER",17,text,true));c.addView(label("Browse weapons by class, open a weapon, then tick each challenge as you complete it.",12,secondary,false));
        TextView go=button("OPEN CAMO TRACKER  →",true);go.setOnClickListener(v->{page="Camos";shell();});LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,dp(44));gp.topMargin=dp(12);c.addView(go,gp);add(c);
        LinearLayout b=panel();b.addView(label("GUNSMITH BUILDS",17,text,true));b.addView(label("Keep Multiplayer and Battle Royale setups organised separately.",12,secondary,false));
        TextView gb=button("OPEN BUILDS  →",false);gb.setOnClickListener(v->{page="Builds";shell();});LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(44));bp.topMargin=dp(12);b.addView(gb,bp);add(b);
        section("TRACKER OVERVIEW");
        note("Progress is stored locally. CODM does not provide this app with live game progress, so challenge counts are entered by you. Set each target to the requirement currently shown in Gunsmith.");
    }
    private void stat(LinearLayout parent,String title,String value){
        LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(10),dp(11),dp(7),dp(11));p.setBackground(shape(raised,8,stroke));
        TextView v=label(value,19,accent,true);p.addView(v);p.addView(label(title,9,secondary,true));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),0,dp(3),0);parent.addView(p,lp);
    }
    private void note(String s){LinearLayout p=panel();p.addView(label(s,12,secondary,false));add(p);}
    private void camos(){
        if(!selectedWeapon.isEmpty()){weaponDetail();return;}
        heading("CAMO PROGRESSION","Weapon tracker","Choose a weapon class, find your weapon, and open its camo challenges.");
        LinearLayout searchPanel=panel();EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setTextColor(text);search.setHintTextColor(secondary);search.setHint("Search weapon");search.setText(searchText);search.setPadding(dp(12),0,dp(12),0);search.setBackground(shape(raised,7,stroke));searchPanel.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){searchText=s.toString();}public void afterTextChanged(Editable e){}});
        TextView apply=button("SEARCH WEAPONS",true);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(42));ap.topMargin=dp(8);searchPanel.addView(apply,ap);apply.setOnClickListener(v->{searchText=search.getText().toString().trim();render();});add(searchPanel);
        section("WEAPON CLASS");
        HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);LinearLayout chips=new LinearLayout(this);chips.setOrientation(0);
        for(String cat:CATEGORIES){TextView chip=label(cat.equals(category)?"✓  "+shortCat(cat):shortCat(cat),11,cat.equals(category)?Color.BLACK:text,true);chip.setGravity(Gravity.CENTER);chip.setPadding(dp(13),0,dp(13),0);chip.setMinHeight(dp(40));chip.setBackground(shape(cat.equals(category)?accent:raised,6,stroke));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,dp(40));cp.rightMargin=dp(7);chips.addView(chip,cp);chip.setOnClickListener(v->{category=cat;render();});}
        hsv.addView(chips);add(hsv);
        section(category+"  /  "+filteredCount()+" WEAPONS");
        for(String weapon:new LinkedHashSet<String>(Arrays.asList(WEAPONS[index(category)])))if(searchText.isEmpty()||weapon.toLowerCase(Locale.US).contains(searchText.toLowerCase(Locale.US)))weaponRow(weapon);
        String custom=prefs.getString("custom_"+category,"");if(!custom.isEmpty())for(String w:custom.split("\\|"))if(!w.isEmpty()&&(searchText.isEmpty()||w.toLowerCase(Locale.US).contains(searchText.toLowerCase(Locale.US))))weaponRow(w);
        TextView add=button("+ ADD CUSTOM WEAPON",false);LinearLayout.LayoutParams al=new LinearLayout.LayoutParams(-1,dp(44));al.topMargin=dp(8);add(add,al);add.setOnClickListener(v->prompt("Custom weapon","Weapon name","",value->{if(!value.isEmpty()){String old=prefs.getString("custom_"+category,"");prefs.edit().putString("custom_"+category,old+value.replace("|","") +"|").apply();render();}}));
    }
    private void add(View v,LinearLayout.LayoutParams p){content.addView(v,p);}
    private int filteredCount(){int n=0;for(String w:WEAPONS[index(category)])if(searchText.isEmpty()||w.toLowerCase(Locale.US).contains(searchText.toLowerCase(Locale.US)))n++;return n;}
    private int index(String s){for(int i=0;i<CATEGORIES.length;i++)if(CATEGORIES[i].equals(s))return i;return 0;}
    private String shortCat(String s){String[] a={"AR","SMG","LMG","SHOTGUN","SNIPER","MARKSMAN","PISTOL","LAUNCHER","MELEE"};return a[index(s)];}
    private void weaponRow(String weapon){
        LinearLayout p=panel();LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.addView(label(weapon,16,text,true));info.addView(label(completed(weapon)+"/6 CAMO GROUPS COMPLETE",9,secondary,true));
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=label("VIEW  ›",11,accent,true);row.addView(arrow);p.addView(row);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(6);bar.setProgress(completed(weapon));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(raised));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(4));bp.topMargin=dp(10);p.addView(bar,bp);
        p.setOnClickListener(v->{selectedWeapon=weapon;render();});
        add(p);
    }
    private int completed(String w){int n=0;for(int i=0;i<6;i++){int t=prefs.getInt(key(w,i,"t"),0),v=prefs.getInt(key(w,i,"c"),0);if(t>0&&v>=t)n++;}return n;}
    private void weaponDetail(){
        TextView back=button("←  ALL WEAPONS",false);add(back);back.setOnClickListener(v->{selectedWeapon="";render();});
        heading("WEAPON CAMO DETAIL",selectedWeapon,"Track the challenge groups below. Adjust targets to match your current in-game Gunsmith screen.");
        LinearLayout summary=panel();summary.addView(label("BASE CAMO PROGRESS",10,secondary,true));summary.addView(label(completed(selectedWeapon)+" / 6 GROUPS",22,accent,true));add(summary);
        for(int i=0;i<CAMOS.length;i++)challengeCard(i);
        section("MASTERY CAMOS");
        masteryCard("GOLD","Complete all six base challenge groups for this weapon.",prefs.getBoolean("gold_"+selectedWeapon,false));
        masteryCard("PLATINUM","Unlock Gold on every weapon in this weapon class.",false);
        masteryCard("DAMASCUS","Complete the required Platinum weapon classes.",false);
        LinearLayout d=panel();d.addView(label("DIAMOND",16,accent,true));d.addView(label("Record completed matches for this weapon. Check the current in-game requirement before grinding.",11,secondary,false));
        int count=prefs.getInt("diamond_"+selectedWeapon,0),target=diamondTarget(selectedWeapon);
        d.addView(label(count+" / "+target+" MATCHES",13,text,true));ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(Math.max(1,target));pb.setProgress(Math.min(count,target));pb.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));d.addView(pb,new LinearLayout.LayoutParams(-1,dp(5)));
        LinearLayout actions=new LinearLayout(this);TextView plus=button("+1 MATCH",true),edit=button("EDIT TARGET",false);actions.addView(plus,new LinearLayout.LayoutParams(0,dp(44),1));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(44),1);ep.leftMargin=dp(8);actions.addView(edit,ep);d.addView(actions);
        plus.setOnClickListener(v->{prefs.edit().putInt("diamond_"+selectedWeapon,Math.min(target,count+1)).apply();render();});edit.setOnClickListener(v->promptNumber("Diamond target","Completed matches",String.valueOf(target),s->{prefs.edit().putInt("diamondTarget_"+selectedWeapon,number(s,target)).apply();render();}));add(d);
    }
    private void challengeCard(int i){
        String w=selectedWeapon;int target=prefs.getInt(key(w,i,"t"),0),count=prefs.getInt(key(w,i,"c"),0);
        LinearLayout p=panel();LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
        TextView num=label(String.format(Locale.US,"%02d",i+1),11,accent,true);num.setPadding(dp(8),dp(5),dp(8),dp(5));num.setBackground(shape(raised,5,stroke));top.addView(num);
        TextView name=label(CAMOS[i].toUpperCase(Locale.US),15,text,true);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1);np.leftMargin=dp(10);top.addView(name,np);
        top.addView(label(target>0&&count>=target?"COMPLETE":"CHALLENGE",9,target>0&&count>=target?accent:secondary,true));p.addView(top);
        TextView desc=label(TASKS[i],12,text,false);desc.setPadding(0,dp(9),0,dp(3));p.addView(desc);
        TextView hint=label(TASK_HINTS[i],10,secondary,false);p.addView(hint);
        p.addView(label(target>0?count+" / "+target+" KILLS":"TARGET NOT SET  •  "+count+" COUNTED",11,accent,true));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(Math.max(1,target));bar.setProgress(Math.min(count,Math.max(1,target)));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(raised));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(4));bp.topMargin=dp(6);bp.bottomMargin=dp(9);p.addView(bar,bp);
        LinearLayout actions=new LinearLayout(this);
        TextView minus=button("−1",false),plus=button("+1",true),set=button("SET TARGET",false);
        actions.addView(minus,new LinearLayout.LayoutParams(0,dp(42),1));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,dp(42),1);pp.leftMargin=dp(6);actions.addView(plus,pp);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(42),1);sp.leftMargin=dp(6);actions.addView(set,sp);p.addView(actions);
        minus.setOnClickListener(v->{prefs.edit().putInt(key(w,i,"c"),Math.max(0,count-1)).apply();render();});
        plus.setOnClickListener(v->{prefs.edit().putInt(key(w,i,"c"),target>0?Math.min(target,count+1):count+1).apply();render();});
        set.setOnClickListener(v->promptNumber("Set "+CAMOS[i]+" target","Enter target from the game",String.valueOf(target),s->{prefs.edit().putInt(key(w,i,"t"),number(s,target)).apply();render();}));
        add(p);
    }
    private void masteryCard(String name,String desc,boolean done){LinearLayout p=panel();LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.addView(label(name,14,text,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(label(done?"✓ COMPLETE":"LOCKED / CLASS RULE",9,done?accent:secondary,true));p.addView(r);p.addView(label(desc,11,secondary,false));add(p);}
    private String key(String w,int i,String suffix){return w+"_camo_"+i+"_"+suffix;}
    private int diamondTarget(String w){return prefs.getInt("diamondTarget_"+w,150);}
    private int number(String s,int fallback){try{return Math.max(0,Integer.parseInt(s.trim()));}catch(Exception e){return fallback;}}
    private void prompt(String title,String hint,String initial,ValueCallback cb){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(initial);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("SAVE",(d,w)->cb.accept(e.getText().toString().trim())).setNegativeButton("CANCEL",null).show();}
    private void promptNumber(String title,String hint,String initial,ValueCallback cb){EditText e=new EditText(this);e.setInputType(2);e.setHint(hint);e.setText(initial);new AlertDialog.Builder(this).setTitle(title).setView(e).setPositiveButton("SAVE",(d,w)->cb.accept(e.getText().toString())).setNegativeButton("CANCEL",null).show();}
    private interface ValueCallback{void accept(String value);}
    private void builds(){
        heading("LOADOUT WORKSPACE","Gunsmith builds","Your saved setups, organised by game mode.");
        LinearLayout tabs=new LinearLayout(this);
        TextView mp=button("MULTIPLAYER",mode.equals("MP")),br=button("BATTLE ROYALE",mode.equals("BR"));
        tabs.addView(mp,new LinearLayout.LayoutParams(0,dp(44),1));LinearLayout.LayoutParams brp=new LinearLayout.LayoutParams(0,dp(44),1);brp.leftMargin=dp(7);tabs.addView(br,brp);add(tabs);
        mp.setOnClickListener(v->{mode="MP";render();});br.setOnClickListener(v->{mode="BR";render();});
        TextView create=button("+ CREATE BUILD",true);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(46));cp.topMargin=dp(12);add(create,cp);create.setOnClickListener(v->editBuild(null));
        boolean found=false;for(String k:prefs.getAll().keySet())if(k.startsWith("build_")){String raw=prefs.getString(k,"");String[] a=raw.split("\\|",-1);if(a.length>=7&&a[1].equals(mode)){found=true;buildCard(k,raw,a);}}
        if(!found)note("No "+mode+" builds yet. Create a build to save a weapon and its five attachment slots.");
        note("Build text can be copied and edited here. Official CODM share-code decoding is not claimed because its format is not documented in this app.");
    }
    private void editBuild(String id){
        String raw=id==null?"":prefs.getString(id,"");String[] old=raw.split("\\|",-1);String[] hints={"Build name","Weapon","Attachment 1","Attachment 2","Attachment 3","Attachment 4","Attachment 5"};EditText[] f=new EditText[7];LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(12),0,dp(12),0);
        for(int i=0;i<7;i++){f[i]=new EditText(this);f[i].setSingleLine(true);f[i].setHint(hints[i]);if(i<old.length)f[i].setText(old[i]);box.addView(f[i]);}
        new AlertDialog.Builder(this).setTitle(id==null?"New "+mode+" build":"Edit build").setView(box).setPositiveButton("SAVE",(d,w)->{StringBuilder s=new StringBuilder();for(int i=0;i<7;i++){if(i>0)s.append("|");s.append(f[i].getText().toString().replace("|","/"));}String key=id==null?"build_"+System.currentTimeMillis():id;prefs.edit().putString(key,s.toString()).apply();render();}).setNegativeButton("CANCEL",null).show();
    }
    private void buildCard(String key,String raw,String[] a){
        LinearLayout p=panel();p.addView(label(a[0],16,text,true));p.addView(label(a[1]+"  /  "+mode,10,accent,true));sectionInside(p,"ATTACHMENTS");
        for(int i=2;i<7;i++){LinearLayout r=new LinearLayout(this);r.setPadding(0,dp(4),0,dp(4));r.addView(label("SLOT "+(i-1),9,secondary,true),new LinearLayout.LayoutParams(dp(75),-2));r.addView(label(a[i].isEmpty()?"Empty":a[i],11,text,false));p.addView(r);}
        LinearLayout actions=new LinearLayout(this);String[] names={"EDIT","COPY","DELETE"};for(String n:names){TextView b=button(n,false);actions.addView(b,new LinearLayout.LayoutParams(0,dp(42),1));b.setOnClickListener(v->{if(n.equals("EDIT"))editBuild(key);else if(n.equals("COPY")){((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("CODM build",raw));Toast.makeText(this,"Build copied",0).show();}else new AlertDialog.Builder(this).setMessage("Delete this build?").setNegativeButton("CANCEL",null).setPositiveButton("DELETE",(d,w)->{prefs.edit().remove(key).apply();render();}).show();});}p.addView(actions);add(p);
    }
    private void sectionInside(LinearLayout p,String s){TextView t=label(s,9,accent,true);t.setPadding(0,dp(8),0,dp(4));p.addView(t);}
    private void meta(){
        heading("WEAPON INTELLIGENCE","Balance notes","Keep patch changes traceable. Only enter stats you can verify.");
        TextView add=button("+ ADD VERIFIED CHANGE",true);add.setOnClickListener(v->{EditText[] f=new EditText[4];String[] hints={"Weapon","Buff / Nerf / Fix","Exact stat change and source URL","Patch date / season"};LinearLayout box=new LinearLayout(this);box.setOrientation(1);for(int i=0;i<4;i++){f[i]=new EditText(this);f[i].setHint(hints[i]);box.addView(f[i]);}new AlertDialog.Builder(this).setTitle("New balance note").setView(box).setPositiveButton("SAVE",(d,w)->{String val="";for(EditText e:f)val+=e.getText().toString()+"|";prefs.edit().putString("meta_"+System.currentTimeMillis(),val).apply();render();}).setNegativeButton("CANCEL",null).show();});add(add);
        boolean any=false;for(String k:prefs.getAll().keySet())if(k.startsWith("meta_")){any=true;String[] a=prefs.getString(k,"").split("\\|",-1);LinearLayout p=panel();if(a.length>=4){p.addView(label(a[0]+"  •  "+a[1],14,accent,true));p.addView(label(a[2],11,text,false));p.addView(label(a[3],10,secondary,false));}TextView del=button("REMOVE",false);del.setOnClickListener(v->{prefs.edit().remove(k).apply();render();});p.addView(del);add(p);}
        if(!any)note("No verified balance notes saved yet. This section starts empty rather than inventing damage, range or recoil changes.");
    }
    private void settings(){
        heading("APP PREFERENCES","Settings","Personalise the interface and manage your local data.");
        String[] themes={"CODM","Material You","Light","Dark"};for(String t:themes){LinearLayout p=panel();LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.addView(label(t,15,text,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(label(theme.equals(t)?"● ACTIVE":"SELECT",10,theme.equals(t)?accent:secondary,true));p.addView(r);p.setOnClickListener(v->{theme=t;prefs.edit().putString("theme",theme).apply();shell();});add(p);}
        section("LOCAL DATA");TextView reset=button("RESET ALL APP DATA",false);reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Reset all data?").setMessage("This deletes local camo progress, builds and saved notes.").setNegativeButton("CANCEL",null).setPositiveButton("RESET",(d,w)->{prefs.edit().clear().apply();theme="CODM";page="Home";selectedWeapon="";shell();}).show());add(reset);
        note("Offline-first storage. Progress remains on this device and is not synced to CODM or CODMunity.");
    }
    private void chooseTheme(){String[] a={"CODM Yellow","Material You","Light","Dark"};new AlertDialog.Builder(this).setTitle("Interface theme").setItems(a,(d,w)->{theme=w==0?"CODM":a[w];prefs.edit().putString("theme",theme).apply();shell();}).show();}
}
