package ru.student.bookshelf;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DiffUtil;
import java.util.Objects;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.Holder>{
    private final Screen screen; private List<Book> books=new ArrayList<>();
    public BookAdapter(Screen screen){this.screen=screen;}
    public void setBooks(List<Book> list){
        List<Book> old=books, next=list==null?new ArrayList<>():new ArrayList<>(list);
        DiffUtil.DiffResult diff=DiffUtil.calculateDiff(new DiffUtil.Callback(){
            public int getOldListSize(){return old.size();}
            public int getNewListSize(){return next.size();}
            public boolean areItemsTheSame(int a,int b){return Objects.equals(old.get(a).key,next.get(b).key);}
            public boolean areContentsTheSame(int a,int b){
                Book x=old.get(a),y=next.get(b);
                return Objects.equals(x.title,y.title)&&Objects.equals(x.authors,y.authors)&&Objects.equals(x.year,y.year)
                    &&Objects.equals(x.cover,y.cover)&&x.status().equals(y.status())&&x.personalRating==y.personalRating&&x.pagesRead==y.pagesRead;
            }
        },false);
        books=next;diff.dispatchUpdatesTo(this);
    }
    @Override public int getItemCount(){return books.size();}
    @Override public Holder onCreateViewHolder(ViewGroup parent,int type){
        LinearLayout row=new LinearLayout(screen);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(screen.dp(12),screen.dp(12),screen.dp(12),screen.dp(12));row.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x1831655a),screen.shape(screen.WHITE,20),null));
        RecyclerView.LayoutParams p=new RecyclerView.LayoutParams(-1,-2);p.bottomMargin=screen.dp(10);row.setLayoutParams(p);
        ImageView cover=new ImageView(screen);cover.setBackground(screen.shape(screen.SOFT,8));cover.setScaleType(ImageView.ScaleType.FIT_CENTER);row.addView(cover,new LinearLayout.LayoutParams(screen.dp(82),screen.dp(116)));
        LinearLayout words=screen.column();LinearLayout.LayoutParams w=new LinearLayout.LayoutParams(0,-2,1);w.leftMargin=screen.dp(14);row.addView(words,w);
        TextView title=screen.text("",18,screen.INK,true), author=screen.text("",14,screen.MUTED,false), year=screen.text("",13,screen.GREEN,false);
        title.setMaxLines(3);author.setMaxLines(2);screen.add(words,title,5);screen.add(words,author,8);screen.add(words,year,0);
        return new Holder(row,cover,title,author,year);
    }
    @Override public void onBindViewHolder(Holder h,int position){Book b=books.get(position);h.title.setText(b.name());h.author.setText(b.author());h.year.setText((b.key!=null&&b.key.startsWith("gutenberg:")?"Офлайн • ":"")+b.yearText());if(screen instanceof FavoritesActivity){String rating=b.personalRating>0?" · ★ "+b.personalRating+"/5":"";String progress=b.pagesRead>0?" · "+b.pagesRead+" стр.":"";h.year.setText(b.statusLabel()+rating+progress);}h.cover.setContentDescription("Обложка: "+b.name());Glide.with(h.cover).load(b.coverUrl("M")).override(screen.dp(82),screen.dp(116)).fitCenter().placeholder(R.drawable.ic_books).error(R.drawable.ic_books).into(h.cover);h.itemView.setOnClickListener(v->screen.open(b));}
    @Override public void onViewRecycled(Holder h){Glide.with(h.cover).clear(h.cover);h.itemView.setOnClickListener(null);super.onViewRecycled(h);}
    static class Holder extends RecyclerView.ViewHolder{ImageView cover;TextView title,author,year;Holder(LinearLayout v,ImageView c,TextView t,TextView a,TextView y){super(v);cover=c;title=t;author=a;year=y;}}
}
