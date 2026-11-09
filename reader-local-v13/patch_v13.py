#!/usr/bin/env python3
"""Arc Reader 1.3.0: preserve installed library while improving search UX."""
from pathlib import Path
import sys

root = Path(sys.argv[1]).resolve()
overlay = Path(sys.argv[2]).resolve()

page = (overlay / 'free_book_page.dart').read_text(encoding='utf-8')
assert "'srwhat':'title'" in page
assert 'AnimatedPositioned(' in page
assert 'titleMatches(title, keyword)' in page
(root / 'lib/free_book_page.dart').write_text(page, encoding='utf-8')
pubspec = root / 'pubspec.yaml'
text = pubspec.read_text(encoding='utf-8')
assert text.count('version: 1.2.0+3') == 1
pubspec.write_text(text.replace('version: 1.2.0+3', 'version: 1.3.0+4'), encoding='utf-8')
print('Search ranking, animated search panel, and v1.3.0 code 4 applied.')
