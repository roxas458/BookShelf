package ru.student.bookshelf;

import java.util.*;
import java.util.regex.*;
import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/** Serializable search settings; online filters do not apply to the offline catalog. */
public final class SearchSpec {
    public String query="", language="", subject="", from="", to="", sort="";
    public boolean author, offline;
    public static final int PAGE_SIZE=30;
    private static final Gson GSON=new Gson();

    public String validate(){
        if(query==null||query.trim().isEmpty())return "Введите поисковый запрос";
        if(query.length()>200)return "Запрос слишком длинный";
        if(subject==null||subject.length()>200)return "Тема слишком длинная";
        if(language==null||!language.matches("([a-z]{3})?"))return "Некорректный язык";
        if(sort==null||!Arrays.asList("","new","old","editions").contains(sort))return "Некорректная сортировка";
        if(from==null||to==null)return "Некорректный год";
        if(!from.isEmpty()&&!from.matches("[0-9]{1,4}")||!to.isEmpty()&&!to.matches("[0-9]{1,4}"))return "Укажите год числом от 1 до 9999";
        if(!from.isEmpty()&&Integer.parseInt(from)==0||!to.isEmpty()&&Integer.parseInt(to)==0)return "Год должен быть больше нуля";
        if(!from.isEmpty()&&!to.isEmpty()&&Integer.parseInt(from)>Integer.parseInt(to))return "Начальный год больше конечного";
        return null;
    }
    private static String quoted(String value){
        return "\""+value.replace("\\","\\\\").replace("\"","\\\"")+"\"";
    }
    public Map<String,String> parameters(int page){
        Map<String,String> map=new LinkedHashMap<>();
        StringBuilder q=new StringBuilder(author?"author:":"title:").append(quoted(query.trim()));
        if(!language.isEmpty())q.append(" AND language:").append(language);
        if(!subject.trim().isEmpty())q.append(" AND subject:").append(quoted(subject.trim()));
        if(!from.isEmpty()||!to.isEmpty())q.append(" AND first_publish_year:[").append(from.isEmpty()?"*":from).append(" TO ").append(to.isEmpty()?"*":to).append("]");
        map.put("q",q.toString());map.put("page",Integer.toString(Math.max(1,page)));map.put("limit",Integer.toString(PAGE_SIZE));
        map.put("fields","key,title,author_name,cover_i,first_publish_year,number_of_pages_median,language");
        if(!sort.isEmpty())map.put("sort",sort);
        return map;
    }
    public String summary(){
        List<String> parts=new ArrayList<>();parts.add(author?"По автору":"По названию");
        if(offline){parts.add("Project Gutenberg");return String.join(" · ",parts);}
        if(!language.isEmpty())parts.add(language);
        if(!subject.isEmpty())parts.add(subject);
        if(!from.isEmpty()||!to.isEmpty())parts.add((from.isEmpty()?"…":from)+"–"+(to.isEmpty()?"…":to));
        if(!sort.isEmpty())parts.add(sort.equals("new")?"Сначала новые":sort.equals("old")?"Сначала старые":"По числу изданий");
        return String.join(" · ",parts);
    }
    public String json(){return GSON.toJson(this);}
    public static SearchSpec parse(String raw){
        try{SearchSpec s=GSON.fromJson(raw,SearchSpec.class);if(s==null)return new SearchSpec();s.normalize();return s;}catch(RuntimeException e){return new SearchSpec();}
    }
    private void normalize(){
        if(query==null)query="";if(language==null)language="";if(subject==null)subject="";
        if(from==null)from="";if(to==null)to="";if(sort==null)sort="";
    }
    public static List<SearchSpec> history(Context context){
        try{List<SearchSpec> list=GSON.fromJson(context.getSharedPreferences("search_history",0).getString("items","[]"),new TypeToken<ArrayList<SearchSpec>>(){}.getType());if(list==null)return new ArrayList<>();list.removeIf(Objects::isNull);for(SearchSpec s:list)s.normalize();list.removeIf(s->s.validate()!=null);return list;}catch(RuntimeException e){return new ArrayList<>();}
    }
    public void remember(Context context){
        List<SearchSpec> list=history(context);String value=json();list.removeIf(s->s==null||s.json().equals(value));list.add(0,this);
        while(list.size()>12)list.remove(list.size()-1);
        context.getSharedPreferences("search_history",0).edit().putString("items",GSON.toJson(list)).apply();
    }
    public static void clear(Context context){context.getSharedPreferences("search_history",0).edit().remove("items").apply();}
}
