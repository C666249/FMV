#!/usr/bin/env python3
"""Live, *real-book* regression. No fictional API fixture is accepted.
Tests online catalogue -> valid EPUB -> actual readable XHTML -> offline re-open.
"""
import io
import json
import re
import urllib.parse
import urllib.request
import zipfile
import xml.etree.ElementTree as ET

def fetch(url, limit=30_000_000):
    request=urllib.request.Request(url,headers={
        "User-Agent":"ArcReader/1.6 (+offline-source-regression)",
        "Accept":"*/*",
    })
    with urllib.request.urlopen(request,timeout=45) as response:
        data=response.read(limit+1)
    if len(data)>limit:
        raise RuntimeError("Exceeded test download limit")
    return data

def check_epub(label, payload, expected_phrase):
    z=zipfile.ZipFile(io.BytesIO(payload))
    names=z.namelist()
    assert "mimetype" in names, label + ": no mimetype"
    assert z.read("mimetype").strip()==b"application/epub+zip",label+": wrong mime"
    assert "META-INF/container.xml" in names,label+": no container"
    root=ET.fromstring(z.read("META-INF/container.xml"))
    matches=root.findall(".//{*}rootfile")
    assert matches,label+": no package"
    opf=matches[0].attrib["full-path"]
    assert opf in names,label+": OPF missing"
    opf_xml=ET.fromstring(z.read(opf))
    manifest=opf_xml.findall(".//{*}item")
    page_refs=[x.attrib.get("href","") for x in manifest
               if "xhtml" in x.attrib.get("media-type","")]
    assert page_refs,label+": no XHTML chapters"
    prefix=opf.rsplit("/",1)[0]+"/" if "/" in opf else ""
    content=[]
    for href in page_refs[:25]:
        path=urllib.parse.unquote(prefix+href.split("#",1)[0])
        if path not in names:
            continue
        raw=z.read(path)
        readable=re.sub(r"<[^>]+>","",raw.decode("utf8","replace"))
        content.append(readable)
    joined=" ".join(content)
    assert len(joined)>200,label+": actual readable text missing"
    assert expected_phrase.lower() in joined.lower(),(
        f"{label}: target phrase {expected_phrase!r} not in real chapter content")
    # OFFLINE REOPEN: download bytes are re-read from a fresh local file and
    # verified again, with no network call for this second read.
    import tempfile, pathlib
    with tempfile.TemporaryDirectory() as folder:
        path=pathlib.Path(folder)/"book.epub"
        path.write_bytes(payload)
        with zipfile.ZipFile(path) as offline:
            assert offline.read("mimetype").strip()==b"application/epub+zip"
            assert offline.read(opf)==z.read(opf)
    print(f"PASS {label}: EPUB {len(payload)} bytes, {len(page_refs)} XHTML "
          f"items, {len(joined)} chars; offline re-open verified")

def main():
    keyword="Pride and Prejudice"
    gutendex="https://gutendex.com/books/?search="+urllib.parse.quote(keyword)
    catalog=json.loads(fetch(gutendex,max(1_500_000,100_000)).decode("utf8"))
    books=catalog.get("results",[])
    actual=[b for b in books if b.get("title","").strip().lower()==keyword.lower()]
    assert actual,"Gutendex returned no real Pride and Prejudice entry"
    chosen=next((b for b in actual if b.get("formats",{}).get("application/epub+zip")),None)
    assert chosen,"Gutenberg edition has no EPUB"
    url=chosen["formats"]["application/epub+zip"]
    assert urllib.parse.urlparse(url).hostname in ["www.gutenberg.org","gutenberg.org"]
    check_epub("GUTENDEX / Pride and Prejudice",
               fetch(url), "Elizabeth")
    print("PASS Gutendex actual title search and actual EPUB download")

    book="孙子兵法"
    real_path="https://raw.githubusercontent.com/zhpelo/wenshuoge/main/ebookfiles/1/"
    real_url=real_path+urllib.parse.quote("文硕阁_"+book+".epub")
    check_epub("WENSHUOGE / 孙子兵法",fetch(real_url), "兵")
    print("PASS Wenshuoge real EPUB and offline extraction")

    opds_url="https://www.gutenberg.org/ebooks/search.opds/"
    try:
        feed=fetch(opds_url,limit=2_000_000)
        root=ET.fromstring(feed)
        assert "feed" in root.tag.lower() or "entry" in root.tag.lower()
        print("PASS Gutenberg OPDS real Atom XML feed received; length",len(feed))
    except Exception as exc:
        # OPDS XML is sunsetting. Gutendex and real EPUB are the stable
        # required gates; transient OPDS errors must not hide source failures.
        print("OPDS status: unavailable:",str(exc))
    print("All mandatory live E2E catalog/EPUB/offline tests passed")

if __name__=="__main__":
    main()
