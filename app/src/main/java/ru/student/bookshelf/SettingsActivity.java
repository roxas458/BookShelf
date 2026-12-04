package ru.student.bookshelf;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.bumptech.glide.Glide;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class SettingsActivity extends Screen {
    private static final int EXPORT=4101, IMPORT=4102, MAX_BYTES=16*1024*1024;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private AppSettings settings;
    private Button exportButton,importButton,cacheButton,resetButton;
    private TextView operation;
    private RadioGroup themes,sizes;
    private boolean busy;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);settings=new AppSettings(this);header("Настройки",true);
        LinearLayout body=scrollBody();
        LinearLayout appearance=panel(WHITE);add(appearance,text("Оформление",21,INK,true),12);
        add(appearance,text("Тема приложения",15,INK,true),4);
        themes=new RadioGroup(this);themes.setSaveEnabled(false);
        String[] modes={"system","light","dark"},labels={"Как в системе","Светлая","Тёмная"};
        for(int i=0;i<modes.length;i++){
            RadioButton option=new RadioButton(this);option.setId(3100+i);option.setText(labels[i]);option.setSaveEnabled(false);themes.addView(option);
            if(modes[i].equals(settings.theme()))themes.check(option.getId());
        }
        add(appearance,themes,12);
        themes.setOnCheckedChangeListener((g,id)->{
            if(busy)return;
            if(id>=3100&&id<=3102){settings.theme(modes[id-3100]);recreate();}
        });
        add(appearance,text("Размер текста",15,INK,true),4);
        sizes=new RadioGroup(this);sizes.setSaveEnabled(false);
        String[] sizesLabels={"Компактный","Стандартный","Крупный"};
        for(int i=0;i<3;i++){RadioButton option=new RadioButton(this);option.setId(3110+i);option.setText(sizesLabels[i]);option.setSaveEnabled(false);sizes.addView(option);}
        sizes.check(3110+settings.textSize());add(appearance,sizes,10);
        sizes.setOnCheckedChangeListener((g,id)->{if(!busy&&id>=3110&&id<=3112){settings.textSize(id-3110);recreate();}});
        add(appearance,text("Пример текста: книги, авторы, заметки.",16,MUTED,false),0);
        add(body,appearance,14);

        LinearLayout data=panel(WHITE);add(data,text("Данные и хранилище",21,INK,true),8);
        add(data,text("Резервная копия включает сохранённые книги, заметки, оценки, прогресс и коллекции. Файл JSON не зашифрован.",14,MUTED,false),12);
        exportButton=button("Экспорт библиотеки",true,this::chooseExport);add(data,exportButton,8);
        importButton=button("Импорт библиотеки",false,this::chooseImport);add(data,importButton,8);
        add(data,text("При импорте новые книги добавляются, а существующие записи сохраняются без изменений.",13,MUTED,false),12);
        cacheButton=button("Очистить кэш обложек",false,this::confirmCache);add(data,cacheButton,8);
        add(data,text("Офлайн-каталог и личная библиотека не удаляются.",13,MUTED,false),12);
        resetButton=button("Очистить историю поиска",false,()->new AlertDialog.Builder(this).setTitle("Очистить историю?")
            .setMessage("Сохранённые книги останутся в библиотеке.").setNegativeButton("Отмена",null)
            .setPositiveButton("Очистить",(d,w)->{SearchSpec.clear(this);operation.setText("История поиска очищена.");}).show());
        add(data,resetButton,10);
        operation=text("",14,GREEN,false);add(data,operation,0);add(body,data,14);

        LinearLayout about=panel(SOFT);add(about,text("BookShelf",24,INK,true),6);
        String version="2.0.0";try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
        add(about,text("Версия "+version+" · Android 8.0+",14,GREEN,true),10);
        add(about,text("Учебный проект: вариант №13 «Книги». Поиск и организация личной библиотеки.",15,INK,false),10);
        add(about,text("Java · Retrofit · Gson · Glide · SQLite · SharedPreferences",13,MUTED,false),12);
        add(about,text("Встроенный каталог содержит библиографические сведения, а не полные тексты книг.",13,MUTED,false),12);
        add(about,button("Open Library — источник данных",false,()->website("https://openlibrary.org/")),6);
        add(about,button("Project Gutenberg — офлайн-каталог",false,()->website("https://www.gutenberg.org/")),6);
        add(about,text("Личные заметки и настройки хранятся на устройстве. Онлайн-запросы отправляются в Open Library.",13,MUTED,false),0);
        add(body,about,10);
    }
    private void website(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"Не найден браузер",Toast.LENGTH_SHORT).show();}}
    private boolean alive(){return !isFinishing()&&!isDestroyed();}
    private void setBusy(boolean value,String message){
        busy=value;exportButton.setEnabled(!value);importButton.setEnabled(!value);cacheButton.setEnabled(!value);resetButton.setEnabled(!value);
        for(int i=0;i<themes.getChildCount();i++)themes.getChildAt(i).setEnabled(!value);
        for(int i=0;i<sizes.getChildCount();i++)sizes.getChildAt(i).setEnabled(!value);
        operation.setText(message);
    }
    private void chooseExport(){
        if(busy)return;
        Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
            .putExtra(Intent.EXTRA_TITLE,"BookShelf-backup.json");
        try{startActivityForResult(intent,EXPORT);}catch(Exception e){operation.setText("Не удалось открыть выбор файла.");}
    }
    private void chooseImport(){
        if(busy)return;
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        try{startActivityForResult(intent,IMPORT);}catch(Exception e){operation.setText("Не удалось открыть выбор файла.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK||data==null||data.getData()==null||busy)return;
        if(request==EXPORT)exportTo(data.getData());else if(request==IMPORT)readImport(data.getData());
    }
    private void exportTo(Uri uri){
        setBusy(true,"Создаём резервную копию…");
        worker.submit(()->{
            try{
                byte[] bytes=new Favorites(getApplicationContext()).exportJson().getBytes(StandardCharsets.UTF_8);
                if(bytes.length>MAX_BYTES)throw new IOException("Резервная копия превышает 16 МБ");
                try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                    if(out==null)throw new IOException("Файл недоступен");out.write(bytes);
                }
                done("Резервная копия сохранена.");
            }catch(Exception e){done("Не удалось экспортировать библиотеку: "+error(e));}
        });
    }
    private void readImport(Uri uri){
        setBusy(true,"Проверяем файл…");
        worker.submit(()->{
            try{
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                try(InputStream in=getContentResolver().openInputStream(uri)){
                    if(in==null)throw new IOException("Файл недоступен");
                    byte[] buffer=new byte[8192];int n;
                    while((n=in.read(buffer))!=-1){if(bytes.size()+n>MAX_BYTES)throw new IOException("Файл превышает 16 МБ");bytes.write(buffer,0,n);}
                }
                Favorites.Backup backup=Favorites.parseBackup(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
                runOnUiThread(()->{
                    if(!alive())return;setBusy(false,"Файл проверен.");
                    new AlertDialog.Builder(this).setTitle("Импорт библиотеки")
                        .setMessage("В копии книг: "+backup.books.size()+", коллекций: "+backup.collections.size()+". Существующие записи не будут заменены.")
                        .setNegativeButton("Отмена",(d,w)->operation.setText("Импорт отменён."))
                        .setPositiveButton("Импортировать",(d,w)->merge(backup)).show();
                });
            }catch(Exception e){done("Не удалось прочитать резервную копию: "+error(e));}
        });
    }
    private void merge(Favorites.Backup backup){
        setBusy(true,"Добавляем книги…");
        worker.submit(()->{try{int added=new Favorites(getApplicationContext()).mergeBackup(backup);done("Импорт завершён. Добавлено книг: "+added+".");}catch(Exception e){done("Не удалось импортировать: "+error(e));}});
    }
    private void confirmCache(){
        new AlertDialog.Builder(this).setTitle("Очистить кэш обложек?")
            .setMessage("При следующем просмотре обложки могут загрузиться заново. Библиотека и офлайн-каталог сохранятся.")
            .setNegativeButton("Отмена",null).setPositiveButton("Очистить",(d,w)->{
                setBusy(true,"Очищаем кэш…");Glide.get(getApplicationContext()).clearMemory();
                worker.submit(()->{try{Glide.get(getApplicationContext()).clearDiskCache();done("Кэш обложек очищен.");}catch(Exception e){done("Не удалось очистить кэш.");}});
            }).show();
    }
    private String error(Exception e){return e instanceof IllegalArgumentException&&e.getMessage()!=null?e.getMessage():"проверьте формат файла и доступ к нему";}
    private void done(String message){runOnUiThread(()->{if(alive())setBusy(false,message);});}
    @Override protected void onDestroy(){worker.shutdown();super.onDestroy();}
}
