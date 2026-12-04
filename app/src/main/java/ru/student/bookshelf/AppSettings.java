package ru.student.bookshelf;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

public final class AppSettings {
    private final SharedPreferences prefs;
    public AppSettings(Context context){prefs=context.getSharedPreferences("appearance",Context.MODE_PRIVATE);}
    public String theme(){String value=prefs.getString("theme","system");return "light".equals(value)||"dark".equals(value)?value:"system";}
    public int textSize(){return Math.max(0,Math.min(2,prefs.getInt("text_size",1)));}
    public float textScale(){return new float[]{0.9f,1f,1.15f}[textSize()];}
    public void theme(String value){if("system".equals(value)||"light".equals(value)||"dark".equals(value))prefs.edit().putString("theme",value).apply();}
    public void textSize(int value){prefs.edit().putInt("text_size",Math.max(0,Math.min(2,value))).apply();}
    public boolean dark(Context context){
        String mode=theme();
        return "dark".equals(mode)||("system".equals(mode)&&(context.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
    }
    public String signature(Context context){return theme()+":"+textSize()+":"+dark(context);}
}
