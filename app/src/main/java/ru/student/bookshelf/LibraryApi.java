package ru.student.bookshelf;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.QueryMap;
import retrofit2.http.Path;
import java.util.concurrent.TimeUnit;
public interface LibraryApi {
    class SearchResponse {
        public List<Book> docs;
        @SerializedName(value="numFound",alternate={"num_found"}) public long total=-1;
    }
    @GET("search.json") Call<SearchResponse> search(@QueryMap Map<String,String> query);
    @GET("works/{id}.json") Call<JsonObject> work(@Path("id") String id);
    static LibraryApi create(){return Holder.INSTANCE;}
    final class Holder {
        private static final LibraryApi INSTANCE=new Retrofit.Builder().baseUrl("https://openlibrary.org/")
            .client(new OkHttpClient.Builder().callTimeout(30,TimeUnit.SECONDS)
                .addInterceptor(chain->chain.proceed(chain.request().newBuilder().header("User-Agent","BookShelfStudent/2.0 (educational Android project)").build())).build())
            .addConverterFactory(GsonConverterFactory.create()).build().create(LibraryApi.class);
    }
}
