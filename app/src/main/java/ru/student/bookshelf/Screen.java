package ru.student.bookshelf;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.gson.Gson;
public abstract class Screen extends Activity {
    int BG,GREEN,INK,MUTED,WHITE,SOFT,HERO,ON_HERO,HERO_MUTED;
    private int primaryText;
    private String appearanceSignature;
    LinearLayout root;
    @Override protected void attachBaseContext(Context base){
        Configuration config=new Configuration(base.getResources().getConfiguration());
        config.fontScale=config.fontScale*new AppSettings(base).textScale();
        super.attachBaseContext(base.createConfigurationContext(config));
    }
    @Override public void onCreate(Bundle state){
        AppSettings settings=new AppSettings(this);boolean dark=settings.dark(this);
        setTheme(dark?R.style.AppThemeDark:R.style.AppTheme);
        appearanceSignature=settings.signature(this);
        BG=dark?0xff121b18:0xfff7f5ef;
        GREEN=dark?0xff9dd7bc:0xff24594c;
        INK=dark?0xffe8f0ea:0xff172e28;
        MUTED=dark?0xffa9bdb1:0xff596b62;
        WHITE=dark?0xff202e28:0xffffffff;
        SOFT=dark?0xff2b4035:0xffe6ede3;
        HERO=dark?0xff294d40:0xff24594c;
        ON_HERO=0xfff7faf7;HERO_MUTED=0xffd4e9df;
        primaryText=dark?0xff132b20:0xffffffff;
        super.onCreate(state);
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        root.setPadding(dp(20),dp(14),dp(20),dp(14));setContentView(root);
    }
    @Override protected void onResume(){
        super.onResume();if(appearanceSignature!=null&&!appearanceSignature.equals(new AppSettings(this).signature(this)))recreate();
    }
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    Button button(String s,boolean primary,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(primary?primaryText:GREEN);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22777777),shape(primary?GREEN:SOFT,16),null));b.setMinHeight(dp(48));b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setOnClickListener(v->action.run());return b;}
    void add(LinearLayout parent,View v,int bottom){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(bottom);parent.addView(v,lp);}
    void header(String title,boolean back){
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
        if(back){Button b=button("‹",false,this::finish);b.setContentDescription("Назад");bar.addView(b,new LinearLayout.LayoutParams(dp(48),dp(48)));}
        TextView t=text(title,24,INK,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(back)lp.leftMargin=dp(12);bar.addView(t,lp);
        if(this instanceof SearchActivity){Button settings=button("⚙",false,()->startActivity(new Intent(this,SettingsActivity.class)));settings.setContentDescription("Настройки");bar.addView(settings,new LinearLayout.LayoutParams(dp(48),dp(48)));}
        add(root,bar,18);
    }
    void open(Book book){startActivity(new Intent(this,DetailsActivity.class).putExtra("book",new Gson().toJson(book)));}
    LinearLayout scrollBody(){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout body=column();scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return body;}
    LinearLayout panel(int color){LinearLayout box=column();box.setBackground(shape(color,22));box.setPadding(dp(18),dp(18),dp(18),dp(18));return box;}
    void nav(boolean library){
        LinearLayout bar=new LinearLayout(this);bar.setPadding(0,dp(12),0,0);
        Button search=button("⌕  Поиск",!library,()->{if(!(this instanceof SearchActivity))startActivity(new Intent(this,SearchActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));});
        Button saved=button("♡  Библиотека",library,()->{if(!(this instanceof FavoritesActivity))favorites();});
        LinearLayout.LayoutParams first=new LinearLayout.LayoutParams(0,-2,1);first.rightMargin=dp(8);bar.addView(search,first);bar.addView(saved,new LinearLayout.LayoutParams(0,-2,1));add(root,bar,0);
    }
    void favorites(){startActivity(new Intent(this,FavoritesActivity.class));}
}
