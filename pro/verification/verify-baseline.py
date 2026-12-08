from pathlib import Path
import subprocess, json
BASE='6def2ffa29a4e27a754beac03588f9cfcabf93cb'
def git(*args):
    return subprocess.check_output(['git',*args])
def tree(ref):
    rows=git('ls-tree','-rz',ref).split(b'\0')
    result={}
    for row in rows:
        if not row: continue
        meta,path=row.split(b'\t',1)
        result[path.decode()]=meta.decode()
    return result
old=tree(BASE)
now=tree('HEAD')
allowed={'AGENTS.md','.github/workflows/sync-fmv-motion-gallery.yml','.github/workflows/sync-work-gallery.yml','.github/workflows/validate.yml'}
missing=set(old)-set(now)
assert not missing,missing
changed={p for p in old if old[p]!=now[p]}
assert changed<=allowed,changed-allowed
assert all(p.startswith('pro/') or p=='.github/workflows/pro-validate.yml' for p in set(now)-set(old))
for p in ('sync-fmv-motion-gallery.yml','sync-work-gallery.yml'):
    assert "if: github.ref == 'refs/heads/main'" in Path('.github/workflows',p).read_text()
registry=json.loads(Path('pro/materials/registry.json').read_text())
assert len(registry['materials'])==6
assert all(Path(m['reference']).is_file() for m in registry['materials'])
tokens=json.loads(Path('pro/materials/tokens.json').read_text())
assert Path(tokens['inherits']).is_file()
assert tokens['check']['drawMs']==280 and tokens['softInput']['radius']==17
print(f'Baseline preserved: {len(old)} tracked blobs, {len(changed)} approved routing/workflow differences')
