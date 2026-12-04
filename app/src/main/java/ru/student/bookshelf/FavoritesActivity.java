package ru.student.bookshelf;
import android.os.Bundle;
import android.app.AlertDialog;
import android.view.View;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class FavoritesActivity extends Screen {
    private BookAdapter adapter;private TextView status,results;private Spinner reading,collection,sorting;
    private EditText search;private Favorites library;
    private List<String> shelfNames=new ArrayList<>();
    private boolean updating;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);library=new Favorites(this);header("Моя библиотека",true);
        LinearLayout banner=panel(HERO);add(banner,text("Личная библиотека",24,ON_HERO,true),6);
        status=text("",14,HERO_MUTED,false);add(banner,status,8);
        add(banner,button("Статистика чтения",false,this::statistics),0);add(root,banner,12);
        LinearLayout filters=panel(WHITE);
        LinearLayout bar=new LinearLayout(this);
        reading=new Spinner(this);reading.setId(2001);reading.setAdapter(items(new String[]{"Все статусы","Хочу прочитать","Читаю","Прочитано"}));
        collection=new Spinner(this);collection.setId(2002);
        bar.addView(reading,new LinearLayout.LayoutParams(0,-2,1));bar.addView(collection,new LinearLayout.LayoutParams(0,-2,1));add(filters,bar,4);
        sorting=new Spinner(this);sorting.setId(2003);sorting.setAdapter(items(new String[]{"Недавно добавленные","По названию","По оценке","По прогрессу"}));
        add(filters,sorting,4);
        search=new EditText(this);search.setId(2004);search.setSingleLine(true);search.setHint("Поиск в моей библиотеке");search.setTextSize(14);add(filters,search,6);
        Button filterToggle=button("Фильтры библиотеки",false,()->{boolean open=filters.getVisibility()!=View.VISIBLE;filters.setVisibility(open?View.VISIBLE:View.GONE);});
        add(root,filterToggle,8);add(root,filters,8);filters.setVisibility(View.GONE);
        add(root,button("Коллекции",false,this::manageCollections),8);
        results=text("",13,MUTED,false);add(root,results,6);
        RecyclerView list=new RecyclerView(this);list.setLayoutManager(new LinearLayoutManager(this));adapter=new BookAdapter(this);list.setAdapter(adapter);
        root.addView(list,new LinearLayout.LayoutParams(-1,0,1));nav(true);
        AdapterView.OnItemSelectedListener listener=new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View view,int index,long id){if(!updating)render();}
            public void onNothingSelected(AdapterView<?> p){}
        };
        reading.setOnItemSelectedListener(listener);collection.setOnItemSelectedListener(listener);sorting.setOnItemSelectedListener(listener);
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){render();}
            public void afterTextChanged(android.text.Editable e){}
        });
        reloadCollections(state==null?null:state.getString("shelf"));
    }
    private ArrayAdapter<String> items(String[] values){
        ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,values);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);return a;
    }
    private String selectedShelf(){
        int index=collection.getSelectedItemPosition()-1;return index>=0&&index<shelfNames.size()?shelfNames.get(index):null;
    }
    private void reloadCollections(String selected){
        updating=true;shelfNames=library.collections();
        List<String> labels=new ArrayList<>();labels.add("Все коллекции");labels.addAll(shelfNames);
        collection.setAdapter(items(labels.toArray(new String[0])));
        collection.setSelection(selected==null?0:shelfNames.indexOf(selected)+1);
        updating=false;render();
    }
    @Override protected void onResume(){super.onResume();if(library!=null)reloadCollections(selectedShelf());}
    @Override protected void onSaveInstanceState(Bundle state){state.putString("shelf",selectedShelf());super.onSaveInstanceState(state);}
    private void render(){
        if(adapter==null||updating)return;
        List<Book> all=library.all(),visible=new ArrayList<>();int finished=0,active=0;
        int filter=reading.getSelectedItemPosition();String shelf=selectedShelf();
        String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        for(Book book:all){
            if("finished".equals(book.status()))finished++;if("reading".equals(book.status()))active++;
            if(filter==1&&!"planned".equals(book.status())||filter==2&&!"reading".equals(book.status())||filter==3&&!"finished".equals(book.status()))continue;
            if(shelf!=null&&!book.collectionNames().contains(shelf))continue;
            if(!q.isEmpty()&&!book.name().toLowerCase(Locale.ROOT).contains(q)&&!book.author().toLowerCase(Locale.ROOT).contains(q))continue;
            visible.add(book);
        }
        switch(sorting.getSelectedItemPosition()){
            case 1:visible.sort(Comparator.comparing(Book::name,String.CASE_INSENSITIVE_ORDER));break;
            case 2:visible.sort(Comparator.comparingInt((Book b)->b.personalRating).reversed());break;
            case 3:visible.sort(Comparator.comparingInt((Book b)->b.pagesRead).reversed());break;
            default:visible.sort(Comparator.comparingLong((Book b)->b.savedAt).reversed());
        }
        adapter.setBooks(visible);
        status.setText("Всего: "+all.size()+"  ·  Читаю: "+active+"  ·  Прочитано: "+finished);
        results.setText(all.isEmpty()?"Добавьте первую книгу из поиска.":visible.isEmpty()?"Нет книг с такими параметрами.":"Показано: "+visible.size()+" из "+all.size());
    }
    private void statistics(){
        int planned=0,reading=0,finished=0,rated=0,stars=0,monthFinished=0;long pages=0;
        Calendar start=Calendar.getInstance();start.set(Calendar.DAY_OF_MONTH,1);start.set(Calendar.HOUR_OF_DAY,0);start.set(Calendar.MINUTE,0);start.set(Calendar.SECOND,0);start.set(Calendar.MILLISECOND,0);
        long monthStart=start.getTimeInMillis(),now=System.currentTimeMillis();
        List<Book> all=library.all();
        for(Book book:all){
            switch(book.status()){case "finished":finished++;if(book.completedAt>=monthStart&&book.completedAt<=now)monthFinished++;break;case "reading":reading++;break;default:planned++;}
            if(book.personalRating>0){rated++;stars+=book.personalRating;}pages+=Math.max(0,book.pagesRead);
        }
        String average=rated==0?"Нет оценок":String.format(new Locale("ru"),"%.1f / 5",stars/(double)rated);
        LinearLayout form=column();form.setPadding(dp(20),dp(8),dp(20),dp(8));
        add(form,text("Хочу прочитать: "+planned,16,INK,true),6);add(form,text("Читаю: "+reading,16,INK,true),6);add(form,text("Прочитано: "+finished,16,INK,true),8);
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(Math.max(1,all.size()));progress.setProgress(finished);add(form,progress,6);
        add(form,text("Завершено: "+(all.isEmpty()?0:Math.round(finished*100f/all.size()))+"%",14,MUTED,false),14);
        add(form,text("Прочитано за текущий месяц: "+monthFinished,15,INK,false),8);
        add(form,text("Отмечено страниц: "+pages,15,INK,false),8);add(form,text("Средняя личная оценка: "+average,15,INK,false),8);
        add(form,text("Коллекций: "+library.collections().size(),15,INK,false),6);
        add(form,text("Статистика учитывает только книги, которые сейчас сохранены в библиотеке.",12,MUTED,false),0);
        new AlertDialog.Builder(this).setTitle("Статистика чтения").setView(form).setPositiveButton("Закрыть",null).show();
    }
    private void manageCollections(){
        List<String> names=library.collections();
        List<String> actions=new ArrayList<>();actions.add("+ Создать коллекцию");for(String name:names)actions.add(name);
        new AlertDialog.Builder(this).setTitle("Коллекции").setItems(actions.toArray(new String[0]),(d,index)->{
            if(index==0){createCollection();return;}
            String name=names.get(index-1);
            new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Показать книги","Удалить коллекцию"},(dialog,action)->{
                if(action==0){reading.setSelection(0);search.setText("");reloadCollections(name);}
                else new AlertDialog.Builder(this).setTitle("Удалить коллекцию?").setMessage("Книги останутся в библиотеке.")
                    .setNegativeButton("Отмена",null).setPositiveButton("Удалить",(a,b)->{library.deleteCollection(name);reloadCollections(null);}).show();
            }).show();
        }).setNegativeButton("Закрыть",null).show();
    }
    private void createCollection(){
        EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Например, Фантастика");
        LinearLayout form=column();form.setPadding(dp(20),dp(8),dp(20),dp(8));add(form,name,0);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Новая коллекция").setView(form).setNegativeButton("Отмена",null).setPositiveButton("Создать",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn->{
            String value=name.getText().toString().trim();String error=library.addCollection(value);
            if(error!=null){name.setError(error);return;}reloadCollections(value);dialog.dismiss();
        }));dialog.show();
    }
}
