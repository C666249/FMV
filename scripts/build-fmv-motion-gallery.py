#!/usr/bin/env python3
"""Build a fully offline FMV Motion Atlas from canonical repository catalogs.

Source of truth:
  catalog/components.json, catalog/web-patterns.json, catalog/page-patterns.json
  skills/fluid-motion-vault/references/{motion,backgrounds}/*.md (heading-only fallback)
The generated docs/fmv-motion-gallery.html must never be edited manually.
Usage:
  python3 scripts/build-fmv-motion-gallery.py
  python3 scripts/build-fmv-motion-gallery.py --check
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "catalog"
TEMPLATE = ROOT / "docs" / "fmv-motion-gallery.template.html"
OUTPUT = ROOT / "docs" / "fmv-motion-gallery.html"
VALID_ID = re.compile(r"^(?:FMV|APP|PAGE)-[A-Z0-9]+(?:-[A-Z0-9]+)*-\d{3}$")


def read_json(name: str) -> dict:
    return json.loads((CATALOG / name).read_text(encoding="utf-8"))


def catalog_records() -> list[dict]:
    records: dict[str, dict] = {}
    for raw in read_json("components.json").get("assets", []):
        item = dict(
            id=raw["id"], name=raw.get("name") or raw["id"], en=raw.get("en", ""),
            family=raw.get("family", "motion"), origin=raw.get("origin", "FMV"),
            platforms=raw.get("platforms", []), status=raw.get("level", "documented"),
            source=(raw.get("code") or [raw.get("motion", "")])[0],
            motion=raw.get("motion", ""), keywords=raw.get("keywords", ""),
            upstream=raw.get("upstream", ""), demo=raw.get("demo", "")
        )
        records[item["id"]] = item

    for raw in read_json("web-patterns.json").get("patterns", []):
        key = raw["id"]
        item = records.get(key, dict(
            id=key, name=raw.get("name", key), en="",
            family="web", origin="FMV / Chicago Case", keywords="", platforms=[]
        ))
        item["status"] = raw.get("status", item.get("status", "documented"))
        if raw.get("implementation"):
            item["source"] = raw["implementation"]
            item["demo"] = raw.get("demo") or raw.get("case") or "examples/chicago-heatmap-motion/index.html"
        else:
            item.setdefault("source", raw.get("case") or "")
        item["keywords"] = " ".join(filter(None, [
            item.get("keywords", ""), *raw.get("trigger", [])
        ]))
        # Native porting guide is not equivalent to native production source.
        item["platforms"] = list(dict.fromkeys([*item.get("platforms", []), "Web",
                            *["Android 移植参考" for p in raw.get("portableTo", []) if "android" in p or "native" in p]]))
        records[key] = item

    for raw in read_json("page-patterns.json").get("patterns", []):
        key = raw["id"]
        records.setdefault(key, dict(
            id=key, name=raw.get("name", key), en="",
            family="page", origin=raw.get("origin", "Design System"),
            platforms=["Web", "App 版式参考"],
            status=raw.get("status", "documented"), source=raw.get("doc", ""),
            demo=raw.get("demo") or "",
            keywords=" ".join([raw.get("layout", ""), raw.get("primaryAction", ""), raw.get("sticky", "")])
        ))

    # A newly created standalone FMV reference may not yet have been added to
    # catalog/components.json. Include it as a clearly marked documented asset.
    refroot = ROOT / "skills" / "fluid-motion-vault" / "references"
    for folder in ("motion", "backgrounds"):
        for doc in (refroot / folder).glob("*.md"):
            lines = doc.read_text(encoding="utf-8").splitlines()
            for line in lines[:12]:
                if not line.startswith("# "):
                    continue
                heading = line[2:].strip()
                first = re.split(r"\s+[·|—-]\s+", heading, maxsplit=1)
                key = first[0].strip()
                if VALID_ID.fullmatch(key) and key not in records:
                    records[key] = dict(
                        id=key,
                        name=(first[1].strip() if len(first) > 1 else key),
                        en="", family="background" if folder == "backgrounds" else "motion",
                        origin="FMV · reference document",
                        platforms=["App 移植参考", "Web 移植参考"],
                        status="documented", source=doc.relative_to(ROOT).as_posix(),
                        keywords=heading
                    )
                break

    items = sorted(records.values(), key=lambda x: (
        0 if str(x["id"]).startswith("FMV-") else 1,
        str(x["family"]), str(x["name"]).casefold(), x["id"]
    ))
    if len(items) != len({x["id"] for x in items}):
        raise ValueError("duplicate IDs in the generated atlas")
    return items


def inline_page_curl(scenes: str) -> str:
    """Bundle the frozen lab's two local ES modules; never fetch on card click."""
    base = ROOT / "docs/page-curl/v1.0"
    renderer = (base / "page-curl.js").read_text(encoding="utf-8")
    host = (base / "lab.js").read_text(encoding="utf-8")
    edge = "import {PageCurl} from './page-curl.js';"
    marker = "const sceneType={"
    if host.count(edge) != 1 or scenes.count(marker) != 1:
        raise ValueError("Page curl module or scene boundary changed")
    merged = renderer + "\n" + host.replace(edge, "")
    merged = re.sub(r"^export (?=(?:class|function) )", "", merged, flags=re.M)
    if re.search(r"^(?:import|export)\s", merged, flags=re.M):
        raise ValueError("Review new import/export before offline bundling")
    closure = "const mountCurlLab=(()=>{\n" + merged + "\nreturn mountCurlLab;})();\n"
    return scenes.replace(marker, closure + marker, 1)


def render() -> str:
    items = catalog_records()
    data = {"version": 1, "updated": "与 GitHub 仓库自动同步", "items": items}
    embedded = json.dumps(data, ensure_ascii=False, separators=(",", ":"), sort_keys=True)
    embedded = embedded.replace("</", "<\\/")
    html = TEMPLATE.read_text(encoding="utf-8")
    if html.count("__FMV_DATA__") != 1:
        raise ValueError("gallery template requires exactly one __FMV_DATA__ placeholder")
    source_js = (ROOT / "docs" / "fmv-real-scenes.js").read_text(encoding="utf-8")
    source_css = (ROOT / "docs" / "fmv-real-scenes.css").read_text(encoding="utf-8")
    for token in ("__FMV_SCENE_JS__", "__FMV_SCENE_CSS__"):
        if html.count(token) != 1:
            raise ValueError(f"gallery template must include exactly one {token}")
    # Fully self-contained: no CDN, no external script or relative-path dependency.
    source_js = inline_page_curl(source_js)
    source_js = source_js.replace("</script", "<\\/script")
    from html import escape as html_escape
    scene_ids = set(re.findall(r"'((?:FMV|APP|PAGE)-[A-Z0-9-]+-\d{3})':'[a-z]+'", source_js))
    groups = {}
    for item in items:
        groups.setdefault(item.get("family", "other"), []).append(item)
    static = ['<div class="fmv-fallback" id="fmv-fallback"><div class="fallback-top"><div><strong>FMV · 备用可读目录</strong><p>即使手机浏览器暂时无法执行交互脚本，全部动效档案也能在这里阅读。互动修复后，这份目录会自动替换为真正的实验卡片。</p></div><a href="./lite.html">进入轻量版</a></div>']
    for family, assets in groups.items():
        static.append('<section class="fallback-group"><h3>' + html_escape('转场动画' if family == 'transition' else str(family), quote=True) + ' <small>' + str(len(assets)) + '</small></h3><div class="fallback-entries">')
        for item in assets:
            id_ = item["id"]
            status = "Web 复刻" if id_ in scene_ids else "规范档案"
            static.append('<details class="fallback-entry"><summary><span><b>' + html_escape(str(item["name"]), quote=True).replace("&#x27;", "&#x27;") + '</b><small>' + html_escape(str(id_), quote=True) + '</small></span><em>' + status + '</em></summary><p>' + html_escape(str(item.get("origin") or "FMV"), quote=True) + ' · ' + html_escape(str(item.get("keywords") or item.get("family", "")), quote=True) + '</p></details>')
        static.append('</div></section>')
    static.append('</div>')
    return html.replace("__FMV_DATA__", embedded).replace("__FMV_SCENE_JS__", source_js).replace("__FMV_SCENE_CSS__", source_css).replace("__FMV_FALLBACK__", "\n".join(static))


def render_lite() -> str:
    """Keep the existing no-script UI; rebuild only its directory from the same IDs."""
    from html import escape
    lite = (ROOT / 'docs/fmv-lite.html').read_text(encoding='utf-8')
    groups = {}
    for item in catalog_records():
        groups.setdefault(item['family'], []).append(item)
    content = ['<nav class="index" aria-label="动效分组导航">']
    for family, items in groups.items():
        content.append('<a href="#' + escape(family, quote=True) + '">' + escape('转场动画' if family == 'transition' else family) + ' · ' + str(len(items)) + '</a>')
    content.append('</nav>')
    for family, items in groups.items():
        content.append('<section class="group" id="' + escape(family, quote=True) + '"><h2>' + escape('转场动画' if family == 'transition' else family) + '<small>' + str(len(items)) + ' 项</small></h2><div class="items">')
        for item in items:
            content.append('<details class="entry"><summary><span>' + escape(item['name']) + '<small>' + escape(item['id']) + '</small></span><i></i></summary><p>' + escape(item.get('origin', 'FMV') + ' · ' + item.get('keywords', '')) + '</p></details>')
        content.append('</div></section>')
    start, end = lite.index('<nav class="index"'), lite.index('<div class="footer"')
    return lite[:start] + ''.join(content) + lite[end:]


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="Fail if generated HTML is out of sync")
    args = parser.parse_args()
    html = render()
    lite = render_lite()
    lite_output = ROOT / 'docs/fmv-lite.html'
    if args.check:
        if not OUTPUT.exists() or OUTPUT.read_text(encoding="utf-8") != html or lite_output.read_text(encoding='utf-8') != lite:
            print("FMV gallery is out of sync. Run: python3 scripts/build-fmv-motion-gallery.py")
            return 1
    else:
        OUTPUT.write_text(html, encoding="utf-8")
        lite_output.write_text(lite, encoding='utf-8')
        print(f"FMV gallery: {len(catalog_records())} entries -> {OUTPUT.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
