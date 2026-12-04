package ru.student.bookshelf;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.widget.*;
import java.util.List;

public class SearchActivity extends Screen {
    private EditText query; private RadioGroup mode; private TextView count, filterSummary;
    private LinearLayout historyPanel; private SearchSpec settings=new SearchSpec();
    private static final String[] LANG_NAMES={"Все языки","Русский","Английский","Немецкий","Французский","Испанский","Итальянский","Китайский","Японский"};
    private static final String[] LANG_CODES={"","rus","eng","ger","fre","spa","ita","chi","jpn"};
    private static final String[] SORT_NAMES={"По релевантности","Сначала новые","Сначала старые","По числу изданий"};
    private static final String[] SORT_CODES={"","new","old","editions"};
    @Override public void onCreate(Bundle state){
        super.onCreate(state);if(state!=null)settings=SearchSpec.parse(state.getString("settings"));
        header("BookShelf",false);LinearLayout body=scrollBody(),hero=panel(GREEN);
        add(hero,text("BOOKSHELF   /   КНИЖНЫЙ КАТАЛОГ",12,0xffc9e3d7,true),14);
        TextView title=text("Мир книг\nв ваших руках",32,WHITE,true);title.setTypeface(android.graphics.Typeface.SERIF,android.graphics.Typeface.BOLD);add(hero,title,10);
        add(hero,text("Открывайте истории и собирайте личную библиотеку.",16,0xffe2eee6,false),0);add(body,hero,20);
        add(body,text("Найти книгу",22,INK,true),12);LinearLayout form=panel(WHITE);
        mode=new RadioGroup(this);mode.setId(1002);mode.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton t=new RadioButton(this);t.setId(1003);t.setText("Название");mode.addView(t);
        RadioButton a=new RadioButton(this);a.setId(1004);a.setText("Автор");mode.addView(a);mode.check(settings.author?1004:1003);add(form,mode,10);
        query=new EditText(this);query.setId(1001);query.setSingleLine(true);query.setTextColor(INK);query.setHintTextColor(MUTED);query.setBackground(shape(BG,12));query.setPadding(dp(14),dp(14),dp(14),dp(14));query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);query.setHint(settings.author?"Имя автора":"Название книги");query.setText(settings.query);add(form,query,12);
        mode.setOnCheckedChangeListener((g,id)->{query.setHint(id==1004?"Имя автора":"Название книги");settings.author=id==1004;refreshSummary();});
        query.setOnEditorActionListener((v,action,event)->{if(action==EditorInfo.IME_ACTION_SEARCH){search(false);return true;}return false;});
        add(form,button("Фильтры и сортировка",false,this::filters),6);
        filterSummary=text("",13,MUTED,false);add(form,filterSummary,12);refreshSummary();
        add(form,button("Найти в Open Library",true,()->search(false)),8);
        add(form,button("Поиск без интернета",false,()->search(true)),6);
        add(form,text("Офлайн-поиск по названию/автору: без дополнительных фильтров.",12,MUTED,false),0);add(body,form,18);
        historyPanel=panel(WHITE);add(body,historyPanel,18);
        add(body,text("Попробуйте найти",18,INK,true),10);
        for(String name:new String[]{"Война и мир","Pride and Prejudice","The Adventures of Sherlock Holmes"})
            add(body,button(name,false,()->{mode.check(1003);query.setText(name);search(false);}),8);
        LinearLayout library=panel(0xffe6ede3);add(library,text("Ваша коллекция",20,INK,true),6);count=text("",15,MUTED,false);add(library,count,10);add(library,button("Открыть избранное",true,this::favorites),0);add(body,library,12);nav(false);
    }
    private void refreshSummary(){if(filterSummary!=null){settings.offline=false;filterSummary.setText(settings.summary());}}
    private int index(String[] values,String value){for(int i=0;i<values.length;i++)if(values[i].equals(value))return i;return 0;}
    private Spinner spinner(String[] items,int selected){Spinner s=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,items);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(adapter);s.setSelection(selected);return s;}
    private EditText field(String hint,String value,boolean numeric){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(value);if(numeric)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);return e;}
    private void filters(){
        ScrollView scroll=new ScrollView(this);LinearLayout panel=column();panel.setPadding(dp(20),dp(8),dp(20),dp(8));scroll.addView(panel);
        add(panel,text("Язык издания",14,INK,true),4);Spinner language=spinner(LANG_NAMES,index(LANG_CODES,settings.language));add(panel,language,12);
        add(panel,text("Тема / жанр (например, Fantasy)",14,INK,true),4);EditText subject=field("Любая тема",settings.subject,false);add(panel,subject,12);
        add(panel,text("Год первой публикации",14,INK,true),4);
        EditText from=field("От",settings.from,true),to=field("До",settings.to,true);add(panel,from,6);add(panel,to,12);
        add(panel,text("Сортировка",14,INK,true),4);Spinner sort=spinner(SORT_NAMES,index(SORT_CODES,settings.sort));add(panel,sort,12);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Расширенный поиск").setView(scroll).setNegativeButton("Отмена",null)
            .setNeutralButton("Сбросить",(d,w)->{settings.language=settings.subject=settings.from=settings.to=settings.sort="";refreshSummary();})
            .setPositiveButton("Применить",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
            SearchSpec next=SearchSpec.parse(settings.json());next.query=query.getText().toString().trim();if(next.query.isEmpty())next.query="example";
            next.language=LANG_CODES[language.getSelectedItemPosition()];next.subject=subject.getText().toString().trim();next.from=from.getText().toString().trim();next.to=to.getText().toString().trim();next.sort=SORT_CODES[sort.getSelectedItemPosition()];
            String error=next.validate();if(error!=null){from.setError(error);return;}
            next.query=query.getText().toString().trim();settings=next;refreshSummary();dialog.dismiss();
        }));dialog.show();
    }
    private void renderHistory(){
        if(historyPanel==null)return;historyPanel.removeAllViews();List<SearchSpec> items=SearchSpec.history(this);
        add(historyPanel,text("Недавние поиски",19,INK,true),10);
        if(items.isEmpty()){add(historyPanel,text("История пока пуста",14,MUTED,false),0);return;}
        for(SearchSpec old:items){if(old==null)continue;
            add(historyPanel,button(old.query+" · "+(old.author?"автор":"название")+(old.offline?" · офлайн":""),false,()->{
                settings=SearchSpec.parse(old.json());mode.check(settings.author?1004:1003);query.setText(old.query);refreshSummary();search(old.offline);
            }),6);
        }
        add(historyPanel,button("Очистить историю",false,()->{SearchSpec.clear(this);renderHistory();}),0);
    }
    @Override protected void onResume(){super.onResume();if(count!=null)count.setText("Сохранено книг: "+new Favorites(this).all().size());renderHistory();}
    @Override protected void onSaveInstanceState(Bundle state){settings.query=query.getText().toString().trim();settings.author=mode.getCheckedRadioButtonId()==1004;state.putString("settings",settings.json());super.onSaveInstanceState(state);}
    private void search(boolean offline){
        SearchSpec spec=SearchSpec.parse(settings.json());spec.query=query.getText().toString().trim();spec.author=mode.getCheckedRadioButtonId()==1004;spec.offline=offline;
        if(offline){spec.language=spec.subject=spec.from=spec.to=spec.sort="";}
        String error=spec.validate();if(error!=null){query.setError(error);return;}spec.remember(this);
        startActivity(new Intent(this,ResultsActivity.class).putExtra("spec",spec.json()).putExtra("q",spec.query).putExtra("author",spec.author).putExtra("offline",offline));
    }
}
