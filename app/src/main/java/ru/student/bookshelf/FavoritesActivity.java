package ru.student.bookshelf;
import android.os.Bundle;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class FavoritesActivity extends Screen {
    BookAdapter adapter;TextView status;
    @Override public void onCreate(Bundle state){super.onCreate(state);header("Моё избранное",true);status=text("",16,MUTED,false);add(root,status,16);RecyclerView list=new RecyclerView(this);list.setLayoutManager(new LinearLayoutManager(this));adapter=new BookAdapter(this);list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));}
    @Override protected void onResume(){super.onResume();List<Book> books=new Favorites(this).all();adapter.setBooks(books);status.setText(books.isEmpty()?"Ваша коллекция пока пуста. Найдите книгу и добавьте её в избранное.":"Сохранено книг: "+books.size());}
}
