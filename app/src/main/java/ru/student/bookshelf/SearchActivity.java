package ru.student.bookshelf;
import android.os.Bundle;
import android.content.Intent;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
public class SearchActivity extends Screen {
    @Override public void onCreate(Bundle state){super.onCreate(state);header("BookShelf",false);
        add(root,text("ОТКРОЙТЕ НОВУЮ КНИГУ",12,GREEN,true),12);
        add(root,text("Следующая история начинается здесь",30,INK,true),12);
        add(root,text("Найдите книгу по названию или имени автора и соберите свою коллекцию.",16,MUTED,false),24);
        Spinner mode=new Spinner(this);mode.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"По названию","По автору"}));add(root,mode,12);
        EditText query=new EditText(this);query.setId(1001);query.setSingleLine(true);query.setHint("Например, Толстой");query.setTextColor(INK);query.setHintTextColor(MUTED);query.setBackground(shape(WHITE,14));query.setPadding(dp(16),dp(15),dp(16),dp(15));query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);add(root,query,12);
        Runnable search=()->{String q=query.getText().toString().trim();if(q.isEmpty()){query.setError("Введите поисковый запрос");return;}startActivity(new Intent(this,ResultsActivity.class).putExtra("q",q).putExtra("author",mode.getSelectedItemPosition()==1));};
        query.setOnEditorActionListener((v,action,event)->{if(action==EditorInfo.IME_ACTION_SEARCH){search.run();return true;}return false;});
        add(root,button("Найти книги",true,search),12);add(root,button("Моё избранное",false,this::favorites),24);
        add(root,text("Источник данных: Open Library. Для поиска нужен интернет. Избранное доступно без сети.",14,MUTED,false),0);
    }
}
