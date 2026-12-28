"""Real Chromium layout/interaction checks for mechanism lab, no app claims."""
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from pathlib import Path
from functools import partial
import os, shutil
from playwright.sync_api import sync_playwright
ROOT = Path(__file__).resolve().parents[1]
server=ThreadingHTTPServer(("127.0.0.1",0),partial(SimpleHTTPRequestHandler,directory=str(ROOT)))
Thread(target=server.serve_forever,daemon=True).start()
url=f"http://127.0.0.1:{server.server_port}/docs/mechanisms/v1.0/"
try:
  with sync_playwright() as p:
    chrome=os.environ.get("CHROME_BIN") or shutil.which("chromium") or shutil.which("google-chrome")
    browser=p.chromium.launch(executable_path=chrome,args=["--no-sandbox"])
    for width,height in [(320,740),(390,844),(1440,900)]:
      page=browser.new_page(viewport={"width":width,"height":height},has_touch=width<500,device_scale_factor=1)
      errors=[];page.on("pageerror",lambda e:errors.append(str(e)))
      page.goto(url);page.wait_for_function("document.documentElement.dataset.labReady==='true'")
      assert page.locator("body").evaluate("e=>e.scrollWidth<=innerWidth"),width
      for scene,count in [("song",3),("metric",1),("quote",1)]:
        page.select_option("#heroScene",scene)
        assert page.locator(".proxy").count()==count
        page.locator("#heroProgress").evaluate("e=>{e.value=1000;e.dispatchEvent(new Event('input'))}")
        assert "落点验证通过" in page.locator("#heroInfo").inner_text(),(width,scene,page.locator("#heroInfo").inner_text())
        actual=page.locator("#heroStage").evaluate("""root=>{const guide=[...root.querySelectorAll('.destination .guide')];const proxy=[...root.querySelectorAll('.proxy')];return guide.map((g,i)=>{const a=g.getBoundingClientRect(),b=proxy[i].getBoundingClientRect();return Math.max(Math.abs(a.x-b.x),Math.abs(a.y-b.y),Math.abs(a.width-b.width),Math.abs(a.height-b.height),g.querySelector('.baseline')?Math.abs(g.querySelector('.baseline').getBoundingClientRect().top-proxy[i].querySelector('.baseline').getBoundingClientRect().top):0)})}""")
        assert max(actual)<1.5,(width,scene,actual)
        page.locator("#heroProgress").evaluate("e=>{e.value=0;e.dispatchEvent(new Event('input'))}")
        page.click("#heroToggle");page.wait_for_timeout(90);page.click("#heroToggle")
        page.wait_for_function("document.querySelector('#heroProgress').value==='0'")
      for mode in ["vertical","horizontal"]:
        page.select_option("#cascadeScene",mode)
        assert page.locator("#curtain").evaluate("e=>e.getBoundingClientRect().height")>0
        page.click("#cascadeToggle");page.wait_for_timeout(80)
        assert page.locator("#curtain").evaluate("e=>e.getBoundingClientRect().height")>0
        page.wait_for_function("document.querySelector('#cascadeProgress').value==='1000'&&document.querySelector('#curtain').getBoundingClientRect().height<1")
        assert page.locator("#curtain").evaluate("e=>e.getBoundingClientRect().height")<1
        page.click("#cascadeToggle");page.wait_for_timeout(100);page.click("#cascadeToggle")
        page.wait_for_function("document.querySelector('#cascadeProgress').value==='1000'&&document.querySelector('#curtain').getBoundingClientRect().height<1")
        assert page.locator("#curtain").evaluate("e=>e.getBoundingClientRect().height")<1
        page.click("#cascadeToggle")
        page.wait_for_function("document.querySelector('#cascadeProgress').value==='1000'&&Math.abs(document.querySelector('#curtain').getBoundingClientRect().height-document.querySelector('#rows').getBoundingClientRect().height)<1")
        assert page.locator("#curtain").evaluate("e=>Math.abs(e.getBoundingClientRect().height-e.firstElementChild.getBoundingClientRect().height)<1")
      assert not errors,errors
      if width==390 and os.getenv("MECHANISM_SCREENSHOT"):
        page.screenshot(path=os.environ["MECHANISM_SCREENSHOT"],full_page=True)
      print(f"PASS Chromium {width}×{height}: measured Hero objects, reversal, cascade layouts/retarget, no overflow")
      page.close()
    page=browser.new_page(viewport={"width":390,"height":844},reduced_motion="reduce");page.goto(url);page.wait_for_function("document.documentElement.dataset.labReady==='true'")
    page.click("#heroToggle");page.wait_for_function("document.querySelector('#heroProgress').value==='1000'")
    page.click("#cascadeToggle");page.wait_for_function("document.querySelector('#curtain').getBoundingClientRect().height===0")
    print("PASS Chromium reduced motion")
    browser.close()
finally:server.shutdown()
