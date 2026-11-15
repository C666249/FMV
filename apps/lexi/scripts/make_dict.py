"""Build an offline CET6-biased English→Chinese SQLite dictionary.

Source: ECDICT CSV (MIT), pinned on GitHub at skywind3000/ECDICT.
The APK has direct Chinese definitions even without network access.
Exchange mapping makes inflected forms searchable instead of silent misses.
"""
import csv
import re
import sqlite3
import urllib.request
from pathlib import Path

root=Path(__file__).resolve().parents[1]
target=root/"app/src/main/assets/lexicon.db"
target.parent.mkdir(parents=True,exist_ok=True)
csv_path=target.with_suffix(".csv")
url="https://raw.githubusercontent.com/skywind3000/ECDICT/master/ecdict.csv"
request=urllib.request.Request(url,headers={"User-Agent":"Lexi-CET6/1.2"})
with urllib.request.urlopen(request,timeout=120) as source,csv_path.open("wb") as dest:
    while True:
        part=source.read(1024*1024)
        if not part:
            break
        dest.write(part)
if target.exists():
    target.unlink()
db=sqlite3.connect(str(target))
db.execute("CREATE TABLE dictionary(word TEXT PRIMARY KEY COLLATE NOCASE,translation TEXT NOT NULL,phonetic TEXT,definition TEXT)")
db.execute("CREATE TABLE forms(form TEXT PRIMARY KEY COLLATE NOCASE,base TEXT NOT NULL)")
count=0
forms=0
with csv_path.open(encoding="utf-8-sig",newline="") as stream:
    for row in csv.DictReader(stream):
        word=(row.get("word") or "").strip().lower()
        translation=(row.get("translation") or "").strip()
        tag=(row.get("tag") or "").lower()
        frequency=(row.get("frq") or "").strip()
        bnc=(row.get("bnc") or "").strip()
        useful=("cet6" in tag or "cet4" in tag or "ky" in tag or "gk" in tag
                or "gre" in tag or "toefl" in tag
                or (frequency.isdigit() and 0<int(frequency)<=110000)
                or (bnc.isdigit() and 0<int(bnc)<=65000))
        if not (word and translation and useful and len(word)<=54):
            continue
        db.execute("INSERT OR IGNORE INTO dictionary VALUES(?,?,?,?)",(
            word,translation,row.get("phonetic",""),row.get("definition","")))
        count+=1
        for item in (row.get("exchange") or "").split("/"):
            if ":" not in item:
                continue
            kind,values=item.split(":",1)
            if kind not in ("p","d","i","3","r","t","s"):
                continue
            for inflected in values.split(","):
                inflected=inflected.strip().lower()
                if inflected and inflected!=word and re.fullmatch(r"[a-z][a-z'-]{1,54}",inflected):
                    db.execute("INSERT OR IGNORE INTO forms VALUES(?,?)",(inflected,word))
                    forms+=1
        if count%12000==0:
            db.commit()
db.execute("CREATE INDEX forms_base_idx ON forms(base)")
db.commit()
assert count>40000,f"Too few offline entries: {count}"
for sample in ("resilient","substantial","plausible","university","sustain","contribute"):
    assert db.execute("SELECT 1 FROM dictionary WHERE word=?",(sample,)).fetchone(),sample
total_forms=db.execute("SELECT COUNT(*) FROM forms").fetchone()[0]
db.close()
csv_path.unlink(missing_ok=True)
print(f"Offline Chinese dictionary: {count} entries; {total_forms} inflections; {target.stat().st_size} bytes")
