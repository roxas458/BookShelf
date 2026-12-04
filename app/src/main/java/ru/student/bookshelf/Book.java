package ru.student.bookshelf;
import com.google.gson.annotations.SerializedName;
import java.util.List;
public class Book {
    public String key, title;
    @SerializedName("author_name") public List<String> authors;
    @SerializedName("cover_i") public Integer cover;
    @SerializedName("first_publish_year") public Integer year;
    @SerializedName("number_of_pages_median") public Integer pages;
    public List<String> language;
    public String description;
    // Local library fields: zero/null values keep older favorites compatible.
    public String readingStatus;
    public int personalRating;
    public String personalNote;
    public int pagesRead;
    public long savedAt, completedAt;
    public List<String> collections;

    public String status(){
        if("reading".equals(readingStatus)||"finished".equals(readingStatus))return readingStatus;
        return "planned";
    }
    public String statusLabel(){return "reading".equals(status())?"Читаю":"finished".equals(status())?"Прочитано":"Хочу прочитать";}
    public String note(){return personalNote==null?"":personalNote;}
    public List<String> collectionNames(){return collections==null?java.util.Collections.emptyList():collections;}

    public String name(){return title==null||title.trim().isEmpty()?"Без названия":title;}
    public String author(){return authors==null||authors.isEmpty()?"Автор неизвестен":String.join(", ",authors);}
    public String yearText(){return year==null?"Год не указан":String.valueOf(year);}
    public String coverUrl(String size){return cover==null||cover<=0?null:"https://covers.openlibrary.org/b/id/"+cover+"-"+size+".jpg?default=false";}
}
