#!/usr/bin/env python3
"""Compile the asset-reusing FlowLedger Motion Lab to a portable, single HTML."""
from pathlib import Path
import re
root=Path(__file__).resolve().parents[1]
html=(root/'examples/flowledger-motion/index.html').read_text()
css=(root/'examples/flowledger-motion/style.css').read_text()
core=(root/'packages/core/flowledger-motion.mjs').read_text()
js=(root/'packages/web/flowledger-motion-demo.mjs').read_text()
js=re.sub(r'^import \{[^}]+\} from [^;]+;\s*','',js,count=1)
core=re.sub(r'\bexport (?=(?:const|function))','',core)
html=html.replace('<link rel="stylesheet" href="./style.css"/>','<style>\n'+css+'\n</style>')
html=html.replace('<script type="module" src="../../packages/web/flowledger-motion-demo.mjs"></script>','<script type="module">\n'+core+'\n'+js+'\n</script>')
out=root/'docs/flowledger-motion.html'
out.write_text(html)
print(f'{out.relative_to(root)}: {out.stat().st_size} bytes')
