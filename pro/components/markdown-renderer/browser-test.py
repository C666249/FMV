from pathlib import Path
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from shutil import which
from playwright.sync_api import sync_playwright
base=Path(__file__).resolve().parent
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=base))
Thread(target=server.serve_forever,daemon=True).start()
with sync_playwright() as p:
    browser=p.chromium.launch(executable_path=which('google-chrome'),args=['--no-sandbox'])
    for width in [320,390,1280]:
        page=browser.new_page(viewport={'width':width,'height':844},is_mobile=width<500,has_touch=width<500)
        page.on('pageerror',lambda error: print('PAGE ERROR:',error,flush=True))
        page.goto(f'http://127.0.0.1:{server.server_port}/browser.test.html')
        page.wait_for_function("document.documentElement.dataset.result",timeout=15000)
        assert page.evaluate('window.innerWidth')==width
        assert page.locator('html').get_attribute('data-result')=='pass',page.content()
        assert page.locator('math').count()==3
        print(f'Browser PASS actual viewport {width}: formulas, nested mark, table br, stable DOM, XSS')
        page.close()
    browser.close()
server.shutdown()
