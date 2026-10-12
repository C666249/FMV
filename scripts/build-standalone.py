#!/usr/bin/env python3
"""Render a standalone HTML entry for double-click use, without an HTTP server."""
from pathlib import Path
import json
root=Path(__file__).resolve().parents[1]
html=(root/'docs/index.html').read_text()
core=(root/'packages/core/yield.mjs').read_text().replace('export const','const').replace('export function','function')
reorder=(root/'packages/web/reorder.mjs').read_text().replace("import {neighborYield} from '../core/yield.mjs';",'').replace('export function','function')
flip=(root/'packages/web/flip-card.mjs').read_text().replace('export function','function')
html=html.replace('<link rel="stylesheet" href="../packages/web/flip-card.css">','<style>'+ (root/'packages/web/flip-card.css').read_text() + '</style>')
html=html.replace('<script type="module">','<script>\n(async()=>{\n'+core+'\n'+reorder+'\n'+flip+'\n')
html=html.replace("import {enableReorder} from '../packages/web/reorder.mjs';",'').replace("import {createFlipCard} from '../packages/web/flip-card.mjs';",'')
registry=json.loads((root/'catalog/components.json').read_text())
old="const r=await fetch('../catalog/components.json');"
assert old in html,'Cannot find registry load'
html=html.replace(old,'const r=await Promise.resolve({ok:true,json:async()=>('+json.dumps(registry,ensure_ascii=False)+')});')
html=html.replace('</script>\n</body>','})().catch(console.error);\n</script>\n</body>')
(root/'docs/portal-standalone.html').write_text(html,encoding='utf-8')
print('Created docs/portal-standalone.html')
