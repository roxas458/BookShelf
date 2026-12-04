package ru.student.bookshelf;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.*;
import java.util.*;
import java.util.regex.*;
public final class OfflineCatalog {
    private static synchronized File prepare(Context c)throws IOException{
        File dest=new File(c.getFilesDir(),"gutenberg-v2.db");
        if(dest.isFile()&&dest.length()>1000000)return dest;
        File tmp=new File(c.getFilesDir(),"gutenberg-v2.tmp");
        try(InputStream in=c.getAssets().open("gutenberg.db");OutputStream out=new BufferedOutputStream(new FileOutputStream(tmp))){
            byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }catch(IOException e){tmp.delete();throw e;}
        if(!tmp.renameTo(dest)){tmp.delete();throw new IOException("Catalog installation failed");}return dest;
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
