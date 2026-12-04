package ru.student.bookshelf;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import retrofit2.*;
public class ResultsActivity extends Screen {
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor(); private Call<LibraryApi.SearchResponse> request; private BookAdapter adapter;private TextView status;private ProgressBar progress;private Button retry;
    @Override public void onCreate(Bundle state){super.onCreate(state);header("Результаты поиска",true);LinearLayout info=panel(WHITE);add(info,text(getIntent().getStringExtra("q"),22,INK,true),6);add(info,text(getIntent().getBooleanExtra("offline",false)?"Офлайн • Project Gutenberg":"Онлайн • Open Library",13,GREEN,false),0);add(root,info,12);
        status=text("",15,MUTED,false);add(root,status,10);progress=new ProgressBar(this);add(root,progress,10);retry=button("Повторить",false,this::load);add(root,retry,10);
        RecyclerView list=new RecyclerView(this);list.setLayoutManager(new LinearLayoutManager(this));adapter=new BookAdapter(this);list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));nav(false);load();}
    private void load(){if(request!=null)request.cancel();retry.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);status.setText("Ищем книги…");adapter.setBooks(null);
        if(getIntent().getBooleanExtra("offline",false)){loadOffline();return;}
        Map<String,String> query=new HashMap<>();query.put(getIntent().getBooleanExtra("author",false)?"author":"title",getIntent().getStringExtra("q"));query.put("limit","30");query.put("fields","key,title,author_name,cover_i,first_publish_year,number_of_pages_median,language");
        request=LibraryApi.create().search(query);request.enqueue(new Callback<LibraryApi.SearchResponse>(){
            public void onResponse(Call<LibraryApi.SearchResponse> call,Response<LibraryApi.SearchResponse> r){if(call.isCanceled()||isFinishing()||isDestroyed())return;progress.setVisibility(View.GONE);if(!r.isSuccessful()||r.body()==null){error("Ошибка сервиса ("+r.code()+"). Попробуйте позже.");return;}List<Book> docs=r.body().docs;if(docs!=null)docs.removeIf(b->b==null||b.key==null);adapter.setBooks(docs);status.setText(docs==null||docs.isEmpty()?"Ничего не найдено. Измените запрос.":"Найдено книг: "+docs.size()+" (до 30)");}
            public void onFailure(Call<LibraryApi.SearchResponse> call,Throwable t){if(!call.isCanceled()&&!isFinishing()&&!isDestroyed())error("Не удалось загрузить книги. Проверьте интернет и повторите попытку.");}
        });}
    private void loadOffline(){
        status.setText("Подготавливаем офлайн-каталог…");
        worker.submit(()->{try{
            List<Book> books=OfflineCatalog.search(getApplicationContext(),getIntent().getStringExtra("q"),getIntent().getBooleanExtra("author",false));
            runOnUiThread(()->{if(isFinishing()||isDestroyed())return;progress.setVisibility(View.GONE);adapter.setBooks(books);status.setText(books.isEmpty()?"Ничего не найдено в офлайн-каталоге.":"Найдено записей: "+books.size()+" (до 60)");});
        }catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())error("Не удалось открыть офлайн-каталог. Проверьте свободное место.");});}});
    }
    private void error(String message){progress.setVisibility(View.GONE);status.setText(message);retry.setVisibility(View.VISIBLE);}
    @Override protected void onDestroy(){if(request!=null)request.cancel();worker.shutdownNow();super.onDestroy();}
}
