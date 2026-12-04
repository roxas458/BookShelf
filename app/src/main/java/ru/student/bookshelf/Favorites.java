package ru.student.bookshelf;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
public class Favorites {
    private final SharedPreferences prefs;
    private final Gson gson=new Gson();
    public Favorites(Context context){prefs=context.getSharedPreferences("books",Context.MODE_PRIVATE);}
    public List<Book> all(){try { List<Book> list=gson.fromJson(prefs.getString("favorites","[]"),new TypeToken<ArrayList<Book>>(){}.getType()); return list==null?new ArrayList<>():list; }catch(RuntimeException e){return new ArrayList<>();}}
    public boolean has(Book b){if(b.key==null)return false; for(Book item:all())if(b.key.equals(item.key))return true;return false;}
    public boolean toggle(Book b){if(b.key==null)return false; List<Book> list=all(); boolean removed=list.removeIf(item->b.key.equals(item.key)); if(!removed)list.add(0,b);prefs.edit().putString("favorites",gson.toJson(list)).apply();return !removed;}
    public void update(Book b){List<Book> list=all();for(int i=0;i<list.size();i++)if(b.key!=null&&b.key.equals(list.get(i).key)){list.set(i,b);prefs.edit().putString("favorites",gson.toJson(list)).apply();return;}}
}
