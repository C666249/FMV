#!/usr/bin/env python3
"""Prepare offline Chinese dictionary from ECDICT (MIT, https://github.com/skywind3000/ECDICT).
Fetch pinned revision so releases are reproducible. Requires Python stdlib only.
"""
import csv
import os
import sqlite3
import urllib.request
from pathlib import Path

COMMIT = '39cfb9672c0906b63569e0453c2e6abfb9ab182a'
URL = f'https://raw.githubusercontent.com/skywind3000/ECDICT/{COMMIT}/ecdict.csv'
RAW = 'https://raw.githubusercontent.com/skywind3000/ECDICT/master/ecdict.csv'
BASE = Path(__file__).resolve().parents[1]
DEST = BASE / 'app/src/main/assets/ecdict.db'
CSV = BASE / 'ecdict-source.csv'
DEST.parent.mkdir(parents=True, exist_ok=True)
if not CSV.exists():
    try:
        urllib.request.urlretrieve(URL, CSV)
    except Exception as ex:
        print('Pinned content endpoint unavailable:', ex, 'trying repository raw URL')
        urllib.request.urlretrieve(RAW, CSV)
print('source CSV:', CSV.stat().st_size)
if CSV.stat().st_size < 10_000_000:
    raise RuntimeError('dictionary file unexpectedly small')
if DEST.exists(): DEST.unlink()
conn = sqlite3.connect(DEST)
conn.execute('PRAGMA journal_mode=DELETE')
conn.execute('PRAGMA synchronous=OFF')
conn.execute('CREATE TABLE entries(word TEXT PRIMARY KEY COLLATE NOCASE, phonetic TEXT, translation TEXT, definition TEXT, tag TEXT)')
batch = []
count = 0
csv.field_size_limit(10_000_000)
with CSV.open('r', encoding='utf-8-sig', newline='') as f:
    for row in csv.DictReader(f):
        word = (row.get('word') or '').strip().lower()
        meaning = (row.get('translation') or '').strip()
        if not word or not meaning or len(word)>80 or '\x00' in meaning: continue
        batch.append((word,(row.get('phonetic') or '')[:180],meaning[:3500],(row.get('definition') or '')[:2000],(row.get('tag') or '')[:120]))
        if len(batch)==1500:
            conn.executemany('INSERT OR REPLACE INTO entries VALUES(?,?,?,?,?)',batch)
            count += len(batch);batch.clear()
    if batch: conn.executemany('INSERT OR REPLACE INTO entries VALUES(?,?,?,?,?)',batch);count+=len(batch)
conn.commit()
conn.execute('VACUUM')
conn.close()
CSV.unlink()
print('Offline dictionary entries loaded:',count,'size:',DEST.stat().st_size)
if count < 100000: raise RuntimeError('Dictionary unexpectedly incomplete')
