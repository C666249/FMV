from pathlib import Path
import hashlib,json,re
root=Path(__file__).resolve().parents[1]
archive=root/'packages/android/reference/lunaxy-v140-lab4/'
meta=json.loads((archive/'source-manifest.json').read_text())
for item in meta['files']:
    b=(root/item['archive']).read_bytes()
    sha=hashlib.sha1(b'blob '+str(len(b)).encode()+b'\0'+b).hexdigest()
    assert sha==item['gitBlobSha'],f"Original source drift: {item['archive']}"
source=(archive/'upstream/ui/LabLiquidGlassDrawable.java').read_text()
adapter=(root/'packages/android/src/main/java/dev/personalapp/forge/glass/NativeLiquidGlassDrawable.java').read_text()
studio=(root/'packages/android/src/main/java/dev/personalapp/forge/glass/NativeGlassStudio.java').read_text()
data=json.loads((archive/'parameters.json').read_text())
assert len(data['parameters'])==16 and len(data['presets'])==7
def array(s,key):
    m=re.search(r'\b'+key+r'\s*=\s*\{([^}]+)\}',s);assert m,key
    return [x.strip() for x in m[1].split(',')]
def floats(s,key):return [float(x.rstrip('f')) for x in array(s,key)]
assert [x['key'] for x in data['parameters']]==[x.strip('"') for x in array(adapter,'KEYS')]
assert floats(source,'DEFAULT')==floats(adapter,'DEFAULT')==list(data['defaults'].values())
assert floats(source,'MIN')==[x['sourceRange'][0] for x in data['parameters']]
assert floats(source,'MAX')==[x['sourceRange'][1] for x in data['parameters']]
assert floats(adapter,'MIN')==[x['expandedRange'][0] for x in data['parameters']]
assert floats(adapter,'MAX')==[x['expandedRange'][1] for x in data['parameters']]
assert [x.strip('"') for x in array(adapter,'PRESET_NAMES')]==[x['name'] for x in data['presets']]
for p in data['presets']:
    for x in data['parameters']:
        assert x['expandedRange'][0]<=p['values'][x['key']]<=x['expandedRange'][1]
for token in ['createChainEffect(optical,frost)','backdrop.eval','asin','tan(ti-tt)','paddedBudget','4_000_000','host.reduceTransparency()','getEffectiveOption','thickness<=0.0','rimWidth<=0.0']:
    assert token in adapter,token
for token in ['PRESET_NAMES','KEYS.length','applyPreset','setOption','preview.invalidate()']:
    assert token in studio,token
assert 'StarfieldView' not in adapter and 'com.xingyu.music' not in adapter
assert 'FMV-MATERIAL-ANDROID-GLASS-001' in (root/'catalog/frequent-components.md').read_text()
print('PASS: original Git blob hashes, 16 dimensions, 7 presets and native glass source contracts')
