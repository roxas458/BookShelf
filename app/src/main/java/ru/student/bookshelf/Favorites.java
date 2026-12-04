package ru.student.bookshelf;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.*;

public class Favorites {
    private static final Object LOCK=new Object();
    private final SharedPreferences prefs;
    private final Gson gson=new Gson();
    public Favorites(Context context){prefs=context.getSharedPreferences("books",Context.MODE_PRIVATE);}
    public List<Book> all(){
        synchronized(LOCK){
            try{
                List<Book> list=gson.fromJson(prefs.getString("favorites","[]"),new TypeToken<ArrayList<Book>>(){}.getType());
                if(list==null)return new ArrayList<>();
                list.removeIf(b->b==null||b.key==null);
                return list;
            }catch(RuntimeException e){return new ArrayList<>();}
        }
    }
    private void save(List<Book> list){prefs.edit().putString("favorites",gson.toJson(list)).apply();}
    public Book find(Book b){
        if(b==null||b.key==null)return null;
        for(Book item:all())if(b.key.equals(item.key))return item;
        return null;
    }
    public boolean has(Book b){return find(b)!=null;}
    public boolean toggle(Book b){
        if(b==null||b.key==null)return false;
        synchronized(LOCK){
            List<Book> list=all();boolean removed=list.removeIf(item->b.key.equals(item.key));
            if(!removed){
                Book copy=gson.fromJson(gson.toJson(b),Book.class);
                copy.readingStatus="planned";copy.personalRating=0;copy.personalNote="";copy.pagesRead=0;
                copy.savedAt=System.currentTimeMillis();copy.completedAt=0;copy.collections=new ArrayList<>();
                list.add(0,copy);
            }
            save(list);return !removed;
        }
    }
    /** Merge fetched details into a saved book without overwriting personal data. */
    public void update(Book b){
        if(b==null||b.key==null)return;
        synchronized(LOCK){
            List<Book> list=all();
            for(Book item:list)if(b.key.equals(item.key)){
                if(b.description!=null&&!b.description.trim().isEmpty())item.description=b.description;
                if(b.title!=null)item.title=b.title;if(b.authors!=null)item.authors=b.authors;
                if(b.cover!=null)item.cover=b.cover;if(b.year!=null)item.year=b.year;
                if(b.pages!=null)item.pages=b.pages;if(b.language!=null)item.language=b.language;
                save(list);return;
            }
        }
    }
    public boolean edit(Book b,String status,int rating,String note,int pages,List<String> shelves){
        if(b==null||b.key==null)return false;
        if(!Arrays.asList("planned","reading","finished").contains(status)||rating<0||rating>5||pages<0)return false;
        synchronized(LOCK){
            List<Book> list=all();
            for(Book item:list)if(b.key.equals(item.key)){
                if("finished".equals(status)&&(!"finished".equals(item.status())||item.completedAt==0))item.completedAt=System.currentTimeMillis();
                if(!"finished".equals(status))item.completedAt=0;
                item.readingStatus=status;item.personalRating=rating;
                item.personalNote=note==null?"":note;item.pagesRead=pages;
                if(item.savedAt==0)item.savedAt=System.currentTimeMillis();
                if(b.description!=null)item.description=b.description;
                item.collections=new ArrayList<>();
                List<String> allowed=collections();
                if(shelves!=null)for(String shelf:shelves)if(allowed.contains(shelf)&&!item.collections.contains(shelf))item.collections.add(shelf);
                save(list);return true;
            }
            return false;
        }
    }
    public List<String> collections(){
        synchronized(LOCK){
            try{
                List<String> list=gson.fromJson(prefs.getString("collections","[]"),new TypeToken<ArrayList<String>>(){}.getType());
                if(list==null)return new ArrayList<>();list.removeIf(s->s==null||s.trim().isEmpty());return list;
            }catch(RuntimeException e){return new ArrayList<>();}
        }
    }
    public String addCollection(String name){
        name=name==null?"":name.trim();
        if(name.isEmpty()||name.length()>40)return "Введите название (1–40 символов)";
        synchronized(LOCK){
            List<String> list=collections();
            for(String old:list)if(old.equalsIgnoreCase(name))return "Такая коллекция уже существует";
            if(list.size()>=50)return "Можно создать до 50 коллекций";
            list.add(name);prefs.edit().putString("collections",gson.toJson(list)).apply();return null;
        }
    }
    public void deleteCollection(String name){
        synchronized(LOCK){
            List<String> shelves=collections();shelves.remove(name);
            List<Book> list=all();
            for(Book book:list)if(book.collections!=null)book.collections.removeIf(name::equals);
            prefs.edit().putString("collections",gson.toJson(shelves)).putString("favorites",gson.toJson(list)).apply();
        }
    }

    public static final class Backup {
        public int schema;
        public List<Book> books;
        public List<String> collections;
    }
    public String exportJson(){
        synchronized(LOCK){
            Backup backup=new Backup();backup.schema=1;backup.books=all();backup.collections=collections();return gson.toJson(backup);
        }
    }
    public static Backup parseBackup(String json){
        Backup b=new Gson().fromJson(json,Backup.class);
        if(b==null||b.schema!=1||b.books==null||b.collections==null||b.books.size()>10000||b.collections.size()>50)
            throw new IllegalArgumentException("Неподдерживаемый формат резервной копии");
        Set<String> keys=new HashSet<>();Set<String> names=new HashSet<>();
        for(String name:b.collections){
            if(name==null||name.trim().isEmpty()||name.length()>40||!name.equals(name.trim())||!names.add(name.toLowerCase(Locale.ROOT)))
                throw new IllegalArgumentException("Некорректная коллекция");
        }
        for(Book item:b.books){
            if(item==null||item.key==null||!item.key.matches("(/works/)?OL[0-9]+W|gutenberg:[0-9]+")||!keys.add(item.key)
                    ||item.personalRating<0||item.personalRating>5||item.pagesRead<0||item.pagesRead>1000000
                    ||item.note().length()>4000||item.savedAt<0||item.completedAt<0
                    ||(item.readingStatus!=null&&!Arrays.asList("planned","reading","finished").contains(item.readingStatus)))
                throw new IllegalArgumentException("Некорректная запись книги");
            if(item.title!=null&&item.title.length()>4000||item.description!=null&&item.description.length()>500000)
                throw new IllegalArgumentException("Слишком длинные данные книги");
            if(item.authors!=null&&(item.authors.size()>500||item.authors.contains(null))||item.language!=null&&(item.language.size()>500||item.language.contains(null)))
                throw new IllegalArgumentException("Некорректные данные книги");
            if(item.collections!=null&&(item.collections.size()>50||!b.collections.containsAll(item.collections)))
                throw new IllegalArgumentException("Некорректная принадлежность к коллекциям");
        }
        return b;
    }
    /** Merge imported records atomically; current personal data wins on conflicts. */
    public int mergeBackup(Backup backup){
        synchronized(LOCK){
            List<Book> current=all();List<String> shelves=collections();
            Map<String,String> canonical=new HashMap<>();
            for(String shelf:shelves)canonical.put(shelf.toLowerCase(Locale.ROOT),shelf);
            for(String name:backup.collections){
                String key=name.toLowerCase(Locale.ROOT);
                if(!canonical.containsKey(key)){if(shelves.size()>=50)throw new IllegalArgumentException("Общий лимит — 50 коллекций");shelves.add(name);canonical.put(key,name);}
            }
            Set<String> keys=new HashSet<>();for(Book item:current)keys.add(item.key);
            int added=0;
            for(Book item:backup.books){
                if(!keys.add(item.key))continue;
                if(current.size()>=10000)throw new IllegalArgumentException("Общий лимит импорта — 10000 книг");
                List<String> mapped=new ArrayList<>();
                for(String name:item.collectionNames()){String actual=canonical.get(name.toLowerCase(Locale.ROOT));if(actual!=null&&!mapped.contains(actual))mapped.add(actual);}
                item.collections=mapped;current.add(item);added++;
            }
            boolean ok=prefs.edit().putString("collections",gson.toJson(shelves)).putString("favorites",gson.toJson(current)).commit();
            if(!ok)throw new IllegalStateException("Не удалось записать резервную копию");
            return added;
        }
    }
}
