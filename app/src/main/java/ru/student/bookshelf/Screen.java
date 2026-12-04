package ru.student.bookshelf;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.gson.Gson;
public abstract class Screen extends Activity {
    static final int BG=0xfff5f4ed, GREEN=0xff31675a, INK=0xff1d302a, MUTED=0xff617069, WHITE=0xffffffff;
    LinearLayout root;
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    @Override public void onCreate(Bundle state){super.onCreate(state);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);root.setPadding(dp(20),dp(14),dp(20),dp(14));setContentView(root);}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    Button button(String s,boolean primary,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(primary?WHITE:GREEN);b.setBackground(shape(primary?GREEN:0xffe3ebe3,14));b.setMinHeight(dp(48));b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setOnClickListener(v->action.run());return b;}
    void add(LinearLayout parent,View v,int bottom){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(bottom);parent.addView(v,lp);}
    void header(String title,boolean back){LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);if(back){Button b=button("‹",false,this::finish);b.setContentDescription("Назад");bar.addView(b,new LinearLayout.LayoutParams(dp(48),dp(48)));}TextView t=text(title,24,INK,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(back)lp.leftMargin=dp(12);bar.addView(t,lp);add(root,bar,18);}
    void open(Book book){startActivity(new Intent(this,DetailsActivity.class).putExtra("book",new Gson().toJson(book)));}
    void favorites(){startActivity(new Intent(this,FavoritesActivity.class));}
}
