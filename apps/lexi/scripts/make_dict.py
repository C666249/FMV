"""Build an offline CET6-biased English→Chinese SQLite dictionary.

Source: ECDICT CSV (MIT), pinned on GitHub at skywind3000/ECDICT.
The APK has direct Chinese definitions even without network access.
Exchange mapping makes inflected forms searchable instead of silent misses.
"""
import csv
import json
import re
import sqlite3
import urllib.request
from pathlib import Path

root=Path(__file__).resolve().parents[1]
target=root/"app/src/main/assets/lexicon.db"
target.parent.mkdir(parents=True,exist_ok=True)
csv_path=target.with_suffix(".csv")
# MIT-licensed CET6 vocabulary (derived by the source project from CET syllabus 2016).
# This is an editorial shortlist, not an official "1400 word" exam syllabus.
book_url="https://raw.githubusercontent.com/ismartcoding/endict/main/vocabulary/cet6.json"
with urllib.request.urlopen(urllib.request.Request(book_url,headers={
    "User-Agent":"Lexi-CET6/1.7"}),timeout=60) as book_response:
    official_source=json.load(book_response)
candidate_set={str(w).strip().lower() for w in official_source
               if isinstance(w,str) and re.fullmatch(r"[a-z][a-z'-]{1,45}",w.lower())}
assert len(candidate_set)>1600, f"Unexpected CET6 source list size: {len(candidate_set)}"
ranked_candidates={}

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
        if word in candidate_set:
            rank1=int(frequency) if frequency.isdigit() and int(frequency)>0 else 999999
            rank2=int(bnc) if bnc.isdigit() and int(bnc)>0 else 999999
            ranked_candidates[word]=(rank1,rank2)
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
# Select the 1400 most frequently occurring valid ECDICT entries from the
# 1715-item MIT CET6 list; never truncate an alphabetical list at a letter.
selected=sorted(ranked_candidates,key=lambda w:(
    min(ranked_candidates[w][0],ranked_candidates[w][1]),
    ranked_candidates[w][0],ranked_candidates[w][1],w))[:1400]
assert len(selected)==1400, f"Need 1400 valid core words, got {len(selected)}"
assert len(set(selected))==1400
for item in selected:
    row=db.execute("SELECT translation FROM dictionary WHERE word=?",(item,)).fetchone()
    assert row and row[0].strip(), f"Missing offline Chinese meaning for {item}"
book_path=target.parent/"cet6_core_1400.txt"
book_path.write_text("\\n".join(selected)+"\\n",encoding="utf-8")
db.close()
csv_path.unlink(missing_ok=True)
print(f"Offline Chinese dictionary: {count} entries; {total_forms} inflections; {target.stat().st_size} bytes")
print(f"MIT 2016 CET6 derived list: {len(candidate_set)} candidates; shortlist: {len(selected)} words; {book_path.stat().st_size} bytes")
print("First 12:",", ".join(selected[:12]))
