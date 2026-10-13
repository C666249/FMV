#!/usr/bin/env python3
"""Build a dependency-free, portable GitHub Pages / double-click preview.

Examples are the source of truth; docs/showcase.html is generated and must match.
"""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
example = root / 'examples/starter-web'
html = (example / 'index.html').read_text(encoding='utf-8')
css = (root / 'packages/web/design-system.css').read_text(encoding='utf-8')
app = (root / 'packages/web/app-shell.mjs').read_text(encoding='utf-8')
main = (example / 'main.mjs').read_text(encoding='utf-8')
main = re.sub(r"^import \{ mountStackApp, staggerDelay, prefersLessMotion \} from '../../packages/web/app-shell.mjs';\s*", '', main, count=1)
assert "import {" not in main, 'Unhandled additional import in showcase module'
html = html.replace('<link rel="stylesheet" href="../../packages/web/design-system.css">', '<style>\n' + css + '\n</style>')
html = html.replace('<script type="module" src="./main.mjs"></script>', '<script type="module">\n' + app + '\n' + main + '\n</script>')
assert 'src="./main.mjs"' not in html
out = root / 'docs/showcase.html'
out.write_text(html, encoding='utf-8')
print(f'Built {out.relative_to(root)} ({out.stat().st_size} bytes)')
