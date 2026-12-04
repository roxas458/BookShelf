"""Run python3 -m unittest discover -s tools -p 'test_*.py' without Android SDK."""
import sqlite3
import unittest


class CatalogTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.db.execute("CREATE TABLE books(id INTEGER PRIMARY KEY,title TEXT,authors TEXT,language TEXT,subjects TEXT,shelves TEXT)")
        self.db.executemany("INSERT INTO books VALUES (?,?,?,?,?,?)", [
            (1342, "Pride and Prejudice", "Austen, Jane", "en", "Fiction", "Classics"),
            (1, "Война и мир", "Толстой", "ru", "", ""),
        ])
        self.db.execute("CREATE VIRTUAL TABLE books_fts USING fts4(title,authors,subjects,shelves,content='books',tokenize=unicode61,prefix='2,3,4')")
        self.db.execute("INSERT INTO books_fts(books_fts) VALUES ('rebuild')")
        self.db.execute("INSERT INTO books_fts(books_fts) VALUES ('optimize')")

    def tearDown(self):
        self.db.close()

    def search(self, query):
        return self.db.execute("SELECT b.id,b.title FROM books_fts JOIN books b ON b.id=books_fts.docid WHERE books_fts MATCH ? ORDER BY b.title COLLATE NOCASE LIMIT 60", (query,)).fetchall()

    def test_title(self):
        self.assertEqual(self.search("title:pride* title:prej*"), [(1342, "Pride and Prejudice")])

    def test_author(self):
        self.assertEqual(self.search("authors:aust*"), [(1342, "Pride and Prejudice")])

    def test_cyrillic_title(self):
        self.assertEqual(self.search("title:война*"), [(1, "Война и мир")])

    def test_cyrillic_author(self):
        self.assertEqual(self.search("authors:толст*"), [(1, "Война и мир")])

    def test_empty_result(self):
        self.assertEqual(self.search("title:unmatched*"), [])

    def test_integrity(self):
        self.assertEqual(self.db.execute("PRAGMA integrity_check").fetchone()[0], "ok")


if __name__ == "__main__":
    unittest.main()
