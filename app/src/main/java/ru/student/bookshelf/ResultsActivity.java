package ru.student.bookshelf;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import java.util.concurrent.*;
import retrofit2.*;

public class ResultsActivity extends Screen {
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final List<Book> books=new ArrayList<>();
    private final Set<String> keys=new HashSet<>();
    private Call<LibraryApi.SearchResponse> request;
    private SearchSpec spec;private BookAdapter adapter;private TextView status;private ProgressBar progress;private Button retry,more;
    private static final int MAX_RESULTS=600;
    private int nextPage=1;private boolean busy,hasMore=true;private long total=-1;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);spec=SearchSpec.parse(getIntent().getStringExtra("spec"));
        if(spec.query.isEmpty()){String q=getIntent().getStringExtra("q");spec.query=q==null?"":q;spec.author=getIntent().getBooleanExtra("author",false);spec.offline=getIntent().getBooleanExtra("offline",false);}
        if(spec.validate()!=null){finish();return;}
        header("Результаты поиска",true);LinearLayout info=panel(WHITE);
        add(info,text(spec.query,22,INK,true),6);
        add(info,text(spec.offline?"Офлайн • Project Gutenberg":"Онлайн • Open Library",13,GREEN,false),5);
        add(info,text(spec.summary(),13,MUTED,false),0);add(root,info,12);
        status=text("",15,MUTED,false);add(root,status,10);
        progress=new ProgressBar(this);add(root,progress,8);
        retry=button("Повторить запрос",false,this::loadNext);add(root,retry,8);retry.setVisibility(View.GONE);
        RecyclerView list=new RecyclerView(this);list.setLayoutManager(new LinearLayoutManager(this));adapter=new BookAdapter(this);list.setAdapter(adapter);
        root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        more=button("Загрузить ещё 30",false,this::loadNext);add(root,more,6);more.setVisibility(View.GONE);nav(false);
        loadNext();
    }
    private boolean alive(){return !isFinishing()&&!isDestroyed();}
    private void loadNext(){
        if(busy||!hasMore)return;busy=true;retry.setVisibility(View.GONE);more.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);
        status.setText(books.isEmpty()?"Ищем книги…":"Загружаем следующую страницу…");
        if(spec.offline){loadOffline();return;}
        final int page=nextPage;
        request=LibraryApi.create().search(spec.parameters(page));
        request.enqueue(new Callback<LibraryApi.SearchResponse>(){
            public void onResponse(Call<LibraryApi.SearchResponse> call,Response<LibraryApi.SearchResponse> response){
                if(call.isCanceled()||!alive())return;
                if(!response.isSuccessful()||response.body()==null){error(response.code()==429?"Слишком много запросов. Повторите позже.":"Ошибка сервиса ("+response.code()+"). Повторите попытку.");return;}
                LibraryApi.SearchResponse data=response.body();List<Book> docs=data.docs==null?Collections.emptyList():data.docs;
                total=data.total;
                for(Book book:docs)if(books.size()<MAX_RESULTS&&book!=null&&book.key!=null&&keys.add(book.key))books.add(book);
                nextPage=page+1;
                hasMore=books.size()<MAX_RESULTS&&page<MAX_RESULTS/SearchSpec.PAGE_SIZE&&docs.size()==SearchSpec.PAGE_SIZE&&(total<0||(long)page*SearchSpec.PAGE_SIZE<total);
                complete();
            }
            public void onFailure(Call<LibraryApi.SearchResponse> call,Throwable t){if(!call.isCanceled()&&alive())error("Не удалось загрузить книги. Проверьте интернет.");}
        });
    }
    private void loadOffline(){
        status.setText("Подготавливаем офлайн-каталог…");
        worker.submit(()->{
            try{
                List<Book> found=OfflineCatalog.search(getApplicationContext(),spec.query,spec.author);
                runOnUiThread(()->{if(!alive())return;books.clear();books.addAll(found);hasMore=false;complete();});
            }catch(Exception e){runOnUiThread(()->{if(alive())error("Не удалось открыть офлайн-каталог. Проверьте свободное место.");});}
        });
    }
    private void complete(){
        busy=false;progress.setVisibility(View.GONE);adapter.setBooks(books);
        if(books.isEmpty()&&!hasMore)status.setText("Ничего не найдено. Измените запрос или фильтры.");
        else if(spec.offline)status.setText("Офлайн: показано "+books.size()+" записей (до 60)");
        else status.setText(total>=0?"Показано "+books.size()+" из "+total:"Показано книг: "+books.size());
        if(!spec.offline&&!hasMore&&nextPage>MAX_RESULTS/SearchSpec.PAGE_SIZE&&(total<0||total>books.size()))status.append(" · Уточните запрос для следующих результатов");
        more.setVisibility(hasMore?View.VISIBLE:View.GONE);
    }
    private void error(String message){
        busy=false;progress.setVisibility(View.GONE);status.setText(message+(books.isEmpty()?"":" Уже загруженные книги сохранены."));retry.setVisibility(View.VISIBLE);
    }
    @Override protected void onDestroy(){if(request!=null)request.cancel();worker.shutdownNow();super.onDestroy();}
}
