package ru.student.bookshelf;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class SearchAndBackupTest {
    @Test public void rejectsEmptyQuery(){assertNotNull(new SearchSpec().validate());}
    @Test public void rejectsReversedYears(){SearchSpec s=new SearchSpec();s.query="Austen";s.from="2020";s.to="1800";assertNotNull(s.validate());}
    @Test public void rejectsZeroYear(){SearchSpec s=new SearchSpec();s.query="Austen";s.from="0";assertNotNull(s.validate());}
    @Test public void filtersAndPagination(){
        SearchSpec s=new SearchSpec();s.query="Jane Austen";s.author=true;s.language="eng";s.subject="fiction";s.from="1800";s.to="1900";s.sort="old";
        assertNull(s.validate());Map<String,String> m=s.parameters(2);
        assertEquals("2",m.get("page"));assertEquals("30",m.get("limit"));assertEquals("old",m.get("sort"));
        assertEquals("author:\"Jane Austen\" AND language:eng AND subject:\"fiction\" AND first_publish_year:[1800 TO 1900]",m.get("q"));
    }
    @Test public void escapesQuotedSearch(){SearchSpec s=new SearchSpec();s.query="A \"B\"";assertEquals("title:\"A \\\"B\\\"\"",s.parameters(1).get("q"));}
    @Test public void restoresNullFilters(){SearchSpec s=SearchSpec.parse("{\"query\":\"book\",\"language\":null,\"from\":null}");assertNull(s.validate());assertEquals("",s.language);}
    @Test public void rejectsUnsupportedSort(){SearchSpec s=new SearchSpec();s.query="book";s.sort="invalid";assertNotNull(s.validate());}
    @Test public void olderBookDefaults(){Book b=new Book();assertEquals("planned",b.status());assertEquals("",b.note());assertTrue(b.collectionNames().isEmpty());}
    @Test public void ignoresInvalidCover(){Book b=new Book();b.cover=0;assertNull(b.coverUrl("M"));b.cover=42;assertTrue(b.coverUrl("M").contains("/42-M.jpg"));}
    @Test public void acceptsValidBackup(){Favorites.Backup b=Favorites.parseBackup("{\"schema\":1,\"books\":[{\"key\":\"/works/OL1W\",\"collections\":[\"Classics\"],\"personalRating\":5}],\"collections\":[\"Classics\"]}");assertEquals(1,b.books.size());}
    @Test(expected=IllegalArgumentException.class) public void rejectsWrongSchema(){Favorites.parseBackup("{\"schema\":2,\"books\":[],\"collections\":[]}");}
    @Test(expected=IllegalArgumentException.class) public void rejectsDuplicateBook(){Favorites.parseBackup("{\"schema\":1,\"books\":[{\"key\":\"/works/OL1W\"},{\"key\":\"/works/OL1W\"}],\"collections\":[]}");}
    @Test(expected=IllegalArgumentException.class) public void rejectsInvalidRating(){Favorites.parseBackup("{\"schema\":1,\"books\":[{\"key\":\"gutenberg:42\",\"personalRating\":6}],\"collections\":[]}");}
    @Test(expected=IllegalArgumentException.class) public void rejectsUnknownCollection(){Favorites.parseBackup("{\"schema\":1,\"books\":[{\"key\":\"gutenberg:42\",\"collections\":[\"Unknown\"]}],\"collections\":[]}");}
}
