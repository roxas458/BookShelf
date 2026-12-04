package ru.student.bookshelf;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.*;
import java.util.*;
import java.util.regex.*;
public final class OfflineCatalog {
    private static synchronized File prepare(Context c)throws IOException{
        File dest=new File(c.getFilesDir(),"gutenberg-v3.db");
        File tmp=new File(c.getFilesDir(),"gutenberg-v3.tmp");
        long expected;
        try(android.content.res.AssetFileDescriptor fd=c.getAssets().openFd("gutenberg.db")){expected=fd.getLength();}
        long installed=0;
        try{installed=c.getPackageManager().getPackageInfo(c.getPackageName(),0).lastUpdateTime;}
        catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
        android.content.SharedPreferences prefs=c.getSharedPreferences("catalog",Context.MODE_PRIVATE);
        if(dest.isFile()&&dest.length()==expected&&prefs.getLong("installed",-1)==installed)return dest;
        if(tmp.exists())tmp.delete();
        if(c.getFilesDir().getUsableSpace()<expected+1048576L)throw new IOException("Insufficient disk space");
        long copied=0;
        try(InputStream in=c.getAssets().open("gutenberg.db");FileOutputStream out=new FileOutputStream(tmp)){
            byte[] buf=new byte[65536];int n;
            while((n=in.read(buf))!=-1){
                if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
                out.write(buf,0,n);copied+=n;
            }
            out.getFD().sync();
        }catch(IOException e){tmp.delete();throw e;}
        if(copied!=expected){tmp.delete();throw new IOException("Incomplete catalog");}
        try{android.system.Os.rename(tmp.getAbsolutePath(),dest.getAbsolutePath());}
        catch(android.system.ErrnoException e){tmp.delete();throw new IOException("Catalog installation failed",e);}
        prefs.edit().putLong("installed",installed).apply();
        new File(c.getFilesDir(),"gutenberg-v2.db").delete();
        return dest;
    }
    public static List<Book> search(Context context,String input,boolean author)throws IOException{
        List<Book> result=new ArrayList<>();List<String> words=new ArrayList<>();
        Matcher m=Pattern.compile("[\\p{L}\\p{N}]+").matcher(input);String field=author?"authors":"title";
        while(m.find()&&words.size()<8)words.add(field+":"+m.group()+"*");if(words.isEmpty())return result;
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(prepare(context).getPath(),null,SQLiteDatabase.OPEN_READONLY);
            Cursor c=db.rawQuery("SELECT b.id,b.title,b.authors,b.language,b.subjects,b.shelves FROM books_fts JOIN books b ON b.id=books_fts.docid WHERE books_fts MATCH ? ORDER BY b.title COLLATE NOCASE LIMIT 60",new String[]{String.join(" ",words)})){
            while(c.moveToNext()){
                Book book=new Book();book.key="gutenberg:"+c.getInt(0);book.title=c.getString(1);
                String a=c.getString(2);book.authors=a.isEmpty()?Collections.emptyList():Arrays.asList(a.split("; "));
                book.language=Arrays.asList(c.getString(3).split(";"));
                book.description="Источник: Project Gutenberg. Офлайн-библиографическая запись.\n\nТемы: "+(c.getString(4).isEmpty()?"не указаны":c.getString(4))+"\n\nКатегории: "+(c.getString(5).isEmpty()?"не указаны":c.getString(5));result.add(book);
            }
        }return result;
    }
}
