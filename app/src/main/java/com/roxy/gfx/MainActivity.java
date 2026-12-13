package com.roxy.gfx;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class MainActivity extends Activity {
    private static final int BG=0xff101520, CARD=0xff1b2332, INK=0xffeff6ff, MUTED=0xffaab8cc, ACCENT=0xff5eead4;
    private static final String[] GAMES={"Free Fire India","Free Fire MAX","BGMI","PUBG Mobile (Global)","PUBG Mobile (Korea)","PUBG Mobile (Vietnam)","PUBG Mobile (Taiwan)","PUBG Mobile Lite","Game for Peace","PUBG Mobile (CE)"};
    private static final String[] PKGS={"com.garena.game.ffi","com.dts.freefiremax","com.pubg.imobile","com.tencent.ig","com.pubg.krmobile","com.vng.pubgmobile","com.rekoo.pubgm","com.tencent.iglite","com.tencent.tmgp.pubgmhd","com.tencent.igce"};
    private static final String[] KEYS={"resolution","graphics","fps","aa","style","shadows","shadow_distance","moving_shadows","rendering","textures","effects","api","gpu","sound"};
    private static final String[] LABELS={"Resolution","Graphics","FPS target","Anti-aliasing","Style","Shadows","Shadow distance","Moving shadows","Rendering quality","Texture quality","Effects quality","Graphics API","GPU optimization","Sound quality"};
    private static final String[][] OPTIONS={
        {"Device default","768 × 432","960 × 540","1024 × 576","1152 × 648","1366 × 768","1600 × 900","1920 × 1080","2560 × 1440"},
        {"Game default","Smooth","Balanced","HD","HDR","Ultra HD"},
        {"Game default","30 FPS","40 FPS","60 FPS","90 FPS","120 FPS"},
        {"Game default","Off","On"},
        {"Game default","Classic","Colorful","Realistic","Soft","Movie"},
        {"Game default","Off","On"},
        {"Game default","Low","Medium","High"},
        {"Game default","Off","On"},
        {"Game default","Low","Medium","High"},
        {"Game default","Low","Medium","High"},
        {"Game default","Low","Medium","High"},
        {"Game default","OpenGL","Vulkan"},
        {"Game default","Prefer efficiency","Prefer quality"},
        {"Game default","Low","High"}
    };
    private final Map<String,Spinner> fields=new LinkedHashMap<>();
    private SharedPreferences prefs;
    private LinearLayout page;
    private Spinner game;
    private Switch saveControls;
    private TextView installed,device,notice,saveState;
    private int currentGame=0;
    private boolean ready=false;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("profiles",MODE_PRIVATE);
        currentGame=Math.max(0,Math.min(GAMES.length-1,prefs.getInt("selected_game",0)));
        ScrollView sc=new ScrollView(this); sc.setFillViewport(true); sc.setBackgroundColor(BG);
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(16),dp(16),dp(16),dp(24));
        sc.addView(page,new ScrollView.LayoutParams(-1,-2)); setContentView(sc);
        final int p=dp(16), bottom=dp(24);
        sc.setOnApplyWindowInsetsListener((v,insets)->{
            if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());page.setPadding(p+i.left,p+i.top,p+i.right,bottom+i.bottom);}
            else {page.setPadding(p+insets.getSystemWindowInsetLeft(),p+insets.getSystemWindowInsetTop(),p+insets.getSystemWindowInsetRight(),bottom+insets.getSystemWindowInsetBottom());}
            return insets;
        }); sc.requestApplyInsets();
        TextView brand=label("ROXY GFX",30,INK,true); page.addView(brand);
        page.addView(label("GRAPHICS PROFILE MANAGER  •  NO ADS",12,ACCENT,true));
        TextView sub=label("Save a graphics plan and launch your installed game. Change supported options inside the game itself.",14,MUTED,false); space(page,sub,10);
        LinearLayout games=section("01  SELECT GAME");
        game=spinner(GAMES); games.addView(game); game.setSelection(currentGame);
        installed=label("",13,MUTED,false); space(games,installed,8);
        LinearLayout presets=section("02  QUICK PRESETS");
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        addSmall(row,"Smooth",()->preset(1)); addSmall(row,"Balanced",()->preset(2)); addSmall(row,"Quality",()->preset(3)); presets.addView(row);
        LinearLayout graphics=section("03  GRAPHICS PROFILE");
        for(int i=0;i<KEYS.length;i++){
            TextView t=label(LABELS[i],14,INK,true); space(graphics,t,11);
            Spinner s=spinner(OPTIONS[i]); graphics.addView(s); fields.put(KEYS[i],s);
        }
        saveControls=new Switch(this); saveControls.setText("Remember my manual control notes"); saveControls.setTextColor(INK); space(graphics,saveControls,10);
        EditText notes=new EditText(this); notes.setTextColor(INK);notes.setHintTextColor(MUTED);notes.setHint("Optional: control / sensitivity notes");notes.setTextSize(14);notes.setMinLines(2);notes.setMaxLines(5);notes.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));graphics.addView(notes); this.notes=notes;
        notice=label("These are saved recommendations, not applied game settings. Available options depend on the game and device.",13,MUTED,false);space(graphics,notice,12);
        LinearLayout actions=section("04  SAVE & LAUNCH");
        Button save=button("APPLY / SAVE PROFILE",true); actions.addView(save); save.setOnClickListener(v->saveProfile(true));
        Button run=button("RUN GAME",true);space(actions,run,8);run.setOnClickListener(v->launch());
        Button copy=button("COPY PROFILE CHECKLIST",false);space(actions,copy,8);copy.setOnClickListener(v->{ android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("ROXY GFX profile",summary()));toast("Profile copied");});
        Button reset=button("RESET PROFILE",false);space(actions,reset,8);reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Reset profile?").setMessage("Only saved ROXY preferences for this game will be cleared.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{String prefix=PKGS[currentGame]+".";SharedPreferences.Editor e=prefs.edit();for(String key:KEYS)e.remove(prefix+key);e.remove(prefix+"remember").remove(prefix+"notes").remove(prefix+"saved").apply();loadProfile();toast("Profile reset");}).show());
        saveState=label("",13,MUTED,false);space(actions,saveState,8);
        LinearLayout stats=section("05  DEVICE STATUS");device=label("",14,INK,false);stats.addView(device);
        Button refresh=button("REFRESH DEVICE STATUS",false);space(stats,refresh,8);refresh.setOnClickListener(v->refreshStatus());
        Button display=button("OPEN ANDROID DISPLAY SETTINGS",false);space(stats,display,8);display.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));}catch(ActivityNotFoundException e){toast("Display settings unavailable");}});
        TextView foot=label("Independent companion app. No ads, analytics, root, Shizuku, storage access, overlays or game-file changes. Actual game FPS is not measured here.",12,MUTED,false);space(page,foot,16);
        loadProfile();ready=true;
        game.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){} public void onItemSelected(AdapterView<?> p,View v,int pos,long id){if(ready&&currentGame!=pos){currentGame=pos;prefs.edit().putInt("selected_game",pos).apply();loadProfile();refreshStatus();}}});
        refreshStatus();
    }
    private EditText notes;
    private void loadProfile(){
        String prefix=PKGS[currentGame]+".";
        for(int i=0;i<KEYS.length;i++)fields.get(KEYS[i]).setSelection(Math.max(0,Math.min(OPTIONS[i].length-1,prefs.getInt(prefix+KEYS[i],0))));
        saveControls.setChecked(prefs.getBoolean(prefix+"remember",false));notes.setText(prefs.getString(prefix+"notes",""));
        saveState.setText(prefs.contains(prefix+"saved")?"Saved profile loaded.":"No saved profile for this game yet.");
    }
    private void preset(int mode){
        int[] indices= mode==1?new int[]{0,1,3,1,0,1,1,1,1,1,1,0,1,1}:mode==2?new int[]{0,2,3,1,0,1,2,1,2,2,2,0,1,0}:new int[]{0,3,3,2,0,2,3,2,3,3,3,0,2,2};
        for(int i=0;i<KEYS.length;i++)fields.get(KEYS[i]).setSelection(indices[i]);
        saveState.setText("Preset selected. Save to keep it.");
    }
    private void saveProfile(boolean confirm){
        String prefix=PKGS[currentGame]+".";SharedPreferences.Editor e=prefs.edit();
        for(String key:KEYS)e.putInt(prefix+key,fields.get(key).getSelectedItemPosition());
        e.putBoolean(prefix+"remember",saveControls.isChecked()).putString(prefix+"notes",saveControls.isChecked()?notes.getText().toString():"").putBoolean(prefix+"saved",true).putInt("selected_game",currentGame).apply();
        saveState.setText("Profile saved locally. No game files changed.");
        if(confirm)new AlertDialog.Builder(this).setTitle("Profile saved").setMessage("Your plan has been stored on this device. Open the game's graphics menu and choose the supported options manually.\n\n"+summary()).setPositiveButton("OK",null).show();
    }
    private String summary(){StringBuilder s=new StringBuilder(GAMES[currentGame]);for(int i=0;i<KEYS.length;i++){int j=fields.get(KEYS[i]).getSelectedItemPosition();if(j>0)s.append('\n').append(LABELS[i]).append(": ").append(OPTIONS[i][j]);}if(saveControls.isChecked()&&notes.length()>0)s.append("\nNotes: ").append(notes.getText());return s.toString();}
    private void launch(){saveProfile(false);Intent i=getPackageManager().getLaunchIntentForPackage(PKGS[currentGame]);if(i!=null){try{startActivity(i);return;}catch(ActivityNotFoundException|SecurityException ignored){}}
        final String pkg=PKGS[currentGame];new AlertDialog.Builder(this).setTitle(GAMES[currentGame]+" unavailable").setMessage("No launchable installation was detected. You can open its Google Play listing.").setNegativeButton("Cancel",null).setPositiveButton("Open Google Play",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id="+pkg)));}catch(ActivityNotFoundException|SecurityException e){toast("No browser or store available");}}).show();}
    @Override public void onResume(){super.onResume();if(ready)refreshStatus();}
    private void refreshStatus(){
        boolean found=getPackageManager().getLaunchIntentForPackage(PKGS[currentGame])!=null;installed.setText(found?"Installed • ready to launch":"Not detected • install separately");installed.setTextColor(found?ACCENT:MUTED);
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));int temp=b==null?Integer.MIN_VALUE:b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,Integer.MIN_VALUE);int level=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);int scale=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        float hz=getWindowManager().getDefaultDisplay().getRefreshRate();
        String txt=String.format(Locale.US,"Display refresh rate: %.1f Hz\nAvailable RAM: %.2f / %.2f GB\nBattery: %s\nBattery temperature: %s\nAndroid: %s",hz,mi.availMem/1073741824.0,mi.totalMem/1073741824.0,level>=0&&scale>0?Math.round(level*100f/scale)+"%":"Unavailable",temp==Integer.MIN_VALUE?"Unavailable":String.format(Locale.US,"%.1f °C",temp/10.0),android.os.Build.VERSION.RELEASE);device.setText(txt);
    }
    private int dp(float x){return (int)(getResources().getDisplayMetrics().density*x+.5f);}
    private GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private TextView label(String text,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(text);t.setTextSize(sp);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void space(LinearLayout parent,View v,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);parent.addView(v,lp);}
    private LinearLayout section(String name){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),dp(14),dp(14),dp(14));c.setBackground(bg(CARD,14));space(page,c,14);TextView title=label(name,13,ACCENT,true);c.addView(title);return c;}
    private Spinner spinner(String[] items){Spinner s=new Spinner(this,Spinner.MODE_DROPDOWN);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,items);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setMinimumHeight(dp(48));return s;}
    private Button button(String title,boolean primary){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(primary?BG:INK);b.setBackground(bg(primary?ACCENT:0xff324052,10));b.setMinHeight(dp(48));return b;}
    private void addSmall(LinearLayout row,String name,Runnable action){Button b=button(name,false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(3),dp(8),dp(3),0);row.addView(b,lp);b.setOnClickListener(v->action.run());}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
