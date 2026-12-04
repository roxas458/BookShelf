package ru.student.bookshelf;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import com.bumptech.glide.Glide;
import com.google.gson.*;
import retrofit2.*;
public class DetailsActivity extends Screen {
    private Call<JsonObject> request;private Book book;private Favorites favorites;private Button favorite;private TextView description;
    @Override public void onCreate(Bundle state){super.onCreate(state);header("О книге",true);
        try{book=new Gson().fromJson(getIntent().getStringExtra("book"),Book.class);}catch(RuntimeException ignored){}if(book==null){finish();return;}favorites=new Favorites(this);
        ScrollView scroll=new ScrollView(this);LinearLayout content=column();scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout showcase=panel(0xffe6ede3);ImageView cover=new ImageView(this);cover.setScaleType(ImageView.ScaleType.FIT_CENTER);cover.setBackground(shape(0xffe3ebe3,16));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(160),dp(230));cp.gravity=Gravity.CENTER_HORIZONTAL;cp.bottomMargin=dp(20);showcase.addView(cover,cp);add(showcase,text(book.key!=null&&book.key.startsWith("gutenberg:")?"PROJECT GUTENBERG • ОФЛАЙН":"OPEN LIBRARY • КАТАЛОГ",12,GREEN,true),0);add(content,showcase,18);Glide.with(this).load(book.coverUrl("L")).placeholder(R.drawable.ic_books).error(R.drawable.ic_books).into(cover);
        add(content,text(book.name(),26,INK,true),8);add(content,text(book.author(),17,MUTED,false),16);LinearLayout facts=panel(WHITE);add(facts,text("Сведения",18,INK,true),10);add(facts,text("Первая публикация: "+book.yearText(),15,GREEN,false),6);if(book.pages!=null)add(facts,text("Страниц (примерно): "+book.pages,15,MUTED,false),6);if(book.language!=null&&!book.language.isEmpty())add(facts,text("Язык: "+String.join(", ",book.language),14,MUTED,false),0);add(content,facts,16);
        favorite=button(favorites.has(book)?"Убрать из избранного":"Добавить в избранное",true,()->{boolean saved=favorites.toggle(book);favorite.setText(saved?"Убрать из избранного":"Добавить в избранное");Toast.makeText(this,saved?"Книга сохранена":"Книга удалена",Toast.LENGTH_SHORT).show();});add(content,favorite,22);
        LinearLayout details=panel(WHITE);add(details,text("Описание",21,INK,true),8);description=text(book.description==null?"Загрузка описания…":book.description,16,MUTED,false);description.setLineSpacing(dp(4),1f);add(details,description,0);add(content,details,16);nav(false);
        if(book.description==null)loadDescription();}
    private void loadDescription(){if(book.key==null){description.setText("Описание недоступно.");return;}String id=book.key.substring(book.key.lastIndexOf('/')+1);if(!id.matches("OL[0-9]+W")){description.setText("Описание недоступно.");return;}
        request=LibraryApi.create().work(id);request.enqueue(new Callback<JsonObject>(){public void onResponse(Call<JsonObject> c,Response<JsonObject> r){if(c.isCanceled()||isDestroyed()||isFinishing())return;if(!r.isSuccessful()||r.body()==null){description.setText("Не удалось загрузить описание.");return;}JsonElement d=r.body().get("description");if(d!=null&&d.isJsonObject())d=d.getAsJsonObject().get("value");if(d!=null&&d.isJsonPrimitive()){book.description=d.getAsString();description.setText(book.description);favorites.update(book);}else description.setText("Описание отсутствует в каталоге.");}public void onFailure(Call<JsonObject> c,Throwable t){if(!c.isCanceled()&&!isDestroyed()&&!isFinishing())description.setText("Описание недоступно без интернета.");}});}
    @Override protected void onDestroy(){if(request!=null)request.cancel();super.onDestroy();}
}
