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
    public String name(){return title==null||title.trim().isEmpty()?"Без названия":title;}
    public String author(){return authors==null||authors.isEmpty()?"Автор неизвестен":String.join(", ",authors);}
    public String yearText(){return year==null?"Год не указан":String.valueOf(year);}
    public String coverUrl(String size){return cover==null?null:"https://covers.openlibrary.org/b/id/"+cover+"-"+size+".jpg?default=false";}
}
