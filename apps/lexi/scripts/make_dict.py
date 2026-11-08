import csv,sqlite3,urllib.request
from pathlib import Path
target=Path(__file__).resolve().parents[1]/"app/src/main/assets/lexicon.db"
target.parent.mkdir(parents=True,exist_ok=True)
url="https://raw.githubusercontent.com/skywind3000/ECDICT/master/ecdict.mini.csv"
csv_path=target.with_suffix(".csv")
with urllib.request.urlopen(urllib.request.Request(url,headers={"User-Agent":"Lexi/1.0"}),timeout=90) as inp,csv_path.open("wb") as out:
 while True:
  block=inp.read(1024*1024)
  if not block:break
  out.write(block)
if target.exists():target.unlink()
db=sqlite3.connect(target)
db.execute("CREATE TABLE dictionary(word TEXT PRIMARY KEY COLLATE NOCASE,translation TEXT,phonetic TEXT,definition TEXT)")
count=0
with csv_path.open(encoding="utf-8-sig",newline="") as f:
 for row in csv.DictReader(f):
  word=(row.get("word") or "").strip().lower()
  translation=(row.get("translation") or "").strip()
  if word and translation:
   db.execute("INSERT OR IGNORE INTO dictionary VALUES(?,?,?,?)",(word,translation,row.get("phonetic",""),row.get("definition","")))
   count+=1
db.commit()
db.close()
csv_path.unlink()
assert count>1000,f"Insufficient entries: {count}"
print(f"Prepared {count} offline entries; {target.stat().st_size} bytes")
