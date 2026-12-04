"""Build an offline metadata search index from Project Gutenberg's official CSV."""
import csv, gzip, io, pathlib, sqlite3, sys, time, urllib.request
out = pathlib.Path(sys.argv[1])
out.parent.mkdir(parents=True, exist_ok=True)
tmp = out.with_suffix(".tmp")
tmp.unlink(missing_ok=True)
url = "https://www.gutenberg.org/cache/epub/feeds/pg_catalog.csv.gz"
for attempt in range(3):
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent":"BookShelf educational catalog build/1.1"}), timeout=90) as response:
            catalog = gzip.decompress(response.read(40*1024*1024)).decode("utf-8-sig")
        break
    except (OSError, EOFError):
        if attempt == 2: raise
        time.sleep(5)
rows=[]
for row in csv.DictReader(io.StringIO(catalog)):
    if row["Type"].strip().lower()!="text" or not row["Text#"].isdigit(): continue
    title=" ".join((row["Title"] or "").split())
    if title: rows.append((int(row["Text#"]),title,row["Authors"] or "",row["Language"] or "",row["Subjects"] or "",row["Bookshelves"] or ""))
if len(rows)<30000: raise ValueError("Incomplete catalog")
with sqlite3.connect(tmp) as db:
    db.execute("CREATE TABLE books(id INTEGER PRIMARY KEY,title TEXT,authors TEXT,language TEXT,subjects TEXT,shelves TEXT)")
    db.executemany("INSERT INTO books VALUES (?,?,?,?,?,?)",rows)
    db.execute("CREATE VIRTUAL TABLE books_fts USING fts4(title,authors,subjects,shelves,content='books',tokenize=unicode61,prefix='2,3,4')")
    db.execute("INSERT INTO books_fts(books_fts) VALUES ('rebuild')")
    db.execute("INSERT INTO books_fts(books_fts) VALUES ('optimize')")
    assert db.execute("PRAGMA integrity_check").fetchone()[0]=="ok"
    assert db.execute("SELECT count(*) FROM books_fts WHERE books_fts MATCH 'title:pride*'").fetchone()[0]>0
    db.commit()
tmp.replace(out)
print(f"Offline catalog: {len(rows):,} records; {out.stat().st_size/1024**2:.1f} MiB")
