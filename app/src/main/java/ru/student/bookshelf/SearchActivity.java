package ru.student.bookshelf;
import android.os.Bundle;
import android.content.Intent;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
public class SearchActivity extends Screen{
    private EditText query;private RadioGroup mode;private TextView count;
    @Override public void onCreate(Bundle state){super.onCreate(state);header("BookShelf",false);
        LinearLayout body=scrollBody(),hero=panel(GREEN);
        add(hero,text("BOOKSHELF   /   КНИЖНЫЙ КАТАЛОГ",12,0xffc9e3d7,true),14);
        TextView title=text("Мир книг\nв ваших руках",32,WHITE,true);title.setTypeface(android.graphics.Typeface.SERIF,android.graphics.Typeface.BOLD);add(hero,title,10);
        add(hero,text("Открывайте истории и собирайте личную библиотеку.",16,0xffe2eee6,false),0);add(body,hero,20);
        add(body,text("Найти книгу",22,INK,true),12);LinearLayout form=panel(WHITE);
        mode=new RadioGroup(this);mode.setId(1002);mode.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton t=new RadioButton(this);t.setId(1003);t.setText("Название");mode.addView(t);
        RadioButton a=new RadioButton(this);a.setId(1004);a.setText("Автор");mode.addView(a);mode.check(1003);add(form,mode,10);
        query=new EditText(this);query.setId(1001);query.setSingleLine(true);query.setTextColor(INK);query.setHintTextColor(MUTED);query.setBackground(shape(BG,12));query.setPadding(dp(14),dp(14),dp(14),dp(14));query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);query.setHint("Название книги");add(form,query,12);
        mode.setOnCheckedChangeListener((g,id)->query.setHint(id==1004?"Имя автора":"Название книги"));
        query.setOnEditorActionListener((v,action,event)->{if(action==EditorInfo.IME_ACTION_SEARCH){search(false);return true;}return false;});
        add(form,button("Найти в Open Library",true,()->search(false)),8);add(form,button("Поиск без интернета",false,()->search(true)),6);
        add(form,text("Офлайн: библиографические записи Project Gutenberg",12,MUTED,false),0);add(body,form,18);
        add(body,text("Попробуйте найти",18,INK,true),10);
        for(String name:new String[]{"Война и мир","Pride and Prejudice","The Adventures of Sherlock Holmes"})add(body,button(name,false,()->{mode.check(1003);query.setText(name);search(false);}),8);
        LinearLayout library=panel(0xffe6ede3);add(library,text("Ваша коллекция",20,INK,true),6);count=text("",15,MUTED,false);add(library,count,10);add(library,button("Открыть избранное",true,this::favorites),0);add(body,library,12);nav(false);
    }
    @Override protected void onResume(){super.onResume();if(count!=null)count.setText("Сохранено книг: "+new Favorites(this).all().size());}
    private void search(boolean offline){String q=query.getText().toString().trim();if(q.isEmpty()){query.setError("Введите поисковый запрос");return;}startActivity(new Intent(this,ResultsActivity.class).putExtra("q",q).putExtra("author",mode.getCheckedRadioButtonId()==1004).putExtra("offline",offline));}
}
