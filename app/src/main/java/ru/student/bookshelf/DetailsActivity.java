package ru.student.bookshelf;
import android.os.Bundle;
import android.app.AlertDialog;
import android.view.View;
import java.util.*;
import android.view.Gravity;
import android.widget.*;
import com.bumptech.glide.Glide;
import com.google.gson.*;
import retrofit2.*;
public class DetailsActivity extends Screen {
    private Call<JsonObject> request;private Book book;private Favorites favorites;private Button favorite;private TextView description, librarySummary;private Button editLibrary;
    @Override public void onCreate(Bundle state){super.onCreate(state);header("О книге",true);
        try{book=new Gson().fromJson(getIntent().getStringExtra("book"),Book.class);}catch(RuntimeException ignored){}if(book==null||book.key==null){finish();return;}favorites=new Favorites(this);Book saved=favorites.find(book);if(saved!=null&&saved.description!=null)book.description=saved.description;
        ScrollView scroll=new ScrollView(this);LinearLayout content=column();scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout showcase=panel(SOFT);ImageView cover=new ImageView(this);cover.setScaleType(ImageView.ScaleType.FIT_CENTER);cover.setBackground(shape(SOFT,16));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(160),dp(230));cp.gravity=Gravity.CENTER_HORIZONTAL;cp.bottomMargin=dp(20);showcase.addView(cover,cp);add(showcase,text(book.key!=null&&book.key.startsWith("gutenberg:")?"PROJECT GUTENBERG • ОФЛАЙН":"OPEN LIBRARY • КАТАЛОГ",12,GREEN,true),0);add(content,showcase,18);Glide.with(this).load(book.coverUrl("L")).override(dp(160),dp(230)).fitCenter().placeholder(R.drawable.ic_books).error(R.drawable.ic_books).into(cover);
        add(content,text(book.name(),26,INK,true),8);add(content,text(book.author(),17,MUTED,false),16);LinearLayout facts=panel(WHITE);add(facts,text("Сведения",18,INK,true),10);add(facts,text("Первая публикация: "+book.yearText(),15,GREEN,false),6);if(book.pages!=null)add(facts,text("Страниц (примерно): "+book.pages,15,MUTED,false),6);if(book.language!=null&&!book.language.isEmpty())add(facts,text("Язык: "+String.join(", ",book.language),14,MUTED,false),0);add(content,facts,16);
        LinearLayout library=panel(WHITE);add(library,text("Моя библиотека",21,INK,true),10);
        favorite=button("",true,this::toggleFavorite);add(library,favorite,8);
        librarySummary=text("",15,MUTED,false);add(library,librarySummary,10);
        editLibrary=button("Статус, оценка и заметки",false,this::editPersonal);add(library,editLibrary,0);add(content,library,16);refreshLibrary();
        LinearLayout details=panel(WHITE);add(details,text("Описание",21,INK,true),8);description=text(book.description==null?"Загрузка описания…":book.description,16,MUTED,false);description.setLineSpacing(dp(4),1f);add(details,description,0);add(content,details,16);nav(false);
        if(book.description==null)loadDescription();}
    @Override protected void onResume(){super.onResume();if(favorites!=null&&book!=null&&editLibrary!=null)refreshLibrary();}
    private void refreshLibrary(){
        Book saved=favorites.find(book);boolean exists=saved!=null;
        favorite.setText(exists?"Убрать из библиотеки":"Добавить в избранное");
        editLibrary.setVisibility(exists?View.VISIBLE:View.GONE);
        if(!exists){librarySummary.setText("Сохраните книгу, чтобы отмечать прогресс и писать заметки.");return;}
        String rating=saved.personalRating>0?" · Оценка "+saved.personalRating+"/5":"";
        String progress=saved.pagesRead>0?"\nПрочитано страниц: "+saved.pagesRead:"";
        String shelves=saved.collectionNames().isEmpty()?"":"\nКоллекции: "+String.join(", ",saved.collectionNames());
        String note=saved.note().isEmpty()?"":"\n\nЗаметка: "+saved.note();
        librarySummary.setText(saved.statusLabel()+rating+progress+shelves+note);
    }
    private void toggleFavorite(){
        if(favorites.has(book)){
            new AlertDialog.Builder(this).setTitle("Убрать книгу?")
                .setMessage("Статус, оценка, прогресс и заметки этой книги будут удалены.")
                .setNegativeButton("Отмена",null).setPositiveButton("Убрать",(d,w)->{favorites.toggle(book);refreshLibrary();}).show();
        }else{favorites.toggle(book);refreshLibrary();Toast.makeText(this,"Книга сохранена",Toast.LENGTH_SHORT).show();}
    }
    private void editPersonal(){
        Book saved=favorites.find(book);if(saved==null)return;
        ScrollView scroll=new ScrollView(this);LinearLayout form=column();form.setPadding(dp(20),dp(8),dp(20),dp(8));scroll.addView(form);
        String[] statuses={"planned","reading","finished"};
        Spinner status=new Spinner(this);
        ArrayAdapter<String> choices=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,new String[]{"Хочу прочитать","Читаю","Прочитано"});
        choices.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);status.setAdapter(choices);status.setSelection(Math.max(0,Arrays.asList(statuses).indexOf(saved.status())));
        add(form,text("Статус чтения",15,INK,true),4);add(form,status,12);
        add(form,text("Личная оценка",15,INK,true),4);
        RatingBar rating=new RatingBar(this);rating.setNumStars(5);rating.setStepSize(1f);rating.setRating(saved.personalRating);
        form.addView(rating,new LinearLayout.LayoutParams(-2,-2));
        add(form,button("Снять оценку",false,()->rating.setRating(0)),12);
        add(form,text("Прочитано страниц",15,INK,true),4);
        EditText pages=new EditText(this);pages.setSingleLine(true);pages.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);pages.setHint("0");pages.setText(String.valueOf(saved.pagesRead));add(form,pages,12);
        add(form,text("Личные заметки",15,INK,true),4);
        EditText note=new EditText(this);note.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);note.setMinLines(3);note.setGravity(Gravity.TOP|Gravity.START);note.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4000)});note.setText(saved.note());add(form,note,12);
        add(form,text("Коллекции",15,INK,true),4);
        List<CheckBox> checks=new ArrayList<>();
        List<String> names=favorites.collections();
        if(names.isEmpty())add(form,text("Создайте коллекцию на экране библиотеки.",13,MUTED,false),8);
        for(String name:names){CheckBox check=new CheckBox(this);check.setText(name);check.setChecked(saved.collectionNames().contains(name));checks.add(check);add(form,check,2);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Моя книга").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn->{
            int read;try{String raw=pages.getText().toString().trim();read=raw.isEmpty()?0:Integer.parseInt(raw);if(read<0||read>1000000)throw new NumberFormatException();}
            catch(NumberFormatException e){pages.setError("Введите число от 0 до 1000000");return;}
            List<String> selected=new ArrayList<>();for(int i=0;i<checks.size();i++)if(checks.get(i).isChecked())selected.add(names.get(i));
            if(favorites.edit(book,statuses[status.getSelectedItemPosition()],(int)rating.getRating(),note.getText().toString(),read,selected)){refreshLibrary();dialog.dismiss();}
            else Toast.makeText(this,"Не удалось сохранить изменения",Toast.LENGTH_SHORT).show();
        }));dialog.show();
    }
    private void loadDescription(){if(book.key==null){description.setText("Описание недоступно.");return;}String id=book.key.substring(book.key.lastIndexOf('/')+1);if(!id.matches("OL[0-9]+W")){description.setText("Описание недоступно.");return;}
        request=LibraryApi.create().work(id);request.enqueue(new Callback<JsonObject>(){public void onResponse(Call<JsonObject> c,Response<JsonObject> r){if(c.isCanceled()||isDestroyed()||isFinishing())return;if(!r.isSuccessful()||r.body()==null){description.setText("Не удалось загрузить описание.");return;}JsonElement d=r.body().get("description");if(d!=null&&d.isJsonObject())d=d.getAsJsonObject().get("value");if(d!=null&&d.isJsonPrimitive()){book.description=d.getAsString();description.setText(book.description);favorites.update(book);}else description.setText("Описание отсутствует в каталоге.");}public void onFailure(Call<JsonObject> c,Throwable t){if(!c.isCanceled()&&!isDestroyed()&&!isFinishing())description.setText("Описание недоступно без интернета.");}});}
    @Override protected void onDestroy(){if(request!=null)request.cancel();super.onDestroy();}
}
